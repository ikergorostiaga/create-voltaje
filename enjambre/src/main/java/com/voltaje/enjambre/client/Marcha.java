package com.voltaje.enjambre.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.util.Mth;

/** El dibujo de la base andante: el cuerpo, con la cubierta en la altura cero y mirando hacia +z, y cada una de sus patas. */
final class Marcha {

    /** Largo del muslo y de la espinilla. */
    private static final float MUSLO = 4.6f, ESPINILLA = 7f;

    private Marcha() {
    }

    private static void tramo(VertexConsumer vc, PoseStack.Pose p, float ax, float ay, float az, float bx, float by, float bz, float hx, float hz, float w0, float g0, float w1, float g1, Anatomia.Tela t, int color, int luz) {
        Anatomia.tramo(vc, p, ax, ay, az, bx, by, bz, hx, 0, hz, w0, g0, w1, g1, t, color, luz, Anatomia.LIMPIO);
    }

    private static void vena(VertexConsumer vc, PoseStack.Pose p, float ax, float ay, float az, float bx, float by, float bz, float hx, float hz, float g, int color) {
        Anatomia.tramo(vc, p, ax, ay, az, bx, by, bz, hx, 0, hz, g, g, g * 0.6f, g * 0.6f, Anatomia.VENA, color, Anatomia.BRILLO, Anatomia.LIMPIO);
    }

    private static int late(Obras.Obra o, float fase) {
        float q = Math.max(0, Mth.sin(o.tiempo * 0.09f - fase));
        return Celulas.entre(Celulas.mezcla(o.color, 0.5f + 0.5f * q), 0xFFFFFF, 0.35f * q * q * q);
    }

