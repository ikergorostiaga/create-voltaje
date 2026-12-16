package com.voltaje;

import net.minecraft.core.Direction;

/** Nombres de las direcciones en español, para los textos de las gafas. */
public class Direcciones {
    public static String nombre(Direction d) {
        return switch (d) {
            case NORTH -> "norte";
            case SOUTH -> "sur";
            case EAST -> "este";
            case WEST -> "oeste";
            case UP -> "arriba";
            case DOWN -> "abajo";
        };
    }
}
