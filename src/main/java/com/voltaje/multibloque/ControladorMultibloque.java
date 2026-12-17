package com.voltaje.multibloque;

import org.jetbrains.annotations.Nullable;

import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;

/** Lo que un controlador deja usar a través de sus paredes (tuberías, embudos, cables...). */
public interface ControladorMultibloque {
    @Nullable
    default IItemHandler objetos() {
        return null;
    }

    @Nullable
    default IFluidHandler fluidos() {
        return null;
    }

    @Nullable
    default IEnergyStorage energia() {
        return null;
    }
}
