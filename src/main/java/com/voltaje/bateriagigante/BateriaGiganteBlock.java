package com.voltaje.bateriagigante;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;
import com.voltaje.VoltajeBlockEntityTypes;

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
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Controlador de la batería gigante. Va en el centro de una cara de una caja hueca (de 3x3x3 a 9x9x9) hecha de
 * carcasa, cristal y puertos de batería, mirando hacia fuera. Dentro van las celdas.
 */
public class BateriaGiganteBlock extends HorizontalDirectionalBlock implements IBE<BateriaGiganteBlockEntity>, IWrenchable {

    public static final com.mojang.serialization.MapCodec<BateriaGiganteBlock> CODEC = simpleCodec(BateriaGiganteBlock::new);
    public static final BooleanProperty FORMADO = BooleanProperty.create("formado");
    public static final IntegerProperty CARGA = IntegerProperty.create("carga", 0, 8);

    public BateriaGiganteBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(FORMADO, false).setValue(CARGA, 0));
    }

    @Override
    protected com.mojang.serialization.MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, FORMADO, CARGA);
    }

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
            withBlockEntityDo(level, pos, BateriaGiganteBlockEntity::deshacer);
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    public Class<BateriaGiganteBlockEntity> getBlockEntityClass() {
        return BateriaGiganteBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends BateriaGiganteBlockEntity> getBlockEntityType() {
        return VoltajeBlockEntityTypes.BATERIA_GIGANTE.get();
    }
}
