package com.voltaje.espacio.venus;

import com.voltaje.espacio.EspacioRegistro;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;

/**
 * El cangrejo de escoria: quieto es una piedra más del llano, hasta que alguien pasa por delante. Por delante es todo coraza; hay que
 * darle por detrás. Sus pinzas queman.
 */
public class CangrejoEntity extends Monster {

    private static final byte PELLIZCO = 60;
    private static final EntityDataAccessor<Boolean> PIEDRA = SynchedEntityData.defineId(CangrejoEntity.class, EntityDataSerializers.BOOLEAN);

    private int calma = 0, pellizco = 0;
    /** De 0 (hecho una piedra) a 1 (de pie). */
    private float abierto = 0, abiertoAntes = 0;

    public CangrejoEntity(EntityType<? extends CangrejoEntity> type, Level level) {
        super(type, level);
        xpReward = 8;
        setPathfindingMalus(PathType.LAVA, 0);
        setPathfindingMalus(PathType.DANGER_FIRE, 0);
        setPathfindingMalus(PathType.DAMAGE_FIRE, 0);
    }

    public static AttributeSupplier.Builder atributos() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 34).add(Attributes.ARMOR, 6).add(Attributes.ATTACK_DAMAGE, 7).add(Attributes.MOVEMENT_SPEED, 0.27)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.7).add(Attributes.FOLLOW_RANGE, 20).add(Attributes.STEP_HEIGHT, 1.1);
    }

    public static boolean puedeSalir(EntityType<? extends Mob> tipo, ServerLevelAccessor level, MobSpawnType por, BlockPos pos, RandomSource r) {
        return level.getDifficulty() != Difficulty.PEACEFUL && level.getBlockState(pos).isAir() && level.getFluidState(pos.below()).isEmpty();
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1, true));
        goalSelector.addGoal(6, new RandomStrollGoal(this, 0.6, 60));
        goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 12));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(PIEDRA, true);
    }

    public boolean piedra() {
        return entityData.get(PIEDRA);
    }

    /** Se levanta, o se vuelve a hacer una piedra. */
    public void hacerse(boolean piedra) {
        if (piedra == piedra())
            return;
        entityData.set(PIEDRA, piedra);
        calma = 0;
        playSound(piedra ? SoundEvents.BASALT_BREAK : EspacioRegistro.SON_CANGREJO.get(), 1.2f, piedra ? 0.6f : 1);
        if (!piedra && level() instanceof ServerLevel s)
            s.sendParticles(ParticleTypes.LAVA, getX(), getY() + 0.5, getZ(), 8, 0.4, 0.2, 0.4, 0);
        if (piedra) {
            getNavigation().stop();
            setTarget(null);
        }
    }

    @Override
    protected boolean isImmobile() {
        return super.isImmobile() || piedra();
    }

    @Override
    public void aiStep() {
        super.aiStep();
        abiertoAntes = abierto;
        abierto = Mth.clamp(abierto + (piedra() ? -0.09f : 0.14f), 0, 1);
        pellizco = Math.max(0, pellizco - 1);
        if (level().isClientSide) {
            if (!piedra() && random.nextInt(9) == 0)
                level().addParticle(ParticleTypes.SMOKE, getX() + random.nextGaussian() * 0.35, getY() + 0.8, getZ() + random.nextGaussian() * 0.35, 0, 0.03, 0);
            return;
        }
        if (isNoAi())
            return;
        if (piedra()) {
            if (tickCount % 5 == 0) {
                Player p = level().getNearestPlayer(this, 6);
                if (p != null && !p.isCreative() && !p.isSpectator())
                    hacerse(false);
            }
        } else if (getTarget() != null)
            calma = 0;
        else if (++calma > 160 && onGround())
            hacerse(true);
    }

    @Override
    public boolean hurt(DamageSource s, float n) {
        if (piedra() && !level().isClientSide)
            hacerse(false);
        // de frente, casi todo se lo queda la coraza
        Vec3 de = s.getSourcePosition();
        if (de != null && s.getEntity() != null && Vec3.directionFromRotation(0, yBodyRot).dot(de.subtract(position()).multiply(1, 0, 1).normalize()) > 0.2) {
            n *= 0.4f;
            if (!level().isClientSide)
                playSound(SoundEvents.SHIELD_BLOCK, 0.8f, 0.7f);
        }
        return super.hurt(s, n);
    }

    @Override
    public boolean doHurtTarget(Entity e) {
        level().broadcastEntityEvent(this, PELLIZCO);
        boolean ok = super.doHurtTarget(e);
        if (ok && e instanceof LivingEntity)
            e.igniteForSeconds(3);
        return ok;
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == PELLIZCO)
            pellizco = 12;
        else
            super.handleEntityEvent(id);
    }

    public float abierto(float pt) {
        return Mth.lerp(pt, abiertoAntes, abierto);
    }

    public float pellizco(float pt) {
        return Mth.clamp((pellizco - pt) / 12, 0, 1);
    }

    @Override
    public boolean isPushable() {
        return !piedra() && super.isPushable();
    }

    @Override
    public boolean checkSpawnRules(net.minecraft.world.level.LevelAccessor l, MobSpawnType por) {
        return true;
    }

    @Override
    public float getWalkTargetValue(BlockPos pos, net.minecraft.world.level.LevelReader level) {
        return 0;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Piedra", piedra());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(PIEDRA, !tag.contains("Piedra") || tag.getBoolean("Piedra"));
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return piedra() ? null : EspacioRegistro.SON_CANGREJO.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource s) {
        return SoundEvents.TURTLE_EGG_CRACK;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.BASALT_BREAK;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState st) {
        playSound(SoundEvents.SPIDER_STEP, 0.3f, 0.6f);
    }
}
