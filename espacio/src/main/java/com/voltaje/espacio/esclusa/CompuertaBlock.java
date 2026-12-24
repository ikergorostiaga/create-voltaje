package com.voltaje.espacio.esclusa;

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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Compuerta de esclusa: se pone como un muro (un rectángulo de 2 a 5 de alto y hasta 5 de ancho) y todo junto es una puerta de dos
 * hojas que se abre sola al acercarse. Dos compuertas, una enfrente de la otra, hacen una esclusa: nunca se abren a la vez.
 */
public class CompuertaBlock extends Block implements IBE<CompuertaBlockEntity>, IWrenchable {

    public static final EnumProperty<Direction.Axis> EJE = BlockStateProperties.HORIZONTAL_AXIS;
    /** Abierta se puede pasar, también el aire. */
    public static final BooleanProperty ABIERTA = BlockStateProperties.OPEN;

    private static final VoxelShape FORMA_X = Block.box(0, 0, 4, 16, 16, 12), FORMA_Z = Block.box(4, 0, 0, 12, 16, 16);

    private final Supplier<BlockEntityType<? extends CompuertaBlockEntity>> tipo;

    public CompuertaBlock(Properties properties, Supplier<BlockEntityType<? extends CompuertaBlockEntity>> tipo) {
        super(properties);
        this.tipo = tipo;
        registerDefaultState(defaultBlockState().setValue(EJE, Direction.Axis.X).setValue(ABIERTA, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(EJE, ABIERTA);
    }

    // ------------------------------------------------------------------ la forma

    /** Hacia dónde se extiende: al este si va de oeste a este, al sur si va de norte a sur. */
    static Direction ancho(BlockState st) {
        return st.getValue(EJE) == Direction.Axis.X ? Direction.EAST : Direction.SOUTH;
    }

    boolean mismo(BlockState st, BlockState otro) {
        return otro.is(this) && otro.getValue(EJE) == st.getValue(EJE);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        // si se pone pegada a otra, sigue su misma línea
        BlockState junto = ctx.getLevel().getBlockState(ctx.getClickedPos().relative(ctx.getClickedFace().getOpposite()));
        return defaultBlockState().setValue(EJE, junto.is(this) ? junto.getValue(EJE) : ctx.getHorizontalDirection().getClockWise().getAxis());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(EJE) == Direction.Axis.X ? FORMA_X : FORMA_Z;
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(ABIERTA) ? Shapes.empty() : getShape(state, level, pos, context);
    }

    /** La dibuja entera el bloque de la esquina. */
    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return state.getValue(ABIERTA);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation r) {
        return r == Rotation.CLOCKWISE_90 || r == Rotation.COUNTERCLOCKWISE_90
                ? state.setValue(EJE, state.getValue(EJE) == Direction.Axis.X ? Direction.Axis.Z : Direction.Axis.X) : state;
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror m) {
        return state;
    }

    // ------------------------------------------------------------------ usarla

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
            InteractionHand hand, BlockHitResult hit) {
        // con más compuertas en la mano, las pone; con cualquier otra cosa, la abre
        return stack.is(asItem()) ? ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION
                : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    /** Clic derecho la abre; agachado, sus ajustes. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        CompuertaBlockEntity m = maestro(level, pos);
        if (m != null && player.isSecondaryUseActive()) {
            if (level.isClientSide)
                com.voltaje.espacio.client.EsclusaScreen.abrir(m.getBlockPos());
        } else if (m != null && !level.isClientSide)
            m.pedir(player);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** El bloque de la esquina de abajo (al oeste o al norte): el que manda en toda la compuerta. */
    @Nullable
    static CompuertaBlockEntity maestro(Level level, BlockPos pos) {
        BlockState st = level.getBlockState(pos);
        if (!(st.getBlock() instanceof CompuertaBlock b))
            return null;
        BlockPos p = pos;
        for (int i = 0; i < CompuertaBlockEntity.MAXIMO && b.mismo(st, level.getBlockState(p.below())); i++)
            p = p.below();
        Direction atras = ancho(st).getOpposite();
        for (int i = 0; i < CompuertaBlockEntity.MAXIMO && b.mismo(st, level.getBlockState(p.relative(atras))); i++)
            p = p.relative(atras);
        return level.getBlockEntity(p) instanceof CompuertaBlockEntity m ? m : null;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        super.onRemove(state, level, pos, newState, movedByPiston);
        // si rompen un trozo con la compuerta abierta, los demás se cierran
        if (!state.is(newState.getBlock()) && !level.isClientSide)
            for (Direction d : Direction.values())
                cerrarDeGolpe(level, pos.relative(d), state);
    }

    private void cerrarDeGolpe(Level level, BlockPos pos, BlockState como) {
        BlockState st = level.getBlockState(pos);
        if (!mismo(como, st) || !st.getValue(ABIERTA))
            return;
        level.setBlock(pos, st.setValue(ABIERTA, false), Block.UPDATE_ALL);
        if (level.getBlockEntity(pos) instanceof CompuertaBlockEntity p)
            p.reiniciar();
        for (Direction d : Direction.values())
            cerrarDeGolpe(level, pos.relative(d), como);
    }

    @Override
    public Class<CompuertaBlockEntity> getBlockEntityClass() {
        return CompuertaBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends CompuertaBlockEntity> getBlockEntityType() {
        return tipo.get();
    }
}
