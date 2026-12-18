package com.voltaje.tableta;

import java.util.ArrayList;
import java.util.List;

import com.voltaje.VoltajeConfig;
import com.voltaje.VoltajeMenus;
import com.voltaje.granja.MaquinaGranja;
import com.voltaje.item.ObjetoConEnergia;
import com.voltaje.red.RedMenu;
import com.voltaje.red.TerminalRedBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.network.PacketDistributor;

/** La pantalla de la tableta (sin huecos): el servidor manda cada segundo cómo están las máquinas vigiladas. */
public class TabletaMenu extends AbstractContainerMenu {

    public static final int ABRIR = 0, QUITAR = 1;

    public final InteractionHand mano;
    private final Player player;
    private int timer = 1000;

    // En el juego del jugador
    public List<Linea> lineas = new ArrayList<>();
    public int version = 0;

    public static void abrir(ServerPlayer sp, InteractionHand hand) {
        sp.openMenu(new SimpleMenuProvider((id, inv, p) -> new TabletaMenu(id, inv, hand),
                Component.translatable("item.voltaje.tableta")), buf -> buf.writeBoolean(hand == InteractionHand.MAIN_HAND));
    }

    public static TabletaMenu fromNetwork(int id, Inventory inv, RegistryFriendlyByteBuf buf) {
        return new TabletaMenu(id, inv, buf.readBoolean() ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND);
    }

    public TabletaMenu(int id, Inventory inv, InteractionHand mano) {
        super(VoltajeMenus.TABLETA.get(), id);
        this.mano = mano;
        this.player = inv.player;
    }

    private ItemStack tableta() {
        return player.getItemInHand(mano);
    }

    @Override
    public boolean stillValid(Player p) {
        return p.getItemInHand(mano).getItem() instanceof TabletaItem;
    }

    @Override
    public ItemStack quickMoveStack(Player p, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();
        if (player instanceof ServerPlayer sp && ++timer >= 20) {
            timer = 0;
            mandar(sp);
        }
    }

    public void mandar(ServerPlayer sp) {
        List<Linea> l = new ArrayList<>();
        for (GlobalPos gp : TabletaItem.enlaces(tableta()))
            l.add(linea(sp, gp));
        PacketDistributor.sendToPlayer(sp, new TabletaDatosPayload(containerId, l));
    }

    private static IEnergyStorage energia(ServerLevel l, BlockPos pos) {
        IEnergyStorage e = l.getCapability(Capabilities.EnergyStorage.BLOCK, pos, null);
        if (e != null)
            return e;
        for (Direction d : Direction.values()) {
            e = l.getCapability(Capabilities.EnergyStorage.BLOCK, pos, d);
            if (e != null)
                return e;
        }
        return null;
    }

    private static Linea linea(ServerPlayer sp, GlobalPos gp) {
        String dim = gp.dimension().location().getPath();
        ServerLevel l = sp.server.getLevel(gp.dimension());
        BlockPos pos = gp.pos();
        if (l == null || !l.isLoaded(pos))
            return new Linea(ItemStack.EMPTY, Component.literal("Sin cargar (lejos)"), pos, dim, 0, 0, Linea.SIN_CARGAR, "");
        BlockEntity be = l.getBlockEntity(pos);
        BlockState st = l.getBlockState(pos);
        if (be == null)
            return new Linea(ItemStack.EMPTY, Component.literal("Ya no está"), pos, dim, 0, 0, Linea.NO_ESTA, "");
        ItemStack icono = new ItemStack(st.getBlock().asItem());
        Component nombre = st.getBlock().getName();
        IEnergyStorage e = energia(l, pos);
        long en = e != null ? e.getEnergyStored() : 0, cap = e != null ? e.getMaxEnergyStored() : 0;
        int estado;
        boolean sinEnergia = e != null && cap > 0 && en == 0;
        if (be instanceof MaquinaGranja m) {
            if (l.hasNeighborSignal(pos))
                estado = Linea.APAGADA;
            else if (m.estaTrabajando())
                estado = Linea.TRABAJANDO;
            else
                estado = sinEnergia ? Linea.SIN_ENERGIA : Linea.ESPERANDO;
        } else {
            Boolean activa = null;
            for (Property<?> p : st.getProperties())
                if (p instanceof BooleanProperty b && b.getName().equals("activa"))
                    activa = st.getValue(b);
            if (activa != null)
                estado = activa ? Linea.TRABAJANDO : sinEnergia ? Linea.SIN_ENERGIA : Linea.ESPERANDO;
            else
                estado = Linea.NORMAL;
        }
        String extra = "";
        if (be instanceof TerminalRedBlockEntity t) {
            var c = t.contenido();
            long total = 0;
            for (long v : c.values())
                total += v;
            extra = Linea.TERMINAL + c.size() + " tipos · " + total + " objetos";
        }
        return new Linea(icono, nombre, pos, dim, en, cap, estado, extra);
    }

    /** Lo que pide la pantalla: abrir una terminal o quitar una línea. */
    public void accion(ServerPlayer sp, int indice, int accion) {
        ItemStack tab = tableta();
        List<GlobalPos> l = new ArrayList<>(TabletaItem.enlaces(tab));
        if (indice < 0 || indice >= l.size())
            return;
        GlobalPos gp = l.get(indice);
        if (accion == QUITAR) {
            l.remove(indice);
            TabletaItem.ponerEnlaces(tab, l);
            mandar(sp);
            return;
        }
        ServerLevel lv = sp.server.getLevel(gp.dimension());
        if (lv == null || !lv.isLoaded(gp.pos()) || !(lv.getBlockEntity(gp.pos()) instanceof TerminalRedBlockEntity t))
            return;
        int fe = VoltajeConfig.get(VoltajeConfig.MANDO_FE);
        if (!sp.isCreative()) {
            if (ObjetoConEnergia.energia(tab) < fe) {
                sp.displayClientMessage(Component.literal("La tableta no tiene energía").withStyle(ChatFormatting.RED), true);
                return;
            }
            ObjetoConEnergia.setEnergia(tab, ObjetoConEnergia.energia(tab) - fe);
        }
        sp.level().playSound(null, sp.blockPosition(), SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.PLAYERS, 0.4f, 1.4f);
        RedMenu.abrir(sp, t, true);
    }

    /** Llegan los datos (en el juego del jugador). */
    public void recibir(List<Linea> l) {
        lineas = l;
        version++;
    }
}
