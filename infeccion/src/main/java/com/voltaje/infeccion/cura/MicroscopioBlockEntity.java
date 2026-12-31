package com.voltaje.infeccion.cura;

import java.util.List;

import com.voltaje.infeccion.InfeccionItems;
import com.voltaje.infeccion.InfeccionRegistro;
import com.voltaje.infeccion.LogrosInfeccion;
import com.voltaje.infeccion.bicho.Cepa;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * El microscopio: se pone una muestra y hay que cazar los virus que se mueven entre las células. Con las cuatro cepas aisladas imprime la
 * fórmula de la cura.
 */
public class MicroscopioBlockEntity extends ConCesta {

    /** Los botones de su pantalla: mirar, ya está cazado, se ha escapado, imprimir. */
    public static final int MIRAR = 0, CAZADO = 1, ESCAPA = 2, IMPRIMIR = 3;
    public static final int GASTO = 2000;

    /** Las cepas que ya tiene, una por bit. */
    private int cepas = 0;
    private int mirando = 0;

    public MicroscopioBlockEntity(BlockEntityType<?> t, BlockPos p, BlockState st) {
        super(t, p, st, 60_000, 1000, 2, 1, 16);
    }

    @Override
    protected boolean vale(int hueco, ItemStack s) {
        return s.is(InfeccionItems.MUESTRA.get()) && (cesta.ver(0).isEmpty() || ItemStack.isSameItemSameComponents(cesta.ver(0), s));
    }

    public ItemStack muestra() {
        return cesta.ver(0);
    }

    public boolean tiene(Cepa c) {
        return (cepas & 1 << c.ordinal()) != 0;
    }

    public int cuantas() {
        return Integer.bitCount(cepas & (1 << Cepa.NECESARIAS) - 1);
    }

    public boolean completo() {
        return cuantas() >= Cepa.NECESARIAS;
    }

    @Override
    protected boolean trabajar(ServerLevel l) {
        if (mirando > 0)
            mirando--;
        return fe() >= GASTO;
    }

    @Override
    public void ajustar(Player p, int campo, int valor) {
        super.ajustar(p, campo, valor);
        if (campo == MIRAR && !muestra().isEmpty() && gastar(GASTO)) {
            mirando = 1200;
            sendData();
        } else if (campo == CAZADO && mirando > 0 && mirando < 1160)
            cazado(p);
        else if (campo == ESCAPA)
            mirando = 0;
        else if (campo == IMPRIMIR && completo() && cesta.cabe(1, InfeccionItems.FORMULA.asStack()) && gastar(GASTO)) {
            cesta.dejar(1, InfeccionItems.FORMULA.asStack());
            level.playSound(null, worldPosition, SoundEvents.VILLAGER_WORK_CARTOGRAPHER, SoundSource.BLOCKS, 1, 1.2f);
            if (p instanceof ServerPlayer s)
                LogrosInfeccion.dar(s, "formula");
        }
    }

    /** Ha cazado todos los virus de esta muestra. */
    public void cazado(Player p) {
        mirando = 0;
        ItemStack s = muestra();
        if (s.isEmpty())
            return;
        Cepa c = MuestraItem.cepa(s);
        boolean nueva = !tiene(c);
        cepas |= 1 << c.ordinal();
        cesta.gastar(0, 1);
        level.playSound(null, worldPosition, SoundEvents.PLAYER_LEVELUP, SoundSource.BLOCKS, 0.7f, 1.4f);
        // una cepa que ya se conocía por lo menos deja anticuerpos
        if (!nueva && p != null)
            net.neoforged.neoforge.items.ItemHandlerHelper.giveItemToPlayer(p, InfeccionItems.ANTICUERPOS.asStack(3));
        if (p instanceof ServerPlayer j) {
            j.displayClientMessage(Component.literal(nueva ? c.nombre + " aislada" : "Esa cepa ya la tenías: te quedan los anticuerpos").withStyle(ChatFormatting.AQUA), true);
            LogrosInfeccion.dar(j, "microscopio");
        }
        setChanged();
        sendData();
    }

    @Override
    public String nombre() {
        return "Microscopio";
    }

    @Override
    protected String estado() {
        return marcha ? "Encendido" : "Sin energía";
    }

    @Override
    protected void info(List<Component> t) {
        t.add(Component.literal("    Cepas aisladas: " + cuantas() + " de " + Cepa.NECESARIAS).withStyle(ChatFormatting.GRAY));
    }

    /** Para las pruebas y las escenas: con esas cepas ya aisladas. */
    public void demoCepas(int bits) {
        cepas = bits;
    }

    public void demoMuestra(Cepa c) {
        cesta.setStackInSlot(0, c == null ? ItemStack.EMPTY : MuestraItem.de(c, 1));
    }

    @Override
    protected void write(CompoundTag t, HolderLookup.Provider r, boolean red) {
        super.write(t, r, red);
        t.putInt("Cepas", cepas);
        t.putInt("Mirando", mirando);
    }

    @Override
    protected void read(CompoundTag t, HolderLookup.Provider r, boolean red) {
        super.read(t, r, red);
        cepas = t.getInt("Cepas");
        mirando = t.getInt("Mirando");
    }
}
