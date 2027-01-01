package com.voltaje.enjambre.llegada;

import com.voltaje.enjambre.EnjambreRegistro;
import com.voltaje.enjambre.VoltajeEnjambre;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityMountEvent;

/** La cápsula, mientras cae del cielo con el alien dentro. Cada uno calcula por dónde va, así que no da tirones. */
@EventBusSubscriber(modid = VoltajeEnjambre.MOD_ID)
public class CapsulaEntity extends Entity {

    private static final EntityDataAccessor<BlockPos> META = SynchedEntityData.defineId(CapsulaEntity.class, EntityDataSerializers.BLOCK_POS);
    private static final EntityDataAccessor<Float> RUMBO = SynchedEntityData.defineId(CapsulaEntity.class, EntityDataSerializers.FLOAT);
    /** Lo que tarda en llegar, y desde cuánto de alto y de lejos viene. */
    public static final int CAE = 130;
    public static final double ALTO = 190, LEJOS = 46;

    public int edad = 0;
    private boolean llegado = false;

    public CapsulaEntity(EntityType<? extends CapsulaEntity> t, Level l) {
        super(t, l);
        noPhysics = true;
        setNoGravity(true);
    }

    public CapsulaEntity(Level l, BlockPos meta, float rumbo) {
        this(EnjambreRegistro.CAPSULA.get(), l);
        entityData.set(META, meta);
        entityData.set(RUMBO, rumbo);
        setPos(sitio(0));
        setOldPosAndRot();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        b.define(META, BlockPos.ZERO);
        b.define(RUMBO, 0f);
    }

    public BlockPos meta() {
        return entityData.get(META);
    }

    public float rumbo() {
        return entityData.get(RUMBO);
    }

    /** Cada vez más deprisa. */
    public Vec3 sitio(float t) {
        double k = 1 - Math.pow(Mth.clamp(t / CAE, 0, 1), 1.7);
        Vec3 atras = Vec3.directionFromRotation(0, rumbo()).scale(-LEJOS * k);
        return meta().getBottomCenter().add(atras.x, ALTO * k, atras.z);
    }

    @Override
    public void tick() {
        super.tick();
        if (entityData.get(META).equals(BlockPos.ZERO) && level().isClientSide)
            return;
        edad++;
        Vec3 a = sitio(edad);
        setDeltaMovement(a.subtract(position()));
        setPos(a);
        if (level().isClientSide) {
            humo();
            return;
        }
        if (edad == 2)
            level().playSound(null, this, EnjambreRegistro.SON_CAIDA.get(), SoundSource.PLAYERS, 3, 1);
        if (edad >= CAE && !llegado) {
            llegado = true;
            ServerPlayer p = getFirstPassenger() instanceof ServerPlayer x ? x : null;
            ejectPassengers();
            Llegada.estrellar((ServerLevel) level(), meta(), p);
            discard();
        }
    }

    private void humo() {
        Vec3 v = getDeltaMovement();
        for (int i = 0; i < 5; i++) {
            double k = random.nextDouble();
            level().addParticle(i % 3 == 0 ? ParticleTypes.LARGE_SMOKE : ParticleTypes.FLAME, true, getX() - v.x * k + random.nextGaussian() * 0.5, getY() + 2.6 - v.y * k, getZ() - v.z * k + random.nextGaussian() * 0.5, -v.x * 0.1, 0.1, -v.z * 0.1);
        }
    }

    // lo que diga el servidor de por dónde va no hace falta: se calcula
    @Override
    public void lerpTo(double x, double y, double z, float yaw, float pitch, int pasos) {
    }

    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity e, EntityDimensions d, float talla) {
        return new Vec3(0, 1.1, 0);
    }

    @Override
    public boolean shouldRiderSit() {
        return false;
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double d) {
        return d < 320 * 320;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag t) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag t) {
    }

    /** Hasta que no llegue, no hay quien se baje. */
    @SubscribeEvent
    public static void alBajar(EntityMountEvent event) {
        if (event.isDismounting() && event.getEntityBeingMounted() instanceof CapsulaEntity c && !c.llegado && !c.isRemoved() && !c.level().isClientSide && event.getEntityMounting().isAlive()
                && !(event.getEntityMounting() instanceof ServerPlayer sp && sp.hasDisconnected()))
            event.setCanceled(true);
    }
}
