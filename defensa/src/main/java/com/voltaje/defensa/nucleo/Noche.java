package com.voltaje.defensa.nucleo;

import net.minecraft.util.RandomSource;

/** Algunas oleadas traen algo más que enemigos. Se sabe de antemano, para poder prepararse. */
public enum Noche {
    NORMAL("Noche normal", "Sin sorpresas", 1f, 1f, 0xFF8FA8C0),
    NIEBLA("Noche de niebla", "Se ve poco y las torretas alcanzan un 40% menos", 1f, 1.5f, 0xFFC8D4DC),
    METEORITOS("Lluvia de meteoritos", "Caen meteoritos alrededor del núcleo; dejan chatarra", 1f, 1.5f, 0xFFFF9A40),
    LUNA_ROJA("Luna roja", "Viene el doble de enemigos", 2f, 2f, 0xFFFF5A4A);

    /** Desde qué oleada puede haberlas, y cuánto alcanzan las torretas con niebla. */
    public static final int DESDE = 3;
    public static final float ALCANCE_NIEBLA = 0.6f;

    public final String nombre, que;
    public final float enemigos, botin;
    public final int color;

    Noche(String nombre, String que, float enemigos, float botin, int color) {
        this.nombre = nombre;
        this.que = que;
        this.enemigos = enemigos;
        this.botin = botin;
        this.color = color;
    }

    public static Noche de(int i) {
        return values()[Math.floorMod(i, values().length)];
    }

    /** La que toca en esa oleada: tres de cada diez son especiales. */
    public static Noche sortear(int oleada, RandomSource azar) {
        return oleada < DESDE || azar.nextFloat() > 0.3f ? NORMAL : values()[1 + azar.nextInt(3)];
    }
}
