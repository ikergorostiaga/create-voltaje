package com.voltaje.enjambre.caza;

import com.voltaje.enjambre.EnjambreRegistro;
import com.voltaje.enjambre.ser.Ataques;
import com.voltaje.enjambre.ser.CriaEntity;
import com.voltaje.enjambre.ser.Cuerpo;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/** La red electrificada del capitán: se abre en el aire y a quien pilla le da un calambre que no le deja hacer nada. */
public class RedEntity extends ThrowableProjectile {

    /** Lo que dura el calambre. */
    public static final int CALAMBRE = 64;

    public RedEntity(EntityType<? extends RedEntity> t, Level l) {
        super(t, l);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
    }

    @Override
    protected double getDefaultGravity() {
        return 0.02;
    }

    @Override
    protected boolean canHitEntity(Entity e) {
        return super.canHitEntity(e) && !(e instanceof CazadorEntity);
    }

    @Override
    protected void onHitEntity(EntityHitResult h) {
        super.onHitEntity(h);
        if (level().isClientSide || !(h.getEntity() instanceof LivingEntity v))
            return;
        if (v instanceof ServerPlayer p && Cuerpo.alien(p) != null) {
            Cuerpo c = Cuerpo.de(p);
            // a un charco se le escurre
            if (c.liquido || c.nucleo > 0)
                return;
            Caza.calambre(p, c, CALAMBRE);
        } else if (v instanceof CriaEntity)
            v.hurt(Caza.electrico(level(), getOwner()), 8);
        else
            v.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, 40, 3));
    }

    @Override
    protected void onHit(HitResult h) {
        super.onHit(h);
        if (level() instanceof ServerLevel l) {
            l.sendParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY(), getZ(), 30, 0.6, 0.4, 0.6, 0.2);
            Ataques.sonar(this, EnjambreRegistro.SON_RAYO.get(), 0.7f, 1.3f);
            discard();
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (tickCount > 60 && !level().isClientSide)
            discard();
    }
}
