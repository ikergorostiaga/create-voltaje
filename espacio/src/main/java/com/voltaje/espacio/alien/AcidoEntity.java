package com.voltaje.espacio.alien;

import com.voltaje.espacio.EspacioRegistro;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/** Una bola de ácido: hace daño y frena a quien le da, y salpica un poco alrededor. */
public class AcidoEntity extends ThrowableProjectile {

    public AcidoEntity(EntityType<? extends AcidoEntity> type, Level level) {
        super(type, level);
    }

    AcidoEntity(LivingEntity quien, Level level) {
        super(EspacioRegistro.ACIDO.get(), quien, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    protected double getDefaultGravity() {
        return 0.02;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide && tickCount % 2 == 0)
            level().addParticle(ParticleTypes.ITEM_SLIME, getX(), getY() + 0.2, getZ(), 0, 0, 0);
        if (!level().isClientSide && tickCount > 120)
            discard();
    }

    @Override
    protected boolean canHitEntity(Entity e) {
        return super.canHitEntity(e) && !Bicho.es(e);
    }

    @Override
    protected void onHitEntity(EntityHitResult golpe) {
        super.onHitEntity(golpe);
        quemar(golpe.getEntity(), getOwner() instanceof ReinaEntity ? 9 : 5);
    }

    private void quemar(Entity e, float dano) {
        if (e.hurt(damageSources().mobProjectile(this, getOwner() instanceof LivingEntity v ? v : null), dano) && e instanceof LivingEntity v)
            v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 1));
    }

    @Override
    protected void onHit(HitResult golpe) {
        super.onHit(golpe);
        if (!(level() instanceof ServerLevel server))
            return;
        server.sendParticles(ParticleTypes.ITEM_SLIME, getX(), getY() + 0.1, getZ(), 18, 0.25, 0.15, 0.25, 0.1);
        server.sendParticles(ParticleTypes.SNEEZE, getX(), getY() + 0.2, getZ(), 8, 0.3, 0.2, 0.3, 0.01);
        playSound(SoundEvents.SLIME_SQUISH, 0.9f, 0.7f + random.nextFloat() * 0.3f);
        for (LivingEntity v : server.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(1.2), v -> !Bicho.es(v) && !(golpe instanceof EntityHitResult g && g.getEntity() == v)))
            quemar(v, 2);
        discard();
    }
}
