package com.voltaje.multibloque;

import java.util.function.Supplier;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Pared de multibloque por la que entran y salen cosas (con su "block entity" para las tuberías). */
public class CarcasaConBEBlock extends CarcasaBlock implements EntityBlock {

    private final Supplier<BlockEntityType<? extends PiezaBlockEntity>> tipo;

    public CarcasaConBEBlock(Properties properties, Supplier<BlockEntityType<? extends PiezaBlockEntity>> tipo) {
        super(properties);
        this.tipo = tipo;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return tipo.get().create(pos, state);
    }
}
