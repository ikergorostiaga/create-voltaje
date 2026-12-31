package com.voltaje.infeccion.bicho;

import java.util.EnumSet;

import com.voltaje.infeccion.InfeccionRegistro;
import com.voltaje.infeccion.mal.Contagio;
import com.voltaje.infeccion.mal.Enfermedad;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** El hinchado: lento y lleno de esporas. Escupe bolas de esporas desde lejos, y de cerca (o al morir) revienta. */
public class HinchadoEntity extends MutadoEntity {

    /** Lo que lleva hinchándose: a 30 revienta. */
    private static final EntityDataAccessor<Integer> HINCHA = SynchedEntityData.defineId(HinchadoEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> ESCUPE = SynchedEntityData.defineId(HinchadoEntity.class, EntityDataSerializers.INT);
    public static final int REVIENTA = 30;
    private boolean reventado = false;

    public HinchadoEntity(EntityType<? extends HinchadoEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder atributos() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 36).add(Attributes.ATTACK_DAMAGE, 4).add(Attributes.MOVEMENT_SPEED, 0.19).add(Attributes.FOLLOW_RANGE, 30).add(Attributes.KNOCKBACK_RESISTANCE, 0.6);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(HINCHA, 0);
        b.define(ESCUPE, 0);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        goalSelector.addGoal(2, new Escupir());
    }

    public int hincha() {
        return entityData.get(HINCHA);
    }

    public int escupe() {
        return entityData.get(ESCUPE);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (escupe() > 0)
            entityData.set(ESCUPE, escupe() - 1);
        LivingEntity t = getTarget();
        boolean cerca = t != null && t.isAlive() && distanceToSqr(t) < 7;
        int h = Math.max(0, hincha() + (cerca ? 1 : -1));
        if (h == 1 && cerca)
            playSound(SoundEvents.CREEPER_PRIMED, 1.2f, 0.5f);
        entityData.set(HINCHA, h);
        if (h >= REVIENTA && level() instanceof ServerLevel l) {
            reventar(l);
            discard();
        }
    }

    /** Suelta todas sus esporas. */
    public void reventar(ServerLevel l) {
        if (reventado)
            return;
        reventado = true;
        l.playSound(null, blockPosition(), InfeccionRegistro.SON_REVIENTA.get(), getSoundSource(), 2, 0.8f);
        l.sendParticles(ParticleTypes.EXPLOSION, getX(), getY(0.5), getZ(), 2, 0.5, 0.5, 0.5, 0);
        l.sendParticles(Enfermedad.VERDE, getX(), getY(0.6), getZ(), 120, 1.6, 1, 1.6, 0.1);
        for (LivingEntity v : l.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(3.2), v -> v != this && !(v instanceof Mutado) && v.isAlive())) {
            v.hurt(damageSources().mobAttack(this), 7);
            Vec3 d = v.position().subtract(position()).normalize();
            v.push(d.x * 0.8, 0.35, d.z * 0.8);
            v.hurtMarked = true;
            if (!Enfermedad.respiraBien(v))
                Contagio.sumar(v, 9);
        }
        nube(l, position(), 3.4f, 160, this);
    }

    /** Una nube de esporas que dura un rato. */
    public static void nube(ServerLevel l, Vec3 p, float radio, int dura, LivingEntity de) {
        AreaEffectCloud n = new AreaEffectCloud(l, p.x, p.y, p.z);
        n.setOwner(de);
        n.setRadius(radio);
        n.setRadiusPerTick(-radio / dura * 0.6f);
        n.setDuration(dura);
        n.setWaitTime(4);
        n.setParticle(Enfermedad.VERDE);
        n.addEffect(new MobEffectInstance(InfeccionRegistro.ESPORAS, 45, 0, false, false, true));
        l.addFreshEntity(n);
    }

    @Override
    public void die(DamageSource d) {
        super.die(d);
        if (level() instanceof ServerLevel l)
            reventar(l);
    }

    @Override
    protected float contagia() {
        return 8;
    }

    @Override
    protected EntityType<? extends Entity> sano() {
        return EntityType.VILLAGER;
    }

    @Override
    public Cepa cepa() {
        return Cepa.HINCHADO;
    }

    /** Se pone a buena distancia y escupe. */
    private class Escupir extends Goal {

        private int espera = 20;

        Escupir() {
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return getTarget() != null && getTarget().isAlive();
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
            getLookControl().setLookAt(t, 30, 30);
            double d = distanceToSqr(t);
            boolean ve = getSensing().hasLineOfSight(t);
            if (d > 13 * 13 || !ve || d < 16)
                getNavigation().moveTo(t, d < 16 ? 1.35 : 1);
            else
                getNavigation().stop();
            if (--espera <= 0 && ve && d < 20 * 20 && d > 12) {
                espera = 55 + random.nextInt(25);
                entityData.set(ESCUPE, 12);
                EsporaEntity.lanzar(level(), HinchadoEntity.this, getEyePosition(), t.getEyePosition().add(0, -0.3, 0));
                playSound(SoundEvents.LLAMA_SPIT, 1.4f, 0.6f);
            }
        }
    }
}
