package com.voltaje.defensa.proyectil;

import com.voltaje.defensa.Danos;
import com.voltaje.defensa.DefensaRegistro;
import com.voltaje.defensa.barrera.MuroBlindadoBlock;
import com.voltaje.defensa.nucleo.NucleoBlockEntity;

import net.minecraft.core.BlockPos;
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
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Las bombas del Dirigible: caen, estallan y hieren a jugadores y animales. No rompen bloques, pero agrietan los muros blindados
 * y le quitan vida al núcleo si caen a su lado.
 */
public class BombaEntity extends Projectile {

    private static final float RADIO = 4, DANO = 11;
    private static final int DANO_NUCLEO = 8;

    public BombaEntity(EntityType<? extends BombaEntity> type, Level level) {
        super(type, level);
    }

    /** La lanza para que caiga ahí dentro de {@code ticks} ticks, haciendo una parábola. */
    public static void lanzar(ServerLevel server, LivingEntity quien, Vec3 desde, Vec3 hasta, int ticks) {
        BombaEntity b = new BombaEntity(DefensaRegistro.BOMBA.get(), server);
        b.setPos(desde);
        b.setOwner(quien);
        Vec3 d = hasta.subtract(desde);
        // lo contrario de lo que hace tick(): frena un 2% por tick y cae 0,045
        double k = (1 - 0.98) / (1 - Math.pow(0.98, ticks));
        b.setDeltaMovement(d.x * k, d.y / ticks + 0.045 * (ticks - 1) / 2, d.z * k);
        server.addFreshEntity(b);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    protected boolean canHitEntity(Entity e) {
        return e instanceof LivingEntity && !(e instanceof Enemy) && e.isAlive() && !e.isSpectator();
    }

    @Override
    public void tick() {
        super.tick();
        HitResult hit = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
        if (level() instanceof ServerLevel server && (hit.getType() != HitResult.Type.MISS || tickCount > 200)) {
            estallar(server, hit.getType() != HitResult.Type.MISS ? hit.getLocation() : position());
            discard();
            return;
        }
        Vec3 v = getDeltaMovement();
        setPos(position().add(v));
        setDeltaMovement(v.x * 0.98, v.y - 0.045, v.z * 0.98);
        // cae de punta
        setYRot((float) Math.toDegrees(Math.atan2(v.x, v.z)));
        setXRot((float) Math.toDegrees(Math.atan2(v.y, v.horizontalDistance())));
        if (level().isClientSide)
            level().addParticle(ParticleTypes.SMOKE, getX(), getY() + 0.3, getZ(), 0, 0, 0);
    }

    private void estallar(ServerLevel server, Vec3 c) {
        Danos.efectoExplosion(server, c, 0.9f);
        for (LivingEntity e : server.getEntitiesOfClass(LivingEntity.class, AABB.ofSize(c, RADIO * 2, RADIO * 2, RADIO * 2),
                x -> x.isAlive() && !(x instanceof Enemy))) {
            double d = e.getBoundingBox().getCenter().distanceTo(c);
            if (d < RADIO)
                e.hurt(server.damageSources().explosion(this, getOwner()), DANO * (float) (1 - 0.6 * d / RADIO));
        }
        BlockPos p = BlockPos.containing(c);
        for (BlockPos q : BlockPos.betweenClosed(p.offset(-1, -1, -1), p.offset(1, 1, 1)))
            if (server.getBlockState(q).getBlock() instanceof MuroBlindadoBlock && random.nextInt(4) == 0)
                MuroBlindadoBlock.agrietar(server, q.immutable());
        NucleoBlockEntity n = NucleoBlockEntity.cercano(server, p, 4);
        if (n != null)
            n.danar(DANO_NUCLEO);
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
