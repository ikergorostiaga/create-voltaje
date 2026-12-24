package com.voltaje.client.juegos;

import java.util.ArrayDeque;
import java.util.Iterator;

/** La serpiente: come manzanas y crece. Cada cierto tiempo sale una dorada que vale más, pero se va pronto. */
public final class Serpiente extends Juego {

    private static final int C = 24, F = 19, Y0 = 8;
    private final ArrayDeque<Integer> cuerpo = new ArrayDeque<>();
    private int dx, dy, quiereX, quiereY, cabeza, manzana, dorada, quedaDorada, comidas, crece, espera;

    @Override
    public void empezar() {
        cuerpo.clear();
        for (int i = 0; i < 4; i++)
            cuerpo.addFirst(casilla(6 + i, 9));
        cabeza = casilla(9, 9);
        dx = quiereX = 1;
        dy = quiereY = 0;
        dorada = -1;
        manzana = libre();
    }

    private static int casilla(int x, int y) {
        return y * C + x;
    }

    private int libre() {
        int k;
        do
            k = azar.nextInt(C * F);
        while (cuerpo.contains(k) || k == manzana || k == dorada);
        return k;
    }

    @Override
    protected void paso(Mandos m) {
        // no se puede dar la vuelta sobre sí misma
        if (m.izqYa && dx == 0)
            gira(-1, 0);
        else if (m.derYa && dx == 0)
            gira(1, 0);
        else if (m.arribaYa && dy == 0)
            gira(0, -1);
        else if (m.abajoYa && dy == 0)
            gira(0, 1);
        if (dorada >= 0 && --quedaDorada <= 0)
            dorada = -1;
        if (++espera < Math.max(3, 7 - comidas / 6))
            return;
        espera = 0;
        dx = quiereX;
        dy = quiereY;
        int x = cabeza % C + dx, y = cabeza / C + dy, k = casilla(x, y);
        if (x < 0 || y < 0 || x >= C || y >= F || cuerpo.contains(k) && k != cuerpo.peekLast()) {
            acabar();
            return;
        }
        if (crece > 0)
            crece--;
        else
            cuerpo.removeLast();
        cuerpo.addFirst(k);
        cabeza = k;
        if (k == manzana) {
            puntos += 10;
            crece++;
            comidas++;
            pitar(1.2 + comidas % 8 * 0.08);
            manzana = libre();
            if (comidas % 5 == 0) {
                dorada = libre();
                quedaDorada = 280;
            }
        } else if (k == dorada) {
            puntos += 50 + quedaDorada / 7;
            crece += 2;
            dorada = -1;
            pitar(1.5);
            pitar(2);
        }
    }

    private void gira(int x, int y) {
        quiereX = x;
        quiereY = y;
    }

    @Override
    public void sola(Mandos m) {
        m.soltarTodo();
        int meta = dorada >= 0 ? dorada : manzana, mejor = 0;
        double nota = 1e9;
        int[][] d = { { -1, 0 }, { 1, 0 }, { 0, -1 }, { 0, 1 } };
        for (int i = 0; i < 4; i++) {
            int x = cabeza % C + d[i][0], y = cabeza / C + d[i][1];
            if (x < 0 || y < 0 || x >= C || y >= F || cuerpo.contains(casilla(x, y)))
                continue;
            int salidas = 0;
            for (int[] e : d) {
                int a = x + e[0], b = y + e[1];
                if (a >= 0 && b >= 0 && a < C && b < F && !cuerpo.contains(casilla(a, b)))
                    salidas++;
            }
            double n = Math.abs(x - meta % C) + Math.abs(y - meta / C) + (salidas == 0 ? 100 : salidas == 1 ? 6 : 0);
            if (n < nota) {
                nota = n;
                mejor = i;
            }
        }
        switch (mejor) {
            case 0 -> m.izq(true);
            case 1 -> m.der(true);
            case 2 -> m.arriba(true);
            default -> m.abajo(true);
        }
    }

    @Override
    public void pintar(Lienzo l) {
        for (int y = 0; y < F; y++)
            for (int x = 0; x < C; x++)
                l.caja(x * 4, Y0 + y * 4, 4, 4, (x + y) % 2 == 0 ? Lienzo.BOSQUE : Lienzo.NEGRO);
        fruta(l, manzana, Lienzo.ROJO, Lienzo.ROSA);
        if (dorada >= 0 && (quedaDorada > 80 || reloj / 5 % 2 == 0))
            fruta(l, dorada, Lienzo.AMARILLO, Lienzo.BLANCO);
        int n = 0;
        Integer antes = null;
        for (Iterator<Integer> it = cuerpo.iterator(); it.hasNext(); n++) {
            int k = it.next(), x = k % C * 4, y = Y0 + k / C * 4;
            byte c = fin && reloj / 6 % 2 == 0 ? Lienzo.ROJO : n % 6 < 3 ? Lienzo.VERDE : Lienzo.LIMA;
            l.caja(x, y, 4, 4, c);
            l.punto(x + 1, y + 1, Lienzo.CREMA);
            // las curvas se redondean un poco
            if (antes == null) {
                boolean tumbada = dx != 0;
                l.punto(x + (tumbada ? dx > 0 ? 3 : 0 : 0), y + (tumbada ? 0 : dy > 0 ? 3 : 0), Lienzo.NEGRO);
                l.punto(x + (tumbada ? dx > 0 ? 3 : 0 : 3), y + (tumbada ? 3 : dy > 0 ? 3 : 0), Lienzo.NEGRO);
                l.punto(x + 1, y + 1, Lienzo.BLANCO);
                l.punto(x + (tumbada ? 1 : 2), y + (tumbada ? 2 : 1), Lienzo.BLANCO);
            }
            antes = k;
        }
        marcador(l, "LARGO " + cuerpo.size());
        l.caja(0, 7, Lienzo.ANCHO, 1, Lienzo.VERDE_O);
    }

    private static void fruta(Lienzo l, int k, byte c, byte brillo) {
        int x = k % C * 4, y = Y0 + k / C * 4;
        l.caja(x, y + 1, 4, 2, c);
        l.caja(x + 1, y + 1, 2, 3, c);
        l.punto(x + 1, y + 1, brillo);
        l.punto(x + 2, y, Lienzo.VERDE);
    }
}
