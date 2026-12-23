package com.voltaje.defensa.canon;

import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import com.voltaje.defensa.Danos;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** El obús del cañón pesado: va recto y muy rápido, y estalla con fuerza. Solo hiere a los enemigos y no rompe bloques. */
public class ObusEntity extends Projectile {

    public static final double VELOCIDAD = 3;
    private static final float RADIO = 5;

    private float dano = 60;
    @Nullable
    private UUID dueno;

    public ObusEntity(EntityType<? extends ObusEntity> type, Level level) {
        super(type, level);
        setNoGravity(true);
    }

    public void lanzar(Vec3 desde, Vec3 hasta, float dano, @Nullable UUID dueno) {
        this.dano = dano;
        this.dueno = dueno;
        setPos(desde);
        setDeltaMovement(hasta.subtract(desde).normalize().scale(VELOCIDAD));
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
            Vec3 c = hit.getType() == HitResult.Type.ENTITY && hit instanceof net.minecraft.world.phys.EntityHitResult eh
                    ? eh.getEntity().getBoundingBox().getCenter() : hit.getType() == HitResult.Type.BLOCK ? hit.getLocation() : position();
            Danos.explosion(server, c, RADIO, dano, dueno);
            Danos.efectoExplosion(server, c, 0.7f);
            Danos.particulas(server, ParticleTypes.FLAME, c, 40, 0.8, 0.15);
            discard();
            return;
        }
        Vec3 v = getDeltaMovement();
        setPos(position().add(v));
        girar();
        if (level().isClientSide)
            for (int i = 0; i < 3; i++)
                level().addParticle(ParticleTypes.LARGE_SMOKE, getX() - v.x * i / 3, getY() - v.y * i / 3, getZ() - v.z * i / 3, 0, 0, 0);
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
