package com.voltaje.cromo.ciber;

import org.jetbrains.annotations.Nullable;

import com.voltaje.cromo.CromoRegistro;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Una bola de luz que va recta. La usan el programa Pulso, los centinelas, el Daemon y el virus domesticado. */
public class PulsoEntity extends Projectile {

    private static final EntityDataAccessor<Integer> COLOR = SynchedEntityData.defineId(PulsoEntity.class, EntityDataSerializers.INT);
    private float dano = 4;

    public PulsoEntity(EntityType<? extends PulsoEntity> type, Level level) {
        super(type, level);
        setNoGravity(true);
    }

    /** Un disparo. Sin blanco, va hacia donde mira quien dispara, y corrige un poco si hay un enemigo casi en la mira. */
    public static boolean disparar(LivingEntity quien, @Nullable LivingEntity blanco, float dano, double falla) {
        if (!(quien.level() instanceof ServerLevel server))
            return false;
        Vec3 mira = quien.getLookAngle(), boca, hacia;
        boolean jugador = quien instanceof Player;
        if (jugador) {
            boca = quien.getEyePosition().add(mira.scale(0.6)).add(Vec3.directionFromRotation(0, quien.getYRot() + 90).scale(0.28)).add(0, -0.2, 0);
            Vec3 punto = quien.getEyePosition().add(mira.scale(24));
            LivingEntity cerca = enLaMira(quien);
            hacia = (cerca == null ? punto : cerca.getBoundingBox().getCenter()).subtract(boca).normalize();
        } else {
            boca = quien.getBoundingBox().getCenter().add(mira.scale(quien.getBbWidth() * 0.55));
            hacia = (blanco == null ? mira : blanco.getBoundingBox().getCenter().add(blanco.getDeltaMovement().multiply(3, 0, 3)).subtract(boca).normalize());
            var r = quien.getRandom();
            hacia = hacia.add(r.nextGaussian() * falla, r.nextGaussian() * falla, r.nextGaussian() * falla).normalize();
        }
        lanzar(server, quien, boca, hacia.scale(jugador ? 1.7 : 0.85), dano, jugador || quien instanceof MascotaEntity ? 0x38F0FF : 0xFF3B5C);
        server.playSound(null, boca.x, boca.y, boca.z, CromoRegistro.SON_PULSO.get(), jugador ? SoundSource.PLAYERS : SoundSource.HOSTILE, 0.6f, (jugador ? 1 : 0.75f) + quien.getRandom().nextFloat() * 0.1f);
        return true;
    }

    public static void lanzar(ServerLevel server, LivingEntity quien, Vec3 boca, Vec3 v, float dano, int color) {
        PulsoEntity b = CromoRegistro.PULSO.get().create(server);
        if (b == null)
            return;
        b.setOwner(quien);
        b.dano = dano;
        b.entityData.set(COLOR, color);
        b.setPos(boca);
        b.setDeltaMovement(v);
        server.addFreshEntity(b);
    }

    @Nullable
    private static LivingEntity enLaMira(LivingEntity quien) {
        Vec3 ojo = quien.getEyePosition(), mira = quien.getLookAngle();
        LivingEntity mejor = null;
        double tope = 0.985;
        for (ProgramaMalo m : quien.level().getEntitiesOfClass(ProgramaMalo.class, quien.getBoundingBox().expandTowards(mira.scale(28)).inflate(3), Entity::isAlive)) {
            Vec3 d = m.getBoundingBox().getCenter().subtract(ojo);
            double c = d.normalize().dot(mira);
            if (c > tope && d.lengthSqr() < 28 * 28 && quien.hasLineOfSight(m)) {
                tope = c;
                mejor = m;
            }
        }
        return mejor;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        b.define(COLOR, 0x38F0FF);
    }

    public int color() {
        return entityData.get(COLOR);
    }

    @Override
    protected boolean canHitEntity(Entity x) {
        if (!x.isAlive() || x == getOwner() || x instanceof Projectile || !x.isPickable() || x.isSpectator())
            return false;
        // entre ellos no se dan, y los nuestros tampoco a los nuestros
        if (getOwner() instanceof ProgramaMalo)
            return !(x instanceof ProgramaMalo);
        return !(getOwner() instanceof MascotaEntity m) || x != m.getOwner() && !(x instanceof Player);
    }

    @Override
    public void tick() {
        super.tick();
        Vec3 v = getDeltaMovement();
        HitResult hit = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
        if (level() instanceof ServerLevel server && (hit.getType() != HitResult.Type.MISS || tickCount > 60)) {
            if (hit instanceof EntityHitResult h) {
                LivingEntity e = getOwner() instanceof LivingEntity l ? l : null;
                h.getEntity().invulnerableTime = Math.min(h.getEntity().invulnerableTime, 10);
                h.getEntity().hurt(server.damageSources().mobProjectile(this, e), dano);
            }
            Vec3 p = hit.getType() == HitResult.Type.MISS ? position() : hit.getLocation();
            server.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.x, p.y, p.z, 7, 0.08, 0.08, 0.08, 0.15);
            discard();
            return;
        }
        setPos(position().add(v));
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double d) {
        return d < 96 * 96;
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag t) {
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag t) {
    }
}
