package com.voltaje.defensa.nucleo;

import java.util.function.Supplier;

import com.voltaje.defensa.BloqueDefensa;
import com.voltaje.defensa.DefensaItems;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** El núcleo de la base. Un pulso de redstone también empieza una oleada. */
public class NucleoBlock extends BloqueDefensa<NucleoBlockEntity> {

    public NucleoBlock(Properties properties, Supplier<BlockEntityType<? extends NucleoBlockEntity>> tipo) {
        super(properties, NucleoBlockEntity.class, tipo, Block.box(1, 0, 1, 15, 16, 15));
    }

    /** Con una placa de refuerzo en la mano, se la pone. */
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
            InteractionHand hand, BlockHitResult hit) {
        if (stack.is(DefensaItems.BANDERA_PIRATA.get())) {
            if (level.getBlockEntity(pos) instanceof NucleoBlockEntity n && !level.isClientSide && n.izarBandera(player))
                stack.consume(1, player);
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        if (!stack.is(DefensaItems.PLACA_NUCLEO.get()))
            return super.useItemOn(stack, state, level, pos, player, hand, hit);
        if (level.getBlockEntity(pos) instanceof NucleoBlockEntity n && !level.isClientSide && n.ponerPlaca(player))
            stack.consume(1, player);
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block vecino, BlockPos de, boolean movido) {
        super.neighborChanged(state, level, pos, vecino, de, movido);
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof NucleoBlockEntity n)
            n.redstone(level.hasNeighborSignal(pos));
    }
}
