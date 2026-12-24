package com.voltaje.mueble;

import java.util.function.Supplier;

import com.voltaje.generador.BloqueConBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Un mueble de dos bloques de alto, como la nevera o la máquina recreativa. Lo lleva todo la mitad de abajo. */
public abstract class BloqueDosAltos<T extends BlockEntity> extends BloqueConBE<T> {

    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final EnumProperty<DoubleBlockHalf> HALF = BlockStateProperties.DOUBLE_BLOCK_HALF;
    /** El mueble, algo retirado por delante, según hacia dónde mira. */
    private static final VoxelShape N = Block.box(0, 0, 2, 16, 16, 16), S = Block.box(0, 0, 0, 16, 16, 14), E = Block.box(0, 0, 0, 14, 16, 16), W = Block.box(2, 0, 0, 16, 16, 16);

    protected BloqueDosAltos(Properties properties, Class<T> clase, Supplier<BlockEntityType<? extends T>> tipo) {
        super(properties, clase, tipo, null);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(HALF, DoubleBlockHalf.LOWER));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(FACING, HALF);
    }

    /** Antes de quitar el mueble: soltar lo que guarda, si guarda algo. */
    protected void alQuitar(T be) {
    }

    @org.jetbrains.annotations.Nullable
    private T mueble(Level level, BlockPos pos) {
        BlockEntity be = level.getBlockEntity(pos);
        return getBlockEntityClass().isInstance(be) ? getBlockEntityClass().cast(be) : null;
    }

    public static BlockPos abajo(BlockState state, BlockPos pos) {
        return state.getValue(HALF) == DoubleBlockHalf.LOWER ? pos : pos.below();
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
                T be = mueble(level, p);
                if (be != null)
                    alQuitar(be);
                level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS);
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState nuevo, boolean moved) {
        T be = state.is(nuevo.getBlock()) ? null : mueble(level, pos);
        if (be != null)
            alQuitar(be);
        super.onRemove(state, level, pos, nuevo, moved);
    }

    @Override
    @org.jetbrains.annotations.Nullable
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return state.getValue(HALF) == DoubleBlockHalf.LOWER ? super.newBlockEntity(pos, state) : null;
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
