package com.voltaje.infeccion.laboratorio;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/** La luz del laboratorio: blanca, o roja y parpadeando cuando salta la alarma. */
public class LuzBlock extends Block {

    public static final BooleanProperty ALARMA = BooleanProperty.create("alarma");

    public LuzBlock(Properties p) {
        super(p);
        registerDefaultState(defaultBlockState().setValue(ALARMA, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(ALARMA);
    }
}
