package com.voltaje.cromo.arma;

import org.jetbrains.annotations.Nullable;

import com.voltaje.cromo.CromoRegistro;
import com.voltaje.cromo.cuerpo.Armas;
import com.voltaje.cromo.cuerpo.Cerebro;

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
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** La bala de la pistola inteligente: una raya de luz que tuerce en el aire hacia su blanco. Las de los pandilleros van rectas. */
public class BalaEntity extends Projectile {

    private static final EntityDataAccessor<Integer> BLANCO = SynchedEntityData.defineId(BalaEntity.class, EntityDataSerializers.INT);
    private float dano = 6;

    public BalaEntity(EntityType<? extends BalaEntity> type, Level level) {
        super(type, level);
        setNoGravity(true);
    }

    /** Un disparo de {@code quien}. Si hay blanco y no es un monstruo quien dispara, lo persigue. */
    public static void disparar(LivingEntity quien, @Nullable LivingEntity blanco, float dano) {
        if (!(quien.level() instanceof ServerLevel server))
            return;
        BalaEntity b = CromoRegistro.BALA.get().create(server);
        if (b == null)
            return;
        boolean listo = quien instanceof net.minecraft.world.entity.player.Player;
        Vec3 mira = quien.getLookAngle(), der = Vec3.directionFromRotation(0, quien.getYRot() + 90);
        Vec3 boca = quien.getEyePosition().add(mira.scale(0.7)).add(der.scale(0.3)).add(0, -0.18, 0);
        Vec3 hacia = mira;
        if (!listo && blanco != null) {
            // los que no son jugadores no aciertan siempre
            double falla = 0.16 - 0.03 * server.getDifficulty().getId();
            hacia = blanco.getBoundingBox().getCenter().add(blanco.getDeltaMovement().multiply(6, 0, 6)).subtract(boca).normalize()
                    .add(quien.getRandom().nextGaussian() * falla * 0.6, quien.getRandom().nextGaussian() * falla * 0.4, quien.getRandom().nextGaussian() * falla * 0.6).normalize();
        }
        b.setOwner(quien);
        b.dano = dano;
        b.setPos(boca);
        b.entityData.set(BLANCO, listo && blanco != null ? blanco.getId() : -1);
        b.setDeltaMovement(hacia.scale(listo ? 1.5 : 1.7));
        b.girar();
        b.yRotO = b.getYRot();
        b.xRotO = b.getXRot();
        server.addFreshEntity(b);
        server.playSound(null, quien.getX(), quien.getEyeY(), quien.getZ(), CromoRegistro.SON_PISTOLA.get(), quien instanceof net.minecraft.world.entity.player.Player ? SoundSource.PLAYERS : SoundSource.HOSTILE, 0.8f,
                0.92f + quien.getRandom().nextFloat() * 0.16f);
        server.sendParticles(ParticleTypes.ELECTRIC_SPARK, boca.x, boca.y, boca.z, 3, 0.03, 0.03, 0.03, 0.08);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(BLANCO, -1);
    }

    /** El color de su raya: rosa la de un jugador, y la de una banda, el suyo. */
    public int color() {
        return getOwner() instanceof com.voltaje.cromo.gente.PandilleroEntity p ? p.getBanda() == com.voltaje.cromo.gente.PandilleroEntity.OXIDADOS ? 0xFF8A1E : 0x3FE8FF : 0xFF3CBE;
    }

    private void girar() {
        Vec3 v = getDeltaMovement();
        setYRot((float) Math.toDegrees(Math.atan2(v.x, v.z)));
        setXRot((float) Math.toDegrees(Math.atan2(v.y, v.horizontalDistance())));
    }

    @Override
    protected boolean canHitEntity(Entity x) {
        return x.isAlive() && x != getOwner() && !(x instanceof Projectile) && x.isPickable() && (!(getOwner() instanceof LivingEntity e) || !(x instanceof LivingEntity) || Armas.vale(e, x));
    }

    @Override
    public void tick() {
        super.tick();
        Vec3 v = getDeltaMovement();
        Entity t = level().getEntity(entityData.get(BLANCO));
        if (t != null && t.isAlive()) {
            Vec3 d = t.getBoundingBox().getCenter().subtract(position());
            if (d.lengthSqr() > 0.01) {
                Vec3 n = v.normalize().scale(0.62).add(d.normalize().scale(0.38));
                v = (n.lengthSqr() < 1e-4 ? d.normalize() : n.normalize()).scale(v.length());
                setDeltaMovement(v);
            }
        }
        HitResult hit = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
        if (level() instanceof ServerLevel server && (hit.getType() != HitResult.Type.MISS || tickCount > 40)) {
            if (hit instanceof EntityHitResult h) {
                LivingEntity e = getOwner() instanceof LivingEntity l ? l : null;
                h.getEntity().invulnerableTime = Math.min(h.getEntity().invulnerableTime, 8);
                h.getEntity().hurt(server.damageSources().mobProjectile(this, e), dano);
            }
            Vec3 p = hit.getType() == HitResult.Type.MISS ? position() : hit.getLocation();
            server.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.x, p.y, p.z, 6, 0.05, 0.05, 0.05, 0.12);
            discard();
            return;
        }
        setPos(position().add(v));
        girar();
    }

    /** El mejor blanco para quien apunta: el más centrado de los que tiene delante. */
    @Nullable
    public static LivingEntity blanco(LivingEntity quien) {
        var l = Armas.blancos(quien, 1);
        return l.isEmpty() || Cerebro.hackeado(l.get(0)) ? null : l.get(0);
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
    protected void addAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }
}
