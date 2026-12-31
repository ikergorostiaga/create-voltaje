package com.voltaje.planeta.estacion;

import java.util.function.Supplier;

import com.voltaje.planeta.AparatoBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/** La Estación de alertas: mientras hay un aviso, da señal de redstone por todos los lados. */
public class EstacionBlock extends AparatoBlock<EstacionBlockEntity> {

    public static final BooleanProperty ALERTA = BooleanProperty.create("alerta");

    public EstacionBlock(Properties p, Supplier<BlockEntityType<? extends EstacionBlockEntity>> tipo) {
        super(p, EstacionBlockEntity.class, tipo, Block.box(1, 0, 1, 15, 16, 15));
        registerDefaultState(defaultBlockState().setValue(ALERTA, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(ALERTA);
    }

    @Override
    protected boolean isSignalSource(BlockState st) {
        return true;
    }

    @Override
    protected int getSignal(BlockState st, BlockGetter l, BlockPos p, Direction d) {
        return st.getValue(ALERTA) ? 15 : 0;
    }
}
