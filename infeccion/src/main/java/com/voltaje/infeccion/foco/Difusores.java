package com.voltaje.infeccion.foco;

import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/** Los difusores que están echando cura ahora mismo: donde llegan, la infección no crece. */
public final class Difusores {

    private record Zona(int radio, long hasta) {
    }

    private static final Map<Level, Map<BlockPos, Zona>> ZONAS = new WeakHashMap<>();

    private Difusores() {
    }

    /** Lo llama el difusor cada poco: si deja de llamar, a los dos segundos ya no cuenta. */
    public static void avisar(Level l, BlockPos p, int radio) {
        ZONAS.computeIfAbsent(l, x -> new HashMap<>()).put(p.immutable(), new Zona(radio, l.getGameTime() + 40));
    }

    public static boolean cubre(Level l, BlockPos p) {
        Map<BlockPos, Zona> m = ZONAS.get(l);
        if (m == null || m.isEmpty())
            return false;
        long t = l.getGameTime();
        m.values().removeIf(z -> z.hasta < t);
        for (var e : m.entrySet())
            if (e.getKey().distSqr(p) <= e.getValue().radio * e.getValue().radio)
                return true;
        return false;
    }
}
