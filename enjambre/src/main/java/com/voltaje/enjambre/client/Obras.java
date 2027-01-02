package com.voltaje.enjambre.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.voltaje.enjambre.client.Anatomia.Tela;

import net.minecraft.util.Mth;

/** Los edificios del nido: solo el dibujo, con el origen en el suelo y en bloques. Cada uno crece por partes y se mueve según lo que esté haciendo. */
public final class Obras {

    /** Cómo está lo que se dibuja. */
    public static final class Obra {
        /** De 0 (no ha salido) a 1 (crecido del todo), cuánto trabaja y por dónde va. */
        public float tiempo = 0, k = 1, trabaja = 0, avance = 0, lleno = 0;
        /** La luz del nido, y el color de lo que maneja: el mineral, el líquido… */
        public int color = 0x3CE8FF, tinta = 0xE2DED6, semilla = 0, paso = 0;
        /** A dónde apunta (desde el centro del suelo), cuánto lleva del golpe y hacia dónde mira. */
        public float ax = 0, ay = 0, az = 0, golpe = 0, gira = 0, cabecea = 0;
        /** Lo que maneja da luz por sí solo, como la lava. */
        public boolean arde = false;
        /** Los resplandores que hay que poner luego: x, y, z, tamaño, fuerza y color. */
        public final float[][] luces = new float[12][6];
        public int cuantas = 0;

        void luz(float x, float y, float z, float talla, float fuerza, int c) {
            if (cuantas >= luces.length || talla <= 0.01f)
                return;
            float[] l = luces[cuantas++];
            l[0] = x;
            l[1] = y;
            l[2] = z;
            l[3] = talla;
            l[4] = fuerza;
            l[5] = Float.intBitsToFloat(c & 0xFFFFFF);
        }
    }

    private static final int CANTO = 0xC8D8E8;
    private static final float[][] P = new float[8][3];

    private Obras() {
    }

    // ------------------------------------------------------------------ las piezas

    /** La parte i de la obra, de 0 a 1: van saliendo una detrás de otra. */
    static float sale(float k, float cuando) {
        float q = Mth.clamp((k - cuando) / 0.45f, 0, 1);
        return q * q * (3 - 2 * q);
    }

    static int metal(int n, float k) {
        return Celulas.mezcla(0xFFFFFF, k * (0.8f + 0.2f * Celulas.azar(n, 9)));
    }

    /** Una cara, puesta siempre mirando hacia fuera del punto que se dice. */
    static void cara(VertexConsumer vc, PoseStack.Pose p, float[] a, float[] b, float[] c, float[] d, float cx, float cy, float cz, Tela t, int color, int luz) {
        float ux = c[0] - a[0], uy = c[1] - a[1], uz = c[2] - a[2], vx = d[0] - b[0], vy = d[1] - b[1], vz = d[2] - b[2];
        // (d - a) x (b - a) es lo mismo que la mitad de las diagonales cruzadas: v x u
        float nx = vy * uz - vz * uy, ny = vz * ux - vx * uz, nz = vx * uy - vy * ux;
        float mx = (a[0] + b[0] + c[0] + d[0]) / 4 - cx, my = (a[1] + b[1] + c[1] + d[1]) / 4 - cy, mz = (a[2] + b[2] + c[2] + d[2]) / 4 - cz;
        if (nx * mx + ny * my + nz * mz >= 0)
            Anatomia.cara(vc, p, a, b, c, d, t, 0, 0, 1, 1, color, luz, Anatomia.LIMPIO);
        else
            Anatomia.cara(vc, p, b, a, d, c, t, 0, 0, 1, 1, color, luz, Anatomia.LIMPIO);
    }

    /** Un bloque de ocho esquinas: las cuatro de abajo y las cuatro de arriba, en el mismo orden. */
    static void prisma(VertexConsumer vc, PoseStack.Pose p, float[][] q, Tela t, Tela lados, int color, int luz) {
        float x = 0, y = 0, z = 0;
        for (float[] a : q) {
            x += a[0] / 8;
            y += a[1] / 8;
            z += a[2] / 8;
        }
        cara(vc, p, q[0], q[1], q[2], q[3], x, y, z, lados, color, luz);
        cara(vc, p, q[4], q[5], q[6], q[7], x, y, z, lados, color, luz);
        for (int i = 0; i < 4; i++) {
            int j = (i + 1) % 4;
            cara(vc, p, q[i], q[j], q[4 + j], q[4 + i], x, y, z, i == 0 ? t : lados, color, luz);
        }
    }

    /** Una placa de la coraza: alrededor del eje, desde el radio y la altura (r0, y0) hasta (r1, y1), con su grueso hacia fuera. */
    static void duela(VertexConsumer vc, PoseStack.Pose p, float ang, float medio, float r0, float y0, float r1, float y1, float grueso, Tela t, int color, int luz) {
        float dr = r1 - r0, dy = y1 - y0, l = Mth.sqrt(dr * dr + dy * dy);
        if (l < 1e-3f)
            return;
        float nr = dy / l * grueso, ny = -dr / l * grueso;
        for (int i = 0; i < 4; i++) {
            // 0 y 1, por fuera; 2 y 3, por dentro
            boolean fuera = i < 2;
            float a = ang + (i == 0 || i == 3 ? -medio : medio) * (fuera ? 0.94f : 1), s = Mth.sin(a), c = Mth.cos(a);
            float ra = r0 + (fuera ? nr : 0), rb = r1 + (fuera ? nr : 0);
            Anatomia.pone(P[i], s * ra, y0 + (fuera ? ny : 0), c * ra);
            Anatomia.pone(P[4 + i], s * rb, y1 + (fuera ? ny : 0), c * rb);
        }
        prisma(vc, p, P, t, Anatomia.FILO, color, luz);
    }

    /** Un trozo de tubo vivo entre dos puntos cualesquiera. */
    static void tubo(VertexConsumer vc, PoseStack.Pose p, float ax, float ay, float az, float ra, float bx, float by, float bz, float rb, float lx, float ly, float lz, int n, int color, int vena, int luz) {
        float dx = bx - ax, dy = by - ay, dz = bz - az, l = Mth.sqrt(dx * dx + dy * dy + dz * dz);
        if (l < 1e-4f)
            return;
        dx /= l;
        dy /= l;
        dz /= l;
        float q = lx * dx + ly * dy + lz * dz;
        lx -= dx * q;
        ly -= dy * q;
        lz -= dz * q;
        float m = Mth.sqrt(lx * lx + ly * ly + lz * lz);
        if (m < 1e-3f) {
            lx = dy;
            ly = -dx;
            lz = 0;
            m = Math.max(1e-3f, Mth.sqrt(lx * lx + ly * ly));
        }
        lx /= m;
        ly /= m;
        lz /= m;
        Metal.tubo(vc, p, ax, ay, az, ra, bx, by, bz, rb, lx, ly, lz, ly * dz - lz * dy, lz * dx - lx * dz, lx * dy - ly * dx, n, color, CANTO, vena, n * 0.38f, luz);
    }

    /** Un brazo curvo en el plano de un ángulo: sale de (r0, h0), se acerca a (r1, h1) y acaba en (r2, h2). Solo hasta donde ha crecido. */
    static void arco(VertexConsumer vc, PoseStack.Pose p, int luz, Obra o, float ang, float r0, float h0, float r1, float h1, float r2, float h2, int tramos, float g0, float g1, int n, float crece) {
        if (crece <= 0.02f)
            return;
        float s = Mth.sin(ang), c = Mth.cos(ang), ar = r0, ah = h0, ag = g0;
        for (int i = 1; i <= tramos; i++) {
            float q = crece * i / tramos, r = (1 - q) * (1 - q) * r0 + 2 * q * (1 - q) * r1 + q * q * r2, h = (1 - q) * (1 - q) * h0 + 2 * q * (1 - q) * h1 + q * q * h2;
            float late = Math.max(0, Mth.sin(q * 9 - o.tiempo * 0.12f + n)), g = Mth.lerp(q, g0, g1) * (1 + 0.16f * late * late * late) * (i == tramos && crece < 1 ? 0.25f : 1);
            tubo(vc, p, s * ar, ah, c * ar, ag, s * r, h, c * r, g, c, 0, -s, i + n, metal(i + n, 0.72f), Celulas.entre(o.color, 0xFFFFFF, 0.5f * late * late), luz);
            ar = r;
            ah = h;
            ag = g;
        }
    }

    /** Una gema de luz: dos puntas unidas por el medio. */
    static void gema(VertexConsumer vc, PoseStack.Pose p, float x, float y, float z, float r, float alto, int color) {
        for (int s = -1; s <= 1; s += 2)
            Anatomia.tramo(vc, p, x, y, z, x, y + alto * s, z, 1, 0, 0, r, r, 0.004f, 0.004f, Anatomia.OJO, Celulas.entre(color, 0xFFFFFF, 0.45f), Anatomia.BRILLO, Anatomia.LIMPIO);
    }

