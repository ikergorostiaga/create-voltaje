package com.voltaje.cromo.cuerpo;

import org.jetbrains.annotations.Nullable;

/** Los sitios del cuerpo donde cabe un implante. Sus nombres se guardan con la partida: no se cambian. */
public enum Hueco {

    OJO_DERECHO(Tipo.OJOS, "Ojo derecho"), OJO_IZQUIERDO(Tipo.OJOS, "Ojo izquierdo"),
    PULMONES(Tipo.PULMONES, "Pulmones"), CORAZON(Tipo.CORAZON, "Corazón"),
    ESTOMAGO(Tipo.ESTOMAGO, "Estómago"), SANGRE(Tipo.SANGRE, "Sangre"),
    PIEL_DENTRO(Tipo.PIEL, "Piel, por dentro"), PIEL_FUERA(Tipo.PIEL, "Piel, por fuera"),
    COLUMNA(Tipo.COLUMNA, "Columna"), PIERNAS(Tipo.PIERNAS, "Piernas"),
    CEREBRO(Tipo.CEREBRO, "Cerebro"), NERVIOS(Tipo.CEREBRO, "Sistema nervioso"),
    BRAZOS(Tipo.BRAZOS, "Brazos"), ANTEBRAZO(Tipo.ANTEBRAZO, "Antebrazo izquierdo");

    public final Tipo tipo;
    public final String nombre;

    Hueco(Tipo tipo, String nombre) {
        this.tipo = tipo;
        this.nombre = nombre;
    }

    @Nullable
    public static Hueco de(int n) {
        return n >= 0 && n < values().length ? values()[n] : null;
    }

    @Nullable
    public static Hueco de(String nombre) {
        for (Hueco h : values())
            if (h.name().equalsIgnoreCase(nombre))
                return h;
        return null;
    }
}
