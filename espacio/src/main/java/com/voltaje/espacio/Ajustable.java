package com.voltaje.espacio;

import net.minecraft.world.entity.player.Player;

/** Lo que se puede cambiar desde su pantalla. */
public interface Ajustable {

    void ajustar(Player p, int campo, int valor);
}
