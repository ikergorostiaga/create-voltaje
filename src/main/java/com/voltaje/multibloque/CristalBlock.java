package com.voltaje.multibloque;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

/** Pared de cristal de un multibloque: se ve lo de dentro y se une con el resto al montarse. */
public class CristalBlock extends TransparentBlock {

    public CristalBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(Parte.PARTE, Parte.SUELTO));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(Parte.PARTE);
    }
}
