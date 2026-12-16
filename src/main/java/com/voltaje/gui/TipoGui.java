package com.voltaje.gui;

import java.util.List;

/**
 * Cómo es cada pantalla: dónde va cada hueco y si tiene flecha de progreso.
 * Las imágenes de fondo están en assets/voltaje/textures/gui/<nombre>.png
 */
public enum TipoGui {
    HORNO("horno_electrico", List.of(new Hueco(56, 35, false), new Hueco(116, 35, true)), 80, 35),
    TRITURADORA("trituradora", List.of(
            new Hueco(44, 35, false),
            new Hueco(98, 17, true), new Hueco(116, 17, true), new Hueco(134, 17, true),
            new Hueco(98, 35, true), new Hueco(116, 35, true), new Hueco(134, 35, true),
            new Hueco(98, 53, true), new Hueco(116, 53, true), new Hueco(134, 53, true)), 66, 35),
    BATERIA("bateria", List.of(new Hueco(80, 35, false)), -1, -1),
    TESLA("bobina_tesla", List.of(new Hueco(80, 35, false)), -1, -1);

    /** Un hueco para objetos. Los de salida no aceptan que el jugador meta cosas. */
    public record Hueco(int x, int y, boolean salida) {
    }

    public final String nombre;
    public final List<Hueco> huecos;
    /** Posición de la flecha de progreso (-1 si no tiene). */
    public final int flechaX, flechaY;

    TipoGui(String nombre, List<Hueco> huecos, int flechaX, int flechaY) {
        this.nombre = nombre;
        this.huecos = huecos;
        this.flechaX = flechaX;
        this.flechaY = flechaY;
    }

    public int entradas() {
        return (int) huecos.stream().filter(h -> !h.salida()).count();
    }
}
