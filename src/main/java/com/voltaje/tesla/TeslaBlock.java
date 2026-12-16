package com.voltaje.tesla;

import com.simibubi.create.foundation.block.IBE;
import com.voltaje.VoltajeBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Bobina Tesla: gasta mucha energía para lanzar rayos a los monstruos cercanos
 * y carga los objetos eléctricos (de otros mods) de los jugadores que estén cerca.
 * Con señal de redstone se apaga.
 */
public class TeslaBlock extends Block implements IBE<TeslaBlockEntity> {

    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(1, 0, 1, 15, 4, 15),
            Block.box(5, 4, 5, 11, 11, 11),
            Block.box(3, 11, 3, 13, 16, 13));

    public TeslaBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public Class<TeslaBlockEntity> getBlockEntityClass() {
        return TeslaBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends TeslaBlockEntity> getBlockEntityType() {
        return VoltajeBlockEntityTypes.TESLA.get();
    }
}
