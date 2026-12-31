package com.voltaje.infeccion.laboratorio;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Algo colgado de una pared: el cartel de peligro biológico y las pantallas. */
public class DeParedBlock extends HorizontalDirectionalBlock {

    private final int grueso;
    private final MapCodec<DeParedBlock> codec;

    public DeParedBlock(Properties p, int grueso) {
        super(p);
        this.grueso = grueso;
        codec = simpleCodec(q -> new DeParedBlock(q, grueso));
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return codec;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext c) {
        Direction d = c.getClickedFace().getAxis().isHorizontal() ? c.getClickedFace() : c.getHorizontalDirection().getOpposite();
        BlockState st = defaultBlockState().setValue(FACING, d);
        return st.canSurvive(c.getLevel(), c.getClickedPos()) ? st : null;
    }

    @Override
    protected boolean canSurvive(BlockState st, LevelReader l, BlockPos p) {
        Direction d = st.getValue(FACING);
        return l.getBlockState(p.relative(d.getOpposite())).isFaceSturdy(l, p.relative(d.getOpposite()), d);
    }

    @Override
    protected BlockState updateShape(BlockState st, Direction d, BlockState otro, net.minecraft.world.level.LevelAccessor l, BlockPos p, BlockPos q) {
        return d == st.getValue(FACING).getOpposite() && !st.canSurvive(l, p) ? net.minecraft.world.level.block.Blocks.AIR.defaultBlockState() : st;
    }

    @Override
    protected VoxelShape getShape(BlockState st, BlockGetter l, BlockPos p, CollisionContext c) {
        int g = grueso;
        return switch (st.getValue(FACING)) {
            case SOUTH -> box(0, 0, 0, 16, 16, g);
            case EAST -> box(0, 0, 0, g, 16, 16);
            case WEST -> box(16 - g, 0, 0, 16, 16, 16);
            default -> box(0, 0, 16 - g, 16, 16, 16);
        };
    }
}
