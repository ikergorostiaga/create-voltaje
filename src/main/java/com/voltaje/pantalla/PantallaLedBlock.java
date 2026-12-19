package com.voltaje.pantalla;

import java.util.function.Supplier;

import com.voltaje.generador.BloqueConBE;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Pantalla LED: una placa fina que se pone en la pared. Varias pantallas juntas (mirando al mismo lado) forman una
 * pantalla grande. Clic derecho para escribir el texto, elegir el color y si se desliza; con un tinte cambia el color.
 */
public class PantallaLedBlock extends BloqueConBE<PantallaLedBlockEntity> {

    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    private static final VoxelShape N = Block.box(0, 0, 14, 16, 16, 16), S = Block.box(0, 0, 0, 16, 16, 2),
            E = Block.box(0, 0, 0, 2, 16, 16), W = Block.box(14, 0, 0, 16, 16, 16);

    public PantallaLedBlock(Properties properties, Supplier<BlockEntityType<? extends PantallaLedBlockEntity>> tipo) {
        super(properties, PantallaLedBlockEntity.class, tipo, null);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        Direction cara = ctx.getClickedFace();
        Direction f = cara.getAxis().isHorizontal() ? cara : ctx.getHorizontalDirection().getOpposite();
        return defaultBlockState().setValue(FACING, f);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(FACING)) {
            case SOUTH -> S;
            case EAST -> E;
            case WEST -> W;
            default -> N;
        };
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rot) {
        return state.setValue(FACING, rot.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
            InteractionHand hand, BlockHitResult hit) {
        if (stack.getItem() instanceof DyeItem dye) {
            if (!level.isClientSide && level.getBlockEntity(pos) instanceof PantallaLedBlockEntity be) {
                int color = dye.getDyeColor().getTextColor();
                for (BlockPos p : PantallaLedBlockEntity.grupo(level, pos))
                    if (level.getBlockEntity(p) instanceof PantallaLedBlockEntity o)
                        o.aplicar(be.getTexto(), color, be.getVelocidad());
                level.playSound(null, pos, SoundEvents.DYE_USE, SoundSource.BLOCKS, 1f, 1f);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide)
            com.voltaje.client.PantallaLedScreen.abrir(pos);
        else
            player.displayClientMessage(Component.literal("Pantalla de " + PantallaLedBlockEntity.grupo(level, pos).size() + " bloques")
                    .withStyle(ChatFormatting.GRAY), true);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
