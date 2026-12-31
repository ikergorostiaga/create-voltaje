package com.voltaje.cocina.carta;

/** Dónde se hace cada receta. */
public enum Puesto {

    ENCIMERA("Encimera", 0, 0),
    SARTEN("Sartén", 40, 1),
    OLLA("Olla", 40, 1),
    FREIDORA("Freidora", 50, 1),
    HORNO("Horno de pizza", 60, 1);

    public final String nombre;
    /** Lo que gasta por tick mientras hace algo. */
    public final int gasto;
    private final int fuego;

    Puesto(String nombre, int gasto, int fuego) {
        this.nombre = nombre;
        this.gasto = gasto;
        this.fuego = fuego;
    }

    public boolean fuego() {
        return fuego != 0;
    }
}
