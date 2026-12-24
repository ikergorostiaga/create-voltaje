package com.voltaje.client.juegos;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/** Los marcianos bajan en formación: hay que acabar con ellos antes de que lleguen abajo. Los escudos aguantan un rato. */
public final class Invasores extends Juego {

    private static final int C = 8, F = 4, NAVE_Y = 77;
    private static final String[][] BICHOS = {
            { "..##..", ".####.", "##..##", "######", ".#..#.", "#.##.#" }, { "..##..", ".####.", "##..##", "######", "#.##.#", ".#..#." },
            { "#....#", ".####.", "#.##.#", "######", "#.##.#", ".#..#." }, { "#....#", "######", "#.##.#", "######", ".#..#.", "#....#" },
            { ".####.", "######", "#.##.#", "######", ".#..#.", "##..##" }, { ".####.", "######", "#.##.#", "######", ".#..#.", "..##.." } };
    private static final String[] NAVE = { "...a...", "..aba..", ".aaaaa.", "accacca" }, OVNI = { "...####...", ".##o##o##.", "##########", "..#....#.." }, PUM = { "#..#.#", ".#..#.", "..##..", ".#.##.", "#.#..#" };

    private final boolean[] vivos = new boolean[C * F];
    private final List<double[]> balas = new ArrayList<>(), bombas = new ArrayList<>(), pums = new ArrayList<>();
    private final boolean[] escudos = new boolean[96 * 8];
    private double nave, ovni, bx, by;
    private int vidas, oleada, sentido, paso, quieta, tocada, espera;

    @Override
    public void empezar() {
        vidas = 3;
        oleada = 0;
        nave = 48;
        otra();
    }

    private void otra() {
        oleada++;
        java.util.Arrays.fill(vivos, true);
        bx = 8;
        by = 14 + Math.min(4, oleada - 1) * 3;
        sentido = 1;
        ovni = -99;
        bombas.clear();
        balas.clear();
        for (int e = 0; e < 4; e++)
            for (int y = 0; y < 6; y++)
                for (int x = 0; x < 12; x++)
                    escudos[y * 96 + 8 + e * 23 + x] = !(y == 0 && (x < 2 || x > 9) || y > 3 && x > 3 && x < 8);
    }

    private int quedan() {
        int n = 0;
        for (boolean v : vivos)
            if (v)
                n++;
        return n;
    }

    @Override
    protected void paso(Mandos m) {
        pums.removeIf(p -> reloj > p[2]);
        if (tocada > 0) {
            if (--tocada == 0 && vidas <= 0)
                acabar();
            return;
        }
        if (m.izq != m.der)
            nave = Math.clamp(nave + (m.izq ? -1 : 1), 4, 92);
        if (espera > 0)
            espera--;
        if ((m.a || m.b || m.arriba) && espera == 0 && balas.size() < 2) {
            balas.add(new double[] { nave, NAVE_Y - 2 });
            espera = 12;
            pitar(1.9);
        }
        mover();
        disparos();
        // de vez en cuando pasa un ovni por arriba
        if (ovni < -20 && azar.nextInt(900) == 0)
            ovni = -12;
        if (ovni >= -20) {
            ovni += 0.45;
            if (ovni > 108)
                ovni = -99;
            if (reloj % 12 == 0)
                altavoz.pitar(reloj % 24 == 0 ? 0.9f : 1.1f, 0.4f);
        }
        if (quedan() == 0) {
            puntos += 100;
            pitar(1.5);
            pitar(2);
            otra();
        }
    }

    private void mover() {
        int n = quedan();
        // cuantos menos quedan, más corren
        if (++quieta < Math.max(2, n - oleada * 2))
            return;
        quieta = 0;
        paso++;
        altavoz.pitar(new float[] { 0.6f, 0.56f, 0.53f, 0.5f }[paso % 4], 0.6f);
        double izq = 99, der = 0, abajo = 0;
        for (int i = 0; i < vivos.length; i++)
            if (vivos[i]) {
                izq = Math.min(izq, bx + i % C * 9);
                der = Math.max(der, bx + i % C * 9 + 6);
                abajo = Math.max(abajo, by + i / C * 8 + 6);
            }
        if (sentido > 0 ? der + 2 > 95 : izq - 2 < 1) {
            sentido = -sentido;
            by += 3;
            if (abajo + 3 >= NAVE_Y - 1) {
                vidas = 0;
                tocar();
            }
        } else
            bx += 2 * sentido;
        if (azar.nextInt(Math.max(2, 6 - oleada)) == 0 && bombas.size() < 2 + oleada) {
            int c = azar.nextInt(C);
            for (int f = F - 1; f >= 0; f--)
                if (vivos[f * C + c]) {
                    bombas.add(new double[] { bx + c * 9 + 3, by + f * 8 + 7 });
                    break;
                }
        }
    }

    private void tocar() {
        tocada = 50;
        vidas = Math.max(0, vidas - 1);
        bombas.clear();
        balas.clear();
        pitar(0.5);
        pums.add(new double[] { nave - 3, NAVE_Y - 1, reloj + 48 });
    }

