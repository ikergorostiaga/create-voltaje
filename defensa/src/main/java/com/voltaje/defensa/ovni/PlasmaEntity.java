package com.voltaje.defensa.ovni;

import com.voltaje.defensa.Danos;
import com.voltaje.defensa.DefensaRegistro;
import com.voltaje.defensa.arma.ImpactoPayload;
import com.voltaje.defensa.basenemiga.TorretaEnemigaBlockEntity;
import com.voltaje.defensa.nucleo.NucleoBlockEntity;
import com.voltaje.defensa.torreta.TorretaBase;
import com.voltaje.defensa.vehiculo.VehiculoBlindado;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.entity.PartEntity;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Una bola de plasma. Las verdes son de los marcianos: hieren a los que no son monstruos, golpean al núcleo y dejan a las
 * torretas sin funcionar un momento. Las azules son las tuyas (fusil de plasma y platillo) y solo hieren a los enemigos.
 * Ninguna rompe bloques.
 */
public class PlasmaEntity extends Projectile {

    private static final EntityDataAccessor<Boolean> TUYA = SynchedEntityData.defineId(PlasmaEntity.class, EntityDataSerializers.BOOLEAN);
    private static final int VIDA = 50, APAGON = 70;
    private float dano = 5;
    /** Si es gorda, salpica alrededor. */
    private float radio = 0;

    public PlasmaEntity(EntityType<? extends PlasmaEntity> type, Level level) {
        super(type, level);
        setNoGravity(true);
    }

    public static PlasmaEntity lanzar(ServerLevel server, LivingEntity quien, Vec3 desde, Vec3 hasta, double rapidez, float dano, float radio, boolean tuya) {
        PlasmaEntity p = new PlasmaEntity(DefensaRegistro.PLASMA.get(), server);
        p.setOwner(quien);
        p.dano = dano;
        p.radio = radio;
        p.entityData.set(TUYA, tuya);
        p.setPos(desde);
        p.setDeltaMovement(hasta.subtract(desde).normalize().scale(rapidez));
        p.girar();
        p.yRotO = p.getYRot();
        p.xRotO = p.getXRot();
        server.addFreshEntity(p);
        return p;
    }

    public boolean tuya() {
        return entityData.get(TUYA);
    }

    /** Suelta y sin dueño, para Ponder y para las fotos. */
    public void demo(boolean tuya, Vec3 rapidez) {
        entityData.set(TUYA, tuya);
        setDeltaMovement(rapidez);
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
        builder.define(TUYA, false);
    }

    private static Entity entero(Entity e) {
        return e instanceof PartEntity<?> p ? p.getParent() : e;
    }

    @Override
    protected boolean canHitEntity(Entity e) {
        Entity x = entero(e);
        if (!x.isAlive() || x.isSpectator() || x == getOwner() || getOwner() != null && getOwner().getRootVehicle() == x)
            return false;
        if (tuya())
            return x instanceof Enemy || x instanceof Player o && getOwner() instanceof Player p && p.canHarmPlayer(o) && !o.isPassengerOfSameVehicle(p);
        return !(x instanceof Enemy) && (x instanceof LivingEntity || x instanceof VehiculoBlindado);
    }

    @Override
    public void tick() {
        super.tick();
        HitResult hit = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
        if (level() instanceof ServerLevel server) {
            if (hit.getType() != HitResult.Type.MISS) {
                dar(server, hit);
                discard();
                return;
            }
            if (tickCount > VIDA) {
                discard();
                return;
            }
        }
        setPos(position().add(getDeltaMovement()));
        if (level().isClientSide && random.nextInt(3) == 0)
            level().addParticle(tuya() ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.GLOW, getX(), getY(), getZ(), 0, 0, 0);
    }

    private void dar(ServerLevel server, HitResult hit) {
        Vec3 c = hit.getLocation();
        LivingEntity quien = getOwner() instanceof LivingEntity l ? l : null;
        Entity dado = hit instanceof EntityHitResult e ? e.getEntity() : null;
        if (dado != null)
            herir(server, dado, dano, quien);
        else if (hit instanceof BlockHitResult b)
            enBloque(server, b.getBlockPos());
        if (radio > 0)
            for (LivingEntity e : server.getEntitiesOfClass(LivingEntity.class, AABB.ofSize(c, radio * 2, radio * 2, radio * 2), this::canHitEntity))
                if (e != entero(dado == null ? this : dado) && e.getBoundingBox().getCenter().distanceTo(c) < radio + e.getBbWidth() / 2)
                    herir(server, e, dano * 0.6f, quien);
        server.sendParticles(ParticleTypes.ELECTRIC_SPARK, c.x, c.y, c.z, 6, 0.1, 0.1, 0.1, 0.3);
        server.sendParticles(tuya() ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.GLOW, c.x, c.y, c.z, 8, 0.15, 0.15, 0.15, 0.08);
        server.playSound(null, c.x, c.y, c.z, DefensaRegistro.SON_PLASMA_GOLPE.get(), tuya() ? SoundSource.PLAYERS : SoundSource.HOSTILE, 0.9f, 0.9f + random.nextFloat() * 0.25f);
    }

    private void herir(ServerLevel server, Entity e, float cuanto, LivingEntity quien) {
        var tipo = quien == null ? Danos.torreta(server) : server.damageSources().source(Danos.DISPARO, quien);
        if (e instanceof LivingEntity vivo) {
            vivo.invulnerableTime = 0;
            vivo.hurt(tipo, cuanto);
            vivo.invulnerableTime = 0;
            // la cruz de "le has dado"
            if (tuya() && quien instanceof ServerPlayer p && !(p.getVehicle() instanceof VehiculoBlindado))
                PacketDistributor.sendToPlayer(p, new ImpactoPayload(!vivo.isAlive()));
        } else
            e.hurt(tipo, cuanto);
    }

    private void enBloque(ServerLevel server, BlockPos p) {
        BlockEntity be = server.getBlockEntity(p);
        if (tuya()) {
            if (be instanceof TorretaEnemigaBlockEntity t)
                t.golpe(server, dano);
            return;
        }
        if (be instanceof TorretaBase t)
            t.sabotear(APAGON);
        NucleoBlockEntity n = be instanceof NucleoBlockEntity x ? x : null;
        if (n != null)
            n.danar(Math.max(1, Math.round(dano * 0.35f)));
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
