package com.voltaje.defensa.guerra;

import net.minecraft.world.BossEvent.BossBarColor;

/** Los colores de los equipos: los mismos que pueden tener las barras de arriba de la pantalla. */
public enum ColorEquipo {
    AZUL("Azul", 0x3FA9FF, BossBarColor.BLUE),
    ROJO("Rojo", 0xFF4632, BossBarColor.RED),
    VERDE("Verde", 0x5CE65C, BossBarColor.GREEN),
    AMARILLO("Amarillo", 0xFFD23C, BossBarColor.YELLOW),
    MORADO("Morado", 0xB06CFF, BossBarColor.PURPLE),
    ROSA("Rosa", 0xFF7AC8, BossBarColor.PINK),
    BLANCO("Blanco", 0xEDF2F7, BossBarColor.WHITE);

    public final String nombre;
    /** Sin transparencia: 0xRRGGBB. */
    public final int color;
    public final BossBarColor barra;

    ColorEquipo(String nombre, int color, BossBarColor barra) {
        this.nombre = nombre;
        this.color = color;
        this.barra = barra;
    }

    public static ColorEquipo de(int i) {
        return values()[Math.floorMod(i, values().length)];
    }

    public float r() {
        return (color >> 16 & 255) / 255f;
    }

    public float g() {
        return (color >> 8 & 255) / 255f;
    }

    public float b() {
        return (color & 255) / 255f;
    }
}
