package com.voltaje.cromo;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.server.level.ServerPlayer;

/** Para dar los logros que no se consiguen cogiendo un objeto. */
public final class LogrosCromo {

    private LogrosCromo() {
    }

    public static void dar(net.minecraft.world.entity.LivingEntity e, String id) {
        if (e instanceof ServerPlayer p)
            dar(p, id);
    }

    /** El logro tiene que tener un criterio "hecho" con el disparador minecraft:impossible. */
    public static void dar(ServerPlayer p, String id) {
        AdvancementHolder a = p.server.getAdvancements().get(VoltajeCromo.rl(id));
        if (a != null)
            p.getAdvancements().award(a, "hecho");
    }
}
