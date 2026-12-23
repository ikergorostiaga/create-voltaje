package com.voltaje.defensa.barrera;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Puerta blindada: se abre con la mano o con redstone y no hay explosión que la tire. Para el juego es "de hierro" (no se
 * abre con la mano): así los zombis ni la abren ni la rompen. El clic lo hacemos aquí.
 */
public class PuertaBlindadaBlock extends DoorBlock {

    public static final BlockSetType TIPO = BlockSetType.register(new BlockSetType("voltaje_defensa:blindada", false, false, false,
            BlockSetType.PressurePlateSensitivity.EVERYTHING, SoundType.NETHERITE_BLOCK,
            SoundEvents.IRON_DOOR_CLOSE, SoundEvents.IRON_DOOR_OPEN, SoundEvents.IRON_TRAPDOOR_CLOSE, SoundEvents.IRON_TRAPDOOR_OPEN,
            SoundEvents.METAL_PRESSURE_PLATE_CLICK_OFF, SoundEvents.METAL_PRESSURE_PLATE_CLICK_ON,
            SoundEvents.STONE_BUTTON_CLICK_OFF, SoundEvents.STONE_BUTTON_CLICK_ON));

    public PuertaBlindadaBlock(Properties properties) {
        super(TIPO, properties);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        BlockState nuevo = state.cycle(OPEN);
        level.setBlock(pos, nuevo, Block.UPDATE_CLIENTS | Block.UPDATE_IMMEDIATE);
        boolean abierta = nuevo.getValue(OPEN);
        level.playSound(player, pos, abierta ? TIPO.doorOpen() : TIPO.doorClose(), SoundSource.BLOCKS, 1f,
                level.random.nextFloat() * 0.1f + 0.9f);
        level.gameEvent(player, abierta ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, pos);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
