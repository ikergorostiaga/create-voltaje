package com.voltaje.heroe.traje;

/** Lo que se le añade a un traje en la Plataforma de montaje. */
public enum Modulo {
    MISILES("misiles", "Módulo de micromisiles", "Seis misiles que salen de los hombros y persiguen a los monstruos que tengas delante"),
    UNIRRAYO("unirrayo", "Módulo de unirrayo", "El chorro de energía del pecho. Carga un segundo y arrasa con todo"),
    ESCUDO("escudo", "Módulo de escudo", "Agáchate en el suelo y sale un escudo de energía por delante"),
    TURBO("turbo", "Módulo turbo", "Vuela la mitad más rápido, hasta romper la barrera del sonido"),
    CENTINELA("centinela", "Módulo centinela", "Sal del traje y déjalo luchando solo, o que te siga"),
    REPARACION("reparacion", "Módulo de nanorreparación", "La chapa se arregla sola poco a poco, gastando energía");

    public static final Modulo[] TODOS = values();

    public final String id, nombre, cuenta;

    Modulo(String id, String nombre, String cuenta) {
        this.id = id;
        this.nombre = nombre;
        this.cuenta = cuenta;
    }

    public int bit() {
        return 1 << ordinal();
    }

    public String objeto() {
        return "modulo_" + id;
    }
}
