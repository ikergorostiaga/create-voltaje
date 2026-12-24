package com.voltaje.client.juegos;

import java.util.function.Supplier;

/** Los juegos que trae la máquina, en el orden del menú (que es el de los récords que guarda). */
public enum Juegos {

    SERPIENTE("SERPIENTE", "Come manzanas y no te muerdas", "Flechas: girar", Serpiente::new),
    BLOQUES("BLOQUES", "Haz filas enteras antes de que se llene", "Flechas: mover · Espacio: girar · Intro: soltar", Bloques::new),
    LADRILLOS("LADRILLOS", "Rompe todos los ladrillos con la bola", "Flechas: mover · Espacio: sacar", Ladrillos::new),
    INVASORES("INVASORES", "Que no lleguen abajo los marcianos", "Flechas: mover · Espacio: disparar", Invasores::new),
    VUELO("AVIONETA", "Vuela entre los rascacielos", "Espacio: dar motor", Vuelo::new);

    public final String nombre, deQueVa, teclas;
    private final Supplier<Juego> crear;

    Juegos(String nombre, String deQueVa, String teclas, Supplier<Juego> crear) {
        this.nombre = nombre;
        this.deQueVa = deQueVa;
        this.teclas = teclas;
        this.crear = crear;
    }

    public Juego nuevo() {
        Juego j = crear.get();
        j.empezar();
        return j;
    }
}
