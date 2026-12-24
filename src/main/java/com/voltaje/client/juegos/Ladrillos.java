package com.voltaje.client.juegos;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/** Romper ladrillos con una bola y una pala. Algunos sueltan premios: pala larga, tres bolas o una vida. */
public final class Ladrillos extends Juego {

    private static final int C = 8, F = 7, ANCHO_L = 12, ALTO_L = 5, Y0 = 14, SUELO = 78;
    private static final byte[][] TONOS = { { Lienzo.ROSA, Lienzo.ROJO, Lienzo.GRANATE }, { Lienzo.AMARILLO, Lienzo.NARANJA, Lienzo.MARRON }, { Lienzo.CREMA, Lienzo.AMARILLO, Lienzo.NARANJA },
            { Lienzo.LIMA, Lienzo.VERDE, Lienzo.VERDE_O }, { Lienzo.BLANCO, Lienzo.CIAN, Lienzo.CIAN_O }, { Lienzo.CIAN, Lienzo.AZUL, Lienzo.AZUL_O }, { Lienzo.ROSA, Lienzo.MORADO, Lienzo.MORADO_O } };

    private static final class Bola {
        double x, y, vx, vy;
    }

    private record Chispa(double x, double y, double vx, double vy, int hasta, byte c) {
    }

    private final int[] muro = new int[C * F];
    private final List<Bola> bolas = new ArrayList<>();
    private final List<int[]> premios = new ArrayList<>();
    private final List<Chispa> chispas = new ArrayList<>();
    private double pala, vPala;
    private int vidas, nivel, larga, pegada;

    @Override
    public void empezar() {
        vidas = 3;
        nivel = 1;
        pala = 48;
        levantar();
        sacar();
    }

    private void levantar() {
        premios.clear();
        for (int f = 0; f < F; f++)
            for (int c = 0; c < C; c++) {
                boolean hay = switch (nivel % 4) {
                    case 1 -> f < 5;
                    case 2 -> (c + f) % 2 == 0;
                    case 3 -> Math.abs(c - 3.5) + Math.abs(f - 3) < 4.6;
                    default -> c % 3 != 1 || f % 3 == 0;
                };
                // a partir del segundo nivel, la fila de arriba aguanta dos golpes
                muro[f * C + c] = hay ? f == 0 && nivel > 1 ? 2 : 1 : 0;
            }
    }

    private void sacar() {
        bolas.clear();
        Bola b = new Bola();
        bolas.add(b);
        pegada = 200;
        larga = 0;
    }

    private double media() {
        return larga > 0 ? 12 : 8;
    }

    @Override
    protected void paso(Mandos m) {
        vPala = m.izq == m.der ? vPala * 0.6 : Math.clamp(vPala + (m.izq ? -0.5 : 0.5), -2, 2);
        pala = Math.clamp(pala + vPala, media(), 96 - media());
        if (larga > 0)
            larga--;
        chispas.removeIf(c -> reloj > c.hasta);
        if (pegada > 0) {
            Bola b = bolas.get(0);
            b.x = pala + 2;
            b.y = SUELO - 3;
            if (--pegada == 0 || m.aYa || m.arribaYa || m.bYa) {
                pegada = 0;
                double v = 0.95 + nivel * 0.08;
                b.vx = v * 0.55;
                b.vy = -v * 0.84;
                pitar(1.4);
            }
            return;
        }
        for (Iterator<Bola> it = bolas.iterator(); it.hasNext();) {
            Bola b = it.next();
            for (int k = 0; k < 2; k++)
                volar(b, 0.5);
            if (b.y > 86)
                it.remove();
        }
        for (Iterator<int[]> it = premios.iterator(); it.hasNext();) {
            int[] p = it.next();
            if (reloj % 2 == 0)
                p[1]++;
            if (p[1] >= SUELO - 4 && p[1] < SUELO + 3 && Math.abs(p[0] + 3 - pala) < media() + 3) {
                premio(p[2]);
                it.remove();
            } else if (p[1] > 84)
                it.remove();
        }
        if (bolas.isEmpty()) {
            pitar(0.5);
            if (--vidas <= 0)
                acabar();
            else
                sacar();
        }
        boolean queda = false;
        for (int k : muro)
            queda |= k > 0;
        if (!queda && !fin) {
            nivel++;
            puntos += 200;
            pitar(1.5);
            pitar(2);
            levantar();
            sacar();
        }
    }

    private void volar(Bola b, double f) {
        double nx = b.x + b.vx * f, ny = b.y + b.vy * f;
        if (nx < 1 || nx > 95) {
            b.vx = -b.vx;
            nx = Math.clamp(nx, 1, 95);
            pitar(0.9);
        }
        if (ny < 9) {
            b.vy = Math.abs(b.vy);
            ny = 9;
            pitar(0.9);
        }
        if (b.vy > 0 && ny >= SUELO - 1 && b.y < SUELO + 2 && Math.abs(nx - pala) <= media() + 1) {
            // según dónde da en la pala, sale más o menos de lado
            double v = Math.min(2.1, Math.hypot(b.vx, b.vy) * 1.015), a = (nx - pala) / media() * 1.05;
            b.vx = Math.sin(a) * v;
            b.vy = -Math.cos(a) * v;
            ny = SUELO - 1.5;
            pitar(1.1);
        }
        if (golpe(nx, b.y))
            b.vx = -b.vx;
        else if (golpe(nx, ny))
            b.vy = -b.vy;
        else {
            b.x = nx;
            b.y = ny;
        }
    }

