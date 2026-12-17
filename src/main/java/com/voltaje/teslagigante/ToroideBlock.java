package com.voltaje.teslagigante;

import com.voltaje.generador.BloqueConBE;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Pieza de la bobina Tesla gigante (espira o toroide). Se ilumina cuando la bobina está en marcha. */
public class ToroideBlock extends Block {

    private final VoxelShape forma;

    public ToroideBlock(Properties properties, VoxelShape forma) {
        super(properties);
        this.forma = forma;
        registerDefaultState(defaultBlockState().setValue(BloqueConBE.ACTIVA, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(BloqueConBE.ACTIVA);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return forma;
    }
}
