package com.voltaje.espacio.cohete;

import com.voltaje.espacio.VoltajeEspacio;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.server.level.ServerPlayer;

/** Da los logros de este mod que no salen de tener un objeto. */
public final class Logro {

    private Logro() {
    }

    public static void dar(ServerPlayer p, String nombre) {
        AdvancementHolder a = p.server.getAdvancements().get(VoltajeEspacio.rl(nombre));
        if (a != null)
            for (String c : p.getAdvancements().getOrStartProgress(a).getRemainingCriteria())
                p.getAdvancements().award(a, c);
    }
}
