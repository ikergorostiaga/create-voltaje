package com.voltaje.enjambre.base;

import java.util.Arrays;
import java.util.PriorityQueue;

import it.unimi.dsi.fastutil.longs.Long2FloatOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** El rastro que siguen las hormigas de un sitio a otro: pegadas al suelo, a las paredes y a los techos. */
public final class Rastro {

    private static final int MAXIMO = 9_000;

    private record Nodo(long donde, float total) {
    }

    private Rastro() {
    }

    /** El mundo de las ayudas con dibujos dice que no tiene nada cargado. */
    private static boolean hay(Level l, BlockPos q) {
        return !(l instanceof net.minecraft.server.level.ServerLevel) || l.isLoaded(q);
    }

    /** ¿Cabe una hormiga ahí? */
    public static boolean libre(Level l, BlockPos q) {
        if (!hay(l, q))
            return false;
        BlockState st = l.getBlockState(q);
        return st.getFluidState().isEmpty() && st.getCollisionShape(l, q).isEmpty();
    }

    private static boolean firme(Level l, BlockPos q) {
        return hay(l, q) && !l.getBlockState(q).getCollisionShape(l, q).isEmpty();
    }

    /** Lo que cuesta andar por ahí: poco por el suelo, más por una pared o un techo, y nada si no hay dónde agarrarse. */
    private static float agarre(Level l, BlockPos q) {
        if (firme(l, q.below()))
            return 1;
        for (Direction d : Direction.values())
            if (firme(l, q.relative(d)))
                return d == Direction.UP ? 2.2f : 1.5f;
        // al dar la vuelta a una esquina se queda un momento sin nada al lado
        for (Direction a : Direction.values())
            for (Direction b : Direction.values())
                if (a.getAxis().ordinal() < b.getAxis().ordinal() && firme(l, q.relative(a).relative(b)))
                    return 1.7f;
        return -1;
    }

    /** ¿Se puede seguir andando por él? */
    public static boolean sirve(Level l, long[] por) {
        for (long k : por)
            if (!libre(l, BlockPos.of(k)))
                return false;
        return por.length > 0;
    }

    /** Del lado de un bloque al lado de otro, sin alejarse del centro más de la cuenta. Vacío si no hay manera. */
    public static long[] busca(Level l, BlockPos a, BlockPos b, BlockPos centro, int lejos) {
        Long2FloatOpenHashMap coste = new Long2FloatOpenHashMap();
        coste.defaultReturnValue(Float.MAX_VALUE);
        Long2LongOpenHashMap padre = new Long2LongOpenHashMap();
        LongOpenHashSet vistos = new LongOpenHashSet(), metas = new LongOpenHashSet();
        PriorityQueue<Nodo> cola = new PriorityQueue<>((x, y) -> Float.compare(x.total, y.total));
        for (Direction d : Direction.values())
            if (libre(l, b.relative(d)))
                metas.add(b.relative(d).asLong());
        if (metas.isEmpty())
            return new long[0];
        for (Direction d : Direction.values()) {
            BlockPos q = a.relative(d);
            if (!libre(l, q))
                continue;
            long k = q.asLong();
            coste.put(k, 0);
            padre.put(k, k);
            cola.add(new Nodo(k, falta(q, b)));
        }
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        while (!cola.isEmpty() && vistos.size() < MAXIMO) {
            long k = cola.poll().donde;
            if (!vistos.add(k))
                continue;
            if (metas.contains(k))
                return camino(padre, k);
            BlockPos q = BlockPos.of(k);
            float c = coste.get(k);
            for (int dx = -1; dx <= 1; dx++)
                for (int dy = -1; dy <= 1; dy++)
                    for (int dz = -1; dz <= 1; dz++) {
                        int n = Math.abs(dx) + Math.abs(dy) + Math.abs(dz);
                        if (n == 0 || n == 3 || n == 2 && dy != 0)
                            continue;
                        m.set(q.getX() + dx, q.getY() + dy, q.getZ() + dz);
                        long s = m.asLong();
                        if (vistos.contains(s) || Math.abs(m.getX() - centro.getX()) > lejos || Math.abs(m.getY() - centro.getY()) > lejos || Math.abs(m.getZ() - centro.getZ()) > lejos || !libre(l, m))
                            continue;
                        // en diagonal solo si no roza ninguna esquina
                        if (n == 2 && (!libre(l, q.offset(dx, 0, 0)) || !libre(l, q.offset(0, 0, dz))))
                            continue;
                        float g = agarre(l, m);
                        if (g < 0)
                            continue;
                        float v = c + g * (n == 2 ? 1.42f : 1);
                        if (v >= coste.get(s))
                            continue;
                        coste.put(s, v);
                        padre.put(s, k);
                        cola.add(new Nodo(s, v + falta(m, b)));
                    }
        }
        return new long[0];
    }

    private static float falta(BlockPos q, BlockPos b) {
        int x = Math.abs(q.getX() - b.getX()), y = Math.abs(q.getY() - b.getY()), z = Math.abs(q.getZ() - b.getZ());
        return Math.max(x, z) + 0.42f * Math.min(x, z) + y - 1;
    }

    private static long[] camino(Long2LongOpenHashMap padre, long k) {
        LongArrayList l = new LongArrayList();
        while (true) {
            l.add(k);
            long p = padre.get(k);
            if (p == k)
                break;
            k = p;
        }
        long[] s = l.toLongArray();
        for (int i = 0, j = s.length - 1; i < j; i++, j--) {
            long t = s[i];
            s[i] = s[j];
            s[j] = t;
        }
        return Arrays.copyOf(s, s.length);
    }

    /** Hacia dónde está lo que pisa en ese sitio. */
    public static Direction pisa(Level l, BlockPos q, Direction antes) {
        if (firme(l, q.below()))
            return Direction.DOWN;
        if (antes != null && firme(l, q.relative(antes)))
            return antes;
        for (Direction d : Direction.values())
            if (firme(l, q.relative(d)))
                return d;
        return antes == null ? Direction.DOWN : antes;
    }
}
