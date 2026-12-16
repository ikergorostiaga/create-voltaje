package com.voltaje.medidor;

import com.simibubi.create.foundation.block.IBE;
import com.voltaje.VoltajeBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/**
 * Medidor de energía: se pone en medio de un cable. La energía entra por detrás y sale por delante
 * (la cara con la flecha), y el medidor enseña cuántos FE/t pasan.
 * Un comparador pegado a él da más señal cuanta más energía pasa.
 */
public class MedidorBlock extends Block implements IBE<MedidorBlockEntity> {

    public static final DirectionProperty FACING = BlockStateProperties.FACING;
    /** Posición de la aguja del dial, de 0 a 4. */
    public static final IntegerProperty NIVEL = IntegerProperty.create("nivel", 0, 4);

    public MedidorBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(NIVEL, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, NIVEL);
    }

    /** La salida mira hacia donde mira el jugador al colocarlo (la energía va "hacia delante"). */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getNearestLookingDirection());
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        MedidorBlockEntity be = getBlockEntity(level, pos);
        return be == null ? 0 : be.getRedstoneSignal();
    }

    @Override
    public Class<MedidorBlockEntity> getBlockEntityClass() {
        return MedidorBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends MedidorBlockEntity> getBlockEntityType() {
        return VoltajeBlockEntityTypes.MEDIDOR.get();
    }
}
