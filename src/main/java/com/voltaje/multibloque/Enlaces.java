package com.voltaje.multibloque;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Qué controlador manda en cada pieza de un multibloque (para que las piezas le pasen la energía o las cosas). */
public final class Enlaces {

    private static final Map<Level, Map<BlockPos, BlockPos>> MAPA = new WeakHashMap<>();

    private Enlaces() {
    }

    public static void poner(Level level, Collection<BlockPos> piezas, BlockPos ctrl) {
        Map<BlockPos, BlockPos> m = MAPA.computeIfAbsent(level, l -> new HashMap<>());
        for (BlockPos p : piezas)
            m.put(p.immutable(), ctrl.immutable());
        for (BlockPos p : piezas)
            level.invalidateCapabilities(p);
    }

    public static void quitar(Level level, Collection<BlockPos> piezas, BlockPos ctrl) {
        Map<BlockPos, BlockPos> m = MAPA.get(level);
        if (m != null)
            for (BlockPos p : piezas)
                m.remove(p, ctrl);
        for (BlockPos p : piezas)
            if (level.isLoaded(p))
                level.invalidateCapabilities(p);
    }

    @Nullable
    public static <T> T controlador(@Nullable Level level, BlockPos pieza, Class<T> clase) {
        if (level == null)
            return null;
        Map<BlockPos, BlockPos> m = MAPA.get(level);
        BlockPos c = m == null ? null : m.get(pieza);
        if (c == null || !level.isLoaded(c))
            return null;
        BlockEntity be = level.getBlockEntity(c);
        return clase.isInstance(be) ? clase.cast(be) : null;
    }
}
