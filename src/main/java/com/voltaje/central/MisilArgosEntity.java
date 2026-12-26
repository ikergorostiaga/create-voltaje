package com.voltaje.central;

import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Los misiles de Argos: suben, se dan la vuelta y buscan a su blanco, pero giran despacio. Se pueden derribar. No rompen bloques. */
public class MisilArgosEntity extends Projectile {

    private static final int VIDA = 130;
    private int edad = 0, sube = 14;
    @Nullable
    private UUID presa;

    public MisilArgosEntity(EntityType<? extends MisilArgosEntity> type, Level level) {
        super(type, level);
        noPhysics = false;
    }

    public void lanzar(LivingEntity dueno, @Nullable LivingEntity presa, Vec3 sale, int espera) {
        setOwner(dueno);
        this.presa = presa == null ? null : presa.getUUID();
        sube += espera;
        setDeltaMovement(sale);
        mirar();
    }

    private void mirar() {
        Vec3 v = getDeltaMovement();
        if (v.lengthSqr() < 1e-6)
            return;
        setYRot((float) Math.toDegrees(Mth.atan2(v.x, v.z)));
        setXRot((float) Math.toDegrees(Mth.atan2(v.y, v.horizontalDistance())));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    public void tick() {
        super.tick();
        edad++;
        Vec3 v = getDeltaMovement();
        if (level() instanceof ServerLevel s) {
            if (edad < sube)
                v = v.scale(0.95);
            else {
                Entity e = presa == null ? null : s.getEntity(presa);
                Vec3 meta = e != null && e.isAlive() ? e.position().add(0, 0.5, 0) : position().add(v.x, -4, v.z);
                double rapido = Math.min(0.72, 0.3 + (edad - sube) * 0.03);
                Vec3 quiere = meta.subtract(position()).normalize(), va = v.normalize();
                // gira como mucho unos 8 grados por tick
                double cos = Mth.clamp(va.dot(quiere), -1, 1), a = Math.acos(cos), k = a < 0.14 ? 1 : 0.14 / a;
                Vec3 d = va.lerp(quiere, k);
                v = (d.lengthSqr() < 1e-4 ? va.add(0.1, 0, 0.1) : d).normalize().scale(rapido);
            }
            setDeltaMovement(v);
            hasImpulse = true;
            HitResult h = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
            if (h.getType() != HitResult.Type.MISS || edad > VIDA) {
                if (h.getType() != HitResult.Type.MISS)
                    setPos(h.getLocation());
                explotar(s);
                return;
            }
        } else {
            level().addParticle(ParticleTypes.SMOKE, getX(), getY(), getZ(), 0, 0, 0);
            level().addParticle(ParticleTypes.FLAME, getX() - v.x * 0.6, getY() - v.y * 0.6, getZ() - v.z * 0.6, -v.x * 0.1, -v.y * 0.1, -v.z * 0.1);
        }
        setPos(position().add(v));
        mirar();
    }

    @Override
    protected boolean canHitEntity(Entity e) {
        return super.canHitEntity(e) && !(e instanceof Enemy) && !(e instanceof ArgosEntity.Parte) && !(e instanceof MisilArgosEntity) && edad > 6;
    }

    private void explotar(ServerLevel s) {
        s.sendParticles(ParticleTypes.EXPLOSION, getX(), getY(), getZ(), 3, 0.4, 0.4, 0.4, 0);
        s.sendParticles(ParticleTypes.FLAME, getX(), getY(), getZ(), 14, 0.2, 0.2, 0.2, 0.12);
        s.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY(), getZ(), 10, 0.4, 0.4, 0.4, 0.03);
        s.playSound(null, getX(), getY(), getZ(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 1.6f, 1.2f + random.nextFloat() * 0.3f);
        Entity dueno = getOwner();
        for (LivingEntity e : s.getEntitiesOfClass(LivingEntity.class, new AABB(position(), position()).inflate(3), x -> !(x instanceof Enemy) && x.isAlive())) {
            double d = e.getBoundingBox().getCenter().distanceTo(position());
            if (d > 3)
                continue;
            e.hurt(dueno instanceof LivingEntity l ? damageSources().mobProjectile(this, l) : damageSources().generic(), (float) (9 * (1 - d / 4)));
            Vec3 f = e.position().subtract(position()).normalize().scale(0.35);
            e.push(f.x, 0.2, f.z);
            e.hurtMarked = true;
        }
        discard();
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    /** Con un golpe o una flecha revienta en el aire. */
    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (level() instanceof ServerLevel s && !isRemoved() && !(source.getEntity() instanceof Enemy))
            explotar(s);
        return true;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double d) {
        return d < 96 * 96;
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Edad", edad);
        if (presa != null)
            tag.putUUID("Presa", presa);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        edad = tag.getInt("Edad");
        presa = tag.hasUUID("Presa") ? tag.getUUID("Presa") : null;
    }
}
