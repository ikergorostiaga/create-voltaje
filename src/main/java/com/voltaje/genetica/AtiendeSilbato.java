package com.voltaje.genetica;

import net.minecraft.world.entity.player.Player;

/** Los bichos que vienen con el silbato: las quimeras y los que añadan otros mods. */
public interface AtiendeSilbato {

    /** Si es suyo y puede hacerle caso ahora. */
    boolean oye(Player p);

    /** Si le han dicho que se quede donde está. */
    boolean quieto();

    /** Que se quede ahí o que le siga. */
    void atender(Player p, boolean seQueda);

    /** Si puede aparecer donde está el que llama (los del agua, solo en el agua). */
    default boolean puedeVenir(Player p) {
        return true;
    }
}
