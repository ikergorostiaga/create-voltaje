package com.voltaje.caras;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/**
 * Bloques con una cara de salida que se puede elegir desde la pantalla de caras.
 * Al elegir la salida el bloque gira, para que el dibujo (borne, flecha...) siempre
 * apunte hacia donde sale de verdad.
 */
public interface ConCaras {

    /** Qué hace esa cara del bloque. */
    RolCara rol(BlockState state, Direction cara);

    /** Igual, pero mirando también el mundo (los tubos necesitan saber qué tienen al lado). */
    default RolCara rol(net.minecraft.world.level.BlockGetter level, BlockPos pos, BlockState state, Direction cara) {
        return rol(state, cara);
    }

    /** Si cada cara se cambia por separado (tubos) en vez de girar el bloque entero. */
    default boolean caraPorCara() {
        return false;
    }

    /** Para los bloques cara por cara: pasa esa cara al siguiente modo (o al anterior). Solo en el servidor. */
    default void ciclar(Level level, BlockPos pos, BlockState state, Direction cara, boolean atras) {
    }

    /** Explicación corta que sale debajo de las caras. */
    String explicacion();

    /** Si tiene una sola entrada, justo enfrente de la salida (entonces el clic derecho elige la entrada). */
    default boolean entradaUnica() {
        return true;
    }

    /** Cómo se llama cada rol en este bloque (la bomba dice "Aspira" y "Empuja"). */
    default String texto(RolCara rol) {
        return rol.texto;
    }

    default Direction salida(BlockState state) {
        return state.getValue(BlockStateProperties.FACING);
    }

    /** Gira el bloque para que la salida mire hacia esa cara. Solo se llama en el servidor. */
    default void ponerSalida(Level level, BlockPos pos, BlockState state, Direction salida) {
        level.setBlock(pos, state.setValue(BlockStateProperties.FACING, salida), Block.UPDATE_ALL);
        level.invalidateCapabilities(pos);
    }
}
