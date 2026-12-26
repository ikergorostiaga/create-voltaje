package com.voltaje.espacio.asteroides;

import org.jetbrains.annotations.Nullable;

import com.voltaje.espacio.EspacioRegistro;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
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
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Un dron de perforación que se ha vuelto loco. Flota alrededor de su presa, la apunta con una raya roja durante un segundo y dispara el
 * láser de picar: si te apartas mientras apunta (o te tapas), falla.
 */
public class DronMineroEntity extends Monster {

    /** Los ticks que apunta antes de disparar. */
    public static final int APUNTA = 24;
    private static final double LEJOS = 22;
    /** A quién apunta (su número de entidad), o 0. */
    private static final EntityDataAccessor<Integer> BLANCO = SynchedEntityData.defineId(DronMineroEntity.class, EntityDataSerializers.INT);
    private static final byte DISPARA = 71;

    private int espera = 40, apuntando = 0, paseo = 0;
    private double vuelta;
    /** Hacia dónde sale el disparo: se queda quieto los últimos ticks, para que dé tiempo a apartarse. */
    @Nullable
    private Vec3 fijo;
    @Nullable
    private Vec3 meta;
    // lo que se ve
    public int fogonazo = 0;
    public float broca, brocaAntes;
    @Nullable
    public Vec3 punta;

    public DronMineroEntity(EntityType<? extends DronMineroEntity> tipo, Level level) {
        super(tipo, level);
        xpReward = 10;
        setNoGravity(true);
        vuelta = random.nextDouble() * Math.PI * 2;
    }

