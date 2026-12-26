package com.voltaje.central;

import com.mojang.serialization.MapCodec;
import com.voltaje.VoltajeBlockEntityTypes;
import com.voltaje.VoltajeItems;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** La consola del reactor 3: guarda el diario de turno y tiene el botón que despierta a Argos. */
public class ConsolaCentralBlock extends HorizontalDirectionalBlock implements EntityBlock {

    public static final MapCodec<ConsolaCentralBlock> CODEC = simpleCodec(ConsolaCentralBlock::new);
    private static final VoxelShape FORMA = box(0, 0, 0, 16, 15, 16);

    public ConsolaCentralBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return FORMA;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    /** Con un Núcleo de Argos en la mano, la consola vuelve a montar a Argos para otra pelea. */
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!stack.is(VoltajeItems.NUCLEO_ARGOS.get()))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (level instanceof ServerLevel s && s.getBlockEntity(pos) instanceof ConsolaCentralBlockEntity c) {
            String fallo = c.montar(s, state.getValue(FACING).getOpposite());
            if (fallo == null)
                stack.consume(1, player);
            player.displayClientMessage(fallo == null ? Component.literal("ARGOS montado. Se enciende desde la pantalla").withStyle(ChatFormatting.GREEN) : Component.literal(fallo).withStyle(ChatFormatting.RED), true);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player instanceof ServerPlayer sp && level.getBlockEntity(pos) instanceof ConsolaCentralBlockEntity c)
            c.abrir(sp);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return VoltajeBlockEntityTypes.CONSOLA_CENTRAL.get().create(pos, state);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation r) {
        return state.setValue(FACING, r.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror m) {
        return state.rotate(m.getRotation(state.getValue(FACING)));
    }
}
