package com.voltaje.espacio.alien;

import com.mojang.serialization.Codec;
import com.voltaje.espacio.EspacioBlocks;
import com.voltaje.espacio.VoltajeEspacio;
import com.voltaje.espacio.luna.Luna;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.storage.loot.LootTable;

/** Un nido en una cueva de la Luna: el suelo y las paredes cubiertos de resina, con luces, huevos y lo que han ido guardando. */
public class NidoFeature extends Feature<NoneFeatureConfiguration> {

    private static final ResourceKey<LootTable> BOTIN = ResourceKey.create(Registries.LOOT_TABLE, VoltajeEspacio.rl("chests/nido_selenita"));

    public NidoFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
        WorldGenLevel level = ctx.level();
        RandomSource r = ctx.random();
        BlockPos.MutableBlockPos p = ctx.origin().mutable();
        // hay que caer dentro de una cueva: se baja hasta su suelo
        if (!level.isEmptyBlock(p))
            return false;
        for (int i = 0; i < 14 && level.isEmptyBlock(p.below()); i++)
            p.move(Direction.DOWN);
        BlockPos c = p.immutable();
        if (!level.getBlockState(c.below()).is(Luna.SUELO) || c.getY() > level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE_WG, c.getX(), c.getZ()) - 8)
            return false;
        int radio = 5 + r.nextInt(3);
        boolean cofre = false;
        for (BlockPos q : BlockPos.betweenClosed(c.offset(-radio, -4, -radio), c.offset(radio, 6, radio))) {
            double d = Math.sqrt(q.distSqr(c)) / radio;
            BlockState st = level.getBlockState(q);
            if (d > 1 || !st.is(Luna.SUELO) || r.nextDouble() < d * d * 0.8)
                continue;
            boolean arriba = level.isEmptyBlock(q.above());
            if (!arriba && !toca(level, q))
                continue;
            level.setBlock(q, r.nextInt(14) == 0 ? EspacioBlocks.BIOLUZ.getDefaultState() : EspacioBlocks.RESINA.getDefaultState(), 2);
            if (!arriba || q.getY() > c.getY() + 2)
                continue;
            if (!cofre && d < 0.35 && r.nextInt(4) == 0) {
                cofre = true;
                level.setBlock(q.above(), Blocks.BARREL.defaultBlockState().setValue(net.minecraft.world.level.block.BarrelBlock.FACING, Direction.UP), 2);
                net.minecraft.world.RandomizableContainer.setBlockEntityLootTable(level, r, q.above(), BOTIN);
            } else if (r.nextDouble() < 0.16 * (1.2 - d))
                level.setBlock(q.above(), EspacioBlocks.HUEVO.getDefaultState(), 2);
        }
        return true;
    }

    /** Si por algún lado da a la cueva. */
    private static boolean toca(WorldGenLevel level, BlockPos q) {
        for (Direction d : Direction.values())
            if (level.isEmptyBlock(q.relative(d)))
                return true;
        return false;
    }
}
