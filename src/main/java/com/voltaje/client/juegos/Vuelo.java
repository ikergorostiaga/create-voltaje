package com.voltaje.client.juegos;

import java.util.ArrayList;
import java.util.List;

/** La avioneta entre rascacielos, de noche: A (o arriba) da motor. Los rayos recargan la batería, que se va gastando. */
public final class Vuelo extends Juego {

    private static final String[] AVION = { "#........", "##..cc...", "#bbbbbbbo", ".bbbbbbbo", "...ww...." }, RAYO = { "..##", ".##.", "####", ".##.", "##.." };

    /** Dos edificios, uno que sube y otro que cuelga (una grúa), con un hueco en medio. */
    private static final class Torre {
        double x;
        int hueco, alto, ancho, tono;
        boolean pasada;
    }

    private final List<Torre> torres = new ArrayList<>();
    private final List<double[]> rayos = new ArrayList<>(), humo = new ArrayList<>();
    private double y, vy, bateria, avance;
    private int pasadas;

    @Override
    public void empezar() {
        y = 36;
        vy = 0;
        bateria = 1;
        for (int i = 0; i < 3; i++)
            nueva(80 + i * 42);
    }

    private double velocidad() {
        return Math.min(1.5, 0.75 + pasadas * 0.015);
    }

    private void nueva(double x) {
        Torre t = new Torre();
        t.x = x;
        t.alto = Math.max(20, 32 - pasadas / 4);
        t.hueco = 14 + azar.nextInt(56 - t.alto);
        t.ancho = 10 + azar.nextInt(5);
        t.tono = azar.nextInt(3);
        torres.add(t);
        if (azar.nextInt(3) > 0)
            rayos.add(new double[] { x + 22 + azar.nextInt(10), 16 + azar.nextInt(48) });
    }

    @Override
    protected void paso(Mandos m) {
        double v = velocidad();
        avance += v;
        boolean motor = (m.a || m.b || m.arriba) && bateria > 0;
        vy = Math.clamp(vy + (motor ? -0.085 : 0.06), -1.25, 1.35);
        y += vy;
        bateria = Math.max(0, bateria - (motor ? 0.0022 : 0.0004));
        if (motor && reloj % 3 == 0)
            humo.add(new double[] { 13, y + 2, reloj + 16 });
        if (motor && reloj % 6 == 0)
            altavoz.pitar(0.55f, 0.25f);
        humo.removeIf(h -> reloj > h[2]);
        for (double[] h : humo)
            h[0] -= v;
        for (Torre t : torres) {
            t.x -= v;
            if (!t.pasada && t.x + t.ancho < 14) {
                t.pasada = true;
                pasadas++;
                puntos += 10;
                pitar(1.4);
            }
            if (t.x < 22 && t.x + t.ancho > 15 && (y < t.hueco || y + 5 > t.hueco + t.alto))
                acabar();
        }
        rayos.removeIf(r -> {
            r[0] -= v;
            if (r[0] < 23 && r[0] > 10 && Math.abs(r[1] + 2 - (y + 2)) < 6) {
                bateria = Math.min(1, bateria + 0.3);
                puntos += 5;
                pitar(1.8);
                return true;
            }
            return r[0] < -6;
        });
        if (torres.get(0).x < -16) {
            torres.remove(0);
            nueva(torres.get(torres.size() - 1).x + 42);
        }
        if (y < 7) {
            y = 7;
            vy = 0;
        }
        if (y > 76)
            acabar();
    }

    @Override
    public void sola(Mandos m) {
        m.soltarTodo();
        double meta = 40;
        for (Torre t : torres)
            if (t.x + t.ancho > 13) {
                meta = t.hueco + t.alto / 2.0 - 1;
                break;
            }
        m.a(y + vy * 7 > meta);
    }

