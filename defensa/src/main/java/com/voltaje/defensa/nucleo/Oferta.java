package com.voltaje.defensa.nucleo;

import java.util.function.Supplier;

import com.voltaje.VoltajeItems;
import com.voltaje.defensa.DefensaItems;

import net.minecraft.world.item.Item;

/** Lo que vende la tienda del núcleo a cambio de chatarra de asedio. Los exclusivos solo salen aquí. */
public enum Oferta {
    BALAS(() -> DefensaItems.BALAS.get(), 16, 2, false),
    PROYECTILES(() -> DefensaItems.PROYECTIL_MORTERO.get(), 8, 3, false),
    PERFORANTES(() -> DefensaItems.BALA_PERFORANTE.get(), 8, 3, false),
    MISILES(() -> DefensaItems.MISIL.get(), 4, 4, false),
    OBUSES(() -> DefensaItems.OBUS.get(), 4, 4, false),
    G_EXPLOSIVA(() -> DefensaItems.GRANADA_EXPLOSIVA.get(), 4, 3, false),
    G_CONGELANTE(() -> DefensaItems.GRANADA_CONGELANTE.get(), 4, 3, false),
    G_ELECTRICA(() -> DefensaItems.GRANADA_ELECTRICA.get(), 4, 3, false),
    G_GRAVEDAD(() -> DefensaItems.GRANADA_GRAVEDAD.get(), 2, 4, false),
    DANO(() -> DefensaItems.MEJORA_DANO.get(), 1, 12, false),
    VELOCIDAD(() -> VoltajeItems.MEJORA_VELOCIDAD.get(), 1, 10, false),
    AREA(() -> VoltajeItems.MEJORA_AREA.get(), 1, 10, false),
    EFICIENCIA(() -> VoltajeItems.MEJORA_EFICIENCIA.get(), 1, 10, false),
    BALIZA(() -> DefensaItems.BALIZA_REFUERZOS.get(), 1, 8, true),
    PLACA(() -> DefensaItems.PLACA_NUCLEO.get(), 1, 20, true),
    MEDALLA(() -> DefensaItems.MEDALLA_DEFENSOR.get(), 1, 30, true);

    private final Supplier<? extends Item> objeto;
    public final int cuantos, precio;
    public final boolean exclusivo;

    Oferta(Supplier<? extends Item> objeto, int cuantos, int precio, boolean exclusivo) {
        this.objeto = objeto;
        this.cuantos = cuantos;
        this.precio = precio;
        this.exclusivo = exclusivo;
    }

    public Item objeto() {
        return objeto.get();
    }
}
