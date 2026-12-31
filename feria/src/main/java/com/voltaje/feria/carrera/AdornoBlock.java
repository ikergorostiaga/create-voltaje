package com.voltaje.feria.carrera;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Una copa, una valla con anuncios: mira hacia quien la pone. */
public class AdornoBlock extends HorizontalDirectionalBlock {

    public static final MapCodec<AdornoBlock> CODEC = simpleCodec(p -> new AdornoBlock(p, 8, 16));
    private final VoxelShape alX, alZ;

    /** Lo que mide de hondo y de alto, en dieciseisavos; de ancho, lo mismo que de hondo si es una copa y entero si es una valla. */
    public AdornoBlock(Properties p, int hondo, int alto) {
        super(p);
        double a = (16 - hondo) / 2.0, lado = hondo < 6 ? 0 : a;
        alZ = Block.box(lado, 0, a, 16 - lado, alto, 16 - a);
        alX = Block.box(a, 0, lado, 16 - a, alto, 16 - lado);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext c) {
        return defaultBlockState().setValue(FACING, c.getHorizontalDirection().getOpposite());
    }

    @Override
    protected VoxelShape getShape(BlockState st, BlockGetter l, BlockPos p, CollisionContext c) {
        return st.getValue(FACING).getAxis() == Direction.Axis.X ? alX : alZ;
    }
}
