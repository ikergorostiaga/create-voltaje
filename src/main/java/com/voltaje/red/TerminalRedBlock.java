package com.voltaje.red;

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

/** Terminal de la red de almacenamiento: clic derecho abre su pantalla. */
public class TerminalRedBlock extends MaquinaGranjaBlock<TerminalRedBlockEntity> {

    public TerminalRedBlock(Properties properties, Supplier<BlockEntityType<? extends TerminalRedBlockEntity>> tipo) {
        super(properties, TerminalRedBlockEntity.class, tipo, null);
    }

    /** Con el mando inalámbrico en la mano, lo une a esta terminal. */
    @Override
    protected net.minecraft.world.ItemInteractionResult useItemOn(net.minecraft.world.item.ItemStack stack, BlockState state, Level level,
            BlockPos pos, Player player, net.minecraft.world.InteractionHand hand, BlockHitResult hit) {
        if (stack.getItem() instanceof MandoRedItem) {
            if (!level.isClientSide)
                MandoRedItem.vincular(stack, level, pos, player);
            return net.minecraft.world.ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide && player instanceof ServerPlayer sp && level.getBlockEntity(pos) instanceof TerminalRedBlockEntity t)
            RedMenu.abrir(sp, t, false);
        return InteractionResult.SUCCESS;
    }
}
