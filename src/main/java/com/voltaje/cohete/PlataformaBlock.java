package com.voltaje.cohete;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;
import com.voltaje.VoltajeBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Centro de la plataforma de lanzamiento: rodeado de 8 bloques de Suelo de plataforma (un cuadrado de 3x3).
 * Clic derecho con un Cohete lo pone de pie, con un Satélite lo carga, y con la mano vacía empieza la cuenta atrás.
 */
public class PlataformaBlock extends Block implements IBE<PlataformaBlockEntity>, IWrenchable {

    public static final BooleanProperty FORMADO = BooleanProperty.create("formado");

    public PlataformaBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FORMADO, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FORMADO);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
            InteractionHand hand, BlockHitResult hit) {
        if (stack.isEmpty())
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide)
            withBlockEntityDo(level, pos, be -> be.usar(player, stack));
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide)
            withBlockEntityDo(level, pos, be -> be.usar(player, ItemStack.EMPTY));
        return InteractionResult.SUCCESS;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()))
            withBlockEntityDo(level, pos, PlataformaBlockEntity::deshacer);
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    public Class<PlataformaBlockEntity> getBlockEntityClass() {
        return PlataformaBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends PlataformaBlockEntity> getBlockEntityType() {
        return VoltajeBlockEntityTypes.PLATAFORMA.get();
    }
}
