package com.voltaje.central;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** Corio: lo que queda de un reactor fundido. Quema al pisarlo y radia muchísimo. */
public class CorioBlock extends Block {

    public CorioBlock(Properties properties) {
        super(properties);
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity e) {
        if (!level.isClientSide && e instanceof LivingEntity && !e.isSteppingCarefully() && !(e instanceof ZombiIrradiadoEntity))
            e.hurt(level.damageSources().hotFloor(), 2);
        super.stepOn(level, pos, state, e);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!level.getBlockState(pos.above()).isAir())
            return;
        if (random.nextInt(4) == 0)
            level.addParticle(Central.VERDE, pos.getX() + random.nextDouble(), pos.getY() + 1.05, pos.getZ() + random.nextDouble(), 0, 0.03, 0);
        if (random.nextInt(30) == 0)
            level.addParticle(ParticleTypes.LAVA, pos.getX() + random.nextDouble(), pos.getY() + 1, pos.getZ() + random.nextDouble(), 0, 0, 0);
    }
}
