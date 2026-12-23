package com.voltaje.defensa.barrera;

import java.util.function.Supplier;

import com.voltaje.defensa.BloqueDefensa;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Pinchos eléctricos: van en el suelo como un bloque más, y salen de golpe cuando un monstruo los pisa. */
public class PinchosBlock extends BloqueDefensa<PinchosBlockEntity> {

    public PinchosBlock(Properties properties, Supplier<BlockEntityType<? extends PinchosBlockEntity>> tipo) {
        super(properties, PinchosBlockEntity.class, tipo, null);
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity e) {
        if (!level.isClientSide && e instanceof Enemy && e instanceof LivingEntity le && level.getBlockEntity(pos) instanceof PinchosBlockEntity p)
            p.pisar(le);
        super.stepOn(level, pos, state, e);
    }

    /** Lleva al block entity el aviso de que han salido (para dibujarlos). */
    @Override
    protected boolean triggerEvent(BlockState state, Level level, BlockPos pos, int id, int param) {
        BlockEntity be = level.getBlockEntity(pos);
        return be != null && be.triggerEvent(id, param);
    }
}
