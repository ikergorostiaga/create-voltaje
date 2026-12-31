package com.voltaje.planeta.desastre;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** El agua de un tsunami: se nada en ella y se ve como la de verdad, pero ni corre ni moja nada, y se va sola a su hora. */
public class AguaRiadaBlock extends Block {

    public AguaRiadaBlock(Properties p) {
        super(p);
    }

    @Override
    protected FluidState getFluidState(BlockState st) {
        return Fluids.WATER.getSource(false);
    }

    @Override
    protected RenderShape getRenderShape(BlockState st) {
        return RenderShape.INVISIBLE;
    }

    @Override
    protected VoxelShape getShape(BlockState st, BlockGetter l, BlockPos p, CollisionContext c) {
        return Shapes.empty();
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState st, BlockGetter l, BlockPos p) {
        return true;
    }

    @Override
    protected void tick(BlockState st, ServerLevel l, BlockPos p, RandomSource r) {
        l.setBlock(p, Blocks.AIR.defaultBlockState(), UPDATE_CLIENTS | UPDATE_KNOWN_SHAPE);
    }

    /** Por si a alguna se le pierde la cuenta. */
    @Override
    protected void randomTick(BlockState st, ServerLevel l, BlockPos p, RandomSource r) {
        if (!l.getBlockTicks().hasScheduledTick(p, this))
            tick(st, l, p, r);
    }
}
