package com.voltaje.recreativa;

import java.util.function.Supplier;

import org.jetbrains.annotations.Nullable;

import com.voltaje.mueble.BloqueDosAltos;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** La máquina recreativa: un mueble de dos bloques de alto con su pantalla, su palanca y sus botones. */
public class RecreativaBlock extends BloqueDosAltos<RecreativaBlockEntity> {

    public RecreativaBlock(Properties properties, Supplier<BlockEntityType<? extends RecreativaBlockEntity>> tipo) {
        super(properties, RecreativaBlockEntity.class, tipo);
    }

    /** La máquina de la que es esta mitad. */
    @Nullable
    public static RecreativaBlockEntity maquina(BlockGetter level, BlockPos pos, BlockState state) {
        return level.getBlockEntity(abajo(state, pos)) instanceof RecreativaBlockEntity r ? r : null;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        RecreativaBlockEntity r = maquina(level, pos, state);
        if (r != null && !level.isClientSide)
            r.usar(player, player.isShiftKeyDown());
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** Al batir un récord da una señal de redstone un momento. */
    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction dir) {
        RecreativaBlockEntity r = maquina(level, pos, state);
        return r != null && r.celebrando() ? 15 : 0;
    }
}
