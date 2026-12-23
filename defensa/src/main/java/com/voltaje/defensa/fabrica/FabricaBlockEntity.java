package com.voltaje.defensa.fabrica;

import java.util.List;
import java.util.function.Supplier;

import com.voltaje.VoltajeItems;
import com.voltaje.defensa.DefensaItems;
import com.voltaje.granja.MaquinaGranja;
import com.voltaje.item.MejoraItem;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Fábrica de munición: hace balas, proyectiles o misiles con energía, y gasta bastante menos material que a mano. */
public class FabricaBlockEntity extends MaquinaGranja {

    /** Un material y cuántos hacen falta. */
    public record Material(Supplier<Item> item, int cuantos) {
    }

    /** Lo que sabe fabricar. */
    public enum Receta {
        BALAS("Balas", () -> DefensaItems.BALAS.get(), 8, 60, 40, List.of(
                new Material(() -> Items.IRON_INGOT, 1), new Material(() -> Items.GUNPOWDER, 1))),
        PROYECTIL("Proyectiles", () -> DefensaItems.PROYECTIL_MORTERO.get(), 4, 100, 60, List.of(
                new Material(() -> Items.IRON_INGOT, 2), new Material(() -> Items.GUNPOWDER, 2))),
        MISIL("Misiles", () -> DefensaItems.MISIL.get(), 2, 160, 80, List.of(
                new Material(() -> VoltajeItems.LINGOTE_ACERO.get(), 1), new Material(() -> Items.GUNPOWDER, 2),
                new Material(() -> VoltajeItems.CIRCUITO.get(), 1))),
        PERFORANTES("Balas perforantes", () -> DefensaItems.BALA_PERFORANTE.get(), 4, 120, 60, List.of(
                new Material(() -> VoltajeItems.LINGOTE_ACERO.get(), 1), new Material(() -> Items.GUNPOWDER, 2))),
        OBUSES("Obuses", () -> DefensaItems.OBUS.get(), 2, 200, 100, List.of(
                new Material(() -> VoltajeItems.LINGOTE_ACERO.get(), 2), new Material(() -> Items.GUNPOWDER, 3)));

        public final String nombre;
        public final Supplier<Item> sale;
        public final int cuantos, ticks, fePorTick;
        public final List<Material> materiales;

        Receta(String nombre, Supplier<Item> sale, int cuantos, int ticks, int fePorTick, List<Material> materiales) {
            this.nombre = nombre;
            this.sale = sale;
            this.cuantos = cuantos;
            this.ticks = ticks;
            this.fePorTick = fePorTick;
            this.materiales = materiales;
        }
    }

    private int receta = 0;
    private int progreso = 0;

    public FabricaBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 100_000, 4, 2);
    }

    public Receta getReceta() {
        return Receta.values()[Math.floorMod(receta, Receta.values().length)];
    }

    @Override
    protected String nombre() {
        return "Fábrica de munición";
    }

    /** Acepta los materiales de cualquiera de las recetas, para no atascarse al cambiar de una a otra. */
    @Override
    protected boolean valeParaEntrada(ItemStack stack) {
        for (Receta r : Receta.values())
            for (Material m : r.materiales)
                if (stack.is(m.item().get()))
                    return true;
        return false;
    }

    /** Cada material en un solo hueco: así una tolva no llena los cuatro con lo mismo. */
    @Override
    protected boolean valeParaHueco(int slot, ItemStack stack) {
        for (int i = 0; i < entradas; i++)
            if (i != slot && items.getStackInSlot(i).is(stack.getItem()))
                return false;
        return true;
    }

    @Override
    public boolean aceptaMejora(MejoraItem.Tipo tipo) {
        return tipo != MejoraItem.Tipo.AREA;
    }

    private int hay(Item item) {
        int n = 0;
        for (int i = 0; i < entradas; i++)
            if (items.getStackInSlot(i).is(item))
                n += items.getStackInSlot(i).getCount();
        return n;
    }

    @Override
    protected void trabajar(ServerLevel level) {
        Receta r = getReceta();
        ItemStack sale = new ItemStack(r.sale.get(), r.cuantos);
        for (Material m : r.materiales)
            if (hay(m.item().get()) < m.cuantos()) {
                parar();
                return;
            }
        if (!caben(List.of(sale)) || !gastar(r.fePorTick)) {
            trabajando = false;
            return;
        }
        trabajando = true;
        if (++progreso < r.ticks) {
            if (progreso % 20 == 0) {
                level.playSound(null, worldPosition, SoundEvents.PISTON_EXTEND, SoundSource.BLOCKS, 0.25f, 1.5f);
                level.sendParticles(ParticleTypes.SMOKE, worldPosition.getX() + 0.5, worldPosition.getY() + 1.05, worldPosition.getZ() + 0.5,
                        3, 0.2, 0.02, 0.2, 0.01);
            }
            return;
        }
        progreso = 0;
        for (Material m : r.materiales) {
            int n = m.cuantos();
            for (int i = 0; i < entradas && n > 0; i++)
                if (items.getStackInSlot(i).is(m.item().get()))
                    n -= items.extractItem(i, n, false).getCount();
        }
        guardar(sale);
    }

    private void parar() {
        trabajando = false;
        progreso = 0;
    }

    @Override
    public void botonGui(Player player, int id) {
        int n = Receta.values().length;
        if (id == 0 || id == 1) {
            receta = Math.floorMod(receta + (id == 0 ? -1 : 1), n);
            progreso = 0;
            setChanged();
            sendData();
        }
    }

    @Override
    public int getExtraGui(int i) {
        return i == 0 ? receta : 0;
    }

    @Override
    public int getProgresoGui() {
        return progreso;
    }

    @Override
    public int getProgresoMaxGui() {
        return getReceta().ticks;
    }

    @Override
    protected void info(List<Component> tooltip) {
        tooltip.add(Component.literal("    Fabrica: " + getReceta().nombre.toLowerCase(java.util.Locale.ROOT)).withStyle(ChatFormatting.AQUA));
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Receta", receta);
        tag.putInt("Progreso", progreso);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        receta = tag.getInt("Receta");
        progreso = tag.getInt("Progreso");
    }
}
