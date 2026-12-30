package com.voltaje.jurasico;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.server.level.ServerPlayer;

/** Para dar los logros que no se consiguen cogiendo un objeto. */
public final class LogrosJurasico {

    private LogrosJurasico() {
    }

    /** El logro tiene que tener un criterio "hecho" con el disparador minecraft:impossible. */
    public static void dar(ServerPlayer p, String id) {
        AdvancementHolder a = p.server.getAdvancements().get(VoltajeJurasico.rl(id));
        if (a != null)
            p.getAdvancements().award(a, "hecho");
    }
}
