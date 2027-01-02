package com.voltaje.enjambre.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.voltaje.enjambre.client.Anatomia.Tela;
import com.voltaje.enjambre.client.Anatomia.Vista;

import net.minecraft.util.Mth;

/** Las formas de metal vivo que no son el cuerpo: el charco, los tentáculos, las púas y el núcleo suelto. Las medidas van en bloques. */
final class Metal {

    private static final int VUELTA = 24, AROS = 7;
    private static final float[][][] M = new float[AROS + 1][VUELTA + 1][7];

    private Metal() {
    }

    /** El charco: una piel de escamas que hace olas y se queda atrás al moverse, con nanites nadando por encima y dos ojos delante. */
    static void charco(VertexConsumer vc, PoseStack.Pose p, int luz, Vista v, float k, float talla, float mira, float vx, float vz, float cerca) {
        Anatomia.mira(p);
        float t = v.tiempo, ancho = 0.66f * k * talla;
        for (int j = 0; j <= AROS; j++)
            for (int i = 0; i <= VUELTA; i++) {
                float a = i % VUELTA * Mth.TWO_PI / VUELTA, r = (float) j / AROS, s = Mth.sin(a), c = Mth.cos(a), borde = 1 + 0.1f * Mth.sin(t * 0.13f + a * 3) + 0.06f * Mth.sin(t * 0.09f - a * 5), cola = 2.2f * r * (0.5f + 0.5f * Mth.sin(a * 4 + 1));
                float[] o = M[j][i];
                float ola = 0.02f * Mth.sin(t * 0.25f - r * 7) * (1 - r) + 0.012f * Mth.sin(t * 0.19f + a * 2 + r * 4);
                o[0] = s * r * ancho * borde - vx * cola;
                o[1] = j == AROS ? 0.004f : 0.03f + (0.14f * (1 - r * r) + ola) * talla;
                o[2] = c * r * ancho * borde - vz * cola;
                // la cuesta, hacia fuera
                float cuesta = (0.28f * r + 0.1f * Mth.cos(t * 0.25f - r * 7) * (1 - r)) * talla / ancho, l = Mth.sqrt(1 + cuesta * cuesta);
                o[3] = s * cuesta / l;
                o[4] = 1 / l;
                o[5] = c * cuesta / l;
                o[6] = Anatomia.canto(p, o[0], o[1], o[2], o[3], o[4], o[5]);
            }
        Tela tela = Anatomia.tela(v.piel);
        int canto = v.piel == null ? Celulas.entre(0xC8D8E8, v.color, 0.4f) : Celulas.entre(0xFFFFFF, v.piel.color, 0.5f), metal = Anatomia.tono(v, v.piel == null ? 0.62f : 0.85f), vena = Anatomia.vena(v), nada = Anatomia.LIMPIO;
        float lado = tela.lado() / 4f;
        for (int j = 0; j < AROS; j++)
            for (int i = 0; i < VUELTA; i++) {
                float[] a = M[j][i], b = M[j][i + 1], c = M[j + 1][i + 1], d = M[j + 1][i];
                // ondas de luz que salen del núcleo
                float onda = Mth.frac(t * 0.02f - (float) j / AROS * 0.8f);
                int color = Celulas.entre(metal, vena, 0.35f * onda * onda * onda);
                float u0 = tela.x() + i % 4 * lado, v0 = tela.y() + j % 4 * lado, u1 = u0 + lado, v1 = v0 + lado;
                Anatomia.punto(vc, p, a[0], a[1], a[2], a[3], a[4], a[5], u0, v0, Anatomia.suma(color, 1, canto, 0.5f * a[6]), luz, nada);
                Anatomia.punto(vc, p, b[0], b[1], b[2], b[3], b[4], b[5], u1, v0, Anatomia.suma(color, 1, canto, 0.5f * b[6]), luz, nada);
                Anatomia.punto(vc, p, c[0], c[1], c[2], c[3], c[4], c[5], u1, v1, Anatomia.suma(color, 1, canto, 0.5f * c[6]), luz, nada);
                Anatomia.punto(vc, p, d[0], d[1], d[2], d[3], d[4], d[5], u0, v1, Anatomia.suma(color, 1, canto, 0.5f * d[6]), luz, nada);
            }
        for (int i = 0; i < 46; i++) {
            float r = Mth.sqrt(Celulas.azar(i, 1)) * 0.95f, gira = (Celulas.azar(i, 6) - 0.5f) * 0.07f, a = Celulas.azar(i, 2) * Mth.TWO_PI + t * gira, cola = Celulas.azar(i, 3) * 2.4f * r, x = Mth.sin(a) * r * ancho - vx * cola, z = Mth.cos(a) * r * ancho - vz * cola,
                    y = 0.05f + 0.14f * (1 - r * r) * talla + 0.02f * Mth.sin(t * 0.25f - r * 7), s = (0.05f + 0.03f * Celulas.azar(i, 4)) * talla * Math.min(1, Celulas.fina(p, x, y, z) * 2.6f);
            boolean luce = i % 5 == 0;
            Celulas.nanite(vc, p, x, y, z, s, a + (gira > 0 ? Mth.HALF_PI : -Mth.HALF_PI), 0.25f * Mth.sin(t * 0.2f + i), luce, luce ? vena : v.piel != null ? Anatomia.base(v.piel) : Anatomia.tono(v, 1), luz);
        }
        // los ojos, que miran hacia donde va (el propio no se los ve)
        if (cerca <= 0)
            return;
        float sx = -Mth.sin(mira), sz = Mth.cos(mira), abre = Mth.sin(t * 0.021f) > 0.985f ? 0.2f : 1, e = 0.19f * talla * cerca * Math.min(1, k * 1.3f);
        for (int i = -1; i <= 1; i += 2) {
            float x = sx * 0.36f * k * talla + sz * 0.1f * i * talla, z = sz * 0.36f * k * talla - sx * 0.1f * i * talla, y = 0.17f * talla + 0.015f * Mth.sin(t * 0.1f), bx = x + sz * i * e, bz = z - sx * i * e;
            Anatomia.tramo(vc, p, x, y - 0.1f * e, z, (x + bx) / 2, y + 0.25f * e, (z + bz) / 2, 0, 1, 0, 0.05f * e, 0.1f * e, 0.32f * e * abre, 0.2f * e, Anatomia.OJO, Celulas.entre(v.color, 0xFFFFFF, 0.5f), Anatomia.BRILLO, nada);
            Anatomia.tramo(vc, p, (x + bx) / 2, y + 0.25f * e, (z + bz) / 2, bx, y + 0.75f * e, bz, 0, 1, 0, 0.32f * e * abre, 0.2f * e, 0.02f * e, 0.02f * e, Anatomia.OJO, Celulas.entre(v.color, 0xFFFFFF, 0.5f), Anatomia.BRILLO, nada);
        }
    }

