package com.voltaje.defensa.torreta;

import com.voltaje.defensa.Danos;
import com.voltaje.defensa.DefensaRegistro;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Torreta sónica: una onda que manda hacia atrás a todos los enemigos que tenga delante. */
public class SonicaBlockEntity extends TorretaBase {

    /** Coseno de la mitad del ángulo de la onda (unos 50 grados). */
    private static final double ANGULO = 0.64;
    private static final double EMPUJE = 1.7;

    public SonicaBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 60_000, 0);
    }

    @Override
    protected String nombre() {
        return "Torreta sónica";
    }

    @Override
    protected int radioBase() {
        return 10;
    }

    @Override
    protected int cadencia() {
        return 40;
    }

    @Override
    protected int fePorDisparo() {
        return 400;
    }

    @Override
    protected float danoBase() {
        return 2;
    }

    @Override
    protected void disparar(ServerLevel level, LivingEntity objetivo) {
        Vec3 p = pivote();
        Vec3 dir = objetivo.getBoundingBox().getCenter().subtract(p).normalize();
        int r = radio();
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(worldPosition).inflate(r),
                x -> x.isAlive() && (x == objetivo || x instanceof Enemy))) {
            Vec3 d = e.getBoundingBox().getCenter().subtract(p);
            if (e != objetivo && (d.lengthSqr() > r * r || d.normalize().dot(dir) < ANGULO || !seVe(e)))
                continue;
            Danos.golpear(level, e, dano(), getDueno());
            // a los más pesados (el Coloso) casi no los mueve
            double fuerza = EMPUJE * (1 - 0.85 * e.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));
            Vec3 h = d.multiply(1, 0, 1);
            h = h.lengthSqr() < 0.01 ? new Vec3(1, 0, 0) : h.normalize();
            e.setDeltaMovement(h.x * fuerza, 0.38 * Math.min(1, fuerza), h.z * fuerza);
            e.hurtMarked = true;
            if (e instanceof Mob m)
                m.getNavigation().stop();
            level.sendParticles(ParticleTypes.CLOUD, e.getX(), e.getY() + 0.2, e.getZ(), 6, 0.3, 0.1, 0.3, 0.05);
        }
        level.playSound(null, worldPosition, DefensaRegistro.SON_SONICA.get(), SoundSource.BLOCKS, 1.2f, 0.95f + level.random.nextFloat() * 0.1f);
    }
}
