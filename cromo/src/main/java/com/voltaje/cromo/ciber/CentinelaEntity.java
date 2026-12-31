package com.voltaje.cromo.ciber;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** El ojo que flota: da vueltas alrededor de ti y dispara tres pulsos seguidos. Se le pone el ojo al rojo antes de disparar. */
public class CentinelaEntity extends ProgramaMalo {

    /** Los ticks que le faltan para disparar (0 si no está cargando). */
    private static final EntityDataAccessor<Boolean> CARGA = SynchedEntityData.defineId(CentinelaEntity.class, EntityDataSerializers.BOOLEAN);
    private int espera = 50, sentido = 1;

    public CentinelaEntity(EntityType<? extends CentinelaEntity> type, Level level) {
        super(type, level);
        setNoGravity(true);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(CARGA, false);
    }

    public boolean cargando() {
        return entityData.get(CARGA);
    }

    @Override
    protected double[] vidas() {
        return new double[] { 14, 20, 27, 35 };
    }

    @Override
    protected double[] danos() {
        return new double[] { 2.5, 3, 4, 5 };
    }

    @Override
    public int color() {
        return 0xFF4FD8;
    }

    @Override
    public void travel(Vec3 v) {
        // vuela a su aire: nada lo frena menos él mismo
        if (isControlledByLocalInstance()) {
            move(net.minecraft.world.entity.MoverType.SELF, getDeltaMovement());
            setDeltaMovement(getDeltaMovement().scale(0.9));
        }
        calculateEntityAnimation(false);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        LivingEntity t = getTarget();
        if (t == null || !t.isAlive()) {
            entityData.set(CARGA, false);
            return;
        }
        if (random.nextInt(120) == 0 || horizontalCollision)
            sentido = -sentido;
        Vec3 d = position().subtract(t.position());
        double a = Math.atan2(d.z, d.x) + sentido * 0.35, r = 7.5;
        Vec3 ir = t.position().add(Math.cos(a) * r, 3 + Math.sin(tickCount * 0.07) * 0.8, Math.sin(a) * r).subtract(position());
        double l = ir.length();
        if (l > 0.3)
            setDeltaMovement(getDeltaMovement().add(ir.scale(Math.min(0.045, l * 0.03) / l)));
        Vec3 mira = t.getEyePosition().subtract(getEyePosition());
        setYRot((float) (Mth.atan2(mira.z, mira.x) * Mth.RAD_TO_DEG) - 90);
        setXRot((float) -(Mth.atan2(mira.y, mira.horizontalDistance()) * Mth.RAD_TO_DEG));
        yHeadRot = yBodyRot = getYRot();
        espera--;
        entityData.set(CARGA, espera < 14 && espera > -9);
        if (espera <= 0) {
            if (espera % 4 == 0 && hasLineOfSight(t))
                PulsoEntity.disparar(this, t, (float) getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE), 0.05);
            if (espera <= -8)
                espera = 55 + random.nextInt(35);
        }
    }

    @Override
    public boolean causeFallDamage(float d, float m, DamageSource s) {
        return false;
    }

    @Override
    public void knockback(double f, double x, double z) {
        super.knockback(f * 1.4, x, z);
    }

    @Override
    public boolean isPushable() {
        return true;
    }

    @Override
    protected void doPush(Entity e) {
    }
}
