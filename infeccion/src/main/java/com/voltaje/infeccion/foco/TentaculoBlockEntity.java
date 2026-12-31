package com.voltaje.infeccion.foco;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Solo está para poder dibujarlo moviéndose. */
public class TentaculoBlockEntity extends BlockEntity {

    /** Hacia dónde se inclina ahora, para que no dé saltos. Lo lleva el dibujo. */
    public float incX, incZ;

    public TentaculoBlockEntity(BlockEntityType<?> t, BlockPos p, BlockState st) {
        super(t, p, st);
    }
}
