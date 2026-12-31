package com.voltaje.planeta.centro;

import org.jetbrains.annotations.Nullable;

import com.voltaje.planeta.PlanetaBlocks;
import com.voltaje.planeta.PlanetaRegistro;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;

/**
 * El geodón: una geoda con patas. Cerrado parece una piedra redonda y casi nada le hace daño; cuando ve a alguien se hace una bola y rueda
 * hacia él. Si se estrella contra una pared se queda abierto y mareado, enseñando los cristales de dentro: ahí es donde se rompe.
 */
public class GeodonEntity extends Monster {

    public static final int ANDA = 0, COGE = 1, RUEDA = 2, MAREADO = 3;
    private static final int CARRERILLA = 16, RUEDA_MAX = 70, MAREO = 80;
    private static final EntityDataAccessor<Integer> ESTADO = SynchedEntityData.defineId(GeodonEntity.class, EntityDataSerializers.INT);
    /** Del color de sus cristales. */
    private static final EntityDataAccessor<Integer> COLOR = SynchedEntityData.defineId(GeodonEntity.class, EntityDataSerializers.INT);

    private int tiempo = 0, espera = 20;
    private Vec3 va = Vec3.ZERO;
    /** Lo cerrado que está (0 abierto o de pie, 1 una bola), lo abierto (1 mareado) y lo que ha rodado. */
    private float bola = 0, bolaAntes = 0, abre = 0, abreAntes = 0, rueda = 0, ruedaAntes = 0;

    public GeodonEntity(EntityType<? extends GeodonEntity> type, Level level) {
        super(type, level);
        xpReward = 10;
        setPathfindingMalus(PathType.DANGER_FIRE, 0);
        setPathfindingMalus(PathType.DAMAGE_FIRE, 0);
    }

