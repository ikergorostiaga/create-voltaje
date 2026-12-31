package com.voltaje.feria.montana;

/** Los trozos de vía con los que se monta una montaña rusa, uno detrás de otro. */
public enum Pieza {

    RECTA("Recta", 1), SUBE("Subir", 1), BAJA("Bajar", 1), IZQUIERDA("Curva a la izquierda", 2), DERECHA("Curva a la derecha", 2), SUAVE_IZQUIERDA("Curva suave a la izquierda", 2),
    SUAVE_DERECHA("Curva suave a la derecha", 2), LOOPING("Looping", 7), SACACORCHOS("Sacacorchos", 7), CIERRE("Cerrar el circuito", 6);

    public final String nombre;
    /** Los tramos de vía que gasta. */
    public final int cuesta;

    Pieza(String nombre, int cuesta) {
        this.nombre = nombre;
        this.cuesta = cuesta;
    }

    public static Pieza de(int i) {
        return values()[Math.floorMod(i, values().length)];
    }

    /** -1 si gira a la izquierda, 1 si gira a la derecha y 0 si no gira. */
    public int lado() {
        return this == IZQUIERDA || this == SUAVE_IZQUIERDA ? -1 : this == DERECHA || this == SUAVE_DERECHA ? 1 : 0;
    }

    /** Las que solo se pueden poner cuando la vía va horizontal. */
    public boolean llana() {
        return this == LOOPING || this == SACACORCHOS;
    }
}
