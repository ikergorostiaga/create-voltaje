package com.voltaje.radiacion;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** Bloque de residuos radiactivos: brilla en verde y radia mucho. Sale al fundirse un reactor de fisión. */
public class ResiduosBlock extends Block {

    private static final DustParticleOptions VERDE = new DustParticleOptions(new org.joml.Vector3f(0.45f, 1f, 0.2f), 0.8f);

    public ResiduosBlock(Properties properties) {
        super(properties);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(3) == 0)
            level.addParticle(VERDE, pos.getX() + random.nextDouble(), pos.getY() + 1.05, pos.getZ() + random.nextDouble(), 0, 0.02, 0);
    }
}
