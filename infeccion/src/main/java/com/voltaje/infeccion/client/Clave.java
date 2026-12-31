package com.voltaje.infeccion.client;

import net.minecraft.util.Mth;

/** Animaciones hechas de puntos: a tal tick, tal valor, y entre uno y otro se va con suavidad. */
final class Clave {

    private Clave() {
    }

    /** Por parejas: tick, valor, tick, valor... */
    static float de(float t, float... k) {
        if (t <= k[0])
            return k[1];
        for (int i = 2; i < k.length; i += 2)
            if (t < k[i]) {
                float a = (t - k[i - 2]) / (k[i] - k[i - 2]);
                return Mth.lerp(a * a * (3 - 2 * a), k[i - 1], k[i + 1]);
            }
        return k[k.length - 1];
    }
}
