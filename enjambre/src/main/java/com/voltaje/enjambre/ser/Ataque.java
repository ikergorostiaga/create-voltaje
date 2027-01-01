package com.voltaje.enjambre.ser;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/** Los ataques que salen del cuerpo: lo que gastan de masa y lo que tardan en volver. */
public enum Ataque {
    PINCHOS(Habilidad.PINCHOS, 5, 50), TENTACULO(Habilidad.TENTACULO, 3, 40), MARTILLO(Habilidad.MARTILLO, 7, 60), NUBE(Habilidad.NUBE, 12, 140);

    public static final Ataque[] TODOS = values();

    public final Habilidad habilidad;
    public final float masa;
    public final int espera;

    Ataque(Habilidad h, float masa, int espera) {
        this.habilidad = h;
        this.masa = masa;
        this.espera = espera;
    }

    public MutableComponent texto() {
        return Component.translatable("habilidad.voltaje_enjambre." + habilidad.id);
    }
}