    /** El núcleo sin cuerpo: dos puntas de luz unidas por el medio, en una jaula de tres nanites grandes, y las demás dando vueltas. */
    static void nucleo(VertexConsumer vc, PoseStack ms, int luz, Vista v, float y, float late, float rueda, float mira) {
        float t = v.tiempo;
        ms.pushPose();
        ms.translate(0, y, 0);
        ms.mulPose(Axis.YP.rotation(-mira));
        ms.mulPose(Axis.XP.rotation(rueda));
        PoseStack.Pose p = ms.last();
        int claro = Celulas.entre(v.color, 0xFFFFFF, 0.6f);
        for (int s = -1; s <= 1; s += 2)
            Anatomia.tramo(vc, p, 0, 0, 0, 0, 0.17f * late * s, 0, 1, 0, 0, 0.105f * late, 0.105f * late, 0.01f, 0.01f, Anatomia.OJO, claro, Anatomia.BRILLO, Anatomia.LIMPIO);
        for (int i = 0; i < 4; i++) {
            float a = i * Mth.HALF_PI + 0.4f, c = Mth.cos(a), s = Mth.sin(a);
            for (int q = -1; q <= 1; q += 2)
                Anatomia.tramo(vc, p, c * 0.14f, 0, s * 0.14f, c * 0.04f, 0.19f * q, s * 0.04f, -s, 0, c, 0.045f, 0.02f, 0.012f, 0.012f, Anatomia.FILO, Anatomia.tono(v, 0.95f), luz, Anatomia.LIMPIO);
        }
        ms.popPose();
        p = ms.last();
        for (int i = 0; i < 18; i++) {
            float a = i * 2.4f + t * (0.09f + 0.05f * Celulas.azar(i, 1)), r = 0.22f + 0.09f * Celulas.azar(i, 2);
            Celulas.nanite(vc, p, Mth.cos(a) * r, y + 0.14f * Mth.sin(a * 0.7f + i), Mth.sin(a) * r, 0.055f, -a, 0.3f * Mth.sin(a), i % 4 == 0, i % 4 == 0 ? v.color : Anatomia.tono(v, 1), luz);
        }
    }

    // ------------------------------------------------------------------ tentáculos y púas

    private static final float[][] A = new float[9][7], B = new float[9][7];

