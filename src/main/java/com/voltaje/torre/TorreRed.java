package com.voltaje.torre;

import java.util.ArrayDeque;
import java.util.LinkedHashSet;
import java.util.Set;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/** Todas las torres unidas entre sí por cables colgantes (solo las que están cargadas). */
public class TorreRed {

    public static final int MAX_TORRES = 512;

    public static Set<BlockPos> get(Level level, BlockPos inicio) {
        Set<BlockPos> red = new LinkedHashSet<>();
        if (level == null)
            return red;
        ArrayDeque<BlockPos> cola = new ArrayDeque<>();
        red.add(inicio);
        cola.add(inicio);
        while (!cola.isEmpty() && red.size() < MAX_TORRES) {
            BlockPos p = cola.poll();
            if (!(level.getBlockEntity(p) instanceof TorreBlockEntity t))
                continue;
            for (BlockPos o : t.getEnlaces())
                if (!red.contains(o) && level.isLoaded(o) && level.getBlockEntity(o) instanceof TorreBlockEntity) {
                    red.add(o);
                    cola.add(o);
                }
        }
        return red;
    }
}
