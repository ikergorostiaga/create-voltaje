package com.voltaje.heroe.traje;

/** Los cuatro trajes, del que se hace con chatarra al que pesa una tonelada. */
public enum Modelo {
    CHATARRA("chatarra", "Traje de chatarra", 0x9A6A48, 0x6E7A80, 0xFFB04A, 120, 250_000, 0.75, 6, 2, 1, 1, "Hecho con lo que había por el taller. Un lanzallamas en vez de rayos, y vuela a trompicones"),
    CLASICO("clasico", "Traje Relámpago", 0xB81E24, 0xE8B030, 0x9AE8FF, 260, 1_000_000, 1.7, 11, 4, 4, 1, "El equilibrado: rápido, duro y con rayos en las dos manos"),
    SOMBRA("sombra", "Traje Sombra", 0x2A2838, 0x6A3AB8, 0xE05AFF, 180, 800_000, 2.1, 9, 7, 3, 1, "Ve a oscuras, y agachado nadie te encuentra. El más rápido"),
    COLOSO("coloso", "Traje Coloso", 0xA8282A, 0xD8A038, 0xFFE27A, 700, 3_000_000, 1.0, 20, 14, 4, 1.75f, "Enorme. Sus puñetazos mandan a cualquiera a volar y rompen la piedra");

    public static final Modelo[] TODOS = values();

    public final String id, nombre, cuenta;
    /** Los colores de fábrica: principal, secundario y luz. */
    public final int principal, secundario, luz;
    /** Lo que aguanta la chapa, lo que le cabe, los bloques por tick a tope, lo que quita el rayo y el puñetazo, y los módulos que le caben. */
    public final int chapa, capacidad, rayo, golpe, modulos;
    public final double rapidez;
    public final float talla;

    Modelo(String id, String nombre, int principal, int secundario, int luz, int chapa, int capacidad, double rapidez, int rayo, int golpe, int modulos, float talla, String cuenta) {
        this.id = id;
        this.nombre = nombre;
        this.principal = principal;
        this.secundario = secundario;
        this.luz = luz;
        this.chapa = chapa;
        this.capacidad = capacidad;
        this.rapidez = rapidez;
        this.rayo = rayo;
        this.golpe = golpe;
        this.modulos = modulos;
        this.talla = talla;
        this.cuenta = cuenta;
    }

    /** Los ticks que lleva arreglarlo entero. */
    public int acero() {
        return Math.max(4, chapa / 20);
    }
}
