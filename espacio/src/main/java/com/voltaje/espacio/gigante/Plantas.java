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
}
