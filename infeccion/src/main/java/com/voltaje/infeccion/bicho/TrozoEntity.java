package com.voltaje.infeccion.bicho;

import com.voltaje.infeccion.InfeccionRegistro;
import com.voltaje.infeccion.red.Red;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Un trozo de suelo que ha arrancado el Mutante. */
public class TrozoEntity extends ThrowableProjectile {

    private static final EntityDataAccessor<BlockState> BLOQUE = SynchedEntityData.defineId(TrozoEntity.class, EntityDataSerializers.BLOCK_STATE);
    private static final double CAE = 0.05;

    public TrozoEntity(EntityType<? extends TrozoEntity> type, Level level) {
        super(type, level);
    }

    static void tirar(ServerLevel l, LivingEntity quien, Vec3 de, Vec3 a, BlockState st) {
        TrozoEntity p = new TrozoEntity(InfeccionRegistro.TROZO.get(), l);
        p.setOwner(quien);
        p.entityData.set(BLOQUE, st);
        p.moveTo(de.x, de.y, de.z, 0, 0);
        Vec3 d = a.subtract(de);
        double t = Math.max(8, d.horizontalDistance() / 1.05);
        p.setDeltaMovement(d.x / t, d.y / t + CAE * t / 2, d.z / t);
        l.addFreshEntity(p);
    }

    public BlockState bloque() {
        return entityData.get(BLOQUE);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        b.define(BLOQUE, Blocks.DIRT.defaultBlockState());
    }

    @Override
    protected double getDefaultGravity() {
        return CAE;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide)
            level().addParticle(new BlockParticleOption(ParticleTypes.BLOCK, bloque()), getRandomX(1), getRandomY(), getRandomZ(1), 0, 0, 0);
        else if (tickCount > 200)
            discard();
    }

    @Override
    protected boolean canHitEntity(Entity e) {
        return super.canHitEntity(e) && !(e instanceof Mutado) && e != getOwner();
    }

    @Override
    protected void onHit(HitResult h) {
        super.onHit(h);
        if (!(level() instanceof ServerLevel l))
            return;
        l.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, bloque()), getX(), getY() + 0.5, getZ(), 90, 0.8, 0.5, 0.8, 0.2);
        l.sendParticles(ParticleTypes.POOF, getX(), getY() + 0.3, getZ(), 16, 0.8, 0.3, 0.8, 0.06);
        l.playSound(null, blockPosition(), InfeccionRegistro.SON_GOLPE.get(), getSoundSource(), 2, 1.2f);
        Red.temblar(l, position(), 0.7f, 10, 18);
        LivingEntity de = getOwner() instanceof LivingEntity v ? v : null;
        for (LivingEntity v : l.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(2), v -> v != de && !(v instanceof Mutado)))
            if (v.hurt(damageSources().mobProjectile(this, de), v.distanceToSqr(this) < 3 ? 12 : 7)) {
                Vec3 k = v.position().subtract(position()).multiply(1, 0, 1).normalize();
                v.push(k.x * 0.7, 0.35, k.z * 0.7);
                v.hurtMarked = true;
            }
        discard();
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double d) {
        return d < 96 * 96;
    }
}
