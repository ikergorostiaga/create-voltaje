package com.voltaje.jurasico.item;

import com.voltaje.jurasico.JurasicoItems;
import com.voltaje.jurasico.JurasicoRegistro;
import com.voltaje.jurasico.dino.DinoEntity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/** Un dardo tranquilizante en el aire. */
public class DardoEntity extends ThrowableItemProjectile {

    public DardoEntity(EntityType<? extends DardoEntity> t, Level l) {
        super(t, l);
    }

    public DardoEntity(Level l, LivingEntity quien) {
        super(JurasicoRegistro.DARDO.get(), quien, l);
    }

    @Override
    protected Item getDefaultItem() {
        return JurasicoItems.DARDO.get();
    }

    @Override
    protected double getDefaultGravity() {
        return 0.01;
    }

    @Override
    protected void onHitEntity(EntityHitResult h) {
        super.onHitEntity(h);
        LivingEntity quien = getOwner() instanceof LivingEntity v ? v : null;
        if (h.getEntity() instanceof DinoEntity d) {
            d.dardo(quien);
            if (!d.isTame() && !d.dormido() && quien != null && d.canAttack(quien))
                d.setTarget(quien);
        } else if (h.getEntity() instanceof LivingEntity e) {
            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 200, 4), quien);
            e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 200, 2), quien);
        }
        playSound(SoundEvents.ARROW_HIT, 1, 1.4f);
    }

    @Override
    protected void onHit(HitResult h) {
        super.onHit(h);
        if (level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.HAPPY_VILLAGER, getX(), getY(), getZ(), 5, 0.15, 0.15, 0.15, 0);
            discard();
        }
    }
}
