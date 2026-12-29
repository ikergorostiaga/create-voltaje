package com.voltaje.defensa.guerra;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.voltaje.defensa.Danos;
import com.voltaje.defensa.DefensaBlocks;
import com.voltaje.defensa.DefensaRegistro;
import com.voltaje.defensa.VoltajeDefensa;
import com.voltaje.defensa.asalto.AsaltoEntity;
import com.voltaje.defensa.nucleo.Dificultad;

import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * El fuerte de la Máquina: sale del suelo piso a piso, y al acabar la guerra se va y deja el terreno como estaba (se guarda
 * entero antes de tocar nada).
 */
class Fuerte {

    /** El fuerte mide 21 de lado; alrededor se despeja un bloque más. */
    static final int LADO = 10, R = LADO + 1, ALTO = 20, PISOS = 13;
    private static final int CERCA = 50, LEJOS = 72;
    private static final ResourceLocation PLANO = ResourceLocation.fromNamespaceAndPath(VoltajeDefensa.MOD_ID, "fuerte_guerra");
    /** Dónde van sus torretas, desde el centro del suelo: en las cuatro torres y luego encima de las puertas. */
    private static final int[][] TORRETAS = { { -8, 9, -8 }, { 8, 9, 8 }, { 8, 9, -8 }, { -8, 9, 8 }, { 0, 7, -10 }, { 0, 7, 10 }, { -10, 7, 0 }, { 10, 7, 0 } };
    private static final int SUAVE = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS;

    /** El centro de su suelo, y lo que baja el terreno guardado por debajo. */
    final BlockPos centro;
    final int hondo;
    private CompoundTag terreno = new CompoundTag();
    /** Lo mismo, ya leído. */
    @Nullable
    private StructureTemplate antes;

    private Fuerte(BlockPos centro, int hondo) {
        this.centro = centro;
        this.hondo = hondo;
    }

    GlobalPos nucleo(ServerLevel level) {
        return GlobalPos.of(level.dimension(), centro.above(3));
    }

    private BlockPos esquina() {
        return centro.offset(-R, -hondo, -R);
    }

    private BoundingBox todo() {
        return BoundingBox.fromCorners(esquina(), centro.offset(R, ALTO, R));
    }

    // ------------------------------------------------------------------ elegir el sitio

