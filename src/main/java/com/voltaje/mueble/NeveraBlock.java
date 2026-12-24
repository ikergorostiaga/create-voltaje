package com.voltaje.mueble;

import java.util.function.Supplier;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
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

/** Nevera de dos bloques de alto. */
public class NeveraBlock extends BloqueDosAltos<NeveraBlockEntity> {

    public NeveraBlock(Properties properties, Supplier<BlockEntityType<? extends NeveraBlockEntity>> tipo) {
        super(properties, NeveraBlockEntity.class, tipo);
    }

    /** La nevera de la que es esta mitad. */
    @Nullable
    public static NeveraBlockEntity nevera(BlockGetter level, BlockPos pos, BlockState state) {
        return level.getBlockEntity(abajo(state, pos)) instanceof NeveraBlockEntity n ? n : null;
    }

    @Override
    protected void alQuitar(NeveraBlockEntity n) {
        n.soltar();
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide && level.getBlockEntity(abajo(state, pos)) instanceof NeveraBlockEntity n)
            n.usar(player, player.isShiftKeyDown());
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(abajo(state, pos)) instanceof NeveraBlockEntity n ? net.neoforged.neoforge.items.ItemHandlerHelper.calcRedstoneFromInventory(n.items()) : 0;
    }
}
