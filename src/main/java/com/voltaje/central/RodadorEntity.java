package com.voltaje.central;

import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import com.voltaje.sonido.VoltajeSonidos;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * El rodador, el robot vigilante de la central: va rodando hecho una bola (y así casi no le entra nada); a tiro, se abre, marca con
 * una línea roja a dónde va a disparar y suelta tres rayos. Abierto es cuando hay que darle.
 */
public class RodadorEntity extends Monster {

    public static final int RUEDA = 0, ABIERTO = 1;
    /** Cuándo dispara desde que se abre, cuánto antes fija la puntería y cuándo se cierra. */
    public static final int PRIMERO = 20, CADA = 10, FIJA = 6, CIERRA = 52;
    private static final byte DISPARA = 71;

    private static final EntityDataAccessor<Integer> ESTADO = SynchedEntityData.defineId(RodadorEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Vector3f> DIANA = SynchedEntityData.defineId(RodadorEntity.class, EntityDataSerializers.VECTOR3);

    private int tiempo = 0, espera = 20, choque = 0;
    /** Para dibujarlo: lo que ha rodado, lo abierto que está y cuánto hace del último disparo. */
    public float rueda, ruedaAntes, abre, abreAntes;
    public int disparo = 99;
    private float escala = 1;

    public RodadorEntity(EntityType<? extends RodadorEntity> type, Level level) {
        super(type, level);
        xpReward = 12;
    }

    public static AttributeSupplier.Builder atributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 26)
                .add(Attributes.ARMOR, 4)
                .add(Attributes.ATTACK_DAMAGE, 4)
                .add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.STEP_HEIGHT, 1.1)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.5)
                .add(Attributes.FOLLOW_RANGE, 24);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ESTADO, RUEDA).define(DIANA, new Vector3f());
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> dato) {
        super.onSyncedDataUpdated(dato);
        if (dato == ESTADO && level().isClientSide)
            tiempo = 0;
    }

    public int getEstado() {
        return entityData.get(ESTADO);
    }

    public float tiempo(float pt) {
        return tiempo + pt;
    }

    public Vec3 getDiana() {
        return new Vec3(entityData.get(DIANA));
    }

    public float getEscala() {
        return escala;
    }

    public void posar(float escala, int estado) {
        this.escala = escala;
        entityData.set(ESTADO, estado);
    }

    /** Todo lo lleva {@link #customServerAiStep}. */
    @Override
    protected void registerGoals() {
    }

    /** La boca del cañón, con la bola abierta. */
    public Vec3 boca() {
        return position().add(0, 0.95, 0).add(getViewVector(1).multiply(1, 0, 1).normalize().scale(0.45));
    }

    @Override
    public void tick() {
        super.tick();
        tiempo++;
        disparo++;
        ruedaAntes = rueda;
        abreAntes = abre;
        abre += ((getEstado() == ABIERTO ? 1 : 0) - abre) * 0.28f;
        rueda += (float) (Math.sqrt(Mth.square(getX() - xo) + Mth.square(getZ() - zo)) / 0.45);
    }

    private boolean vale(@Nullable LivingEntity e) {
        return e != null && e.isAlive() && e.level() == level() && e.distanceToSqr(this) < 28 * 28 && !(e instanceof Player p && (p.isCreative() || p.isSpectator()));
    }

    private void cambiar(int estado) {
        entityData.set(ESTADO, estado);
        tiempo = 0;
        level().playSound(null, blockPosition(), SoundEvents.IRON_TRAPDOOR_OPEN, SoundSource.HOSTILE, 0.8f, estado == ABIERTO ? 1.5f : 1.1f);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        ServerLevel s = (ServerLevel) level();
        if (choque > 0)
            choque--;
        LivingEntity t = getTarget();
        if (!vale(t)) {
            if (t != null)
                setTarget(null);
            t = null;
            if (tickCount % 10 == 0 && s.getNearestPlayer(getX(), getY(), getZ(), 22, e -> e instanceof LivingEntity l && vale(l) && hasLineOfSight(e)) instanceof Player p)
                setTarget(t = p);
        }
        if (getEstado() == ABIERTO) {
            abierto(s, t);
            return;
        }
        if (t == null) {
            if (random.nextInt(160) == 0) {
                Vec3 p = DefaultRandomPos.getPos(this, 8, 3);
                if (p != null)
                    getNavigation().moveTo(p.x, p.y, p.z, 0.7);
            }
            return;
        }
        if (espera > 0)
            espera--;
        double d2 = distanceToSqr(t);
        if (tickCount % 8 == 0 && espera <= 12)
            getNavigation().moveTo(t, 1.25);
        // a toda velocidad, el golpe de la bola también duele
        if (choque == 0 && getBoundingBox().inflate(0.25).intersects(t.getBoundingBox())) {
            choque = 20;
            doHurtTarget(t);
            t.knockback(0.6, getX() - t.getX(), getZ() - t.getZ());
        }
        if (espera == 0 && d2 < 11 * 11 && hasLineOfSight(t)) {
            getNavigation().stop();
            cambiar(ABIERTO);
        }
    }

    private void abierto(ServerLevel s, @Nullable LivingEntity t) {
        getNavigation().stop();
        if (t == null && tiempo < CIERRA - 6)
            tiempo = CIERRA - 6;
        int k = tiempo - PRIMERO, n = Math.floorMod(k, CADA);
        boolean tirando = k > -CADA && tiempo < PRIMERO + 3 * CADA - 2;
        // apunta hasta un poco antes de disparar: si te mueves, falla
        if (t != null && tirando && n < CADA - FIJA) {
            Vec3 m = t.position().add(0, t.getBbHeight() * 0.55, 0);
            entityData.set(DIANA, m.toVector3f());
            double dx = m.x - getX(), dz = m.z - getZ();
            float g = (float) Math.toDegrees(Math.atan2(-dx, dz));
            setYRot(Mth.approachDegrees(getYRot(), g, 40));
            yBodyRot = yHeadRot = getYRot();
        }
        if (k >= 0 && k < 3 * CADA && n == 0)
            disparar(s);
        if (tiempo >= CIERRA) {
            cambiar(RUEDA);
            espera = 40 + random.nextInt(30);
            Vec3 p = DefaultRandomPos.getPos(this, 6, 2);
            if (p != null)
                getNavigation().moveTo(p.x, p.y, p.z, 1.3);
        }
    }

    private void disparar(ServerLevel s) {
        Vec3 a = boca(), dir = getDiana().subtract(a).normalize();
        Vec3 fin = s.clip(new ClipContext(a, a.add(dir.scale(18)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getLocation();
        LivingEntity mejor = null;
        double cerca = a.distanceToSqr(fin);
        for (LivingEntity e : s.getEntitiesOfClass(LivingEntity.class, new AABB(a, fin).inflate(1), x -> x.isAlive() && !(x instanceof Enemy) && x.isPickable())) {
            var c = e.getBoundingBox().inflate(0.12).clip(a, fin);
            if (c.isPresent() && c.get().distanceToSqr(a) < cerca) {
                cerca = c.get().distanceToSqr(a);
                fin = c.get();
                mejor = e;
            }
        }
        if (mejor != null) {
            mejor.hurt(damageSources().mobAttack(this), 4.5f);
        }
        entityData.set(DIANA, a.add(dir.scale(Math.sqrt(cerca))).toVector3f());
        s.broadcastEntityEvent(this, DISPARA);
        s.sendParticles(ParticleTypes.ELECTRIC_SPARK, fin.x, fin.y, fin.z, 8, 0.1, 0.1, 0.1, 0.15);
        s.playSound(null, blockPosition(), VoltajeSonidos.RODADOR.get(), SoundSource.HOSTILE, 1.2f, 0.95f + random.nextFloat() * 0.15f);
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == DISPARA)
            disparo = 0;
        else
            super.handleEntityEvent(id);
    }

    /** Hecho una bola, los golpes resbalan. */
    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (getEstado() == RUEDA && source.getEntity() != null) {
            amount *= 0.4f;
            if (level() instanceof ServerLevel s)
                s.playSound(null, blockPosition(), SoundEvents.SHIELD_BLOCK, SoundSource.HOSTILE, 0.6f, 1.6f);
        }
        boolean ok = super.hurt(source, amount);
        if (ok && source.getEntity() instanceof LivingEntity e && vale(e))
            setTarget(e);
        return ok;
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (level() instanceof ServerLevel s) {
            s.sendParticles(ParticleTypes.EXPLOSION, getX(), getY(0.5), getZ(), 1, 0, 0, 0, 0);
            s.sendParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY(0.5), getZ(), 24, 0.3, 0.3, 0.3, 0.3);
            s.playSound(null, blockPosition(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 0.7f, 1.7f);
        }
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        playSound(SoundEvents.MINECART_RIDING, 0.12f, 1.7f);
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.IRON_GOLEM_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.IRON_GOLEM_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return 1.7f;
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        AABB c = getBoundingBox().inflate(0.6);
        return getEstado() == ABIERTO ? c.minmax(new AABB(getDiana(), getDiana())) : c;
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    public boolean ignoreExplosion(net.minecraft.world.level.Explosion e) {
        return e.getIndirectSourceEntity() instanceof ArgosEntity || super.ignoreExplosion(e);
    }

    /** Entre los de la central no se pegan. */
    @Override
    public boolean isAlliedTo(Entity e) {
        return e instanceof ArgosEntity || e instanceof RodadorEntity || super.isAlliedTo(e);
    }
}
