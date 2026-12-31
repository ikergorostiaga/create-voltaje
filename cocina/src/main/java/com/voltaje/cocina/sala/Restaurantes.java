package com.voltaje.cocina.sala;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

/** Dónde hay cajas registradoras, para que los robots y las pantallas las encuentren sin buscar bloque a bloque. */
public final class Restaurantes {

    private static final Map<ResourceKey<Level>, Set<BlockPos>> SITIOS = new HashMap<>();

    private Restaurantes() {
    }

    static void apuntar(CajaBlockEntity c) {
        SITIOS.computeIfAbsent(c.getLevel().dimension(), k -> new HashSet<>()).add(c.getBlockPos().immutable());
    }

    public static void olvidar() {
        SITIOS.clear();
    }

    public static List<CajaBlockEntity> cerca(Level l, BlockPos p, int lejos) {
        List<CajaBlockEntity> hay = new ArrayList<>();
        Set<BlockPos> s = SITIOS.get(l.dimension());
        if (s == null)
            return hay;
        s.removeIf(q -> l.isLoaded(q) && !(l.getBlockEntity(q) instanceof CajaBlockEntity));
        for (BlockPos q : s)
            if (q.closerThan(p, lejos) && l.isLoaded(q) && l.getBlockEntity(q) instanceof CajaBlockEntity c)
                hay.add(c);
        return hay;
    }
}
