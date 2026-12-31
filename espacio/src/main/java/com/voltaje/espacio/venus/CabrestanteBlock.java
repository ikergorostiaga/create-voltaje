package com.voltaje.espacio.venus;

import java.util.function.Supplier;

import com.voltaje.espacio.AparatoBlock;

import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;

/** El cabrestante: su brazo sale hacia donde mira quien lo pone, que es hacia el borde. */
public class CabrestanteBlock extends AparatoBlock<CabrestanteBlockEntity> {

    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;

    public CabrestanteBlock(Properties properties, Supplier<BlockEntityType<? extends CabrestanteBlockEntity>> tipo) {
        super(properties, CabrestanteBlockEntity.class, tipo, null);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection());
    }

    @Override
    protected BlockState rotate(BlockState st, Rotation r) {
        return st.setValue(FACING, r.rotate(st.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState st, Mirror m) {
        return st.rotate(m.getRotation(st.getValue(FACING)));
    }

    /** Con la góndola colgando no se puede girar: hay que quitarlo y ponerlo otra vez. */
    @Override
    public BlockState getRotatedBlockState(BlockState st, Direction cara) {
        return st;
    }
}
