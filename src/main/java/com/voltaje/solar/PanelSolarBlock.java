package com.voltaje.solar;

import com.simibubi.create.foundation.block.IBE;
import com.voltaje.VoltajeBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Panel solar: genera un poco de FE de día si ve el cielo. Media altura, como una losa fina. */
public class PanelSolarBlock extends Block implements IBE<PanelSolarBlockEntity> {

    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 6, 16);

    public PanelSolarBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public Class<PanelSolarBlockEntity> getBlockEntityClass() {
        return PanelSolarBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends PanelSolarBlockEntity> getBlockEntityType() {
        return VoltajeBlockEntityTypes.PANEL_SOLAR.get();
    }
}
