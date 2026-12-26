package com.voltaje.espacio.europa;

import com.voltaje.espacio.EspacioRegistro;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.SmoothSwimmingLookControl;
import net.minecraft.world.entity.ai.control.SmoothSwimmingMoveControl;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;

/** El rape abisal: espera a oscuras con su farolillo encendido y, cuando alguien se acerca a mirar la luz, muerde. */
public class RapeEntity extends Monster {

    private static final byte MUERDE = 70;
    private int muerde = 0;

    public RapeEntity(EntityType<? extends RapeEntity> tipo, Level level) {
        super(tipo, level);
        xpReward = 12;
        setPathfindingMalus(PathType.WATER, 0);
        moveControl = new SmoothSwimmingMoveControl(this, 85, 12, 0.06f, 0.1f, true);
        lookControl = new SmoothSwimmingLookControl(this, 12);
    }

    public static AttributeSupplier.Builder atributos() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 34).add(Attributes.ARMOR, 4).add(Attributes.ATTACK_DAMAGE, 8).add(Attributes.MOVEMENT_SPEED, 1.1).add(Attributes.FOLLOW_RANGE, 24);
    }

    /** Solo a oscuras, por debajo del hielo y pocos a la vez. */
    public static boolean puedeSalir(EntityType<? extends Mob> tipo, ServerLevelAccessor level, MobSpawnType por, BlockPos pos, RandomSource r) {
        return level.getDifficulty() != Difficulty.PEACEFUL && level.getFluidState(pos).is(FluidTags.WATER)
                && (por == MobSpawnType.SPAWNER || por == MobSpawnType.COMMAND || pos.getY() < Europa.HIELO - 18 && r.nextInt(5) == 0 && isDarkEnoughToSpawn(level, pos, r));
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.3, true));
        goalSelector.addGoal(4, new RandomSwimmingGoal(this, 0.5, 60));
        goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 16));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new WaterBoundPathNavigation(this, level);
    }

    @Override
    public float getWalkTargetValue(BlockPos pos, LevelReader level) {
        return 0;
    }

    @Override
    public boolean checkSpawnObstruction(LevelReader level) {
        return level.isUnobstructed(this);
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    public int getMaxHeadXRot() {
        return 40;
    }

    @Override
    public void travel(Vec3 v) {
        if (isControlledByLocalInstance() && isInWater()) {
            moveRelative(getSpeed(), v);
            move(MoverType.SELF, getDeltaMovement());
            setDeltaMovement(getDeltaMovement().scale(0.9));
        } else
            super.travel(v);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        muerde = Math.max(0, muerde - 1);
        if (level().isClientSide) {
            if (random.nextInt(6) == 0) {
                Vec3 f = farol();
                level().addParticle(ParticleTypes.GLOW, f.x + random.nextGaussian() * 0.15, f.y + random.nextGaussian() * 0.15, f.z + random.nextGaussian() * 0.15, 0, 0.02, 0);
            }
            return;
        }
        // en seco se ahoga y da saltos, como los peces
        if (!isInWater()) {
            if (onGround() && random.nextInt(8) == 0)
                setDeltaMovement(getDeltaMovement().add((random.nextDouble() - 0.5) * 0.4, 0.4, (random.nextDouble() - 0.5) * 0.4));
            if (tickCount % 20 == 0)
                hurt(damageSources().drown(), 2);
        }
    }

    /** Dónde le cuelga la luz. */
    public Vec3 farol() {
        return position().add(Vec3.directionFromRotation(0, yBodyRot).scale(0.95)).add(0, 1.25, 0);
    }

    @Override
    public boolean doHurtTarget(Entity e) {
        level().broadcastEntityEvent(this, MUERDE);
        playSound(SoundEvents.EVOKER_FANGS_ATTACK, 0.8f, 1.3f);
        return super.doHurtTarget(e);
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == MUERDE)
            muerde = 10;
        else
            super.handleEntityEvent(id);
    }

    /** De 1 (acaba de morder) a 0. */
    public float muerde(float pt) {
        return Mth.clamp((muerde - pt) / 10, 0, 1);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return EspacioRegistro.SON_RAPE.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource s) {
        return SoundEvents.GUARDIAN_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.GUARDIAN_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return 0.6f + random.nextFloat() * 0.1f;
    }
}
