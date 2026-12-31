package com.voltaje.planeta.estacion;

import java.util.function.Supplier;

import com.voltaje.planeta.AparatoBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class SismografoBlock extends AparatoBlock<SismografoBlockEntity> {

    public SismografoBlock(Properties p, Supplier<BlockEntityType<? extends SismografoBlockEntity>> tipo) {
        super(p, SismografoBlockEntity.class, tipo, Block.box(0, 0, 0, 16, 13, 16));
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState st) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState st, Level l, BlockPos p) {
        return l.getBlockEntity(p) instanceof SismografoBlockEntity s ? s.nivel() : 0;
    }
}
