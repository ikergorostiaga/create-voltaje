package com.voltaje.solar;

import com.voltaje.VoltajeBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Un trozo del panel solar gigante (no se dibuja: lo dibuja el bloque del centro). Si se rompe, se rompe todo el panel. */
public class PanelGigantePartBlock extends Block {

    public static final IntegerProperty PARTE = IntegerProperty.create("parte", 0, 8);
    private static final VoxelShape FORMA = Block.box(0, 10, 0, 16, 13, 16);

    public PanelGigantePartBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(PARTE, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(PARTE);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return FORMA;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    private static BlockPos centro(BlockPos pos, BlockState state) {
        int i = state.getValue(PARTE);
        return pos.offset(1 - i % 3, 0, 1 - i / 3);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        super.onRemove(state, level, pos, newState, movedByPiston);
        if (!state.is(newState.getBlock()) && !level.isClientSide) {
            BlockPos c = centro(pos, state);
            if (level.getBlockState(c).getBlock() instanceof PanelGiganteBlock)
                level.destroyBlock(c, true);
        }
    }

    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
        return new ItemStack(VoltajeBlocks.PANEL_GIGANTE.get());
    }
}
