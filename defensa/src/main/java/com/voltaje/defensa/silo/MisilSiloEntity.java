package com.voltaje.defensa.silo;

import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import com.voltaje.defensa.DefensaRegistro;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;

/** El misil del silo: uno sube hasta perderse de vista, y otro cae en el objetivo. */
public class MisilSiloEntity extends Entity {

    private static final EntityDataAccessor<Integer> TIPO = SynchedEntityData.defineId(MisilSiloEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> BAJA = SynchedEntityData.defineId(MisilSiloEntity.class, EntityDataSerializers.BOOLEAN);
    private static final double CAIDA = 3.2, TECHO = 230;

    @Nullable
    private UUID dueno;
    private boolean rompe = false;
    private double salida = Double.NaN;

    public MisilSiloEntity(EntityType<? extends MisilSiloEntity> type, Level level) {
        super(type, level);
        noPhysics = true;
        noCulling = true;
        setNoGravity(true);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(TIPO, 0);
        builder.define(BAJA, false);
    }

    public void preparar(int tipo, boolean baja, boolean rompe, @Nullable UUID dueno) {
        entityData.set(TIPO, tipo);
        entityData.set(BAJA, baja);
        this.rompe = rompe;
        this.dueno = dueno;
    }

    public TipoMisil getTipo() {
        return TipoMisil.de(entityData.get(TIPO));
    }

    public boolean baja() {
        return entityData.get(BAJA);
    }

    @Override
    public void tick() {
        super.tick();
        if (Double.isNaN(salida))
            salida = getY();
        double antes = getY();
        // primero despacio, y luego cada vez más deprisa. Los dos lados hacen la misma cuenta
        double v = baja() ? -CAIDA : Math.min(3.5, 0.06 + tickCount * tickCount * 0.0016);
        setDeltaMovement(0, v, 0);
        setPos(getX(), antes + v, getZ());
        if (level().isClientSide) {
            estela(v);
            return;
        }
        ServerLevel server = (ServerLevel) level();
        if (!baja()) {
            if (getY() > salida + TECHO)
                discard();
            return;
        }
        if (tickCount == 1)
            server.playSound(null, getX(), getY() - 110, getZ(), DefensaRegistro.SON_BOMBA.get(), SoundSource.BLOCKS, 10f, 0.6f);
        int suelo = server.getHeight(Heightmap.Types.MOTION_BLOCKING, blockPosition().getX(), blockPosition().getZ());
        if (getY() <= suelo + 0.5) {
            ExplosionMisilEntity x = new ExplosionMisilEntity(DefensaRegistro.EXPLOSION_MISIL.get(), server);
            x.preparar(getTipo(), rompe, dueno);
            x.setPos(getX(), suelo, getZ());
            server.addFreshEntity(x);
            discard();
        }
    }

    private void estela(double v) {
        boolean baja = baja();
        for (int i = 0; i < (baja ? 3 : 5); i++) {
            ParticleOptions p = i % 2 == 0 ? ParticleTypes.CAMPFIRE_COSY_SMOKE : ParticleTypes.FLAME;
            double y = getY() + (baja ? 2.6 : -0.3) - v * i / 5.0;
            level().addAlwaysVisibleParticle(p, true, getX() + random.nextGaussian() * 0.12, y, getZ() + random.nextGaussian() * 0.12,
                    random.nextGaussian() * 0.03, baja ? 0 : -0.15, random.nextGaussian() * 0.03);
        }
    }

    @Override
    public void lerpTo(double x, double y, double z, float yaw, float pitch, int n) {
        // solo si se ha alejado mucho de donde dice el servidor
        if (Math.abs(y - getY()) > 12 || Math.abs(x - getX()) > 1 || Math.abs(z - getZ()) > 1)
            setPos(x, y, z);
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double d) {
        return d < 400 * 400;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }
}
