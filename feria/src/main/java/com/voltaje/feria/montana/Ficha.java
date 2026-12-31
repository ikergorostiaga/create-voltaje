package com.voltaje.feria.montana;

import org.joml.Vector3f;

import net.minecraft.util.Mth;

/**
 * Lo que da de sí una montaña rusa: se hace correr un tren de mentira por toda la vía y se apunta lo rápido que va, lo que cae y lo que aprieta.
 *
 * @param completa   el tren da la vuelta entera y vuelve a la estación
 * @param llega      el tren llega al final de lo que hay puesto (aunque todavía no esté cerrada)
 * @param donde      hasta dónde llega
 * @param alFinal    a cuánto va cuando se acaba la vía, en bloques por tick
 * @param flota      los ticks que se va flotando en el asiento
 */
public record Ficha(boolean completa, boolean llega, double donde, float alFinal, float maxima, float altura, float caida, float gMax, float gMin, float lateral, int flota, int vueltas, int ticks, float largo,
        float emocion, float mareo) {

    public static final Ficha NADA = new Ficha(false, false, 0, 0, 0, 0, 0, 1, 1, 0, 0, 0, 0, 0, 0, 0);

    public static int kmh(double v) {
        return (int) Math.round(Math.abs(v) * 72);
    }

    /** La fuerza que nota quien va sentado en ese punto: x hacia los lados, y contra el asiento (1 es lo normal, 0 es flotar). */
    public static float[] fuerzas(Via via, double s, double v) {
        Vector3f a = via.en(s - 0.7).f(), b = via.en(s + 0.7).f();
        Via.Punto p = via.en(s);
        double k = v * v / 1.4 / Tren.GRAVEDAD;
        double x = (b.x - a.x) * k, y = (b.y - a.y) * k + 1, z = (b.z - a.z) * k;
        Vector3f d = p.d(), u = p.u();
        return new float[] { (float) (x * d.x + y * d.y + z * d.z), (float) (x * u.x + y * u.y + z * u.z) };
    }

    public static Ficha de(Via via, int vagones) {
        if (via.puntos() < 80)
            return NADA;
        Tren t = new Tren(vagones);
        t.salir();
        double l = via.largo(), lejos = 0, medio = (vagones - 1) * Tren.HUECO / 2 + 1;
        float maxima = 0, arriba = 0, abajo = 1000, cima = 0, caida = 0, gMax = 1, gMin = 1, lado = 0, gv = 1, gl = 0;
        int flota = 0, vueltas = 0, quieto = 0, n = 0;
        boolean alReves = false, completa = false, llega = false;
        while (n++ < 12000) {
            t.tick(via, true);
            if (t.estado == Tren.EMBARCA) {
                completa = llega = true;
                break;
            }
            lejos = Math.max(lejos, t.s);
            if (!via.cerrada && t.s >= l - 0.3) {
                llega = true;
                break;
            }
            if (t.s < Tren.PARADA - 0.5)
                break;
            quieto = Math.abs(t.v) < 0.012 ? quieto + 1 : 0;
            if (quieto > 160)
                break;
            Via.Punto p = via.en(t.s - medio);
            float y = (float) p.p().y;
            if (t.s < l - 1) {
                arriba = Math.max(arriba, y);
                abajo = Math.min(abajo, y);
                if (y > cima)
                    cima = y;
                caida = Math.max(caida, cima - y);
                if (p.f().y > 0.05f && y < cima - 1)
                    cima = y;
            }
            maxima = Math.max(maxima, (float) Math.abs(t.v));
            float[] g = fuerzas(via, t.s - medio, t.v);
            gv += (g[1] - gv) * 0.35f;
            gl += (g[0] - gl) * 0.35f;
            gMax = Math.max(gMax, gv);
            gMin = Math.min(gMin, gv);
            lado = Math.max(lado, Math.abs(gl));
            if (gv < 0.25f && p.u().y > 0)
                flota++;
            boolean r = p.u().y < -0.2f;
            if (r && !alReves)
                vueltas++;
            alReves = r;
        }
        float km = maxima * 72;
        float e = Math.min(3.2f, km / 80 * 2.6f) + Math.min(2, caida / 11) + Math.min(2, vueltas * 0.8f) + Math.min(1, flota / 45f) + Mth.clamp((gMax - 1) / 3, 0, 1) + Math.min(0.8f, (float) l / 320);
        float m = Math.max(0, gMax - 4.6f) * 1.5f + Math.max(0, lado - 1.4f) * 1.6f + vueltas * 0.45f;
        // si aprieta demasiado, la gente se marea y ya no le parece tan divertida
        e = Mth.clamp(e - Math.max(0, m - 5) * 0.6f, 0, 10);
        return new Ficha(completa, llega, llega ? l : lejos, (float) t.v, maxima, arriba, caida, gMax, gMin, lado, flota, vueltas, completa ? n : 0, (float) l, e, Mth.clamp(m, 0, 10));
    }
}
