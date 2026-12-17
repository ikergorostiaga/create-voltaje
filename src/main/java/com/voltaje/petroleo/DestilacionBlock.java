package com.voltaje.petroleo;

import com.voltaje.VoltajeBlockEntityTypes;
import com.voltaje.generador.BloqueConBE;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** Base de la torre de destilación: las secciones van apiladas encima. */
public class DestilacionBlock extends BloqueConBE<DestilacionBlockEntity> {

    public DestilacionBlock(Properties properties) {
        super(properties, DestilacionBlockEntity.class, () -> VoltajeBlockEntityTypes.DESTILACION.get(), null);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()))
            withBlockEntityDo(level, pos, DestilacionBlockEntity::deshacer);
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
