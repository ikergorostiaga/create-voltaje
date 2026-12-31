package com.voltaje.cocina.client;

import com.voltaje.cocina.carta.Puesto;
import com.voltaje.cocina.fogon.FuegoBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

/** El vapor, las burbujas y el humo de los fogones (solo en el cliente). */
public final class Humos {

    private Humos() {
    }

    public static void fuego(FuegoBlockEntity be) {
        Level l = be.getLevel();
        RandomSource r = l.random;
        BlockPos p = be.getBlockPos();
        Puesto que = be.puesto();
        if (be.quemado()) {
            if (r.nextInt(5) == 0)
                l.addParticle(ParticleTypes.LARGE_SMOKE, p.getX() + 0.3 + r.nextDouble() * 0.4, p.getY() + 1.2, p.getZ() + 0.3 + r.nextDouble() * 0.4, 0, 0.03, 0);
            return;
        }
        if (!be.enMarcha() || be.receta == null || que == null)
            return;
        double x = p.getX() + 0.35 + r.nextDouble() * 0.3, z = p.getZ() + 0.35 + r.nextDouble() * 0.3;
        switch (que) {
            case OLLA -> {
                if (r.nextInt(4) == 0)
                    l.addParticle(ParticleTypes.CLOUD, x, p.getY() + 1.5, z, 0, 0.05, 0);
                if (r.nextInt(3) == 0)
                    l.addParticle(ParticleTypes.BUBBLE_POP, x, p.getY() + 1.42, z, 0, 0.01, 0);
            }
            case SARTEN -> {
                if (r.nextInt(7) == 0)
                    l.addParticle(ParticleTypes.CLOUD, x, p.getY() + 1.2, z, 0, 0.04, 0);
                if (r.nextInt(12) == 0)
                    l.addParticle(ParticleTypes.SMALL_FLAME, x, p.getY() + 1.02, z, 0, 0.01, 0);
            }
            case FREIDORA -> {
                if (!be.hecho() && r.nextInt(2) == 0)
                    l.addParticle(ParticleTypes.BUBBLE_POP, x, p.getY() + 0.98, z, 0, 0.02, 0);
                if (r.nextInt(9) == 0)
                    l.addParticle(ParticleTypes.CLOUD, x, p.getY() + 1.1, z, 0, 0.04, 0);
            }
            case HORNO -> {
                if (r.nextInt(6) == 0)
                    l.addParticle(ParticleTypes.SMOKE, p.getX() + 0.5, p.getY() + 1.55, p.getZ() + 0.5, 0, 0.04, 0);
            }
            default -> {
            }
        }
    }
}
