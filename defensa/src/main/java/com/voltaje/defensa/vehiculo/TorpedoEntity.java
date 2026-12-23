package com.voltaje.defensa.vehiculo;

import org.jetbrains.annotations.Nullable;

import com.voltaje.defensa.Danos;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** El torpedo del submarino: corre bajo el agua dejando burbujas, persigue a los enemigos que tenga delante y estalla. */
public class TorpedoEntity extends Projectile {

    private static final float RADIO = 5.5f, DANO = 45;
    private static final double BUSCA = 28;

    @Nullable
    private LivingEntity objetivo;

    public TorpedoEntity(EntityType<? extends TorpedoEntity> type, Level level) {
        super(type, level);
        setNoGravity(true);
    }

    void lanzar(Vec3 desde, Vec3 hasta, LivingEntity quien, @Nullable LivingEntity objetivo) {
        setOwner(quien);
        setPos(desde);
        this.objetivo = objetivo;
        setDeltaMovement(hasta.subtract(desde).normalize().scale(0.35));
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
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        HitResult hit = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
        if (level() instanceof ServerLevel server && (hit.getType() != HitResult.Type.MISS || tickCount > 160)) {
            estallar(server, hit.getType() != HitResult.Type.MISS ? hit.getLocation() : position());
            return;
        }
        Vec3 v = getDeltaMovement();
        setPos(position().add(v));
        if (!isInWater() && tickCount > 1)
            // fuera del agua no tiene de dónde empujar: cae
            v = v.add(0, -0.06, 0);
        else {
            if (!level().isClientSide)
                v = perseguir(v);
            if (v.length() < 1.1)
                v = v.scale(1.08);
        }
        setDeltaMovement(v);
        girar();
        if (level().isClientSide)
            for (int i = 0; i < 4; i++)
                level().addParticle(ParticleTypes.BUBBLE, getX() - v.x * i / 4 + random.nextGaussian() * 0.06, getY() - v.y * i / 4 + random.nextGaussian() * 0.06,
                        getZ() - v.z * i / 4 + random.nextGaussian() * 0.06, 0, 0.02, 0);
    }

    /** Se va girando poco a poco hacia el enemigo que tenga más de frente. */
    private Vec3 perseguir(Vec3 v) {
        Vec3 dir = v.normalize();
        if (objetivo == null || !objetivo.isAlive() || !objetivo.isInWater())
            objetivo = tickCount % 5 != 0 ? null : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(BUSCA), e -> canHitEntity(e) && e.isInWater()).stream()
                    .filter(e -> e.getBoundingBox().getCenter().subtract(position()).normalize().dot(dir) > 0.75)
                    .min(java.util.Comparator.comparingDouble(e -> e.distanceToSqr(this))).orElse(null);
        if (objetivo == null)
            return v;
        Vec3 hacia = objetivo.getBoundingBox().getCenter().subtract(position()).normalize();
        return dir.scale(0.82).add(hacia.scale(0.18)).normalize().scale(v.length());
    }

    private void estallar(ServerLevel server, Vec3 c) {
        Danos.explosion(server, c, RADIO, DANO, getOwner() == null ? null : getOwner().getUUID());
        Danos.efectoExplosion(server, c, 0.75f);
        Danos.particulas(server, ParticleTypes.BUBBLE, c, 120, 1.6, 0.4);
        // si está cerca de la superficie, levanta una columna de agua
        BlockPos p = BlockPos.containing(c);
        for (int i = 0; i < 10; i++)
            if (server.getFluidState(p.above(i)).is(FluidTags.WATER) && server.getBlockState(p.above(i + 1)).isAir()) {
                double y = p.getY() + i + 1;
                Danos.particulas(server, ParticleTypes.SPLASH, new Vec3(c.x, y, c.z), 160, 1.1, 0.3);
                for (int k = 0; k < 7; k++)
                    Danos.particulas(server, ParticleTypes.CLOUD, new Vec3(c.x, y + k * 0.8, c.z), 6, 0.35 + k * 0.05, 0.03);
                server.playSound(null, c.x, y, c.z, SoundEvents.GENERIC_SPLASH, SoundSource.PLAYERS, 2.5f, 0.6f);
                break;
            }
        discard();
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
