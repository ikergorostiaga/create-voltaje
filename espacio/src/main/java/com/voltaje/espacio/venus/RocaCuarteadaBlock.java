package com.voltaje.espacio.venus;

import com.voltaje.espacio.oxigeno.Oxigeno;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** La roca de las orillas de los ríos de lava, con grietas al rojo. Sin el traje entero quema los pies; con él, calienta casi el doble. */
public class RocaCuarteadaBlock extends Block {

    public RocaCuarteadaBlock(Properties p) {
        super(p);
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState st, Entity e) {
        if (!level.isClientSide && e instanceof LivingEntity v && !e.fireImmune() && !Oxigeno.trajeEntero(v))
            v.hurt(level.damageSources().hotFloor(), 1);
        super.stepOn(level, pos, st, e);
    }

    @Override
    public void animateTick(BlockState st, Level level, BlockPos pos, RandomSource r) {
        if (r.nextInt(14) != 0 || !level.getBlockState(pos.above()).isAir())
            return;
        level.addParticle(r.nextInt(3) == 0 ? ParticleTypes.SMALL_FLAME : ParticleTypes.SMOKE, pos.getX() + r.nextDouble(), pos.getY() + 1.02, pos.getZ() + r.nextDouble(), 0, 0.02, 0);
    }
}
