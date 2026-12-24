package com.voltaje.espacio;

import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;

import org.jetbrains.annotations.Nullable;

import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Los sitios donde hacen efecto las máquinas (de aire o de gravedad), por mundo: una esfera, o unos bloques sueltos. Los apunta
 * cada máquina en cada tick, así que si se apaga, se rompe o se descarga su trozo de mundo, desaparecen solos al momento.
 */
public class Zonas {

    /** Una zona: hasta dónde llega (o qué bloques son, y la caja donde caben), un dato suyo y cuándo la apuntaron por última vez. */
    public record Zona(double radio, double valor, long visto, @Nullable LongSet celdas, @Nullable AABB caja) {

        boolean tiene(Level level, BlockPos centro, Vec3 p) {
            if (celdas == null)
                return centro.getCenter().distanceToSqr(p) <= radio * radio;
            if (caja == null || !caja.inflate(1).contains(p))
                return false;
            BlockPos b = BlockPos.containing(p);
            if (celdas.contains(b.asLong()))
                return true;
            // dentro de un bloque que no llena su hueco (la cabeza rozando un cable) vale el aire de al lado
            for (Direction d : Direction.values())
                if (celdas.contains(BlockPos.offset(b.asLong(), d)))
                    return level.isLoaded(b) && !level.getBlockState(b).isAir();
            return false;
        }

        boolean cerca(BlockPos centro, Vec3 p, double margen) {
            return celdas == null ? centro.getCenter().distanceToSqr(p) <= radio * radio : caja != null && caja.inflate(margen).contains(p);
        }
    }

    private final Map<Level, Map<BlockPos, Zona>> zonas = java.util.Collections.synchronizedMap(new WeakHashMap<>());

    /** Una esfera. */
    public void apuntar(Level level, BlockPos pos, double radio, double valor) {
        poner(level, pos, new Zona(radio, valor, level.getGameTime(), null, null));
    }

    /** Unos bloques sueltos, con la caja donde caben. */
    public void apuntar(Level level, BlockPos pos, LongSet celdas, @Nullable AABB caja, double valor) {
        poner(level, pos, new Zona(0, valor, level.getGameTime(), celdas, caja));
    }

    private void poner(Level level, BlockPos pos, Zona z) {
        zonas.computeIfAbsent(level, l -> new ConcurrentHashMap<>()).put(pos.immutable(), z);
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

    /** La zona que hay en ese sitio (la de centro más cercano si hay varias), o null. */
    @Nullable
    public Zona en(Level level, Vec3 p) {
        Map<BlockPos, Zona> m = vivas(level);
        Zona mejor = null;
        double cerca = Double.MAX_VALUE;
        for (Map.Entry<BlockPos, Zona> e : m.entrySet()) {
            double d = e.getKey().getCenter().distanceToSqr(p);
            if (d < cerca && e.getValue().tiene(level, e.getKey(), p)) {
                cerca = d;
                mejor = e.getValue();
            }
        }
        return mejor;
    }

    /** Si ese sitio está dentro de una esfera, o a menos de esa distancia de una habitación. */
    public boolean cerca(Level level, Vec3 p, double margen) {
        for (Map.Entry<BlockPos, Zona> e : vivas(level).entrySet())
            if (e.getValue().cerca(e.getKey(), p, margen))
                return true;
        return false;
    }

    /** Si ese bloque es de alguna de las zonas hechas de bloques. */
    public boolean conBloque(Level level, long celda) {
        for (Zona z : vivas(level).values())
            if (z.celdas != null && z.celdas.contains(celda))
                return true;
        return false;
    }

    /** Las del mundo, sin las que ya no apunta nadie. */
    private Map<BlockPos, Zona> vivas(Level level) {
        Map<BlockPos, Zona> m = zonas.get(level);
        if (m == null || m.isEmpty())
            return Map.of();
        long ahora = level.getGameTime();
        m.values().removeIf(z -> Math.abs(ahora - z.visto) > 10);
        return m;
    }

    /** La caja donde caben esos bloques, o null si no hay ninguno. */
    @Nullable
    public static AABB caja(LongSet celdas) {
        if (celdas.isEmpty())
            return null;
        int x0 = Integer.MAX_VALUE, y0 = x0, z0 = x0, x1 = Integer.MIN_VALUE, y1 = x1, z1 = x1;
        for (LongIterator it = celdas.iterator(); it.hasNext();) {
            long c = it.nextLong();
            int x = BlockPos.getX(c), y = BlockPos.getY(c), z = BlockPos.getZ(c);
            x0 = Math.min(x0, x);
            y0 = Math.min(y0, y);
            z0 = Math.min(z0, z);
            x1 = Math.max(x1, x);
            y1 = Math.max(y1, y);
            z1 = Math.max(z1, z);
        }
        return new AABB(x0, y0, z0, x1 + 1, y1 + 1, z1 + 1);
    }
}
