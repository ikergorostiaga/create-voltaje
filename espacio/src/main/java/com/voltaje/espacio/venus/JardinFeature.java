package com.voltaje.espacio.venus;

import com.mojang.serialization.Codec;
import com.voltaje.espacio.EspacioBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** Un jardín flotante: unas cuantas vejigas juntas, a la deriva justo encima de las nubes, con algas que cuelgan y brillan. */
public class JardinFeature extends Feature<NoneFeatureConfiguration> {

    public JardinFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
        WorldGenLevel l = ctx.level();
        RandomSource r = ctx.random();
        BlockPos c = new BlockPos(ctx.origin().getX(), Venus.CIMA + 5 + r.nextInt(9), ctx.origin().getZ());
        BlockState vejiga = EspacioBlocks.VEJIGA.getDefaultState();
        int bolas = 2 + r.nextInt(4);
        for (int i = 0; i < bolas; i++) {
            BlockPos b = i == 0 ? c : c.offset(r.nextInt(9) - 4, r.nextInt(5) - 2, r.nextInt(9) - 4);
            double radio = i == 0 ? 2.6 + r.nextDouble() * 1.2 : 1.2 + r.nextDouble() * 1.4;
            int t = (int) Math.ceil(radio);
            for (BlockPos q : BlockPos.betweenClosed(b.offset(-t, -t, -t), b.offset(t, t, t))) {
                double dy = (q.getY() - b.getY()) * 1.5;
                if (Math.pow(q.getX() - b.getX(), 2) + dy * dy + Math.pow(q.getZ() - b.getZ(), 2) > radio * radio || !l.getBlockState(q).isAir())
                    continue;
                l.setBlock(q, vejiga, 2);
            }
        }
        // las algas, de lo que quede por debajo
        for (int i = 0; i < 26; i++) {
            BlockPos.MutableBlockPos q = c.offset(r.nextInt(13) - 6, -5, r.nextInt(13) - 6).mutable();
            while (q.getY() < c.getY() + 3 && !l.getBlockState(q).is(EspacioBlocks.VEJIGA.get()))
                q.move(0, 1, 0);
            if (!l.getBlockState(q).is(EspacioBlocks.VEJIGA.get()))
                continue;
            int largo = 1 + r.nextInt(6);
            for (int k = 1; k <= largo; k++) {
                BlockPos a = q.below(k);
                if (!l.getBlockState(a).isAir())
                    break;
                l.setBlock(a, EspacioBlocks.ALGA_AEREA.getDefaultState().setValue(AlgaAereaBlock.PUNTA, k == largo), 2);
            }
        }
        return true;
    }
}
