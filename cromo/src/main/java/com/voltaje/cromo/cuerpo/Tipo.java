package com.voltaje.cromo.cuerpo;

/** La parte del cuerpo a la que va un implante. De algunas hay dos huecos. */
public enum Tipo {

    OJOS("Ojos"), PULMONES("Pulmones"), CORAZON("Corazón"), ESTOMAGO("Estómago"), SANGRE("Sangre"), PIEL("Piel"), COLUMNA("Columna"), PIERNAS("Piernas"),
    CEREBRO("Cerebro"), BRAZOS("Brazos"), ANTEBRAZO("Antebrazo");

    public final String nombre;

    Tipo(String nombre) {
        this.nombre = nombre;
    }
}
