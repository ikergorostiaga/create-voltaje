package com.voltaje.infeccion.bicho;

import org.jetbrains.annotations.Nullable;

import com.voltaje.infeccion.InfeccionBlocks;
import com.voltaje.infeccion.mal.Contagio;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Lo común a los dos grandes: el Mutante y el Paciente Cero. Hacen una cosa cada vez, y cada una dura lo que dura. */
public abstract class GiganteEntity extends Monster implements Mutado {

    public static final int NACE = 0, ANDA = 1;
    private static final EntityDataAccessor<Integer> ESTADO = SynchedEntityData.defineId(GiganteEntity.class, EntityDataSerializers.INT);

    protected final ServerBossEvent barra;
    protected int tiempo = 0, espera = 50, solo = 0;

    protected GiganteEntity(EntityType<? extends GiganteEntity> type, Level level, BossEvent.BossBarColor color) {
        super(type, level);
        barra = new ServerBossEvent(type.getDescription(), color, BossEvent.BossBarOverlay.PROGRESS);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(ESTADO, NACE);
    }

    public int estado() {
        return entityData.get(ESTADO);
    }

    public float tiempo(float pt) {
        return tiempo + pt;
    }

    public void pasarA(int e) {
        entityData.set(ESTADO, e);
        tiempo = 0;
        if (e != ANDA && !level().isClientSide)
            getNavigation().stop();
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> dato) {
        super.onSyncedDataUpdated(dato);
        if (ESTADO.equals(dato) && level().isClientSide)
            tiempo = 0;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        tiempo++;
        if (level().isClientSide)
            dibujar();
    }

    /** Las partículas, en el juego de cada uno. */
    protected abstract void dibujar();

    /** Lo que hace en cada tick, con su presa o sin ella. */
    protected abstract void hacer(ServerLevel l, @Nullable LivingEntity t);

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        barra.setProgress(getHealth() / getMaxHealth());
        if (!(level() instanceof ServerLevel l) || !isAlive())
            return;
        LivingEntity t = presa(l);
        if (t == null) {
            if (++solo > 1200 && estado() == ANDA)
                setHealth(getMaxHealth());
        } else
            solo = 0;
        hacer(l, t);
    }

    /** El jugador más cercano, o quien le esté pegando. A los que ya están medio convertidos no los busca. */
    @Nullable
    protected LivingEntity presa(ServerLevel l) {
        LivingEntity mejor = getLastHurtByMob() != null && getLastHurtByMob().isAlive() && canAttack(getLastHurtByMob()) && distanceToSqr(getLastHurtByMob()) < 1600 ? getLastHurtByMob() : null;
        double cerca = mejor == null ? 46 * 46 : Math.min(46 * 46, distanceToSqr(mejor));
        for (ServerPlayer p : l.players()) {
            double d = p.distanceToSqr(this);
            if (d < cerca && p.isAlive() && !p.isCreative() && !p.isSpectator() && !Contagio.parece(p)) {
                cerca = d;
                mejor = p;
            }
        }
        return mejor;
    }

    @Override
    public boolean canAttack(LivingEntity e) {
        return !(e instanceof Mutado) && super.canAttack(e);
    }

    protected void mirar(Vec3 a, float k) {
        yBodyRot = Mth.rotLerp(k, yBodyRot, (float) (Mth.atan2(-(a.x - getX()), a.z - getZ()) * Mth.RAD_TO_DEG));
        setYRot(yBodyRot);
    }

    protected Vec3 delante(double lejos) {
        return position().add(Vec3.directionFromRotation(0, yBodyRot).scale(lejos));
    }

    /** Pega a todo lo que haya en una caja alrededor de ese punto, y lo lanza. */
    protected void pegar(ServerLevel l, Vec3 c, double ancho, double alto, float dano, double empuja, double sube) {
        for (LivingEntity v : l.getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(ancho, alto, ancho), v -> v != this && v.isAlive() && !(v instanceof Mutado)))
            if (v.hurt(damageSources().mobAttack(this), dano)) {
                Vec3 k = v.position().subtract(position()).multiply(1, 0, 1).normalize();
                v.push(k.x * empuja, sube, k.z * empuja);
                v.hurtMarked = true;
                Contagio.sumar(v, 6);
            }
    }

    /** Un golpe en el suelo: levanta tierra en círculo y tira a quien esté cerca. */
    protected void ondaSuelo(ServerLevel l, Vec3 c, double radio, float dano) {
        com.voltaje.infeccion.red.Red.temblar(l, c, 1.1f, 14, 26);
        l.playSound(null, BlockPos.containing(c), com.voltaje.infeccion.InfeccionRegistro.SON_GOLPE.get(), getSoundSource(), 3, 0.8f + random.nextFloat() * 0.2f);
        BlockState st = l.getBlockState(BlockPos.containing(c.x, c.y - 0.5, c.z));
        if (st.isAir())
            st = InfeccionBlocks.BIOMASA.getDefaultState();
        for (int i = 0; i < 40; i++) {
            double a = i * Math.PI / 20, r = radio * (0.4 + random.nextDouble() * 0.6);
            l.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, st), c.x + Math.cos(a) * r, c.y + 0.2, c.z + Math.sin(a) * r, 5, 0.2, 0.2, 0.2, 0.3);
        }
        l.sendParticles(ParticleTypes.POOF, c.x, c.y + 0.2, c.z, 30, radio * 0.4, 0.1, radio * 0.4, 0.08);
        for (LivingEntity v : l.getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(radio, 1.6, radio), v -> v != this && v.isAlive() && !(v instanceof Mutado))) {
            double d = v.position().subtract(c).horizontalDistance();
            if (d < radio && v.onGround() && v.hurt(damageSources().mobAttack(this), dano * (float) (1.1 - 0.6 * d / radio))) {
                Vec3 k = v.position().subtract(c).multiply(1, 0, 1).normalize();
                v.push(k.x * 0.9, 0.55, k.z * 0.9);
                v.hurtMarked = true;
            }
        }
    }

    /** Rompe lo blando que tiene delante al embestir. */
    protected void romper(ServerLevel l, AABB caja, float dureza) {
        if (!l.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING))
            return;
        for (BlockPos p : BlockPos.betweenClosed(BlockPos.containing(caja.minX, caja.minY + 0.6, caja.minZ), BlockPos.containing(caja.maxX, caja.maxY, caja.maxZ))) {
            BlockState st = l.getBlockState(p);
            float d = st.getDestroySpeed(l, p);
            if (!st.isAir() && d >= 0 && d <= dureza && !st.hasBlockEntity() && st.getFluidState().isEmpty())
                l.destroyBlock(p, true, this);
        }
    }

    @Override
    public void startSeenByPlayer(ServerPlayer p) {
        super.startSeenByPlayer(p);
        barra.addPlayer(p);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer p) {
        super.stopSeenByPlayer(p);
        barra.removePlayer(p);
    }

    @Override
    public void setCustomName(@Nullable Component n) {
        super.setCustomName(n);
        barra.setName(getDisplayName());
    }

    @Override
    public boolean removeWhenFarAway(double d) {
        return false;
    }

    @Override
    protected boolean canRide(net.minecraft.world.entity.Entity e) {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getHurtSound(net.minecraft.world.damagesource.DamageSource d) {
        return SoundEvents.RAVAGER_HURT;
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getDeathSound() {
        return SoundEvents.WARDEN_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return 0.6f;
    }
}
