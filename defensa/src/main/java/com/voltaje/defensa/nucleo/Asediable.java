package com.voltaje.defensa.nucleo;

/** Un núcleo que los enemigos pueden atacar: el de las oleadas y el de la guerra de bases. */
public interface Asediable {

    /** Si ahora mismo lo están atacando. */
    boolean enCurso();

    void danar(int cuanto);
}
