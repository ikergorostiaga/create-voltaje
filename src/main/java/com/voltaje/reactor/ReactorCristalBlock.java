package com.voltaje.reactor;

import com.mojang.serialization.MapCodec;
import com.voltaje.VoltajeBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import com.voltaje.multibloque.Parte;

/** Cristal del reactor: como la carcasa, pero se ve por dentro. */
public class ReactorCristalBlock extends TransparentBlock implements EntityBlock {

    public static final MapCodec<ReactorCristalBlock> CODEC = simpleCodec(ReactorCristalBlock::new);

    public ReactorCristalBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(Parte.PARTE, Parte.SUELTO));
    }

    @Override
    public MapCodec<ReactorCristalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(Parte.PARTE);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return VoltajeBlockEntityTypes.REACTOR_CARCASA.create(pos, state);
    }
}
