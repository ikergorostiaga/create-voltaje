package com.voltaje.reactor;

import com.mojang.serialization.MapCodec;
import com.voltaje.VoltajeBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Cristal del reactor: como la carcasa, pero se ve por dentro. */
public class ReactorCristalBlock extends TransparentBlock implements EntityBlock {

    public static final MapCodec<ReactorCristalBlock> CODEC = simpleCodec(ReactorCristalBlock::new);

    public ReactorCristalBlock(Properties properties) {
        super(properties);
    }

    @Override
    public MapCodec<ReactorCristalBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return VoltajeBlockEntityTypes.REACTOR_CARCASA.create(pos, state);
    }
}
