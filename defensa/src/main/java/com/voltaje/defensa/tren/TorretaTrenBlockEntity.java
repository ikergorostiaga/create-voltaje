package com.voltaje.defensa.tren;

import com.voltaje.defensa.torreta.AmetralladoraBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** La torreta para trenes puesta en el suelo: una ametralladora con un poco más de alcance. En marcha la lleva {@link TorretaTrenMovimiento}. */
public class TorretaTrenBlockEntity extends AmetralladoraBlockEntity {

    static final int ALCANCE = 24;

    public TorretaTrenBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected String nombre() {
        return "Torreta para trenes";
    }

    @Override
    protected int radioBase() {
        return ALCANCE;
    }
}
