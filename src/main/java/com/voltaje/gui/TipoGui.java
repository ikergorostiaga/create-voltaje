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
    SUPERORDENADOR("superordenador", List.of(new Hueco(116, 35, true)), 80, 35),
    // v0.16
    REPARADOR("reparador", List.of(new Hueco(56, 35, false), new Hueco(116, 35, true)), 80, 35),
    /** Hueco 0: frascos vacíos. Hueco 1: frascos de experiencia. Botones para guardar y sacar niveles. */
    BANCO_XP("banco_experiencia", List.of(new Hueco(134, 17, false), new Hueco(134, 53, true)), -1, -1),
    /** Hueco 0: el filtro. 1-9: lo recogido. */
    ASPIRADORA("aspiradora", junta(List.of(new Hueco(44, 35, false)), rejilla(98, true)), -1, -1),
    /** Arriba se elige el bloque con las flechas. */
    GENERADOR_BLOQUES("generador_bloques", rejilla(98, true), 72, 35),
    /** 0-3: ingredientes en orden. 4-6: frascos. 7-9: pociones hechas. */
    ALQUIMISTA("alquimista", junta(junta(
            List.of(new Hueco(30, 17, false), new Hueco(48, 17, false), new Hueco(66, 17, false), new Hueco(84, 17, false)),
            List.of(new Hueco(30, 53, false), new Hueco(48, 53, false), new Hueco(66, 53, false))),
            List.of(new Hueco(116, 53, true), new Hueco(134, 53, true), new Hueco(152, 53, true))), 89, 53),
    // v0.17
    /** Hueco 0: la caña (opcional). 1-9: lo pescado. */
    PESCADOR("pescador", junta(List.of(new Hueco(44, 35, false)), rejilla(98, true)), 66, 35),
    /** 0: el objeto encantado. 1: libros. 2-5: libros encantados. 6: el objeto ya limpio. */
    DESENCANTADOR("desencantador", List.of(new Hueco(44, 26, false), new Hueco(44, 44, false),
            new Hueco(98, 26, true), new Hueco(116, 26, true), new Hueco(98, 44, true), new Hueco(116, 44, true),
            new Hueco(148, 35, true)), 68, 35),
    /** 0: la jaula con el aldeano. 1-6: el pago. 7-12: lo comprado. Arriba se elige el trato con las flechas. */
    COMERCIANTE("comerciante", junta(junta(List.of(new Hueco(30, 17, false)),
            List.of(new Hueco(30, 35, false), new Hueco(48, 35, false), new Hueco(66, 35, false),
                    new Hueco(30, 53, false), new Hueco(48, 53, false), new Hueco(66, 53, false))),
            List.of(new Hueco(116, 35, true), new Hueco(134, 35, true), new Hueco(152, 35, true),
                    new Hueco(116, 53, true), new Hueco(134, 53, true), new Hueco(152, 53, true))), 89, 44),
    /** 9 muestras (vacío = todo). */
    IMPORTADOR_RED("importador_red", rejilla(62, false), -1, -1),
    /** 9 muestras y, a la derecha, cuántas mantener de cada una. */
    EXPORTADOR_RED("exportador_red", rejilla(30, false), -1, -1),
    /** 9 huecos para antorchas y faroles. */
    ILUMINADOR("iluminador", rejilla(62, false), -1, -1),
    // v0.18
    /** 0: el objeto. 1: el libro encantado. 2: el resultado. */
    YUNQUE_ELECTRICO("yunque_electrico", List.of(new Hueco(30, 35, false), new Hueco(56, 35, false), new Hueco(116, 35, true)), 80, 35),
    /** 0: frascos vacíos. 1-9: miel y panales. */
    APICULTOR("apicultor", junta(List.of(new Hueco(44, 35, false)), rejilla(98, true)), -1, -1),
    /** 0-8: cemento en polvo. 9-17: hormigón. Depósito de agua debajo de la flecha. */
    HORMIGONERA("hormigonera", junta(rejilla(30, false), rejilla(116, true)), 88, 35),
    /** 0-8: lo que entra. 9-17: lo compactado (o separado). Botón para cambiar de modo. */
    COMPACTADOR("compactador", junta(rejilla(30, false), rejilla(116, true)), 88, 35),
    /** 9 huecos para la amatista recogida. */
    CULTIVADOR_AMATISTA("cultivador_amatista", rejilla(62, true), -1, -1),
    // v0.19
    /** 0-8: lo que entra. 9-17: lo lavado, ahumado, fundido o embrujado. */
    VENTILADOR_ELECTRICO("ventilador_electrico", junta(rejilla(30, false), rejilla(116, true)), 88, 35),
    /** 0-8: lo que entra. 9-17: las planchas. */
    PRENSA_ELECTRICA("prensa_electrica", junta(rejilla(30, false), rejilla(116, true)), 88, 35),
    /** 0-8: los ingredientes. 9-17: el resultado. Depósito de líquido debajo de la flecha. */
    MEZCLADORA_ELECTRICA("mezcladora_electrica", junta(rejilla(30, false), rejilla(116, true)), 88, 35),
    /** 0: la herramienta. 1-9: lo que rompe. */
    ROMPEDOR("rompedor_bloques", junta(List.of(new Hueco(44, 35, false)), rejilla(98, true)), -1, -1),
    /** 9 huecos con los bloques que coloca. */
    COLOCADOR("colocador_bloques", rejilla(62, false), -1, -1),
    /** 0: el filtro (vacío = lo destruye todo). */
    PAPELERA("papelera_electrica", List.of(new Hueco(80, 35, false)), -1, -1),
    // v0.20
    /** Los 9 discos. A la derecha, qué suena y los botones. */
    EQUIPO_SONIDO("equipo_sonido", rejilla(30, false), -1, -1);

    /** Dónde se dibuja el depósito de líquido (x, y, ancho, alto), o null si no tiene. */
    public int[] tanque() {
        if (this == ALQUIMISTA)
            return new int[] { 116, 17, 54, 28 };
        if (this == HORMIGONERA || this == MEZCLADORA_ELECTRICA)
            return new int[] { 89, 54, 24, 16 };
        return this == FERMENTADOR ? new int[] { 116, 17, 18, 52 } : null;
    }

    /** Colores del líquido (oscuro y claro), cómo se llama y cuánto cabe. */
    public int[] colorTanque() {
        return this == ALQUIMISTA || this == HORMIGONERA || this == MEZCLADORA_ELECTRICA ? new int[] { 0xFF2F5FD0, 0xFF5C8CF0 }
                : new int[] { 0xFFB8C23A, 0xFFE4EE6A };
    }

    public String nombreTanque() {
        if (this == MEZCLADORA_ELECTRICA)
            return "Líquido";
        return this == ALQUIMISTA || this == HORMIGONERA ? "Agua" : "Biocombustible";
    }

    public int capacidadTanque() {
        return this == ALQUIMISTA || this == HORMIGONERA || this == MEZCLADORA_ELECTRICA ? 4000 : 8000;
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
        return this != TUBO_FILTRO && this != BANCO_XP;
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
