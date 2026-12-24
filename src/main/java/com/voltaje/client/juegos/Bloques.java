package com.voltaje.client.juegos;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Las piezas que caen: hay que hacer filas enteras. A gira, B la deja caer de golpe. */
public final class Bloques extends Juego {

    private static final int C = 10, F = 20, X0 = 28, Y0 = 2;
    /** Cada pieza en una caja de 4x4 (o 3x3): las casillas llenas de su primera postura. */
    private static final int[][][] PIEZAS = { { { 0, 1 }, { 1, 1 }, { 2, 1 }, { 3, 1 } }, { { 1, 0 }, { 2, 0 }, { 1, 1 }, { 2, 1 } }, { { 1, 0 }, { 0, 1 }, { 1, 1 }, { 2, 1 } }, { { 1, 0 }, { 2, 0 }, { 0, 1 }, { 1, 1 } },
            { { 0, 0 }, { 1, 0 }, { 1, 1 }, { 2, 1 } }, { { 0, 0 }, { 0, 1 }, { 1, 1 }, { 2, 1 } }, { { 2, 0 }, { 0, 1 }, { 1, 1 }, { 2, 1 } } };
    private static final byte[][] TONOS = { { Lienzo.BLANCO, Lienzo.CIAN, Lienzo.CIAN_O }, { Lienzo.CREMA, Lienzo.AMARILLO, Lienzo.NARANJA }, { Lienzo.ROSA, Lienzo.MORADO, Lienzo.MORADO_O },
            { Lienzo.LIMA, Lienzo.VERDE, Lienzo.VERDE_O }, { Lienzo.ROSA, Lienzo.ROJO, Lienzo.GRANATE }, { Lienzo.CIAN, Lienzo.AZUL, Lienzo.AZUL_O }, { Lienzo.AMARILLO, Lienzo.NARANJA, Lienzo.MARRON } };

    private final int[] tablero = new int[C * F];
    private final List<Integer> bolsa = new ArrayList<>();
    private int pieza, siguiente, giro, x, y, cae, filas, repite, apoyada, destello;
    private final boolean[] llenas = new boolean[F];
    /** Lo que ha pensado la máquina al jugar sola: a qué columna y con qué giro. */
    private int planX = -9, planGiro;

    @Override
    public void empezar() {
        siguiente = saca();
        nueva();
    }

    private int saca() {
        if (bolsa.isEmpty()) {
            for (int i = 0; i < 7; i++)
                bolsa.add(i);
            Collections.shuffle(bolsa, azar);
        }
        return bolsa.remove(bolsa.size() - 1);
    }

    private void nueva() {
        pieza = siguiente;
        siguiente = saca();
        giro = 0;
        x = 3;
        y = 0;
        cae = apoyada = 0;
        planX = -9;
        if (choca(x, y, giro))
            acabar();
    }

    private int nivel() {
        return 1 + filas / 10;
    }

    /** La casilla i de la pieza, girada. */
    private static int[] casilla(int pieza, int giro, int i) {
        int[] c = PIEZAS[pieza][i];
        if (pieza == 1)
            return c;
        int n = pieza == 0 ? 3 : 2, a = c[0], b = c[1];
        for (int k = 0; k < giro; k++) {
            int t = a;
            a = n - b;
            b = t;
        }
        return new int[] { a, b };
    }

    private boolean choca(int px, int py, int g) {
        for (int i = 0; i < 4; i++) {
            int[] c = casilla(pieza, g, i);
            int a = px + c[0], b = py + c[1];
            if (a < 0 || a >= C || b >= F || b >= 0 && tablero[b * C + a] != 0)
                return true;
        }
        return false;
    }

    private void girar() {
        int g = (giro + 1) % 4;
        for (int[] d : new int[][] { { 0, 0 }, { -1, 0 }, { 1, 0 }, { 0, -1 }, { -2, 0 }, { 2, 0 } })
            if (!choca(x + d[0], y + d[1], g)) {
                x += d[0];
                y += d[1];
                giro = g;
                apoyada = 0;
                pitar(1.3);
                return;
            }
    }

    private void mover(int d) {
        if (!choca(x + d, y, giro)) {
            x += d;
            apoyada = 0;
        }
    }

    private int fondo() {
        int b = y;
        while (!choca(x, b + 1, giro))
            b++;
        return b;
    }

    @Override
    protected void paso(Mandos m) {
        if (destello > 0) {
            if (--destello == 0)
                quitarFilas();
            return;
        }
        if (m.aYa || m.arribaYa)
            girar();
        if (m.izqYa)
            mover(-1);
        if (m.derYa)
            mover(1);
        // al dejarlo pulsado, espera un poco y luego sigue deprisa
        repite = m.izq || m.der ? repite + 1 : 0;
        if (repite > 8 && repite % 2 == 0)
            mover(m.izq ? -1 : 1);
        if (m.bYa) {
            int b = fondo();
            puntos += (b - y) * 2;
            y = b;
            fijar();
            return;
        }
        int ritmo = Math.max(2, 32 - 3 * nivel());
        if (m.abajo)
            ritmo = 2;
        if (choca(x, y + 1, giro)) {
            if (++apoyada > 16)
                fijar();
        } else if (++cae >= ritmo) {
            cae = 0;
            y++;
            if (m.abajo)
                puntos++;
        }
    }

