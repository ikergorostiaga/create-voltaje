package com.voltaje.espacio;

import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Las esferas que hacen las máquinas (de aire o de gravedad), por mundo. Las apunta cada máquina en cada tick, así que si se
 * apaga, se rompe o se descarga su trozo de mundo, desaparece sola al momento.
 */
public class Zonas {

    /** Una esfera: hasta dónde llega, un dato suyo y cuándo la apuntaron por última vez. */
    public record Zona(double radio, double valor, long visto) {
    }

    private final Map<Level, Map<BlockPos, Zona>> zonas = java.util.Collections.synchronizedMap(new WeakHashMap<>());

    public void apuntar(Level level, BlockPos pos, double radio, double valor) {
        zonas.computeIfAbsent(level, l -> new ConcurrentHashMap<>()).put(pos.immutable(), new Zona(radio, valor, level.getGameTime()));
    }

    public void quitar(Level level, BlockPos pos) {
        Map<BlockPos, Zona> m = zonas.get(level);
        if (m != null)
            m.remove(pos);
    }

    public boolean hay(Level level) {
        Map<BlockPos, Zona> m = zonas.get(level);
        return m != null && !m.isEmpty();
    }

    /** La esfera que hay en ese sitio (la de centro más cercano si hay varias), o null. */
    @Nullable
    public Zona en(Level level, Vec3 p) {
        Map<BlockPos, Zona> m = zonas.get(level);
        if (m == null || m.isEmpty())
            return null;
        long ahora = level.getGameTime();
        Zona mejor = null;
        double cerca = Double.MAX_VALUE;
        for (Map.Entry<BlockPos, Zona> e : m.entrySet()) {
            Zona z = e.getValue();
            if (Math.abs(ahora - z.visto) > 10) {
                m.remove(e.getKey());
                continue;
            }
            double d = e.getKey().getCenter().distanceToSqr(p);
            if (d <= z.radio * z.radio && d < cerca) {
                cerca = d;
                mejor = z;
            }
        }
        return mejor;
    }
}
