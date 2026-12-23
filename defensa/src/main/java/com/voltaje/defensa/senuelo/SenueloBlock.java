package com.voltaje.defensa.senuelo;

import java.util.function.Supplier;

import com.voltaje.defensa.BloqueDefensa;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class SenueloBlock extends BloqueDefensa<SenueloBlockEntity> {

    public SenueloBlock(Properties properties, Supplier<BlockEntityType<? extends SenueloBlockEntity>> tipo) {
        super(properties, SenueloBlockEntity.class, tipo, Block.box(1, 0, 1, 15, 7, 15));
    }

    /** Lleva al block entity el aviso de un golpe (el holograma parpadea). */
    @Override
    protected boolean triggerEvent(BlockState state, Level level, BlockPos pos, int id, int param) {
        BlockEntity be = level.getBlockEntity(pos);
        return be != null && be.triggerEvent(id, param);
    }
}