    private void fijar() {
        for (int i = 0; i < 4; i++) {
            int[] c = casilla(pieza, giro, i);
            if (y + c[1] >= 0)
                tablero[(y + c[1]) * C + x + c[0]] = pieza + 1;
        }
        int n = 0;
        for (int f = 0; f < F; f++) {
            llenas[f] = true;
            for (int c = 0; c < C; c++)
                llenas[f] &= tablero[f * C + c] != 0;
            if (llenas[f])
                n++;
        }
        if (n > 0) {
            puntos += new int[] { 0, 100, 300, 500, 800 }[n] * nivel();
            filas += n;
            destello = 14;
            for (int i = 0; i < n; i++)
                pitar(1 + i * 0.25);
        } else {
            pitar(0.7);
            nueva();
        }
    }

    private void quitarFilas() {
        int b = F - 1;
        for (int f = F - 1; f >= 0; f--)
            if (!llenas[f]) {
                System.arraycopy(tablero, f * C, tablero, b * C, C);
                b--;
            }
        for (; b >= 0; b--)
            java.util.Arrays.fill(tablero, b * C, b * C + C, 0);
        nueva();
    }

    /** Prueba todas las posturas y se queda con la que deja menos huecos y la pila más baja. */
    @Override
    public void sola(Mandos m) {
        m.soltarTodo();
        if (destello > 0 || fin)
            return;
        if (planX == -9) {
            double nota = -1e9;
            for (int g = 0; g < 4; g++)
                for (int a = -2; a < C; a++) {
                    if (choca(a, 0, g))
                        continue;
                    int b = 0;
                    while (!choca(a, b + 1, g))
                        b++;
                    double n = valorar(a, b, g);
                    if (n > nota) {
                        nota = n;
                        planX = a;
                        planGiro = g;
                    }
                }
        }
        if (reloj % 5 != 0)
            return;
        if (giro != planGiro)
            m.a(true);
        else if (x < planX)
            m.der(true);
        else if (x > planX)
            m.izq(true);
        else
            m.abajo(true);
    }

    private double valorar(int a, int b, int g) {
        int[] t = tablero.clone();
        for (int i = 0; i < 4; i++) {
            int[] c = casilla(pieza, g, i);
            t[(b + c[1]) * C + a + c[0]] = 1;
        }
        double n = 0;
        int antes = -1;
        for (int c = 0; c < C; c++) {
            int alto = 0, huecos = 0;
            for (int f = 0; f < F; f++)
                if (t[f * C + c] != 0)
                    alto = Math.max(alto, F - f);
                else if (alto > 0)
                    huecos++;
            n -= alto * 0.5 + huecos * 3.5 + (antes < 0 ? 0 : Math.abs(alto - antes) * 0.4);
            antes = alto;
        }
        for (int f = 0; f < F; f++) {
            boolean llena = true;
            for (int c = 0; c < C; c++)
                llena &= t[f * C + c] != 0;
            if (llena)
                n += 6;
        }
        return n;
    }

    @Override
    public void pintar(Lienzo l) {
        l.limpiar(Lienzo.NEGRO);
        for (int i = 0; i < 40; i++)
            l.punto((i * 37 + reloj / (6 + i % 3)) % Lienzo.ANCHO, i * 53 % Lienzo.ALTO, i % 4 == 0 ? Lienzo.GRIS_O : Lienzo.NOCHE);
        l.marco(X0 - 1, Y0 - 1, C * 4 + 2, F * 4 + 2, Lienzo.GRIS);
        l.caja(X0, Y0, C * 4, F * 4, Lienzo.NEGRO);
        for (int f = 0; f < F; f++)
            for (int c = 0; c < C; c++) {
                int k = tablero[f * C + c];
                if (k == 0)
                    l.punto(X0 + c * 4, Y0 + f * 4, Lienzo.NOCHE);
                else if (destello > 0 && llenas[f] && destello / 3 % 2 == 0)
                    l.caja(X0 + c * 4, Y0 + f * 4, 4, 4, Lienzo.BLANCO);
                else
                    cuadro(l, X0 + c * 4, Y0 + f * 4, fin ? new byte[] { Lienzo.CLARO, Lienzo.GRIS, Lienzo.GRIS_O } : TONOS[k - 1]);
            }
        if (destello == 0 && !fin) {
            int b = fondo();
            for (int i = 0; i < 4; i++) {
                int[] c = casilla(pieza, giro, i);
                l.marco(X0 + (x + c[0]) * 4, Y0 + (b + c[1]) * 4, 4, 4, Lienzo.GRIS_O);
            }
            for (int i = 0; i < 4; i++) {
                int[] c = casilla(pieza, giro, i);
                if (y + c[1] >= 0)
                    cuadro(l, X0 + (x + c[0]) * 4, Y0 + (y + c[1]) * 4, TONOS[pieza]);
            }
        }
        l.texto("PUNTOS", 1, 3, Lienzo.CIAN);
        l.texto(cifras(puntos, 6), 1, 10, Lienzo.AMARILLO);
        l.texto("FILAS", 1, 24, Lienzo.CIAN);
        l.texto(cifras(filas, 3), 1, 31, Lienzo.BLANCO);
        l.texto("NIVEL", 1, 45, Lienzo.CIAN);
        l.texto(cifras(nivel(), 2), 1, 52, Lienzo.BLANCO);
        l.texto("LUEGO", 73, 3, Lienzo.CIAN);
        l.marco(73, 10, 20, 14, Lienzo.GRIS_O);
        for (int i = 0; i < 4; i++) {
            int[] c = PIEZAS[siguiente][i];
            cuadro(l, 75 + c[0] * 4 + (siguiente == 0 ? 0 : siguiente == 1 ? 0 : 2), 13 + c[1] * 4 - (siguiente == 0 ? 2 : 0), TONOS[siguiente]);
        }
    }

    private static void cuadro(Lienzo l, int x, int y, byte[] t) {
        l.bloque(x, y, 4, 4, t[0], t[1], t[2]);
    }
}
