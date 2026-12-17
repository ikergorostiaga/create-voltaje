package com.voltaje.presa;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;
import com.voltaje.VoltajeBlockEntityTypes;
import com.voltaje.generador.BloqueConBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Controlador de la presa. Va dentro de un muro plano de muro de presa y compuertas, mirando hacia el lado
 * por donde sale el agua (el agua embalsada va detrás).
 */
public class PresaBlock extends HorizontalDirectionalBlock implements IBE<PresaBlockEntity>, IWrenchable {

    public static final com.mojang.serialization.MapCodec<PresaBlock> CODEC = simpleCodec(PresaBlock::new);
    public static final net.minecraft.world.level.block.state.properties.BooleanProperty FORMADO =
            net.minecraft.world.level.block.state.properties.BooleanProperty.create("formado");

    public PresaBlock(Properties properties) {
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

    /** Mira hacia el jugador: el jugador se pone en el lado seco para colocarla. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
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
                be.comprobar();
                player.displayClientMessage(Component.literal(be.estadoTexto()), true);
            });
        return InteractionResult.SUCCESS;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()))
            withBlockEntityDo(level, pos, PresaBlockEntity::deshacer);
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    public Class<PresaBlockEntity> getBlockEntityClass() {
        return PresaBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends PresaBlockEntity> getBlockEntityType() {
        return VoltajeBlockEntityTypes.PRESA.get();
    }
}
