package com.voltaje.espacio.europa;

import com.mojang.serialization.Codec;
import com.voltaje.espacio.EspacioBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** Un géiser en su montoncito de escarcha, siempre al lado de una grieta (donde el hielo es rojizo). */
public class GeiserFeature extends Feature<NoneFeatureConfiguration> {

    public GeiserFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
        WorldGenLevel level = ctx.level();
        RandomSource r = ctx.random();
        for (int i = 0; i < 24; i++) {
            BlockPos p = level.getHeightmapPos(Heightmap.Types.WORLD_SURFACE_WG, ctx.origin().offset(r.nextInt(15) - 7, 0, r.nextInt(15) - 7)).below();
            if (p.getY() < Europa.MAR + 2 || !level.getBlockState(p).is(EspacioBlocks.HIELO_ROJIZO.get()))
                continue;
            for (BlockPos q : BlockPos.betweenClosed(p.offset(-3, -2, -3), p.offset(3, 1, 3))) {
                double d = Math.sqrt(q.distToCenterSqr(p.getX() + 0.5, q.getY() + 0.5, p.getZ() + 0.5)), alto = 1.7 - d * 0.75 + (r.nextDouble() - 0.5) * 0.5;
                BlockState st = level.getBlockState(q);
                if (q.getY() - p.getY() > alto || !st.isAir() && !st.is(Europa.HIELOS))
                    continue;
                if (d < 0.5)
                    continue;
                level.setBlock(q, r.nextInt(4) == 0 ? EspacioBlocks.HIELO_ROJIZO.getDefaultState() : EspacioBlocks.ESCARCHA.getDefaultState(), 2);
            }
            level.setBlock(p.below(), net.minecraft.world.level.block.Blocks.BLUE_ICE.defaultBlockState(), 2);
            level.setBlock(p, EspacioBlocks.HIELO_ROJIZO.getDefaultState(), 2);
            level.setBlock(p.above(), EspacioBlocks.GEISER.getDefaultState(), 2);
            return true;
        }
        return false;
    }
}
