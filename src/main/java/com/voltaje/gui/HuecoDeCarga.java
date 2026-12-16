package com.voltaje.gui;

import java.util.function.IntConsumer;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.items.ItemStackHandler;

/** Un hueco donde poner un objeto eléctrico (batería portátil, taladro...) para cargarlo. */
public class HuecoDeCarga extends ItemStackHandler {

    private final Runnable onChange;

    public HuecoDeCarga(Runnable onChange) {
        super(1);
        this.onChange = onChange;
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        return stack.getCapability(Capabilities.EnergyStorage.ITEM) != null;
    }

    @Override
    public int getSlotLimit(int slot) {
        return 1;
    }

    @Override
    protected void onContentsChanged(int slot) {
        onChange.run();
    }

    /**
     * Pasa energía de la máquina al objeto: como mucho {@code disponible} FE,
     * y llama a {@code gastar} con lo que el objeto haya aceptado. Devuelve cuánta ha pasado.
     */
    public int cargar(int disponible, IntConsumer gastar) {
        ItemStack stack = getStackInSlot(0);
        if (stack.isEmpty() || disponible <= 0)
            return 0;
        IEnergyStorage item = stack.getCapability(Capabilities.EnergyStorage.ITEM);
        if (item == null || !item.canReceive())
            return 0;
        int accepted = item.receiveEnergy(disponible, false);
        if (accepted > 0)
            gastar.accept(accepted);
        return accepted;
    }
}
