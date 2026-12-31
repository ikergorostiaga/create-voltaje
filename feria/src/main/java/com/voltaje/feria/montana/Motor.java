package com.voltaje.feria.montana;

/** Lo que la vía le hace al tren en ese trozo. */
public enum Motor {

    NADA("Normal", 0xFF9AA4AC), CADENA("Cadena de subida", 0xFFFFC24A), IMPULSO("Impulso magnético", 0xFF46D8F0), FRENO("Freno", 0xFFFF5A4A);

    public final String nombre;
    public final int color;

    Motor(String nombre, int color) {
        this.nombre = nombre;
        this.color = color;
    }

    public static Motor de(int i) {
        return values()[Math.floorMod(i, values().length)];
    }
}