    public static AttributeSupplier.Builder atributos() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 32).add(Attributes.ARMOR, 8).add(Attributes.ATTACK_DAMAGE, 9).add(Attributes.MOVEMENT_SPEED, 0.22)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.8).add(Attributes.FOLLOW_RANGE, 22).add(Attributes.STEP_HEIGHT, 1.1);
    }

    public static boolean puedeSalir(EntityType<? extends Mob> tipo, ServerLevelAccessor l, MobSpawnType por, BlockPos pos, RandomSource r) {
        return l.getDifficulty() != Difficulty.PEACEFUL && l.getBlockState(pos).isAir() && l.getFluidState(pos.below()).isEmpty();
    }

    @Override
    @Nullable
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor l, DifficultyInstance d, MobSpawnType por, @Nullable SpawnGroupData g) {
        entityData.set(COLOR, CristalFeature.color(getBlockX(), getBlockZ()));
        return super.finalizeSpawn(l, d, por, g);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(6, new RandomStrollGoal(this, 0.7, 70));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(ESTADO, ANDA);
        b.define(COLOR, 0);
    }

    public int estado() {
        return entityData.get(ESTADO);
    }

    public int color() {
        return Mth.clamp(entityData.get(COLOR), 0, 3);
    }

    public void pasarA(int e) {
        entityData.set(ESTADO, e);
        tiempo = 0;
        getNavigation().stop();
    }

    /** Lo echa a rodar hacia ahí. */
    public void rodarHacia(Vec3 d) {
        va = d;
        pasarA(RUEDA);
    }

    public float bola(float pt) {
        return Mth.lerp(pt, bolaAntes, bola);
    }

    public float abre(float pt) {
        return Mth.lerp(pt, abreAntes, abre);
    }

    /** Lo que ha rodado, en radianes. */
    public float rueda(float pt) {
        return Mth.lerp(pt, ruedaAntes, rueda);
    }

    @Override
    public void travel(Vec3 mueve) {
        super.travel(estado() == ANDA ? mueve : Vec3.ZERO);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        tiempo++;
        int e = estado();
        bolaAntes = bola;
        abreAntes = abre;
        ruedaAntes = rueda;
        bola = Mth.clamp(bola + (e == COGE || e == RUEDA ? 0.12f : -0.10f), 0, 1);
        abre = Mth.clamp(abre + (e == MAREADO ? 0.16f : -0.10f), 0, 1);
        if (e == RUEDA)
            rueda += 0.62f;
        else if (e == COGE)
            rueda += tiempo * 0.035f;
        else if (bola <= 0)
            rueda = ruedaAntes = 0;
        if (level().isClientSide) {
            if (e == RUEDA || e == COGE && tiempo > 6)
                for (int i = 0; i < 2; i++)
                    level().addParticle(new BlockParticleOption(ParticleTypes.BLOCK, getBlockStateOn().isAir() ? PlanetaBlocks.ROCA.getDefaultState() : getBlockStateOn()), getX() + random.nextGaussian() * 0.3, getY() + 0.1, getZ() + random.nextGaussian() * 0.3,
                            -getLookAngle().x * 0.2, 0.2, -getLookAngle().z * 0.2);
            if (e == MAREADO && random.nextInt(5) == 0)
                level().addParticle(ParticleTypes.CRIT, getX() + random.nextGaussian() * 0.5, getY() + 1.5, getZ() + random.nextGaussian() * 0.5, 0, 0.02, 0);
            return;
        }
        if (isNoAi() || !isAlive())
            return;
        LivingEntity t = getTarget();
        switch (e) {
            case COGE -> {
                if (t != null) {
                    va = t.position().subtract(position()).multiply(1, 0, 1).normalize();
                    encarar();
                }
                if (tiempo > CARRERILLA) {
                    if (va.lengthSqr() < 0.1)
                        pasarA(ANDA);
                    else {
                        pasarA(RUEDA);
                        playSound(PlanetaRegistro.SON_GEODON.get(), 1.4f, 0.9f + random.nextFloat() * 0.2f);
                    }
                }
            }
            case RUEDA -> rodar(t);
            case MAREADO -> {
                if (tiempo > MAREO) {
                    pasarA(ANDA);
                    espera = 30;
                }
            }
            default -> {
                if (t == null)
                    break;
                getLookControl().setLookAt(t, 30, 30);
                double d = distanceTo(t);
                if (--espera <= 0 && d < 15 && hasLineOfSight(t)) {
                    pasarA(COGE);
                    playSound(SoundEvents.DEEPSLATE_TILES_PLACE, 1.2f, 0.6f);
                } else if (tickCount % 10 == 0 && d > 8)
                    getNavigation().moveTo(t, 1.1);
            }
        }
    }

    private void encarar() {
        float y = (float) (Mth.atan2(-va.x, va.z) * Mth.RAD_TO_DEG);
        setYRot(y);
        yBodyRot = y;
        yHeadRot = y;
    }

    private void rodar(@Nullable LivingEntity t) {
        // corrige un poco el rumbo, pero no puede girar en seco
        if (t != null && tiempo < 40) {
            Vec3 q = t.position().subtract(position()).multiply(1, 0, 1).normalize();
            if (q.dot(va) > 0.3)
                va = va.add(q.scale(0.05)).normalize();
        }
        encarar();
        Vec3 v = getDeltaMovement();
        setDeltaMovement(v.x * 0.5 + va.x * 0.30, v.y, v.z * 0.5 + va.z * 0.30);
        for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(0.25), e -> e != this && e.isAlive() && !(e instanceof GeodonEntity)))
            if (e.hurt(damageSources().mobAttack(this), (float) getAttributeValue(Attributes.ATTACK_DAMAGE))) {
                e.push(va.x * 1.1, 0.42, va.z * 1.1);
                e.hurtMarked = true;
            }
        if (horizontalCollision && tiempo > 3) {
            // si solo es un escalón lo salta; contra una pared se queda abierto
            BlockPos p = BlockPos.containing(getX() + va.x * 1.1, getY() + 1.3, getZ() + va.z * 1.1);
            if (!level().getBlockState(p).getCollisionShape(level(), p).isEmpty()) {
                playSound(SoundEvents.AMETHYST_CLUSTER_BREAK, 1.6f, 0.7f);
                playSound(SoundEvents.DEEPSLATE_BREAK, 1.4f, 0.6f);
                setDeltaMovement(-va.x * 0.35, 0.3, -va.z * 0.35);
                pasarA(MAREADO);
                return;
            }
        }
        if (tiempo > RUEDA_MAX) {
            pasarA(ANDA);
            espera = 35 + random.nextInt(25);
        }
    }

    @Override
    public boolean hurt(DamageSource s, float n) {
        if (s.getEntity() != null && estado() != MAREADO) {
            n *= bola > 0.5f ? 0.12f : 0.35f;
            if (!level().isClientSide)
                playSound(SoundEvents.DEEPSLATE_TILES_HIT, 1.2f, 0.7f);
        } else if (estado() == MAREADO)
            n *= 1.5f;
        return super.hurt(s, n);
    }

    @Override
    public boolean checkSpawnRules(net.minecraft.world.level.LevelAccessor l, MobSpawnType por) {
        return true;
    }

    @Override
    public float getWalkTargetValue(BlockPos pos, LevelReader level) {
        return 0;
    }

    @Override
    public boolean causeFallDamage(float d, float k, DamageSource s) {
        return false;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Color", color());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(COLOR, tag.getInt("Color"));
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.AMETHYST_BLOCK_CHIME;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource s) {
        return SoundEvents.AMETHYST_BLOCK_HIT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.AMETHYST_CLUSTER_BREAK;
    }
}
