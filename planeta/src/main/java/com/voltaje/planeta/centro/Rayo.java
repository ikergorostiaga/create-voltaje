package com.voltaje.planeta.centro;

import java.util.ArrayList;
import java.util.List;

import com.voltaje.planeta.VoltajePlaneta;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Un rayo de luz que rebota en los cristales. El servidor (para el daño) y el juego del jugador (para dibujarlo) hacen la misma cuenta. */
public final class Rayo {

    /** Los bloques en los que rebota. */
    public static final TagKey<Block> REFLEJA = TagKey.create(Registries.BLOCK, VoltajePlaneta.rl("refleja"));
    public static final int REBOTES = 5;
    private static final double LARGO = 46;

    private Rayo() {
    }

    /** Los puntos por los que pasa: donde sale, donde rebota y donde acaba. */
    public static List<Vec3> camino(Level l, Entity de, Vec3 desde, Vec3 hacia) {
        List<Vec3> p = new ArrayList<>();
        p.add(desde);
        Vec3 d = hacia.normalize();
        double queda = LARGO * 1.8;
        for (int i = 0; i <= REBOTES && queda > 0.5; i++) {
            Vec3 a = p.get(p.size() - 1), b = a.add(d.scale(Math.min(LARGO, queda)));
            BlockHitResult h = l.clip(new ClipContext(a, b, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, de));
            if (h.getType() == HitResult.Type.MISS) {
                p.add(b);
                break;
            }
            Vec3 q = h.getLocation();
            queda -= q.distanceTo(a);
            Vec3 n = Vec3.atLowerCornerOf(h.getDirection().getNormal());
            // un poco hacia fuera, para que el siguiente tramo no empiece dentro del bloque
            p.add(q.add(n.scale(0.02)));
            if (!l.getBlockState(h.getBlockPos()).is(REFLEJA))
                break;
            d = d.subtract(n.scale(2 * d.dot(n)));
        }
        return p;
    }
}
