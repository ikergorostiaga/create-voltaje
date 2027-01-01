package com.voltaje.heroe.villano;

import org.jetbrains.annotations.Nullable;

import com.voltaje.heroe.HeroeRegistro;
import com.voltaje.heroe.Logros;
import com.voltaje.heroe.red.Red;
import com.voltaje.heroe.traje.Puesto;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Un avión de pasajeros con un motor ardiendo. Hay que alcanzarlo volando, sujetarlo (clic derecho) y posarlo con cuidado. */
public class AvionEntity extends Entity {

    public static final int CAE = 0, SUJETO = 1, SALVADO = 2, ROTO = 3, FE = 40;
    private static final EntityDataAccessor<Integer> ESTADO = SynchedEntityData.defineId(AvionEntity.class, EntityDataSerializers.INT);
    /** Cabeceo, alabeo y velocidad, para verlo torcerse. */
    public float cabeceo = 12, cabeceoAntes = 12, alabeo = 0, alabeoAntes = 0;
    private int posado = 0;
    private int pasos;
    private double lx, ly, lz, lyr, lxr;

    public AvionEntity(EntityType<? extends AvionEntity> t, Level l) {
        super(t, l);
        blocksBuilding = true;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        b.define(ESTADO, CAE);
    }

    public int estado() {
        return entityData.get(ESTADO);
    }

    private void estado(int e) {
        entityData.set(ESTADO, e);
    }

    @Override
    public void lerpTo(double x, double y, double z, float yr, float xr, int n) {
        lx = x;
        ly = y;
        lz = z;
        lyr = yr;
        lxr = xr;
        pasos = 4;
    }

    @Override
    public void tick() {
        super.tick();
        cabeceoAntes = cabeceo;
        alabeoAntes = alabeo;
        int e = estado();
        float quiereC = e == CAE ? 14 + 3 * Mth.sin(tickCount * 0.07f) : e == SUJETO ? 2 : 0, quiereA = e == CAE ? 16 * Mth.sin(tickCount * 0.045f) : e == SUJETO ? 4 * Mth.sin(tickCount * 0.04f) : e == ROTO ? 14 : 0;
        cabeceo = Mth.lerp(0.08f, cabeceo, quiereC);
        alabeo = Mth.lerp(0.08f, alabeo, quiereA);
        if (level().isClientSide) {
            if (pasos > 0) {
                lerpPositionAndRotationStep(pasos, lx, ly, lz, lyr, lxr);
                pasos--;
            }
            humo(e);
            return;
        }
        ServerLevel l = (ServerLevel) level();
        if (tickCount % 40 == 1 && e < SALVADO)
            l.playSound(null, getX(), getY(), getZ(), HeroeRegistro.SON_AVION.get(), SoundSource.HOSTILE, 4, e == CAE ? 1.1f : 0.85f);
        if (e >= SALVADO) {
            setDeltaMovement(getDeltaMovement().multiply(0.6, 1, 0.6).add(0, -0.08, 0));
            move(MoverType.SELF, getDeltaMovement());
            if (++posado > (e == SALVADO ? 500 : 200)) {
                l.sendParticles(ParticleTypes.CLOUD, getX(), getY() + 1.5, getZ(), 80, 3, 1, 3, 0.05);
                discard();
            }
            return;
        }
        Vec3 f = Vec3.directionFromRotation(0, getYRot()), v;
        if (getFirstPassenger() instanceof Player p) {
            Puesto x = Puesto.listo(p);
            if (x == null || !x.gastar(FE) && !p.isCreative()) {
                p.stopRiding();
                estado(CAE);
                return;
            }
            if (e == CAE)
                estado(SUJETO);
            // va hacia donde mira quien lo lleva; con W más deprisa y con S casi parado
            float gira = Mth.wrapDegrees(p.getYRot() - getYRot());
            setYRot(getYRot() + Mth.clamp(gira, -2.2f, 2.2f));
            double corre = p.zza > 0 ? 0.55 : p.zza < 0 ? 0.03 : 0.26, sube = Mth.clamp(-p.getXRot() / 90.0, -1, 0.45) * 0.34 - 0.03;
            v = getDeltaMovement().lerp(f.scale(corre).add(0, sube, 0), 0.07);
        } else {
            if (e == SUJETO)
                estado(CAE);
            v = getDeltaMovement().lerp(f.scale(0.42).add(0, -0.085, 0), 0.05);
        }
        setDeltaMovement(v);
        move(MoverType.SELF, v);
        if (onGround() || verticalCollisionBelow || isInWater())
            tocar(l);
        else if (horizontalCollision && estado() == CAE)
            estrellar(l);
    }

