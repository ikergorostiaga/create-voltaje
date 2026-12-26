package com.voltaje.central;

import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Cosas que comparten los bichos y las trampas de la central abandonada. */
public final class Central {

    private static final String NUBE = "voltaje_radiactiva";
    /** Lo que radia estar dentro de una nube. */
    public static final float RADIA_NUBE = 2.4f;
    public static final DustParticleOptions VERDE = new DustParticleOptions(new Vector3f(0.5f, 1f, 0.2f), 1.6f);

    private Central() {
    }

    /** Una nube verde que radia: el traje antirradiación protege de ella. */
    public static void nube(ServerLevel s, Vec3 c, float radio, int ticks, @Nullable LivingEntity de) {
        AreaEffectCloud n = new AreaEffectCloud(s, c.x, c.y, c.z);
        n.setRadius(radio);
        n.setDuration(ticks);
        n.setWaitTime(5);
        n.setRadiusPerTick(-radio / ticks * 0.6f);
        n.setParticle(VERDE);
        n.addTag(NUBE);
        if (de != null)
            n.setOwner(de);
        s.addFreshEntity(n);
    }

    /** Lo que radian las nubes que tiene encima (solo se sabe en el servidor). */
    public static float deNubes(Level level, Vec3 p) {
        if (level.isClientSide)
            return 0;
        float r = 0;
        for (AreaEffectCloud n : level.getEntitiesOfClass(AreaEffectCloud.class, AABB.ofSize(p, 10, 5, 10), x -> x.getTags().contains(NUBE)))
            if (n.position().subtract(p).horizontalDistance() < n.getRadius() + 0.3)
                r = Math.max(r, RADIA_NUBE);
        return r;
    }
}
