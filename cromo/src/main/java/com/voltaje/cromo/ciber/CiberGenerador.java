package com.voltaje.cromo.ciber;

import java.util.EnumSet;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.voltaje.cromo.ciudad.Pintor;

import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.levelgen.structure.StructureSet;

/** El ciberespacio: la nada, y en cada celda un servidor hecho de salas que flotan. */
public class CiberGenerador extends ChunkGenerator {

    public static final MapCodec<CiberGenerador> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(BiomeSource.CODEC.fieldOf("biome_source").forGetter(g -> g.biomeSource)).apply(i, CiberGenerador::new));

    private volatile long semilla = 0;

    public CiberGenerador(BiomeSource biomas) {
        super(biomas);
    }

    @Override
    protected MapCodec<? extends ChunkGenerator> codec() {
        return CODEC;
    }

    @Override
    public ChunkGeneratorStructureState createState(HolderLookup<StructureSet> sets, RandomState azar, long semilla) {
        this.semilla = semilla;
        return super.createState(sets, azar, semilla);
    }

    public long semilla() {
        return semilla;
    }

    @Override
    public CompletableFuture<ChunkAccess> fillFromNoise(Blender blender, RandomState azar, StructureManager estructuras, ChunkAccess chunk) {
        long s = semilla;
        return CompletableFuture.supplyAsync(Util.wrapThreadWithTaskName("wgen_ciber", () -> {
            Fortaleza f = Fortaleza.en(s, chunk.getPos().getMiddleBlockX(), chunk.getPos().getMiddleBlockZ());
            if (f != null)
                f.pintar(new Pintor(chunk));
            Heightmap.primeHeightmaps(chunk, EnumSet.of(Heightmap.Types.OCEAN_FLOOR_WG, Heightmap.Types.WORLD_SURFACE_WG));
            return chunk;
        }), Util.backgroundExecutor());
    }

    @Override
    public void applyCarvers(WorldGenRegion region, long semilla, RandomState azar, BiomeManager biomas, StructureManager estructuras, ChunkAccess chunk, GenerationStep.Carving paso) {
    }

    @Override
    public void buildSurface(WorldGenRegion region, StructureManager estructuras, RandomState azar, ChunkAccess chunk) {
    }

    @Override
    public void spawnOriginalMobs(WorldGenRegion region) {
    }

    @Override
    public int getGenDepth() {
        return 256;
    }

    @Override
    public int getSeaLevel() {
        return 0;
    }

    @Override
    public int getMinY() {
        return 0;
    }

    @Override
    public int getBaseHeight(int x, int z, Heightmap.Types tipo, LevelHeightAccessor level, RandomState azar) {
        return 0;
    }

    @Override
    public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor level, RandomState azar) {
        return new NoiseColumn(0, new BlockState[0]);
    }

    @Override
    public void addDebugScreenInfo(List<String> l, RandomState azar, BlockPos pos) {
        Fortaleza f = Fortaleza.en(semilla, pos.getX(), pos.getZ());
        if (f != null) {
            int s = f.sala(pos.getCenter());
            l.add("Red: celda " + f.celda + " nivel " + f.nivel + (s < 0 ? "" : " sala " + s + " " + f.salas.get(s).clase()));
        }
    }
}
