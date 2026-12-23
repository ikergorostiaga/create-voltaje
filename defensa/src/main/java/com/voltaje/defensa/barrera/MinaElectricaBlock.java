package com.voltaje.defensa.barrera;

import java.util.function.Supplier;

import com.voltaje.defensa.BloqueDefensa;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Mina eléctrica: aturde a los monstruos que la pisan y se vuelve a cargar sola con energía. */
public class MinaElectricaBlock extends BloqueDefensa<MinaElectricaBlockEntity> {

    public MinaElectricaBlock(Properties properties, Supplier<BlockEntityType<? extends MinaElectricaBlockEntity>> tipo) {
        super(properties, MinaElectricaBlockEntity.class, tipo, MinaBlock.FORMA);
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return MinaBlock.apoyada(level, pos);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction d, BlockState vecino, LevelAccessor level, BlockPos pos, BlockPos p2) {
        return d == Direction.DOWN && !MinaBlock.apoyada(level, pos) ? Blocks.AIR.defaultBlockState()
                : super.updateShape(state, d, vecino, level, pos, p2);
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity e) {
        if (!level.isClientSide && e instanceof Enemy && e.isAlive() && level.getBlockEntity(pos) instanceof MinaElectricaBlockEntity m)
            m.descargar();
    }
}
