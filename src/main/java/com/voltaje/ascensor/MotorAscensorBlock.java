package com.voltaje.ascensor;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;
import com.voltaje.VoltajeBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Motor del ascensor: va pegado delante del raíl (FACING apunta al raíl). La cabina se pega a él con
 * pegamento de Create y viaja con él arriba y abajo.
 */
public class MotorAscensorBlock extends HorizontalDirectionalBlock implements IBE<MotorAscensorBlockEntity>, IWrenchable {

    public static final com.mojang.serialization.MapCodec<MotorAscensorBlock> CODEC = simpleCodec(MotorAscensorBlock::new);

    public MotorAscensorBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected com.mojang.serialization.MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        // Si lo pones en la cara de un raíl, mira al raíl
        BlockPos contra = ctx.getClickedPos().relative(ctx.getClickedFace().getOpposite());
        if (ctx.getClickedFace().getAxis().isHorizontal() && Pisos.esRail(ctx.getLevel(), contra))
            return defaultBlockState().setValue(FACING, ctx.getClickedFace().getOpposite());
        for (Direction d : Direction.Plane.HORIZONTAL) {
            BlockState st = ctx.getLevel().getBlockState(ctx.getClickedPos().relative(d));
            if (st.getBlock() instanceof RailAscensorBlock && st.getValue(RailAscensorBlock.FACING) == d.getOpposite())
                return defaultBlockState().setValue(FACING, d);
        }
        return defaultBlockState().setValue(FACING, ctx.getHorizontalDirection());
    }

    /** Con algo en la mano se coloca o se usa el objeto (para poder poner bloques, botones o cables pegados). */
    @Override
    protected net.minecraft.world.ItemInteractionResult useItemOn(net.minecraft.world.item.ItemStack stack, BlockState state,
            Level level, BlockPos pos, Player player, net.minecraft.world.InteractionHand hand, BlockHitResult hit) {
        return stack.isEmpty() ? net.minecraft.world.ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION
                : net.minecraft.world.ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
            BlockHitResult hit) {
        if (!level.isClientSide)
            withBlockEntityDo(level, pos, be -> player.displayClientMessage(Component.literal(be.resumen()), true));
        return InteractionResult.SUCCESS;
    }

    @Override
    public Class<MotorAscensorBlockEntity> getBlockEntityClass() {
        return MotorAscensorBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends MotorAscensorBlockEntity> getBlockEntityType() {
        return VoltajeBlockEntityTypes.MOTOR_ASCENSOR.get();
    }
}
