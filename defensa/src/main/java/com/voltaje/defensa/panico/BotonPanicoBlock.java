package com.voltaje.defensa.panico;

import java.util.function.Supplier;

import com.voltaje.defensa.BloqueDefensa;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** El botón del pánico: un botonazo rojo que se pone en una pared, en el suelo o en el techo. */
public class BotonPanicoBlock extends BloqueDefensa<BotonPanicoBlockEntity> {

    /** Hacia dónde sale el botón. */
    public static final DirectionProperty FACING = BlockStateProperties.FACING;
    private static final VoxelShape[] FORMAS = {
            Block.box(2, 9, 2, 14, 16, 14), Block.box(2, 0, 2, 14, 7, 14), Block.box(2, 2, 9, 14, 14, 16),
            Block.box(2, 2, 0, 14, 14, 7), Block.box(9, 2, 2, 16, 14, 14), Block.box(0, 2, 2, 7, 14, 14) };

    public BotonPanicoBlock(Properties p, Supplier<BlockEntityType<? extends BotonPanicoBlockEntity>> tipo) {
        super(p, BotonPanicoBlockEntity.class, tipo, null);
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
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return FORMAS[state.getValue(FACING).get3DDataValue()];
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos desde, boolean movido) {
        super.neighborChanged(state, level, pos, block, desde, movido);
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof BotonPanicoBlockEntity b)
            b.mirarRedstone();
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
