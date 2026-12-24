package com.voltaje.espacio.orbita;

import com.simibubi.create.content.equipment.wrench.IWrenchable;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import com.mojang.serialization.MapCodec;

/** Puerto de acoplamiento: va en mitad de una pared, mirando hacia fuera. Ahí se despliegan los módulos de la estación. */
public class PuertoBlock extends HorizontalDirectionalBlock implements IWrenchable {

    public static final MapCodec<PuertoBlock> CODEC = simpleCodec(PuertoBlock::new);

    public PuertoBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<PuertoBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder) {
        builder.add(FACING);
    }

    /** Mira hacia quien lo pone desde fuera; agachado, al revés, para ponerlo desde dentro. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        boolean dentro = ctx.getPlayer() != null && ctx.getPlayer().isShiftKeyDown();
        return defaultBlockState().setValue(FACING, dentro ? ctx.getHorizontalDirection() : ctx.getHorizontalDirection().getOpposite());
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack s, BlockState state, Level level, BlockPos pos, Player p, InteractionHand mano, BlockHitResult hit) {
        if (!(s.getItem() instanceof ModuloItem m))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        return m.desplegar(s, level, pos, state.getValue(FACING), p) ? ItemInteractionResult.sidedSuccess(level.isClientSide) : ItemInteractionResult.CONSUME;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player p, BlockHitResult hit) {
        if (!level.isClientSide)
            p.displayClientMessage(Component.literal("Clic derecho aquí con un módulo de la estación para desplegarlo hacia fuera").withStyle(ChatFormatting.GOLD), true);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
