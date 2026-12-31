package com.voltaje.feria.montana;

import net.minecraft.util.Mth;

/**
 * Cómo se mueve el tren por la vía: la gravedad lo frena cuesta arriba y lo lanza cuesta abajo, y las cadenas, los impulsos y los frenos hacen
 * lo suyo. Corre igual en el servidor y en el juego de cada uno, que así lo ve moverse sin tirones.
 */
public final class Tren {

    /** Lo que separa un vagón del siguiente, y dónde se para el primero en la estación. */
    public static final double HUECO = 2.3, PARADA = Via.ESTACION - 1.6;
    public static final double GRAVEDAD = 0.03, CADENA = 0.24, IMPULSO = 1.3, FRENO = 0.35;
    /** En qué anda. */
    public static final int EMBARCA = 0, VIAJE = 1, LLEGA = 2;

    public final int vagones;
    /** Por dónde va la punta del primer vagón (sin dar la vuelta: crece y crece) y a cuántos bloques por tick. */
    public double s = PARADA, v = 0;
    public int estado = EMBARCA;
    /** En este tick, si lo ha movido una cadena o un impulso: gastan energía. */
    public boolean cadena, impulso;

    public Tren(int vagones) {
        this.vagones = vagones;
    }

    /** Dónde va el centro de ese vagón. */
    public double vagon(int i) {
        return s - 1 - i * HUECO;
    }

    public void salir() {
        estado = VIAJE;
        s = PARADA;
        v = 0.05;
    }

    public void volver() {
        estado = EMBARCA;
        s = PARADA;
        v = 0;
    }

    /** Un tick. Con luz, las cadenas y los impulsos funcionan. */
    public void tick(Via via, boolean luz) {
        cadena = impulso = false;
        if (estado == EMBARCA || via.puntos() < 3)
            return;
        double l = via.largo(), a = 0;
        boolean freno = false;
        for (int i = 0; i < vagones; i++) {
            Via.Punto p = via.en(vagon(i));
            a -= GRAVEDAD * p.f().y / vagones;
            cadena |= p.motor() == Motor.CADENA;
            impulso |= p.motor() == Motor.IMPULSO;
            freno |= p.motor() == Motor.FRENO;
        }
        v += a;
        v -= Math.signum(v) * Math.min(Math.abs(v), 0.00025 + v * v * 0.0012);
        if (cadena) {
            if (luz && v < CADENA)
                v = Math.min(CADENA, v + 0.03 + Math.max(0, -a));
            // aunque se vaya la luz, los trinquetes no lo dejan caer hacia atrás
            v = Math.max(v, 0);
        }
        if (impulso && luz && v < IMPULSO)
            v = Math.min(IMPULSO, v + 0.05);
        if (freno && v > FRENO)
            v = Math.max(FRENO, v - 0.06);
        // en la estación: para salir lo empujan las ruedas del andén, y al llegar lo paran en su sitio
        if (via.cerrada && s >= l - 0.5 && estado == VIAJE)
            estado = LLEGA;
        if (estado == LLEGA) {
            double queda = l + PARADA - s;
            if (queda <= 0.06) {
                volver();
                return;
            }
            v = Mth.clamp(v, Math.min(0.22, 0.03 + Math.sqrt(queda * 0.012)), Math.max(0.05, Math.sqrt(queda * 0.09)));
        } else if (s < Via.ESTACION + (vagones - 1) * HUECO + 1 && v < 0.24)
            v = Math.min(0.24, Math.max(v, 0) + 0.012);
        s += v;
    }
}
