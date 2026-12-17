package com.voltaje.solar;

import com.voltaje.VoltajeBlockEntityTypes;
import com.voltaje.VoltajeBlocks;
import com.voltaje.generador.BloqueConBE;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.Shapes;

/**
 * Panel solar gigante: un poste en el centro con un panel de 3x3 encima. Al ponerlo rellena los 8 huecos de
 * alrededor con partes invisibles (para que se pueda pisar y romper el panel por cualquier sitio).
 */
public class PanelGiganteBlock extends BloqueConBE<PanelAvanzadoBlockEntity> {

    public PanelGiganteBlock(Properties properties) {
        super(properties, PanelAvanzadoBlockEntity.class, () -> VoltajeBlockEntityTypes.PANEL_AVANZADO.get(),
                Shapes.or(Block.box(5, 0, 5, 11, 10, 11), Block.box(0, 10, 0, 16, 13, 16)));
    }

    /** La posición de la parte i (0 a 8, el 4 es el centro). */
    public static BlockPos parte(BlockPos centro, int i) {
        return centro.offset(i % 3 - 1, 0, i / 3 - 1);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        for (int i = 0; i < 9; i++)
            if (i != 4 && !ctx.getLevel().getBlockState(parte(ctx.getClickedPos(), i)).canBeReplaced(ctx))
                return null;
        return defaultBlockState();
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (level.isClientSide)
            return;
        for (int i = 0; i < 9; i++)
            if (i != 4)
                level.setBlock(parte(pos, i), VoltajeBlocks.PANEL_GIGANTE_PARTE.get().defaultBlockState()
                        .setValue(PanelGigantePartBlock.PARTE, i), Block.UPDATE_ALL);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()))
            for (int i = 0; i < 9; i++) {
                BlockPos p = parte(pos, i);
                if (i != 4 && level.getBlockState(p).getBlock() instanceof PanelGigantePartBlock
                        && level.getBlockState(p).getValue(PanelGigantePartBlock.PARTE) == i)
                    level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS);
            }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