    /** El zócalo de placas, con nanites que van y vienen entre ellas. */
    static void zocalo(VertexConsumer vc, PoseStack.Pose p, int luz, Obra o, int placas, float fuera, float dentro, float alto, float k) {
        if (k <= 0.02f)
            return;
        for (int i = 0; i < placas; i++) {
            float a = (i + 0.5f) * Mth.TWO_PI / placas, resp = 0.015f * Mth.sin(o.tiempo * 0.07f + i * 1.7f);
            duela(vc, p, a, Mth.PI / placas * 0.9f, fuera * k, 0, (dentro + resp) * k, alto * k, 0.09f * k, i % 2 == 0 ? Anatomia.CHAPA_B : Anatomia.CHAPA_A, metal(i + o.semilla, 0.86f), luz);
            // la ranura de luz entre placa y placa
            float b = i * Mth.TWO_PI / placas, s = Mth.sin(b), c = Mth.cos(b);
            Anatomia.tramo(vc, p, s * fuera * 1.01f * k, 0.01f, c * fuera * 1.01f * k, s * dentro * 1.03f * k, alto * k, c * dentro * 1.03f * k, c, 0, -s, 0.025f * k, 0.02f * k, 0.018f * k, 0.015f * k, Anatomia.VENA,
                    Celulas.mezcla(o.color, 0.45f + 0.55f * Math.max(0, Mth.sin(o.tiempo * 0.09f - i * 0.8f))), Anatomia.BRILLO, Anatomia.LIMPIO);
        }
        for (int i = 0; i < 26; i++) {
            float gira = 0.006f + 0.012f * Celulas.azar(i, 3), a = Celulas.azar(i, 1) * Mth.TWO_PI + o.tiempo * (i % 2 == 0 ? gira : -gira), q = Celulas.azar(i, 2), r = Mth.lerp(q, fuera + 0.14f, dentro + 0.08f) * k;
            boolean luce = i % 6 == 0;
            Celulas.nanite(vc, p, Mth.sin(a) * r, (0.03f + alto * q + 0.02f) * k, Mth.cos(a) * r, 0.07f * k, a + (i % 2 == 0 ? Mth.HALF_PI : -Mth.HALF_PI), 0, luce, luce ? o.color : 0xFF8C97A2, luz);
        }
    }

    /** Al nacer, las nanites suben en remolino y se van quedando donde toca. */
    static void nace(VertexConsumer vc, PoseStack.Pose p, int luz, Obra o, float radio, float alto) {
        if (o.k >= 1)
            return;
        float f = Mth.sin(Mth.clamp(o.k, 0, 1) * Mth.PI);
        for (int i = 0; i < 150; i++) {
            float q = Mth.frac(Celulas.azar(i, 1) + o.tiempo * (0.012f + 0.01f * Celulas.azar(i, 2))), a = Celulas.azar(i, 3) * Mth.TWO_PI + o.tiempo * (0.09f + 0.05f * Celulas.azar(i, 4)) + q * 4, r = radio * (1.15f - 0.75f * q) * (0.6f + 0.5f * Celulas.azar(i, 5));
            boolean luce = i % 5 == 0;
            Celulas.nanite(vc, p, Mth.sin(a) * r, q * alto * Math.min(1, o.k * 1.6f + 0.15f), Mth.cos(a) * r, 0.1f * f, a + Mth.HALF_PI, -0.5f, luce, luce ? o.color : 0xFF98A4AE, luz);
        }
        o.luz(0, alto * o.k * 0.6f, 0, 1.3f * f, 0.5f, o.color);
    }

    // ------------------------------------------------------------------ el extractor de minerales

    public static void extractor(VertexConsumer vc, PoseStack ms, int luz, Obra o) {
        PoseStack.Pose p = ms.last();
        Anatomia.mira(p);
        float t = o.tiempo, uno = sale(o.k, 0), patas = sale(o.k, 0.18f), raiz = sale(o.k, 0.35f), flor = sale(o.k, 0.55f), w = o.trabaja;
        zocalo(vc, p, luz, o, 10, 0.98f, 0.62f, 0.3f, uno);
        // las patas, que tiemblan al tirar
        float tira = w * 0.04f * Mth.sin(t * 0.5f);
        for (int i = 0; i < 4; i++) {
            float a = i * Mth.HALF_PI + Mth.PI / 4;
            arco(vc, p, luz, o, a, 1.38f, 0, 1.62f, 1.75f + tira, 0.3f, 2.3f + tira, 9, 0.17f, 0.11f, i * 5, patas);
            float s = Mth.sin(a), c = Mth.cos(a);
            // la rodilla y la garra que se clava en el suelo
            if (patas > 0.5f) {
                duela(vc, p, a, 0.085f, 1.53f, 0.42f, 1.5f, 1.05f, 0.07f * patas, Anatomia.CHAPA_C, metal(i + 40, 0.95f), luz);
                for (int j = -1; j <= 1; j++)
                    Anatomia.tramo(vc, p, s * 1.36f + c * 0.07f * j, 0.16f, c * 1.36f - s * 0.07f * j, s * 1.62f + c * 0.2f * j, -0.04f, c * 1.62f - s * 0.2f * j, c, 0, -s, 0.055f, 0.05f, 0.012f, 0.012f, Anatomia.FILO, metal(i + j, 0.95f), luz, Anatomia.LIMPIO);
            }
        }
        // la raíz: bultos del mineral subiendo por dentro
        float alto = 2.3f * raiz, ay = -0.1f, ag = 0.3f;
        int n = 15;
        for (int i = 1; i <= n && raiz > 0.05f; i++) {
            float q = (float) i / n, y = alto * q, bulto = 0;
            for (int b = 0; b < 3; b++) {
                float d = Math.abs(Mth.frac(t * 0.011f * (0.3f + 1.4f * w) + b / 3f) * 1.2f - 0.1f - q) * 9;
                bulto = Math.max(bulto, 1 - d * d);
            }
            bulto = Math.max(0, bulto) * (0.25f + 0.75f * w);
            float g = (0.22f + 0.05f * Mth.sin(q * 11 - t * 0.1f) * 0.5f + 0.15f * bulto) * (1 - 0.15f * q);
            tubo(vc, p, 0, ay, 0, ag, 0, y, 0, g, 1, 0, 0, i, Celulas.entre(metal(i, 0.62f), o.tinta, 0.75f * bulto), Celulas.entre(o.color, o.tinta, bulto), luz);
            if (bulto > 0.5f)
                o.luz(0, y, 0, 0.45f * bulto, 0.3f * bulto, o.tinta);
            ay = y;
            ag = g;
        }
        // las uñas que escarban alrededor de la raíz
        for (int i = 0; i < 6 && uno > 0.6f; i++) {
            float a = i * Mth.TWO_PI / 6 + 0.25f, q = Math.max(0, Mth.sin(t * 0.22f * (0.3f + w) + i * 2.1f)), s = Mth.sin(a), c = Mth.cos(a), r = 0.56f, y = 0.5f + 0.16f * q * (0.3f + w);
            Anatomia.tramo(vc, p, s * 0.6f, 0.26f, c * 0.6f, s * r, y, c * r, c, 0, -s, 0.07f, 0.06f, 0.06f, 0.05f, Anatomia.FILO, metal(i, 0.8f), luz, Anatomia.LIMPIO);
            Anatomia.tramo(vc, p, s * r, y, c * r, s * 0.27f, 0.02f + 0.1f * q, c * 0.27f, c, 0, -s, 0.06f, 0.05f, 0.01f, 0.01f, Anatomia.FILO, metal(i + 3, 0.95f), luz, Anatomia.LIMPIO);
        }
        // la corona: se abre cuando llega un bulto
        float abre = 0.35f + 0.65f * (0.5f + 0.5f * Mth.sin(t * 0.07f * (0.4f + 1.2f * w)));
        corona(vc, p, luz, o, 7, 2.22f + tira, 0.3f, 0.45f + 0.28f * abre, 0.62f, flor, Anatomia.CHAPA_A);
        if (flor > 0.3f) {
            float y = 2.95f + 0.06f * Mth.sin(t * 0.06f);
            for (int i = 0; i < 24; i++) {
                float a = i * 2.4f + t * (0.05f + 0.05f * Celulas.azar(i, 2)), r = 0.34f + 0.16f * Celulas.azar(i, 3), yy = y + (Celulas.azar(i, 4) - 0.5f) * 0.6f;
                boolean luce = i % 4 == 0;
                Celulas.nanite(vc, p, Mth.sin(a) * r * flor, yy, Mth.cos(a) * r * flor, 0.075f * flor, a + Mth.HALF_PI, 0, luce, luce ? o.color : Celulas.entre(0xFF98A4AE, o.tinta, i % 3 == 0 ? 0.8f : 0), luz);
            }
            o.luz(0, y, 0, 0.75f * flor, 0.35f + 0.25f * w, o.color);
        }
        nace(vc, p, luz, o, 1.5f, 3);
    }

