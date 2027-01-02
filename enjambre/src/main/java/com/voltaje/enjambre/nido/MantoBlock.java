package com.voltaje.enjambre.nido;

import com.voltaje.enjambre.ser.Cuerpo;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** El manto de nanites que el nido extiende por el suelo: a los monstruos se les pegan los pies. Sin nido cerca, se seca. */
public class MantoBlock extends Block {

    private static final VoxelShape FORMA = Block.box(0, 0, 0, 16, 1, 16);

    public MantoBlock(Properties p) {
        super(p);
    }

    @Override
    protected VoxelShape getShape(BlockState st, BlockGetter l, BlockPos q, CollisionContext c) {
        return FORMA;
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState st, BlockGetter l, BlockPos q, CollisionContext c) {
        return net.minecraft.world.phys.shapes.Shapes.empty();
    }

    @Override
    protected boolean canSurvive(BlockState st, LevelReader l, BlockPos q) {
        return l.getBlockState(q.below()).isFaceSturdy(l, q.below(), Direction.UP);
    }

    @Override
    protected BlockState updateShape(BlockState st, Direction d, BlockState otro, LevelAccessor l, BlockPos q, BlockPos x) {
        return canSurvive(st, l, q) ? super.updateShape(st, d, otro, l, q, x) : Blocks.AIR.defaultBlockState();
    }

    @Override
    protected void entityInside(BlockState st, Level l, BlockPos q, Entity e) {
        if (e instanceof LivingEntity v && v instanceof Enemy && Cuerpo.alien(e) == null && !(e instanceof com.voltaje.enjambre.ser.CriaEntity))
            e.makeStuckInBlock(st, new Vec3(0.55, 1, 0.55));
    }

    @Override
    protected void randomTick(BlockState st, ServerLevel l, BlockPos q, RandomSource r) {
        if (NidoBlockEntity.hay(l, q, 14) || NidoBlockEntity.de(l, q) != null)
            return;
        // si el nido está lejos y sin cargar, no se sabe: se espera
        int k = 66;
        if (l.hasChunksAt(q.getX() - k, q.getZ() - k, q.getX() + k, q.getZ() + k))
            l.removeBlock(q, false);
    }
}