    /** El sitio más llano y despejado de los alrededores, o null. */
    @Nullable
    static Fuerte buscar(ServerLevel level, BlockPos nucleo, Guerras guerras) {
        Fuerte mejor = null;
        double nota = 13;
        double a0 = level.random.nextDouble() * Math.PI * 2;
        for (int i = 0; i < 48; i++) {
            double a = a0 + i * 2.399963, d = CERCA + (LEJOS - CERCA) * ((i * 7) % 48) / 48.0;
            int x = nucleo.getX() + (int) Math.round(Math.cos(a) * d), z = nucleo.getZ() + (int) Math.round(Math.sin(a) * d);
            int min = Integer.MAX_VALUE, max = Integer.MIN_VALUE;
            List<Integer> alturas = new ArrayList<>();
            boolean vale = true;
            for (int dx = -R; dx <= R && vale; dx += R / 2)
                for (int dz = -R; dz <= R && vale; dz += R / 2) {
                    if (!level.hasChunk(x + dx >> 4, z + dz >> 4)) {
                        vale = false;
                        break;
                    }
                    int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x + dx, z + dz);
                    vale = level.getFluidState(new BlockPos(x + dx, y - 1, z + dz)).isEmpty();
                    min = Math.min(min, y);
                    max = Math.max(max, y);
                    alturas.add(y);
                }
            if (!vale)
                continue;
            alturas.sort(null);
            int y = alturas.get(alturas.size() / 2);
            double n = max - min + Math.abs(y - nucleo.getY()) * 0.35;
            if (n >= nota || y - min > 11 || y + ALTO >= level.getMaxBuildHeight())
                continue;
            Fuerte f = new Fuerte(new BlockPos(x, y - 1, z), y - min + 1);
            if (f.esquina().getY() < level.getMinBuildHeight() || !f.libre(level, guerras))
                continue;
            mejor = f;
            nota = n;
            if (n < 1.5)
                break;
        }
        if (mejor != null) {
            StructureTemplate t = new StructureTemplate();
            t.fillFromWorld(level, mejor.esquina(), mejor.medidas(), false, null);
            mejor.terreno = t.save(new CompoundTag());
        }
        return mejor;
    }

    private Vec3i medidas() {
        return new Vec3i(R * 2 + 1, hondo + ALTO + 1, R * 2 + 1);
    }

    /** Que no haya nada de nadie: ni cofres, ni máquinas, ni otro núcleo cerca. */
    private boolean libre(ServerLevel level, Guerras guerras) {
        for (Equipo e : guerras.equipos.values())
            if (e.sitio.dimension() == level.dimension() && e.sitio.pos().distSqr(centro) < 40 * 40)
                return false;
        BoundingBox caja = todo().inflatedBy(1);
        for (int cx = caja.minX() >> 4; cx <= caja.maxX() >> 4; cx++)
            for (int cz = caja.minZ() >> 4; cz <= caja.maxZ() >> 4; cz++) {
                LevelChunk c = level.getChunk(cx, cz);
                for (BlockPos p : c.getBlockEntities().keySet())
                    if (caja.isInside(p))
                        return false;
            }
        return true;
    }

    List<ChunkPos> trozos() {
        List<ChunkPos> l = new ArrayList<>();
        for (int cx = centro.getX() - R - 3 >> 4; cx <= centro.getX() + R + 3 >> 4; cx++)
            for (int cz = centro.getZ() - R - 3 >> 4; cz <= centro.getZ() + R + 3 >> 4; cz++)
                l.add(new ChunkPos(cx, cz));
        return l;
    }

    // ------------------------------------------------------------------ desplegarlo

    /** Despeja el sitio y pone los cimientos. */
    void preparar(ServerLevel level) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int dx = -R; dx <= R; dx++)
            for (int dz = -R; dz <= R; dz++) {
                for (int dy = ALTO; dy >= 1; dy--)
                    if (!level.isEmptyBlock(p.setWithOffset(centro, dx, dy, dz)))
                        level.setBlock(p, Blocks.AIR.defaultBlockState(), SUAVE);
                if (Math.abs(dx) > LADO || Math.abs(dz) > LADO)
                    continue;
                for (int dy = -1; dy >= -hondo; dy--)
                    if (level.getBlockState(p.setWithOffset(centro, dx, dy, dz)).getCollisionShape(level, p).isEmpty())
                        level.setBlock(p, Blocks.DEEPSLATE_TILES.defaultBlockState(), SUAVE);
            }
        Danos.particulas(level, ParticleTypes.CAMPFIRE_COSY_SMOKE, centro.above(2).getCenter(), 120, 5, 0.03);
        level.playSound(null, centro, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 4f, 0.5f);
    }

    /** Un piso más, desde el suelo (0) hasta lo alto de las torres. */
    void piso(ServerLevel level, int y) {
        StructureTemplate t = level.getStructureManager().get(PLANO).orElse(null);
        if (t == null)
            return;
        BlockPos o = centro.offset(-LADO, 0, -LADO);
        t.placeInWorld(level, o, o, new StructurePlaceSettings().setKnownShape(true).setIgnoreEntities(true)
                .setBoundingBox(BoundingBox.fromCorners(o.above(y), centro.offset(LADO, y, LADO))), level.random, SUAVE);
        Vec3 c = centro.above(y).getCenter();
        for (int i = 0; i < 4; i++) {
            double px = c.x + (i % 2 == 0 ? -LADO : LADO), pz = c.z + (i < 2 ? -LADO : LADO);
            Danos.particulas(level, ParticleTypes.LARGE_SMOKE, new Vec3(px, c.y, pz), 14, 1.2, 0.02);
        }
        level.playSound(null, centro, SoundEvents.PISTON_EXTEND, SoundSource.HOSTILE, 3f, 0.5f + y * 0.03f);
        level.playSound(null, centro, SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 1.6f, 0.5f);
    }

    /** Cuando ya está entero: el núcleo, las torretas (más cuanto más difícil) y su guarnición. */
    void rematar(ServerLevel level, Dificultad dificultad) {
        BlockPos n = centro.above(3);
        level.setBlockAndUpdate(n, DefensaBlocks.NUCLEO_GUERRA.getDefaultState());
        if (level.getBlockEntity(n) instanceof NucleoGuerraBlockEntity be)
            be.hacerMaquina(dificultad);
        int torretas = new int[] { 2, 4, 6, 8 }[dificultad.ordinal()];
        for (int i = 0; i < torretas; i++)
            level.setBlockAndUpdate(centro.offset(TORRETAS[i][0], TORRETAS[i][1], TORRETAS[i][2]), DefensaBlocks.TORRETA_ENEMIGA.getDefaultState());
        for (int i = 0; i < 3 + 2 * dificultad.ordinal(); i++)
            guardia(level, DefensaRegistro.ASALTO.get(), i, false);
        if (dificultad != Dificultad.FACIL)
            guardia(level, DefensaRegistro.COMANDANTE.get(), 9, false);
        Danos.particulas(level, ParticleTypes.ELECTRIC_SPARK, n.getCenter(), 60, 0.6, 0.4);
        level.playSound(null, n, SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 4f, 0.6f);
    }

    /** Uno que se queda a defender. Los refuerzos caen en paracaídas. */
    void guardia(ServerLevel level, EntityType<? extends AsaltoEntity> tipo, int i, boolean cae) {
        AsaltoEntity a = tipo.create(level);
        if (a == null)
            return;
        double g = i * 2.4, d = 5.2;
        a.moveTo(centro.getX() + 0.5 + Math.cos(g) * d, centro.getY() + (cae ? 30 : 1), centro.getZ() + 0.5 + Math.sin(g) * d, level.random.nextFloat() * 360, 0);
        a.setPersistenceRequired();
        a.guardar(centro.above(3));
        a.getPersistentData().putLong(Guerra.ETIQUETA, centro.above(3).asLong());
        if (level.addFreshEntity(a) && cae)
            a.abrirParacaidas();
    }

    /** Por dónde salen los que van a por ti: la puerta que mira a tu base. */
    BlockPos puerta(ServerLevel level, BlockPos hacia) {
        int dx = hacia.getX() - centro.getX(), dz = hacia.getZ() - centro.getZ(), d = R + 3, lado = level.random.nextInt(5) - 2;
        BlockPos p = Math.abs(dx) > Math.abs(dz) ? centro.offset(dx > 0 ? d : -d, 0, lado) : centro.offset(lado, 0, dz > 0 ? d : -d);
        return p.atY(level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, p.getX(), p.getZ()));
    }

    // ------------------------------------------------------------------ quitarlo

    /** Una explosión en cualquier parte del fuerte (de mentira: no hiere a nadie). */
    void reventar(ServerLevel level) {
        Vec3 c = centro.getCenter().add((level.random.nextDouble() - 0.5) * 18, 1 + level.random.nextDouble() * 8, (level.random.nextDouble() - 0.5) * 18);
        Danos.efectoExplosion(level, c, 0.6f + level.random.nextFloat() * 0.4f);
        Danos.particulas(level, ParticleTypes.FLAME, c, 20, 0.8, 0.12);
    }

    int alto() {
        return hondo + ALTO + 1;
    }

    /** Vuelve a poner una capa del terreno (0 es la de más arriba). Lo que haya guardado alguien en un cofre, cae al suelo. */
    void devolver(ServerLevel level, int capa) {
        int y = centro.getY() + ALTO - capa;
        BoundingBox caja = BoundingBox.fromCorners(centro.offset(-R, 0, -R).atY(y), centro.offset(R, 0, R).atY(y));
        for (BlockPos p : BlockPos.betweenClosed(caja.minX(), y, caja.minZ(), caja.maxX(), y, caja.maxZ())) {
            BlockState st = level.getBlockState(p);
            if (!st.hasBlockEntity())
                continue;
            BlockEntity be = level.getBlockEntity(p);
            if (be instanceof Container c)
                Containers.dropContents(level, p, c);
            level.setBlock(p, Blocks.AIR.defaultBlockState(), SUAVE);
        }
        if (antes == null) {
            antes = new StructureTemplate();
            antes.load(level.holderLookup(Registries.BLOCK), terreno);
        }
        antes.placeInWorld(level, esquina(), esquina(), new StructurePlaceSettings().setKnownShape(true).setIgnoreEntities(true).setBoundingBox(caja),
                level.random, SUAVE);
        Danos.particulas(level, ParticleTypes.POOF, new Vec3(centro.getX() + 0.5, y + 0.5, centro.getZ() + 0.5), 30, 6, 0.02);
        // que nadie se quede dentro de la tierra
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(caja.minX(), y - 1, caja.minZ(), caja.maxX() + 1, y + 1, caja.maxZ() + 1))) {
            // y que nadie se mate al quedarse sin suelo
            e.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 50, 0, false, false));
            if (!level.noCollision(e))
                e.teleportTo(e.getX(), level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, e.getBlockX(), e.getBlockZ()), e.getZ());
        }
    }

    // ------------------------------------------------------------------ guardar

    CompoundTag guardar() {
        CompoundTag t = new CompoundTag();
        t.putLong("Centro", centro.asLong());
        t.putInt("Hondo", hondo);
        t.put("Terreno", terreno);
        return t;
    }

    static Fuerte cargar(CompoundTag t) {
        Fuerte f = new Fuerte(BlockPos.of(t.getLong("Centro")), t.getInt("Hondo"));
        f.terreno = t.getCompound("Terreno");
        return f;
    }
}