    /** Pétalos alrededor de una boca: del radio r0 a la altura y, hasta r1 y otro tanto más arriba. */
    static void corona(VertexConsumer vc, PoseStack.Pose p, int luz, Obra o, int cuantos, float y, float r0, float r1, float alto, float k, Tela t) {
        if (k <= 0.03f)
            return;
        for (int i = 0; i < cuantos; i++) {
            float a = i * Mth.TWO_PI / cuantos, m = Mth.PI / cuantos;
            duela(vc, p, a, m * 0.82f, r0, y, Mth.lerp(0.55f, r0, r1) + 0.05f, y + alto * 0.5f * k, 0.07f * k, t, metal(i + 60, 0.88f), luz);
            duela(vc, p, a, m * 0.66f, Mth.lerp(0.55f, r0, r1) + 0.02f, y + alto * 0.46f * k, r1, y + alto * k, 0.05f * k, Anatomia.CHAPA_C, metal(i + 70, 1), luz);
            float s = Mth.sin(a), c = Mth.cos(a);
            Anatomia.tramo(vc, p, s * r1, y + alto * k, c * r1, s * (r1 + 0.03f), y + (alto + 0.2f) * k, c * (r1 + 0.03f), c, 0, -s, 0.06f * k, 0.03f * k, 0.005f, 0.005f, Anatomia.FILO, metal(i, 1), luz, Anatomia.LIMPIO);
        }
    }

    // ------------------------------------------------------------------ el manantial

    public static void manantial(VertexConsumer vc, PoseStack ms, int luz, Obra o) {
        PoseStack.Pose p = ms.last();
        Anatomia.mira(p);
        float t = o.tiempo, uno = sale(o.k, 0), tallo = sale(o.k, 0.2f), cuenco = sale(o.k, 0.45f), w = o.trabaja;
        zocalo(vc, p, luz, o, 8, 0.72f, 0.42f, 0.24f, uno);
        // las raíces que se meten en la tierra
        for (int i = 0; i < 6; i++) {
            float a = i * Mth.TWO_PI / 6 + 0.4f + 0.06f * Mth.sin(t * 0.04f + i * 2), largo = 1.15f + 0.3f * Celulas.azar(i, 7);
            arco(vc, p, luz, o, a, 0.5f, 0.2f, largo * 0.85f, 0.42f, largo, -0.12f, 7, 0.1f, 0.035f, i * 7 + 2, uno);
        }
        // el tallo: tres tubos trenzados por los que sube
        for (int h = 0; h < 3 && tallo > 0.03f; h++) {
            float ax = 0, ay = 0, az = 0, ag = 0.12f;
            for (int i = 0; i <= 10; i++) {
                float q = tallo * i / 10, a = h * Mth.TWO_PI / 3 + q * 3.4f + 0.05f * Mth.sin(t * 0.05f), r = 0.3f - 0.3f * q * (1 - q) * 1.5f, x = Mth.sin(a) * r, y = 0.12f + 1.05f * q, z = Mth.cos(a) * r;
                float d = Math.abs(Mth.frac(t * 0.018f * (0.3f + w) + h / 3f) * 1.3f - 0.15f - q) * 6, bulto = Math.max(0, 1 - d * d) * (0.3f + 0.7f * w), g = 0.11f + 0.05f * bulto;
                if (i > 0)
                    tubo(vc, p, ax, ay, az, ag, x, y, z, g, Mth.cos(a), 0, -Mth.sin(a), i + h * 3, Celulas.entre(metal(i + h, 0.68f), o.tinta, 0.7f * bulto), Celulas.entre(o.color, o.tinta, 0.5f + 0.5f * bulto), luz);
                ax = x;
                ay = y;
                az = z;
                ag = g;
            }
        }
        // el cuenco de pétalos
        float resp = 0.03f * Mth.sin(t * 0.05f);
        for (int i = 0; i < 9 && cuenco > 0.03f; i++) {
            float a = i * Mth.TWO_PI / 9, m = Mth.PI / 9;
            duela(vc, p, a, m * 0.96f, 0.2f, 1.1f, 0.68f * cuenco, 1.28f, 0.07f, Anatomia.CHAPA_B, metal(i + 20, 0.82f), luz);
            duela(vc, p, a, m * 0.9f, 0.68f * cuenco, 1.28f, (0.86f + resp) * cuenco, 1.28f + 0.44f * cuenco, 0.07f, i % 2 == 0 ? Anatomia.CHAPA_A : Anatomia.CHAPA_B, metal(i + 30, 0.92f), luz);
            if (i % 2 == 0 || i == 8)
                duela(vc, p, a, m * 0.5f, (0.86f + resp) * cuenco, 1.28f + 0.44f * cuenco, (0.74f + resp) * cuenco, 1.28f + 0.86f * cuenco, 0.05f, Anatomia.CHAPA_C, metal(i + 50, 1), luz);
        }
        // el líquido, flotando en el cuenco
        float lleno = Mth.clamp(o.lleno, 0, 1), r = (0.16f + 0.5f * (float) Math.cbrt(lleno)) * cuenco;
        if (r > 0.05f) {
            float y = 1.32f + r * 0.72f + 0.03f * Mth.sin(t * 0.08f);
            bola(vc, p, 0, y, 0, r, t, 0.05f + 0.04f * w, o.tinta, o.arde ? Anatomia.BRILLO : luz);
            o.luz(0, y, 0, r * 2, o.arde ? 0.55f : 0.16f, o.tinta);
            for (int i = 0; i < 12; i++) {
                float q = Mth.frac(t * 0.012f + Celulas.azar(i, 1)), a = Celulas.azar(i, 2) * Mth.TWO_PI + q * 3, rr = r * (1.25f + 0.25f * Mth.sin(q * Mth.PI));
                Celulas.nanite(vc, p, Mth.sin(a) * rr, y - r * 0.4f + q * r * 1.9f, Mth.cos(a) * rr, 0.07f * Mth.sin(q * Mth.PI), a + Mth.HALF_PI, -0.7f, i % 3 == 0, i % 3 == 0 ? o.color : o.tinta, luz);
            }
        }
        nace(vc, p, luz, o, 1.1f, 2.1f);
    }

    /** Una bola de líquido que no para de moverse. */
    static void bola(VertexConsumer vc, PoseStack.Pose p, float x, float y, float z, float r, float t, float onda, int color, int luz) {
        int filas = 8, cols = 14;
        for (int j = 0; j < filas; j++)
            for (int i = 0; i < cols; i++) {
                float[][] q = { P[0], P[1], P[2], P[3] };
                for (int k = 0; k < 4; k++) {
                    int jj = j + (k < 2 ? 0 : 1), ii = i + (k == 1 || k == 2 ? 1 : 0);
                    float b = Mth.PI * jj / filas, a = Mth.TWO_PI * (ii % cols) / cols, rr = r * (1 + onda * (Mth.sin(t * 0.13f + a * 3 + b * 2) + Mth.sin(t * 0.1f - b * 5 + a)));
                    Anatomia.pone(q[k], x + Mth.sin(b) * Mth.sin(a) * rr, y + Mth.cos(b) * rr * 0.86f, z + Mth.sin(b) * Mth.cos(a) * rr);
                }
                for (int k = 0; k < 4; k++) {
                    float[] o = q[k];
                    float nx = (o[0] - x) / r, ny = (o[1] - y) / r, nz = (o[2] - z) / r, l = Math.max(0.01f, Mth.sqrt(nx * nx + ny * ny + nz * nz));
                    nx /= l;
                    ny /= l;
                    nz /= l;
                    float veta = 0.5f + 0.5f * Mth.sin(t * 0.06f + o[0] * 7 + o[1] * 9 - o[2] * 6);
                    int c = Anatomia.suma(Celulas.entre(Celulas.mezcla(color, 0.72f), Celulas.entre(color, 0xFFFFFF, 0.35f), veta * veta), 1, Celulas.entre(color, 0xFFFFFF, 0.7f), 0.6f * Anatomia.canto(p, o[0], o[1], o[2], nx, ny, nz));
                    // la tela lisa de la luz, que así se tiñe del todo
                    Anatomia.punto(vc, p, o[0], o[1], o[2], nx, ny, nz, 66 + (k == 1 || k == 2 ? 6 : 0) + 8, 226 + (k < 2 ? 0 : 6) + 8, c, luz, Anatomia.LIMPIO);
                }
            }
    }

    // ------------------------------------------------------------------ la fábrica viva

    /** Qué está haciendo la fábrica, para moverse de una manera o de otra. */
    public static final int JUNTA = 0, FUNDE = 1, APLASTA = 2, MEZCLA = 3, CORTA = 4, MONTA = 5;
    /** La altura de lo que está fabricando. */
    public static final float MESA = 1.02f;

