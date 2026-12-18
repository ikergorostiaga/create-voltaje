package com.voltaje.fision;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;
import com.voltaje.VoltajeBlockEntityTypes;
import com.voltaje.VoltajeItems;
import com.voltaje.generador.BloqueConBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Controlador del reactor de fisión: va en una pared de una caja hueca (de 3x3x3 a 7x7x7) de Carcasa de fisión
 * y Cristal de fisión, mirando hacia fuera. Dentro van las Barras de combustible y las Barras de control.
 */
public class ReactorFisionBlock extends HorizontalDirectionalBlock implements IBE<ReactorFisionBlockEntity>, IWrenchable {

    public static final com.mojang.serialization.MapCodec<ReactorFisionBlock> CODEC = simpleCodec(ReactorFisionBlock::new);
    public static final BooleanProperty FORMADO = BooleanProperty.create("formado");

    public ReactorFisionBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(FORMADO, false)
                .setValue(BloqueConBE.ACTIVA, false));
    }

    @Override
    protected com.mojang.serialization.MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, FORMADO, BloqueConBE.ACTIVA);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
            InteractionHand hand, BlockHitResult hit) {
        if (stack.isEmpty())
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (stack.is(VoltajeItems.LINGOTE_URANIO.get()) || stack.is(Items.WATER_BUCKET)) {
            if (!level.isClientSide)
                withBlockEntityDo(level, pos, be -> be.meter(player, hand, stack));
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide)
            withBlockEntityDo(level, pos, be -> {
                be.comprobar();
                player.displayClientMessage(Component.literal(be.estadoTexto()), true);
            });
        return InteractionResult.SUCCESS;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()))
            withBlockEntityDo(level, pos, ReactorFisionBlockEntity::deshacer);
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    public Class<ReactorFisionBlockEntity> getBlockEntityClass() {
        return ReactorFisionBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends ReactorFisionBlockEntity> getBlockEntityType() {
        return VoltajeBlockEntityTypes.REACTOR_FISION.get();
    }
}
