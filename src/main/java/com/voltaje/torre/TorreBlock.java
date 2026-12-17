package com.voltaje.torre;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;
import com.voltaje.VoltajeBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Torre de alta tensión: se une a otras torres con la Bobina de alta tensión y la energía pasa por el cable
 * colgante como si fuera un cable normal. Se le mete energía por abajo o por los lados (cables, celosía, baterías).
 * Agachado + clic derecho con la mano vacía quita todos sus cables.
 */
public class TorreBlock extends Block implements IBE<TorreBlockEntity>, IWrenchable {

    private static final VoxelShape FORMA = Shapes.or(Block.box(3, 0, 3, 13, 4, 13), Block.box(5, 4, 5, 11, 12, 11),
            Block.box(0, 10, 6, 16, 13, 10), Block.box(6, 12, 6, 10, 16, 10));

    public TorreBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return FORMA;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
            InteractionHand hand, BlockHitResult hit) {
        return stack.isEmpty() ? ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION
                : ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide)
            withBlockEntityDo(level, pos, be -> {
                if (player.isShiftKeyDown())
                    be.quitarCables(player);
                else
                    player.displayClientMessage(be.resumen(), true);
            });
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()))
            withBlockEntityDo(level, pos, be -> be.quitarCables(null));
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    public Class<TorreBlockEntity> getBlockEntityClass() {
        return TorreBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends TorreBlockEntity> getBlockEntityType() {
        return VoltajeBlockEntityTypes.TORRE.get();
    }
}
