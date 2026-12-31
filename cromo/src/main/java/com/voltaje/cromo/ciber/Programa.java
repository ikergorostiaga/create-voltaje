package com.voltaje.cromo.ciber;

/** Lo que se lleva puesto en la red. Cada uno tiene cuatro niveles, y se mejoran en el sillón con los datos robados. */
public enum Programa {
    FILO("filo_datos", 0, 0), PULSO("pulso", 7, 5), SALTO("salto_paquete", 22, 14), PARCHE("parche", 45, 40);

    public static final int NIVELES = 4;
    /** Los datos que cuesta pasar al nivel 2, al 3 y al 4. */
    private static final int[] PRECIO = { 150, 400, 900 };

    public final String id;
    /** La memoria que gasta y los ticks que tarda en poderse usar otra vez. */
    public final int memoria, espera;

    Programa(String id, int memoria, int espera) {
        this.id = id;
        this.memoria = memoria;
        this.espera = espera;
    }

    public static int precio(int nivel) {
        return nivel < 0 || nivel >= PRECIO.length ? -1 : PRECIO[nivel];
    }

    /** El daño, los bloques que salta o la vida que cura, según el programa. */
    public int fuerza(int nivel) {
        int n = Math.clamp(nivel, 0, NIVELES - 1);
        return switch (this) {
            case FILO -> new int[] { 8, 11, 14, 18 }[n];
            case PULSO -> new int[] { 4, 5, 7, 9 }[n];
            case SALTO -> new int[] { 7, 9, 11, 14 }[n];
            case PARCHE -> new int[] { 6, 8, 10, 13 }[n];
        };
    }

    /** Qué pone en la ficha de cada uno. */
    public String efecto(int nivel) {
        int f = fuerza(nivel);
        return switch (this) {
            case FILO -> f + " de daño";
            case PULSO -> f + " de daño por disparo";
            case SALTO -> "hasta " + f + " bloques";
            case PARCHE -> "cura " + (f % 2 == 0 ? "" + f / 2 : f / 2 + ",5") + " corazones";
        };
    }
}
