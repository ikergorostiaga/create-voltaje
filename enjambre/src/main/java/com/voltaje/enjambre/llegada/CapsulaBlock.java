package com.voltaje.enjambre.llegada;

import com.voltaje.enjambre.EnjambreBlockEntities;
import com.voltaje.generador.BloqueConBE;

import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;

/** La cápsula clavada en el suelo. Abulta tres bloques, pero ocupa uno. */
public class CapsulaBlock extends BloqueConBE<CapsulaBlockEntity> {

    public static final DirectionProperty FRENTE = BlockStateProperties.HORIZONTAL_FACING;

    public CapsulaBlock(Properties p) {
        super(p, CapsulaBlockEntity.class, () -> EnjambreBlockEntities.CAPSULA.get(), Block.box(-5, 0, -5, 21, 24, 21));
        registerDefaultState(defaultBlockState().setValue(FRENTE, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        super.createBlockStateDefinition(b);
        b.add(FRENTE);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext c) {
        return defaultBlockState().setValue(FRENTE, c.getHorizontalDirection().getOpposite());
    }

    @Override
    protected BlockState rotate(BlockState st, Rotation r) {
        return st.setValue(FRENTE, r.rotate(st.getValue(FRENTE)));
    }

    @Override
    protected BlockState mirror(BlockState st, Mirror m) {
        return rotate(st, m.getRotation(st.getValue(FRENTE)));
    }
}
