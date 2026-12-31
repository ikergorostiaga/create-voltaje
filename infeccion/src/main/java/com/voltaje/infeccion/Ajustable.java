package com.voltaje.infeccion;

import net.minecraft.world.entity.player.Player;

/** Una máquina que se cambia desde su pantalla. */
public interface Ajustable {

    void ajustar(Player p, int campo, int valor);
}
