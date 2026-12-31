package com.voltaje.planeta.centro;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** La roca que levanta el guante: a los pocos segundos se deshace. */
public class RocaAlzadaBlock extends Block {

    public RocaAlzadaBlock(Properties p) {
        super(p);
    }

    @Override
    protected void tick(BlockState st, ServerLevel l, BlockPos p, RandomSource r) {
        l.levelEvent(2001, p, Block.getId(st));
        l.setBlock(p, Blocks.AIR.defaultBlockState(), UPDATE_ALL);
    }

    /** Por si se le pierde la cuenta. */
    @Override
    protected void randomTick(BlockState st, ServerLevel l, BlockPos p, RandomSource r) {
        if (!l.getBlockTicks().hasScheduledTick(p, this))
            tick(st, l, p, r);
    }
}
