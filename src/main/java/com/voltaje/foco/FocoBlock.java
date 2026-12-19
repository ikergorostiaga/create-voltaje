package com.voltaje.foco;

import java.util.function.Supplier;

import com.voltaje.generador.BloqueConBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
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
 * Foco: un proyector que lanza un haz de luz hacia donde apunta (hacia fuera de la cara donde lo pones; con la llave
 * se gira) e ilumina donde acaba el haz. Con un tinte cambia el color de la luz. Con redstone se apaga.
 */
public class FocoBlock extends BloqueConBE<FocoBlockEntity> {

    public static final DirectionProperty FACING = BlockStateProperties.FACING;
    private static final VoxelShape[] FORMAS = {
            Block.box(3, 4, 3, 13, 16, 13), Block.box(3, 0, 3, 13, 12, 13),
            Block.box(3, 3, 4, 13, 13, 16), Block.box(3, 3, 0, 13, 13, 12),
            Block.box(4, 3, 3, 16, 13, 13), Block.box(0, 3, 3, 12, 13, 13) };

    public FocoBlock(Properties properties, Supplier<BlockEntityType<? extends FocoBlockEntity>> tipo) {
        super(properties, FocoBlockEntity.class, tipo, null);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.UP));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return defaultBlockState().setValue(FACING, ctx.getClickedFace());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return FORMAS[state.getValue(FACING).get3DDataValue()];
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
            if (!level.isClientSide && level.getBlockEntity(pos) instanceof FocoBlockEntity be) {
                be.setColor(dye.getDyeColor().getTextureDiffuseColor());
                level.playSound(null, pos, SoundEvents.DYE_USE, SoundSource.BLOCKS, 1f, 1f);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState nuevo, boolean moved) {
        if (!state.is(nuevo.getBlock()) && level.getBlockEntity(pos) instanceof FocoBlockEntity be)
            be.quitarLuces();
        super.onRemove(state, level, pos, nuevo, moved);
    }
}
