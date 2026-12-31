package com.voltaje.planeta.desastre;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** La cresta de la ola, que es lo que se ve venir. El agua de detrás la pone el tsunami. */
public class OlaEntity extends Entity {

    private static final EntityDataAccessor<Integer> ANCHO = SynchedEntityData.defineId(OlaEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> ALTO = SynchedEntityData.defineId(OlaEntity.class, EntityDataSerializers.FLOAT);

    public float alto = 0, altoAntes = 0;
    private int lerp = 0;
    private double lerpX, lerpY, lerpZ;

    public OlaEntity(EntityType<? extends OlaEntity> t, Level l) {
        super(t, l);
        noPhysics = true;
        setNoGravity(true);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        b.define(ANCHO, 60);
        b.define(ALTO, 0f);
    }

    public int ancho() {
        return entityData.get(ANCHO);
    }

    public void poner(Vec3 donde, int ancho, float alto) {
        setPos(donde);
        entityData.set(ANCHO, ancho);
        entityData.set(ALTO, alto);
        sigue = tickCount;
    }

    private int sigue = 0;

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide) {
            // si nadie la lleva, sobra
            if (tickCount - sigue > 40)
                discard();
            return;
        }
        if (lerp > 0) {
            setPos(getX() + (lerpX - getX()) / lerp, getY() + (lerpY - getY()) / lerp, getZ() + (lerpZ - getZ()) / lerp);
            lerp--;
        }
        altoAntes = alto;
        alto += (entityData.get(ALTO) - alto) * 0.12f;
        com.voltaje.planeta.client.DesastresCliente.sonar(this);
        // la espuma que salta de la cresta
        Vec3 d = Vec3.directionFromRotation(0, getYRot()), lado = new Vec3(-d.z, 0, d.x);
        for (int i = 0; i < 26; i++) {
            double u = (random.nextDouble() - 0.5) * ancho() * 0.94, h = alto * altura(u / (ancho() * 0.5));
            Vec3 p = position().add(lado.scale(u)).add(d.scale(1.5 + random.nextDouble() * 2.5));
            if (i % 3 == 0)
                level().addParticle(ParticleTypes.CLOUD, true, p.x, getY() + h * (0.9 + random.nextDouble() * 0.2), p.z, d.x * 0.35, 0.06, d.z * 0.35);
            else
                level().addParticle(ParticleTypes.SPLASH, true, p.x, getY() + h * random.nextDouble(), p.z, d.x * 0.3, 0.3, d.z * 0.3);
        }
    }

    /** Lo alta que es en cada punto, de lado a lado: en las puntas se queda en nada. */
    public static double altura(double t) {
        return Math.max(0, 1 - Math.pow(Math.abs(t), 4));
    }

    public float alto(float pt) {
        return Mth.lerp(pt, altoAntes, alto);
    }

    @Override
    public void lerpTo(double x, double y, double z, float yaw, float pitch, int pasos) {
        lerpX = x;
        lerpY = y;
        lerpZ = z;
        lerp = 4;
        setYRot(yaw);
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return getBoundingBox().inflate(ancho() * 0.6, 30, ancho() * 0.6);
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double d) {
        return d < 420 * 420;
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag t) {
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag t) {
        if (t.contains("Alto"))
            poner(position(), t.getInt("Ancho"), t.getFloat("Alto"));
    }
}