    /** La cubierta, el vientre, la cabeza, la cola y el puesto de proa. {@code trabaja} es lo rápido que va y {@code lleno}, lo que le queda de masa. */
    static void cuerpo(VertexConsumer vc, PoseStack ms, int luz, Obras.Obra o) {
        PoseStack.Pose p = ms.last();
        Anatomia.mira(p);
        float t = o.tiempo, hincha = 0.04f * Mth.sin(t * 0.06f);
        int n = 12;
        for (int i = 0; i < n; i++) {
            float a = (i + 0.5f) * Mth.TWO_PI / n, m = Mth.PI / n, b = i * Mth.TWO_PI / n, s = Mth.sin(b), c = Mth.cos(b);
            // la cubierta, en dos anillos de placas
            Obras.duela(vc, p, a, m * 0.97f, 2.1f, -0.06f, 0.25f, 0.02f, 0.1f, i % 2 == 0 ? Anatomia.CHAPA_A : Anatomia.CHAPA_B, Obras.metal(i, 0.62f), luz);
            Obras.duela(vc, p, a, m * 0.95f, 3.95f, -0.12f, 2.18f, -0.04f, 0.14f, i % 2 == 0 ? Anatomia.CHAPA_C : Anatomia.CHAPA_A, Obras.metal(i + 20, 0.8f), luz);
            // el borde, hacia fuera y hacia abajo, y el vientre
            Obras.duela(vc, p, a, m * 0.93f, 4.35f, -0.75f, 4.0f, 0.02f, 0.16f, Anatomia.CHAPA_B, Obras.metal(i + 40, 0.95f), luz);
            Obras.duela(vc, p, a, m * 0.95f, 2.7f, -1.45f - hincha, 4.3f, -0.8f, 0.14f, i % 2 == 0 ? Anatomia.CHAPA_A : Anatomia.CHAPA_C, Obras.metal(i + 60, 0.7f), luz);
            Obras.duela(vc, p, a, m * 0.9f, 0.75f, -1.85f - hincha * 2, 2.62f, -1.5f - hincha, 0.1f, Anatomia.CHAPA_B, Obras.metal(i + 80, 0.55f), luz);
            // la luz que corre entre placa y placa, por arriba, por el borde y por debajo
            vena(vc, p, s * 0.5f, 0.05f, c * 0.5f, s * 3.95f, 0.01f, c * 3.95f, c, -s, 0.03f, late(o, i * 0.52f));
            vena(vc, p, s * 4.12f, 0, c * 4.12f, s * 4.46f, -0.76f, c * 4.46f, c, -s, 0.045f, late(o, i * 0.52f + 1));
            vena(vc, p, s * 4.3f, -0.95f, c * 4.3f, s * 0.8f, -1.96f - hincha * 2, c * 0.8f, c, -s, 0.05f, late(o, i * 0.52f + 2));
        }
        // el saco de luz del vientre
        float pum = Math.max(0, Mth.sin(t * 0.1f)), r = 0.72f + 0.06f * pum;
        Obras.gema(vc, p, 0, -1.8f - hincha * 2, 0, r, 0.75f, o.color);
        o.luz(0, -2.1f, 0, 2.6f + 0.5f * pum, 0.5f, o.color);
        // los cuernos del borde, que se cierran sobre la cubierta; delante se abren para ver
        for (int i = 1; i < 8; i++) {
            float a = i * Mth.TWO_PI / 8, mete = i == 1 || i == 7 ? 0.5f : 0, m = 0.05f * Mth.sin(t * 0.04f + i);
            Obras.arco(vc, p, luz, o, a, 4, -0.2f, 4.75f + mete, 1.3f, 3.75f + mete + m, i == 4 ? 2.6f : 2.1f - mete, 9, 0.19f, 0.04f, i * 5, 1);
            Obras.arco(vc, p, luz, o, a + 0.2f, 4.05f, -0.2f, 4.5f, 0.5f, 4.15f + m, 1, 6, 0.11f, 0.03f, i * 5 + 3, 1);
        }
        cabeza(vc, p, luz, o);
        cola(vc, p, luz, o);
        // el puesto de proa: el asiento, el respaldo y los dos mandos
        float z = 3.02f;
        for (int s = -1; s <= 1; s += 2) {
            Anatomia.tramo(vc, p, 0.24f * s, 0.02f, z - 0.3f, 0.42f * s, 1.5f, z - 0.62f, 1, 0, 0, 0.2f, 0.07f, 0.1f, 0.03f, Anatomia.CHAPA_C, Obras.metal(s + 5, 1), luz, Anatomia.LIMPIO);
            Anatomia.tramo(vc, p, 0.44f * s, 0.1f, z - 0.2f, 0.52f * s, 0.62f, z + 0.25f, 1, 0, 0, 0.07f, 0.1f, 0.05f, 0.06f, Anatomia.CHAPA_A, Obras.metal(s + 9, 0.9f), luz, Anatomia.LIMPIO);
            Celulas.caja(vc, p, 0.52f * s, 0.68f, z + 0.3f, 0.06f, 0.06f, 0.06f, t * 0.03f, 0.5f, Celulas.LUZ + 4, late(o, s), Anatomia.BRILLO, Anatomia.LIMPIO);
            vena(vc, p, 0.24f * s, 0.05f, z - 0.24f, 0.42f * s, 1.45f, z - 0.56f, 1, 0, 0.025f, late(o, s));
        }
        Anatomia.bloque(vc, p, 0, 0, z, 0.36f, 0.34f, 0, 0.2f, z, 0.42f, 0.38f, 0.1f, Anatomia.CHAPA_C, Obras.metal(3, 0.95f), luz, Anatomia.LIMPIO);
    }

