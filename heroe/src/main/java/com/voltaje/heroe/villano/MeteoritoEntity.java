package com.voltaje.heroe.villano;

import com.voltaje.heroe.HeroeRegistro;
import com.voltaje.heroe.Logros;
import com.voltaje.heroe.red.Red;
import com.voltaje.heroe.traje.Armas;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Una roca enorme que cae despacio del cielo, ardiendo. Se deshace a rayos antes de que llegue al suelo; si llega, estalla (sin romper bloques). */
public class MeteoritoEntity extends Entity implements Armas.Derribable {

    public static final float VIDA = 130;
    private static final EntityDataAccessor<Float> QUEDA = SynchedEntityData.defineId(MeteoritoEntity.class, EntityDataSerializers.FLOAT);
    public int tocado = 0;
    /** Cómo ha acabado: 0 sigue cayendo, 1 deshecho, 2 ha caído. */
    private int fin = 0;

    public MeteoritoEntity(EntityType<? extends MeteoritoEntity> t, Level l) {
        super(t, l);
        noPhysics = true;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        b.define(QUEDA, VIDA);
    }

    public float queda() {
        return entityData.get(QUEDA) / VIDA;
    }

    public int fin() {
        return fin;
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> d) {
        super.onSyncedDataUpdated(d);
        if (QUEDA.equals(d) && level().isClientSide && queda() < 1)
            tocado = 8;
    }

    @Override
    public void tick() {
        super.tick();
        if (tocado > 0)
            tocado--;
        setPos(position().add(getDeltaMovement()));
        if (level().isClientSide) {
            Vec3 c = getBoundingBox().getCenter(), v = getDeltaMovement();
            for (int i = 0; i < 9; i++) {
                double x = c.x + random.nextGaussian() * 1.5, y = c.y + 1 + random.nextDouble() * 2, z = c.z + random.nextGaussian() * 1.5;
                level().addAlwaysVisibleParticle(i % 3 == 0 ? ParticleTypes.LARGE_SMOKE : ParticleTypes.FLAME, true, x, y, z, -v.x * 0.5, 0.12 + random.nextDouble() * 0.15, -v.z * 0.5);
            }
            if (random.nextInt(3) == 0)
                level().addAlwaysVisibleParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, true, c.x, c.y + 3, c.z, 0, 0.1, 0);
            return;
        }
        ServerLevel l = (ServerLevel) level();
        if (tickCount % 30 == 1)
            l.playSound(null, getX(), getY(), getZ(), HeroeRegistro.SON_METEORITO.get(), SoundSource.HOSTILE, 5, 1);
        BlockPos b = blockPosition();
        if (!l.isLoaded(b) || l.getBlockState(b).blocksMotion() || getY() < l.getMinBuildHeight())
            caer(l);
        else if (tickCount > 4000)
            discard();
    }

    private void caer(ServerLevel l) {
        fin = 2;
        l.explode(this, getX(), getY() + 1, getZ(), 6, true, Level.ExplosionInteraction.NONE);
        l.sendParticles(ParticleTypes.EXPLOSION_EMITTER, getX(), getY() + 2, getZ(), 4, 2, 1, 2, 0);
        l.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.MAGMA_BLOCK.defaultBlockState()), getX(), getY() + 1, getZ(), 200, 3, 1, 3, 0.4);
        l.playSound(null, getX(), getY(), getZ(), HeroeRegistro.SON_ATERRIZAJE.get(), SoundSource.HOSTILE, 6, 0.6f);
        discard();
    }

    @Override
    public void dar(LivingEntity quien, float n) {
        if (level().isClientSide || isRemoved())
            return;
        entityData.set(QUEDA, entityData.get(QUEDA) - n);
        tocado = 8;
        ServerLevel l = (ServerLevel) level();
        Vec3 c = getBoundingBox().getCenter();
        l.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BLACKSTONE.defaultBlockState()), c.x, c.y, c.z, 25, 1.6, 1.6, 1.6, 0.3);
        if (entityData.get(QUEDA) > 0)
            return;
        fin = 1;
        l.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.MAGMA_BLOCK.defaultBlockState()), c.x, c.y, c.z, 260, 2, 2, 2, 0.8);
        l.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BLACKSTONE.defaultBlockState()), c.x, c.y, c.z, 260, 2, 2, 2, 0.8);
        l.sendParticles(ParticleTypes.EXPLOSION_EMITTER, c.x, c.y, c.z, 2, 1, 1, 1, 0);
        l.playSound(null, c.x, c.y, c.z, HeroeRegistro.SON_ESTALLA.get(), SoundSource.PLAYERS, 6, 0.6f);
        if (quien instanceof Player p) {
            Red.decir(p, "Meteorito destruido. ¡Buen tiro!", 0x8AFF9A);
            Logros.dar(p, "meteorito");
        }
        discard();
    }

    /** Con las manos también se le puede dar, aunque cuesta. */
    @Override
    public boolean hurt(DamageSource s, float n) {
        if (s.getEntity() instanceof LivingEntity e && !level().isClientSide)
            dar(e, n);
        return true;
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return getBoundingBox().inflate(4);
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double d) {
        return d < 400 * 400;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag t) {
        entityData.set(QUEDA, t.contains("Queda") ? t.getFloat("Queda") : VIDA);
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag t) {
        t.putFloat("Queda", entityData.get(QUEDA));
    }
}