    public static void fabrica(VertexConsumer vc, PoseStack ms, int luz, Obra o) {
        PoseStack.Pose p = ms.last();
        Anatomia.mira(p);
        float t = o.tiempo, uno = sale(o.k, 0), mesa = sale(o.k, 0.15f), brazos = sale(o.k, 0.3f), arriba = sale(o.k, 0.5f), w = o.trabaja;
        zocalo(vc, p, luz, o, 12, 1.42f, 1.16f, 0.34f, uno);
        // la plataforma: un disco de ocho gajos
        for (int i = 0; i < 8; i++) {
            float a = (i + 0.5f) * Mth.PI / 4;
            duela(vc, p, a, Mth.PI / 8 * 0.97f, 0.5f * uno, 0.3f * uno, 1.18f * uno, 0.3f * uno, -0.05f, Anatomia.CHAPA_A, metal(i, 0.74f), luz);
            // la mesa de en medio
            duela(vc, p, a, Mth.PI / 8 * 0.9f, 0.52f * mesa, 0.3f, 0.4f * mesa, 0.3f + 0.3f * mesa, 0.06f, Anatomia.CHAPA_B, metal(i + 12, 0.95f), luz);
            duela(vc, p, a, Mth.PI / 8, 0.02f, 0.3f + 0.28f * mesa, 0.4f * mesa, 0.3f + 0.28f * mesa, -0.03f, Anatomia.CHAPA_C, metal(i + 20, 0.6f), luz);
            float b = i * Mth.PI / 4 + t * 0.02f, s = Mth.sin(b), c = Mth.cos(b);
            Celulas.caja(vc, p, s * 0.3f, 0.3f + 0.31f * mesa, c * 0.3f, 0.06f, 0.012f, 0.03f, b, 0, Celulas.LUZ + 4, Celulas.mezcla(o.paso == FUNDE && w > 0.1f ? 0xFF8A2A : o.color, 0.5f + 0.5f * Mth.sin(t * 0.15f + i)), Anatomia.BRILLO, Anatomia.LIMPIO);
        }
        // los arcos de arriba y la cabeza de la prensa
        for (int i = 0; i < 4; i++)
            arco(vc, p, luz, o, i * Mth.HALF_PI, 1.28f, 0.2f, 1.62f, 2.5f, 0.2f, 2.72f, 10, 0.15f, 0.12f, i * 6 + 1, arriba);
        if (arriba > 0.6f) {
            float golpe = o.paso == APLASTA ? w * (float) Math.pow(Math.max(0, Mth.sin(t * 0.16f)), 3) : 0, y = 2.3f - golpe * (2.3f - MESA - 0.28f), k = (arriba - 0.6f) / 0.4f;
            tubo(vc, p, 0, 2.75f, 0, 0.16f * k, 0, y + 0.2f, 0, 0.13f * k, 1, 0, 0, 3, metal(3, 0.8f), o.color, luz);
            for (int i = 0; i < 8; i++) {
                float a = (i + 0.5f) * Mth.PI / 4;
                duela(vc, p, a, Mth.PI / 8 * 0.95f, 0.36f * k, y - 0.1f, 0.22f * k, y + 0.24f, 0.05f, Anatomia.CHAPA_B, metal(i + 33, 0.92f), luz);
                duela(vc, p, a, Mth.PI / 8, 0.01f, y - 0.1f, 0.36f * k, y - 0.1f, 0.05f, Anatomia.CHAPA_C, metal(i + 44, 0.7f), luz);
            }
            gema(vc, p, 0, 2.95f, 0, 0.1f * k, 0.2f * k, o.color);
            o.luz(0, 2.95f, 0, 0.5f * k, 0.5f, o.color);
        }
        // los cuatro brazos
        for (int i = 0; i < 4 && brazos > 0.1f; i++) {
            float a = i * Mth.HALF_PI + Mth.PI / 4, tic = o.paso == MEZCLA ? 0 : Mth.sin(t * (o.paso == CORTA ? 0.5f : 0.3f) + i * 1.57f);
            float gira = o.paso == MEZCLA ? t * 0.16f * w : 0.2f * Mth.sin(t * 0.11f + i) * w, cerca = w * (o.paso == APLASTA ? 0.55f : 1);
            float r = Mth.lerp(cerca, 0.78f + 0.05f * Mth.sin(t * 0.05f + i), 0.36f + 0.07f * tic), y = Mth.lerp(cerca, 1.55f + 0.05f * Mth.sin(t * 0.06f + i * 2), MESA + 0.16f + 0.13f * tic);
            brazo(vc, p, luz, o, a, r * Mth.sin(a + gira * cerca), y, r * Mth.cos(a + gira * cerca), brazos, i);
        }
        if (w > 0.05f) {
            // lo que salta mientras trabaja
            int c = o.paso == FUNDE ? 0xFFB04A : Celulas.entre(o.color, 0xFFFFFF, 0.3f);
            for (int i = 0; i < 22; i++) {
                float q = Mth.frac(t * 0.045f + Celulas.azar(i, 1)), a = Celulas.azar(i, 2) * Mth.TWO_PI + Mth.floor(t * 0.045f + Celulas.azar(i, 1)) * 2.1f, r = 0.1f + 0.55f * q;
                Celulas.vuela(vc, p, Mth.sin(a) * r, MESA + 0.1f + 0.7f * q * (1.2f - q), Mth.cos(a) * r, Mth.sin(a), 0.9f - 1.6f * q, Mth.cos(a), 0.065f * (1 - q) * w, i % 2 == 0, i % 2 == 0 ? c : 0xFF98A4AE, luz);
            }
            o.luz(0, MESA, 0, (0.7f + 0.15f * Mth.sin(t * 0.6f)) * w, o.paso == FUNDE ? 0.7f : 0.4f, c);
        }
        nace(vc, p, luz, o, 1.6f, 2.8f);
    }

    /** Un brazo de dos huesos con tres dedos, que llega hasta ese punto desde su hombro. */
    private static void brazo(VertexConsumer vc, PoseStack.Pose p, int luz, Obra o, float ang, float tx, float ty, float tz, float k, int n) {
        float s = Mth.sin(ang), c = Mth.cos(ang), hx = s * 1.02f, hy = 0.5f, hz = c * 1.02f, l1 = 0.78f, l2 = 0.72f;
        duela(vc, p, ang, 0.2f, 1.14f, 0.3f, 1.06f, 0.62f * k, 0.1f, Anatomia.CHAPA_A, metal(n + 80, 0.9f), luz);
        float dx = tx - hx, dy = ty - hy, dz = tz - hz, d = Mth.clamp(Mth.sqrt(dx * dx + dy * dy + dz * dz), 0.1f, l1 + l2 - 0.02f);
        float m = Mth.sqrt(dx * dx + dy * dy + dz * dz);
        dx /= m;
        dy /= m;
        dz /= m;
        float q = (l1 * l1 - l2 * l2 + d * d) / (2 * d), alto = Mth.sqrt(Math.max(0, l1 * l1 - q * q));
        // el codo, hacia arriba y hacia fuera
        float ux = s * 0.7f, uy = 1, uz = c * 0.7f, e = ux * dx + uy * dy + uz * dz;
        ux -= dx * e;
        uy -= dy * e;
        uz -= dz * e;
        float ul = Mth.sqrt(ux * ux + uy * uy + uz * uz);
        float cx = hx + dx * q + ux / ul * alto, cy = hy + dy * q + uy / ul * alto, cz = hz + dz * q + uz / ul * alto;
        cx = Mth.lerp(k, hx, cx);
        cy = Mth.lerp(k, hy, cy);
        cz = Mth.lerp(k, hz, cz);
        float fx = Mth.lerp(k, hx, hx + dx * d), fy = Mth.lerp(k, hy, hy + dy * d), fz = Mth.lerp(k, hz, hz + dz * d);
        tubo(vc, p, hx, hy - 0.1f, hz, 0.14f, (hx + cx) / 2, (hy + cy) / 2, (hz + cz) / 2, 0.11f, c, 0, -s, n, metal(n, 0.7f), o.color, luz);
        tubo(vc, p, (hx + cx) / 2, (hy + cy) / 2, (hz + cz) / 2, 0.11f, cx, cy, cz, 0.12f, c, 0, -s, n + 1, metal(n + 1, 0.75f), o.color, luz);
        tubo(vc, p, cx, cy, cz, 0.12f, (cx + fx) / 2, (cy + fy) / 2, (cz + fz) / 2, 0.085f, c, 0, -s, n + 2, metal(n + 2, 0.7f), o.color, luz);
        tubo(vc, p, (cx + fx) / 2, (cy + fy) / 2, (cz + fz) / 2, 0.085f, fx, fy, fz, 0.07f, c, 0, -s, n + 3, metal(n + 3, 0.75f), o.color, luz);
        gema(vc, p, cx + ux / ul * 0.1f, cy + uy / ul * 0.1f, cz + uz / ul * 0.1f, 0.05f, 0.08f, o.color);
        // la mano, hacia lo que fabrica
        float vx = -fx, vy = MESA - 0.05f - fy, vz = -fz, vl = Math.max(0.05f, Mth.sqrt(vx * vx + vy * vy + vz * vz)), ab = 0.07f + 0.05f * Mth.sin(o.tiempo * 0.3f + n);
        vx *= 0.24f / vl;
        vy *= 0.24f / vl;
        vz *= 0.24f / vl;
        for (int i = -1; i <= 1; i++) {
            float ox = c * ab * i, oz = -s * ab * i, oy = i == 0 ? ab : -ab * 0.4f;
            Anatomia.tramo(vc, p, fx, fy, fz, fx + vx * 0.5f + ox * 1.5f, fy + vy * 0.5f + oy * 1.5f, fz + vz * 0.5f + oz * 1.5f, c, 0, -s, 0.045f, 0.04f, 0.035f, 0.03f, Anatomia.FILO, metal(i, 0.95f), luz, Anatomia.LIMPIO);
            Anatomia.tramo(vc, p, fx + vx * 0.5f + ox * 1.5f, fy + vy * 0.5f + oy * 1.5f, fz + vz * 0.5f + oz * 1.5f, fx + vx + ox * 0.5f, fy + vy + oy * 0.5f, fz + vz + oz * 0.5f, c, 0, -s, 0.035f, 0.03f, 0.006f, 0.006f, Anatomia.FILO, metal(i, 1), luz, Anatomia.LIMPIO);
        }
    }

