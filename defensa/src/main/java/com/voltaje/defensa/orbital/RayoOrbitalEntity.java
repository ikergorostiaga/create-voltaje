package com.voltaje.defensa.orbital;

import java.util.Comparator;
import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import com.voltaje.defensa.Danos;
import com.voltaje.defensa.DefensaRegistro;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** El rayo del satélite: dos segundos de aviso y tres de rayo, que persigue despacio a los enemigos. No hiere a los jugadores. */
public class RayoOrbitalEntity extends Entity {

    public static final int AVISO = 40, FIN = 100;
    private static final double RADIO = 5, PASO = 0.14;
    private static final float DANO = 8;

    @Nullable
    private UUID dueno;

    public RayoOrbitalEntity(EntityType<? extends RayoOrbitalEntity> type, Level level) {
        super(type, level);
        noPhysics = true;
        noCulling = true;
        setNoGravity(true);
    }

    public void setDueno(UUID dueno) {
        this.dueno = dueno;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel server))
            return;
        if (tickCount == 1)
            server.playSound(null, getX(), getY(), getZ(), DefensaRegistro.SON_ORBITAL.get(), SoundSource.PLAYERS, 6f, 1f);
        if (tickCount > FIN) {
            discard();
            return;
        }
        if (tickCount < AVISO)
            return;
        // todo lo que haya en la columna, también lo que vuela
        AABB columna = new AABB(getX() - RADIO, getY() - 4, getZ() - RADIO, getX() + RADIO, getY() + 80, getZ() + RADIO);
        perseguir(server);
        if (tickCount % 5 == 0)
            for (LivingEntity e : server.getEntitiesOfClass(LivingEntity.class, columna, x -> x instanceof Enemy && x.isAlive())) {
                double d = e.position().subtract(position()).horizontalDistance();
                if (d > RADIO + e.getBbWidth() / 2)
                    continue;
                Danos.golpear(server, e, DANO * (d < 2.5 ? 1f : 0.6f), dueno);
                e.igniteForSeconds(4);
            }
        Vec3 c = position().add(0, 0.2, 0);
        Danos.particulas(server, ParticleTypes.LARGE_SMOKE, c, 4, 1.2, 0.05);
        Danos.particulas(server, ParticleTypes.LAVA, c, 3, 0.8, 0);
        if (tickCount % 10 == 0)
            Danos.particulas(server, ParticleTypes.EXPLOSION, c, 2, 1.5, 0);
    }

    /** Se arrastra hacia el enemigo más cercano, pegado al suelo. */
    private void perseguir(ServerLevel server) {
        LivingEntity e = server.getEntitiesOfClass(LivingEntity.class, new AABB(blockPosition()).inflate(14, 40, 14),
                x -> x instanceof Enemy && x.isAlive()).stream().min(Comparator.comparingDouble(x -> x.distanceToSqr(getX(), x.getY(), getZ()))).orElse(null);
        double x = getX(), z = getZ();
        if (e != null) {
            Vec3 d = new Vec3(e.getX() - x, 0, e.getZ() - z);
            double l = d.length();
            if (l > 0.1) {
                double paso = Math.min(PASO, l);
                x += d.x / l * paso;
                z += d.z / l * paso;
            }
        }
        setPos(x, server.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int) Math.floor(x), (int) Math.floor(z)), z);
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double d) {
        return d < 300 * 300;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }
}
