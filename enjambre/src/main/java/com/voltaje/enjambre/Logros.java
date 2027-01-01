package com.voltaje.enjambre;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

/** Para dar los logros que no se consiguen cogiendo un objeto. */
public final class Logros {

    private Logros() {
    }

    /** El logro tiene que tener un criterio "hecho" con el disparador minecraft:impossible. */
    public static void dar(Entity e, String id) {
        if (!(e instanceof ServerPlayer p))
            return;
        AdvancementHolder a = p.server.getAdvancements().get(VoltajeEnjambre.rl(id));
        if (a != null)
            p.getAdvancements().award(a, "hecho");
    }
}
