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
    CARGADOR("cargador", List.of(new Hueco(80, 35, false)), -1, -1),
    COSECHADORA("cosechadora", rejilla(62, true), -1, -1),
    CRIADORA("criadora", rejilla(62, false), -1, -1),
    ESQUILADORA("esquiladora", junta(List.of(new Hueco(44, 26, false), new Hueco(44, 44, false)), rejilla(98, true)), -1, -1),
    TALADORA("taladora", junta(List.of(new Hueco(44, 17, false), new Hueco(44, 35, false), new Hueco(44, 53, false)), rejilla(98, true)), -1, -1),
    EXCAVADORA("excavadora", rejilla(62, true), -1, -1),
    TUBO_FILTRO("tubo_filtro", List.of(new Hueco(80, 35, false)), -1, -1),
    ENRIQUECEDORA("enriquecedora", List.of(new Hueco(56, 35, false), new Hueco(116, 35, true), new Hueco(134, 35, true)), 80, 35),
    MATADERO("matadero", rejilla(62, true), -1, -1),
    /** Huecos 0-8: ingredientes (derecha). 9-17: la receta, uno de cada (izquierda). 18: resultado. */
    AUTOCRAFTEO("autocrafteo", junta(junta(rejilla(116, false), rejilla(30, false)), List.of(new Hueco(94, 35, true))), -1, -1),
    INVERNADERO("invernadero", junta(List.of(new Hueco(44, 17, false), new Hueco(44, 35, false), new Hueco(44, 53, false)), rejilla(98, true)), 68, 35),
    RECICLADOR("reciclador", junta(List.of(new Hueco(44, 35, false)), rejilla(98, true)), 66, 35),
    HORNO_ARCO("horno_arco", List.of(new Hueco(56, 26, false), new Hueco(56, 44, false), new Hueco(116, 35, true)), 80, 35),
    CONGELADOR("congelador", junta(List.of(new Hueco(44, 35, false)), rejilla(98, true)), 66, 35),
    REPLICADOR("replicador", List.of(new Hueco(56, 35, false), new Hueco(116, 35, true)), 80, 35),
    ENCANTADORA("encantadora", List.of(new Hueco(34, 24, false), new Hueco(34, 48, false)), -1, -1),
    CLONADORA("clonadora", List.of(new Hueco(56, 35, false)), 80, 35),
    FERMENTADOR("fermentador", List.of(new Hueco(56, 35, false)), 80, 35),
    /** Hueco 0: plástico. Hueco 1: la pieza impresa. Arriba se elige la pieza con las flechas. */
    IMPRESORA("impresora_3d", List.of(new Hueco(70, 44, false), new Hueco(134, 44, true)), 100, 44),
    SUPERORDENADOR("superordenador", List.of(new Hueco(116, 35, true)), 80, 35);

    /** Dónde se dibuja el depósito de líquido (x, y, ancho, alto), o null si no tiene. */
    public int[] tanque() {
        return this == FERMENTADOR ? new int[] { 116, 17, 18, 52 } : null;
    }

    /** 9 huecos en un cuadrado de 3x3 que empieza en x (y=17). */
    private static List<Hueco> rejilla(int x, boolean salida) {
        java.util.ArrayList<Hueco> l = new java.util.ArrayList<>();
        for (int r = 0; r < 3; r++)
            for (int c = 0; c < 3; c++)
                l.add(new Hueco(x + 18 * c, 17 + 18 * r, salida));
        return l;
    }

    private static List<Hueco> junta(List<Hueco> a, List<Hueco> b) {
        java.util.ArrayList<Hueco> l = new java.util.ArrayList<>(a);
        l.addAll(b);
        return l;
    }

    /** Largo en píxeles de la flecha de progreso: la del horno y la trituradora es un poco más larga. */
    public int largoFlecha() {
        return this == HORNO || this == TRITURADORA ? 25 : 22;
    }

    /** Si enseña la barra de energía (el tubo con filtro no gasta). */
    public boolean tieneEnergia() {
        return this != TUBO_FILTRO;
    }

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

    /** Hasta qué hueco mete las cosas el mayúsculas + clic (el autocrafteo no las mete en la receta). */
    public int rapidas() {
        return this == AUTOCRAFTEO ? 9 : entradas();
    }

    public int entradas() {
        return (int) huecos.stream().filter(h -> !h.salida()).count();
    }
}
