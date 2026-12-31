package com.voltaje.planeta.centro;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** El sombrero de las setas gigantes: blando y elástico. Quien cae encima no se hace daño y rebota. */
public class SombreroBlock extends Block {

    public SombreroBlock(Properties p) {
        super(p);
    }

    @Override
    public void fallOn(Level l, BlockState st, BlockPos p, Entity e, float altura) {
        if (e.isSuppressingBounce())
            super.fallOn(l, st, p, e, altura * 0.2f);
        else
            e.causeFallDamage(altura, 0, l.damageSources().fall());
    }

    @Override
    public void updateEntityAfterFallOn(BlockGetter l, Entity e) {
        Vec3 v = e.getDeltaMovement();
        if (e.isSuppressingBounce() || v.y > -0.12)
            super.updateEntityAfterFallOn(l, e);
        else
            e.setDeltaMovement(v.x, Math.min(1.9, -v.y * (e instanceof LivingEntity ? 1.02 : 0.7) + 0.1), v.z);
    }
}
