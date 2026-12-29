package com.voltaje.defensa.mar;

import com.voltaje.defensa.Danos;
import com.voltaje.defensa.DefensaRegistro;
import com.voltaje.defensa.barrera.MuroBlindadoBlock;
import com.voltaje.defensa.nucleo.NucleoBlockEntity;
import com.voltaje.defensa.torreta.TorretaBase;
import com.voltaje.defensa.vehiculo.VehiculoBlindado;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * La bala de los cañones piratas: una bola de hierro que vuela en parábola. Hace daño a los tuyos, a tus vehículos y al núcleo, agrieta
 * los muros blindados y deja las torretas atontadas un momento, pero no rompe tu base.
 */
public class BolaCanonEntity extends Projectile {

    private static final double GRAVEDAD = 0.05, RAPIDEZ = 1.5, RADIO = 2.8;
    private float dano = 7;

    public BolaCanonEntity(EntityType<? extends BolaCanonEntity> type, Level level) {
        super(type, level);
    }

    /** Sale de ahí y cae allí, por alto. */
    public static void lanzar(ServerLevel server, LivingEntity quien, Vec3 desde, Vec3 hasta, float dano) {
        BolaCanonEntity b = new BolaCanonEntity(DefensaRegistro.BOLA_CANON.get(), server);
        b.dano = dano;
        b.setPos(desde);
        b.setOwner(quien);
        Vec3 d = hasta.subtract(desde);
        int n = Mth.clamp(Mth.ceil(d.horizontalDistance() / RAPIDEZ), 6, 60);
        b.setDeltaMovement(d.x / n, d.y / n + GRAVEDAD * (n - 1) / 2, d.z / n);
        server.addFreshEntity(b);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    protected boolean canHitEntity(Entity e) {
        if (Danos.enemigo(e) || !e.isAlive() || e.isSpectator())
            return false;
        return e instanceof LivingEntity || e instanceof VehiculoBlindado || e instanceof Trozo<?>;
    }

    @Override
    public void tick() {
        super.tick();
        HitResult hit = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
        Vec3 v = getDeltaMovement();
        if (level() instanceof ServerLevel server) {
            if (hit.getType() != HitResult.Type.MISS || tickCount > 160) {
                estallar(server, hit.getType() != HitResult.Type.MISS ? hit.getLocation() : position(), hit instanceof EntityHitResult e ? e.getEntity() : null);
                discard();
                return;
            }
            if (level().getFluidState(blockPosition()).is(FluidTags.WATER)) {
                salpicar(server);
                discard();
                return;
            }
        }
        setPos(position().add(v));
        setDeltaMovement(v.x, v.y - GRAVEDAD, v.z);
        if (level().isClientSide)
            for (int i = 0; i < 2; i++)
                level().addParticle(ParticleTypes.SMOKE, getX() - v.x * i / 2, getY() + 0.2 - v.y * i / 2, getZ() - v.z * i / 2, 0, 0.01, 0);
    }

    /** Al agua: una columna de espuma. */
    private void salpicar(ServerLevel server) {
        double agua = Mar.superficie(server, getX(), getY(), getZ());
        Vec3 c = new Vec3(getX(), Double.isNaN(agua) ? getY() : agua, getZ());
        for (int i = 0; i < 6; i++)
            Danos.particulas(server, ParticleTypes.CLOUD, c.add(0, i * 0.55, 0), 3, 0.16, 0.03);
        Danos.particulas(server, ParticleTypes.SPLASH, c.add(0, 0.3, 0), 50, 0.6, 0.4);
        server.playSound(null, c.x, c.y, c.z, SoundEvents.GENERIC_SPLASH, SoundSource.HOSTILE, 2, 0.6f + random.nextFloat() * 0.2f);
        herir(server, c, null, 0.6f);
    }

    private void estallar(ServerLevel server, Vec3 c, Entity dado) {
        Danos.particulas(server, ParticleTypes.EXPLOSION, c, 2, 0.3, 0);
        Danos.particulas(server, ParticleTypes.LARGE_SMOKE, c, 8, 0.4, 0.04);
        BlockState s = server.getBlockState(BlockPos.containing(c.add(getDeltaMovement().normalize().scale(0.3))));
        if (!s.isAir())
            Danos.particulas(server, new BlockParticleOption(ParticleTypes.BLOCK, s), c, 24, 0.5, 0.25);
        server.playSound(null, c.x, c.y, c.z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 1.8f, 1.2f + random.nextFloat() * 0.15f);
        herir(server, c, dado, 1);
        BlockPos p = BlockPos.containing(c);
        for (BlockPos q : BlockPos.betweenClosed(p.offset(-1, -1, -1), p.offset(1, 1, 1))) {
            if (server.getBlockState(q).getBlock() instanceof MuroBlindadoBlock && random.nextInt(5) == 0)
                MuroBlindadoBlock.agrietar(server, q.immutable());
            if (server.getBlockEntity(q) instanceof TorretaBase t && !t.saboteada())
                t.sabotear(60);
        }
        NucleoBlockEntity n = NucleoBlockEntity.cercano(server, p, 3);
        if (n != null)
            n.danar(5);
    }

    private void herir(ServerLevel server, Vec3 c, Entity dado, float k) {
        // el barco al que le da de lleno se lleva el golpe entero; a los demás, según lo lejos que estén
        Entity barco = dado instanceof Trozo<?> t ? t.getParent() : dado instanceof VehiculoBlindado ? dado : null;
        if (barco != null)
            barco.hurt(damageSources().explosion(this, getOwner()), dano * 1.6f);
        for (Entity e : server.getEntities(this, AABB.ofSize(c, RADIO * 2, RADIO * 2, RADIO * 2), x -> x != barco && !(x instanceof Trozo<?>) && canHitEntity(x))) {
            double d = Math.sqrt(e.getBoundingBox().distanceToSqr(c));
            if (d < RADIO)
                e.hurt(damageSources().explosion(this, getOwner()), dano * k * (float) (1 - 0.6 * d / RADIO));
        }
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double d) {
        return d < 150 * 150;
    }
}
