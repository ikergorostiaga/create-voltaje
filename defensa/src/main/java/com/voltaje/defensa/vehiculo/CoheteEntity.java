package com.voltaje.defensa.vehiculo;

import com.voltaje.defensa.Danos;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** El cohete del mecha, del helicóptero y del lanzacohetes: sale recto hacia donde se apunta, acelera y estalla. Solo hiere a los enemigos y no rompe bloques. */
public class CoheteEntity extends Projectile {

    private static final float RADIO = 4, DANO = 28;
    private float dano = DANO;

    public CoheteEntity(EntityType<? extends CoheteEntity> type, Level level) {
        super(type, level);
        setNoGravity(true);
    }

    void lanzar(Vec3 desde, Vec3 hasta, LivingEntity quien) {
        lanzar(desde, hasta, quien, DANO);
    }

    public void lanzar(Vec3 desde, Vec3 hasta, LivingEntity quien, float dano) {
        this.dano = dano;
        setOwner(quien);
        setPos(desde);
        setDeltaMovement(hasta.subtract(desde).normalize().scale(0.8));
        girar();
        yRotO = getYRot();
        xRotO = getXRot();
    }

    private void girar() {
        Vec3 v = getDeltaMovement();
        setYRot((float) Math.toDegrees(Math.atan2(v.x, v.z)));
        setXRot((float) Math.toDegrees(Math.atan2(v.y, v.horizontalDistance())));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    protected boolean canHitEntity(Entity e) {
        return e instanceof Enemy && e.isAlive();
    }

    @Override
    public void tick() {
        super.tick();
        HitResult hit = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
        if (level() instanceof ServerLevel server && (hit.getType() != HitResult.Type.MISS || tickCount > 60)) {
            Vec3 c = hit.getType() != HitResult.Type.MISS ? hit.getLocation() : position();
            Danos.explosion(server, c, RADIO, dano, getOwner() == null ? null : getOwner().getUUID());
            Danos.efectoExplosion(server, c, 1.1f);
            discard();
            return;
        }
        Vec3 v = getDeltaMovement();
        setPos(position().add(v));
        if (v.length() < 2.2)
            setDeltaMovement(v.scale(1.12));
        girar();
        if (level().isClientSide)
            for (int i = 0; i < 2; i++) {
                level().addParticle(ParticleTypes.FLAME, getX() - v.x * i / 2, getY() - v.y * i / 2, getZ() - v.z * i / 2, 0, 0, 0);
                level().addParticle(ParticleTypes.LARGE_SMOKE, getX() - v.x * i / 2, getY() - v.y * i / 2, getZ() - v.z * i / 2, 0, 0, 0);
            }
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double d) {
        return d < 160 * 160;
    }
}
