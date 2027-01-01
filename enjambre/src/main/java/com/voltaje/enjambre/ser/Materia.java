package com.voltaje.enjambre.ser;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/** De qué está hecho lo que se absorbe. Cada materia abre habilidades distintas. El color es el de las piezas que se le quedan al cuerpo. */
public enum Materia {
    ALEACION("aleacion", 0x5CF0C8), PIEDRA("piedra", 0x9A9AA0), ORGANICO("organico", 0x86B84E), HIERRO("hierro", 0xE2DED6), COBRE("cobre", 0xE07E4C), CARBON("carbon", 0x44444E),
    REDSTONE("redstone", 0xF03020), ORO("oro", 0xFFD640), CRISTAL("cristal", 0xC294FF), SLIME("slime", 0x80E664), ACERO("acero", 0x8FA4BA), DIAMANTE("diamante", 0x62EEEE),
    OBSIDIANA("obsidiana", 0x5A3A90), FUEGO("fuego", 0xFF9228), ENDER("ender", 0x2AA890), NETHERITA("netherita", 0x7A626A);

    public static final Materia[] TODAS = values();

    public final String id;
    public final int color;

    Materia(String id, int color) {
        this.id = id;
        this.color = color;
    }

    public MutableComponent texto() {
        return Component.translatable("materia.voltaje_enjambre." + id);
    }

    public int bit() {
        return 1 << ordinal();
    }

    public static Materia de(String id) {
        for (Materia m : TODAS)
            if (m.id.equals(id))
                return m;
        return null;
    }
}
