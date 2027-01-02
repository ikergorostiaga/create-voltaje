package com.voltaje.enjambre.colmena;

import com.voltaje.enjambre.EnjambreBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** El manto rojo de los brotes. Sin un brote o una colmena cerca se va secando, y el nuestro se lo come. */
public class MantoRivalBlock extends Block {

    private static final VoxelShape FORMA = Block.box(0, 0, 0, 16, 1, 16);

    public MantoRivalBlock(Properties p) {
        super(p);
    }

    @Override
    protected VoxelShape getShape(BlockState st, BlockGetter l, BlockPos q, CollisionContext c) {
        return FORMA;
    }

    @Override
    protected boolean canSurvive(BlockState st, LevelReader l, BlockPos q) {
        return l.getBlockState(q.below()).isFaceSturdy(l, q.below(), Direction.UP);
    }

    @Override
    protected BlockState updateShape(BlockState st, Direction d, BlockState otro, LevelAccessor l, BlockPos q, BlockPos x) {
        return canSurvive(st, l, q) ? super.updateShape(st, d, otro, l, q, x) : Blocks.AIR.defaultBlockState();
    }

    @Override
    protected void randomTick(BlockState st, ServerLevel l, BlockPos q, RandomSource r) {
        int k = BroteBlockEntity.RADIO + 1;
        if (!l.hasChunksAt(q.getX() - k, q.getZ() - k, q.getX() + k, q.getZ() + k))
            return;
        for (BlockPos x : BlockPos.betweenClosed(q.offset(-k, -4, -k), q.offset(k, 4, k)))
            if (l.getBlockState(x).is(EnjambreBlocks.BROTE.get()))
                return;
        l.removeBlock(q, false);
    }
}
