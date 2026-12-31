package com.voltaje.espacio.venus;

import com.voltaje.espacio.EspacioRegistro;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Un pedrusco de roca al rojo: los que tira el coloso y los que le llueven alrededor. Al caer revienta, sin romper bloques. */
public class PedruscoEntity extends ThrowableProjectile {

    private static final double CAE = 0.045;

    public PedruscoEntity(EntityType<? extends PedruscoEntity> type, Level level) {
        super(type, level);
    }

    /** Con la curva justa para caer ahí. */
    static void tirar(ServerLevel server, LivingEntity quien, Vec3 de, Vec3 a) {
        PedruscoEntity p = new PedruscoEntity(EspacioRegistro.PEDRUSCO.get(), server);
        p.setOwner(quien);
        p.moveTo(de.x, de.y, de.z, 0, 0);
        Vec3 d = a.subtract(de);
        double h = d.horizontalDistance(), t = Math.max(10, h / 0.95);
        p.setDeltaMovement(d.x / t, d.y / t + CAE * t / 2, d.z / t);
        server.addFreshEntity(p);
    }

    static void caer(ServerLevel server, LivingEntity quien, Vec3 de) {
        PedruscoEntity p = new PedruscoEntity(EspacioRegistro.PEDRUSCO.get(), server);
        p.setOwner(quien);
        p.moveTo(de.x, de.y, de.z, 0, 0);
        p.setDeltaMovement(0, -0.5, 0);
        server.addFreshEntity(p);
        server.playSound(null, de.x, de.y - 12, de.z, SoundEvents.GHAST_SHOOT, net.minecraft.sounds.SoundSource.HOSTILE, 1.5f, 0.5f);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    protected double getDefaultGravity() {
        return CAE;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide)
            for (int i = 0; i < 3; i++)
                level().addParticle(i == 0 ? ParticleTypes.LARGE_SMOKE : ParticleTypes.FLAME, true, getX() + random.nextGaussian() * 0.3, getY() + 0.5 + random.nextGaussian() * 0.3, getZ() + random.nextGaussian() * 0.3, 0, 0, 0);
        else if (tickCount > 200)
            discard();
    }

    @Override
    protected boolean canHitEntity(Entity e) {
        return super.canHitEntity(e) && !(e instanceof ColosoEntity) && e != getOwner();
    }

    @Override
    protected void onHit(HitResult golpe) {
        super.onHit(golpe);
        if (!(level() instanceof ServerLevel server))
            return;
        server.sendParticles(ParticleTypes.EXPLOSION, getX(), getY() + 0.3, getZ(), 1, 0, 0, 0, 0);
        server.sendParticles(ParticleTypes.LAVA, getX(), getY() + 0.3, getZ(), 14, 0.5, 0.2, 0.5, 0);
        server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ColosoEntity.piedra()), getX(), getY() + 0.4, getZ(), 40, 0.6, 0.4, 0.6, 0.15);
        playSound(SoundEvents.GENERIC_EXPLODE.value(), 1.6f, 0.8f + random.nextFloat() * 0.3f);
        LivingEntity de = getOwner() instanceof LivingEntity v ? v : null;
        for (LivingEntity v : server.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(2.2), v -> v != de && !(v instanceof ColosoEntity) && !(v instanceof CangrejoEntity)))
            if (v.hurt(damageSources().mobProjectile(this, de), v.distanceToSqr(this) < 2.2 ? 11 : 6))
                v.igniteForSeconds(3);
        discard();
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double d) {
        return d < 96 * 96;
    }
}
