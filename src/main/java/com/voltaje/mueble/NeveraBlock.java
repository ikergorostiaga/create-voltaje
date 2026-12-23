package com.voltaje.mueble;

import java.util.function.Supplier;

import com.voltaje.generador.BloqueConBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Nevera de dos bloques de alto. Lo guarda todo la mitad de abajo. */
public class NeveraBlock extends BloqueConBE<NeveraBlockEntity> {

    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final EnumProperty<DoubleBlockHalf> HALF = BlockStateProperties.DOUBLE_BLOCK_HALF;
    private static final VoxelShape N = Block.box(0, 0, 2, 16, 16, 16), S = Block.box(0, 0, 0, 16, 16, 14), E = Block.box(0, 0, 0, 14, 16, 16), W = Block.box(2, 0, 0, 16, 16, 16);

    public NeveraBlock(Properties properties, Supplier<BlockEntityType<? extends NeveraBlockEntity>> tipo) {
        super(properties, NeveraBlockEntity.class, tipo, null);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(HALF, DoubleBlockHalf.LOWER));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(FACING, HALF);
    }

    static BlockPos abajo(BlockState state, BlockPos pos) {
        return state.getValue(HALF) == DoubleBlockHalf.LOWER ? pos : pos.below();
    }

    /** La nevera de la que es esta mitad. */
    @org.jetbrains.annotations.Nullable
    public static NeveraBlockEntity nevera(BlockGetter level, BlockPos pos, BlockState state) {
        return level.getBlockEntity(abajo(state, pos)) instanceof NeveraBlockEntity n ? n : null;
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
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        BlockPos p = ctx.getClickedPos();
        return p.getY() < ctx.getLevel().getMaxBuildHeight() - 1 && ctx.getLevel().getBlockState(p.above()).canBeReplaced(ctx)
                ? defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite())
                : null;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @org.jetbrains.annotations.Nullable LivingEntity quien, ItemStack stack) {
        super.setPlacedBy(level, pos, state, quien, stack);
        level.setBlock(pos.above(), state.setValue(HALF, DoubleBlockHalf.UPPER), Block.UPDATE_ALL);
    }

    @Override
    protected BlockState updateShape(BlockState st, Direction d, BlockState vecino, LevelAccessor level, BlockPos pos, BlockPos vecinoPos) {
        boolean abajo = st.getValue(HALF) == DoubleBlockHalf.LOWER;
        if (d == (abajo ? Direction.UP : Direction.DOWN))
            return vecino.is(this) && vecino.getValue(HALF) != st.getValue(HALF) ? st.setValue(ACTIVA, vecino.getValue(ACTIVA)) : Blocks.AIR.defaultBlockState();
        return super.updateShape(st, d, vecino, level, pos, vecinoPos);
    }

    /** En creativo, romper la de arriba no suelta la de abajo. */
    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide && player.isCreative() && state.getValue(HALF) == DoubleBlockHalf.UPPER) {
            BlockPos p = pos.below();
            BlockState st = level.getBlockState(p);
            if (st.is(this)) {
                if (level.getBlockEntity(p) instanceof NeveraBlockEntity n)
                    n.soltar();
                level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS);
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState nuevo, boolean moved) {
        if (!state.is(nuevo.getBlock()) && level.getBlockEntity(pos) instanceof NeveraBlockEntity n)
            n.soltar();
        super.onRemove(state, level, pos, nuevo, moved);
    }

    @Override
    @org.jetbrains.annotations.Nullable
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return state.getValue(HALF) == DoubleBlockHalf.LOWER ? super.newBlockEntity(pos, state) : null;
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

    @Override
    protected BlockState rotate(BlockState state, Rotation rot) {
        return state.setValue(FACING, rot.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }
}
