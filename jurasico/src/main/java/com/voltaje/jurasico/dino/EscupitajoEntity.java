package com.voltaje.jurasico.dino;

import com.voltaje.jurasico.JurasicoItems;
import com.voltaje.jurasico.JurasicoRegistro;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/** Lo que escupe el dilofosaurio: ciega y envenena. */
public class EscupitajoEntity extends ThrowableItemProjectile {

    public EscupitajoEntity(EntityType<? extends EscupitajoEntity> t, Level l) {
        super(t, l);
    }

    public EscupitajoEntity(Level l, LivingEntity quien) {
        super(JurasicoRegistro.ESCUPITAJO.get(), quien, l);
    }

    @Override
    protected Item getDefaultItem() {
        return JurasicoItems.VENENO.get();
    }

    @Override
    protected double getDefaultGravity() {
        return 0.035;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide)
            for (int i = 0; i < 2; i++)
                level().addParticle(ParticleTypes.ITEM_SLIME, getRandomX(1), getRandomY(), getRandomZ(1), 0, 0, 0);
    }

    @Override
    protected void onHitEntity(EntityHitResult h) {
        super.onHitEntity(h);
        if (!(h.getEntity() instanceof LivingEntity e) || getOwner() instanceof DinoEntity d && !d.enemigo(e))
            return;
        float n = getOwner() instanceof DinoEntity d ? d.fuerza(1) : 5;
        e.hurt(damageSources().mobProjectile(this, getOwner() instanceof LivingEntity v ? v : null), n);
        e.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 100, 0), getOwner());
        e.addEffect(new MobEffectInstance(MobEffects.POISON, 120, 1), getOwner());
    }

    @Override
    protected void onHit(HitResult h) {
        super.onHit(h);
        if (level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.ITEM_SLIME, getX(), getY(), getZ(), 24, 0.3, 0.3, 0.3, 0.1);
            discard();
        }
    }
}
