package com.voltaje.central;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.Level;

/** Los que trabajaban en la central: brillan, envenenan al pegar y al morir dejan una nube radiactiva. No arden al sol. */
public class ZombiIrradiadoEntity extends Zombie {

    public ZombiIrradiadoEntity(EntityType<? extends ZombiIrradiadoEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder atributos() {
        return Zombie.createAttributes().add(Attributes.MAX_HEALTH, 26).add(Attributes.MOVEMENT_SPEED, 0.25).add(Attributes.ATTACK_DAMAGE, 4);
    }

    @Override
    protected boolean isSunSensitive() {
        return false;
    }

    @Override
    protected boolean convertsInWater() {
        return false;
    }

    @Override
    public boolean canBeAffected(MobEffectInstance e) {
        return !e.is(MobEffects.POISON) && !e.is(MobEffects.HUNGER) && super.canBeAffected(e);
    }

    @Override
    public boolean doHurtTarget(Entity e) {
        boolean ok = super.doHurtTarget(e);
        if (ok && e instanceof LivingEntity l && !(l instanceof net.minecraft.world.entity.player.Player p && com.voltaje.radiacion.Radiacion.piezasTraje(p) == 4)) {
            l.addEffect(new MobEffectInstance(MobEffects.POISON, 80), this);
            l.addEffect(new MobEffectInstance(MobEffects.HUNGER, 160), this);
        }
        return ok;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide && random.nextInt(9) == 0)
            level().addParticle(Central.VERDE, getRandomX(0.6), getRandomY(), getRandomZ(0.6), 0, 0.02, 0);
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (level() instanceof ServerLevel s) {
            Central.nube(s, position(), 2.1f, 110, null);
            s.sendParticles(ParticleTypes.ITEM_SLIME, getX(), getY(0.6), getZ(), 14, 0.3, 0.4, 0.3, 0.1);
        }
    }
}
