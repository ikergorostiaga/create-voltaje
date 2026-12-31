package com.voltaje.espacio.venus;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HalfTransparentBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** La bolsa de gas de los jardines que flotan sobre las nubes: es una planta, y se rebota encima. Se puede poner en el aire, sin nada al lado. */
public class VejigaBlock extends HalfTransparentBlock {

    public VejigaBlock(Properties p) {
        super(p);
    }

    @Override
    public void fallOn(Level level, BlockState st, BlockPos pos, Entity e, float d) {
        e.causeFallDamage(d, 0, level.damageSources().fall());
    }

    @Override
    public void updateEntityAfterFallOn(BlockGetter level, Entity e) {
        Vec3 v = e.getDeltaMovement();
        if (e.isSuppressingBounce() || v.y >= 0)
            super.updateEntityAfterFallOn(level, e);
        else
            e.setDeltaMovement(v.x, -v.y * (e instanceof LivingEntity ? 0.9 : 0.7), v.z);
    }

    @Override
    public void animateTick(BlockState st, Level level, BlockPos pos, RandomSource r) {
        if (r.nextInt(16) == 0)
            level.addParticle(ParticleTypes.GLOW, pos.getX() + r.nextDouble(), pos.getY() + 1.1, pos.getZ() + r.nextDouble(), 0, 0.02, 0);
    }
}
