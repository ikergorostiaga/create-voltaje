package com.voltaje.fision;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/** Barra de combustible: va dentro del reactor de fisión. Brilla en azul mientras el reactor está encendido. */
public class BarraCombustibleBlock extends Block {

    public static final BooleanProperty ACTIVA = BooleanProperty.create("activa");

    public BarraCombustibleBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(ACTIVA, false));
    }

    public static int luz(BlockState st) {
        return st.getValue(ACTIVA) ? 12 : 3;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ACTIVA);
    }
}
