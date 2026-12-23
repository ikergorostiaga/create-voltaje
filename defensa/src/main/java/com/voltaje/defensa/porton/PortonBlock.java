package com.voltaje.defensa.porton;

import java.util.function.Supplier;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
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
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Portón blindado: se pone como un muro (un rectángulo de hasta 5x5) y todo junto es una sola puerta que sube y se guarda
 * detrás de la fila de arriba. Se abre con clic derecho o con redstone.
 */
public class PortonBlock extends Block implements IBE<PortonBlockEntity>, IWrenchable {

    /** Cerrado se ve el bloque; mientras se mueve lo dibuja el portón entero; abierto se puede pasar. */
    public enum Fase implements StringRepresentable {
        CERRADO, MUEVE, ABIERTO;

        @Override
        public String getSerializedName() {
            return name().toLowerCase(java.util.Locale.ROOT);
        }
    }

    public static final EnumProperty<Direction.Axis> EJE = BlockStateProperties.HORIZONTAL_AXIS;
    public static final EnumProperty<Fase> FASE = EnumProperty.create("fase", Fase.class);
    /** Por qué lados sigue el portón: 1 hacia el oeste o el norte, 2 hacia el este o el sur, 4 abajo y 8 arriba. */
    public static final IntegerProperty PIEZA = IntegerProperty.create("pieza", 0, 15);

    private static final VoxelShape FORMA_X = Block.box(0, 0, 4, 16, 16, 12), FORMA_Z = Block.box(4, 0, 0, 12, 16, 16);

    private final Supplier<BlockEntityType<? extends PortonBlockEntity>> tipo;

    public PortonBlock(Properties properties, Supplier<BlockEntityType<? extends PortonBlockEntity>> tipo) {
        super(properties);
        this.tipo = tipo;
        registerDefaultState(defaultBlockState().setValue(EJE, Direction.Axis.X).setValue(FASE, Fase.CERRADO).setValue(PIEZA, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(EJE, FASE, PIEZA);
    }

    // ------------------------------------------------------------------ la forma

    /** Hacia dónde se extiende: al este si va de oeste a este, al sur si va de norte a sur. */
    static Direction ancho(BlockState st) {
        return st.getValue(EJE) == Direction.Axis.X ? Direction.EAST : Direction.SOUTH;
    }

    boolean mismo(BlockState st, BlockState otro) {
        return otro.is(this) && otro.getValue(EJE) == st.getValue(EJE);
    }

    private BlockState conLados(BlockState st, BlockGetter level, BlockPos pos) {
        Direction a = ancho(st);
        int p = 0;
        if (mismo(st, level.getBlockState(pos.relative(a.getOpposite()))))
            p |= 1;
        if (mismo(st, level.getBlockState(pos.relative(a))))
            p |= 2;
        if (mismo(st, level.getBlockState(pos.below())))
            p |= 4;
        if (mismo(st, level.getBlockState(pos.above())))
            p |= 8;
        return st.setValue(PIEZA, p);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        BlockState st = defaultBlockState();
        // si se pone pegado a otro portón, sigue su misma línea
        BlockState junto = ctx.getLevel().getBlockState(ctx.getClickedPos().relative(ctx.getClickedFace().getOpposite()));
        Direction.Axis eje = junto.is(this) ? junto.getValue(EJE) : ctx.getHorizontalDirection().getClockWise().getAxis();
        return conLados(st.setValue(EJE, eje), ctx.getLevel(), ctx.getClickedPos());
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction lado, BlockState vecino, LevelAccessor level, BlockPos pos, BlockPos posVecino) {
        return conLados(state, level, pos);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(EJE) == Direction.Axis.X ? FORMA_X : FORMA_Z;
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(FASE) == Fase.ABIERTO ? Shapes.empty() : getShape(state, level, pos, context);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return state.getValue(FASE) == Fase.CERRADO ? RenderShape.MODEL : RenderShape.INVISIBLE;
    }

    @Override
    protected boolean skipRendering(BlockState state, BlockState otro, Direction lado) {
        return mismo(state, otro) && otro.getValue(FASE) == Fase.CERRADO && lado.getAxis() != perpendicular(state)
                || super.skipRendering(state, otro, lado);
    }

    private static Direction.Axis perpendicular(BlockState st) {
        return st.getValue(EJE) == Direction.Axis.X ? Direction.Axis.Z : Direction.Axis.X;
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return state.getValue(FASE) == Fase.ABIERTO;
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation r) {
        return r == Rotation.CLOCKWISE_90 || r == Rotation.COUNTERCLOCKWISE_90
                ? state.setValue(EJE, perpendicular(state)) : state;
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror m) {
        return state;
    }

    // ------------------------------------------------------------------ abrir y cerrar

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
            InteractionHand hand, BlockHitResult hit) {
        // con más portones en la mano, los pone; con cualquier otra cosa, lo abre
        return stack.is(asItem()) ? ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION
                : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide) {
            PortonBlockEntity m = maestro(level, pos);
            if (m != null)
                m.usar(player);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** El bloque de la esquina de abajo (al oeste o al norte): el que manda en todo el portón. */
    @Nullable
    static PortonBlockEntity maestro(Level level, BlockPos pos) {
        BlockState st = level.getBlockState(pos);
        if (!(st.getBlock() instanceof PortonBlock b))
            return null;
        BlockPos p = pos;
        for (int i = 0; i < PortonBlockEntity.MAXIMO && b.mismo(st, level.getBlockState(p.below())); i++)
            p = p.below();
        Direction atras = ancho(st).getOpposite();
        for (int i = 0; i < PortonBlockEntity.MAXIMO && b.mismo(st, level.getBlockState(p.relative(atras))); i++)
            p = p.relative(atras);
        return level.getBlockEntity(p) instanceof PortonBlockEntity m ? m : null;
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos desde, boolean movido) {
        super.neighborChanged(state, level, pos, block, desde, movido);
        if (level.isClientSide || block == this)
            return;
        PortonBlockEntity m = maestro(level, pos);
        if (m != null)
            m.mirarRedstone();
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        super.onRemove(state, level, pos, newState, movedByPiston);
        // si rompen un trozo con el portón abierto, los demás se cierran
        if (!state.is(newState.getBlock()) && !level.isClientSide)
            for (Direction d : Direction.values())
                cerrarDeGolpe(level, pos.relative(d), state);
    }

    private void cerrarDeGolpe(Level level, BlockPos pos, BlockState como) {
        BlockState st = level.getBlockState(pos);
        if (!mismo(como, st) || st.getValue(FASE) == Fase.CERRADO)
            return;
        level.setBlock(pos, st.setValue(FASE, Fase.CERRADO), Block.UPDATE_ALL);
        if (level.getBlockEntity(pos) instanceof PortonBlockEntity p)
            p.reiniciar();
        for (Direction d : Direction.values())
            cerrarDeGolpe(level, pos.relative(d), como);
    }

    @Override
    public Class<PortonBlockEntity> getBlockEntityClass() {
        return PortonBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends PortonBlockEntity> getBlockEntityType() {
        return tipo.get();
    }
}
