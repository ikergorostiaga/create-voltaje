package com.voltaje.aero;

import com.voltaje.VoltajeConfig;
import com.voltaje.cable.CableBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Mástil del aerogenerador: un tubo blanco que por dentro lleva cable, así la energía baja por él. */
public class MastilAeroBlock extends CableBlock {

    private static final VoxelShape FORMA = Block.box(4, 0, 4, 12, 16, 12);

    public MastilAeroBlock(Properties properties) {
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
