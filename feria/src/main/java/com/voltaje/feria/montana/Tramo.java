package com.voltaje.feria.montana;

/** Un trozo de vía puesto: qué pieza es y qué motor lleva. Se guarda en un solo número. */
public record Tramo(Pieza pieza, Motor motor) {

    public int numero() {
        return pieza.ordinal() * 8 + motor.ordinal();
    }

    public static Tramo de(int n) {
        return new Tramo(Pieza.de(n / 8), Motor.de(n % 8));
    }
}
