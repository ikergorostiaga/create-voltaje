package com.voltaje.espacio.venus;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Las algas que cuelgan de las vejigas: brillan por la punta, y se ponen unas debajo de otras. */
public class AlgaAereaBlock extends Block {

    public static final BooleanProperty PUNTA = BooleanProperty.create("punta");
    private static final VoxelShape FORMA = box(4, 0, 4, 12, 16, 12);

    public AlgaAereaBlock(Properties p) {
        super(p);
        registerDefaultState(defaultBlockState().setValue(PUNTA, true));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(PUNTA);
    }

    @Override
    protected VoxelShape getShape(BlockState st, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return FORMA;
    }

    @Override
    protected boolean canSurvive(BlockState st, LevelReader level, BlockPos pos) {
        BlockState arriba = level.getBlockState(pos.above());
        return arriba.is(this) || arriba.isFaceSturdy(level, pos.above(), Direction.DOWN);
    }

    @Override
    @Nullable
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return defaultBlockState().setValue(PUNTA, !ctx.getLevel().getBlockState(ctx.getClickedPos().below()).is(this));
    }

    @Override
    protected BlockState updateShape(BlockState st, Direction d, BlockState otro, LevelAccessor level, BlockPos pos, BlockPos vecino) {
        if (d == Direction.UP && !st.canSurvive(level, pos))
            return Blocks.AIR.defaultBlockState();
        return d == Direction.DOWN ? st.setValue(PUNTA, !otro.is(this)) : st;
    }

    @Override
    public void animateTick(BlockState st, Level level, BlockPos pos, RandomSource r) {
        if (st.getValue(PUNTA) && r.nextInt(7) == 0)
            level.addParticle(ParticleTypes.GLOW, pos.getX() + r.nextDouble(), pos.getY() + r.nextDouble() * 0.5, pos.getZ() + r.nextDouble(), 0, -0.03, 0);
    }
}
