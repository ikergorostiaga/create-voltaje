package com.voltaje.planeta.desastre;

/** Los tres desastres. La fuerza va siempre de 1 a 5. */
public enum Tipo {
    TORNADO("Tornado", 0xB9C7D4, 2400),
    TERREMOTO("Terremoto", 0xF0A848, 1800),
    TSUNAMI("Tsunami", 0x46B0F0, 2400);

    /** Lo que miden las olas de cada fuerza, en bloques. */
    private static final int[] OLAS = { 4, 6, 9, 12, 16 };

    public final String nombre;
    public final int color;
    /** Con cuánto tiempo se ve venir, en ticks. */
    public final int aviso;

    Tipo(String nombre, int color, int aviso) {
        this.nombre = nombre;
        this.color = color;
        this.aviso = aviso;
    }

    /** EF3, magnitud 7, 9 bloques... */
    public String fuerza(int f) {
        return switch (this) {
            case TORNADO -> "EF" + f;
            case TERREMOTO -> "magnitud " + (4 + f);
            case TSUNAMI -> "ola de " + ola(f);
        };
    }

    public static int ola(int f) {
        return OLAS[Math.clamp(f, 1, 5) - 1];
    }

    public static Tipo de(int i) {
        return values()[Math.clamp(i, 0, values().length - 1)];
    }
}
