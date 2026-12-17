package com.voltaje.tubo;

import net.minecraft.util.StringRepresentable;

/** Lo que hace cada cara de un tubo. */
public enum ModoTubo implements StringRepresentable {
    /** No hay nada conectado (o el jugador la ha cerrado). */
    NADA("nada"),
    /** Unida a otro tubo, o a un inventario donde se meten cosas. */
    CONECTA("conecta"),
    /** Saca cosas del inventario de ese lado. */
    SACA("saca");

    private final String nombre;

    ModoTubo(String nombre) {
        this.nombre = nombre;
    }

    @Override
    public String getSerializedName() {
        return nombre;
    }
}
