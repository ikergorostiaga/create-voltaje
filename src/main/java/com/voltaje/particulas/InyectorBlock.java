package com.voltaje.particulas;

import com.voltaje.VoltajeBlockEntityTypes;
import com.voltaje.generador.BloqueConBE;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** Inyector del acelerador: el controlador, que va metido en el anillo de imanes. */
public class InyectorBlock extends BloqueConBE<AceleradorParticulasBlockEntity> {

    public InyectorBlock(Properties properties) {
        super(properties, AceleradorParticulasBlockEntity.class, () -> VoltajeBlockEntityTypes.ACELERADOR_PARTICULAS.get(), null);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()))
            withBlockEntityDo(level, pos, AceleradorParticulasBlockEntity::deshacer);
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
