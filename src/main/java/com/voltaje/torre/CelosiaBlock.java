package com.voltaje.torre;

import com.voltaje.VoltajeConfig;
import com.voltaje.cable.CableBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Celosía de acero: el mástil de las torres de alta tensión. Por dentro lleva cable, así que la energía
 * sube y baja por ella como por un cable normal (y se une a los cables que tenga al lado).
 */
public class CelosiaBlock extends CableBlock {

    private static final VoxelShape FORMA = Block_box();

    private static VoxelShape Block_box() {
        return net.minecraft.world.level.block.Block.box(2, 0, 2, 14, 16, 14);
    }

    public CelosiaBlock(Properties properties) {
        super(properties, () -> VoltajeConfig.get(VoltajeConfig.TORRE_MAX_TRANSFER));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return FORMA;
    }

    @Override
    protected VoxelShape getVisualShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }
}
