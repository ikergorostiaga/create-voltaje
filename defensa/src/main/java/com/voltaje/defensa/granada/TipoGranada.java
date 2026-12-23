package com.voltaje.defensa.granada;

import java.util.function.Supplier;

import com.voltaje.defensa.DefensaItems;

import net.minecraft.world.item.Item;

/** Las cuatro granadas de mano. */
public enum TipoGranada {
    EXPLOSIVA(() -> DefensaItems.GRANADA_EXPLOSIVA.get()),
    CONGELANTE(() -> DefensaItems.GRANADA_CONGELANTE.get()),
    ELECTRICA(() -> DefensaItems.GRANADA_ELECTRICA.get()),
    GRAVEDAD(() -> DefensaItems.GRANADA_GRAVEDAD.get());

    private final Supplier<Item> objeto;

    TipoGranada(Supplier<Item> objeto) {
        this.objeto = objeto;
    }

    public Item objeto() {
        return objeto.get();
    }
}
