package com.voltaje.enjambre.client;

import com.voltaje.enjambre.base.EdificioBlockEntity;
import com.voltaje.enjambre.base.FabricaBlockEntity;
import com.voltaje.enjambre.red.Red;

import net.minecraft.client.Minecraft;

/** Abre las pantallas que pide el servidor. */
public final class PantallasEnjambre {

    private PantallasEnjambre() {
    }

    public static void elegir() {
        Minecraft.getInstance().setScreen(new ElegirScreen());
    }

    public static void nido(net.minecraft.core.BlockPos q) {
        Minecraft mc = Minecraft.getInstance();
        var be = mc.level == null ? null : mc.level.getBlockEntity(q);
        mc.setScreen(be instanceof FabricaBlockEntity ? new FabricaScreen(q) : be instanceof com.voltaje.enjambre.base.HormigueroBlockEntity ? new HormigueroScreen(q) : be instanceof EdificioBlockEntity ? new EdificioScreen(q) : new NidoScreen(q));
    }

    /** Lo que hay en la despensa del nido que se está mirando. */
    public static void base(Red.Base b) {
        if (Minecraft.getInstance().screen instanceof NidoScreen s)
            s.base(b);
    }
}
