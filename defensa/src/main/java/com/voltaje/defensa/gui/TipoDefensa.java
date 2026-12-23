package com.voltaje.defensa.gui;

import java.util.List;

/**
 * Cómo es cada pantalla de este mod: dónde va cada hueco, la flecha y el depósito.
 * Las imágenes de fondo están en assets/voltaje_defensa/textures/gui/<nombre>.png
 */
public enum TipoDefensa {
    AMETRALLADORA("torreta_ametralladora", List.of(new Hueco(36, 35, false)), -1, -1),
    LANZALLAMAS("torreta_lanzallamas", List.of(), -1, -1),
    MORTERO("torreta_mortero", List.of(new Hueco(36, 35, false)), -1, -1),
    CRIOGENICA("torreta_criogenica", List.of(), -1, -1),
    ANTIAEREA("torreta_antiaerea", List.of(new Hueco(36, 35, false)), -1, -1),
    /** 0-3: materiales. 4-5: la munición hecha. Arriba se elige qué fabrica. */
    FABRICA("fabrica_municion", List.of(new Hueco(44, 35, false), new Hueco(62, 35, false), new Hueco(44, 53, false),
            new Hueco(62, 53, false), new Hueco(122, 44, true), new Hueco(140, 44, true)), 88, 44);

    /** Un hueco para objetos. Los de salida no aceptan que el jugador meta cosas. */
    public record Hueco(int x, int y, boolean salida) {
    }

    public final String nombre;
    public final List<Hueco> huecos;
    /** Posición de la flecha de progreso (-1 si no tiene). */
    public final int flechaX, flechaY;

    TipoDefensa(String nombre, List<Hueco> huecos, int flechaX, int flechaY) {
        this.nombre = nombre;
        this.huecos = huecos;
        this.flechaX = flechaX;
        this.flechaY = flechaY;
    }

    /** Si es la pantalla de una torreta (con sus botones de objetivo y encendido). */
    public boolean esTorreta() {
        return this != FABRICA;
    }

    /** Dónde se dibuja el depósito de líquido (x, y, ancho, alto), o null si no tiene. */
    public int[] tanque() {
        return this == LANZALLAMAS ? new int[] { 35, 17, 18, 52 } : null;
    }

    public int entradas() {
        return (int) huecos.stream().filter(h -> !h.salida()).count();
    }
}
