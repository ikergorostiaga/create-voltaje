package com.voltaje.lampara;

import com.simibubi.create.foundation.block.IBE;
import com.voltaje.VoltajeBlockEntityTypes;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/** Lámpara eléctrica: da luz solo mientras le llega energía. */
public class LamparaBlock extends Block implements IBE<LamparaBlockEntity> {

    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    public LamparaBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(LIT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LIT);
    }

    public static int lightFor(BlockState state) {
        return state.getValue(LIT) ? 15 : 0;
    }

    @Override
    public Class<LamparaBlockEntity> getBlockEntityClass() {
        return LamparaBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends LamparaBlockEntity> getBlockEntityType() {
        return VoltajeBlockEntityTypes.LAMPARA.get();
    }
}
