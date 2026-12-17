package com.voltaje.ascensor;

import com.simibubi.create.api.behaviour.interaction.MovingInteractionBehaviour;
import com.simibubi.create.content.contraptions.AbstractContraptionEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;

/** La botonera mientras el ascensor está en marcha: cambia el piso al que va. */
public class BotoneraMovimiento extends MovingInteractionBehaviour {

    @Override
    public boolean handlePlayerInteraction(Player player, InteractionHand activeHand, BlockPos localPos,
            AbstractContraptionEntity contraptionEntity) {
        if (player.level().isClientSide || !(contraptionEntity instanceof AscensorContraptionEntity a))
            return true;
        player.level().playSound(null, player.blockPosition(), SoundEvents.STONE_BUTTON_CLICK_ON, SoundSource.BLOCKS, 0.5f, 1.4f);
        a.botonera(player, !player.isShiftKeyDown());
        return true;
    }
}