    /** Un tramo de tentáculo entre dos puntos, redondo y con escamas. Las direcciones de lado y alto son las del principio: así un tramo casa con el siguiente. */
    static void tubo(VertexConsumer vc, PoseStack.Pose p, float ax, float ay, float az, float ra, float bx, float by, float bz, float rb, float lx, float ly, float lz, float hx, float hy, float hz, int n, int color, int canto, int vena, float giro, int luz) {
        Anatomia.mira(p);
        for (int e = 0; e < 2; e++) {
            float x = e == 0 ? ax : bx, y = e == 0 ? ay : by, z = e == 0 ? az : bz, r = e == 0 ? ra : rb;
            float[][] o = e == 0 ? A : B;
            for (int i = 0; i <= 8; i++) {
                float a = i * Mth.TWO_PI / 8, c = Mth.cos(a), s = Mth.sin(a), q = r * (i % 2 == 0 ? 1.06f : 0.97f);
                o[i][3] = lx * c + hx * s;
                o[i][4] = ly * c + hy * s;
                o[i][5] = lz * c + hz * s;
                o[i][0] = x + o[i][3] * q;
                o[i][1] = y + o[i][4] * q;
                o[i][2] = z + o[i][5] * q;
                o[i][6] = Anatomia.canto(p, o[i][0], o[i][1], o[i][2], o[i][3], o[i][4], o[i][5]);
            }
        }
        Tela t = Anatomia.ESCAMAS;
        float v0 = t.y() + n % 8 * 8, v1 = v0 + 8;
        for (int i = 0; i < 8; i++) {
            float[] a = A[i], b = A[i + 1], c = B[i + 1], d = B[i];
            float u0 = t.x() + i % 8 * 8, u1 = u0 + 8;
            Anatomia.punto(vc, p, a[0], a[1], a[2], a[3], a[4], a[5], u0, v0, Anatomia.suma(color, 1, canto, 0.35f * a[6]), luz, Anatomia.LIMPIO);
            Anatomia.punto(vc, p, b[0], b[1], b[2], b[3], b[4], b[5], u1, v0, Anatomia.suma(color, 1, canto, 0.35f * b[6]), luz, Anatomia.LIMPIO);
            Anatomia.punto(vc, p, c[0], c[1], c[2], c[3], c[4], c[5], u1, v1, Anatomia.suma(color, 1, canto, 0.35f * c[6]), luz, Anatomia.LIMPIO);
            Anatomia.punto(vc, p, d[0], d[1], d[2], d[3], d[4], d[5], u0, v1, Anatomia.suma(color, 1, canto, 0.35f * d[6]), luz, Anatomia.LIMPIO);
        }
        // dos hilos de luz que lo recorren en espiral
        for (int h = 0; h < 2; h++) {
            float a0 = giro + h * Mth.PI, a1 = a0 + 0.38f, w = 0.16f;
            for (int k = 0; k < 4; k++) {
                float a = (k < 2 ? a0 : a1) + (k == 0 || k == 3 ? -w : w), c = Mth.cos(a), s = Mth.sin(a), r = (k < 2 ? ra : rb) * 1.1f;
                Anatomia.pone(H[k], (k < 2 ? ax : bx) + (lx * c + hx * s) * r, (k < 2 ? ay : by) + (ly * c + hy * s) * r, (k < 2 ? az : bz) + (lz * c + hz * s) * r);
            }
            Anatomia.cara(vc, p, H[0], H[1], H[2], H[3], Anatomia.VENA, 0.1f, 0.4f, 0.9f, 0.6f, vena, Anatomia.BRILLO, Anatomia.LIMPIO);
        }
    }

    private static final float[][] H = new float[4][3];

    /** Una púa de metal curvada, con los filos encendidos: del suelo (o de donde salga) a la punta. */
    static void pua(VertexConsumer vc, PoseStack.Pose p, float x, float y, float z, float dx, float dy, float dz, float gordo, float curva, int n, int color, int luz) {
        Anatomia.mira(p);
        float giro = Celulas.azar(n, 1) * Mth.TWO_PI, hx = Mth.cos(giro), hz = Mth.sin(giro), l = Mth.sqrt(dx * dx + dy * dy + dz * dz);
        if (l < 0.02f)
            return;
        int trozos = 4, metal = Celulas.mezcla(0xFFFFFF, 0.7f + 0.2f * Celulas.azar(n, 2)), fuego = Celulas.entre(color, 0xFFFFFF, 0.2f);
        float ax = x, ay = y, az = z, wa = gordo;
        for (int i = 1; i <= trozos; i++) {
            float q = (float) i / trozos, c = curva * l * q * q, bx = x + dx * q + hx * c, by = y + dy * q, bz = z + dz * q + hz * c, wb = i == trozos ? 0.006f : gordo * (1 - 0.82f * q);
            Anatomia.tramo(vc, p, ax, ay, az, bx, by, bz, hx, 0, hz, wa, wa * 0.55f, wb, wb * 0.55f, Anatomia.FILO, metal, luz, Anatomia.LIMPIO);
            for (int s = -1; s <= 1; s += 2)
                Anatomia.tramo(vc, p, ax + hx * wa * s, ay, az + hz * wa * s, bx + hx * wb * s, by, bz + hz * wb * s, hx, 0, hz, gordo * 0.1f, gordo * 0.1f, i == trozos ? 0.004f : gordo * 0.07f, i == trozos ? 0.004f : gordo * 0.07f, Anatomia.VENA, fuego, Anatomia.BRILLO, Anatomia.LIMPIO);
            ax = bx;
            ay = by;
            az = bz;
            wa = wb;
        }
    }
}
