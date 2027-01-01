package com.voltaje.heroe.traje;

import java.util.Comparator;

import org.jetbrains.annotations.Nullable;

import com.voltaje.heroe.HeroeRegistro;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Un misil de los hombros: sale en abanico, persigue a su blanco y estalla sin romper nada. */
public class MisilEntity extends Projectile {

    private static final EntityDataAccessor<Integer> BLANCO = SynchedEntityData.defineId(MisilEntity.class, EntityDataSerializers.INT);
    private static final double RADIO = 2.6;

    private float dano = 8;

    public MisilEntity(EntityType<? extends MisilEntity> type, Level level) {
        super(type, level);
        setNoGravity(true);
    }

    public static void lanzar(ServerLevel server, LivingEntity e, @Nullable Entity blanco, float dano, int cual) {
        MisilEntity m = HeroeRegistro.MISIL.get().create(server);
        if (m == null)
            return;
        m.setOwner(e);
        m.dano = dano;
        Vec3 mira = e.getLookAngle(), izq = new Vec3(mira.z, 0, -mira.x).normalize();
        // tres de cada hombro
        m.setPos(e.getEyePosition().add(izq.scale((cual % 2 == 0 ? 0.5 : -0.5) * e.getScale())).add(0, 0.1, 0));
        m.entityData.set(BLANCO, blanco == null ? -1 : blanco.getId());
        // en abanico, y luego cada uno gira hacia el suyo
        double a = cual * 2.4;
        m.setDeltaMovement(mira.scale(0.75).add(izq.scale((cual % 2 == 0 ? 0.25 : -0.25) + Math.cos(a) * 0.15)).add(0, 0.4 + Math.sin(a) * 0.15, 0));
        m.girar();
        m.yRotO = m.getYRot();
        m.xRotO = m.getXRot();
        server.addFreshEntity(m);
        Armas.sonar(e, HeroeRegistro.SON_MISIL.get(), 0.8f, 0.95f + e.getRandom().nextFloat() * 0.15f);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(BLANCO, -1);
    }

    private void girar() {
        Vec3 v = getDeltaMovement();
        setYRot((float) Math.toDegrees(Math.atan2(v.x, v.z)));
        setXRot((float) Math.toDegrees(Math.atan2(v.y, v.horizontalDistance())));
    }

    @Override
    protected boolean canHitEntity(Entity x) {
        return x.isAlive() && x != getOwner() && !(x instanceof Projectile) && x.isPickable() && !(x instanceof Armas.Derribable) && (!(getOwner() instanceof LivingEntity e) || !(x instanceof LivingEntity) || Armas.vale(e, x));
    }

    @Override
    public void tick() {
        super.tick();
        Entity t = level().getEntity(entityData.get(BLANCO));
        if ((t == null || !t.isAlive()) && level() instanceof ServerLevel server && getOwner() instanceof LivingEntity e && tickCount % 4 == 0) {
            t = server.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(14), x -> (e instanceof net.minecraft.world.entity.Mob m ? x == m.getTarget() : x instanceof Enemy) && Armas.vale(e, x)).stream()
                    .min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
            if (t != null)
                entityData.set(BLANCO, t.getId());
        }
        Vec3 v = getDeltaMovement();
        double vel = Math.min(1.7, 0.6 + tickCount * 0.07);
        if (t != null && t.isAlive()) {
            Vec3 d = t.getBoundingBox().getCenter().subtract(position());
            double giro = tickCount < 4 ? 0.04 : Math.min(0.55, 0.16 + tickCount * 0.02);
            if (d.lengthSqr() > 0.01) {
                Vec3 n = v.normalize().scale(1 - giro).add(d.normalize().scale(giro));
                v = n.lengthSqr() < 1e-4 ? d.normalize() : n.normalize();
            }
            if (d.length() < 0.9 + t.getBbWidth() / 2 && level() instanceof ServerLevel server) {
                estallar(server);
                return;
            }
        } else
            v = v.normalize();
        setDeltaMovement(v.scale(vel));
        HitResult hit = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
        if (level() instanceof ServerLevel server && (hit.getType() != HitResult.Type.MISS || tickCount > 90)) {
            if (hit.getType() != HitResult.Type.MISS)
                setPos(hit.getLocation());
            estallar(server);
            return;
        }
        setPos(position().add(getDeltaMovement()));
        girar();
        // la estela empieza un poco más allá, para no tapar la vista al disparar
        if (level().isClientSide && tickCount > 3) {
            Vec3 paso = getDeltaMovement();
            for (int i = 0; i < 2; i++) {
                Vec3 cola = position().subtract(paso.scale(0.3 + i * 0.5));
                level().addParticle(i == 0 ? ParticleTypes.SMALL_FLAME : ParticleTypes.SMOKE, cola.x, cola.y, cola.z, 0, 0, 0);
            }
        }
    }

    private void estallar(ServerLevel server) {
        Vec3 c = position();
        LivingEntity e = getOwner() instanceof LivingEntity l ? l : null;
        for (LivingEntity x : server.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(RADIO), x -> e == null ? x.isAlive() : Armas.vale(e, x))) {
            double d = x.getBoundingBox().getCenter().distanceTo(c);
            float k = (float) Math.max(0.35, 1 - Math.max(0, d - 0.8) / (RADIO + 1));
            x.invulnerableTime = 0;
            if (x.hurt(server.damageSources().explosion(this, e), dano * k))
                x.knockback(0.35, c.x - x.getX(), c.z - x.getZ());
        }
        if (e != null)
            for (Entity x : server.getEntities(this, getBoundingBox().inflate(RADIO), x -> x instanceof Armas.Derribable))
                Armas.herir(e, x, dano, Vec3.ZERO, 0);
        server.sendParticles(ParticleTypes.EXPLOSION, c.x, c.y, c.z, 1, 0, 0, 0, 0);
        server.sendParticles(ParticleTypes.FLAME, c.x, c.y, c.z, 14, 0.15, 0.15, 0.15, 0.09);
        server.sendParticles(ParticleTypes.SMOKE, c.x, c.y, c.z, 12, 0.25, 0.25, 0.25, 0.04);
        server.playSound(null, c.x, c.y, c.z, HeroeRegistro.SON_ESTALLA.get(), SoundSource.PLAYERS, 1.4f, 0.9f + random.nextFloat() * 0.25f);
        discard();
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
        return d < 128 * 128;
    }
}
