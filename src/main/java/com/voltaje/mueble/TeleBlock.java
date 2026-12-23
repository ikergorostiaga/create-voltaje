package com.voltaje.mueble;

import java.util.function.Supplier;

import com.voltaje.generador.BloqueConBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Tele de pared. Las que se tocan mirando al mismo lado son una sola pantalla, con un único marco. */
public class TeleBlock extends BloqueConBE<TeleBlockEntity> {

    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    /** Si la pantalla sigue por ese lado, visto de frente. */
    public static final BooleanProperty ARRIBA = BooleanProperty.create("arriba"), ABAJO = BooleanProperty.create("abajo"),
            IZQUIERDA = BooleanProperty.create("izquierda"), DERECHA = BooleanProperty.create("derecha");
    private static final VoxelShape N = Block.box(0, 0, 13, 16, 16, 16), S = Block.box(0, 0, 0, 16, 16, 3), E = Block.box(0, 0, 0, 3, 16, 16), W = Block.box(13, 0, 0, 16, 16, 16);

    public TeleBlock(Properties properties, Supplier<BlockEntityType<? extends TeleBlockEntity>> tipo) {
        super(properties, TeleBlockEntity.class, tipo, null);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(ARRIBA, false).setValue(ABAJO, false).setValue(IZQUIERDA, false).setValue(DERECHA, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(FACING, ARRIBA, ABAJO, IZQUIERDA, DERECHA);
    }

    /** Hacia dónde está "la derecha" para quien la mira de frente. */
    public static Direction derecha(Direction facing) {
        return facing.getCounterClockWise();
    }

    static BooleanProperty lado(Direction facing, Direction d) {
        return d == Direction.UP ? ARRIBA : d == Direction.DOWN ? ABAJO : d == derecha(facing) ? DERECHA : d == derecha(facing).getOpposite() ? IZQUIERDA : null;
    }

    private boolean misma(BlockState otra, Direction facing) {
        return otra.is(this) && otra.getValue(FACING) == facing;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        Direction cara = ctx.getClickedFace();
        // si se pone contra el borde de otra tele, sigue mirando a donde ella
        BlockState junto = ctx.getLevel().getBlockState(ctx.getClickedPos().relative(cara.getOpposite()));
        Direction f = junto.is(this) && lado(junto.getValue(FACING), cara) != null ? junto.getValue(FACING) : cara.getAxis().isHorizontal() ? cara : ctx.getHorizontalDirection().getOpposite();
        BlockState st = defaultBlockState().setValue(FACING, f);
        for (Direction d : Direction.values())
            if (lado(f, d) != null)
                st = st.setValue(lado(f, d), misma(ctx.getLevel().getBlockState(ctx.getClickedPos().relative(d)), f));
        return st;
    }

    @Override
    protected BlockState updateShape(BlockState st, Direction d, BlockState vecino, LevelAccessor level, BlockPos pos, BlockPos vecinoPos) {
        BooleanProperty p = lado(st.getValue(FACING), d);
        return p == null ? st : st.setValue(p, misma(vecino, st.getValue(FACING)));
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
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        return stack.getItem() instanceof BlockItem || com.voltaje.gui.AbrirGui.esLlave(stack) ? super.useItemOn(stack, state, level, pos, player, hand, hit)
                : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block otro, BlockPos otroPos, boolean moved) {
        super.neighborChanged(state, level, pos, otro, otroPos, moved);
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof TeleBlockEntity t)
            t.mirarRedstone();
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
