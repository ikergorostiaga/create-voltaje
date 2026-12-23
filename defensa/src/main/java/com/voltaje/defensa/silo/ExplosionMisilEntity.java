package com.voltaje.defensa.silo;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;

import org.jetbrains.annotations.Nullable;

import com.voltaje.VoltajeConfig;
import com.voltaje.defensa.Danos;
import com.voltaje.defensa.DefensaRegistro;
import com.voltaje.defensa.Destrozos;
import com.voltaje.radiacion.Radiacion;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Lo que pasa donde cae un misil del silo. La explosiva y la incendiaria solo hieren a los enemigos; la nuclear, a todos,
 * y deja radiación minuto y medio. Los bloques solo se rompen si se ha elegido en el silo.
 */
public class ExplosionMisilEntity extends Entity {

    private static final EntityDataAccessor<Integer> TIPO = SynchedEntityData.defineId(ExplosionMisilEntity.class, EntityDataSerializers.INT);

    /** Hasta cuándo dura cada una, en ticks. La nube de la nuclear se ve hasta {@link #NUBE}. */
    public static final int[] DURA = { 60, 260, 1800 };
    public static final int NUBE = 520;
    /** Lo que avanza la onda de la nuclear en cada tick. */
    public static final double ONDA = 1.6;
    private static final int RADIACION = 20;

    /** Las que ve este jugador: hacen temblar la cámara. Solo se usa en el cliente. */
    public static final Set<ExplosionMisilEntity> A_LA_VISTA = Collections.newSetFromMap(new WeakHashMap<>());

    @Nullable
    private UUID dueno;
    private boolean rompe = false;
    private float escala = 1;

    public ExplosionMisilEntity(EntityType<? extends ExplosionMisilEntity> type, Level level) {
        super(type, level);
        noPhysics = true;
        noCulling = true;
        setNoGravity(true);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(TIPO, 0);
    }

    public void preparar(TipoMisil tipo, boolean rompe, @Nullable UUID dueno) {
        entityData.set(TIPO, tipo.ordinal());
        this.rompe = rompe;
        this.dueno = dueno;
    }

    public TipoMisil getTipo() {
        return TipoMisil.de(entityData.get(TIPO));
    }

    /** Para dibujarla en pequeño en Ponder. */
    public void setEscala(float escala) {
        this.escala = escala;
    }

    public float getEscala() {
        return escala;
    }

    @Override
    public void tick() {
        super.tick();
        TipoMisil t = getTipo();
        if (!(level() instanceof ServerLevel server)) {
            A_LA_VISTA.add(this);
            if (escala == 1)
                cliente(t);
            return;
        }
        if (tickCount > DURA[t.ordinal()]) {
            discard();
            return;
        }
        switch (t) {
            case EXPLOSIVA -> explosiva(server);
            case INCENDIARIA -> incendiaria(server);
            case NUCLEAR -> nuclear(server);
        }
    }

    private void explosiva(ServerLevel server) {
        if (tickCount == 1) {
            server.playSound(null, getX(), getY(), getZ(), DefensaRegistro.SON_ESTALLIDO.get(), SoundSource.BLOCKS, 8f, 1f);
            Danos.explosion(server, position().add(0, 1, 0), getTipo().radio, 90, dueno);
            for (LivingEntity e : server.getEntitiesOfClass(LivingEntity.class, new AABB(blockPosition()).inflate(getTipo().radio), x -> x instanceof Enemy))
                empujar(e, 1 - e.position().distanceTo(position()) / (getTipo().radio * 1.5));
        }
        if (rompe && tickCount <= 4)
            crater(server, 6, 4 * tickCount / 4.0, 4, 0.12f);
    }

