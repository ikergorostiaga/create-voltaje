package com.voltaje.client.juegos;

import java.util.Random;

/** Uno de los juegos de la máquina recreativa. Va a 40 pasos por segundo. */
public abstract class Juego {

    /** Los pitidos de 8 bits. tono: 1 es lo normal; 2, una octava más arriba. */
    public interface Altavoz {
        void pitar(float tono, float volumen);
    }

    public static final Altavoz MUDO = (t, v) -> {
    };

    protected final Random azar = new Random();
    public Altavoz altavoz = MUDO;
    public int puntos = 0;
    public boolean fin = false;
    /** La muestra que se ve en el menú y en el mueble: sin los letreros que dicen qué apretar. */
    public boolean muestra = false;
    /** Pasos desde que empezó, y desde que acabó. */
    public int reloj = 0, acabado = 0;

    public abstract void empezar();

    protected abstract void paso(Mandos m);

    public abstract void pintar(Lienzo l);

    /** Cómo jugaría la máquina sola, para la pantalla del mueble cuando no hay nadie. */
    public abstract void sola(Mandos m);

    public final void avanzar(Mandos m) {
        reloj++;
        if (fin)
            acabado++;
        else
            paso(m);
    }

    protected void pitar(double tono) {
        altavoz.pitar((float) tono, 1);
    }

    protected void acabar() {
        if (fin)
            return;
        fin = true;
        altavoz.pitar(0.6f, 1);
        altavoz.pitar(0.5f, 1);
    }

    protected static String cifras(int n, int cuantas) {
        String s = Integer.toString(n);
        return "0".repeat(Math.max(0, cuantas - s.length())) + s;
    }

    /** La franja de arriba, con los puntos a la izquierda y otra cosa a la derecha. */
    protected void marcador(Lienzo l, String derecha) {
        l.caja(0, 0, Lienzo.ANCHO, 7, Lienzo.NOCHE);
        l.texto(cifras(puntos, 6), 1, 1, Lienzo.AMARILLO);
        l.texto(derecha, Lienzo.ANCHO - Lienzo.ancho(derecha) - 1, 1, Lienzo.CIAN);
    }

    protected void vidas(Lienzo l, int n) {
        for (int i = 0; i < n; i++) {
            int x = 40 + i * 6;
            l.punto(x, 2, Lienzo.ROJO);
            l.punto(x + 2, 2, Lienzo.ROJO);
            l.caja(x - 1, 3, 5, 1, Lienzo.ROJO);
            l.caja(x, 4, 3, 1, Lienzo.ROJO);
            l.punto(x + 1, 5, Lienzo.ROJO);
        }
    }
}
