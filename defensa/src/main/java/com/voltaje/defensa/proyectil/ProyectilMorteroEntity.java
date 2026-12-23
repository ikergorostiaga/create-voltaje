package com.voltaje.defensa.proyectil;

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

/** El proyectil del mortero: hace una parábola y estalla al caer. Solo hiere a los enemigos. */
public class ProyectilMorteroEntity extends Projectile {

    private static final double GRAVEDAD = 0.05;
    private static final float RADIO = 4;

    private float dano = 14;
    @Nullable
    private UUID dueno;

    public ProyectilMorteroEntity(EntityType<? extends ProyectilMorteroEntity> type, Level level) {
        super(type, level);
    }

    /** Lo pone en {@code desde} con la velocidad justa para caer en {@code hasta}. */
    public void lanzar(Vec3 desde, Vec3 hasta, float dano, @Nullable UUID dueno) {
        this.dano = dano;
        this.dueno = dueno;
        setPos(desde);
        int t = vuelo(desde, hasta);
        Vec3 d = hasta.subtract(desde);
        // cada tick se mueve y luego pierde GRAVEDAD de subida, así que en t ticks cae GRAVEDAD * t(t-1)/2
        setDeltaMovement(d.x / t, (d.y + GRAVEDAD * t * (t - 1) / 2) / t, d.z / t);
        girar();
        yRotO = getYRot();
        xRotO = getXRot();
    }

    /** Ticks que tarda en llegar. */
    public static int vuelo(Vec3 desde, Vec3 hasta) {
        return 30 + (int) (hasta.subtract(desde).horizontalDistance() * 0.6);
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
        if (level() instanceof ServerLevel server && (hit.getType() != HitResult.Type.MISS || tickCount > 300)) {
            Vec3 c = hit.getType() != HitResult.Type.MISS ? hit.getLocation() : position();
            Danos.explosion(server, c, RADIO, dano, dueno);
            Danos.efectoExplosion(server, c, 1f);
            discard();
            return;
        }
        Vec3 v = getDeltaMovement();
        setPos(position().add(v));
        setDeltaMovement(v.x, v.y - GRAVEDAD, v.z);
        girar();
        if (level().isClientSide)
            level().addParticle(ParticleTypes.SMOKE, getX(), getY(), getZ(), 0, 0, 0);
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double d) {
        return d < 128 * 128;
    }
}
