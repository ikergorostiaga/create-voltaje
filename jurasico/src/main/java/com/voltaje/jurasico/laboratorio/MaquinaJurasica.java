package com.voltaje.jurasico.laboratorio;

import java.util.List;

import com.voltaje.granja.MaquinaGranja;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;

/** Lo que comparten las tres máquinas del laboratorio: lo que llevan dentro se ve, y su pantalla es la misma con distintos dibujos. */
public abstract class MaquinaJurasica extends MaquinaGranja implements com.voltaje.gigante.PiezaBlockEntity.Entradas {

    /** Un hueco de la pantalla. */
    public record Hueco(int x, int y, boolean salida) {
    }

    /** Botones: VACIAR, en el secuenciador. */
    public static final int VACIAR = 0;

    // solo para dibujarla
    public int ticks = 0;

    protected MaquinaJurasica(BlockEntityType<?> t, BlockPos p, BlockState st, int capacidad, int entradas, int salidas) {
        super(t, p, st, capacidad, entradas, salidas);
    }

    public abstract List<Hueco> huecos();

    /** Lo que pone arriba a la derecha de la pantalla. */
    public abstract String estado();

    /** De 0 a 1, lo que lleva de lo que está haciendo. */
    public abstract float hecho();

    public void boton(Player p, int id) {
    }

    public ItemStack visto(int i) {
        return items.getStackInSlot(i);
    }

    @Override
    public void tick() {
        super.tick();
        if (level != null && level.isClientSide)
            ticks++;
    }

    @Override
    protected void alCambiarHueco(int i) {
        if (level != null && !level.isClientSide)
            sendData();
    }

    @Override
    protected void write(CompoundTag t, HolderLookup.Provider reg, boolean cliente) {
        super.write(t, reg, cliente);
        if (cliente) {
            ListTag l = new ListTag();
            for (int i = 0; i < items.getSlots(); i++)
                l.add(items.getStackInSlot(i).saveOptional(reg));
            t.put("Vistos", l);
        }
    }

    @Override
    protected void read(CompoundTag t, HolderLookup.Provider reg, boolean cliente) {
        super.read(t, reg, cliente);
        if (cliente) {
            ListTag l = t.getList("Vistos", Tag.TAG_COMPOUND);
            for (int i = 0; i < Math.min(l.size(), items.getSlots()); i++)
                items.setStackInSlot(i, ItemStack.parseOptional(reg, l.getCompound(i)));
        }
    }

    @Override
    public IItemHandler objetos() {
        return getItemHandler();
    }
}
