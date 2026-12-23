package com.voltaje.defensa.bunker;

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
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Aspillera: un bloque blindado con una ranura a la altura de los ojos. Se dispara por ella, pero nadie cabe. */
public class AspilleraBlock extends HorizontalDirectionalBlock {

    public static final MapCodec<AspilleraBlock> CODEC = simpleCodec(AspilleraBlock::new);

    /** La ranura (de 8 a 12) va de lado a lado del muro; por dentro el hueco es más ancho, para poder apuntar. */
    private static final VoxelShape NS = Shapes.or(Block.box(0, 0, 0, 16, 8, 16), Block.box(0, 12, 0, 16, 16, 16),
            Block.box(0, 8, 0, 2, 12, 16), Block.box(14, 8, 0, 16, 12, 16));
    private static final VoxelShape EO = Shapes.or(Block.box(0, 0, 0, 16, 8, 16), Block.box(0, 12, 0, 16, 16, 16),
            Block.box(0, 8, 0, 16, 12, 2), Block.box(0, 8, 14, 16, 12, 16));

    public AspilleraBlock(Properties p) {
        super(p);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return defaultBlockState().setValue(FACING, ctx.getHorizontalDirection());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return state.getValue(FACING).getAxis() == Direction.Axis.Z ? NS : EO;
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
        return false;
    }
}
