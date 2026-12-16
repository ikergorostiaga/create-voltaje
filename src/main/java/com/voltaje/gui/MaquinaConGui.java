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

    /** Se llama cuando el jugador saca algo de un hueco de salida (el horno da la experiencia). */
    default void onSalidaRecogida(Player player) {
    }
}
