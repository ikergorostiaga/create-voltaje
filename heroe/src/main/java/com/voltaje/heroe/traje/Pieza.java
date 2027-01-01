package com.voltaje.heroe.traje;

/** Las piezas del traje, en el orden en el que se montan: de los pies a la cara. */
public enum Pieza {
    BOTA_D(Miembro.PIERNA_D), BOTA_I(Miembro.PIERNA_I), ESPINILLA_D(Miembro.PIERNA_D), ESPINILLA_I(Miembro.PIERNA_I), MUSLO_D(Miembro.PIERNA_D), MUSLO_I(Miembro.PIERNA_I), CADERA(Miembro.CUERPO), ESPALDA(Miembro.CUERPO),
    TORSO(Miembro.CUERPO), HOMBRO_D(Miembro.BRAZO_D), HOMBRO_I(Miembro.BRAZO_I), ANTEBRAZO_D(Miembro.BRAZO_D), ANTEBRAZO_I(Miembro.BRAZO_I), GUANTE_D(Miembro.BRAZO_D), GUANTE_I(Miembro.BRAZO_I), CASCO(Miembro.CABEZA),
    ANTIFAZ(Miembro.CABEZA);

    /** De qué parte del cuerpo cuelga. */
    public enum Miembro {
        CABEZA, CUERPO, BRAZO_D, BRAZO_I, PIERNA_D, PIERNA_I
    }

    public static final Pieza[] TODAS = values();

    public final Miembro miembro;
    public final String id = name().toLowerCase(java.util.Locale.ROOT);

    Pieza(Miembro miembro) {
        this.miembro = miembro;
    }

    /** En qué momento del montaje (de 0 a 1) encaja. */
    public float encaja() {
        return (ordinal() + 1.6f) / (TODAS.length + 1.6f);
    }

    /** Lo que lleva hecho esta pieza cuando el montaje va por ahí: 0 aún no ha salido, 1 ya está puesta. */
    public float avance(float montaje) {
        float fin = encaja(), dura = 0.26f;
        return Math.clamp((montaje - (fin - dura)) / dura, 0, 1);
    }

    /** La última pieza que tapa ese miembro: cuando está, el cuerpo de debajo ya no se ve. */
    public static Pieza tapa(Miembro m) {
        return switch (m) {
            case CABEZA -> ANTIFAZ;
            case CUERPO -> TORSO;
            case BRAZO_D -> GUANTE_D;
            case BRAZO_I -> GUANTE_I;
            case PIERNA_D -> MUSLO_D;
            case PIERNA_I -> MUSLO_I;
        };
    }
}
