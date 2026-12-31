package com.voltaje.infeccion.bicho;

import net.minecraft.server.level.ServerLevel;

/** Uno de los suyos: no se atacan entre ellos ni se contagian. */
public interface Mutado {

    /** Le llega algo de cura (un jeringazo son 100). Dice si le ha hecho algo. */
    boolean recibirCura(ServerLevel l, float cuanta);

    /** De qué clase es, para las muestras: infectado, bestia, trepador, hinchado o mutante. */
    Cepa cepa();
}