    private static void cabeza(VertexConsumer vc, PoseStack.Pose p, int luz, Obras.Obra o) {
        // sale de debajo de la proa y mira un poco hacia donde mira el que la lleva
        float t = o.tiempo, g = o.gira, s0 = Mth.sin(g), c0 = Mth.cos(g), y = -0.95f + 0.06f * Mth.sin(t * 0.07f);
        float[][] q = { { 0, 3.3f }, { 0, 4.6f }, { s0 * 0.55f, 5.35f }, { s0 * 1.25f, 6.25f } };
        Anatomia.tramo(vc, p, q[0][0], y, q[0][1], q[1][0], y, q[1][1], 1, 0, 0, 0.75f, 0.5f, 0.6f, 0.42f, Anatomia.ESCAMAS, Obras.metal(1, 0.7f), luz, Anatomia.LIMPIO);
        Anatomia.tramo(vc, p, q[1][0], y, q[1][1], q[2][0], y + 0.05f, q[2][1], 1, 0, 0, 0.6f, 0.42f, 1.05f, 0.6f, Anatomia.CHAPA_B, Obras.metal(2, 0.95f), luz, Anatomia.LIMPIO);
        Anatomia.tramo(vc, p, q[2][0], y + 0.05f, q[2][1], q[3][0], y - 0.3f, q[3][1], 1, 0, 0, 1.05f, 0.6f, 0.4f, 0.26f, Anatomia.CHAPA_C, Obras.metal(3, 1), luz, Anatomia.LIMPIO);
        for (int s = -1; s <= 1; s += 2) {
            // tres ojos a cada lado
            for (int i = 0; i < 3; i++) {
                float z = q[2][1] + 0.1f + 0.26f * i, x = q[2][0] + s0 * 0.5f * i * 0.3f + s * (0.78f - 0.17f * i);
                Celulas.caja(vc, p, x, y + 0.34f - 0.1f * i, z, 0.13f - 0.02f * i, 0.09f - 0.012f * i, 0.16f - 0.025f * i, 0.5f * s, 0, Celulas.LUZ + 4, Celulas.entre(o.color, 0xFFFFFF, 0.3f + 0.3f * Math.max(0, Mth.sin(t * 0.05f + i))), Anatomia.BRILLO, Anatomia.LIMPIO);
            }
            o.luz(q[2][0] + s * 0.75f, y + 0.3f, q[2][1] + 0.3f, 0.6f, 0.5f, o.color);
            // las mandíbulas
            float abre = 0.08f * Mth.sin(t * 0.08f) + 0.12f * o.golpe, bx = q[3][0] + s * (0.7f + abre), bz = q[3][1] + 0.35f * c0;
            Anatomia.tramo(vc, p, q[2][0] + s * 0.5f, y - 0.25f, q[2][1] + 0.5f, bx, y - 0.4f, bz, 0, 1, 0, 0.18f, 0.14f, 0.13f, 0.1f, Anatomia.CHAPA_A, Obras.metal(s + 7, 0.9f), luz, Anatomia.LIMPIO);
            Anatomia.tramo(vc, p, bx, y - 0.4f, bz, q[3][0] + s * (0.12f + abre), y - 0.62f, bz + 0.75f, 0, 1, 0, 0.13f, 0.1f, 0.02f, 0.02f, Anatomia.FILO, Obras.metal(s + 8, 1.1f), luz, Anatomia.LIMPIO);
            // y las antenas
            float m = 0.1f * Mth.sin(t * 0.06f + s);
            Anatomia.tramo(vc, p, q[2][0] + s * 0.4f, y + 0.5f, q[2][1], q[2][0] + s * 1.1f, y + 1.3f + m, q[2][1] + 1, 0, 0, 1, 0.06f, 0.06f, 0.04f, 0.04f, Anatomia.FILO, Obras.metal(s + 11, 0.8f), luz, Anatomia.LIMPIO);
            Anatomia.tramo(vc, p, q[2][0] + s * 1.1f, y + 1.3f + m, q[2][1] + 1, q[2][0] + s * 1.35f, y + 0.95f + m * 2, q[2][1] + 2.5f, 0, 1, 0, 0.04f, 0.04f, 0.01f, 0.01f, Anatomia.FILO, Obras.metal(s + 12, 0.8f), luz, Anatomia.LIMPIO);
        }
    }

    private static void cola(VertexConsumer vc, PoseStack.Pose p, int luz, Obras.Obra o) {
        float t = o.tiempo, m = 0.09f * Mth.sin(t * 0.05f), v = 0.12f * Mth.sin(t * 0.035f);
        float[] z = { -3.5f, -4.5f, -5.7f, -6.9f, -7.9f }, r = { 0.7f, 1.05f, 1.15f, 0.8f, 0.1f }, y = { -0.8f, -0.65f, -0.35f + m * 0.5f, 0.1f + m, 0.6f + m * 1.6f };
        for (int i = 0; i < 4; i++) {
            float x0 = v * i * i * 0.15f, x1 = v * (i + 1) * (i + 1) * 0.15f;
            Anatomia.tramo(vc, p, x0, y[i], z[i], x1, y[i + 1], z[i + 1] + 0.1f, 1, 0, 0, r[i], r[i] * 0.75f, r[i + 1], r[i + 1] * 0.75f, i % 2 == 0 ? Anatomia.CHAPA_B : Anatomia.CHAPA_A, Obras.metal(i + 30, 0.9f), luz, Anatomia.LIMPIO);
            if (i > 0)
                // la ranura encendida entre anillo y anillo
                Anatomia.tramo(vc, p, x0, y[i], z[i] + 0.13f, x0, y[i], z[i] - 0.02f, 1, 0, 0, r[i] * 0.99f, r[i] * 0.74f, r[i] * 0.99f, r[i] * 0.74f, Anatomia.VENA, late(o, i), Anatomia.BRILLO, Anatomia.LIMPIO);
            // la cresta
            Anatomia.tramo(vc, p, x0, y[i] + r[i] * 0.6f, z[i] - 0.3f, x0, y[i] + r[i] * 0.75f + 0.55f, z[i] - 0.85f, 1, 0, 0, 0.07f, 0.2f, 0.01f, 0.02f, Anatomia.FILO, Obras.metal(i + 33, 1.05f), luz, Anatomia.LIMPIO);
        }
        o.luz(0, -0.3f, -5.6f, 1.4f, 0.3f, o.color);
    }

