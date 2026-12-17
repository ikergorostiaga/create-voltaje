package com.voltaje.fundicion;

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
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

/** Controlador de la fundición industrial: va en el centro de una cara de un cubo hueco de 3x3x3 de carcasa de fundición. */
public class FundicionBlock extends HorizontalDirectionalBlock implements IBE<FundicionBlockEntity>, IWrenchable {

    public static final com.mojang.serialization.MapCodec<FundicionBlock> CODEC = simpleCodec(FundicionBlock::new);
    public static final BooleanProperty FORMADO = BooleanProperty.create("formado");

    public FundicionBlock(Properties properties) {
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
        // con algo fundible (o carbón) en la mano, lo mete
        if (Metales.fusion(stack) != null || Metales.esCarbon(stack)) {
            if (!level.isClientSide)
                withBlockEntityDo(level, pos, be -> be.meter(player, stack));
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
            withBlockEntityDo(level, pos, FundicionBlockEntity::deshacer);
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    public Class<FundicionBlockEntity> getBlockEntityClass() {
        return FundicionBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends FundicionBlockEntity> getBlockEntityType() {
        return VoltajeBlockEntityTypes.FUNDICION.get();
    }
}
