package com.voltaje.multibloque;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Busca un multibloque en forma de caja hueca alrededor de un controlador. El controlador va en el centro
 * de una de las caras (no en un borde) mirando hacia fuera. Las paredes son bloques que cumplen
 * {@code pared}, y lo de dentro tiene que cumplir {@code dentro}.
 */
public final class Cuboide {

    public final BlockPos min, max;
    public final List<BlockPos> paredes;
    public final List<BlockPos> interior;
    public final String error;

    private Cuboide(BlockPos min, BlockPos max, List<BlockPos> paredes, List<BlockPos> interior, String error) {
        this.min = min;
        this.max = max;
        this.paredes = paredes;
        this.interior = interior;
        this.error = error;
    }

    public boolean ok() {
        return error.isEmpty();
    }

    public int ancho() {
        return max.getX() - min.getX() + 1;
    }

    public int alto() {
        return max.getY() - min.getY() + 1;
    }

    public int largo() {
        return max.getZ() - min.getZ() + 1;
    }

    private static Cuboide fallo(String e) {
        return new Cuboide(BlockPos.ZERO, BlockPos.ZERO, List.of(), List.of(), e);
    }

    private static String donde(BlockPos p) {
        return p.getX() + " " + p.getY() + " " + p.getZ();
    }

    public static Cuboide buscar(Level level, BlockPos ctrl, Direction fuera, int minTam, int maxTam,
            Predicate<BlockState> pared, Predicate<BlockState> dentro) {
        Direction in = fuera.getOpposite();
        if (pared.test(level.getBlockState(ctrl.relative(in))))
            return fallo("El controlador tiene que ir en el centro de una cara, no en un borde");
        // fondo
        int k = 1;
        while (k <= maxTam && !pared.test(level.getBlockState(ctrl.relative(in, k)))) {
            if (!dentro.test(level.getBlockState(ctrl.relative(in, k))))
                return fallo("Hay algo que no vale dentro, en " + donde(ctrl.relative(in, k)));
            k++;
        }
        if (k + 1 > maxTam)
            return fallo("Es demasiado grande (como mucho " + maxTam + " bloques por lado) o le falta la pared del fondo");
        // a lo ancho y a lo alto de la cara del controlador
        int[] extension = new int[6];
        for (Direction d : Direction.values()) {
            if (d.getAxis() == in.getAxis())
                continue;
            int j = 0;
            while (true) {
                BlockPos q = ctrl.relative(d, j + 1);
                if (!pared.test(level.getBlockState(q)))
                    return fallo("Falta pared en " + donde(q));
                j++;
                if (pared.test(level.getBlockState(q.relative(in))))
                    break;
                if (j >= maxTam)
                    return fallo("Es demasiado grande (como mucho " + maxTam + " bloques por lado)");
            }
            extension[d.ordinal()] = j;
        }
        // La caja es la más pequeña que tiene dentro el controlador, la pared del fondo y los cuatro extremos
        // de la cara. (Antes se perdía el fondo cuando el controlador miraba al sur, al este o hacia arriba.)
        BlockPos fondo = ctrl.relative(in, k);
        BlockPos min = minimo(ctrl, fondo), max = maximo(ctrl, fondo);
        for (Direction d : Direction.values())
            if (d.getAxis() != in.getAxis()) {
                BlockPos lejos = ctrl.relative(d, extension[d.ordinal()]);
                min = minimo(min, lejos);
                max = maximo(max, lejos);
            }
        int[] tam = { max.getX() - min.getX() + 1, max.getY() - min.getY() + 1, max.getZ() - min.getZ() + 1 };
        for (int t : tam) {
            if (t < minTam)
                return fallo("Es demasiado pequeño: tiene que ser de " + minTam + " bloques por lado como mínimo");
            if (t > maxTam)
                return fallo("Es demasiado grande: como mucho " + maxTam + " bloques por lado");
        }
        List<BlockPos> paredes = new ArrayList<>(), interior = new ArrayList<>();
        for (BlockPos p : BlockPos.betweenClosed(min, max)) {
            boolean borde = p.getX() == min.getX() || p.getX() == max.getX() || p.getY() == min.getY() || p.getY() == max.getY()
                    || p.getZ() == min.getZ() || p.getZ() == max.getZ();
            if (p.equals(ctrl))
                continue;
            BlockState st = level.getBlockState(p);
            if (borde) {
                if (!pared.test(st))
                    return fallo("Falta pared en " + donde(p));
                paredes.add(p.immutable());
            } else {
                if (!dentro.test(st))
                    return fallo("Hay algo que no vale dentro, en " + donde(p));
                interior.add(p.immutable());
            }
        }
        return new Cuboide(min, max, paredes, interior, "");
    }

    private static BlockPos minimo(BlockPos a, BlockPos b) {
        return new BlockPos(Math.min(a.getX(), b.getX()), Math.min(a.getY(), b.getY()), Math.min(a.getZ(), b.getZ()));
    }

    private static BlockPos maximo(BlockPos a, BlockPos b) {
        return new BlockPos(Math.max(a.getX(), b.getX()), Math.max(a.getY(), b.getY()), Math.max(a.getZ(), b.getZ()));
    }

    /** ¿Está p dentro de la caja (paredes incluidas)? */
    public boolean contiene(BlockPos p) {
        return p.getX() >= min.getX() && p.getX() <= max.getX() && p.getY() >= min.getY() && p.getY() <= max.getY()
                && p.getZ() >= min.getZ() && p.getZ() <= max.getZ();
    }

    @Nullable
    public static Direction haciaFuera(Cuboide c, BlockPos pared) {
        if (pared.getX() == c.min.getX()) return Direction.WEST;
        if (pared.getX() == c.max.getX()) return Direction.EAST;
        if (pared.getY() == c.min.getY()) return Direction.DOWN;
        if (pared.getY() == c.max.getY()) return Direction.UP;
        if (pared.getZ() == c.min.getZ()) return Direction.NORTH;
        if (pared.getZ() == c.max.getZ()) return Direction.SOUTH;
        return null;
    }
}
