package com.voltaje.espacio.asteroides;

import com.mojang.serialization.Codec;
import com.voltaje.espacio.EspacioBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * El corazón de los asteroides grandes: una cueva redonda en el centro, forrada de lo más raro que hay, con una bola de mineral flotando en
 * medio. Se coloca una vez por trozo del mundo, si el centro de un asteroide grande cae en él.
 */
public class CorazonFeature extends Feature<NoneFeatureConfiguration> {

    public CorazonFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
        WorldGenLevel level = ctx.level();
        BlockPos o = ctx.origin();
        if (!(level.getLevel().getChunkSource().randomState().router().finalDensity() instanceof SueloAsteroides suelo))
            return false;
        int cx = o.getX() >> 4, cz = o.getZ() >> 4;
        boolean algo = false;
        for (SueloAsteroides.Roca a : suelo.cerca(cx, cz))
            if (a.r() > SueloAsteroides.GRANDE && Mth.floor(a.x()) >> 4 == cx && Mth.floor(a.z()) >> 4 == cz && a.semilla() != 4242) {
                corazon(level, ctx.random(), a);
                algo = true;
            }
        return algo;
    }

    private static void corazon(WorldGenLevel level, RandomSource azar, SueloAsteroides.Roca a) {
        BlockState raro = EspacioBlocks.MENA_IRIDIO.getDefaultState();
        BlockState otro = switch (a.clase()) {
            case SueloAsteroides.METAL -> EspacioBlocks.MENA_PLATINO.getDefaultState();
            case SueloAsteroides.HIELO -> EspacioBlocks.ROCA_HELIO.getDefaultState();
            default -> EspacioBlocks.MENA_DIAMANTE.getDefaultState();
        };
        double r = 4.2 + azar.nextDouble() * 2.6;
        BlockPos c = BlockPos.containing(a.x(), a.y(), a.z());
        int n = Mth.ceil(r) + 2;
        for (BlockPos p : BlockPos.betweenClosed(c.offset(-n, -n, -n), c.offset(n, n, n))) {
            double d = Math.sqrt(p.distSqr(c)) + azar.nextDouble() * 0.7;
            if (d > r + 1.6 || !level.getBlockState(p).is(Asteroides.ROCAS))
                continue;
            if (d < 1.9)
                level.setBlock(p, azar.nextInt(3) == 0 ? otro : raro, Block.UPDATE_CLIENTS);
            else if (d < r)
                level.setBlock(p, Blocks.CAVE_AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
            else {
                float q = azar.nextFloat();
                if (q < 0.16f)
                    level.setBlock(p, raro, Block.UPDATE_CLIENTS);
                else if (q < 0.4f)
                    level.setBlock(p, otro, Block.UPDATE_CLIENTS);
            }
        }
    }
}