    private void tocar(ServerLevel l) {
        if (!(getFirstPassenger() instanceof Player p)) {
            estrellar(l);
            return;
        }
        ejectPassengers();
        estado(SALVADO);
        p.teleportTo(getX() + Math.cos(Math.toRadians(getYRot())) * 3.4, getY() + 0.2, getZ() + Math.sin(Math.toRadians(getYRot())) * 3.4);
        l.playSound(null, getX(), getY(), getZ(), HeroeRegistro.SON_FAMA.get(), SoundSource.PLAYERS, 2, 1);
        l.sendParticles(ParticleTypes.HAPPY_VILLAGER, getX(), getY() + 2, getZ(), 60, 3, 1.5, 3, 0);
        Red.decir(p, "Avión en tierra. Todos a salvo: 84 pasajeros te aplauden", 0x8AFF9A);
        Logros.dar(p, "avion");
    }

    private void estrellar(ServerLevel l) {
        estado(ROTO);
        ejectPassengers();
        l.explode(this, getX(), getY() + 1, getZ(), 4, false, Level.ExplosionInteraction.NONE);
        l.sendParticles(ParticleTypes.EXPLOSION_EMITTER, getX(), getY() + 1, getZ(), 3, 2, 0.5, 2, 0);
        l.playSound(null, getX(), getY(), getZ(), HeroeRegistro.SON_ROTO.get(), SoundSource.HOSTILE, 4, 0.6f);
    }

    private void humo(int e) {
        if (e == SALVADO)
            return;
        // el motor de la derecha arde
        Vec3 m = position().add(new Vec3(-3.1, 1.1, 0.2).yRot(-getYRot() * Mth.DEG_TO_RAD));
        for (int i = 0; i < 4; i++)
            level().addAlwaysVisibleParticle(i == 0 ? ParticleTypes.FLAME : ParticleTypes.LARGE_SMOKE, true, m.x + random.nextGaussian() * 0.25, m.y + random.nextGaussian() * 0.2, m.z + random.nextGaussian() * 0.25, 0, 0.04, 0);
        if (tickCount % 3 == 0)
            level().addAlwaysVisibleParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, true, m.x, m.y, m.z, 0, 0.05, 0);
    }

    // ------------------------------------------------------------------ sujetarlo

    @Override
    public InteractionResult interact(Player p, InteractionHand mano) {
        if (estado() != CAE || p.isSecondaryUseActive())
            return InteractionResult.PASS;
        if (!level().isClientSide) {
            if (Puesto.listo(p) == null) {
                p.displayClientMessage(Component.literal("Sin un traje puesto no puedes con él"), true);
                return InteractionResult.FAIL;
            }
            if (p.startRiding(this)) {
                estado(SUJETO);
                setDeltaMovement(getDeltaMovement().scale(0.5));
                Red.decir(p, "¡Lo tienes! Mira adonde quieras llevarlo y pósalo en un sitio llano", 0x8AE8FF);
            }
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    public void sujetar(Player p) {
        if (p.startRiding(this, true))
            estado(SUJETO);
    }

    @Override
    protected boolean canAddPassenger(Entity e) {
        return getPassengers().isEmpty() && e instanceof Player;
    }

    /** Quien lo sujeta va debajo del morro, con los brazos en alto. */
    @Override
    protected void positionRider(Entity e, MoveFunction f) {
        Vec3 d = Vec3.directionFromRotation(0, getYRot()).scale(3.2);
        f.accept(e, getX() + d.x, getY() - e.getBbHeight() + 0.35, getZ() + d.z);
    }

    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity e) {
        return new Vec3(e.getX(), e.getY(), e.getZ());
    }

    @Override
    @Nullable
    public LivingEntity getControllingPassenger() {
        return null;
    }

    @Override
    public boolean shouldRiderSit() {
        return false;
    }

    @Override
    public boolean isPickable() {
        return !isRemoved();
    }

    @Override
    public boolean canBeCollidedWith() {
        return estado() == SALVADO;
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return getBoundingBox().inflate(8);
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double d) {
        return d < 300 * 300;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag t) {
        estado(t.getInt("Estado") == SUJETO ? CAE : t.getInt("Estado"));
        posado = t.getInt("Posado");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag t) {
        t.putInt("Estado", estado());
        t.putInt("Posado", posado);
    }
}
