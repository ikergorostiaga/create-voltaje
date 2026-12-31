package com.voltaje.infeccion.cura;

import com.voltaje.infeccion.InfeccionItems;
import com.voltaje.infeccion.InfeccionRegistro;
import com.voltaje.infeccion.bicho.Mutado;
import com.voltaje.infeccion.foco.Focos;
import com.voltaje.infeccion.mal.Contagio;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** La granada en el aire, y luego la nube que deja. */
public class GranadaEntity extends ThrowableItemProjectile {

    public static final int DURA = 90;
    public static final double RADIO = 5;
    /** El azul de la cura, el mismo en todas partes. */
    public static final DustParticleOptions AZUL = new DustParticleOptions(new org.joml.Vector3f(0.3f, 0.85f, 1), 1.4f);

    /** Los ticks que le quedan a la nube, o 0 si todavía vuela. */
    private static final EntityDataAccessor<Integer> NUBE = SynchedEntityData.defineId(GranadaEntity.class, EntityDataSerializers.INT);

    public GranadaEntity(EntityType<? extends GranadaEntity> t, Level l) {
        super(t, l);
    }

    public GranadaEntity(Level l, LivingEntity quien) {
        super(InfeccionRegistro.GRANADA.get(), quien, l);
    }

    public GranadaEntity(Level l, double x, double y, double z) {
        super(InfeccionRegistro.GRANADA.get(), x, y, z, l);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(NUBE, 0);
    }

    @Override
    protected Item getDefaultItem() {
        return InfeccionItems.GRANADA.get();
    }

    public int nube() {
        return entityData.get(NUBE);
    }

    @Override
    protected void onHit(HitResult r) {
        super.onHit(r);
        if (level() instanceof ServerLevel l && nube() == 0)
            soltar(l);
    }

    /** Se abre aquí mismo. */
    public void soltar(ServerLevel l) {
        entityData.set(NUBE, DURA);
        setDeltaMovement(Vec3.ZERO);
        setNoGravity(true);
        l.playSound(null, blockPosition(), SoundEvents.SPLASH_POTION_BREAK, getSoundSource(), 1.2f, 0.7f);
        l.playSound(null, blockPosition(), InfeccionRegistro.SON_ROCIO.get(), getSoundSource(), 1.6f, 0.8f);
        l.sendParticles(ParticleTypes.CLOUD, getX(), getY() + 0.3, getZ(), 40, 0.4, 0.3, 0.4, 0.22);
        l.sendParticles(AZUL, getX(), getY() + 0.5, getZ(), 60, 1.4, 0.7, 1.4, 0);
    }

    @Override
    public void tick() {
        if (nube() == 0) {
            super.tick();
            if (level().isClientSide)
                level().addParticle(AZUL, getX(), getY() + 0.1, getZ(), 0, 0, 0);
            return;
        }
        baseTick();
        if (level().isClientSide) {
            for (int i = 0; i < 9; i++) {
                double a = random.nextDouble() * Math.PI * 2, r = RADIO * Math.sqrt(random.nextDouble());
                level().addParticle(i % 3 == 0 ? ParticleTypes.CLOUD : AZUL, getX() + Math.cos(a) * r, getY() + random.nextDouble() * 2, getZ() + Math.sin(a) * r, 0, 0.02, 0);
            }
            return;
        }
        ServerLevel l = (ServerLevel) level();
        entityData.set(NUBE, nube() - 1);
        if (tickCount % 10 == 0) {
            double r = RADIO * Math.min(1, (DURA - nube()) / 40.0 + 0.3);
            Focos.de(l).limpiar(l, blockPosition(), r, 90);
            for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(RADIO, 2.5, RADIO), LivingEntity::isAlive)) {
                if (e instanceof Mutado m)
                    m.recibirCura(l, 14);
                else
                    Contagio.bajar(e, 6, 0);
            }
        }
        if (nube() <= 0)
            discard();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag t) {
        super.addAdditionalSaveData(t);
        t.putInt("Nube", nube());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag t) {
        super.readAdditionalSaveData(t);
        entityData.set(NUBE, t.getInt("Nube"));
    }
}
