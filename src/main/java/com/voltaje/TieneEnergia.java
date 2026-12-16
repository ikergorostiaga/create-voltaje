package com.voltaje;

import net.neoforged.neoforge.energy.IEnergyStorage;

/** Un block entity que tiene una batería de FE. */
public interface TieneEnergia {
    IEnergyStorage getEnergyStorage();
}