    private boolean escudo(double x, double y) {
        int a = (int) x, b = (int) y - 66;
        if (b < 0 || b >= 6 || a < 0 || a >= 96 || !escudos[b * 96 + a])
            return false;
        for (int j = -1; j <= 1; j++)
            for (int i = -1; i <= 1; i++)
                if (b + j >= 0 && b + j < 6 && a + i >= 0 && a + i < 96 && (i == 0 || j == 0 || azar.nextBoolean()))
                    escudos[(b + j) * 96 + a + i] = false;
        return true;
    }

    private void disparos() {
        for (Iterator<double[]> it = balas.iterator(); it.hasNext();) {
            double[] b = it.next();
            boolean fuera = false;
            for (int k = 0; k < 2 && !fuera; k++) {
                b[1]--;
                fuera = b[1] < 8 || escudo(b[0], b[1]) || acierta(b);
            }
            if (fuera)
                it.remove();
        }
        for (Iterator<double[]> it = bombas.iterator(); it.hasNext();) {
            double[] b = it.next();
            b[1] += 0.5 + oleada * 0.05;
            if (Math.abs(b[0] - nave) < 4 && b[1] >= NAVE_Y && b[1] < NAVE_Y + 5) {
                tocar();
                return;
            }
            if (b[1] > 83 || escudo(b[0], b[1]))
                it.remove();
        }
    }

    private boolean acierta(double[] b) {
        if (ovni > -20 && b[1] < 13 && b[0] >= ovni && b[0] <= ovni + 10) {
            puntos += 150;
            pums.add(new double[] { ovni + 2, 8, reloj + 16 });
            ovni = -99;
            pitar(2);
            return true;
        }
        for (int i = 0; i < vivos.length; i++) {
            double x = bx + i % C * 9, y = by + i / C * 8;
            if (vivos[i] && b[0] >= x && b[0] < x + 6 && b[1] >= y && b[1] < y + 6) {
                vivos[i] = false;
                puntos += (F - i / C) * 10;
                pums.add(new double[] { x, y, reloj + 10 });
                pitar(1.2);
                return true;
            }
        }
        return false;
    }

    @Override
    public void sola(Mandos m) {
        m.soltarTodo();
        // se aparta de las bombas y, si no, busca al que tiene más cerca
        for (double[] b : bombas)
            if (b[1] > 55 && Math.abs(b[0] - nave) < 6) {
                m.der(b[0] <= nave && nave < 88);
                m.izq(!m.der);
                return;
            }
        double meta = 48, cerca = 999;
        for (int i = 0; i < vivos.length; i++) {
            double x = bx + i % C * 9 + 3 + sentido * 3;
            if (vivos[i] && Math.abs(x - nave) < cerca) {
                cerca = Math.abs(x - nave);
                meta = x;
            }
        }
        m.izq(meta < nave - 1);
        m.der(meta > nave + 1);
        m.a(cerca < 4);
    }

    @Override
    public void pintar(Lienzo l) {
        l.limpiar(Lienzo.NEGRO);
        for (int i = 0; i < 46; i++)
            l.punto(i * 61 % 96, (i * 29 + reloj / (8 + i % 5 * 3)) % 84, i % 5 == 0 ? Lienzo.GRIS : i % 2 == 0 ? Lienzo.GRIS_O : Lienzo.NOCHE);
        byte[] c = { Lienzo.MORADO, Lienzo.CIAN, Lienzo.CIAN, Lienzo.VERDE };
        for (int i = 0; i < vivos.length; i++)
            if (vivos[i]) {
                int f = i / C, tipo = f == 0 ? 0 : f < 3 ? 1 : 2;
                l.dibujo((int) bx + i % C * 9, (int) by + f * 8, BICHOS[tipo * 2 + paso % 2], "#", c[f]);
            }
        if (ovni > -20)
            l.dibujo((int) ovni, 8, OVNI, "#o", Lienzo.ROJO, reloj / 4 % 2 == 0 ? Lienzo.AMARILLO : Lienzo.BLANCO);
        for (int y = 0; y < 6; y++)
            for (int x = 0; x < 96; x++)
                if (escudos[y * 96 + x])
                    l.punto(x, 66 + y, y == 0 ? Lienzo.LIMA : Lienzo.VERDE);
        for (double[] b : balas)
            l.caja((int) b[0], (int) b[1], 1, 3, Lienzo.BLANCO);
        for (double[] b : bombas) {
            l.punto((int) b[0] + (reloj / 3 % 2), (int) b[1], Lienzo.AMARILLO);
            l.punto((int) b[0] + (reloj / 3 % 2 == 0 ? 1 : 0), (int) b[1] - 1, Lienzo.NARANJA);
            l.punto((int) b[0] + (reloj / 3 % 2), (int) b[1] - 2, Lienzo.NARANJA);
        }
        for (double[] p : pums)
            l.dibujo((int) p[0], (int) p[1], PUM, "#", reloj / 3 % 2 == 0 ? Lienzo.AMARILLO : Lienzo.NARANJA);
        if (tocada == 0 && !fin)
            l.dibujo((int) nave - 3, NAVE_Y, NAVE, "abc", Lienzo.CLARO, Lienzo.CIAN, Lienzo.AZUL);
        l.caja(0, 82, 96, 1, Lienzo.VERDE_O);
        marcador(l, "OLEADA " + oleada);
        vidas(l, vidas);
    }
}
