package com.voltaje.espacio.gigante;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

/** Las formas de las máquinas gigantes. */
public final class Plantas {

    private Plantas() {
    }

    /** El terraformador: 3x3 de base y 7 de alto, contando la copa. La base es el bloque del centro. */
    public static final GiganteBlock.Planta TORRE = new GiganteBlock.Planta() {
        private final List<BlockPos> piezas = new ArrayList<>();

        {
            for (int y = 0; y < 7; y++)
                for (int x = -1; x <= 1; x++)
                    for (int z = -1; z <= 1; z++)
                        if (x != 0 || y != 0 || z != 0)
                            piezas.add(new BlockPos(x, y, z));
        }

        @Override
        public List<BlockPos> piezas(Direction frente) {
            return piezas;
        }

        @Override
        public String pide() {
            return "El terraformador necesita un hueco de 3x3 y 7 de alto";
        }
    };

    /** El portal estelar: un aro de pie de 7x7, con un escalón delante y otro detrás. El que manda es el del medio de abajo. */
    public static final GiganteBlock.Planta ARO = new GiganteBlock.Planta() {
        @Override
        public List<BlockPos> piezas(Direction frente) {
            List<BlockPos> l = new ArrayList<>();
            for (int u = -3; u <= 3; u++)
                for (int y = 0; y < 7; y++)
                    if ((u != 0 || y != 0) && !dentro(u, y) && Math.abs(u) + Math.abs(y - 3) < 6)
                        l.add(BlockPos.ZERO.relative(frente.getClockWise(), u).above(y));
            for (int u = -1; u <= 1; u++)
                for (int s = -1; s <= 1; s += 2)
                    l.add(BlockPos.ZERO.relative(frente.getClockWise(), u).relative(frente, s));
            return l;
        }

        @Override
        public List<BlockPos> libres(Direction frente) {
            List<BlockPos> l = new ArrayList<>();
            for (int u = -2; u <= 2; u++)
                for (int y = 1; y < 6; y++)
                    if (dentro(u, y))
                        l.add(BlockPos.ZERO.relative(frente.getClockWise(), u).above(y));
            return l;
        }

        private boolean dentro(int u, int y) {
            return Math.abs(u) <= 2 && Math.abs(y - 3) <= 2 && Math.abs(u) + Math.abs(y - 3) < 4;
        }

        /** Los escalones: están fuera del plano del aro. */
        @Override
        public boolean media(BlockPos d, Direction frente) {
            return d.get(frente.getAxis()) != 0;
        }

        @Override
        public String pide() {
            return "El portal necesita un hueco de 7 de ancho y 7 de alto, con sitio para un escalón a cada lado";
        }
    };
}
