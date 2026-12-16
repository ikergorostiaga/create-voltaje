package com.voltaje.cable;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.IntSupplier;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.capabilities.Capabilities;

/**
 * Cable (de cobre, oro o superconductor). Todos se conectan entre sí. Se conecta solo a otros cables y a cualquier bloque que tenga energía FE
 * (de este mod o de otros). No guarda energía: la pasa al momento a las máquinas conectadas.
 */
public class CableBlock extends Block {

    public static final Map<Direction, BooleanProperty> CONNECTIONS = PipeBlock.PROPERTY_BY_DIRECTION;

    private static final VoxelShape CORE = Block.box(6, 6, 6, 10, 10, 10);
    private static final Map<Direction, VoxelShape> ARMS = Map.of(
            Direction.NORTH, Block.box(6, 6, 0, 10, 10, 6),
            Direction.SOUTH, Block.box(6, 6, 10, 10, 10, 16),
            Direction.WEST, Block.box(0, 6, 6, 6, 10, 10),
            Direction.EAST, Block.box(10, 6, 6, 16, 10, 10),
            Direction.DOWN, Block.box(6, 0, 6, 10, 6, 10),
            Direction.UP, Block.box(6, 10, 6, 10, 16, 10));
    private final Map<BlockState, VoxelShape> shapes = new ConcurrentHashMap<>();
    /** FE por tick que deja pasar este tipo de cable (cobre, oro o superconductor). */
    private final IntSupplier maxTransfer;

    public CableBlock(Properties properties, IntSupplier maxTransfer) {
        super(properties);
        this.maxTransfer = maxTransfer;
        BlockState state = stateDefinition.any();
        for (BooleanProperty p : CONNECTIONS.values())
            state = state.setValue(p, false);
        registerDefaultState(state);
    }

    public int getMaxTransfer() {
        return maxTransfer.getAsInt();
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CONNECTIONS.values().toArray(new BooleanProperty[0]));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shapes.computeIfAbsent(state, s -> {
            VoxelShape shape = CORE;
            for (Direction d : Direction.values())
                if (s.getValue(CONNECTIONS.get(d)))
                    shape = Shapes.or(shape, ARMS.get(d));
            return shape;
        });
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = defaultBlockState();
        for (Direction d : Direction.values())
            state = state.setValue(CONNECTIONS.get(d),
                    canConnect(context.getLevel(), context.getClickedPos(), d));
        return state;
    }

    /** Se llama cuando cambia un bloque vecino: actualiza qué brazos del cable se ven. */
    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
            LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        return state.setValue(CONNECTIONS.get(direction), canConnect(level, pos, direction));
    }

    public static boolean canConnect(LevelAccessor level, BlockPos pos, Direction direction) {
        BlockPos other = pos.relative(direction);
        if (level.getBlockState(other).getBlock() instanceof CableBlock)
            return true;
        if (level instanceof Level realLevel)
            return realLevel.getCapability(Capabilities.EnergyStorage.BLOCK, other, direction.getOpposite()) != null;
        return false;
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (!oldState.is(state.getBlock()))
            CableNetwork.invalidate(level);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()))
            CableNetwork.invalidate(level);
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
