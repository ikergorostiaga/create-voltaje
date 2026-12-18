package com.voltaje.cohete;

import com.voltaje.VoltajeBlockEntityTypes;
import com.voltaje.generador.BloqueConBE;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** El bloque de la antena de satélite: al quitarla, deja libre su satélite para otra antena. */
public class AntenaSateliteBlock extends BloqueConBE<AntenaSateliteBlockEntity> {

    public AntenaSateliteBlock(Properties properties) {
        super(properties, AntenaSateliteBlockEntity.class, () -> VoltajeBlockEntityTypes.ANTENA_SATELITE.get(),
                Block.box(1, 0, 1, 15, 15, 15));
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level instanceof ServerLevel server)
            SatelitesData.get(server.getServer()).quitar(level, pos);
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
