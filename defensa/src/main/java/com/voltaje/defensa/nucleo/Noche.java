package com.voltaje.defensa.nucleo;

import net.minecraft.util.RandomSource;

/** Algunas oleadas traen algo más que enemigos. Se sabe de antemano, para poder prepararse. */
public enum Noche {
    NORMAL("Noche normal", "Normal", "Sin sorpresas", 1f, 1f, 0xFF8FA8C0),
    NIEBLA("Noche de niebla", "Niebla", "Se ve poco y las torretas alcanzan un 40% menos", 1f, 1.5f, 0xFFC8D4DC),
    METEORITOS("Lluvia de meteoritos", "Meteoritos", "Caen meteoritos alrededor del núcleo; dejan chatarra", 1f, 1.5f, 0xFFFF9A40),
    LUNA_ROJA("Luna roja", "Luna roja", "Viene el doble de enemigos", 2f, 2f, 0xFFFF5A4A),
    OVNIS("Invasión ovni", "Ovnis", "Vienen platillos volantes y marcianos en vez de monstruos, y desde la oleada 8 la nave nodriza", 0.7f, 1.5f, 0xFF6CFF9A),
    PIRATAS("Noche pirata", "Piratas", "Llegan barcos por el mar, disparan sus cañones y lanzan piratas por los aires; desde la oleada 8 viene el galeón", 0.6f, 1.5f, 0xFFE8C060);

    /** Desde qué oleada puede haberlas, y cuánto alcanzan las torretas con niebla. */
    public static final int DESDE = 3, DESDE_OVNIS = 5, DESDE_PIRATAS = 4;
    public static final float ALCANCE_NIEBLA = 0.6f;

    public final String nombre, corto, que;
    public final float enemigos, botin;
    public final int color;

    Noche(String nombre, String corto, String que, float enemigos, float botin, int color) {
        this.nombre = nombre;
        this.corto = corto;
        this.que = que;
        this.enemigos = enemigos;
        this.botin = botin;
        this.color = color;
    }

    public static Noche de(int i) {
        return values()[Math.floorMod(i, values().length)];
    }

    /** La que toca en esa oleada: tres de cada diez son especiales. Junto al mar (o a un buen lago), una de cada seis más es pirata. */
    public static Noche sortear(int oleada, boolean mar, RandomSource azar) {
        if (mar && oleada >= DESDE_PIRATAS && azar.nextInt(6) == 0)
            return PIRATAS;
        return oleada < DESDE || azar.nextFloat() > 0.3f ? NORMAL : values()[1 + azar.nextInt(oleada < DESDE_OVNIS ? 3 : 4)];
    }

    /** Las que traen sus propios enemigos en vez de los monstruos de siempre. */
    public boolean propia() {
        return this == OVNIS || this == PIRATAS;
    }
}
