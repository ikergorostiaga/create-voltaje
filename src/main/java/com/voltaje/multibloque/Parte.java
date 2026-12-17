package com.voltaje.multibloque;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/**
 * Las texturas "unidas" de los multibloques. Cada pared de un multibloque montado guarda en su estado en qué
 * parte de la estructura está (esquina, borde o centro en cada eje), y así su modelo dibuja solo el trozo de
 * marco que le toca: toda la estructura parece una sola máquina.
 * <p>
 * En cada eje la clase es 0 = el lado más bajo, 1 = en medio, 2 = el lado más alto, 3 = los dos (si la
 * estructura solo tiene un bloque de grosor). El índice es x + 4*y + 16*z; {@link #SUELTO} es sin montar.
 */
public final class Parte {

    public static final int SUELTO = 64;
    public static final IntegerProperty PARTE = IntegerProperty.create("parte", 0, SUELTO);

    private Parte() {
    }

    public static int clase(int v, int min, int max) {
        if (min == max)
            return 3;
        return v == min ? 0 : v == max ? 2 : 1;
    }

    public static int indice(BlockPos p, BlockPos min, BlockPos max) {
        return clase(p.getX(), min.getX(), max.getX()) + 4 * clase(p.getY(), min.getY(), max.getY())
                + 16 * clase(p.getZ(), min.getZ(), max.getZ());
    }

    /** Pone a cada bloque su trozo de la estructura (los que no tienen la propiedad se dejan como están). */
    public static void marcar(Level level, Iterable<BlockPos> bloques, BlockPos min, BlockPos max) {
        for (BlockPos p : bloques)
            poner(level, p, indice(p, min, max));
    }

    /** Vuelve a dejar los bloques como sueltos. */
    public static void soltar(Level level, Iterable<BlockPos> bloques) {
        for (BlockPos p : bloques)
            if (level.isLoaded(p))
                poner(level, p, SUELTO);
    }

    private static void poner(Level level, BlockPos p, int valor) {
        BlockState st = level.getBlockState(p);
        if (st.hasProperty(PARTE) && st.getValue(PARTE) != valor)
            level.setBlock(p, st.setValue(PARTE, valor), Block.UPDATE_CLIENTS);
    }
}