    // ------------------------------------------------------------------ el estómago

    /** La altura de la boca del estómago. */
    public static final float BOCA = 1.5f;

    public static void estomago(VertexConsumer vc, PoseStack ms, int luz, Obra o) {
        PoseStack.Pose p = ms.last();
        Anatomia.mira(p);
        float t = o.tiempo, uno = sale(o.k, 0), tripa = sale(o.k, 0.2f), boca = sale(o.k, 0.5f), w = o.trabaja, masca = Mth.sin(t * 0.38f) * w;
        zocalo(vc, p, luz, o, 9, 0.98f, 0.7f, 0.22f, uno);
        // los intestinos, que dan la vuelta por el suelo
        for (int i = 0; i < 3; i++) {
            float a0 = i * Mth.TWO_PI / 3, ax = 0, ay = 0, az = 0, ag = 0;
            for (int j = 0; j <= 9; j++) {
                float q = uno * j / 9, a = a0 + q * 1.9f, r = 1.02f + 0.18f * Mth.sin(q * Mth.PI), d = Math.abs(Mth.frac(t * 0.012f * (0.3f + w) + i * 0.3f) * 1.3f - 0.15f - q) * 6, bulto = Math.max(0, 1 - d * d) * (0.3f + 0.7f * w), g = 0.1f + 0.06f * bulto;
                float x = Mth.sin(a) * r, y = 0.1f + 0.16f * Mth.sin(q * Mth.PI), z = Mth.cos(a) * r;
                if (j > 0)
                    tubo(vc, p, ax, ay, az, ag, x, y, z, g, 0, 1, 0, j + i * 4, Celulas.entre(metal(i + j, 0.62f), o.tinta, 0.6f * bulto), Celulas.entre(o.color, o.tinta, bulto), luz);
                ax = x;
                ay = y;
                az = z;
                ag = g;
            }
        }
        // la tripa: tres filas de placas que se hinchan y se encogen
        float[] alto = { 0.14f, 0.56f, 1.02f, 1.4f }, ancho = { 0.56f, 0.9f, 0.88f, 0.6f };
        int n = 10;
        for (int f = 0; f < 3; f++)
            for (int i = 0; i < n; i++) {
                float a = (i + (f % 2) * 0.5f) * Mth.TWO_PI / n, late = 0.05f * Mth.sin(t * 0.13f - f * 1.3f) * (0.5f + w) + 0.05f * masca * (f == 1 ? 1 : -0.6f);
                float r0 = (ancho[f] + (f > 0 ? late : 0)) * tripa, r1 = (ancho[f + 1] + (f < 2 ? late : 0)) * tripa;
                duela(vc, p, a, Mth.PI / n * 0.94f, r0, alto[f] * tripa, r1, alto[f + 1] * tripa, 0.075f * tripa, f == 1 ? Anatomia.CHAPA_B : Anatomia.CHAPA_A, metal(i + f * 11, 0.8f + 0.05f * f), luz);
                float b = a + Mth.PI / n, s = Mth.sin(b), c = Mth.cos(b);
                Anatomia.tramo(vc, p, s * r0 * 0.99f, alto[f] * tripa, c * r0 * 0.99f, s * r1 * 0.99f, alto[f + 1] * tripa, c * r1 * 0.99f, c, 0, -s, 0.05f * tripa, 0.03f, 0.05f * tripa, 0.03f, Anatomia.VENA,
                        Celulas.entre(Celulas.mezcla(o.color, 0.4f + 0.3f * Mth.sin(t * 0.13f - f * 1.3f)), o.tinta, 0.35f * w), Anatomia.BRILLO, Anatomia.LIMPIO);
            }
        // la baba de dentro
        if (boca > 0.1f) {
            bola(vc, p, 0, 1.24f, 0, 0.52f * boca, t, 0.03f + 0.03f * w, Celulas.entre(o.color, 0x8CFF4A, 0.55f), Anatomia.BRILLO);
            o.luz(0, 1.45f, 0, 0.8f * boca, 0.35f + 0.25f * w, Celulas.entre(o.color, 0x8CFF4A, 0.5f));
        }
        // la boca: dos filas de dientes que se abren para tragar
        float abre = Mth.clamp(0.62f + 0.12f * Mth.sin(t * 0.05f) + 0.5f * masca + 0.5f * o.golpe, 0, 1.25f);
        for (int i = 0; i < 14 && boca > 0.05f; i++) {
            float a = i * Mth.TWO_PI / 14, s = Mth.sin(a), c = Mth.cos(a);
            boolean largo = i % 2 == 0;
            float h = (largo ? 0.55f : 0.36f) * boca, r0 = 0.58f, r1 = r0 + 0.16f * abre, r2 = Mth.lerp(abre, 0.1f, 0.62f);
            Anatomia.tramo(vc, p, s * r0, 1.36f, c * r0, s * r1, 1.38f + h * 0.55f, c * r1, c, 0, -s, 0.1f, 0.06f, 0.075f, 0.05f, largo ? Anatomia.CHAPA_C : Anatomia.FILO, metal(i, 0.95f), luz, Anatomia.LIMPIO);
            Anatomia.tramo(vc, p, s * r1, 1.38f + h * 0.55f, c * r1, s * r2, 1.38f + h, c * r2, c, 0, -s, 0.075f, 0.05f, 0.006f, 0.006f, Anatomia.FILO, metal(i + 5, 1), luz, Anatomia.LIMPIO);
        }
        for (int i = 0; i < 18 && w > 0.05f; i++) {
            // burbujas
            float q = Mth.frac(t * 0.025f + Celulas.azar(i, 1)), a = Celulas.azar(i, 2) * Mth.TWO_PI + Mth.floor(t * 0.025f + Celulas.azar(i, 1)) * 2.4f, r = 0.36f * Celulas.azar(i, 3);
            Celulas.caja(vc, p, Mth.sin(a) * r, 1.5f + 0.9f * q, Mth.cos(a) * r, 0.035f * (1 - q), 0.035f * (1 - q), 0.035f * (1 - q), t * 0.1f + i, 0.5f, Celulas.LUZ + 4, Celulas.entre(o.color, 0xA8FF6A, 0.6f), Anatomia.BRILLO, Anatomia.LIMPIO);
        }
        nace(vc, p, luz, o, 1.2f, 2);
    }

    // ------------------------------------------------------------------ las defensas

