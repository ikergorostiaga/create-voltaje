package com.voltaje.defensa.orbital;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;

import org.jetbrains.annotations.Nullable;

import com.voltaje.defensa.Danos;
import com.voltaje.defensa.DefensaRegistro;
import com.voltaje.inhibidor.InhibidorBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.Tags;

/**
 * El rayo del satélite: tres segundos de aviso, el impacto y cinco segundos de columna de plasma, que persigue a los
 * enemigos y va abriendo un cráter al rojo. No hiere a los jugadores ni a los animales, y lo blindado lo aguanta.
 */
public class RayoOrbitalEntity extends Entity {

    /** Cuándo cae, cuándo se apaga y hasta cuándo echa humo el cráter. */
    public static final int AVISO = 60, FIN = AVISO + 100, HUMO = FIN + 140;
    private static final double RADIO = 8, CRATER = 6, ONDA = 15, PASO = 0.18, BUSCA = 24;
    private static final float DANO = 35, DANO_BORDE = 18, DANO_IMPACTO = 70;
    private static final int HONDO = 9;

    /** Los que ve este jugador ahora mismo: hacen temblar la cámara. Solo se usa en el cliente. */
    public static final Set<RayoOrbitalEntity> A_LA_VISTA = Collections.newSetFromMap(new WeakHashMap<>());

    @Nullable
    private UUID dueno;
    private boolean rompe = true;
    /** La altura del suelo de alrededor, sin contar el cráter. */
    private double nivel;
    /** Para dibujarlo en pequeño en Ponder. */
    private float escala = 1;

    private double metaX, metaY, metaZ;
    private int pasos = 0;

    public RayoOrbitalEntity(EntityType<? extends RayoOrbitalEntity> type, Level level) {
        super(type, level);
        noPhysics = true;
        noCulling = true;
        setNoGravity(true);
    }

    public void setDueno(UUID dueno) {
        this.dueno = dueno;
    }

    public void setRompe(boolean rompe) {
        this.rompe = rompe;
    }

    public void setEscala(float escala) {
        this.escala = escala;
    }

