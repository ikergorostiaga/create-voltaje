package com.voltaje.enjambre.ser;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;

/** Cuánto se come de una vez: un bloque, una cara de tres por tres, una veta, un árbol entero o un túnel. */
public enum Devorar {
    UNO("uno", null, 1), AREA("area", Habilidad.AREA, 9), VETA("veta", Habilidad.VETA, 32), ARBOL("arbol", Habilidad.ARBOL, 180), TUNEL("tunel", Habilidad.TUNEL, 63);

    public static final Devorar[] TODOS = values();

    public final String id;
    @Nullable
    public final Habilidad habilidad;
    public final int tope;

    Devorar(String id, @Nullable Habilidad h, int tope) {
        this.id = id;
        this.habilidad = h;
        this.tope = tope;
    }

    public static Devorar de(Cuerpo c) {
        Devorar d = TODOS[Math.floorMod(c.modo, TODOS.length)];
        return d.sabido(c) ? d : UNO;
    }

    public boolean sabido(Cuerpo c) {
        return habilidad == null || c.sabe(habilidad);
    }

    public MutableComponent texto() {
        return Component.translatable("devorar.voltaje_enjambre." + id);
    }

    /** ¿Se lo puede comer? Lo que guarda cosas dentro o es una máquina, no; y lo irrompible, tampoco. */
    public static boolean comestible(BlockGetter l, BlockPos q, BlockState st) {
        return !st.isAir() && !st.hasBlockEntity() && st.getDestroySpeed(l, q) >= 0 && (st.getFluidState().isEmpty() || !st.getCollisionShape(l, q).isEmpty());
    }

    /** Los bloques que entran de una vez, empezando por el que se mira. */
    public List<BlockPos> zona(BlockGetter l, BlockPos q, Direction cara) {
        BlockState st = l.getBlockState(q);
        List<BlockPos> r = new ArrayList<>();
        switch (this) {
            case UNO -> r.add(q);
            case AREA, TUNEL -> {
                Direction.Axis e = cara.getAxis();
                float duro = Math.max(3, st.getDestroySpeed(l, q) * 1.5f);
                r.add(q);
                for (int f = 0; f < (this == TUNEL ? 7 : 1); f++)
                    for (int a = -1; a <= 1; a++)
                        for (int b = -1; b <= 1; b++) {
                            BlockPos x = q.relative(cara.getOpposite(), f).offset(e == Direction.Axis.X ? 0 : a, e == Direction.Axis.Y ? 0 : e == Direction.Axis.X ? a : b, e == Direction.Axis.Z ? 0 : b);
                            BlockState o = l.getBlockState(x);
                            if (!x.equals(q) && comestible(l, x, o) && o.getDestroySpeed(l, x) <= duro)
                                r.add(x);
                        }
            }
            case VETA, ARBOL -> {
                boolean arbol = this == ARBOL;
                if (arbol && !st.is(BlockTags.LOGS)) {
                    r.add(q);
                    return r;
                }
                Set<BlockPos> visto = new LinkedHashSet<>();
                Deque<BlockPos> cola = new ArrayDeque<>();
                visto.add(q);
                cola.add(q);
                while (!cola.isEmpty() && visto.size() < tope) {
                    BlockPos x = cola.poll();
                    boolean tronco = l.getBlockState(x).is(BlockTags.LOGS);
                    for (BlockPos n : BlockPos.betweenClosed(x.offset(-1, -1, -1), x.offset(1, 1, 1))) {
                        if (visto.size() >= tope || visto.contains(n))
                            continue;
                        BlockState o = l.getBlockState(n);
                        // de las hojas solo se pasa a otras hojas pegadas, para no saltar al árbol de al lado
                        boolean va = arbol ? tronco && o.is(BlockTags.LOGS) || o.is(BlockTags.LEAVES) && (tronco || n.distManhattan(x) == 1) && n.distManhattan(new BlockPos(q.getX(), n.getY(), q.getZ())) < 9 : o.is(st.getBlock());
                        if (va) {
                            BlockPos i = n.immutable();
                            visto.add(i);
                            cola.add(i);
                        }
                    }
                }
                r.addAll(visto);
            }
        }
        return r;
    }
}
