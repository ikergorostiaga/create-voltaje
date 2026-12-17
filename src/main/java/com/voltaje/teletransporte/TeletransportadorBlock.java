package com.voltaje.teletransporte;

import java.util.function.Supplier;

import com.voltaje.granja.MaquinaGranjaBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** Clic derecho: viajar. Agachado + clic derecho: cambiar de canal. */
public class TeletransportadorBlock extends MaquinaGranjaBlock<TeletransportadorBlockEntity> {

    public TeletransportadorBlock(Properties properties, Supplier<BlockEntityType<? extends TeletransportadorBlockEntity>> tipo) {
        super(properties, TeletransportadorBlockEntity.class, tipo, null);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
            BlockHitResult hit) {
        if (!level.isClientSide && player instanceof ServerPlayer sp && level.getBlockEntity(pos) instanceof TeletransportadorBlockEntity t) {
            if (player.isShiftKeyDown())
                t.siguienteCanal(sp);
            else
                t.viajar(sp);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof TeletransportadorBlockEntity t)
            t.quitar();
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
