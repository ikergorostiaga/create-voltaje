package com.voltaje.espacio.luna;

import com.voltaje.espacio.EspacioBlocks;
import com.voltaje.espacio.EspacioRegistro;
import com.voltaje.espacio.oxigeno.Oxigeno;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Un meteorito en la Luna: hace un cráter en el suelo natural (lo que construya la gente no lo toca) y deja una roca con
 * minerales. Si da en la burbuja de un generador de oxígeno, se deshace antes de llegar.
 */
public class MeteoritoLunarEntity extends Entity {

    private static final double RADIO = 4.5;

    public MeteoritoLunarEntity(EntityType<? extends MeteoritoLunarEntity> type, Level level) {
        super(type, level);
        noPhysics = true;
        setNoGravity(true);
    }

    /** Lo lanza para que caiga ahí, viniendo de un lado donde el mundo esté cargado (si no, se quedaría colgado en el cielo). */
    public static void lanzar(ServerLevel server, Vec3 donde) {
        for (int i = 0; i < 12; i++) {
            double a = server.random.nextDouble() * Math.PI * 2;
            Vec3 desde = donde.add(Math.cos(a) * 38, 70, Math.sin(a) * 38);
            if (!server.isPositionEntityTicking(BlockPos.containing(desde)))
                continue;
            MeteoritoLunarEntity m = new MeteoritoLunarEntity(EspacioRegistro.METEORITO.get(), server);
            m.setPos(desde);
            m.setDeltaMovement(donde.subtract(desde).normalize().scale(1.5));
            server.addFreshEntity(m);
            return;
        }
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    public void tick() {
        super.tick();
        Vec3 v = getDeltaMovement(), a = position(), b = a.add(v);
        if (level() instanceof ServerLevel server) {
            if (Oxigeno.ZONAS.en(server, b) != null) {
                deshacer(server, b);
                return;
            }
            HitResult hit = server.clip(new ClipContext(a, b, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
            if (hit.getType() != HitResult.Type.MISS) {
                chocar(server, hit.getLocation());
                return;
            }
            if (tickCount > 200)
                discard();
        } else
            for (int i = 0; i < 3; i++) {
                Vec3 p = a.lerp(b, i / 3.0);
                level().addParticle(ParticleTypes.FLAME, true, p.x + (random.nextDouble() - 0.5) * 0.7, p.y + (random.nextDouble() - 0.5) * 0.7, p.z + (random.nextDouble() - 0.5) * 0.7, v.x * 0.2, v.y * 0.2, v.z * 0.2);
                level().addParticle(ParticleTypes.LARGE_SMOKE, true, p.x, p.y, p.z, 0, 0, 0);
            }
        setPos(b);
    }

    /** La burbuja lo para. */
    private void deshacer(ServerLevel server, Vec3 c) {
        discard();
        lejos(server, ParticleTypes.FLASH, c, 1, 0, 0);
        lejos(server, ParticleTypes.FLAME, c, 40, 0.4, 0.18);
        lejos(server, ParticleTypes.END_ROD, c, 30, 0.6, 0.14);
        server.playSound(null, c.x, c.y, c.z, EspacioRegistro.SON_METEORITO.get(), SoundSource.AMBIENT, 1.5f, 1.7f);
    }

    private void chocar(ServerLevel server, Vec3 c) {
        discard();
        lejos(server, ParticleTypes.EXPLOSION_EMITTER, c, 1, 0, 0);
        lejos(server, ParticleTypes.LAVA, c, 20, 0.6, 0);
        lejos(server, new BlockParticleOption(ParticleTypes.BLOCK, EspacioBlocks.REGOLITO.getDefaultState()), c.add(0, 0.5, 0), 120, 0.8, 0.7);
        lejos(server, ParticleTypes.CAMPFIRE_COSY_SMOKE, c, 14, 0.9, 0.05);
        server.playSound(null, c.x, c.y, c.z, EspacioRegistro.SON_METEORITO.get(), SoundSource.AMBIENT, 5, 0.85f + random.nextFloat() * 0.3f);
        for (LivingEntity e : server.getEntitiesOfClass(LivingEntity.class, AABB.ofSize(c, RADIO * 2, RADIO * 2, RADIO * 2), LivingEntity::isAlive)) {
            double d = Math.sqrt(e.distanceToSqr(c));
            if (d < RADIO)
                e.hurt(damageSources().explosion(this, null), (float) (12 * (1 - d / RADIO * 0.7)));
        }
        // el cráter: solo en el suelo de la Luna
        BlockPos centro = BlockPos.containing(c.add(getDeltaMovement().normalize().scale(0.3)));
        double r = 1.9 + random.nextDouble() * 1.3;
        for (BlockPos p : BlockPos.betweenClosed(centro.offset(-4, -3, -4), centro.offset(4, 3, 4))) {
            double d = Math.sqrt(p.distToCenterSqr(centro.getX() + 0.5, centro.getY() + 0.9, centro.getZ() + 0.5)) + random.nextDouble() * 0.35;
            if (d < r && server.getBlockState(p).is(Luna.SUELO))
                server.setBlockAndUpdate(p, Blocks.AIR.defaultBlockState());
        }
        BlockPos fondo = centro;
        while (fondo.getY() > server.getMinBuildHeight() + 1 && server.getBlockState(fondo.below()).isAir())
            fondo = fondo.below();
        if (server.getBlockState(fondo).isAir() && server.getBlockState(fondo.below()).is(Luna.SUELO))
            server.setBlockAndUpdate(fondo, EspacioBlocks.METEORITO.getDefaultState());
    }

    private static void lejos(ServerLevel server, ParticleOptions tipo, Vec3 c, int n, double ancho, double rapidez) {
        for (ServerPlayer p : server.players())
            if (p.distanceToSqr(c) < 128 * 128)
                server.sendParticles(p, tipo, true, c.x, c.y + 0.2, c.z, n, ancho, ancho * 0.6, ancho, rapidez);
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double d) {
        return d < 192 * 192;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }
}