    private void incendiaria(ServerLevel server) {
        int r = getTipo().radio;
        if (tickCount == 1) {
            server.playSound(null, getX(), getY(), getZ(), DefensaRegistro.SON_ESTALLIDO.get(), SoundSource.BLOCKS, 6f, 1.3f);
            Danos.explosion(server, position().add(0, 1, 0), 7, 30, dueno);
        }
        if (tickCount % 40 == 5)
            server.playSound(null, getX(), getY(), getZ(), DefensaRegistro.SON_LLAMAS.get(), SoundSource.BLOCKS, 3f, 0.6f);
        if (tickCount % 10 == 0 && tickCount < 220)
            for (LivingEntity e : server.getEntitiesOfClass(LivingEntity.class, new AABB(blockPosition()).inflate(r, 6, r),
                    x -> x instanceof Enemy && x.isAlive() && x.position().subtract(position()).horizontalDistance() <= r)) {
                e.igniteForSeconds(8);
                Danos.golpear(server, e, 7, dueno);
            }
        if (!rompe || tickCount > 60)
            return;
        // prende el suelo y quema las hojas y las plantas
        List<BlockPos> quietos = Destrozos.inhibidores(server, position(), r);
        for (int i = 0; i < 8; i++) {
            double a = random.nextDouble() * Math.PI * 2, d = Math.sqrt(random.nextDouble()) * r;
            BlockPos p = server.getHeightmapPos(Heightmap.Types.WORLD_SURFACE, BlockPos.containing(getX() + Math.cos(a) * d, 0, getZ() + Math.sin(a) * d));
            BlockState st = server.getBlockState(p.below());
            if (Math.abs(p.getY() - getY()) > 14 || Destrozos.aguanta(server, p.below(), st, quietos))
                continue;
            if (st.is(BlockTags.LEAVES) || st.canBeReplaced())
                server.setBlock(p.below(), Blocks.FIRE.defaultBlockState(), Block.UPDATE_ALL);
            else if (server.getBlockState(p).isAir())
                server.setBlock(p, Blocks.FIRE.defaultBlockState(), Block.UPDATE_ALL);
        }
    }

    private void nuclear(ServerLevel server) {
        int r = getTipo().radio;
        if (tickCount == 1)
            server.playSound(null, getX(), getY(), getZ(), DefensaRegistro.SON_NUCLEAR.get(), SoundSource.BLOCKS, 16f, 1f);
        // la onda va llegando a cada uno. Detrás de un muro hace mucho menos
        double de = (tickCount - 1) * ONDA, a = tickCount * ONDA;
        if (de < r)
            for (LivingEntity e : server.getEntitiesOfClass(LivingEntity.class, new AABB(blockPosition()).inflate(r + 2), LivingEntity::isAlive)) {
                double d = e.position().distanceTo(position());
                if (d < de || d >= Math.min(a, r))
                    continue;
                float f = (float) (1 - d / r), dano = (6 + 240 * f * f * f) * (0.25f + 0.75f * Explosion.getSeenPercent(position().add(0, 3, 0), e));
                if (e instanceof Enemy)
                    Danos.golpear(server, e, dano, dueno);
                else
                    e.hurt(server.damageSources().explosion(null, null), dano);
                e.igniteForSeconds(4 + 8 * f);
                empujar(e, 1.6 * f);
            }
        if (rompe) {
            if (tickCount >= 3 && tickCount <= 23)
                crater(server, 15, 11 * (tickCount - 2) / 21.0, 11, 0.05f);
            if (tickCount > 5 && tickCount <= 40)
                arrasar(server);
        }
        if (tickCount > 40 && tickCount % 40 == 0 && VoltajeConfig.get(VoltajeConfig.RADIACION_ACTIVA))
            irradiar(server);
    }

    private void empujar(LivingEntity e, double fuerza) {
        if (fuerza <= 0 || e instanceof Player p && p.isCreative())
            return;
        Vec3 fuera = new Vec3(e.getX() - getX(), 0, e.getZ() - getZ()).normalize().scale(1.5 * fuerza);
        e.setDeltaMovement(e.getDeltaMovement().add(fuera.x, 0.7 * fuerza, fuera.z));
        e.hurtMarked = true;
    }

