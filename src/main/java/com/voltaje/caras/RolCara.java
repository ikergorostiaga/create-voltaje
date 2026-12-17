package com.voltaje.caras;

/** Lo que hace cada cara de un bloque, con el color con el que se pinta en la pantalla de caras. */
public enum RolCara {
    SALIDA("Salida", 0xFFE07B28),
    ENTRADA("Entrada", 0xFF3D86D1),
    ENERGIA("Energía", 0xFFC9A227),
    NADA("Nada", 0xFF7A7A7A);

    public final String texto;
    public final int color;

    RolCara(String texto, int color) {
        this.texto = texto;
        this.color = color;
    }
}
