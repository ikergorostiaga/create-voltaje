package com.voltaje.reactor;

import com.mojang.serialization.MapCodec;
import com.voltaje.VoltajeBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Carcasa del reactor: un bloque normal con un "block entity" que hace de puerta al controlador. */
public class ReactorCarcasaBlock extends Block implements EntityBlock {

    public static final MapCodec<ReactorCarcasaBlock> CODEC = simpleCodec(ReactorCarcasaBlock::new);

    public ReactorCarcasaBlock(Properties properties) {
        super(properties);
    }

    @Override
    public MapCodec<ReactorCarcasaBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return VoltajeBlockEntityTypes.REACTOR_CARCASA.create(pos, state);
    }
}