    private boolean golpe(double x, double y) {
        int c = (int) (x / ANCHO_L), f = (int) Math.floor((y - Y0) / ALTO_L);
        if (c < 0 || c >= C || f < 0 || f >= F || muro[f * C + c] == 0)
            return false;
        if (--muro[f * C + c] > 0) {
            pitar(1.7);
            return true;
        }
        puntos += (F - f) * 10;
        pitar(1.2 + (F - f) * 0.08);
        for (int i = 0; i < 7; i++)
            chispas.add(new Chispa(c * ANCHO_L + 6, Y0 + f * ALTO_L + 2, azar.nextDouble() * 1.6 - 0.8, azar.nextDouble() * 1.2 - 0.9, reloj + 10 + azar.nextInt(8), TONOS[f][1]));
        if (azar.nextInt(9) == 0)
            premios.add(new int[] { c * ANCHO_L + 3, Y0 + f * ALTO_L, azar.nextInt(8) == 0 ? 2 : azar.nextInt(2) });
        return true;
    }

    private void premio(int cual) {
        puntos += 50;
        pitar(1.6);
        pitar(1.9);
        if (cual == 0)
            larga = 600;
        else if (cual == 2)
            vidas = Math.min(5, vidas + 1);
        else if (!bolas.isEmpty())
            for (int i = -1; i <= 1; i += 2) {
                Bola b = new Bola(), o = bolas.get(0);
                double v = Math.hypot(o.vx, o.vy), a = Math.atan2(o.vx, -Math.abs(o.vy)) + i * 0.5;
                b.x = o.x;
                b.y = o.y;
                b.vx = Math.sin(a) * v;
                b.vy = -Math.abs(Math.cos(a) * v);
                bolas.add(b);
            }
    }

    @Override
    public void sola(Mandos m) {
        m.soltarTodo();
        if (pegada > 0) {
            m.a(pegada < 170);
            return;
        }
        Bola baja = null;
        for (Bola b : bolas)
            if (baja == null || b.y + (b.vy > 0 ? 40 : 0) > baja.y + (baja.vy > 0 ? 40 : 0))
                baja = b;
        if (baja == null)
            return;
        double meta = baja.x + Math.sin(reloj * 0.03) * 5;
        m.izq(meta < pala - 2);
        m.der(meta > pala + 2);
    }

    @Override
    public void pintar(Lienzo l) {
        for (int y = 0; y < Lienzo.ALTO; y++)
            l.caja(0, y, Lienzo.ANCHO, 1, y < 40 ? Lienzo.NEGRO : y < 66 ? (y % 3 == 0 ? Lienzo.CIELO_1 : Lienzo.NEGRO) : Lienzo.CIELO_1);
        for (int f = 0; f < F; f++)
            for (int c = 0; c < C; c++)
                if (muro[f * C + c] > 0) {
                    byte[] t = muro[f * C + c] == 2 ? new byte[] { Lienzo.BLANCO, Lienzo.CLARO, Lienzo.GRIS } : TONOS[f];
                    l.bloque(c * ANCHO_L, Y0 + f * ALTO_L, ANCHO_L, ALTO_L, t[0], t[1], t[2]);
                }
        for (Chispa c : chispas) {
            double t = 14 - (c.hasta - reloj);
            l.punto((int) (c.x + c.vx * t), (int) (c.y + c.vy * t + t * t * 0.04), c.c);
        }
        for (int[] p : premios) {
            l.bloque(p[0], p[1], 7, 5, Lienzo.BLANCO, p[2] == 0 ? Lienzo.AZUL : p[2] == 1 ? Lienzo.VERDE_O : Lienzo.ROJO, Lienzo.NEGRO);
            l.texto(p[2] == 0 ? "L" : p[2] == 1 ? "3" : "+", p[0] + 2, p[1], Lienzo.BLANCO);
        }
        int w = (int) (media() * 2), x = (int) (pala - media());
        l.bloque(x, SUELO, w, 3, Lienzo.BLANCO, Lienzo.CLARO, Lienzo.GRIS);
        l.caja(x, SUELO, 2, 3, larga > 0 && larga < 100 && reloj / 4 % 2 == 0 ? Lienzo.BLANCO : Lienzo.NARANJA);
        l.caja(x + w - 2, SUELO, 2, 3, Lienzo.NARANJA);
        for (Bola b : bolas) {
            l.caja((int) b.x - 1, (int) b.y - 1, 2, 2, Lienzo.BLANCO);
            if (pegada == 0)
                l.punto((int) (b.x - b.vx * 2), (int) (b.y - b.vy * 2), Lienzo.CIAN_O);
        }
        marcador(l, "NIVEL " + nivel);
        vidas(l, vidas);
        if (pegada > 0 && reloj / 12 % 2 == 0 && !fin && !muestra)
            l.rotulo("ESPACIO: SACAR", 58, Lienzo.BLANCO);
    }
}
