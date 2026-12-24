package com.voltaje.espacio.marte;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** Hielo seco: echa un humo blanco que cae hacia los lados. */
public class HieloSecoBlock extends Block {

    public HieloSecoBlock(Properties properties) {
        super(properties);
    }

    @Override
    public void animateTick(BlockState st, Level level, BlockPos pos, RandomSource r) {
        if (r.nextInt(14) == 0 && level.getBlockState(pos.above()).isAir())
            level.addParticle(ParticleTypes.CLOUD, pos.getX() + r.nextDouble(), pos.getY() + 1.05, pos.getZ() + r.nextDouble(), (r.nextDouble() - 0.5) * 0.04, 0.004, (r.nextDouble() - 0.5) * 0.04);
    }
}
