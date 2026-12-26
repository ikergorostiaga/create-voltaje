package com.voltaje.espacio.europa;

import com.mojang.serialization.Codec;
import com.voltaje.espacio.EspacioBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;

/** Los penitentes: campos de cuchillas de hielo, todas mirando hacia el mismo lado, que hace el sol al comerse la escarcha. */
public class PenitentesFeature extends Feature<NoneFeatureConfiguration> {

    private static final SimplexNoise DONDE = new SimplexNoise(RandomSource.create(2015));

    public PenitentesFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
        WorldGenLevel level = ctx.level();
        RandomSource r = ctx.random();
        int x0 = ctx.origin().getX() & ~15, z0 = ctx.origin().getZ() & ~15;
        boolean alguno = false;
        for (int fila = 0; fila < 5; fila++)
            for (int i = 0; i < 3; i++) {
                int x = x0 + 2 + r.nextInt(12), z = z0 + 1 + fila * 3;
                double aqui = DONDE.getValue(x * 0.011, z * 0.011);
                if (aqui < 0.5)
                    continue;
                BlockPos p = level.getHeightmapPos(Heightmap.Types.WORLD_SURFACE_WG, new BlockPos(x, 0, z));
                if (p.getY() < Europa.MAR + 4 || !level.getBlockState(p.below()).is(Europa.HIELOS))
                    continue;
                int alto = 2 + r.nextInt(3) + (int) ((aqui - 0.5) * 9), medio = 1 + alto / 3;
                for (int dx = -medio; dx <= medio; dx++) {
                    int sube = Math.round(alto * (1 - Math.abs(dx) / (medio + 1f))) + (dx == 0 ? 0 : r.nextInt(2) - 1);
                    for (int y = -2; y < sube; y++) {
                        BlockPos q = p.offset(dx, y, 0);
                        if (level.getBlockState(q).isAir())
                            level.setBlock(q, y == sube - 1 ? EspacioBlocks.ESCARCHA.getDefaultState() : EspacioBlocks.HIELO_EUROPEO.getDefaultState(), 2);
                    }
                }
                alguno = true;
            }
        return alguno;
    }
}
