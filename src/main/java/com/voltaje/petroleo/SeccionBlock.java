package com.voltaje.petroleo;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/** Sección de la torre de destilación. Montadas, se unen en una sola columna (0 suelta, 1 abajo, 2 en medio, 3 arriba). */
public class SeccionBlock extends Block {

    public static final IntegerProperty TRAMO = IntegerProperty.create("tramo", 0, 3);

    public SeccionBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(TRAMO, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(TRAMO);
    }
}
