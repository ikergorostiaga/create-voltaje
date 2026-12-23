package com.voltaje.defensa.barrera;

import java.util.function.Supplier;

import com.voltaje.defensa.BloqueDefensa;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Alambrada eléctrica: se atraviesa muy despacio, y con energía da calambrazos a los monstruos. */
public class AlambradaBlock extends BloqueDefensa<AlambradaBlockEntity> {

    public AlambradaBlock(Properties properties, Supplier<BlockEntityType<? extends AlambradaBlockEntity>> tipo) {
        super(properties, AlambradaBlockEntity.class, tipo, Block.box(0, 0, 0, 16, 14, 16));
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity e) {
        if (!(e instanceof LivingEntity le) || e instanceof Player p && p.isCreative())
            return;
        boolean enemigo = e instanceof Enemy;
        le.makeStuckInBlock(state, enemigo ? new Vec3(0.2, 0.4, 0.2) : new Vec3(0.55, 0.75, 0.55));
        if (!level.isClientSide && enemigo && level.getBlockEntity(pos) instanceof AlambradaBlockEntity a)
            a.calambrazo(le);
    }

    /** Los monstruos creen que pueden pasar (así caen en ella). */
    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return true;
    }
}
