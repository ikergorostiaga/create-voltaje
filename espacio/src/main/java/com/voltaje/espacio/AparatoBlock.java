package com.voltaje.espacio;

import java.util.function.Supplier;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.AllItems;
import com.voltaje.generador.BloqueConBE;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Una máquina del espacio: con la mano vacía se abre su pantalla, y con un objeto que le sirva se lo queda. */
public class AparatoBlock<T extends BlockEntity> extends BloqueConBE<T> {

    /** Lo que sabe hacer una máquina de estas. */
    public interface Aparato {
        /** El jugador le da con algo en la mano. Dice si lo ha usado. */
        boolean darle(Player p, InteractionHand mano, ItemStack stack);

        /** Lo que suelta al romperla. */
        void alRomper();
    }

    public AparatoBlock(Properties properties, Class<T> clase, Supplier<BlockEntityType<? extends T>> tipo, @Nullable VoxelShape forma) {
        super(properties, clase, tipo, forma);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.isEmpty() || !(level.getBlockEntity(pos) instanceof Aparato a))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (AllItems.WRENCH.isIn(stack))
            return super.useItemOn(stack, state, level, pos, player, hand, hit);
        if (a.darle(player, hand, stack))
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide && level.getBlockEntity(pos) instanceof Aparato)
            com.voltaje.espacio.client.AparatoScreen.abrir(pos);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof Aparato a)
            a.alRomper();
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
