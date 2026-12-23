package com.voltaje.accion;

/** Los vehículos que llevan su propia velocidad: la pista de aceleración no puede empujarlos como a los demás. */
public interface Acelerable {

    /** Un empujón hacia (x, z), una dirección de largo 1. Lo recibe quien lo mueve: el juego del que conduce. */
    void acelerar(double x, double z);

    /**
     * La velocidad que queda después de un empujón. Hacia atrás frena, y de lado no hace nada.
     *
     * @param yaw hacia dónde mira, en radianes
     */
    static float empujada(float velocidad, float yaw, double x, double z) {
        float hacia = (float) (-Math.sin(yaw) * x + Math.cos(yaw) * z);
        float nueva = velocidad + hacia * 0.12f;
        // no pasa de 1,1 bloques por tick, vaya hacia delante o hacia atrás
        return Math.abs(nueva) > 1.1f && Math.abs(nueva) > Math.abs(velocidad) ? velocidad : nueva;
    }
}
