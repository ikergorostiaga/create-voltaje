package com.voltaje.defensa.asalto;

import java.util.EnumSet;

import org.jetbrains.annotations.Nullable;

import com.voltaje.defensa.Danos;
import com.voltaje.defensa.DefensaRegistro;
import com.voltaje.defensa.camuflaje.Camuflaje;
import com.voltaje.defensa.cuartel.SoldadoEntity;
import com.voltaje.defensa.nucleo.Oleadas;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Soldado de asalto: el enemigo que dispara. En las oleadas llega en paracaídas y cae dentro de la base, por encima de los muros;
 * en las bases enemigas monta guardia alrededor de su núcleo.
 */
public class AsaltoEntity extends Monster {

    private static final EntityDataAccessor<Integer> TIROS = SynchedEntityData.defineId(AsaltoEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> APUNTA = SynchedEntityData.defineId(AsaltoEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> PARACAIDAS = SynchedEntityData.defineId(AsaltoEntity.class, EntityDataSerializers.BOOLEAN);
    /** A cuánto baja con el paracaídas, en bloques por tick. */
    private static final double CAIDA = 0.17;
    /** Lo que tarda el paracaídas en caer al suelo y desaparecer. */
    public static final int RECOGE = 26;

    /** Solo en el cliente. */
    private int tiroEn = -100, sueltaEn = -100;
    public float alza, alzaAntes;
    /** El núcleo enemigo que guarda, si lo tiene. */
    @Nullable
    private BlockPos casa;

    public AsaltoEntity(EntityType<? extends AsaltoEntity> type, Level level) {
        super(type, level);
        xpReward = 10;
    }

    public static AttributeSupplier.Builder atributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 28)
                .add(Attributes.ARMOR, 5)
                .add(Attributes.ATTACK_DAMAGE, 3)
                .add(Attributes.MOVEMENT_SPEED, 0.29)
                .add(Attributes.STEP_HEIGHT, 1.1)
                .add(Attributes.FOLLOW_RANGE, 40);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(TIROS, 0).define(APUNTA, false).define(PARACAIDAS, false);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> dato) {
        super.onSyncedDataUpdated(dato);
        if (!level().isClientSide || firstTick)
            return;
        if (dato == TIROS)
            tiroEn = tickCount;
        if (dato == PARACAIDAS && !enParacaidas())
            sueltaEn = tickCount;
    }

    public float edadTiro(float pt) {
        return tickCount - tiroEn + pt;
    }

    /** Ticks desde que ha soltado el paracaídas. */
    public float edadSuelta(float pt) {
        return tickCount - sueltaEn + pt;
    }

    public boolean enParacaidas() {
        return entityData.get(PARACAIDAS);
    }

    public void abrirParacaidas() {
        entityData.set(PARACAIDAS, true);
        playSound(DefensaRegistro.SON_PARACAIDAS.get(), 2f, 0.95f + random.nextFloat() * 0.1f);
    }

    /** Un disparo de mentira, para Ponder. */
    public void demoTiro() {
        entityData.set(APUNTA, true);
        tiroEn = tickCount;
    }

    /** Colgado del paracaídas, para Ponder. */
    public void demoParacaidas(boolean abierto) {
        entityData.set(PARACAIDAS, abierto);
    }

    /** Monta guardia alrededor de ese sitio y no se va lejos de él. */
    public void guardar(BlockPos p) {
        casa = p.immutable();
        restrictTo(casa, 22);
    }

    @Nullable
    public BlockPos casa() {
        return casa;
    }

