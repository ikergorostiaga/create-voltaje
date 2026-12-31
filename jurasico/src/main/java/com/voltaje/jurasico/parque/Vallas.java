package com.voltaje.jurasico.parque;

import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;

import org.jetbrains.annotations.Nullable;

import com.voltaje.jurasico.dino.DinoEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;

/** Lo que los dinosaurios saben de su recinto: dónde hay comida y qué valla se ha quedado sin corriente. */
public final class Vallas {

    /** Los postes y comederos que hay cargados, con la hora a la que se apuntaron por última vez. */
    private static final Map<Level, Map<BlockPos, Long>> POSTES = new WeakHashMap<>(), COMEDEROS = new WeakHashMap<>();

    private Vallas() {
    }

    static void apuntarPoste(Level l, BlockPos p) {
        POSTES.computeIfAbsent(l, x -> new HashMap<>()).put(p.immutable(), l.getGameTime());
    }

    static void apuntarComedero(Level l, BlockPos p) {
        COMEDEROS.computeIfAbsent(l, x -> new HashMap<>()).put(p.immutable(), l.getGameTime());
    }

    private static Iterable<BlockPos> cerca(Map<Level, Map<BlockPos, Long>> todos, Level l, BlockPos de, int lejos) {
        Map<BlockPos, Long> m = todos.get(l);
        if (m == null)
            return java.util.List.of();
        m.values().removeIf(t -> t < l.getGameTime() - 100);
        return m.keySet().stream().filter(p -> p.closerThan(de, lejos)).sorted(java.util.Comparator.comparingDouble(p -> p.distSqr(de))).toList();
    }

    /** El comedero más cercano que tenga algo que le guste. */
    @Nullable
    public static BlockPos comedero(Level l, BlockPos de, int lejos, DinoEntity d) {
        for (BlockPos p : cerca(COMEDEROS, l, de, lejos))
            if (l.getBlockEntity(p) instanceof ComederoBlockEntity c && c.tiene(d))
                return p;
        return null;
    }

    public static boolean hayComedero(Level l, @Nullable BlockPos p) {
        return p != null && l.getBlockEntity(p) instanceof ComederoBlockEntity;
    }

    /** Le da un bocado del comedero. Devuelve si ahí había un comedero. */
    public static boolean servir(Level l, BlockPos p, DinoEntity d) {
        if (!(l.getBlockEntity(p) instanceof ComederoBlockEntity c))
            return false;
        c.servir(d);
        return true;
    }

    /** El centro del tramo más cercano sin corriente (y sin romper todavía). */
    @Nullable
    public static BlockPos muerta(Level l, BlockPos de, int lejos) {
        for (BlockPos p : cerca(POSTES, l, de, lejos))
            if (l.getBlockEntity(p) instanceof PosteBlockEntity x && !x.viva())
                for (Direction d : PosteBlockEntity.LADOS)
                    if (x.largo(d) > 1 && !x.roto(d))
                        return p.relative(d, x.largo(d) / 2);
        return null;
    }

    @Nullable
    private static PosteBlockEntity dueno(Level l, BlockPos cable) {
        for (Direction d : PosteBlockEntity.LADOS)
            for (int i = 1; i <= PosteBlockEntity.LEJOS; i++)
                if (l.getBlockEntity(cable.relative(d, -i)) instanceof PosteBlockEntity x)
                    if (x.largo(d) > i)
                        return x;
                    else
                        break;
        return null;
    }

    public static boolean sigueMuerta(Level l, BlockPos cable) {
        PosteBlockEntity x = dueno(l, cable);
        return x != null && !x.viva() && l.getBlockState(cable).getBlock() instanceof CableVallaBlock;
    }

    /** Un dinosaurio se la lleva por delante. */
    public static void reventar(Level l, BlockPos cable) {
        PosteBlockEntity x = dueno(l, cable);
        if (x != null && l.getBlockState(cable).getBlock() instanceof CableVallaBlock)
            x.romper(l.getBlockState(cable).getValue(CableVallaBlock.EJE) == Direction.Axis.X ? Direction.EAST : Direction.SOUTH);
    }
}