    public static AttributeSupplier.Builder atributos() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 26).add(Attributes.ARMOR, 6).add(Attributes.ATTACK_DAMAGE, 6).add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.FOLLOW_RANGE, 40).add(Attributes.KNOCKBACK_RESISTANCE, 0.2);
    }

    /** Cerca de la roca, y pocos. */
    public static boolean puedeSalir(EntityType<? extends Mob> tipo, ServerLevelAccessor level, MobSpawnType por, BlockPos pos, RandomSource r) {
        return level.getDifficulty() != Difficulty.PEACEFUL && level.getBlockState(pos).isAir()
                && (por == MobSpawnType.SPAWNER || por == MobSpawnType.COMMAND || r.nextInt(5) == 0 && pos.distSqr(Asteroides.PUESTO) > 60 * 60
                        && level.getEntitiesOfClass(DronMineroEntity.class, new AABB(pos).inflate(56)).size() < 4);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(BLANCO, 0);
    }

    @Override
    protected void registerGoals() {
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    /** A quién está apuntando ahora mismo. */
    @Nullable
    public Entity blanco() {
        int n = entityData.get(BLANCO);
        return n == 0 ? null : level().getEntity(n);
    }

    public Vec3 ojo(float pt) {
        return getPosition(pt).add(0, 0.5, 0).add(getViewVector(pt).scale(0.5));
    }

    @Override
    public boolean checkSpawnObstruction(LevelReader level) {
        return level.isUnobstructed(this);
    }

    @Override
    public float getWalkTargetValue(BlockPos pos, LevelReader level) {
        return 0;
    }

    @Override
    public boolean causeFallDamage(float altura, float cuanto, DamageSource por) {
        return false;
    }

    @Override
    protected void checkFallDamage(double y, boolean suelo, BlockState st, BlockPos pos) {
    }

    @Override
    public void travel(Vec3 v) {
        if (isControlledByLocalInstance()) {
            move(MoverType.SELF, getDeltaMovement());
            setDeltaMovement(getDeltaMovement().scale(0.92));
        }
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        LivingEntity t = getTarget();
        if (t == null || !t.isAlive()) {
            soltar();
            pasear();
            return;
        }
        double d = distanceTo(t);
        mirar(apuntando > APUNTA - 7 && fijo != null ? fijo : t.getBoundingBox().getCenter());
        if (apuntando > 0) {
            // quieto mientras apunta; al final ya no corrige
            if (apuntando == APUNTA - 7)
                fijo = t.getBoundingBox().getCenter();
            if (!hasLineOfSight(t) && apuntando < APUNTA - 7) {
                soltar();
                return;
            }
            if (++apuntando > APUNTA)
                disparar((ServerLevel) level());
            return;
        }
        vuelta += 0.03;
        ir(t.position().add(Math.cos(vuelta) * 9, 2.5 + Math.sin(vuelta * 1.7) * 2.5, Math.sin(vuelta) * 9), 0.05);
        if (--espera <= 0 && d < LEJOS && hasLineOfSight(t)) {
            apuntando = 1;
            fijo = null;
            entityData.set(BLANCO, t.getId());
            playSound(EspacioRegistro.SON_DRON_APUNTA.get(), 1.2f, 1);
        }
    }

    private void soltar() {
        apuntando = 0;
        fijo = null;
        espera = Math.max(espera, 25);
        if (entityData.get(BLANCO) != 0)
            entityData.set(BLANCO, 0);
    }

    private void disparar(ServerLevel server) {
        Vec3 ojo = ojo(1), fin = ojo.add((fijo == null ? getLookAngle() : fijo.subtract(ojo).normalize()).scale(LEJOS + 6));
        var b = server.clip(new ClipContext(ojo, fin, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        fin = b.getLocation();
        var e = ProjectileUtil.getEntityHitResult(server, this, ojo, fin, new AABB(ojo, fin).inflate(1),
                q -> !(q instanceof DronMineroEntity) && !q.isSpectator() && q.isPickable() && !(q.getVehicle() instanceof NaveMineraEntity), 0.25f);
        if (e != null) {
            fin = e.getLocation();
            e.getEntity().hurt(damageSources().mobAttack(this), (float) getAttributeValue(Attributes.ATTACK_DAMAGE));
        }
        server.sendParticles(ParticleTypes.LAVA, fin.x, fin.y, fin.z, 4, 0.1, 0.1, 0.1, 0);
        server.sendParticles(ParticleTypes.ELECTRIC_SPARK, fin.x, fin.y, fin.z, 14, 0.2, 0.2, 0.2, 0.4);
        server.broadcastEntityEvent(this, DISPARA);
        playSound(EspacioRegistro.SON_DRON_DISPARA.get(), 1.4f, 0.95f + random.nextFloat() * 0.1f);
        // el retroceso
        setDeltaMovement(getDeltaMovement().add(ojo.subtract(fin).normalize().scale(0.25)));
        espera = 45 + random.nextInt(40);
        soltar();
    }

    private void pasear() {
        if (meta == null || --paseo <= 0 || position().distanceToSqr(meta) < 2) {
            paseo = 80 + random.nextInt(120);
            meta = position().add(random.nextGaussian() * 9, random.nextGaussian() * 5, random.nextGaussian() * 9);
        }
        ir(meta, 0.02);
        if (getDeltaMovement().lengthSqr() > 1e-3)
            mirar(getEyePosition().add(getDeltaMovement().scale(20)));
    }

    private void ir(Vec3 a, double fuerza) {
        Vec3 d = a.subtract(position());
        double l = d.length();
        if (l > 0.5)
            setDeltaMovement(getDeltaMovement().add(d.scale(fuerza * Math.min(1, l / 4) / l)));
    }

    private void mirar(Vec3 a) {
        Vec3 d = a.subtract(getEyePosition());
        float y = (float) (Mth.atan2(-d.x, d.z) * Mth.RAD_TO_DEG), x = (float) (-Mth.atan2(d.y, d.horizontalDistance()) * Mth.RAD_TO_DEG);
        setYRot(Mth.approachDegrees(getYRot(), y, 14));
        setXRot(Mth.approachDegrees(getXRot(), x, 14));
        yBodyRot = yHeadRot = getYRot();
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!level().isClientSide)
            return;
        brocaAntes = broca;
        broca += blanco() != null ? 38 : 9;
        if (fogonazo > 0)
            fogonazo--;
        if (random.nextInt(9) == 0)
            level().addParticle(ParticleTypes.SMOKE, getRandomX(0.6), getY() + 0.7, getRandomZ(0.6), 0, 0.01, 0);
        if (getHealth() < getMaxHealth() / 2 && random.nextInt(5) == 0)
            level().addParticle(ParticleTypes.ELECTRIC_SPARK, getRandomX(0.6), getY() + 0.6, getRandomZ(0.6), 0, 0, 0);
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == DISPARA) {
            fogonazo = 6;
            Vec3 ojo = ojo(1);
            punta = level().clip(new ClipContext(ojo, ojo.add(getLookAngle().scale(LEJOS + 6)), ClipContext.Block.COLLIDER,
                    ClipContext.Fluid.NONE, this)).getLocation();
        } else
            super.handleEntityEvent(id);
    }

    /** Al romperse revienta. */
    @Override
    protected void tickDeath() {
        if (level() instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.EXPLOSION, getX(), getY() + 0.5, getZ(), 2, 0.3, 0.3, 0.3, 0);
            server.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + 0.5, getZ(), 14, 0.3, 0.3, 0.3, 0.05);
            playSound(SoundEvents.GENERIC_EXPLODE.value(), 0.7f, 1.5f);
            remove(RemovalReason.KILLED);
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return EspacioRegistro.SON_DRON.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource s) {
        return SoundEvents.IRON_GOLEM_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.IRON_GOLEM_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return 1.3f + random.nextFloat() * 0.2f;
    }
}