    /** El tentáculo: se mece mirando alrededor y, cuando toca, cae de golpe donde apunta. */
    public static void tentaculo(VertexConsumer vc, PoseStack ms, int luz, Obra o) {
        PoseStack.Pose p = ms.last();
        Anatomia.mira(p);
        float t = o.tiempo, uno = sale(o.k, 0), crece = sale(o.k, 0.25f), g = o.golpe;
        zocalo(vc, p, luz, o, 8, 0.78f, 0.44f, 0.3f, uno);
        for (int i = 0; i < 8 && uno > 0.5f; i++) {
            float a = (i + 0.5f) * Mth.PI / 4, s = Mth.sin(a), c = Mth.cos(a);
            Anatomia.tramo(vc, p, s * 0.5f, 0.24f, c * 0.5f, s * (0.52f + 0.06f * Mth.sin(t * 0.07f + i)), 0.72f * uno, c * 0.52f, c, 0, -s, 0.1f, 0.06f, 0.01f, 0.01f, Anatomia.CHAPA_C, metal(i, 0.95f), luz, Anatomia.LIMPIO);
        }
        // de pie se enrosca un poco; al atacar se echa atrás y luego cae
        float a = o.gira, sa = Mth.sin(a), ca = Mth.cos(a), mece = t * 0.045f + o.semilla;
        float echa = g > 0 && g < 0.35f ? Mth.sin(g / 0.35f * Mth.HALF_PI) : 0, cae = g >= 0.35f ? Mth.sin(Mth.clamp((g - 0.35f) / 0.2f, 0, 1) * Mth.HALF_PI) * Mth.clamp((1 - g) / 0.3f, 0, 1) : 0;
        float bx = sa * (0.5f - 1.3f * echa) + 0.28f * Mth.sin(mece), by = 3.1f + 0.5f * echa, bz = ca * (0.5f - 1.3f * echa) + 0.28f * Mth.cos(mece * 0.8f);
        float tx = sa * (1.15f - 1.9f * echa) + 0.22f * Mth.sin(mece * 1.4f), ty = 2.35f + 0.9f * echa + 0.14f * Mth.sin(mece * 1.1f), tz = ca * (1.15f - 1.9f * echa) + 0.22f * Mth.cos(mece);
        tx = Mth.lerp(cae, tx, o.ax);
        ty = Mth.lerp(cae, ty, o.ay);
        tz = Mth.lerp(cae, tz, o.az);
        bx = Mth.lerp(cae, bx, o.ax * 0.45f);
        by = Mth.lerp(cae, by, Math.max(2.2f, o.ay + 2));
        bz = Mth.lerp(cae, bz, o.az * 0.45f);
        int n = 16;
        float px = 0, py = 0.1f, pz = 0, pg = 0.34f * uno;
        for (int i = 1; i <= n && crece > 0.03f; i++) {
            float q = crece * i / n, m = 1 - q, c0 = m * m * m, c1 = 3 * m * m * q, c2 = 3 * m * q * q, c3 = q * q * q;
            float x = c1 * bx * 0.1f + c2 * bx + c3 * tx, y = c0 * 0.1f + c1 * 1.5f + c2 * by + c3 * ty, z = c1 * bz * 0.1f + c2 * bz + c3 * tz;
            float late = Math.max(0, Mth.sin(q * 9 - t * 0.14f)), gordo = Mth.lerp(q, 0.3f, 0.09f) * (1 + 0.14f * late * late) * (i == n && crece < 1 ? 0.3f : 1);
            tubo(vc, p, px, py, pz, pg, x, y, z, gordo, ca, 0, -sa, i, metal(i, 0.7f), Celulas.entre(o.color, 0xFFFFFF, 0.5f * late * late + 0.5f * echa), luz);
            // púas por el lomo
            if (i % 2 == 0 && i < n - 1) {
                float dx = x - px, dy = y - py, dz = z - pz, l = Math.max(0.01f, Mth.sqrt(dx * dx + dy * dy + dz * dz)), ux = -sa * dy / l, uy = (sa * dx + ca * dz) / l, uz = -ca * dy / l;
                Anatomia.tramo(vc, p, x + ux * gordo * 0.7f, y + uy * gordo * 0.7f, z + uz * gordo * 0.7f, x + ux * (gordo + 0.24f * (1 - q * 0.5f)) + dx * 0.3f, y + uy * (gordo + 0.24f) + dy * 0.3f, z + uz * (gordo + 0.24f * (1 - q * 0.5f)) + dz * 0.3f, ca, 0, -sa, 0.06f, 0.05f, 0.005f, 0.005f, Anatomia.FILO,
                        metal(i, 1), luz, Anatomia.LIMPIO);
            }
            if (i == n && crece >= 0.99f) {
                // la maza de la punta, con garfios
                float dx = x - px, dy = y - py, dz = z - pz, l = Math.max(0.01f, Mth.sqrt(dx * dx + dy * dy + dz * dz));
                dx /= l;
                dy /= l;
                dz /= l;
                tubo(vc, p, x, y, z, 0.09f, x + dx * 0.16f, y + dy * 0.16f, z + dz * 0.16f, 0.17f, ca, 0, -sa, i + 1, metal(i, 0.9f), o.color, luz);
                tubo(vc, p, x + dx * 0.16f, y + dy * 0.16f, z + dz * 0.16f, 0.17f, x + dx * 0.34f, y + dy * 0.34f, z + dz * 0.34f, 0.08f, ca, 0, -sa, i + 2, metal(i, 0.9f), o.color, luz);
                float ux = ca, uz = -sa, vx = dy * uz, vy = dz * ux - dx * uz, vz = -dy * ux;
                for (int k = 0; k < 4; k++) {
                    float b = k * Mth.HALF_PI + 0.4f, sb = Mth.sin(b) * 0.2f, cb = Mth.cos(b) * 0.2f, ex = ux * sb + vx * cb, ey = vy * cb, ez = uz * sb + vz * cb;
                    Anatomia.tramo(vc, p, x + dx * 0.2f + ex * 0.5f, y + dy * 0.2f + ey * 0.5f, z + dz * 0.2f + ez * 0.5f, x + dx * 0.56f + ex * 1.15f, y + dy * 0.56f + ey * 1.15f, z + dz * 0.56f + ez * 1.15f, ux, 0, uz, 0.06f, 0.05f, 0.006f, 0.006f, Anatomia.FILO, metal(k, 1), luz, Anatomia.LIMPIO);
                }
                o.luz(x + dx * 0.2f, y + dy * 0.2f, z + dz * 0.2f, 0.4f + 0.3f * echa, 0.35f + 0.4f * echa, o.color);
            }
            px = x;
            py = y;
            pz = z;
            pg = gordo;
        }
        nace(vc, p, luz, o, 0.9f, 2.8f);
    }

    /** De dónde sale lo que dispara el escupidor. */
    public static final float CUELLO = 1.55f;

    /** El escupidor: un tallo con una flor de placas que gira, carga y dispara. */
    public static void escupidor(VertexConsumer vc, PoseStack ms, int luz, Obra o) {
        PoseStack.Pose p = ms.last();
        Anatomia.mira(p);
        float t = o.tiempo, uno = sale(o.k, 0), tallo = sale(o.k, 0.2f), flor = sale(o.k, 0.5f), g = o.golpe, atras = g > 0.5f ? (1 - g) * 0.5f : 0;
        zocalo(vc, p, luz, o, 8, 0.76f, 0.4f, 0.26f, uno);
        for (int i = 0; i < 4; i++)
            arco(vc, p, luz, o, i * Mth.HALF_PI + 0.4f, 0.92f, -0.05f, 0.86f, 0.75f, 0.16f, 0.95f, 6, 0.09f, 0.07f, i * 3, uno);
        float ax = 0, ay = 0.15f, az = 0;
        for (int i = 1; i <= 6 && tallo > 0.05f; i++) {
            float q = tallo * i / 6, x = 0.07f * Mth.sin(t * 0.05f + q * 3) * q, y = 0.15f + (CUELLO - 0.25f) * q, z = 0.07f * Mth.cos(t * 0.04f + q * 3) * q;
            tubo(vc, p, ax, ay, az, Mth.lerp((i - 1) / 6f, 0.24f, 0.15f), x, y, z, Mth.lerp(i / 6f, 0.24f, 0.15f), 1, 0, 0, i, metal(i, 0.7f), o.color, luz);
            ax = x;
            ay = y;
            az = z;
        }
        if (flor > 0.05f) {
            ms.pushPose();
            ms.translate(ax, CUELLO, az);
            ms.mulPose(com.mojang.math.Axis.YP.rotation(o.gira));
            ms.mulPose(com.mojang.math.Axis.XP.rotation(Mth.HALF_PI - o.cabecea));
            ms.translate(0, -atras * 0.5f, 0);
            ms.scale(flor, flor, flor);
            PoseStack.Pose c = ms.last();
            Anatomia.mira(c);
            // la cabeza, tumbada: su +y es hacia donde mira
            float carga = g > 0 && g <= 0.5f ? g * 2 : 0, abre = 0.25f + 0.2f * Mth.sin(t * 0.06f) * (1 - o.trabaja) + 0.55f * carga + (g > 0.5f ? (1 - g) * 1.6f : 0);
            for (int i = 0; i < 8; i++) {
                float a = i * Mth.PI / 4, m = Mth.PI / 8;
                duela(vc, c, a, m * 0.95f, 0.1f, -0.42f, 0.34f, -0.2f, 0.06f, Anatomia.CHAPA_A, metal(i, 0.85f), luz);
                duela(vc, c, a, m * 0.95f, 0.34f, -0.2f, 0.36f, 0.16f, 0.06f, i % 2 == 0 ? Anatomia.CHAPA_B : Anatomia.CHAPA_A, metal(i + 9, 0.9f), luz);
                duela(vc, c, a, m * 0.8f, 0.36f, 0.16f, 0.3f + 0.3f * abre, 0.52f, 0.05f, Anatomia.CHAPA_C, metal(i + 18, 1), luz);
                float s = Mth.sin(a), q = Mth.cos(a), r = 0.3f + 0.3f * abre;
                Anatomia.tramo(vc, c, s * r, 0.5f, q * r, s * (r - 0.1f + 0.16f * abre), 0.76f, q * (r - 0.1f + 0.16f * abre), q, 0, -s, 0.07f, 0.04f, 0.006f, 0.006f, Anatomia.FILO, metal(i, 1), luz, Anatomia.LIMPIO);
            }
            float bo = 0.14f + 0.14f * carga;
            bola(vc, c, 0, 0.18f, 0, bo, t, 0.06f, Celulas.entre(o.color, 0xFFFFFF, 0.3f * carga), Anatomia.BRILLO);
            ms.popPose();
            Anatomia.mira(p);
            float ca = Mth.cos(o.cabecea), lx = Mth.sin(o.gira) * ca, ly = Mth.sin(o.cabecea), lz = Mth.cos(o.gira) * ca;
            o.luz(ax + lx * 0.3f, CUELLO + ly * 0.3f, az + lz * 0.3f, 0.5f + 0.9f * carga, 0.35f + 0.5f * carga, o.color);
        }
        nace(vc, p, luz, o, 0.9f, 2.2f);
    }

