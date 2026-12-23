package com.voltaje.defensa.bunker;

import com.voltaje.defensa.barrera.PuertaBlindadaBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;

/** Trampilla blindada: como la puerta, se abre con la mano o con redstone y aguanta cualquier explosión. */
public class TrampillaBlindadaBlock extends TrapDoorBlock {

    public TrampillaBlindadaBlock(Properties p) {
        super(PuertaBlindadaBlock.TIPO, p);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        BlockState nuevo = state.cycle(OPEN);
        level.setBlock(pos, nuevo, Block.UPDATE_CLIENTS);
        if (nuevo.getValue(WATERLOGGED))
            level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        boolean abierta = nuevo.getValue(OPEN);
        level.playSound(player, pos, abierta ? PuertaBlindadaBlock.TIPO.trapdoorOpen() : PuertaBlindadaBlock.TIPO.trapdoorClose(),
                SoundSource.BLOCKS, 1f, level.random.nextFloat() * 0.1f + 0.9f);
        level.gameEvent(player, abierta ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, pos);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
