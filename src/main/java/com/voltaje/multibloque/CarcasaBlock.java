package com.voltaje.multibloque;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

/** Pared de un multibloque: un bloque normal que cambia de textura cuando la estructura se monta. */
public class CarcasaBlock extends Block {

    public CarcasaBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(Parte.PARTE, Parte.SUELTO));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(Parte.PARTE);
    }
}