    // ------------------------------------------------------------------ lo que hace

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new Disparar());
        goalSelector.addGoal(5, new MoveTowardsRestrictionGoal(this, 1));
        goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 0.8));
        goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this, Monster.class));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, p -> p.distanceToSqr(this) < vista() * vista()));
        targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, SoldadoEntity.class, 10, true, false, p -> p.distanceToSqr(this) < 20 * 20));
    }

    /** De la base no se alejan: ven más, pero solo si te acercas. */
    protected double vista() {
        return casa != null ? 32 : 20;
    }

    protected float dano() {
        return 3;
    }

    protected double alcance() {
        return 20;
    }

    /** Dispara a ráfagas: cuántas balas y cuánto espera entre una y otra ráfaga. */
    protected int rafaga() {
        return 3;
    }

    protected int descanso() {
        return 34;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide) {
            alzaAntes = alza;
            alza += ((entityData.get(APUNTA) ? 1 : 0) - alza) * 0.3f;
            return;
        }
        entityData.set(APUNTA, getTarget() != null && getTarget().isAlive());
        if (enParacaidas())
            planear((ServerLevel) level());
    }

    /** Acaba de tocar el suelo. */
    protected void posarse(ServerLevel server) {
        server.playSound(null, blockPosition(), SoundEvents.WOOL_FALL, SoundSource.HOSTILE, 1.2f, 0.8f);
    }

    private void planear(ServerLevel server) {
        fallDistance = 0;
        if (onGround() || isInWater()) {
            entityData.set(PARACAIDAS, false);
            posarse(server);
            return;
        }
        Vec3 v = getDeltaMovement(), quiere = Vec3.ZERO;
        // el que va a por un núcleo maniobra para caer cerca de él
        if (getPersistentData().contains(Oleadas.ETIQUETA)) {
            Vec3 d = BlockPos.of(getPersistentData().getLong(Oleadas.ETIQUETA)).getCenter().subtract(position()).multiply(1, 0, 1);
            if (d.length() > 6)
                quiere = d.normalize().scale(0.16);
        }
        setDeltaMovement(Mth.lerp(0.08, v.x, quiere.x), Math.max(v.y, -CAIDA), Mth.lerp(0.08, v.z, quiere.z));
    }

    @Override
    public boolean causeFallDamage(float distancia, float porcion, DamageSource source) {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double d) {
        return false;
    }

    /** Las balas de los suyos no le hacen nada. */
    @Override
    public boolean hurt(DamageSource source, float amount) {
        return !(source.getEntity() instanceof AsaltoEntity) && super.hurt(source, amount);
    }

    // ------------------------------------------------------------------ guardar y sonidos

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Paracaidas", enParacaidas());
        if (casa != null)
            tag.putLong("Casa", casa.asLong());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(PARACAIDAS, tag.getBoolean("Paracaidas"));
        if (tag.contains("Casa"))
            guardar(BlockPos.of(tag.getLong("Casa")));
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.PILLAGER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.PILLAGER_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        playSound(SoundEvents.CHAIN_STEP, 0.2f, 0.9f);
    }

    @Override
    public float getVoicePitch() {
        return 0.75f;
    }

    // ------------------------------------------------------------------ disparar

    protected void disparar(ServerLevel server, LivingEntity t) {
        // gira el cuerpo antes de disparar: que no salga la bala por la espalda
        setYBodyRot(getYHeadRot());
        // de lejos y a quien se mueve, falla más
        double d = distanceTo(t), falla = 0.12 + 0.35 * d / alcance() + (t.isSprinting() ? 0.15 : 0);
        Vec3 c = t.getBoundingBox().getCenter();
        if (random.nextDouble() > falla) {
            Danos.disparo(server, t, dano(), this);
            server.sendParticles(ParticleTypes.CRIT, c.x, c.y, c.z, 3, 0.15, 0.2, 0.15, 0.1);
        }
        server.playSound(null, getX(), getY(), getZ(), DefensaRegistro.SON_FUSIL.get(), SoundSource.HOSTILE, 0.8f, 0.9f + random.nextFloat() * 0.1f);
        avisarTiro();
    }

    /** Para que el juego de cada jugador dibuje el fogonazo. */
    protected void avisarTiro() {
        entityData.set(TIROS, entityData.get(TIROS) + 1);
    }

    /** A media distancia, a ráfagas, y sin quedarse quieto: entre una y otra se mueve hacia un lado. */
    private class Disparar extends Goal {

        private int espera = 20, balas = 0, lado = 1;

        Disparar() {
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity t = getTarget();
            return t != null && t.isAlive() && !Camuflaje.oculto(t);
        }

        @Override
        public void stop() {
            getNavigation().stop();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            LivingEntity t = getTarget();
            if (t == null)
                return;
            getLookControl().setLookAt(t, 40, 40);
            double d = distanceTo(t);
            boolean ve = getSensing().hasLineOfSight(t);
            if (!enParacaidas() && tickCount % 5 == 0) {
                if (!ve || d > alcance() * 0.8)
                    getNavigation().moveTo(t, 1.1);
                else {
                    Vec3 hacia = t.position().subtract(position()).multiply(1, 0, 1).normalize();
                    Vec3 v = new Vec3(-hacia.z, 0, hacia.x).scale(lado * 2.5).add(hacia.scale(d < 6 ? -3 : 0));
                    if (getNavigation().isDone() && random.nextInt(3) == 0) {
                        if (!getNavigation().moveTo(getX() + v.x, getY(), getZ() + v.z, 0.85) || random.nextInt(4) == 0)
                            lado = -lado;
                    }
                }
            }
            if (--espera > 0 || !ve || d > alcance())
                return;
            disparar((ServerLevel) level(), t);
            espera = ++balas % rafaga() == 0 ? descanso() + random.nextInt(12) : 4;
        }
    }
}
