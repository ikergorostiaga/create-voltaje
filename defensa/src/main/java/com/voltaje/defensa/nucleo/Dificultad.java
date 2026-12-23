package com.voltaje.defensa.nucleo;

/** El nivel que se elige en el núcleo: cuántos enemigos vienen, cuánta vida tienen y cuánto botín dejan. */
public enum Dificultad {
    FACIL("Fácil", 0.7f, 0.8f, 0.8f),
    NORMAL("Normal", 1f, 1f, 1f),
    DIFICIL("Difícil", 1.4f, 1.3f, 1.5f),
    PESADILLA("Pesadilla", 1.8f, 1.6f, 2.2f);

    public final String nombre;
    public final float enemigos, vida, botin;

    Dificultad(String nombre, float enemigos, float vida, float botin) {
        this.nombre = nombre;
        this.enemigos = enemigos;
        this.vida = vida;
        this.botin = botin;
    }

    public static Dificultad de(int i) {
        return values()[Math.floorMod(i, values().length)];
    }
}