    /** El traje de Voltaje protege: cada pieza, una cuarta parte. Con el entero no pasa nada. */
    private void irradiar(ServerLevel server) {
        double r = RADIACION * (1 - 0.4 * tickCount / DURA[2]);
        for (LivingEntity e : server.getEntitiesOfClass(LivingEntity.class, new AABB(blockPosition()).inflate(r), LivingEntity::isAlive)) {
            double d = e.position().distanceTo(position());
            if (d > r || e instanceof Player p && (p.isCreative() || p.isSpectator()))
                continue;
            float f = (float) (8 * (1 - d / r)) * (1 - Radiacion.piezasTraje(e) / 4f);
            if (f >= Radiacion.ALTA)
                e.addEffect(new MobEffectInstance(MobEffects.WITHER, 60, 1));
            else if (f >= Radiacion.MEDIA)
                e.addEffect(new MobEffectInstance(MobEffects.WITHER, 60, 0));
            else if (f >= Radiacion.BAJA)
                e.addEffect(new MobEffectInstance(MobEffects.HUNGER, 60, 0));
        }
    }

    // ------------------------------------------------------------------ bloques

    /** Un cuenco de ese radio, que llega ya hasta {@code hondo} y acabará en {@code fin}. */
    private void crater(ServerLevel server, int r, double hondo, double fin, float fuego) {
        List<BlockPos> quietos = Destrozos.inhibidores(server, position(), r + 2);
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        int cx = blockPosition().getX(), cz = blockPosition().getZ();
        for (int x = cx - r; x <= cx + r; x++)
            for (int z = cz - r; z <= cz + r; z++) {
                double borde = ((x * 73428767 ^ z * 912931) >> 3 & 7) / 5.0;
                double d = Math.hypot(x + 0.5 - getX(), z + 0.5 - getZ()) + borde;
                if (d >= r || !server.hasChunkAt(p.set(x, 0, z)))
                    continue;
                double fondo = getY() - hondo * (1 - d * d / (r * r));
                int y = Math.min(server.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1, blockPosition().getY() + r * 2), quitados = 0;
                for (; y >= fondo && quitados < 24; y--) {
                    BlockState st = server.getBlockState(p.set(x, y, z));
                    if (st.isAir())
                        continue;
                    if (Destrozos.aguanta(server, p, st, quietos))
                        break;
                    server.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                    quitados++;
                }
                if (quitados == 0 || y >= fondo || hondo < fin)
                    continue;
                BlockState suelo = server.getBlockState(p.set(x, y, z));
                if (suelo.isAir() || !suelo.getFluidState().isEmpty() || suelo.hasBlockEntity() || Destrozos.aguanta(server, p, suelo, quietos))
                    continue;
                float f = random.nextFloat();
                server.setBlock(p, (f < 0.25f ? Blocks.MAGMA_BLOCK : f < 0.6f ? Blocks.BLACKSTONE : f < 0.8f ? Blocks.TUFF : Blocks.COARSE_DIRT).defaultBlockState(), Block.UPDATE_ALL);
                if (random.nextFloat() < fuego && server.getBlockState(p.above()).isAir())
                    server.setBlock(p.above(), Blocks.FIRE.defaultBlockState(), Block.UPDATE_ALL);
            }
    }

