package com.voltaje.planeta.centro;

import com.mojang.serialization.Codec;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** Lianas de luz que cuelgan del techo de la caverna, como estrellas en hilos. */
public class LianasFeature extends Feature<NoneFeatureConfiguration> {

    public LianasFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
        WorldGenLevel l = ctx.level();
        RandomSource r = ctx.random();
        BlockPos c = CristalFeature.apoyo(l, ctx.origin(), true);
        if (c == null)
            return false;
        for (int i = 0; i < 14; i++) {
            BlockPos.MutableBlockPos p = c.offset(Mth.nextInt(r, -7, 7), -4, Mth.nextInt(r, -7, 7)).mutable();
            for (int k = 0; k < 9 && l.getBlockState(p).isAir() && l.getBlockState(p.above()).isAir(); k++)
                p.move(0, 1, 0);
            SetaFeature.liana(l, r, p.immutable(), 3 + r.nextInt(22));
        }
        return true;
    }
}
