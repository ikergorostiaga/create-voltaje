package com.voltaje.defensa.nucleo;

import java.util.Comparator;
import java.util.EnumSet;

import org.jetbrains.annotations.Nullable;

import com.voltaje.defensa.DefensaRegistro;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** Médico de asedio: no ataca. Va detrás de los demás y los cura con un rayo; si te acercas, huye. */
public class MedicoEntity extends Monster {

    public static final double ALCANCE = 10;
    private static final EntityDataAccessor<Integer> PACIENTE = SynchedEntityData.defineId(MedicoEntity.class, EntityDataSerializers.INT);

    /** Solo en el cliente. */
    public float alza, alzaAntes;

    public MedicoEntity(EntityType<? extends MedicoEntity> type, Level level) {
        super(type, level);
        xpReward = 12;
    }

    public static AttributeSupplier.Builder atributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 34)
                .add(Attributes.ARMOR, 3)
                .add(Attributes.ATTACK_DAMAGE, 3)
                .add(Attributes.MOVEMENT_SPEED, 0.25)
                .add(Attributes.FOLLOW_RANGE, 48);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(PACIENTE, -1);
    }

    /** A quién está curando, o null. */
    @Nullable
    public LivingEntity getPaciente() {
        int id = entityData.get(PACIENTE);
        return id >= 0 && level().getEntity(id) instanceof LivingEntity e && e.isAlive() ? e : null;
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new Curar());
        goalSelector.addGoal(2, new AvoidEntityGoal<>(this, Player.class, 6, 1.0, 1.25));
        goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 0.8));
        goalSelector.addGoal(8, new RandomLookAroundGoal(this));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide) {
            alzaAntes = alza;
            alza += ((getPaciente() != null ? 1 : 0) - alza) * 0.3f;
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ZOMBIE_VILLAGER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ZOMBIE_VILLAGER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ZOMBIE_VILLAGER_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return 0.75f;
    }

    /** Busca al compañero más herido y lo cura desde lejos. */
    private class Curar extends Goal {

        @Nullable
        private LivingEntity quien;
        private int busca = 0;

        Curar() {
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        private boolean vale(LivingEntity e) {
            return e != MedicoEntity.this && e instanceof Enemy && e.isAlive() && e.getHealth() < e.getMaxHealth() - 1 && !(e instanceof MedicoEntity)
                    && distanceToSqr(e) < 16 * 16;
        }

        @Override
        public boolean canUse() {
            if (--busca > 0)
                return false;
            busca = 10;
            quien = level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(16, 8, 16), this::vale).stream()
                    .min(Comparator.comparingDouble(e -> e.getHealth() / e.getMaxHealth())).orElse(null);
            return quien != null;
        }

        @Override
        public boolean canContinueToUse() {
            return quien != null && vale(quien);
        }

        @Override
        public void stop() {
            entityData.set(PACIENTE, -1);
            quien = null;
            getNavigation().stop();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            if (quien == null)
                return;
            getLookControl().setLookAt(quien, 40, 40);
            boolean llega = distanceToSqr(quien) < ALCANCE * ALCANCE && getSensing().hasLineOfSight(quien);
            if (tickCount % 8 == 0) {
                if (distanceToSqr(quien) > 36 || !llega)
                    getNavigation().moveTo(quien, 1.1);
                else
                    getNavigation().stop();
            }
            entityData.set(PACIENTE, llega ? quien.getId() : -1);
            if (!llega || tickCount % 10 != 0)
                return;
            ServerLevel server = (ServerLevel) level();
            // a los jefes les cura menos de su vida, pero también se nota
            quien.heal(Math.max(2, Math.min(5, quien.getMaxHealth() * 0.05f)));
            server.sendParticles(ParticleTypes.HAPPY_VILLAGER, quien.getX(), quien.getY() + quien.getBbHeight() * 0.7, quien.getZ(), 5,
                    quien.getBbWidth() / 2, 0.4, quien.getBbWidth() / 2, 0);
            if (tickCount % 20 == 0)
                server.playSound(null, blockPosition(), DefensaRegistro.SON_REPARA.get(), SoundSource.HOSTILE, 0.5f, 0.7f);
        }
    }
}
