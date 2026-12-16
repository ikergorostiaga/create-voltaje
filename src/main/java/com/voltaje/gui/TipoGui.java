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
    TESLA("bobina_tesla", List.of(new Hueco(80, 35, false)), -1, -1),
    GENERADOR("generador_combustion", List.of(new Hueco(80, 53, false)), -1, -1, 81, 35),
    CARGADOR("cargador", List.of(new Hueco(80, 35, false)), -1, -1);

    /** Un hueco para objetos. Los de salida no aceptan que el jugador meta cosas. */
    public record Hueco(int x, int y, boolean salida) {
    }

    public final String nombre;
    public final List<Hueco> huecos;
    /** Posición de la flecha de progreso (-1 si no tiene). */
    public final int flechaX, flechaY;
    /** Posición de la llama del combustible (-1 si no tiene). */
    public final int llamaX, llamaY;

    TipoGui(String nombre, List<Hueco> huecos, int flechaX, int flechaY) {
        this(nombre, huecos, flechaX, flechaY, -1, -1);
    }

    TipoGui(String nombre, List<Hueco> huecos, int flechaX, int flechaY, int llamaX, int llamaY) {
        this.nombre = nombre;
        this.huecos = huecos;
        this.flechaX = flechaX;
        this.flechaY = flechaY;
        this.llamaX = llamaX;
        this.llamaY = llamaY;
    }

    public int entradas() {
        return (int) huecos.stream().filter(h -> !h.salida()).count();
    }
}
