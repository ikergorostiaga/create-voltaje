package com.voltaje.automata;

import java.util.function.Supplier;

import com.voltaje.granja.MaquinaGranja;
import com.voltaje.granja.MaquinaGranjaBlock;
import com.voltaje.gui.TipoGui;

import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;

/** Máquina con frente (rompedor y colocador): el frente mira hacia donde mirabas al ponerla. */
public class MaquinaOrientadaBlock<T extends MaquinaGranja> extends MaquinaGranjaBlock<T> {

    public static final DirectionProperty FACING = DirectionalBlock.FACING;

    public MaquinaOrientadaBlock(Properties properties, Class<T> clase, Supplier<BlockEntityType<? extends T>> tipo, TipoGui gui) {
        super(properties, clase, tipo, gui);
        registerDefaultState(defaultBlockState().setValue(FACING, net.minecraft.core.Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return defaultBlockState().setValue(FACING, ctx.getNearestLookingDirection());
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rot) {
        return state.setValue(FACING, rot.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }
}
