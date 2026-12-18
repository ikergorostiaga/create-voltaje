package com.voltaje.seguridad;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.foundation.block.IBE;
import com.voltaje.VoltajeBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;

/** Caja fuerte: solo su dueño puede romperla, y las explosiones no le hacen nada. */
public class CajaFuerteBlock extends HorizontalDirectionalBlock implements IBE<CajaFuerteBlockEntity> {

    public static final MapCodec<CajaFuerteBlock> CODEC = simpleCodec(CajaFuerteBlock::new);

    public CajaFuerteBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (placer instanceof Player p && level.getBlockEntity(pos) instanceof CajaFuerteBlockEntity be) {
            be.datos().poner(p);
            be.cambiado();
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide && player instanceof ServerPlayer sp && level.getBlockEntity(pos) instanceof CajaFuerteBlockEntity be)
            be.usar(sp);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
        if (level.getBlockEntity(pos) instanceof CajaFuerteBlockEntity be && !be.datos().esDueno(player) && !player.isCreative())
            return 0f;
        return super.getDestroyProgress(state, player, level, pos);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()))
            withBlockEntityDo(level, pos, CajaFuerteBlockEntity::soltar);
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    public Class<CajaFuerteBlockEntity> getBlockEntityClass() {
        return CajaFuerteBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends CajaFuerteBlockEntity> getBlockEntityType() {
        return VoltajeBlockEntityTypes.CAJA_FUERTE.get();
    }
}
