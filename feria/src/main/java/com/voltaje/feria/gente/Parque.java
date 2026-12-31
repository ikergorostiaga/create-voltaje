package com.voltaje.feria.gente;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Las atracciones que hay cargadas: cada una se apunta sola mientras funciona, y la taquilla las busca aquí. */
public final class Parque {

    private static final Set<BlockEntity> TODAS = Collections.newSetFromMap(Collections.synchronizedMap(new WeakHashMap<>()));

    private Parque() {
    }

    public static void apuntar(BlockEntity b) {
        TODAS.add(b);
    }

    public static List<Atraccion> cerca(Level l, BlockPos p, double radio) {
        List<Atraccion> r = new ArrayList<>();
        synchronized (TODAS) {
            TODAS.removeIf(BlockEntity::isRemoved);
            for (BlockEntity b : TODAS)
                if (b instanceof Atraccion a && b.getLevel() == l && b.getBlockPos().distSqr(p) < radio * radio)
                    r.add(a);
        }
        r.sort(java.util.Comparator.comparingDouble(a -> ((BlockEntity) a).getBlockPos().distSqr(p)));
        return r;
    }
}
