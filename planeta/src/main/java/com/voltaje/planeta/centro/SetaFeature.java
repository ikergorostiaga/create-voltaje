package com.voltaje.planeta.centro;

import com.mojang.serialization.Codec;
import com.voltaje.planeta.PlanetaBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Una seta gigante que brilla: el tallo se tuerce un poco al subir y se ensancha en la base; el sombrero es una campana o un plato, con
 * lianas de luz colgando del borde.
 */
public class SetaFeature extends Feature<NoneFeatureConfiguration> {

    public SetaFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
        WorldGenLevel l = ctx.level();
        RandomSource r = ctx.random();
        BlockPos c = CristalFeature.apoyo(l, ctx.origin(), false);
        if (c == null || !l.getBlockState(c).is(PlanetaBlocks.MUSGO.get()))
            return false;
        boolean plato = r.nextInt(3) == 0;
        int alto = 7 + (int) (r.nextDouble() * r.nextDouble() * 22);
        double radio = Mth.clamp(2.6 + alto * 0.24 + r.nextDouble() * 1.6, 3, 8.6), grueso = alto > 17 ? 1.5 : alto > 11 ? 1.0 : 0.4;
        for (int i = 1; i <= alto + 4; i++)
            if (!l.getBlockState(c.above(i)).isAir())
                return false;
        BlockState tallo = PlanetaBlocks.TALLO.getDefaultState(), sombrero = (r.nextInt(5) < 3 ? PlanetaBlocks.SOMBRERO_AZUL : PlanetaBlocks.SOMBRERO_VIOLETA).getDefaultState();
        double tuerce = r.nextDouble() * Math.PI * 2, cuanto = r.nextDouble() * Math.min(3.2, alto * 0.16);
        double cx = 0, cz = 0;
        for (int y = -2; y <= alto; y++) {
            double k = Math.max(0, y) / (double) alto, curva = Math.sin(k * Math.PI * 0.9) * cuanto;
            cx = Math.cos(tuerce) * curva;
            cz = Math.sin(tuerce) * curva;
            double g = grueso + Math.max(0, 1 - y / 3.0) * (0.5 + grueso * 0.6);
            int t = Mth.ceil(g);
            for (int x = -t; x <= t; x++)
                for (int z = -t; z <= t; z++)
                    if (x * x + z * z <= g * g + 0.3)
                        poner(l, c.offset(Mth.floor(cx + x + 0.5), y, Mth.floor(cz + z + 0.5)), tallo, y < 1);
        }
        BlockPos arriba = c.offset(Mth.floor(cx + 0.5), alto, Mth.floor(cz + 0.5));
        int t = Mth.ceil(radio), hondo = plato ? 1 : Mth.ceil(radio * 0.55);
        double altura = plato ? 1.9 : radio * 0.72;
        for (int x = -t; x <= t; x++)
            for (int z = -t; z <= t; z++) {
                double d = Math.sqrt(x * x + z * z) / radio;
                if (d > 1)
                    continue;
                // la cáscara de fuera: por dentro la campana está hueca
                int sube = Mth.floor(Math.sqrt(1 - d * d) * altura + 0.5), dentro = d < 0.82 ? Mth.floor(Math.sqrt(1 - d * d * 1.45 > 0 ? 1 - d * d * 1.45 : 0) * (altura - 1.4)) : -hondo;
                for (int y = plato ? sube - 1 : Math.max(dentro, d < 0.82 ? 0 : -hondo + (d < 0.92 ? 1 : 0)); y <= sube; y++)
                    poner(l, arriba.offset(x, y, z), sombrero, false);
                if (d > 0.7 && r.nextInt(7) == 0)
                    liana(l, r, arriba.offset(x, plato ? sube - 2 : (d < 0.82 ? -1 : -hondo - 1 + (d < 0.92 ? 1 : 0)), z), 2 + r.nextInt(Math.max(2, alto / 2)));
            }
        return true;
    }

    private static void poner(WorldGenLevel l, BlockPos p, BlockState st, boolean encima) {
        if (l.isOutsideBuildHeight(p) || !l.ensureCanWrite(p))
            return;
        BlockState hay = l.getBlockState(p);
        if (hay.isAir() || encima && !hay.is(net.minecraft.world.level.block.Blocks.BEDROCK) && !hay.is(PlanetaBlocks.CAPULLO.get()) || hay.canBeReplaced() && hay.getFluidState().isEmpty())
            l.setBlock(p, st, 2);
    }

    /** Una liana que cuelga desde ahí, si hay de qué. */
    static void liana(WorldGenLevel l, RandomSource r, BlockPos p, int largo) {
        if (!l.ensureCanWrite(p) || !l.getBlockState(p).isAir() || !l.getBlockState(p.above()).isFaceSturdy(l, p.above(), net.minecraft.core.Direction.DOWN))
            return;
        int n = 0;
        while (n < largo && l.getBlockState(p.below(n + 1)).isAir() && l.getBlockState(p.below(n)).isAir())
            n++;
        for (int k = 0; k <= n; k++)
            if (l.getBlockState(p.below(k)).isAir())
                l.setBlock(p.below(k), PlanetaBlocks.LIANA.getDefaultState().setValue(LianaBlock.PUNTA, k == n), 2);
    }
}
