package com.voltaje.defensa.granada;

import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import com.voltaje.defensa.Danos;
import com.voltaje.defensa.nucleo.Oleadas;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Lo que deja la granada de gravedad: un agujero negro pequeño que junta a los enemigos y al final estalla. */
public class PozoGravedadEntity extends Entity {

    public static final int DURA = 100;
    private static final double RADIO = 9;

    @Nullable
    private UUID dueno;

    public PozoGravedadEntity(EntityType<? extends PozoGravedadEntity> type, Level level) {
        super(type, level);
        noPhysics = true;
        setNoGravity(true);
    }

    void setDueno(@Nullable UUID id) {
        dueno = id;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel server)) {
            // polvo que cae hacia el centro
            for (int i = 0; i < 3; i++) {
                Vec3 d = new Vec3(random.nextGaussian(), random.nextGaussian(), random.nextGaussian()).normalize().scale(2.5 + random.nextDouble() * 2);
                level().addParticle(ParticleTypes.PORTAL, getX() + d.x * 0.1, getY() - 0.6 + d.y * 0.1, getZ() + d.z * 0.1, d.x, d.y, d.z);
            }
            return;
        }
        Vec3 c = position();
        for (LivingEntity e : server.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(RADIO), x -> x instanceof Enemy && x.isAlive())) {
            Vec3 d = c.subtract(e.getBoundingBox().getCenter());
            double lejos = d.length();
            if (lejos > RADIO + e.getBbWidth() / 2)
                continue;
            double fuerza = Oleadas.esJefe(e) ? 0.04 : 0.22;
            // cerca del centro ya no tira más: se quedan flotando juntos
            Vec3 v = lejos < 1 ? e.getDeltaMovement().scale(0.5) : e.getDeltaMovement().scale(0.7).add(d.scale(fuerza / lejos));
            e.setDeltaMovement(v.x, v.y + (Oleadas.esJefe(e) ? 0 : 0.06), v.z);
            e.hurtMarked = true;
            e.resetFallDistance();
            if (tickCount % 10 == 0 && lejos < 2.5)
                Danos.golpear(server, e, 1.5f, dueno);
        }
        if (tickCount >= DURA) {
            Danos.efectoExplosion(server, c, 0.6f);
            Danos.explosion(server, c, 4, 10, dueno);
            discard();
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }
}