    public float getEscala() {
        return escala;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel server)) {
            cliente();
            return;
        }
        if (tickCount == 1) {
            nivel = Math.min(getY(), alrededor(server));
            server.playSound(null, getX(), getY(), getZ(), DefensaRegistro.SON_ORBITAL_CARGA.get(), SoundSource.PLAYERS, 8f, 1f);
        }
        if (tickCount > HUMO) {
            discard();
            return;
        }
        if (tickCount < AVISO || tickCount >= FIN)
            return;
        if (tickCount == AVISO)
            impacto(server);
        perseguir(server);
        if (tickCount % 5 == 0)
            herir(server);
        if (rompe && tickCount % 2 == 0)
            excavar(server);
    }

    // ------------------------------------------------------------------ daño

    /** El golpe del principio: levanta por los aires a los que estén cerca. */
    private void impacto(ServerLevel server) {
        server.playSound(null, getX(), getY(), getZ(), DefensaRegistro.SON_ORBITAL.get(), SoundSource.PLAYERS, 10f, 1f);
        for (LivingEntity e : enemigos(server, ONDA)) {
            double d = lejos(e);
            Danos.golpear(server, e, DANO_IMPACTO * (float) Math.max(0.25, 1 - d / ONDA), dueno);
            Vec3 fuera = new Vec3(e.getX() - getX(), 0, e.getZ() - getZ()).normalize().scale(0.9 * (1 - d / (ONDA * 1.3)));
            e.setDeltaMovement(e.getDeltaMovement().add(fuera.x, 0.6, fuera.z));
            e.hurtMarked = true;
        }
    }

    private void herir(ServerLevel server) {
        for (LivingEntity e : enemigos(server, RADIO)) {
            Danos.golpear(server, e, lejos(e) < RADIO / 2 ? DANO : DANO_BORDE, dueno);
            e.igniteForSeconds(6);
        }
    }

    private double lejos(LivingEntity e) {
        return Math.max(0, e.position().subtract(position()).horizontalDistance() - e.getBbWidth() / 2);
    }

    /** Todos los de la columna, también los que vuelan. */
    private List<LivingEntity> enemigos(ServerLevel server, double radio) {
        AABB columna = new AABB(getX() - radio, getY() - 12, getZ() - radio, getX() + radio, getY() + 120, getZ() + radio);
        return server.getEntitiesOfClass(LivingEntity.class, columna, x -> x instanceof Enemy && x.isAlive() && lejos(x) <= radio);
    }

    /** Se arrastra hacia el enemigo más cercano, pegado al suelo. */
    private void perseguir(ServerLevel server) {
        LivingEntity e = server.getEntitiesOfClass(LivingEntity.class, new AABB(blockPosition()).inflate(BUSCA, 40, BUSCA),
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
        nivel += Mth.clamp(alrededor(server) - nivel, -0.25, 0.25);
        // si abajo hay una cueva, se queda en el fondo del cráter
        setPos(x, Math.max(altura(server, x, z), nivel - HONDO), z);
    }

    private static int altura(ServerLevel server, double x, double z) {
        return server.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mth.floor(x), Mth.floor(z));
    }

    /** La altura del suelo que tiene alrededor: la de en medio de ocho sitios, para que no engañen ni el cráter ni una torre. */
    private double alrededor(ServerLevel server) {
        int[] h = new int[8];
        for (int i = 0; i < 8; i++) {
            double a = Math.PI * i / 4;
            h[i] = altura(server, getX() + Math.cos(a) * (CRATER + 3), getZ() + Math.sin(a) * (CRATER + 3));
        }
        java.util.Arrays.sort(h);
        return (h[3] + h[4]) / 2.0;
    }

    // ------------------------------------------------------------------ el cráter

    /** Se lleva por delante todo lo que haya encima y va ahondando un cuenco, con el fondo al rojo. */
    private void excavar(ServerLevel server) {
        double hondo = 3 + (HONDO - 3) * Mth.clamp((tickCount - AVISO) / 60.0, 0, 1);
        int r = Mth.ceil(CRATER), cx = blockPosition().getX(), cz = blockPosition().getZ();
        List<BlockPos> quietos = inhibidores(server);
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int x = cx - r; x <= cx + r; x++)
            for (int z = cz - r; z <= cz + r; z++) {
                // el borde, irregular (pero siempre igual en el mismo sitio)
                double borde = ((x * 73428767 ^ z * 912931) >> 3 & 7) / 7.0;
                double d = Math.hypot(x + 0.5 - getX(), z + 0.5 - getZ()) + borde;
                if (d >= CRATER || !server.hasChunkAt(p.set(x, 0, z)))
                    continue;
                double fondo = nivel - hondo * (1 - d * d / (CRATER * CRATER));
                int y = server.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1, quitados = 0;
                for (; y >= fondo && quitados < 12; y--) {
                    BlockState st = server.getBlockState(p.set(x, y, z));
                    if (st.isAir())
                        continue;
                    if (aguanta(server, p, st, quietos))
                        break;
                    server.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
                    quitados++;
                }
                if (quitados > 0 && y < fondo)
                    quemar(server, p.set(x, y, z), quietos, d > CRATER - 2);
            }
    }

    /** El blindaje, la obsidiana, las máquinas de Voltaje y lo que protege un inhibidor de explosiones aguantan. */
    private static boolean aguanta(ServerLevel server, BlockPos p, BlockState st, List<BlockPos> quietos) {
        if (st.getDestroySpeed(server, p) < 0 || st.getBlock().getExplosionResistance() >= 1200)
            return true;
        if (BuiltInRegistries.BLOCK.getKey(st.getBlock()).getNamespace().startsWith("voltaje") && !st.is(Tags.Blocks.ORES))
            return true;
        int r = InhibidorBlockEntity.radio();
        for (BlockPos q : quietos)
            if (q.distSqr(p) <= (double) r * r)
                return true;
        return false;
    }

    private List<BlockPos> inhibidores(ServerLevel server) {
        List<BlockPos> l = new ArrayList<>();
        double r = InhibidorBlockEntity.radio() + CRATER + 2;
        for (BlockPos q : InhibidorBlockEntity.activos(server))
            if (q.getCenter().subtract(position()).horizontalDistance() <= r && server.isLoaded(q)
                    && server.getBlockEntity(q) instanceof InhibidorBlockEntity be && be.activo())
                l.add(q);
        return l;
    }

    /** Lo que queda debajo: roca al rojo o negra, cristal si era arena, y fuego por el borde. */
    private void quemar(ServerLevel server, BlockPos p, List<BlockPos> quietos, boolean borde) {
        BlockState st = server.getBlockState(p);
        if (st.isAir() || !st.getFluidState().isEmpty() || st.hasBlockEntity() || aguanta(server, p, st, quietos))
            return;
        float x = random.nextFloat();
        BlockState nuevo = st.is(BlockTags.SAND) ? Blocks.GLASS.defaultBlockState()
                : x < 0.4f ? Blocks.MAGMA_BLOCK.defaultBlockState()
                : x < 0.65f ? Blocks.BLACKSTONE.defaultBlockState()
                : x < 0.8f ? Blocks.SMOOTH_BASALT.defaultBlockState() : null;
        if (nuevo != null)
            server.setBlock(p, nuevo, Block.UPDATE_ALL);
        BlockPos encima = p.above();
        if (borde && random.nextInt(7) == 0 && server.getBlockState(encima).isAir())
            server.setBlock(encima, Blocks.FIRE.defaultBlockState(), Block.UPDATE_ALL);
    }

    // ------------------------------------------------------------------ en el juego de cada uno

    private void cliente() {
        A_LA_VISTA.add(this);
        if (pasos > 0) {
            double f = 1.0 / pasos--;
            setPos(getX() + (metaX - getX()) * f, getY() + (metaY - getY()) * f, getZ() + (metaZ - getZ()) * f);
        }
        if (escala < 1)
            return;
        if (tickCount < AVISO) {
            for (int i = 0; i < 2 + tickCount / 12; i++) {
                double a = random.nextDouble() * Math.PI * 2, r = 1 + random.nextDouble() * 8;
                lejana(ParticleTypes.ELECTRIC_SPARK, Math.cos(a) * r, 0.1, Math.sin(a) * r, 0, 0.6 + random.nextDouble() * tickCount / 40.0, 0);
            }
            return;
        }
        if (tickCount < FIN) {
            BlockState suelo = level().getBlockState(blockPosition().below());
            ParticleOptions trozos = new BlockParticleOption(ParticleTypes.BLOCK, suelo.isAir() ? Blocks.STONE.defaultBlockState() : suelo);
            boolean golpe = tickCount < AVISO + 6;
            for (int i = 0; i < (golpe ? 60 : 14); i++) {
                double a = random.nextDouble() * Math.PI * 2, r = 2 + random.nextDouble() * 3, v = 0.15 + random.nextDouble() * 0.5;
                lejana(trozos, Math.cos(a) * r, 0.5, Math.sin(a) * r, Math.cos(a) * v * 2, 1.5 + random.nextDouble() * 2.5, Math.sin(a) * v * 2);
            }
            for (int i = 0; i < (golpe ? 40 : 7); i++) {
                double a = random.nextDouble() * Math.PI * 2, r = 4 + random.nextDouble() * 3, v = golpe ? 0.5 + random.nextDouble() * 0.6 : 0.12;
                lejana(golpe ? ParticleTypes.CAMPFIRE_COSY_SMOKE : ParticleTypes.LARGE_SMOKE, Math.cos(a) * r, 0.6 + random.nextDouble(), Math.sin(a) * r,
                        Math.cos(a) * v, 0.05 + random.nextDouble() * 0.15, Math.sin(a) * v);
            }
            for (int i = 0; i < 4; i++) {
                double a = random.nextDouble() * Math.PI * 2, r = 2.5 + random.nextDouble() * 3;
                lejana(i % 2 == 0 ? ParticleTypes.LAVA : ParticleTypes.SOUL_FIRE_FLAME, Math.cos(a) * r, 0.3, Math.sin(a) * r,
                        Math.cos(a) * 0.12, 0.2 + random.nextDouble() * 0.4, Math.sin(a) * 0.12);
            }
            if (tickCount % 6 == 0)
                lejana(ParticleTypes.EXPLOSION, random.nextGaussian() * 2.5, 1, random.nextGaussian() * 2.5, 0, 0, 0);
        } else if (random.nextFloat() < 1 - (tickCount - FIN) / (float) (HUMO - FIN)) {
            double a = random.nextDouble() * Math.PI * 2, r = random.nextDouble() * 4;
            lejana(ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, Math.cos(a) * r, 0.5, Math.sin(a) * r, 0, 0.07, 0);
        }
    }

    /** Una partícula que se ve también desde lejos. */
    private void lejana(ParticleOptions p, double x, double y, double z, double vx, double vy, double vz) {
        level().addAlwaysVisibleParticle(p, true, getX() + x, getY() + y, getZ() + z, vx, vy, vz);
    }

    @Override
    public void lerpTo(double x, double y, double z, float yaw, float pitch, int n) {
        metaX = x;
        metaY = y;
        metaZ = z;
        pasos = 3;
    }

    @Override
    public void onClientRemoval() {
        super.onClientRemoval();
        A_LA_VISTA.remove(this);
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double d) {
        return d < 400 * 400;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        rompe = !tag.getBoolean("SinRomper");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putBoolean("SinRomper", !rompe);
    }
}
