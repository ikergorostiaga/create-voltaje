package com.voltaje.defensa.puente;

import java.util.function.Supplier;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Puente levadizo: se pone como un suelo (un rectángulo de hasta 5 de ancho y 8 de largo) y todo junto es un solo puente que
 * gira hacia arriba sobre su primera fila. Se levanta con clic derecho, con redstone o con el botón del pánico.
 */
public class PuenteBlock extends Block implements IBE<PuenteBlockEntity>, IWrenchable {

    /** Hacia dónde se extiende: la bisagra queda en el otro lado, donde estaba el que lo puso. */
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    /** Si está levantado o moviéndose: entonces lo dibuja el puente entero. */
    public static final BooleanProperty ALZADO = BooleanProperty.create("alzado");
    /** Por qué lados sigue el puente: 1 hacia atrás (la bisagra), 2 hacia delante, 4 a la izquierda y 8 a la derecha. */
    public static final IntegerProperty PIEZA = IntegerProperty.create("pieza", 0, 15);

    private static final VoxelShape SUELO = Block.box(0, 10, 0, 16, 16, 16);
    /** La hoja levantada, pegada al lado de atrás. */
    private static final VoxelShape[] BISAGRA = { Block.box(0, 10, 0, 16, 16, 6), Block.box(10, 10, 0, 16, 16, 16), Block.box(0, 10, 10, 16, 16, 16), Block.box(0, 10, 0, 6, 16, 16) };

    private final Supplier<BlockEntityType<? extends PuenteBlockEntity>> tipo;

    public PuenteBlock(Properties p, Supplier<BlockEntityType<? extends PuenteBlockEntity>> tipo) {
        super(p);
        this.tipo = tipo;
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(ALZADO, false).setValue(PIEZA, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, ALZADO, PIEZA);
    }

    boolean mismo(BlockState st, BlockState otro) {
        return otro.is(this) && otro.getValue(FACING) == st.getValue(FACING);
    }

    private BlockState conLados(BlockState st, BlockGetter level, BlockPos pos) {
        Direction d = st.getValue(FACING);
        int p = 0;
        if (mismo(st, level.getBlockState(pos.relative(d.getOpposite()))))
            p |= 1;
        if (mismo(st, level.getBlockState(pos.relative(d))))
            p |= 2;
        if (mismo(st, level.getBlockState(pos.relative(d.getCounterClockWise()))))
            p |= 4;
        if (mismo(st, level.getBlockState(pos.relative(d.getClockWise()))))
            p |= 8;
        return st.setValue(PIEZA, p);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        // pegado a otro trozo de puente, sigue su misma dirección
        BlockState junto = ctx.getLevel().getBlockState(ctx.getClickedPos().relative(ctx.getClickedFace().getOpposite()));
        Direction d = junto.is(this) ? junto.getValue(FACING) : ctx.getHorizontalDirection();
        return conLados(defaultBlockState().setValue(FACING, d), ctx.getLevel(), ctx.getClickedPos());
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction lado, BlockState vecino, LevelAccessor level, BlockPos pos, BlockPos posVecino) {
        return conLados(state, level, pos);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return SUELO;
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        if (!state.getValue(ALZADO))
            return SUELO;
        // levantado solo queda el canto de la hoja, en la fila de la bisagra
        return (state.getValue(PIEZA) & 1) != 0 ? Shapes.empty() : BISAGRA[state.getValue(FACING).get2DDataValue()];
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return state.getValue(ALZADO) ? RenderShape.INVISIBLE : RenderShape.MODEL;
    }

    @Override
    protected boolean skipRendering(BlockState state, BlockState otro, Direction lado) {
        return mismo(state, otro) && !otro.getValue(ALZADO) && lado.getAxis().isHorizontal() || super.skipRendering(state, otro, lado);
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation r) {
        return state.setValue(FACING, r.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror m) {
        return state.rotate(m.getRotation(state.getValue(FACING)));
    }

    // ------------------------------------------------------------------ subir y bajar

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        // con más trozos en la mano, los pone; con cualquier otra cosa, lo mueve
        return stack.is(asItem()) ? ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide) {
            PuenteBlockEntity m = maestro(level, pos);
            if (m != null)
                m.usar(player);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** El de la esquina de la bisagra, a la izquierda: el que manda en todo el puente. */
    @Nullable
    static PuenteBlockEntity maestro(Level level, BlockPos pos) {
        BlockState st = level.getBlockState(pos);
        if (!(st.getBlock() instanceof PuenteBlock b))
            return null;
        Direction atras = st.getValue(FACING).getOpposite(), izq = st.getValue(FACING).getCounterClockWise();
        BlockPos p = pos;
        for (int i = 0; i < PuenteBlockEntity.LARGO && b.mismo(st, level.getBlockState(p.relative(atras))); i++)
            p = p.relative(atras);
        for (int i = 0; i < PuenteBlockEntity.ANCHO && b.mismo(st, level.getBlockState(p.relative(izq))); i++)
            p = p.relative(izq);
        return level.getBlockEntity(p) instanceof PuenteBlockEntity m ? m : null;
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos desde, boolean movido) {
        super.neighborChanged(state, level, pos, block, desde, movido);
        if (level.isClientSide || block == this || block instanceof HojaPuenteBlock)
            return;
        PuenteBlockEntity m = maestro(level, pos);
        if (m != null)
            m.mirarRedstone();
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        super.onRemove(state, level, pos, newState, movedByPiston);
        // si rompen un trozo con el puente levantado, los demás vuelven a su sitio
        if (!state.is(newState.getBlock()) && !level.isClientSide && state.getValue(ALZADO)) {
            quitarHojas(level, pos);
            for (Direction d : Direction.Plane.HORIZONTAL)
                bajarDeGolpe(level, pos.relative(d), state);
        }
    }

    private void bajarDeGolpe(Level level, BlockPos pos, BlockState como) {
        BlockState st = level.getBlockState(pos);
        if (!mismo(como, st) || !st.getValue(ALZADO))
            return;
        quitarHojas(level, pos);
        level.setBlock(pos, st.setValue(ALZADO, false), Block.UPDATE_ALL);
        if (level.getBlockEntity(pos) instanceof PuenteBlockEntity p)
            p.reiniciar();
        for (Direction d : Direction.Plane.HORIZONTAL)
            bajarDeGolpe(level, pos.relative(d), como);
    }

    static void quitarHojas(Level level, BlockPos pos) {
        for (int y = 1; y < PuenteBlockEntity.LARGO; y++)
            if (level.getBlockState(pos.above(y)).getBlock() instanceof HojaPuenteBlock)
                level.removeBlock(pos.above(y), false);
            else
                break;
    }

    @Override
    public Class<PuenteBlockEntity> getBlockEntityClass() {
        return PuenteBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends PuenteBlockEntity> getBlockEntityType() {
        return tipo.get();
    }
}
