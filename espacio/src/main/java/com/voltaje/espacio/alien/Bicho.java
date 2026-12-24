package com.voltaje.espacio.alien;

import net.minecraft.world.entity.Entity;

/** Los bichos de la Luna: no se atacan entre ellos y el ácido no les hace nada. */
public interface Bicho {

    static boolean es(Entity e) {
        return e instanceof Bicho;
    }
}
