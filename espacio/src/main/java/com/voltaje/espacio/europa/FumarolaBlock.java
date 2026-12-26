package com.voltaje.espacio.europa;

import com.voltaje.espacio.oxigeno.Oxigeno;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** Una fumarola: por ella sale agua hirviendo y negra de minerales. Quema al pisarla, y mueve el Generador hidrotermal. */
public class FumarolaBlock extends Block {

    public FumarolaBlock(Properties p) {
        super(p);
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState st, Entity e) {
        if (!e.isSteppingCarefully() && e instanceof LivingEntity v && !Oxigeno.trajeEntero(v))
            e.hurt(level.damageSources().hotFloor(), 2);
        super.stepOn(level, pos, st, e);
    }

    @Override
    public void animateTick(BlockState st, Level level, BlockPos pos, RandomSource r) {
        boolean agua = level.getFluidState(pos.above()).is(FluidTags.WATER);
        if (!agua && !level.getBlockState(pos.above()).isAir())
            return;
        double x = pos.getX() + 0.5, y = pos.getY() + 1.05, z = pos.getZ() + 0.5;
        for (int i = 0; i < 3; i++)
            if (agua)
                level.addAlwaysVisibleParticle(ParticleTypes.SQUID_INK, true, x + (r.nextDouble() - 0.5) * 0.3, y + r.nextDouble() * 0.6, z + (r.nextDouble() - 0.5) * 0.3, (r.nextDouble() - 0.5) * 0.03, 0.14 + r.nextDouble() * 0.12,
                        (r.nextDouble() - 0.5) * 0.03);
            else
                level.addAlwaysVisibleParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, true, x, y, z, (r.nextDouble() - 0.5) * 0.02, 0.06, (r.nextDouble() - 0.5) * 0.02);
        if (agua)
            level.addParticle(ParticleTypes.BUBBLE_COLUMN_UP, x + (r.nextDouble() - 0.5) * 0.5, y, z + (r.nextDouble() - 0.5) * 0.5, 0, 0.25, 0);
        if (r.nextInt(12) == 0)
            level.playLocalSound(x, y, z, agua ? SoundEvents.BUBBLE_COLUMN_UPWARDS_AMBIENT : SoundEvents.LAVA_EXTINGUISH, SoundSource.BLOCKS, 0.4f, 0.6f + r.nextFloat() * 0.2f, false);
    }
}
