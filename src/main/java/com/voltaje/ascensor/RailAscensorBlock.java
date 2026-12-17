package com.voltaje.ascensor;

import com.simibubi.create.content.equipment.wrench.IWrenchable;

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

/**
 * Raíl del ascensor: una guía fina que se pone en la pared, de abajo arriba. FACING es hacia donde
 * mira (hacia fuera de la pared, donde va el motor).
 */
public class RailAscensorBlock extends HorizontalDirectionalBlock implements IWrenchable {

    public static final com.mojang.serialization.MapCodec<RailAscensorBlock> CODEC = simpleCodec(RailAscensorBlock::new);

    private static final VoxelShape NORTE = Block.box(2, 0, 12, 14, 16, 16);
    private static final VoxelShape SUR = Block.box(2, 0, 0, 14, 16, 4);
    private static final VoxelShape OESTE = Block.box(12, 0, 2, 16, 16, 14);
    private static final VoxelShape ESTE = Block.box(0, 0, 2, 4, 16, 14);

    public RailAscensorBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected com.mojang.serialization.MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        // Encima o debajo de otro raíl: sigue la misma pared
        for (Direction v : new Direction[] { Direction.DOWN, Direction.UP }) {
            BlockState otro = ctx.getLevel().getBlockState(ctx.getClickedPos().relative(v));
            if (otro.getBlock() instanceof RailAscensorBlock)
                return defaultBlockState().setValue(FACING, otro.getValue(FACING));
        }
        Direction cara = ctx.getClickedFace();
        if (cara.getAxis().isHorizontal())
            return defaultBlockState().setValue(FACING, cara);
        return defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return switch (state.getValue(FACING)) {
            case SOUTH -> SUR;
            case WEST -> OESTE;
            case EAST -> ESTE;
            default -> NORTE;
        };
    }
}
