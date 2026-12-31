package com.voltaje.cromo.ciber;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** Un trozo de muro de fuego: se ve a través, pero no se pasa. */
public class BarreraBlock extends Block {

    public BarreraBlock(Properties p) {
        super(p);
    }

    @Override
    protected boolean skipRendering(BlockState st, BlockState otro, Direction d) {
        return otro.is(this) || super.skipRendering(st, otro, d);
    }

    @Override
    protected float getShadeBrightness(BlockState st, BlockGetter level, BlockPos pos) {
        return 1;
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState st, BlockGetter level, BlockPos pos) {
        return true;
    }

    @Override
    public void animateTick(BlockState st, Level level, BlockPos pos, RandomSource r) {
        if (r.nextInt(3) == 0)
            level.addParticle(new DustParticleOptions(new org.joml.Vector3f(1, 0.16f, 0.24f), 0.7f), pos.getX() + r.nextDouble(), pos.getY() + r.nextDouble(), pos.getZ() + r.nextDouble(), 0, 0.02, 0);
    }
}
