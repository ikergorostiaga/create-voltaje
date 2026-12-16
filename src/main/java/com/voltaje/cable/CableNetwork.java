package com.voltaje.cable;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;

/**
 * Recuerda qué cables están unidos entre sí, para no tener que buscarlos cada tick.
 * Cuando se pone o se quita un cable, se olvida todo y se vuelve a calcular cuando haga falta.
 */
public class CableNetwork {

    /** Máximo de cables en una misma red (para que una red gigante no ralentice el juego). */
    public static final int MAX_CABLES = 4096;

    private static final Map<Level, Map<BlockPos, Set<BlockPos>>> CACHE = new WeakHashMap<>();

    public static void invalidate(Level level) {
        CACHE.remove(level);
    }

    /** Todos los cables conectados al cable que hay en {@code start}. */
    public static Set<BlockPos> get(Level level, BlockPos start) {
        Map<BlockPos, Set<BlockPos>> byPos = CACHE.computeIfAbsent(level, l -> new HashMap<>());
        Set<BlockPos> known = byPos.get(start);
        if (known != null)
            return known;

        Set<BlockPos> network = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        queue.add(start.immutable());
        network.add(start.immutable());
        while (!queue.isEmpty() && network.size() < MAX_CABLES) {
            BlockPos current = queue.poll();
            for (Direction d : Direction.values()) {
                BlockPos next = current.relative(d);
                if (network.contains(next) || !level.isLoaded(next))
                    continue;
                if (level.getBlockState(next).getBlock() instanceof CableBlock) {
                    network.add(next);
                    queue.add(next);
                }
            }
        }
        for (BlockPos p : network)
            byPos.put(p, network);
        return network;
    }
}
