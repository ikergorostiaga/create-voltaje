package com.voltaje.cromo.ciudad;

import java.util.EnumSet;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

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

/** El mundo de la ciudad: no hay ruido ni montañas, solo calles y edificios hasta donde llegue la vista. */
public class CiudadGenerador extends ChunkGenerator {

    public static final MapCodec<CiudadGenerador> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(BiomeSource.CODEC.fieldOf("biome_source").forGetter(g -> g.biomeSource)).apply(i, CiudadGenerador::new));

    private volatile Plano plano = new Plano(0);

    public CiudadGenerador(BiomeSource biomas) {
        super(biomas);
    }

    @Override
    protected MapCodec<? extends ChunkGenerator> codec() {
        return CODEC;
    }

    /** Por aquí pasa la semilla del mundo antes de que se haga el primer chunk. */
    @Override
    public ChunkGeneratorStructureState createState(HolderLookup<StructureSet> sets, RandomState azar, long semilla) {
        plano = new Plano(semilla);
        return super.createState(sets, azar, semilla);
    }

    public Plano plano() {
        return plano;
    }

    @Override
    public CompletableFuture<ChunkAccess> fillFromNoise(Blender blender, RandomState azar, StructureManager estructuras, ChunkAccess chunk) {
        Plano p = plano;
        return CompletableFuture.supplyAsync(Util.wrapThreadWithTaskName("wgen_ciudad", () -> {
            Edificios.construir(new Pintor(chunk), p, chunk.getPos());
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
        return Plano.SUELO + 1;
    }

    @Override
    public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor level, RandomState azar) {
        return new NoiseColumn(0, new BlockState[0]);
    }

    @Override
    public void addDebugScreenInfo(List<String> l, RandomState azar, BlockPos pos) {
        Plano.Manzana m = plano.en(pos.getX(), pos.getZ());
        l.add("Ciudad: " + m.barrio() + " " + m.solar() + " alto " + m.alto() + " estilo " + m.estilo());
    }
}
