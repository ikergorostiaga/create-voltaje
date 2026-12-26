package com.voltaje.gigante;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

/** La forma de una máquina gigante, contada desde el bloque que manda: los huecos que llena y los que tienen que quedar libres. */
public interface Planta {

    List<BlockPos> piezas(Direction frente);

    default List<BlockPos> libres(Direction frente) {
        return List.of();
    }

    /** Las que solo llenan la mitad de abajo de su hueco. */
    default boolean media(BlockPos pieza, Direction frente) {
        return false;
    }

    /** Lo que se le dice al jugador si no cabe. */
    String pide();

    /** Un bloque de esas medidas, con el que manda en medio de la base. */
    static Planta caja(int ancho, int alto, String pide) {
        int r = ancho / 2;
        List<BlockPos> l = new java.util.ArrayList<>();
        for (int y = 0; y < alto; y++)
            for (int x = -r; x <= r; x++)
                for (int z = -r; z <= r; z++)
                    if (x != 0 || y != 0 || z != 0)
                        l.add(new BlockPos(x, y, z));
        List<BlockPos> piezas = List.copyOf(l);
        return new Planta() {
            @Override
            public List<BlockPos> piezas(Direction frente) {
                return piezas;
            }

            @Override
            public String pide() {
                return pide;
            }
        };
    }
}
