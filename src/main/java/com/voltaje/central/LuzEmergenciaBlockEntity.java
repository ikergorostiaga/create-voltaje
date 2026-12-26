package com.voltaje.central;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Solo existe para poder dibujar los dos haces de luz que giran. */
public class LuzEmergenciaBlockEntity extends BlockEntity {

    public LuzEmergenciaBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }
}
