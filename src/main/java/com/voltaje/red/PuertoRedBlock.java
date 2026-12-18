package com.voltaje.red;

import java.util.function.Supplier;

import com.voltaje.granja.MaquinaGranjaBlock;
import com.voltaje.gui.TipoGui;

import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;

/**
 * Importador y exportador de la red: la boca (delante) va pegada al cofre, horno... y por detrás se conecta a la red
 * con un tubo de objetos o pegado a la terminal. Se pone mirando al bloque en el que haces clic.
 */
public class PuertoRedBlock extends MaquinaGranjaBlock<PuertoRedBlockEntity> {

    public static final DirectionProperty FACING = DirectionalBlock.FACING;

    public PuertoRedBlock(Properties properties, Supplier<BlockEntityType<? extends PuertoRedBlockEntity>> tipo, TipoGui gui) {
        super(properties, PuertoRedBlockEntity.class, tipo, gui);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return defaultBlockState().setValue(FACING, ctx.getClickedFace().getOpposite());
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
