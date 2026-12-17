package com.voltaje.gui;

import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.items.IItemHandlerModifiable;

/** Lo que necesita saber la pantalla de una máquina. */
public interface MaquinaConGui {
    int getEnergiaGui();

    int getCapacidadGui();

    default int getProgresoGui() {
        return 0;
    }

    default int getProgresoMaxGui() {
        return 0;
    }

    /** Los huecos de la máquina, en el mismo orden que en {@link TipoGui}. */
    IItemHandlerModifiable getItemsGui();

    /** Dos números más para pantallas especiales (la mesa de encantar: qué encantamiento y qué nivel). */
    default int getExtraGui(int i) {
        return 0;
    }

    /** Lo lleno que está su depósito, de 0 a 1000 (-1 si no tiene). */
    default int getTanqueGui() {
        return -1;
    }

    /** Un botón de la pantalla (solo en el servidor). */
    default void botonGui(Player player, int id) {
    }

    /** Se llama cuando el jugador saca algo de un hueco de salida (el horno da la experiencia). */
    default void onSalidaRecogida(Player player) {
    }
}