    /**
     * Una pata, de la cadera (hx, hy, hz) a donde pisa (fx, fy, fz). La rodilla sale siempre hacia arriba. Si no llega, se estira un poco.
     */
    static void pata(VertexConsumer vc, PoseStack.Pose p, int luz, Obras.Obra o, float hx, float hy, float hz, float fx, float fy, float fz, int i) {
        float ty = fy + 0.5f, dx = fx - hx, dy = ty - hy, dz = fz - hz, d = Mth.sqrt(dx * dx + dy * dy + dz * dz), estira = Math.max(1, d / (MUSLO + ESPINILLA - 0.15f)), l1 = MUSLO * estira, l2 = ESPINILLA * estira;
        float plano = Math.max(0.01f, Mth.sqrt(dx * dx + dz * dz)), ux = dx / plano, uz = dz / plano;
        float a = (l1 * l1 - l2 * l2 + d * d) / (2 * d), h = Mth.sqrt(Math.max(0, l1 * l1 - a * a));
        // hacia arriba, pero perpendicular a la línea que va de la cadera al pie
        float q = dy / d, arx = -ux * (plano / d) * q, ary = 1 - q * q, arz = -uz * (plano / d) * q, al = Math.max(0.01f, Mth.sqrt(arx * arx + ary * ary + arz * arz));
        float kx = hx + dx / d * a + arx / al * h, ky = hy + dy / d * a + ary / al * h, kz = hz + dz / d * a + arz / al * h;
        // de lado a lado de la pata
        float nx = uz, nz = -ux;
        int acero = Obras.metal(i * 5, 0.88f), claro = Obras.metal(i * 5 + 1, 1), luce = late(o, i * 1.1f);
        // la cadera
        Anatomia.bloque(vc, p, hx, hy - 0.42f, hz, 0.5f, 0.5f, hx, hy + 0.42f, hz, 0.5f, 0.5f, 0.2f, Anatomia.CHAPA_C, acero, luz, Anatomia.LIMPIO);
        Celulas.caja(vc, p, hx + ux * 0.1f, hy, hz + uz * 0.1f, 0.47f, 0.2f, 0.47f, 0.785f, 0, Celulas.LUZ + i % 4, luce, Anatomia.BRILLO, Anatomia.LIMPIO);
        // el muslo: el hueso, la coraza de encima y los dos tendones de luz
        float mx = Mth.lerp(0.45f, hx, kx), my = Mth.lerp(0.45f, hy, ky), mz = Mth.lerp(0.45f, hz, kz);
        tramo(vc, p, hx, hy, hz, mx, my, mz, nx, nz, 0.3f, 0.36f, 0.42f, 0.46f, Anatomia.CHAPA_A, acero, luz);
        tramo(vc, p, mx, my, mz, kx, ky, kz, nx, nz, 0.42f, 0.46f, 0.26f, 0.28f, Anatomia.CHAPA_B, acero, luz);
        float bx = Mth.lerp(0.2f, hx, kx), by = Mth.lerp(0.2f, hy, ky) + 0.42f, bz = Mth.lerp(0.2f, hz, kz), cx = Mth.lerp(0.88f, hx, kx), cy = Mth.lerp(0.88f, hy, ky) + 0.4f, cz = Mth.lerp(0.88f, hz, kz);
        tramo(vc, p, bx, by, bz, cx, cy, cz, nx, nz, 0.3f, 0.1f, 0.42f, 0.13f, Anatomia.CHAPA_C, claro, luz);
        for (int s = -1; s <= 1; s += 2)
            vena(vc, p, hx + nx * 0.3f * s, hy, hz + nz * 0.3f * s, kx + nx * 0.3f * s, ky, kz + nz * 0.3f * s, nx, nz, 0.05f, luce);
        // la rodilla, con su púa
        Anatomia.bloque(vc, p, kx, ky - 0.36f, kz, 0.38f, 0.38f, kx, ky + 0.36f, kz, 0.38f, 0.38f, 0.15f, Anatomia.CHAPA_C, claro, luz, Anatomia.LIMPIO);
        Celulas.caja(vc, p, kx, ky, kz, 0.36f, 0.15f, 0.36f, 0.785f, 0, Celulas.LUZ + i % 4, luce, Anatomia.BRILLO, Anatomia.LIMPIO);
        tramo(vc, p, kx, ky + 0.2f, kz, kx + ux * 0.3f, ky + 1.35f, kz + uz * 0.3f, nx, nz, 0.17f, 0.17f, 0.01f, 0.01f, Anatomia.FILO, claro, luz);
        o.luz(kx, ky, kz, 0.9f, 0.3f, o.color);
        // la espinilla: una cuchilla larga con espolones por fuera
        float ex = Mth.lerp(0.3f, kx, fx), ey = Mth.lerp(0.3f, ky, ty), ez = Mth.lerp(0.3f, kz, fz);
        tramo(vc, p, kx, ky, kz, ex, ey, ez, nx, nz, 0.24f, 0.28f, 0.3f, 0.42f, Anatomia.CHAPA_A, acero, luz);
        tramo(vc, p, ex, ey, ez, fx, ty, fz, nx, nz, 0.3f, 0.42f, 0.12f, 0.14f, Anatomia.CHAPA_B, acero, luz);
        vena(vc, p, Mth.lerp(0.08f, kx, fx) + ux * 0.38f, Mth.lerp(0.08f, ky, ty), Mth.lerp(0.08f, kz, fz) + uz * 0.38f, Mth.lerp(0.85f, kx, fx) + ux * 0.2f, Mth.lerp(0.85f, ky, ty), Mth.lerp(0.85f, kz, fz) + uz * 0.2f, nx, nz, 0.06f, luce);
        for (int j = 0; j < 3; j++) {
            float w = 0.28f + 0.2f * j, sx = Mth.lerp(w, kx, fx) + ux * 0.3f, sy = Mth.lerp(w, ky, ty), sz = Mth.lerp(w, kz, fz) + uz * 0.3f;
            tramo(vc, p, sx, sy, sz, sx + ux * (0.75f - 0.15f * j), sy + 0.55f, sz + uz * (0.75f - 0.15f * j), nx, nz, 0.09f, 0.13f, 0.01f, 0.01f, Anatomia.FILO, claro, luz);
        }
        // el pie: el tobillo y tres garras que se agarran al suelo
        Celulas.caja(vc, p, fx, ty, fz, 0.2f, 0.12f, 0.2f, 0.785f, 0, Celulas.LUZ + 4, luce, Anatomia.BRILLO, Anatomia.LIMPIO);
        for (int j = -1; j <= 1; j++) {
            float g = j * 1.05f, s = Mth.sin(g), c = Mth.cos(g), vx = ux * c - uz * s, vz = uz * c + ux * s;
            tramo(vc, p, fx, ty, fz, fx + vx * 0.5f, fy + 0.42f, fz + vz * 0.5f, vz, -vx, 0.16f, 0.15f, 0.13f, 0.12f, Anatomia.CHAPA_C, claro, luz);
            tramo(vc, p, fx + vx * 0.5f, fy + 0.42f, fz + vz * 0.5f, fx + vx * 0.95f, fy - 0.05f, fz + vz * 0.95f, vz, -vx, 0.13f, 0.12f, 0.02f, 0.02f, Anatomia.FILO, claro, luz);
        }
        tramo(vc, p, fx, ty, fz, fx - ux * 0.55f, fy, fz - uz * 0.55f, nx, nz, 0.12f, 0.12f, 0.02f, 0.02f, Anatomia.FILO, acero, luz);
    }

    /** Dónde va cada edificio en la cubierta: un anillo alrededor del nido, dejando libre la proa. */
    static float[] sitio(int i, int cuantos) {
        float a = cuantos <= 1 ? Mth.PI : 0.95f + (Mth.TWO_PI - 1.9f) * i / (cuantos - 1);
        return new float[] { Mth.sin(a) * 2.95f, Mth.cos(a) * 2.95f, a };
    }
}
