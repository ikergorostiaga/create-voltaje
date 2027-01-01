package com.voltaje.enjambre.client;

import net.minecraft.client.Minecraft;

/** Abre las pantallas que pide el servidor. */
public final class PantallasEnjambre {

    private PantallasEnjambre() {
    }

    public static void elegir() {
        Minecraft.getInstance().setScreen(new ElegirScreen());
    }

    public static void nido(net.minecraft.core.BlockPos q) {
        Minecraft.getInstance().setScreen(new NidoScreen(q));
    }
}