    // ------------------------------------------------------------------ el hormiguero y sus porteadoras

    public static void hormiguero(VertexConsumer vc, PoseStack ms, int luz, Obra o) {
        PoseStack.Pose p = ms.last();
        Anatomia.mira(p);
        float t = o.tiempo, w = o.trabaja;
        zocalo(vc, p, luz, o, 11, 1.1f, 0.86f, 0.24f, sale(o.k, 0));
        float[] r = { 0.9f, 0.68f, 0.46f, 0.24f }, h = { 0.2f, 0.72f, 1.2f, 1.62f };
        for (int f = 0; f < 3; f++) {
            float k = sale(o.k, 0.12f + 0.16f * f);
            int n = 9 - f * 2;
            for (int i = 0; i < n && k > 0.03f; i++) {
                float a = (i + f * 0.5f) * Mth.TWO_PI / n, m = Mth.PI / n, resp = 0.02f * Mth.sin(t * 0.06f + i + f * 2);
                boolean hueco = (i + f) % 3 == 0;
                duela(vc, p, a, m * 0.97f, r[f], h[f] * k, r[f + 1] + 0.07f + resp, h[f + 1] * k, 0.1f * k, i % 2 == 0 ? Anatomia.CHAPA_A : Anatomia.CHAPA_B, metal(i + f * 13, 0.74f + 0.07f * f), luz);
                if (!hueco)
                    continue;
                // una boca redonda, con luz dentro: por ahí entran y salen
                float s = Mth.sin(a), c = Mth.cos(a), rm = (r[f] + r[f + 1]) / 2 + 0.14f, y = (h[f] + h[f + 1]) / 2 * k, g = 0.13f * k;
                for (int j = 0; j < 7; j++) {
                    float b = j * Mth.TWO_PI / 7, b2 = (j + 1) * Mth.TWO_PI / 7;
                    tubo(vc, p, s * (rm - Mth.sin(b) * 0.06f) + c * Mth.cos(b) * g, y + Mth.sin(b) * g, c * (rm - Mth.sin(b) * 0.06f) - s * Mth.cos(b) * g, 0.045f * k, s * (rm - Mth.sin(b2) * 0.06f) + c * Mth.cos(b2) * g, y + Mth.sin(b2) * g, c * (rm - Mth.sin(b2) * 0.06f) - s * Mth.cos(b2) * g, 0.045f * k, s, 0, c, j,
                            metal(j, 0.95f), o.color, luz);
                }
                Anatomia.tramo(vc, p, s * (rm - 0.05f), y, c * (rm - 0.05f), s * (rm - 0.01f), y + 0.01f, c * (rm - 0.01f), c, 0, -s, g * 0.95f, g * 0.95f, g * 0.9f, g * 0.9f, Anatomia.LUZ, Celulas.mezcla(o.color, 0.35f + 0.25f * Mth.sin(t * 0.1f + i * 2)), Anatomia.BRILLO, Anatomia.LIMPIO);
            }
        }
        float arriba = sale(o.k, 0.55f);
        corona(vc, p, luz, o, 6, 1.58f, 0.24f, 0.4f + 0.05f * Mth.sin(t * 0.07f), 0.4f, arriba, Anatomia.CHAPA_A);
        gema(vc, p, 0, 1.95f + 0.04f * Mth.sin(t * 0.08f), 0, 0.1f * arriba, 0.2f * arriba, o.color);
        o.luz(0, 1.95f, 0, 0.6f * arriba, 0.4f + 0.3f * w, o.color);
        // las que rondan por encima
        for (int i = 0; i < 5 && o.k >= 1; i++) {
            float a = i * 1.257f + t * 0.011f * (i % 2 == 0 ? 1 : -1) * (0.5f + w), q = 0.5f + 0.35f * Mth.sin(t * 0.013f + i * 2), rr = Mth.lerp(q, 1.12f, 0.62f) + 0.12f, y = Mth.lerp(q, 0.3f, 1.1f);
            ms.pushPose();
            ms.translate(Mth.sin(a) * rr, y, Mth.cos(a) * rr);
            ms.mulPose(com.mojang.math.Axis.YP.rotation(a + (i % 2 == 0 ? Mth.HALF_PI : -Mth.HALF_PI)));
            ms.mulPose(com.mojang.math.Axis.ZP.rotation(i % 2 == 0 ? 0.95f : -0.95f));
            hormiga(vc, ms, luz, t + i * 7, o.color, 0.8f, false);
            ms.popPose();
        }
        Anatomia.mira(p);
        nace(vc, p, luz, o, 1.2f, 1.9f);
    }

    /** Una porteadora: mira hacia +z, con las patas en el suelo. Si lleva algo, levanta las pinzas. */
    public static void hormiga(VertexConsumer vc, PoseStack ms, int luz, float t, int color, float talla, boolean lleva) {
        ms.pushPose();
        ms.scale(talla, talla, talla);
        PoseStack.Pose p = ms.last();
        Anatomia.mira(p);
        float bota = 0.012f * Mth.sin(t * 1.3f), y = 0.15f + bota;
        // abdomen, tórax y cabeza
        Anatomia.tramo(vc, p, 0, y + 0.03f, -0.3f, 0, y + 0.05f, -0.16f, 1, 0, 0, 0.03f, 0.03f, 0.1f, 0.085f, Anatomia.CHAPA_B, 0xFFC8D0D8, luz, Anatomia.LIMPIO);
        Anatomia.tramo(vc, p, 0, y + 0.05f, -0.16f, 0, y, -0.03f, 1, 0, 0, 0.1f, 0.085f, 0.035f, 0.035f, Anatomia.CHAPA_B, 0xFFE2E8EE, luz, Anatomia.LIMPIO);
        Anatomia.tramo(vc, p, 0, y, -0.05f, 0, y + 0.02f, 0.13f, 1, 0, 0, 0.055f, 0.05f, 0.06f, 0.05f, Anatomia.CHAPA_A, 0xFFD2DAE2, luz, Anatomia.LIMPIO);
        Anatomia.tramo(vc, p, 0, y + 0.02f, 0.12f, 0, y + 0.02f, 0.25f, 1, 0, 0, 0.075f, 0.06f, 0.04f, 0.035f, Anatomia.CHAPA_C, 0xFFF0F4F8, luz, Anatomia.LIMPIO);
        Anatomia.tramo(vc, p, 0, y + 0.075f, -0.27f, 0, y + 0.125f, -0.15f, 1, 0, 0, 0.012f, 0.012f, 0.02f, 0.014f, Anatomia.LUZ, color, Anatomia.BRILLO, Anatomia.LIMPIO);
        for (int s = -1; s <= 1; s += 2) {
            Celulas.caja(vc, p, 0.05f * s, y + 0.05f, 0.2f, 0.018f, 0.018f, 0.018f, 0, 0, Celulas.LUZ + 4, Celulas.entre(color, 0xFFFFFF, 0.4f), Anatomia.BRILLO, Anatomia.LIMPIO);
            // antenas y pinzas
            float m = 0.03f * Mth.sin(t * 0.3f + s);
            Anatomia.tramo(vc, p, 0.03f * s, y + 0.07f, 0.2f, 0.1f * s, y + 0.19f + m, 0.32f, 0, 0, 1, 0.008f, 0.008f, 0.004f, 0.004f, Anatomia.FILO, 0xFFDDE4EA, luz, Anatomia.LIMPIO);
            if (lleva)
                Anatomia.tramo(vc, p, 0.05f * s, y, 0.22f, 0.07f * s, y + 0.2f, 0.16f, 0, 0, 1, 0.02f, 0.02f, 0.008f, 0.008f, Anatomia.FILO, 0xFFDDE4EA, luz, Anatomia.LIMPIO);
            else
                Anatomia.tramo(vc, p, 0.04f * s, y, 0.23f, 0.015f * s, y - 0.02f, 0.36f, 0, 1, 0, 0.018f, 0.02f, 0.005f, 0.005f, Anatomia.FILO, 0xFFDDE4EA, luz, Anatomia.LIMPIO);
            for (int i = 0; i < 3; i++) {
                float paso = t * 0.65f + (i + (s > 0 ? 0 : 1)) % 2 * Mth.PI, av = 0.05f * Mth.sin(paso), alza = 0.05f * Math.max(0, Mth.cos(paso)), z = -0.04f + 0.08f * i, pz = z + (i - 1) * 0.12f + av;
                Anatomia.tramo(vc, p, 0.05f * s, y, z, 0.17f * s, y + 0.07f + alza, (z + pz) / 2, 0, 0, 1, 0.014f, 0.014f, 0.012f, 0.012f, Anatomia.FILO, 0xFFB4BEC8, luz, Anatomia.LIMPIO);
                Anatomia.tramo(vc, p, 0.17f * s, y + 0.07f + alza, (z + pz) / 2, 0.24f * s, alza, pz, 0, 0, 1, 0.012f, 0.012f, 0.004f, 0.004f, Anatomia.FILO, 0xFFD0D8E0, luz, Anatomia.LIMPIO);
            }
        }
        ms.popPose();
    }

