package com.voltaje.feria.montana;

import java.util.ArrayList;
import java.util.List;

/**
 * Montañas rusas ya pensadas, para ponerlas de una vez. Se escriben con letras: R recta, S sube, B baja, I y D curvas cerradas, i y d curvas
 * suaves, L looping, C sacacorchos y X cerrar. Y delante de las que llevan motor: ^ cadena, ! impulso, _ freno y . nada.
 */
public enum Modelo {

    ORUGA("La Oruga", "Tranquila, para empezar", 0xFF6CC24A, "^SRRRRRB.DDBRRRSSRBBRRSDDR_X"),
    DRAGON("El Dragón", "Un looping y un sacacorchos", 0xFFE0503A, "^SRRRRRRRRRRB.ddddBBRRRSSLRCSBBSddddRR_RX"),
    COHETE("El Cohete", "Sale disparada y da tres vueltas", 0xFF8A5AE0, "!RRRRRR.SSRRRBBddddBBRRRSSLLRCSBRRRddddBS_RX");

    public final String nombre, texto;
    public final int color;
    private final String piezas;

    Modelo(String nombre, String texto, int color, String piezas) {
        this.nombre = nombre;
        this.texto = texto;
        this.color = color;
        this.piezas = piezas;
    }

    public List<Tramo> tramos() {
        return leer(piezas);
    }

    public static List<Tramo> leer(String piezas) {
        List<Tramo> r = new ArrayList<>();
        Motor m = Motor.NADA;
        for (char c : piezas.toCharArray())
            switch (c) {
                case '^' -> m = Motor.CADENA;
                case '!' -> m = Motor.IMPULSO;
                case '_' -> m = Motor.FRENO;
                case '.' -> m = Motor.NADA;
                default -> r.add(new Tramo(switch (c) {
                    case 'S' -> Pieza.SUBE;
                    case 'B' -> Pieza.BAJA;
                    case 'I' -> Pieza.IZQUIERDA;
                    case 'D' -> Pieza.DERECHA;
                    case 'i' -> Pieza.SUAVE_IZQUIERDA;
                    case 'd' -> Pieza.SUAVE_DERECHA;
                    case 'L' -> Pieza.LOOPING;
                    case 'C' -> Pieza.SACACORCHOS;
                    case 'X' -> Pieza.CIERRE;
                    default -> Pieza.RECTA;
                }, m));
            }
        return r;
    }

    /** Los tramos de vía que hacen falta para ponerla. */
    public int cuesta() {
        return tramos().stream().mapToInt(t -> t.pieza().cuesta).sum();
    }
}
