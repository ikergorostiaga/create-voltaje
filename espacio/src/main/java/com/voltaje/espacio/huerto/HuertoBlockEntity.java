package com.voltaje.espacio.huerto;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.voltaje.espacio.AparatoDeSala;
import com.voltaje.espacio.EspacioRegistro;
import com.voltaje.espacio.Zonas;
import com.voltaje.espacio.cohete.Logro;
import com.voltaje.espacio.oxigeno.Oxigeno;
import com.voltaje.espacio.oxigeno.Sala;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Huerto espacial: una vitrina con luz donde crece cualquier cultivo sin agua ni sol, se cosecha solo y se vuelve a plantar.
 * Mientras tenga una planta, llena de aire 100 bloques de la habitación cerrada donde esté.
 */
public class HuertoBlockEntity extends AparatoDeSala {

    /** Los bloques de aire que llena, los huecos de la cosecha, lo que gasta y lo que tarda en crecer una planta. */
    public static final int CUPO = 100, HUECOS = 6, GASTO = 40, TARDA = 3_000;

    private final ItemStackHandler semilla = new ItemStackHandler(1) {
        @Override
        public boolean isItemValid(int slot, ItemStack s) {
            return cultivo(s) != null;
        }

        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }

        @Override
        protected void onContentsChanged(int slot) {
            crece = 0;
            setChanged();
        }
    };
    private final ItemStackHandler cosecha = new ItemStackHandler(HUECOS) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };
    /** Las tolvas y los tubos meten semillas (hueco 0) y sacan la cosecha. */
    private final IItemHandler tuberia = new IItemHandler() {
        public int getSlots() { return 1 + HUECOS; }
        public ItemStack getStackInSlot(int i) { return i == 0 ? semilla.getStackInSlot(0) : cosecha.getStackInSlot(i - 1); }
        public ItemStack insertItem(int i, ItemStack s, boolean prueba) { return i == 0 ? semilla.insertItem(0, s, prueba) : s; }
        public ItemStack extractItem(int i, int n, boolean prueba) { return i == 0 ? ItemStack.EMPTY : cosecha.extractItem(i - 1, n, prueba); }
        public int getSlotLimit(int i) { return i == 0 ? 1 : 64; }
        public boolean isItemValid(int i, ItemStack s) { return i == 0 && semilla.isItemValid(0, s); }
    };
    private int crece = 0;

    public HuertoBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 60_000, 1_000, Sala.Clase.AIRE);
    }

    /** El cultivo que sale de esa semilla, o null. */
    @Nullable
    public static CropBlock cultivo(ItemStack s) {
        return s.getItem() instanceof BlockItem b && b.getBlock() instanceof CropBlock c ? c : null;
    }

    public IItemHandler objetos() {
        return tuberia;
    }

    public ItemStack semilla() {
        return semilla.getStackInSlot(0);
    }

    public ItemStack cosecha(int i) {
        return cosecha.getStackInSlot(i);
    }

    /** De 0 a 1. */
    public float crecido() {
        return crece / (float) TARDA;
    }

    public boolean madura() {
        return crece >= TARDA;
    }

    /** La planta como está ahora, o null si no hay. */
    @Nullable
    public BlockState planta() {
        CropBlock c = cultivo(semilla());
        return c == null ? null : c.getStateForAge(Mth.clamp((int) (crecido() * c.getMaxAge()), 0, c.getMaxAge()));
    }

    /** En las escenas de ayuda. */
    public void demo(ItemStack s, float crecido) {
        semilla.setStackInSlot(0, s);
        crece = (int) (crecido * TARDA);
    }

    @Override
    protected Zonas zonas() {
        return Oxigeno.ZONAS;
    }

    @Override
    protected int aguante() {
        return 200;
    }

    @Override
    public boolean puede() {
        return !parada() && !semilla().isEmpty() && fe() >= GASTO;
    }

    @Override
    public int cupo() {
        return CUPO;
    }

    @Override
    protected boolean trabajar(ServerLevel server) {
        if (!puede() || !gastar(GASTO))
            return false;
        if (crece < TARDA)
            crece++;
        else if (ticks % 20 == 0)
            cosechar(server);
        if (ticks % 20 == 0 && cerrada() && caja() != null)
            for (Player p : server.getEntitiesOfClass(Player.class, caja()))
                if (celdas().contains(BlockPos.containing(p.getEyePosition()).asLong()))
                    Oxigeno.rellenar(p, 3);
        return true;
    }

    /** Guarda lo que da la planta, menos una semilla para volver a plantar. Si no cabe todo, espera. */
    private void cosechar(ServerLevel server) {
        CropBlock c = cultivo(semilla());
        if (c == null)
            return;
        List<ItemStack> da = Block.getDrops(c.getStateForAge(c.getMaxAge()), server, worldPosition, null);
        for (ItemStack s : da)
            if (ItemStack.isSameItem(s, semilla())) {
                s.shrink(1);
                break;
            }
        ItemStackHandler prueba = new ItemStackHandler(HUECOS);
        for (int i = 0; i < HUECOS; i++)
            prueba.setStackInSlot(i, cosecha.getStackInSlot(i).copy());
        for (ItemStack s : da)
            if (!ItemHandlerHelper.insertItemStacked(prueba, s.copy(), false).isEmpty())
                return;
        for (int i = 0; i < HUECOS; i++)
            cosecha.setStackInSlot(i, prueba.getStackInSlot(i));
        crece = 0;
        server.playSound(null, worldPosition, SoundEvents.CROP_BREAK, SoundSource.BLOCKS, 0.6f, 1.1f);
        sendData();
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || !level.isClientSide || !marcha)
            return;
        if (cerrada() && ticks % 10 == 0)
            mirarBorde();
        if (ticks % 16 == 0)
            level.addParticle(ParticleTypes.WHITE_ASH, worldPosition.getX() + level.random.nextDouble(), worldPosition.getY() + 1.1, worldPosition.getZ() + level.random.nextDouble(), 0, 0.05, 0);
    }

    @Override
    protected void alCambiar(boolean encendida) {
        level.playSound(null, worldPosition, EspacioRegistro.SON_AIRE.get(), SoundSource.BLOCKS, 0.5f, encendida ? 1.2f : 0.7f);
        if (!encendida)
            Oxigeno.ZONAS.quitar(level, worldPosition);
    }

    @Override
    public boolean darle(Player p, InteractionHand mano, ItemStack stack) {
        if (cultivo(stack) == null)
            return false;
        if (!level.isClientSide) {
            ItemStack habia = semilla();
            if (ItemStack.isSameItemSameComponents(habia, stack))
                return true;
            semilla.setStackInSlot(0, stack.copyWithCount(1));
            if (!p.isCreative())
                stack.shrink(1);
            if (!habia.isEmpty())
                ItemHandlerHelper.giveItemToPlayer(p, habia);
            level.playSound(null, worldPosition, SoundEvents.CROP_PLANTED, SoundSource.BLOCKS, 0.8f, 1);
            if (p instanceof ServerPlayer sp)
                Logro.dar(sp, "huerto");
            sendData();
        }
        return true;
    }

    /** El botón de recoger: da la cosecha al jugador. */
    @Override
    public void ajustar(Player p, int campo, int valor) {
        for (int i = 0; i < HUECOS; i++) {
            ItemStack s = cosecha.extractItem(i, 64, false);
            if (!s.isEmpty())
                ItemHandlerHelper.giveItemToPlayer(p, s);
        }
        sendData();
    }

    @Override
    public void alRomper() {
        super.alRomper();
        Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), semilla());
        for (int i = 0; i < HUECOS; i++)
            Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), cosecha(i));
    }

    @Override
    public String nombre() {
        return "Huerto espacial";
    }

    @Override
    protected void info(List<Component> t) {
        if (semilla().isEmpty())
            t.add(Component.literal("    Sin plantar: clic derecho con semillas").withStyle(ChatFormatting.GOLD));
        else
            t.add(Component.literal("    ").append(semilla().getHoverName()).append(madura() ? ": lista" : ": " + Math.round(crecido() * 100) + "%").withStyle(ChatFormatting.GREEN));
        t.add(Component.literal(marcha && cerrada() ? "    Da aire a " + celdas().size() + " bloques" : cerrada() ? "    No da aire" : "    Sin habitación cerrada no da aire")
                .withStyle(marcha && cerrada() ? ChatFormatting.AQUA : ChatFormatting.GRAY));
        t.add(Component.literal("    Gasta " + GASTO + " FE/t").withStyle(ChatFormatting.GRAY));
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Semilla", semilla.serializeNBT(registries));
        tag.put("Cosecha", cosecha.serializeNBT(registries));
        tag.putInt("Crece", crece);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (tag.contains("Semilla"))
            semilla.deserializeNBT(registries, tag.getCompound("Semilla"));
        if (tag.contains("Cosecha"))
            cosecha.deserializeNBT(registries, tag.getCompound("Cosecha"));
        crece = Mth.clamp(tag.getInt("Crece"), 0, TARDA);
    }
}
