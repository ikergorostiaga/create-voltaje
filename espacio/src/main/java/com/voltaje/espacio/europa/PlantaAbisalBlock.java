package com.voltaje.espacio.europa;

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
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Lo que crece en el fondo del mar de Europa: algas, corales y gusanos de tubo. Algunas se ponen una encima de otra. */
public class PlantaAbisalBlock extends Block implements SimpleWaterloggedBlock {

    public static final BooleanProperty AGUA = BlockStateProperties.WATERLOGGED;
    /** Si es el trozo de arriba del todo. */
    public static final BooleanProperty PUNTA = BooleanProperty.create("punta");
    private static final VoxelShape FORMA = box(2, 0, 2, 14, 14, 14), TALLO = box(4, 0, 4, 12, 16, 12);
    private final boolean alta;

    public PlantaAbisalBlock(Properties p, boolean alta) {
        super(p);
        this.alta = alta;
        registerDefaultState(defaultBlockState().setValue(AGUA, false).setValue(PUNTA, true));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(AGUA, PUNTA);
    }

    @Override
    protected VoxelShape getShape(BlockState st, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        net.minecraft.world.phys.Vec3 d = st.getOffset(level, pos);
        return (alta ? TALLO : FORMA).move(d.x, d.y, d.z);
    }

    @Override
    protected boolean canSurvive(BlockState st, LevelReader level, BlockPos pos) {
        BlockState abajo = level.getBlockState(pos.below());
        return alta && abajo.is(this) || abajo.isFaceSturdy(level, pos.below(), Direction.UP);
    }

    @Override
    @Nullable
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return defaultBlockState().setValue(AGUA, ctx.getLevel().getFluidState(ctx.getClickedPos()).is(Fluids.WATER)).setValue(PUNTA, !ctx.getLevel().getBlockState(ctx.getClickedPos().above()).is(this));
    }

    @Override
    protected BlockState updateShape(BlockState st, Direction d, BlockState otro, LevelAccessor level, BlockPos pos, BlockPos vecino) {
        if (st.getValue(AGUA))
            level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        if (d == Direction.DOWN && !st.canSurvive(level, pos))
            return net.minecraft.world.level.block.Blocks.AIR.defaultBlockState();
        return d == Direction.UP ? st.setValue(PUNTA, !otro.is(this)) : st;
    }

    @Override
    protected FluidState getFluidState(BlockState st) {
        return st.getValue(AGUA) ? Fluids.WATER.getSource(false) : super.getFluidState(st);
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState st, BlockGetter level, BlockPos pos) {
        return !st.getValue(AGUA);
    }

    @Override
    public void animateTick(BlockState st, Level level, BlockPos pos, RandomSource r) {
        // motas de luz que se sueltan
        if (st.getLightEmission(level, pos) > 5 && r.nextInt(9) == 0)
            level.addParticle(ParticleTypes.GLOW, pos.getX() + r.nextDouble(), pos.getY() + 0.3 + r.nextDouble() * 0.7, pos.getZ() + r.nextDouble(), 0, 0.03, 0);
    }
}
