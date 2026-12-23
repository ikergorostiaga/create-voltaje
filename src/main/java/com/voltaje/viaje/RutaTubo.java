package com.voltaje.viaje;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** Recorre los tubos desde una estación para saber a qué otras se puede llegar, y por dónde. */
public final class RutaTubo {

    /** Los tubos que mira como mucho, para no colgar el servidor con una red gigante. */
    private static final int MAX = 6000;

    /** Una estación a la que se puede ir: los sitios donde el camino gira (con la salida y la llegada) y los bloques que hay. */
    public record Destino(BlockPos pos, String nombre, int bloques, List<BlockPos> camino) {
    }

    private RutaTubo() {
    }

    public static List<Destino> destinos(Level level, BlockPos salida) {
        List<Destino> res = new ArrayList<>();
        Map<BlockPos, BlockPos> desde = new HashMap<>();
        ArrayDeque<BlockPos> cola = new ArrayDeque<>();
        cola.add(salida);
        desde.put(salida, salida);
        int vistos = 0;
        while (!cola.isEmpty() && vistos++ < MAX) {
            BlockPos p = cola.poll();
            BlockState st = level.getBlockState(p);
            if (!p.equals(salida) && level.getBlockEntity(p) instanceof EstacionTuboBlockEntity e)
                res.add(destino(p, e.getNombre(), desde, salida));
            for (Direction d : Direction.values()) {
                if (!TuboViajeBlock.seUne(st, d))
                    continue;
                BlockPos q = p.relative(d);
                if (desde.containsKey(q) || !TuboViajeBlock.seUne(level.getBlockState(q), d.getOpposite()))
                    continue;
                desde.put(q, p);
                cola.add(q);
            }
        }
        return res;
    }

    private static Destino destino(BlockPos fin, String nombre, Map<BlockPos, BlockPos> desde, BlockPos salida) {
        List<BlockPos> todo = new ArrayList<>();
        for (BlockPos p = fin; !p.equals(salida); p = desde.get(p))
            todo.add(0, p);
        todo.add(0, salida);
        List<BlockPos> camino = new ArrayList<>();
        camino.add(salida);
        for (int i = 1; i < todo.size() - 1; i++)
            if (!todo.get(i).subtract(todo.get(i - 1)).equals(todo.get(i + 1).subtract(todo.get(i))))
                camino.add(todo.get(i));
        camino.add(fin);
        return new Destino(fin, nombre, todo.size() - 1, camino);
    }
}