    @Override
    public void pintar(Lienzo l) {
        // el cielo del anochecer, a franjas, con las estrellas y la luna
        byte[] cielo = { Lienzo.CIELO_1, Lienzo.CIELO_2, Lienzo.CIELO_3, Lienzo.CIELO_4, Lienzo.CIELO_5, Lienzo.CIELO_6 };
        for (int f = 0; f < Lienzo.ALTO; f++) {
            int k = Math.min(5, f / 14);
            for (int x = 0; x < Lienzo.ANCHO; x++)
                l.p[f * Lienzo.ANCHO + x] = f % 14 > 11 && k < 5 && (x + f) % 2 == 0 ? cielo[k + 1] : cielo[k];
        }
        for (int i = 0; i < 18; i++)
            l.punto(i * 41 % 96, 8 + i * 17 % 24, Lienzo.CREMA);
        l.caja(76, 12, 7, 9, Lienzo.CREMA);
        l.caja(75, 13, 9, 7, Lienzo.CREMA);
        l.punto(78, 15, Lienzo.PIEL);
        l.caja(80, 17, 2, 2, Lienzo.PIEL);
        // dos filas de casas lejanas, que pasan más despacio
        for (int capa = 0; capa < 2; capa++)
            for (int x = 0; x < Lienzo.ANCHO; x++) {
                int a = (int) (x + avance * (capa == 0 ? 0.2 : 0.45)), casa = a / 7, alto = (casa * 7919 % 17 + 17) % 17 + (capa == 0 ? 22 : 12);
                l.caja(x, 84 - alto, 1, alto, capa == 0 ? Lienzo.CIELO_4 : Lienzo.CIELO_3);
                if (a % 7 % 2 == 1 && capa == 1)
                    for (int v = 84 - alto + 2; v < 82; v += 4)
                        if ((casa * 31 + v * 7 + a % 7) % 5 == 0)
                            l.punto(x, v, Lienzo.AMARILLO);
            }
        for (Torre t : torres)
            torre(l, t);
        for (double[] r : rayos)
            l.dibujo((int) r[0], (int) (r[1] + Math.sin(reloj * 0.12) * 1.5), RAYO, "#", reloj / 6 % 3 == 0 ? Lienzo.BLANCO : Lienzo.AMARILLO);
        for (double[] h : humo)
            l.punto((int) h[0], (int) h[1], Lienzo.CIAN);
        if (!fin || acabado / 4 % 2 == 0) {
            l.dibujo(14, (int) y, AVION, "#bcow", Lienzo.CIAN_O, Lienzo.BLANCO, Lienzo.CIAN, Lienzo.NARANJA, Lienzo.CLARO);
            l.caja(23, (int) y + (reloj / 2 % 2 == 0 ? 0 : 2), 1, reloj / 2 % 2 == 0 ? 5 : 1, Lienzo.GRIS_O);
        }
        marcador(l, "");
        l.marco(60, 1, 34, 5, Lienzo.GRIS);
        l.caja(61, 2, (int) Math.ceil(32 * bateria), 3, bateria < 0.25 && reloj / 6 % 2 == 0 ? Lienzo.ROJO : Lienzo.CIAN);
        if (reloj < 70 && !muestra)
            l.rotulo("ESPACIO: SUBIR", 60, Lienzo.BLANCO);
    }

    private void torre(Lienzo l, Torre t) {
        int x = (int) Math.floor(t.x), y1 = t.hueco + t.alto;
        byte pared = new byte[] { Lienzo.NOCHE, Lienzo.AZUL_O, Lienzo.MORADO_O }[t.tono], canto = new byte[] { Lienzo.GRIS_O, Lienzo.AZUL, Lienzo.MORADO }[t.tono];
        l.caja(x, y1, t.ancho, 84 - y1, pared);
        l.caja(x, y1, t.ancho, 1, canto);
        l.caja(x, y1, 1, 84 - y1, canto);
        l.caja(x + t.ancho / 2, y1 - 4, 1, 4, canto);
        l.punto(x + t.ancho / 2, y1 - 5, reloj / 14 % 2 == 0 ? Lienzo.ROJO : Lienzo.GRANATE);
        for (int j = y1 + 3; j < 82; j += 4)
            for (int i = 2; i < t.ancho - 1; i += 3)
                l.caja(x + i, j, 2, 2, (t.hueco * 13 + i * 7 + j * 5) % 4 == 0 ? Lienzo.NEGRO : Lienzo.AMARILLO);
        // lo que cuelga de arriba: la viga de una grúa, de celosía
        for (int j = 7; j < t.hueco; j++)
            for (int i = 0; i < t.ancho; i++)
                if (i < 2 || i >= t.ancho - 2 || (i + j) % 6 == 0 || (i - j + 600) % 6 == 0)
                    l.punto(x + i, j, i == 0 ? Lienzo.AMARILLO : Lienzo.NARANJA);
        l.caja(x - 1, t.hueco - 2, t.ancho + 2, 2, Lienzo.AMARILLO);
        for (int i = 0; i < t.ancho + 2; i += 4)
            l.caja(x - 1 + i, t.hueco - 2, 2, 2, Lienzo.NEGRO);
    }
}
