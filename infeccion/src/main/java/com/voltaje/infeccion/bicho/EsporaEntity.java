package com.voltaje.infeccion.bicho;

import com.voltaje.infeccion.InfeccionItems;
import com.voltaje.infeccion.InfeccionRegistro;
import com.voltaje.infeccion.mal.Contagio;
import com.voltaje.infeccion.mal.Enfermedad;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Una bola de esporas: al dar deja una nube. */
public class EsporaEntity extends ThrowableItemProjectile {

    public EsporaEntity(EntityType<? extends EsporaEntity> type, Level level) {
        super(type, level);
    }

    /** Con la curva justa para caer ahí. */
    public static void lanzar(Level l, LivingEntity quien, Vec3 de, Vec3 a) {
        EsporaEntity e = new EsporaEntity(InfeccionRegistro.ESPORA.get(), l);
        e.setOwner(quien);
        e.setPos(de);
        Vec3 d = a.subtract(de);
        double t = Math.max(6, d.horizontalDistance() / 0.95);
        e.setDeltaMovement(d.x / t, d.y / t + 0.03 * t / 2, d.z / t);
        l.addFreshEntity(e);
    }

    @Override
    protected Item getDefaultItem() {
        return InfeccionItems.BOLA_ESPORAS.get();
    }

    @Override
    protected boolean canHitEntity(Entity e) {
        return super.canHitEntity(e) && !(e instanceof Mutado);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide)
            for (int i = 0; i < 2; i++)
                level().addParticle(Enfermedad.VERDE, getX() + random.nextGaussian() * 0.1, getY() + random.nextGaussian() * 0.1, getZ() + random.nextGaussian() * 0.1, 0, 0, 0);
    }

    @Override
    protected void onHitEntity(EntityHitResult h) {
        super.onHitEntity(h);
        if (h.getEntity() instanceof LivingEntity v && v.hurt(damageSources().thrown(this, getOwner()), 4) && !Enfermedad.respiraBien(v))
            Contagio.sumar(v, 6);
    }

    @Override
    protected void onHit(HitResult h) {
        super.onHit(h);
        if (level() instanceof ServerLevel l) {
            l.playSound(null, blockPosition(), InfeccionRegistro.SON_REVIENTA.get(), getSoundSource(), 0.8f, 1.5f);
            HinchadoEntity.nube(l, position(), 1.9f, 80, getOwner() instanceof LivingEntity v ? v : null);
            discard();
        }
    }
}