    /** Alrededor del cráter: se queman las hojas, las plantas y la hierba. */
    private void arrasar(ServerLevel server) {
        int r = 30;
        List<BlockPos> quietos = Destrozos.inhibidores(server, position(), r);
        for (int i = 0; i < 160; i++) {
            double a = random.nextDouble() * Math.PI * 2, d = 12 + random.nextDouble() * (r - 12);
            BlockPos p = server.getHeightmapPos(Heightmap.Types.WORLD_SURFACE, BlockPos.containing(getX() + Math.cos(a) * d, 0, getZ() + Math.sin(a) * d)).below();
            BlockState st = server.getBlockState(p);
            if (Destrozos.aguanta(server, p, st, quietos))
                continue;
            if (st.is(BlockTags.LEAVES) || st.canBeReplaced() && st.getFluidState().isEmpty())
                server.setBlock(p, random.nextInt(6) == 0 ? Blocks.FIRE.defaultBlockState() : Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            else if (st.is(Blocks.GRASS_BLOCK))
                server.setBlock(p, Blocks.COARSE_DIRT.defaultBlockState(), Block.UPDATE_ALL);
        }
    }

    // ------------------------------------------------------------------ partículas

    private void cliente(TipoMisil t) {
        int r = t.radio;
        if (t == TipoMisil.EXPLOSIVA && tickCount < 12) {
            for (int i = 0; i < 22; i++) {
                double a = random.nextDouble() * Math.PI * 2, v = 0.3 + random.nextDouble() * 0.8;
                lejana(i % 3 == 0 ? ParticleTypes.LAVA : i % 3 == 1 ? ParticleTypes.FLAME : ParticleTypes.CAMPFIRE_COSY_SMOKE, Math.cos(a), 1, Math.sin(a),
                        Math.cos(a) * v, 0.3 + random.nextDouble() * 0.7, Math.sin(a) * v);
            }
        } else if (t == TipoMisil.INCENDIARIA && tickCount < 230) {
            for (int i = 0; i < 34; i++) {
                double a = random.nextDouble() * Math.PI * 2, d = Math.sqrt(random.nextDouble()) * Math.min(r, tickCount * 0.8);
                double x = getX() + Math.cos(a) * d, z = getZ() + Math.sin(a) * d;
                double y = level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mth.floor(x), Mth.floor(z)) - getY();
                lejana(i % 9 == 0 ? ParticleTypes.LAVA : i % 9 == 1 ? ParticleTypes.CAMPFIRE_COSY_SMOKE : i % 9 < 4 ? ParticleTypes.LARGE_SMOKE : ParticleTypes.FLAME,
                        x - getX(), y + 0.1, z - getZ(), 0, 0.06 + random.nextDouble() * 0.16, 0);
            }
        } else if (t == TipoMisil.NUCLEAR) {
            // la onda, levantando polvo
            double o = tickCount * ONDA;
            if (o < r * 1.2)
                for (int i = 0; i < 50; i++) {
                    double a = random.nextDouble() * Math.PI * 2, x = getX() + Math.cos(a) * o, z = getZ() + Math.sin(a) * o;
                    double y = level().getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(x), Mth.floor(z)) - getY();
                    lejana(i % 4 == 0 ? ParticleTypes.EXPLOSION : ParticleTypes.CAMPFIRE_COSY_SMOKE, x - getX(), y + 0.5, z - getZ(), Math.cos(a) * 0.4, 0.08, Math.sin(a) * 0.4);
                }
            else if (tickCount > 60)
                for (int i = 0; i < 4; i++) {
                    double a = random.nextDouble() * Math.PI * 2, d = Math.sqrt(random.nextDouble()) * RADIACION;
                    lejana(i == 0 ? ParticleTypes.HAPPY_VILLAGER : ParticleTypes.WHITE_ASH, Math.cos(a) * d, random.nextDouble() * 6, Math.sin(a) * d, 0, -0.02, 0);
                }
        }
    }

    private void lejana(ParticleOptions p, double x, double y, double z, double vx, double vy, double vz) {
        level().addAlwaysVisibleParticle(p, true, getX() + x, getY() + y, getZ() + z, vx, vy, vz);
    }

    @Override
    public void onClientRemoval() {
        super.onClientRemoval();
        A_LA_VISTA.remove(this);
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double d) {
        return d < 500 * 500;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        entityData.set(TIPO, tag.getInt("Tipo"));
        tickCount = tag.getInt("Edad");
        // al volver a cargar solo queda la radiación
        rompe = false;
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("Tipo", entityData.get(TIPO));
        tag.putInt("Edad", tickCount);
    }
}
