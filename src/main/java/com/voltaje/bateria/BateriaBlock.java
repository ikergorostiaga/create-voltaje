package com.voltaje.bateria;

import com.simibubi.create.foundation.block.IBE;
import com.voltaje.VoltajeBlockEntityTypes;

import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/**
 * Batería: guarda FE. Recibe energía por todas las caras menos una,
 * y la suelta por la cara de salida (la que tiene el borne de cobre).
 */
public class BateriaBlock extends Block implements IBE<BateriaBlockEntity> {

    public static final DirectionProperty FACING = BlockStateProperties.FACING;
    /** Cuánto de llena está, de 0 (vacía) a 4 (llena). Cambia la textura. */
    public static final IntegerProperty CHARGE = IntegerProperty.create("carga", 0, 4);

    public BateriaBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(CHARGE, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, CHARGE);
    }

    /** La salida mira hacia el bloque contra el que la colocas. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getClickedFace().getOpposite());
    }

    @Override
    public Class<BateriaBlockEntity> getBlockEntityClass() {
        return BateriaBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends BateriaBlockEntity> getBlockEntityType() {
        return VoltajeBlockEntityTypes.BATERIA.get();
    }
}
