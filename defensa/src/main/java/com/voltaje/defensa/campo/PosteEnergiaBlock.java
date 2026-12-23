package com.voltaje.defensa.campo;

import java.util.function.Supplier;

import com.voltaje.defensa.BloqueDefensa;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;

/** Poste de energía: dos enfrentados (a 10 bloques como mucho) crean un campo de fuerza entre ellos. Se apilan para hacerlo más alto. */
public class PosteEnergiaBlock extends BloqueDefensa<PosteEnergiaBlockEntity> {

    public PosteEnergiaBlock(Properties properties, Supplier<BlockEntityType<? extends PosteEnergiaBlockEntity>> tipo) {
        super(properties, PosteEnergiaBlockEntity.class, tipo, Block.box(4, 0, 4, 12, 16, 12));
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    /** No da señal de redstone: la recibe, para apagarse. */
    @Override
    protected boolean isSignalSource(BlockState state) {
        return false;
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
        return 0;
    }
}