    // ------------------------------------------------------------------ las puertas y los muros

    private static final float[][] DELANTE = new float[4][3], MEDIO = new float[4][3], DETRAS = new float[4][3];

    /** Una placa maciza con los cantos matados, girada sobre z. */
    static void placa(VertexConsumer vc, PoseStack.Pose p, float x, float y, float z, float w, float h, float g, float canto, float gira, Tela t, int color, int luz) {
        float s = Mth.sin(gira), c = Mth.cos(gira);
        for (int i = 0; i < 4; i++) {
            float a = i == 0 || i == 3 ? -1 : 1, b = i < 2 ? -1 : 1;
            for (int j = 0; j < 3; j++) {
                float[] q = (j == 0 ? DETRAS : j == 1 ? MEDIO : DELANTE)[i];
                float u = a * (j == 1 ? w : w - canto), v = b * (j == 1 ? h : h - canto);
                q[0] = x + u * c + v * s;
                q[1] = y - u * s + v * c;
                q[2] = z + (j - 1) * g;
            }
        }
        cara(vc, p, DELANTE[0], DELANTE[1], DELANTE[2], DELANTE[3], x, y, z, t, color, luz);
        cara(vc, p, DETRAS[1], DETRAS[0], DETRAS[3], DETRAS[2], x, y, z, t, color, luz);
        for (int i = 0; i < 4; i++) {
            int j = (i + 1) % 4;
            cara(vc, p, MEDIO[i], MEDIO[j], DELANTE[j], DELANTE[i], x, y, z, Anatomia.FILO, color, luz);
            cara(vc, p, DETRAS[i], DETRAS[j], MEDIO[j], MEDIO[i], x, y, z, Anatomia.FILO, color, luz);
        }
    }

    /** Una puerta viva, con x hacia la derecha y el suelo en y = 0. Los bordes dicen cuántas puertas más hay a cada lado: izquierda, derecha, abajo y arriba. */
    public static void puerta(VertexConsumer vc, PoseStack ms, int luz, Obra o, int[] bordes) {
        PoseStack.Pose p = ms.last();
        Anatomia.mira(p);
        float t = o.tiempo, abre = o.avance, medio = Math.max(0.5f, (bordes[0] + bordes[1] + 1) / 2f);
        // el canto de acero, solo por fuera
        for (int i = 0; i < 4; i++) {
            if (bordes[i] > 0)
                continue;
            float a = i == 0 ? -0.46f : 0.46f, y = i == 2 ? 0.04f : 0.96f;
            for (int j = 0; j < 2; j++) {
                float q = j * 0.5f - 0.25f;
                placa(vc, p, i < 2 ? a : q, i < 2 ? q + 0.5f : y, 0, i < 2 ? 0.04f : 0.249f, i < 2 ? 0.249f : 0.04f, 0.19f, 0.012f, 0, Anatomia.CHAPA_B, metal(j + i + o.semilla, 0.95f), luz);
            }
        }
        int n = 5;
        for (int f = 0; f < n; f++)
            for (int c = 0; c <= n; c++) {
                boolean corrida = f % 2 == 1;
                // en las filas corridas, la primera tapa la junta con la de al lado; la última solo hace falta en el borde
                if (c == n && !(corrida && bordes[1] == 0))
                    continue;
                float u = corrida ? (float) c / n : (c + 0.5f) / n, v = (f + 0.5f) / n, ancho = 0.5f / n;
                if (corrida && c == 0 && bordes[0] == 0) {
                    u = 0.25f / n;
                    ancho = 0.25f / n;
                } else if (c == n) {
                    u = 1 - 0.25f / n;
                    ancho = 0.25f / n;
                }
                float izq = bordes[0] + u, der = bordes[1] + 1 - u, arr = bordes[3] + 1 - v, lejos = Math.min(Math.min(izq, der), arr * 1.25f);
                // las del centro se apartan primero
                float e = Mth.clamp(abre * 1.5f - 0.5f * (1 - Math.min(1, lejos / medio)), 0, 1);
                e = e * e * (3 - 2 * e);
                float x = u - 0.5f, y = v, z = 0, azar = Celulas.azar(c + f * 7 + o.semilla, 3) - 0.5f;
                if (lejos == izq)
                    x -= e * (izq - 0.07f);
                else if (lejos == der)
                    x += e * (der - 0.07f);
                else
                    y += e * (arr - 0.07f);
                z += e * azar * 0.26f + Mth.sin(e * Mth.PI) * azar * 0.5f;
                float k = Mth.lerp(e, 1, 0.34f), gira = Mth.sin(e * Mth.PI) * azar * 5, alto = (0.5f / n - 0.006f) * k, w = (ancho - 0.006f) * k;
                float late = 0.5f + 0.5f * Mth.sin(t * 0.07f + (u + bordes[0]) * 2.4f + (v + bordes[2]) * 3.1f);
                placa(vc, p, x, y, z, w, alto, 0.13f * k, 0.02f * k, gira, (c + f) % 3 == 0 ? Anatomia.CHAPA_B : Anatomia.CHAPA_A, metal(c + f * 5 + o.semilla, 0.82f + 0.12f * late), luz);
                // la luz que se ve por las juntas
                if (e < 0.6f)
                    placa(vc, p, x, y, z, ancho * 0.97f * (1 - e), 0.485f / n * (1 - e), 0.085f, 0, gira, Anatomia.LUZ, Celulas.mezcla(o.color, 0.35f + 0.4f * late), Anatomia.BRILLO);
                // el ojo de cada placa
                if ((c * 3 + f * 2) % 4 == 0 && ancho > 0.06f)
                    Celulas.caja(vc, p, x, y, z, 0.022f * k, 0.022f * k, 0.145f * k, 0, 0, Celulas.LUZ + 4, Celulas.mezcla(o.color, 0.5f + 0.5f * late), Anatomia.BRILLO, Anatomia.LIMPIO);
            }
        o.luz(0, 0.5f, 0, 0.9f * (1 - abre) * 0.5f, 0.1f, o.color);
    }

    /** Un trozo de muro para la pantalla del nido: dos por dos, creciendo bloque a bloque. */
    public static void muro(VertexConsumer vc, PoseStack ms, int luz, Obra o) {
        PoseStack.Pose p = ms.last();
        Anatomia.mira(p);
        int n = 4;
        for (int b = 0; b < 4; b++) {
            float k = Mth.clamp(o.k * 2.2f - b * 0.3f, 0, 1), bx = b % 2 - 1, by = b / 2;
            for (int f = 0; f < n; f++)
                for (int c = 0; c < n; c++)
                    for (int d = 0; d < n; d++) {
                        if (c > 0 && c < n - 1 && d > 0 && d < n - 1 && f > 0 && f < n - 1)
                            continue;
                        int i = b * 64 + f * 16 + c * 4 + d;
                        float e = Mth.clamp(k * 1.8f - 0.8f * Celulas.azar(i, 5) * (0.4f + 0.6f * f / n), 0, 1), x = bx + (c + 0.5f) / n, y = by + (f + 0.5f) / n, z = (d + 0.5f) / n - 0.5f, m = 0.5f / n - 0.006f;
                        if (e < 0.02f)
                            continue;
                        y = Mth.lerp(e, by * 0.6f, y);
                        x = Mth.lerp(e, x * 1.4f, x);
                        boolean luce = Celulas.azar(i, 7) > 0.86f;
                        placa(vc, p, x, y, z, m * e, m * e, m * e, 0.02f * e, 0, luce ? Anatomia.LUZ : i % 3 == 0 ? Anatomia.CHAPA_B : Anatomia.CHAPA_A, luce ? Celulas.mezcla(o.color, 0.6f + 0.3f * Mth.sin(o.tiempo * 0.1f + i)) : metal(i, 0.86f), luce ? Anatomia.BRILLO : luz);
                    }
        }
        o.luz(0, 1, 0, 1, 0.15f * o.k, o.color);
    }

    // ------------------------------------------------------------------ las venas del manto

    /** Una vena medio enterrada, de una baldosa a otra, con los bultos que pasen por ella. */
    public static void vena(VertexConsumer vc, PoseStack.Pose p, int luz, float ax, float ay, float az, float bx, float by, float bz, float ga, float gb, int color, int tinta, float t, int n) {
        float dx = bx - ax, dz = bz - az;
        float late = Mth.frac(t * 0.03f - n * 0.13f);
        late = Math.max(0, 1 - late * 4);
        tubo(vc, p, ax, ay, az, ga, bx, by, bz, gb, dz, 0, -dx, n, Celulas.entre(metal(n, 0.6f), tinta, Mth.clamp((ga + gb - 0.17f) * 4, 0, 0.8f)), Celulas.entre(Celulas.mezcla(color, 0.55f), Celulas.entre(color, 0xFFFFFF, 0.5f), late), luz);
    }
}
