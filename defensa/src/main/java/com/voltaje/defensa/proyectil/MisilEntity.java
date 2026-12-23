package com.voltaje.defensa.proyectil;

import java.util.Comparator;
import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import com.voltaje.defensa.Danos;
import com.voltaje.defensa.torreta.AntiaereaBlockEntity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** El misil de la torreta antiaérea: sale hacia arriba y persigue a su objetivo hasta estallar a su lado. */
public class MisilEntity extends Projectile {

    private static final EntityDataAccessor<Integer> OBJETIVO = SynchedEntityData.defineId(MisilEntity.class, EntityDataSerializers.INT);
    private static final float RADIO = 3.5f;

    private float dano = 20;
    @Nullable
    private UUID dueno;

    public MisilEntity(EntityType<? extends MisilEntity> type, Level level) {
        super(type, level);
        setNoGravity(true);
    }

    public void lanzar(Vec3 desde, LivingEntity objetivo, float dano, @Nullable UUID dueno) {
        this.dano = dano;
        this.dueno = dueno;
        setPos(desde);
        entityData.set(OBJETIVO, objetivo.getId());
        Vec3 d = objetivo.getBoundingBox().getCenter().subtract(desde).normalize();
        setDeltaMovement(d.scale(0.4).add(0, 0.25, 0));
        girar();
        yRotO = getYRot();
        xRotO = getXRot();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(OBJETIVO, -1);
    }

    private void girar() {
        Vec3 v = getDeltaMovement();
        setYRot((float) Math.toDegrees(Math.atan2(v.x, v.z)));
        setXRot((float) Math.toDegrees(Math.atan2(v.y, v.horizontalDistance())));
    }

    @Override
    protected boolean canHitEntity(Entity e) {
        return e instanceof Enemy && e.isAlive();
    }

    @Override
    public void tick() {
        super.tick();
        Entity t = level().getEntity(entityData.get(OBJETIVO));
        if ((t == null || !t.isAlive()) && level() instanceof ServerLevel server) {
            t = server.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(24),
                    e -> e instanceof Enemy && AntiaereaBlockEntity.vuela(e)).stream()
                    .min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
            if (t != null)
                entityData.set(OBJETIVO, t.getId());
        }
        Vec3 v = getDeltaMovement();
        if (t != null && t.isAlive()) {
            double vel = Math.min(1.5, 0.45 + tickCount * 0.06);
            double giro = tickCount < 5 ? 0.05 : 0.35;
            Vec3 d = t.getBoundingBox().getCenter().subtract(position());
            if (d.lengthSqr() > 0.01) {
                Vec3 n = v.scale(1 - giro).add(d.normalize().scale(vel * giro));
                v = n.lengthSqr() < 1e-4 ? d.normalize().scale(vel) : n.normalize().scale(vel);
            }
            setDeltaMovement(v);
            if (d.length() < 1.3 + t.getBbWidth() / 2 && level() instanceof ServerLevel server) {
                estallar(server, position());
                return;
            }
        }
        HitResult hit = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
        if (level() instanceof ServerLevel server && (hit.getType() != HitResult.Type.MISS || tickCount > 160)) {
            estallar(server, hit.getType() != HitResult.Type.MISS ? hit.getLocation() : position());
            return;
        }
        setPos(position().add(v));
        girar();
        if (level().isClientSide) {
            Vec3 cola = position().subtract(v.normalize().scale(0.5));
            level().addParticle(ParticleTypes.FLAME, cola.x, cola.y, cola.z, -v.x * 0.1, -v.y * 0.1, -v.z * 0.1);
            level().addParticle(ParticleTypes.LARGE_SMOKE, cola.x, cola.y, cola.z, 0, 0, 0);
        }
    }

    private void estallar(ServerLevel server, Vec3 c) {
        Danos.explosion(server, c, RADIO, dano, dueno);
        Danos.efectoExplosion(server, c, 1.2f);
        discard();
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double d) {
        return d < 160 * 160;
    }
}
