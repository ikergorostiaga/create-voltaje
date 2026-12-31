package com.voltaje.cromo.ciudad.bloque;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** Una rejilla en el suelo por la que sale el vapor de las alcantarillas, a bocanadas. */
public class RejillaVaporBlock extends Block {

    public RejillaVaporBlock(Properties p) {
        super(p);
    }

    @Override
    public void animateTick(BlockState st, Level level, BlockPos pos, RandomSource r) {
        if (!level.getBlockState(pos.above()).isAir() || (level.getGameTime() / 90 + pos.hashCode()) % 3 == 0)
            return;
        for (int i = 0; i < 2; i++)
            level.addAlwaysVisibleParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, true, pos.getX() + 0.2 + r.nextDouble() * 0.6, pos.getY() + 1.05, pos.getZ() + 0.2 + r.nextDouble() * 0.6,
                    0.004 * r.nextGaussian(), 0.035 + r.nextDouble() * 0.03, 0.004 * r.nextGaussian());
    }
}
