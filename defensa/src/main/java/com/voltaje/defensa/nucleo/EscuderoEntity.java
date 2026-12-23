package com.voltaje.defensa.nucleo;

import com.voltaje.defensa.DefensaRegistro;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Escudero: lleva a la espalda un generador que hace una burbuja. Para los disparos de fuera, para él y para los que van a su
 * lado, hasta que se agota; al rato vuelve. La bala de la francotiradora la atraviesa, y quien se mete dentro también puede pegarle.
 */
public class EscuderoEntity extends Monster {

    public static final float RADIO = 4.5f;
    public static final float ESCUDO_MAX = 80;
    /** Ticks que tarda en volver después de agotarse, y sin golpes para empezar a recargarse. */
    private static final int ROTO = 240, DESCANSO = 80;

    private static final EntityDataAccessor<Float> ESCUDO = SynchedEntityData.defineId(EscuderoEntity.class, EntityDataSerializers.FLOAT);

    private int espera = 0;
    /** Solo en el cliente: cuándo recibió el último golpe la burbuja. */
    private int golpeEn = -100;
    private float escudoAntes = 0;

    public EscuderoEntity(EntityType<? extends EscuderoEntity> type, Level level) {
        super(type, level);
        xpReward = 15;
    }

    public static AttributeSupplier.Builder atributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 50)
                .add(Attributes.ARMOR, 8)
                .add(Attributes.ATTACK_DAMAGE, 5)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.6)
                .add(Attributes.MOVEMENT_SPEED, 0.21)
                .add(Attributes.FOLLOW_RANGE, 48);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ESCUDO, ESCUDO_MAX);
    }

    public float getEscudo() {
        return entityData.get(ESCUDO);
    }

    public int getGolpeEn() {
        return golpeEn;
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> dato) {
        // solo al bajar (al recargarse sube poco a poco)
        if (dato == ESCUDO && level().isClientSide) {
            if (getEscudo() < escudoAntes)
                golpeEn = tickCount;
            escudoAntes = getEscudo();
        }
        super.onSyncedDataUpdated(dato);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, false));
        goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 0.8));
        goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, p -> p.distanceToSqr(this) < 8 * 8));
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (espera > 0) {
            espera--;
            return;
        }
        float e = getEscudo();
        if (e <= 0) {
            level().playSound(null, blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 1f, 1.6f);
            entityData.set(ESCUDO, ESCUDO_MAX / 2);
        } else if (e < ESCUDO_MAX && tickCount % 5 == 0) {
            entityData.set(ESCUDO, Math.min(ESCUDO_MAX, e + 3));
        }
    }

    /** La burbuja para un golpe. Devuelve el daño que pasa. */
    float absorber(float dano) {
        float e = getEscudo();
        if (e <= 0 || !isAlive())
            return dano;
        float para = Math.min(e, dano);
        entityData.set(ESCUDO, e - para);
        if (level() instanceof ServerLevel server) {
            if (e - para <= 0) {
                espera = ROTO;
                server.sendParticles(ParticleTypes.END_ROD, getX(), getY() + 1, getZ(), 60, RADIO / 2, 1.2, RADIO / 2, 0.15);
                server.playSound(null, blockPosition(), DefensaRegistro.SON_BURBUJA.get(), SoundSource.HOSTILE, 1.5f, 0.6f);
            } else {
                espera = DESCANSO;
                if (tickCount % 4 == 0)
                    server.playSound(null, blockPosition(), DefensaRegistro.SON_BURBUJA.get(), SoundSource.HOSTILE, 0.5f, 1.4f + random.nextFloat() * 0.3f);
            }
        }
        return dano - para;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putFloat("Escudo", getEscudo());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Escudo"))
            entityData.set(ESCUDO, tag.getFloat("Escudo"));
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.VINDICATOR_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.VINDICATOR_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.VINDICATOR_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return 0.75f;
    }
}
