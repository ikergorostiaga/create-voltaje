package com.voltaje.cocina.sala;

import java.util.EnumMap;
import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Un adorno que mira hacia un lado: la placa de la estrella, la campana extractora... La forma se da mirando al norte. */
public class MuebleBlock extends Block {

    public static final DirectionProperty FRENTE = BlockStateProperties.HORIZONTAL_FACING;
    private final Map<Direction, VoxelShape> formas = new EnumMap<>(Direction.class);
    private final boolean pared;

    public MuebleBlock(Properties p, boolean pared, double x0, double y0, double z0, double x1, double y1, double z1) {
        super(p);
        this.pared = pared;
        formas.put(Direction.NORTH, box(x0, y0, z0, x1, y1, z1));
        formas.put(Direction.SOUTH, box(16 - x1, y0, 16 - z1, 16 - x0, y1, 16 - z0));
        formas.put(Direction.EAST, box(16 - z1, y0, x0, 16 - z0, y1, x1));
        formas.put(Direction.WEST, box(z0, y0, 16 - x1, z1, y1, 16 - x0));
        registerDefaultState(defaultBlockState().setValue(FRENTE, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(FRENTE);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext c) {
        Direction d = pared && c.getClickedFace().getAxis().isHorizontal() ? c.getClickedFace() : c.getHorizontalDirection().getOpposite();
        return defaultBlockState().setValue(FRENTE, d);
    }

    @Override
    protected BlockState rotate(BlockState st, Rotation r) {
        return st.setValue(FRENTE, r.rotate(st.getValue(FRENTE)));
    }

    @Override
    protected VoxelShape getShape(BlockState st, BlockGetter l, BlockPos p, CollisionContext c) {
        return formas.get(st.getValue(FRENTE));
    }
}
