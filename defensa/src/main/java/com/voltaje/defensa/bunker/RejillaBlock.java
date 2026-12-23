package com.voltaje.defensa.bunker;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.entity.projectile.Projectile;

/** Rejilla blindada: no deja pasar a nadie, pero sí las balas, las flechas y la vista de las torretas. */
public class RejillaBlock extends IronBarsBlock {

    public RejillaBlock(Properties p) {
        super(p);
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        // sin entidad son las torretas mirando si ven a su objetivo
        if (ctx == CollisionContext.empty() || ctx instanceof EntityCollisionContext e && (e.getEntity() == null || e.getEntity() instanceof Projectile))
            return Shapes.empty();
        return super.getCollisionShape(state, level, pos, ctx);
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType tipo) {
        return false;
    }
}
