package com.voltaje.geotermico;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;
import com.voltaje.VoltajeBlockEntityTypes;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/** Generador geotérmico: saca FE del calor de la lava que tenga pegada. La lava no se gasta. */
public class GeotermicoBlock extends Block implements IWrenchable, IBE<GeotermicoBlockEntity> {

    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    public GeotermicoBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(LIT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LIT);
    }

    public static int lightFor(BlockState state) {
        return state.getValue(LIT) ? 10 : 0;
    }

    @Override
    public Class<GeotermicoBlockEntity> getBlockEntityClass() {
        return GeotermicoBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends GeotermicoBlockEntity> getBlockEntityType() {
        return VoltajeBlockEntityTypes.GEOTERMICO.get();
    }
}
