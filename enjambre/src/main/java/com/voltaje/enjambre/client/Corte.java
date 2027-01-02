package com.voltaje.enjambre.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import net.minecraft.util.Mth;

/** El dibujo de nuestra reina en su trono y de sus hijas. Como {@link Obras}, no sabe nada del mundo. */
public final class Corte {

    private static final int ORO = 0xFFF0CC70;

    private Corte() {
    }

    private static void placa(VertexConsumer vc, PoseStack.Pose p, float ax, float ay, float az, float bx, float by, float bz, float hx, float hz, float w0, float g0, float w1, float g1, Anatomia.Tela t, int color, int luz) {
        Anatomia.tramo(vc, p, ax, ay, az, bx, by, bz, hx, 0, hz, w0, g0, w1, g1, t, color, luz, Anatomia.LIMPIO);
    }

    private static void vena(VertexConsumer vc, PoseStack.Pose p, float ax, float ay, float az, float bx, float by, float bz, float hx, float hz, float g, int color) {
        Anatomia.tramo(vc, p, ax, ay, az, bx, by, bz, hx, 0, hz, g, g, g * 0.6f, g * 0.6f, Anatomia.VENA, color, Anatomia.BRILLO, Anatomia.LIMPIO);
    }

    // ------------------------------------------------------------------ la reina

    /**
     * El trono: un saco de crías con seis patas clavadas en el manto, y la reina saliendo de arriba. Se gira hacia quien tiene cerca ({@code gira}, en radianes). {@code avance} es lo que le falta a la cría que está poniendo y
     * {@code golpe} el empujón de ponerla.
     */
    public static void trono(VertexConsumer vc, PoseStack ms, int luz, Obras.Obra o) {
        PoseStack.Pose p = ms.last();
        Anatomia.mira(p);
        float t = o.tiempo, uno = Obras.sale(o.k, 0), saco = Obras.sale(o.k, 0.15f), ella = Obras.sale(o.k, 0.5f), w = o.trabaja, puja = o.golpe;
        Obras.zocalo(vc, p, luz, o, 12, 1.24f, 0.98f, 0.18f, uno);
        // las patas que lo aguantan, con una púa en la rodilla
        for (int i = 0; i < 6; i++) {
            float a = (i + 0.5f) * Mth.TWO_PI / 6, s = Mth.sin(a), c = Mth.cos(a);
            Obras.arco(vc, p, luz, o, a, 0.5f, 0.95f, 1.3f, 1.95f, 1.42f, 0.02f, 8, 0.115f, 0.05f, i * 5, saco);
            if (saco > 0.9f) {
                placa(vc, p, s * 1.06f, 1.2f, c * 1.06f, s * 1.3f, 1.62f, c * 1.3f, c, -s, 0.075f, 0.05f, 0.005f, 0.005f, Anatomia.FILO, Obras.metal(i, 1), luz);
                placa(vc, p, s * 0.72f, 1.24f, c * 0.72f, s * 1.16f, 1.27f, c * 1.16f, c, -s, 0.05f, 0.04f, 0.13f, 0.05f, Anatomia.CHAPA_B, Obras.metal(i + 3, 0.92f), luz);
            }
        }
        // el saco: por las ventanas de la fila de en medio se ven brillar las crías
        float[] alto = { 0.1f, 0.38f, 0.86f, 1.08f }, ancho = { 0.66f, 0.92f, 0.84f, 0.42f };
        int n = 12, dentro = Celulas.entre(o.color, 0xFFFFFF, 0.12f);
        float hincha = (1 + 0.025f * Mth.sin(t * 0.09f) + 0.1f * puja) * saco;
        for (int f = 0; f < 3; f++)
            for (int i = 0; i < n; i++) {
                float a = (i + 0.5f) * Mth.TWO_PI / n, r0 = ancho[f] * (f > 0 ? hincha : saco), r1 = ancho[f + 1] * (f < 2 ? hincha : saco), b = i * Mth.TWO_PI / n, s = Mth.sin(b), c = Mth.cos(b);
                if (f != 1 || i % 2 == 0)
                    Obras.duela(vc, p, a, Mth.PI / n * (f == 1 ? 0.8f : 0.95f), r0, alto[f] * saco, r1, alto[f + 1] * saco, 0.07f * saco, f == 1 ? Anatomia.CHAPA_A : Anatomia.CHAPA_B, Obras.metal(i + f * 13, 0.78f + 0.07f * f), luz);
                if (f != 1)
                    vena(vc, p, s * r0, alto[f] * saco, c * r0, s * r1, alto[f + 1] * saco, c * r1, c, -s, 0.035f * saco, Celulas.mezcla(o.color, 0.45f + 0.35f * Mth.sin(t * 0.09f - f)));
            }
        if (saco > 0.3f) {
            Obras.bola(vc, p, 0, 0.6f, 0, 0.74f * hincha, t, 0.012f, Celulas.mezcla(dentro, 0.5f), Anatomia.BRILLO);
            for (int i = 0; i < 6; i++) {
                // las que esperan dentro, hechas un ovillo; la que toca late más fuerte
                float a = (i * 2 + 1.5f) * Mth.TWO_PI / n, s = Mth.sin(a), c = Mth.cos(a), late = i == Math.floorMod(o.semilla, 6) ? o.avance : 0.25f, r = (0.1f + 0.06f * late) * saco * (1 + 0.1f * late * Mth.sin(t * 0.3f));
                Obras.gema(vc, p, s * 0.82f * hincha, (0.62f + 0.02f * Mth.sin(t * 0.07f + i)) * saco, c * 0.82f * hincha, r, r * 1.9f, Celulas.entre(o.color, 0xFFFFFF, 0.35f + 0.4f * late));
                o.luz(s * 0.9f, 0.62f * saco, c * 0.9f, 0.26f + 0.16f * late, 0.3f + 0.3f * late, o.color);
            }
        }
        if (ella > 0.02f) {
            ms.pushPose();
            ms.mulPose(Axis.YP.rotation(o.gira));
            ms.translate(0, 1.02f, 0);
            ms.scale(1.4f * ella, 1.4f * ella, 1.4f * ella);
            ms.mulPose(Axis.XP.rotation(0.05f + 0.03f * Mth.sin(t * 0.06f) - 0.22f * puja));
            reina(vc, ms, luz, o, t, w, puja);
            ms.popPose();
            Anatomia.mira(ms.last());
        }
        Obras.nace(vc, ms.last(), luz, o, 1.35f, 2.7f);
    }

    /** De cintura para arriba, mirando hacia +z y con el origen en la cintura. */
    private static void reina(VertexConsumer vc, PoseStack ms, int luz, Obras.Obra o, float t, float w, float puja) {
        PoseStack.Pose p = ms.last();
        Anatomia.mira(p);
        float resp = 0.012f * Mth.sin(t * 0.09f);
        int brasa = Celulas.entre(o.color, 0xFFFFFF, 0.3f);
        // el abanico de la espalda, que se abre cuando pone
        for (int i = -3; i <= 3; i++) {
            int m = Math.abs(i);
            float abre = 1 + 0.08f * Mth.sin(t * 0.05f + i) + 0.3f * puja, mx = 0.2f * i * abre, my = 1.06f - 0.13f * m, tx = 0.33f * i * abre, ty = 1.62f - 0.25f * m, s = -0.3f * i;
            placa(vc, p, 0.05f * i, 0.5f, -0.1f, mx, my, -0.36f, 1, s, 0.045f, 0.03f, 0.1f, 0.03f, Anatomia.CHAPA_A, Obras.metal(i + 7, 0.72f), luz);
            placa(vc, p, mx, my, -0.36f, tx, ty, -0.24f, 1, s, 0.1f, 0.03f, 0.006f, 0.006f, Anatomia.FILO, Obras.metal(i + 9, 0.95f), luz);
            vena(vc, p, 0.06f * i, 0.54f, -0.09f, mx, my, -0.325f, 1, s, 0.016f, Celulas.mezcla(o.color, 0.5f + 0.4f * Mth.sin(t * 0.08f - m)));
            vena(vc, p, mx, my, -0.325f, tx * 0.97f, ty * 0.97f, -0.22f, 1, s, 0.014f, Celulas.mezcla(o.color, 0.6f + 0.4f * Mth.sin(t * 0.08f - m - 1)));
        }
        // la cintura, el vientre y el pecho
        placa(vc, p, 0, -0.06f, 0, 0, 0.2f, 0.02f, 1, 0, 0.2f, 0.18f, 0.105f, 0.09f, Anatomia.CHAPA_B, Obras.metal(1, 0.85f), luz);
        placa(vc, p, 0, 0.2f, 0.02f, 0, 0.42f, 0.03f, 1, 0, 0.105f, 0.09f, 0.17f, 0.12f, Anatomia.CHAPA_A, Obras.metal(2, 0.9f), luz);
        placa(vc, p, 0, 0.42f, 0.03f, 0, 0.72f + resp, 0, 1, 0, 0.18f, 0.13f, 0.25f, 0.135f, Anatomia.CHAPA_B, Obras.metal(3, 0.98f), luz);
        placa(vc, p, 0, 0.72f + resp, 0, 0, 0.84f + resp, -0.01f, 1, 0, 0.25f, 0.135f, 0.075f, 0.07f, Anatomia.CHAPA_A, Obras.metal(4, 0.85f), luz);
        Obras.gema(vc, p, 0, 0.58f, 0.14f, 0.07f, 0.13f, o.color);
        o.luz(0, 1.84f, 0, 0.7f, 0.35f + 0.25f * w, o.color);
        for (int s = -1; s <= 1; s += 2) {
            for (int i = 0; i < 3; i++) {
                float y = 0.45f + 0.1f * i;
                placa(vc, p, (0.19f + 0.02f * i) * s, y + 0.03f, 0.06f, 0.085f * s, y - 0.02f, 0.18f, 0, 1, 0.03f, 0.03f, 0.012f, 0.012f, Anatomia.FILO, Obras.metal(i, 1), luz);
            }
            // las hombreras y sus púas
            placa(vc, p, 0.15f * s, 0.74f + resp, 0, 0.42f * s, 0.84f + resp, -0.02f, 0, 1, 0.13f, 0.07f, 0.075f, 0.035f, Anatomia.CHAPA_C, Obras.metal(5, 1), luz);
            for (int i = 0; i < 3; i++)
                placa(vc, p, (0.24f + 0.08f * i) * s, 0.83f, -0.02f, (0.32f + 0.14f * i) * s, 1.08f - 0.05f * i, -0.1f, 1, 0, 0.035f, 0.035f, 0.004f, 0.004f, Anatomia.FILO, Obras.metal(i + 2, 1), luz);
            // los brazos grandes, que mandan, y los pequeños, recogidos
            float m = Mth.sin(t * 0.07f + s), mando = w * 0.09f * Mth.sin(t * 0.16f + s * 1.4f), ex = (0.52f + 0.03f * m) * s, ey = 0.5f, ez = 0.12f, hx = (0.46f + 0.05f * m) * s, hy = 0.38f + 0.06f * m + mando, hz = 0.5f + 0.03f * m;
            Obras.tubo(vc, p, 0.34f * s, 0.78f, 0, 0.065f, ex, ey, ez, 0.05f, 0, 0, 1, 3, Obras.metal(6, 0.75f), o.color, luz);
            Obras.tubo(vc, p, ex, ey, ez, 0.06f, hx, hy, hz, 0.04f, 0, 1, 0, 5, Obras.metal(7, 0.85f), brasa, luz);
            placa(vc, p, ex, ey + 0.06f, ez - 0.02f, ex + 0.1f * s, ey + 0.13f, ez - 0.17f, 1, 0, 0.045f, 0.04f, 0.004f, 0.004f, Anatomia.FILO, Obras.metal(8, 1), luz);
            placa(vc, p, Mth.lerp(0.2f, ex, hx), Mth.lerp(0.2f, ey, hy) + 0.05f, Mth.lerp(0.2f, ez, hz), Mth.lerp(0.85f, ex, hx), Mth.lerp(0.85f, ey, hy) + 0.045f, Mth.lerp(0.85f, ez, hz), 1, 0, 0.055f, 0.02f, 0.045f, 0.015f, Anatomia.CHAPA_C, Obras.metal(9, 1), luz);
            for (int i = 0; i < 4; i++) {
                float a = (i - 1.2f) * 0.42f, cierra = 0.03f * Mth.sin(t * 0.11f + i * 0.7f);
                placa(vc, p, hx + 0.03f * a, hy, hz, hx + 0.13f * Mth.sin(a) * s, hy - 0.03f - cierra, hz + 0.13f * Mth.cos(a), 1, 0, 0.016f, 0.016f, 0.012f, 0.012f, Anatomia.CHAPA_C, Obras.metal(i, 0.95f), luz);
                placa(vc, p, hx + 0.13f * Mth.sin(a) * s, hy - 0.03f - cierra, hz + 0.13f * Mth.cos(a), hx + 0.17f * Mth.sin(a) * s, hy - 0.13f - cierra, hz + 0.2f * Mth.cos(a), 1, 0, 0.014f, 0.014f, 0.002f, 0.002f, Anatomia.FILO, Obras.metal(i, 1), luz);
            }
            Obras.tubo(vc, p, 0.15f * s, 0.46f, 0.04f, 0.035f, 0.33f * s, 0.24f, 0.18f, 0.028f, 0, 0, 1, 8, Obras.metal(10, 0.7f), o.color, luz);
            Obras.tubo(vc, p, 0.33f * s, 0.24f, 0.18f, 0.03f, (0.12f + 0.02f * m) * s, 0.17f, 0.34f, 0.012f, 0, 1, 0, 9, Obras.metal(11, 0.8f), brasa, luz);
        }
        // el cuello y la cabeza
        Obras.tubo(vc, p, 0, 0.8f, -0.01f, 0.065f, 0, 1.0f + resp, 0.03f, 0.05f, 1, 0, 0, 12, Obras.metal(12, 0.7f), o.color, luz);
        ms.pushPose();
        ms.translate(0, 1.02f + resp, 0.02f);
        ms.mulPose(Axis.YP.rotation(0.06f * Mth.sin(t * 0.043f)));
        ms.mulPose(Axis.XP.rotation(0.12f + 0.05f * Mth.sin(t * 0.037f)));
        p = ms.last();
        Anatomia.mira(p);
        placa(vc, p, 0, 0.13f, -0.22f, 0, 0.1f, -0.04f, 1, 0, 0.05f, 0.04f, 0.13f, 0.11f, Anatomia.CHAPA_A, Obras.metal(13, 0.85f), luz);
        placa(vc, p, 0, 0.1f, -0.04f, 0, 0.06f, 0.14f, 1, 0, 0.13f, 0.11f, 0.105f, 0.08f, Anatomia.CHAPA_B, Obras.metal(14, 1), luz);
        placa(vc, p, 0, 0.06f, 0.14f, 0, -0.02f, 0.28f, 1, 0, 0.105f, 0.08f, 0.035f, 0.03f, Anatomia.CHAPA_C, Obras.metal(15, 1), luz);
        for (int s = -1; s <= 1; s += 2) {
            for (int i = 0; i < 3; i++)
                Celulas.caja(vc, p, (0.07f + 0.022f * i) * s, 0.075f + 0.032f * i, 0.17f - 0.06f * i, 0.026f - 0.004f * i, 0.013f, 0.03f, 0.5f * s, 0, Celulas.LUZ + 4, Celulas.entre(o.color, 0xFFFFFF, 0.55f), Anatomia.BRILLO, Anatomia.LIMPIO);
            float boca = 0.012f * Mth.sin(t * 0.2f) + 0.05f * puja;
            placa(vc, p, 0.05f * s, -0.01f, 0.2f, (0.085f + boca) * s, -0.06f, 0.33f, 0, 1, 0.025f, 0.02f, 0.016f, 0.014f, Anatomia.FILO, Obras.metal(3, 1), luz);
            placa(vc, p, (0.085f + boca) * s, -0.06f, 0.33f, (0.012f + boca) * s, -0.08f, 0.42f, 1, 0, 0.018f, 0.014f, 0.003f, 0.003f, Anatomia.FILO, Obras.metal(4, 1), luz);
        }
        // la corona
        for (int i = -4; i <= 4; i++) {
            int m = Math.abs(i);
            float a = i * 0.3f, s = Mth.sin(a), c = Mth.cos(a), l = 0.46f - 0.045f * m;
            placa(vc, p, s * 0.1f, 0.12f + c * 0.08f, -0.08f, s * (0.12f + l * 0.55f), 0.14f + c * l * 0.6f, -0.2f, c, 0.2f * s, 0.032f, 0.02f, 0.04f, 0.016f, Anatomia.CHAPA_C, Obras.metal(i + 5, 0.95f), luz);
            placa(vc, p, s * (0.12f + l * 0.55f), 0.14f + c * l * 0.6f, -0.2f, s * (0.12f + l), 0.15f + c * l * 1.05f, -0.17f, c, 0.2f * s, 0.04f, 0.016f, 0.003f, 0.003f, Anatomia.FILO, Obras.metal(i + 6, 1), luz);
            if (m % 2 == 0)
                vena(vc, p, s * 0.11f, 0.13f + c * 0.09f, -0.055f, s * (0.12f + l * 0.9f), 0.15f + c * l * 0.95f, -0.15f, c, 0.2f * s, 0.011f, Celulas.mezcla(brasa, 0.7f + 0.3f * Mth.sin(t * 0.1f + i)));
        }
        ms.popPose();
        Anatomia.mira(ms.last());
    }

    // ------------------------------------------------------------------ las hijas

    /** Una de las hijas, mirando hacia +z: 0 la minera, 1 la constructora y 2 la soldado. {@code trabaja} va de 0 a 1. */
    public static void hija(VertexConsumer vc, PoseStack ms, int luz, int tinte, float t, float anda, float va, int color, int casta, float trabaja) {
        hija(vc, ms, luz, tinte, t, anda, va, color, casta, trabaja, false);
    }

    /** Además, 3 es una cría sin oficio y 4 la que carga cosas. Las rivales son de metal quemado. */
    public static void hija(VertexConsumer vc, PoseStack ms, int luz, int tinte, float t, float anda, float va, int color, int casta, float trabaja, boolean rival) {
        PoseStack.Pose p = ms.last();
        Anatomia.mira(p);
        boolean mina = casta == 0, obra = casta == 1, lucha = casta == 2;
        float y = 0.27f + 0.012f * Mth.sin(t * 0.15f), gordo = obra ? 1.3f : lucha ? 1.05f : casta == 3 ? 0.85f : 1, late = 0.5f + 0.5f * Mth.sin(t * 0.12f);
        int acero = rival ? 0xFF7A6668 : lucha ? 0xFFB4BCC6 : 0xFFE2E8EE, claro = rival ? 0xFF9A8486 : lucha ? 0xFFD0D6DE : 0xFFF2F6FA;
        // el abdomen, en tres anillos con la ranura encendida
        float ab = 0.02f * Mth.sin(t * 0.1f);
        float[] az = { -0.56f, -0.42f, -0.27f, -0.13f }, ar = { 0.035f, 0.125f * gordo, 0.14f * gordo, 0.05f }, ay = { y + 0.05f + ab, y + 0.09f + ab, y + 0.08f, y + 0.03f };
        for (int i = 0; i < 3; i++)
            Anatomia.tramo(vc, p, 0, ay[i], az[i], 0, ay[i + 1], az[i + 1] - 0.012f, 1, 0, 0, ar[i], ar[i] * 0.85f, ar[i + 1], ar[i + 1] * 0.85f, i == 1 ? Anatomia.CHAPA_A : Anatomia.CHAPA_B, acero, luz, tinte);
        for (int i = 1; i < 3; i++)
            Anatomia.tramo(vc, p, 0, ay[i], az[i] - 0.016f, 0, ay[i], az[i] + 0.008f, 1, 0, 0, ar[i] * 0.97f, ar[i] * 0.83f, ar[i] * 0.97f, ar[i] * 0.83f, Anatomia.VENA, Celulas.mezcla(color, 0.6f + 0.4f * late), Anatomia.BRILLO, Anatomia.LIMPIO);
        if (obra)
            // las constructoras llevan dentro lo que van a soltar
            for (int s = -1; s <= 1; s += 2)
                for (int i = 0; i < 2; i++)
                    Anatomia.tramo(vc, p, 0.13f * s, y + 0.1f, -0.38f + 0.12f * i, 0.19f * s, y + 0.12f, -0.38f + 0.12f * i, 0, 0, 1, 0.045f, 0.05f, 0.025f, 0.03f, Anatomia.OJO, Celulas.entre(color, 0xFFFFFF, 0.2f + 0.5f * trabaja * late), Anatomia.BRILLO, Anatomia.LIMPIO);
        // el tórax y su placa
        Anatomia.tramo(vc, p, 0, y + 0.02f, -0.15f, 0, y + 0.02f, 0.02f, 1, 0, 0, 0.065f, 0.06f, 0.095f, 0.08f, Anatomia.CHAPA_A, acero, luz, tinte);
        Anatomia.tramo(vc, p, 0, y + 0.02f, 0.02f, 0, y + 0.03f, 0.16f, 1, 0, 0, 0.095f, 0.08f, 0.055f, 0.055f, Anatomia.CHAPA_B, acero, luz, tinte);
        Anatomia.tramo(vc, p, 0, y + 0.1f, -0.13f, 0, y + 0.12f, 0.09f, 1, 0, 0, 0.055f, 0.018f, 0.075f, 0.018f, Anatomia.CHAPA_C, claro, luz, tinte);
        // la cabeza, los ojos y las antenas
        float k = lucha ? 1.25f : 1, hz = 0.14f, hy = y + 0.045f;
        Anatomia.tramo(vc, p, 0, hy, hz, 0, hy, hz + 0.12f * k, 1, 0, 0, 0.06f * k, 0.055f * k, 0.105f * k, 0.075f * k, Anatomia.CHAPA_B, claro, luz, tinte);
        Anatomia.tramo(vc, p, 0, hy, hz + 0.12f * k, 0, hy - 0.03f, hz + 0.25f * k, 1, 0, 0, 0.105f * k, 0.075f * k, 0.045f * k, 0.035f * k, Anatomia.CHAPA_C, claro, luz, tinte);
        for (int s = -1; s <= 1; s += 2) {
            Celulas.caja(vc, p, 0.085f * k * s, hy + 0.035f * k, hz + 0.16f * k, 0.022f, lucha ? 0.016f : 0.026f, 0.034f, 0.35f * s, 0, Celulas.LUZ + 4, Celulas.entre(color, 0xFFFFFF, 0.45f), Anatomia.BRILLO, Anatomia.LIMPIO);
            float m = 0.03f * Mth.sin(t * 0.19f + s);
            Anatomia.tramo(vc, p, 0.04f * s, hy + 0.06f * k, hz + 0.12f * k, 0.13f * s, hy + 0.22f + m, hz + 0.2f * k, 0, 0, 1, 0.011f, 0.011f, 0.008f, 0.008f, Anatomia.FILO, claro, luz, tinte);
            Anatomia.tramo(vc, p, 0.13f * s, hy + 0.22f + m, hz + 0.2f * k, 0.17f * s, hy + 0.2f + m * 2, hz + 0.38f * k, 0, 1, 0, 0.008f, 0.008f, 0.003f, 0.003f, Anatomia.FILO, claro, luz, tinte);
            herramienta(vc, p, s, hy, hz + 0.2f * k, t, color, casta, trabaja, luz, tinte);
            // las patas: van de tres en tres
            for (int i = 0; i < 3; i++) {
                float fase = anda * 4.4f + ((i + (s > 0 ? 1 : 0)) % 2) * Mth.PI, paso = -Mth.sin(fase) * 0.1f * va, alza = Math.max(0, Mth.cos(fase)) * 0.09f * va, z = -0.09f + 0.085f * i, pz = (i - 1) * 0.27f + paso, kx = 0.26f * s, ky = y + 0.14f + alza, kz = Mth.lerp(0.5f, z, pz);
                Anatomia.tramo(vc, p, 0.07f * s, y, z, kx, ky, kz, 0, 0, 1, 0.028f, 0.028f, 0.02f, 0.02f, Anatomia.CHAPA_A, acero, luz, tinte);
                Anatomia.tramo(vc, p, kx, ky, kz, 0.4f * s, alza, pz, 0, 0, 1, 0.022f, 0.022f, 0.005f, 0.005f, Anatomia.FILO, claro, luz, tinte);
                Celulas.caja(vc, p, kx, ky, kz, 0.02f, 0.02f, 0.02f, 0.6f, 0.5f, Celulas.LUZ + i, color, Anatomia.BRILLO, Anatomia.LIMPIO);
                if (lucha)
                    Anatomia.tramo(vc, p, kx, ky, kz, kx + 0.05f * s, ky + 0.11f, kz - 0.04f, 0, 0, 1, 0.018f, 0.018f, 0.003f, 0.003f, Anatomia.FILO, claro, luz, tinte);
            }
        }
        if (lucha)
            // la cresta y el aguijón
            for (int i = 0; i < 5; i++) {
                float z = 0.12f - 0.13f * i, h = y + (i < 2 ? 0.11f : 0.17f);
                Anatomia.tramo(vc, p, 0, h, z, 0, h + 0.17f - 0.02f * i, z - 0.1f, 1, 0, 0, 0.02f, 0.045f, 0.003f, 0.003f, Anatomia.FILO, claro, luz, tinte);
            }
        if (lucha || mina)
            Anatomia.tramo(vc, p, 0, y + 0.05f + ab, -0.55f, 0, y + (lucha ? 0.14f : 0.03f) + ab, lucha ? -0.76f : -0.64f, 1, 0, 0, 0.032f, 0.03f, 0.003f, 0.003f, Anatomia.FILO, claro, luz, tinte);
    }

    /** Lo que lleva en la boca cada una: una broca doble, un soplete o dos guadañas. */
    private static void herramienta(VertexConsumer vc, PoseStack.Pose p, int s, float y, float z, float t, int color, int casta, float w, int luz, int tinte) {
        switch (casta) {
            case 0 -> {
                // dos brocas que giran al morder
                float g = t * (0.08f + 1.1f * w) * s, x = 0.05f * s;
                for (int i = 0; i < 4; i++) {
                    float r = 0.045f - 0.01f * i, za = z + 0.02f + 0.06f * i, a = g + i * 0.8f;
                    Anatomia.tramo(vc, p, x, y - 0.03f, za, x, y - 0.03f, za + 0.05f, Mth.cos(a), Mth.sin(a), 0, r, r, r * 0.72f, r * 0.72f, i % 2 == 0 ? Anatomia.FILO : Anatomia.CHAPA_C, i % 2 == 0 ? ORO : 0xFFD8DEE4, luz, tinte);
                    Celulas.caja(vc, p, x + Mth.cos(a) * r, y - 0.03f + Mth.sin(a) * r, za + 0.03f, 0.009f, 0.009f, 0.022f, 0, 0, Celulas.LUZ + 4, w > 0.3f ? 0xFFFFE0A0 : color, Anatomia.BRILLO, Anatomia.LIMPIO);
                }
            }
            case 1 -> {
                // dos pinzas y, entre ellas, la gota que va a soldar
                float abre = 0.02f * Mth.sin(t * 0.4f) * w;
                Anatomia.tramo(vc, p, 0.045f * s, y - 0.01f, z, (0.1f + abre) * s, y - 0.01f, z + 0.1f, 0, 1, 0, 0.02f, 0.02f, 0.016f, 0.016f, Anatomia.CHAPA_C, 0xFFF0D080, luz, tinte);
                Anatomia.tramo(vc, p, (0.1f + abre) * s, y - 0.01f, z + 0.1f, (0.022f + abre) * s, y - 0.03f, z + 0.19f, 0, 1, 0, 0.016f, 0.016f, 0.004f, 0.004f, Anatomia.FILO, 0xFFFFFFFF, luz, tinte);
                if (s > 0) {
                    float r = 0.028f + 0.022f * w * (0.6f + 0.4f * Mth.sin(t * 0.7f));
                    Obras.gema(vc, p, 0, y - 0.02f, z + 0.13f, r, r * 1.5f, Celulas.entre(color, 0xFFFFFF, 0.3f + 0.5f * w));
                }
            }
            case 3 -> {
                float abre = 0.015f * Mth.sin(t * 0.3f) + 0.02f * w;
                Anatomia.tramo(vc, p, 0.035f * s, y - 0.02f, z + 0.02f, (0.07f + abre) * s, y - 0.025f, z + 0.09f, 0, 1, 0, 0.015f, 0.015f, 0.012f, 0.012f, Anatomia.CHAPA_C, 0xFFD8DEE6, luz, tinte);
                Anatomia.tramo(vc, p, (0.07f + abre) * s, y - 0.025f, z + 0.09f, (0.015f + abre) * s, y - 0.035f, z + 0.16f, 0, 1, 0, 0.012f, 0.012f, 0.003f, 0.003f, Anatomia.FILO, 0xFFFFFFFF, luz, tinte);
            }
            case 4 -> {
                // dos brazos hacia arriba, con la bandeja de luz entre ellos
                float m = 0.02f * Mth.sin(t * 0.13f + s);
                Anatomia.tramo(vc, p, 0.08f * s, y - 0.01f, -0.02f, 0.2f * s, y + 0.17f + m, 0.02f, 0, 0, 1, 0.022f, 0.022f, 0.018f, 0.018f, Anatomia.CHAPA_A, 0xFFE2E8EE, luz, tinte);
                Anatomia.tramo(vc, p, 0.2f * s, y + 0.17f + m, 0.02f, 0.1f * s, y + 0.24f + m, 0, 0, 0, 1, 0.018f, 0.03f, 0.008f, 0.06f, Anatomia.FILO, 0xFFFFFFFF, luz, tinte);
                Celulas.caja(vc, p, 0.2f * s, y + 0.17f + m, 0.02f, 0.024f, 0.024f, 0.024f, 0.5f, 0.5f, Celulas.LUZ + 2, color, Anatomia.BRILLO, Anatomia.LIMPIO);
            }
            default -> {
                float abre = 0.05f + 0.05f * Mth.sin(t * (0.1f + 0.5f * w)) * (0.4f + w);
                Anatomia.tramo(vc, p, 0.07f * s, y - 0.02f, z - 0.02f, (0.2f + abre) * s, y, z + 0.13f, 0, 1, 0, 0.04f, 0.028f, 0.034f, 0.024f, Anatomia.CHAPA_C, 0xFFD8DEE6, luz, tinte);
                Anatomia.tramo(vc, p, (0.2f + abre) * s, y, z + 0.13f, (0.17f + abre) * s, y - 0.01f, z + 0.28f, 0, 1, 0, 0.034f, 0.024f, 0.026f, 0.014f, Anatomia.FILO, 0xFFF4F8FC, luz, tinte);
                Anatomia.tramo(vc, p, (0.17f + abre) * s, y - 0.01f, z + 0.28f, (0.03f + abre) * s, y - 0.02f, z + 0.42f, 0, 1, 0, 0.026f, 0.014f, 0.003f, 0.003f, Anatomia.FILO, 0xFFFFFFFF, luz, tinte);
                Anatomia.tramo(vc, p, (0.15f + abre) * s, y + 0.004f, z + 0.14f, (0.13f + abre) * s, y, z + 0.28f, 0, 1, 0, 0.008f, 0.008f, 0.004f, 0.004f, Anatomia.VENA, color, Anatomia.BRILLO, Anatomia.LIMPIO);
            }
        }
    }

    // ------------------------------------------------------------------ los brotes de la otra colmena

    /** Un capullo de dos bloques de metal quemado, con la luz roja saliéndole por las rendijas. */
    public static void brote(VertexConsumer vc, PoseStack ms, int luz, Obras.Obra o) {
        PoseStack.Pose p = ms.last();
        Anatomia.mira(p);
        float t = o.tiempo, k = o.k, q = t * 0.07f % 1, late = Math.max(0, 1 - Math.abs(q - 0.12f) * 9) + 0.6f * Math.max(0, 1 - Math.abs(q - 0.32f) * 9), hincha = 1 + 0.05f * late;
        int fuego = Celulas.entre(Celulas.mezcla(o.color, 0.75f), 0xFFD090, 0.45f * late);
        // las raíces
        for (int i = 0; i < 8; i++) {
            float a = (i + 0.4f * Celulas.azar(i, 5)) * Mth.TWO_PI / 8, lejos = 1.15f + 0.6f * Celulas.azar(i, 6);
            Obras.arco(vc, p, luz, o, a, 0.3f, 0.35f, 0.75f, 0.62f, lejos, 0.02f, 7, 0.13f, 0.03f, i * 5, k);
        }
        // el corazón, que se ve entre los pétalos
        Obras.gema(vc, p, 0, 0.95f * k, 0, 0.26f * k * hincha, 0.52f * k * hincha, fuego);
        o.luz(0, 0.95f * k, 0, (1.5f + 0.5f * late) * k, 0.4f + 0.3f * late, o.color);
        // seis pétalos por dentro y seis por fuera
        float[] r = { 0.3f, 0.6f, 0.52f, 0.17f }, h = { 0.08f, 0.62f, 1.28f, 1.95f };
        for (int f = 0; f < 2; f++)
            for (int i = 0; i < 6; i++) {
                float a = (i + 0.5f * f) * Mth.TWO_PI / 6 + 0.1f, s = Mth.sin(a), c = Mth.cos(a), abre = 0.05f * Mth.sin(t * 0.05f + i * 1.3f) + 0.06f * late, m = f == 0 ? 0.86f : 1.06f, alto = f == 0 ? 1.08f : 0.9f;
                float[] w = { 0.13f, 0.2f, 0.16f, 0.012f };
                for (int j = 0; j < 3; j++) {
                    float r0 = (r[j] * m + abre * j / 3) * k, r1 = (r[j + 1] * m + abre * (j + 1) / 3 * (j == 2 ? 2.2f : 1)) * k, y0 = h[j] * alto * k, y1 = h[j + 1] * alto * k;
                    if (f == 0) {
                        // por dentro, bolsas llenas de luz
                        Anatomia.tramo(vc, p, s * r0, y0, c * r0, s * r1, y1, c * r1, c, 0, -s, w[j] * 1.1f * k, 0.03f, w[j + 1] * 1.1f * k, 0.03f, Anatomia.BABA, Celulas.entre(fuego, 0x401008, 0.5f - 0.3f * j / 3), Anatomia.BRILLO, Anatomia.LIMPIO);
                        continue;
                    }
                    placa(vc, p, s * r0, y0, c * r0, s * r1, y1, c * r1, c, -s, w[j] * 0.8f * k, 0.045f, w[j + 1] * 0.8f * k, j == 2 ? 0.01f : 0.045f, j == 1 ? Anatomia.CHAPA_C : Anatomia.CHAPA_B, quemado(i * 3 + j), luz);
                    if (j < 2)
                        // la vena del lomo
                        vena(vc, p, s * (r0 + 0.05f * k), y0, c * (r0 + 0.05f * k), s * (r1 + 0.05f * k), y1, c * (r1 + 0.05f * k), c, -s, 0.022f * k, fuego);
                }
                // las púas de las puntas
                if (f == 1) {
                    float r2 = 0.6f * k, y2 = 0.72f * k;
                    Anatomia.tramo(vc, p, s * r2, y2, c * r2, s * (r2 + 0.3f * k), y2 + 0.2f * k, c * (r2 + 0.3f * k), c, 0, -s, 0.045f * k, 0.045f * k, 0.004f, 0.004f, Anatomia.FILO, quemado(i + 40), luz, Anatomia.LIMPIO);
                }
            }
        // los hilos que buscan por dónde seguir
        for (int i = 0; i < 4; i++) {
            float a = i * 1.571f + 0.5f + 0.25f * Mth.sin(t * 0.03f + i), b = a + 0.5f * Mth.sin(t * 0.06f + i * 2);
            Obras.arco(vc, p, luz, o, a, 0.1f, 1.6f, 0.45f, 2.5f + 0.15f * Mth.sin(t * 0.08f + i), 0.75f + 0.2f * Mth.sin(b * 3), 1.9f, 8, 0.04f, 0.008f, i * 3, Mth.clamp(k * 2 - 1, 0, 1));
        }
    }

    private static int quemado(int i) {
        return Celulas.entre(0x6A5254, 0xA08484, Celulas.azar(i, 9));
    }

    // ------------------------------------------------------------------ las obras, en pequeño

    private static float brota(float k, int i, int n) {
        return Mth.clamp(k * 1.5f * n - i, 0, 6) / 6;
    }

    /** La colmena gigante, a escala: se cierra de abajo arriba, con sus ventanas y sus cuatro puertas. */
    public static void cupula(VertexConsumer vc, PoseStack ms, int luz, Obras.Obra o) {
        PoseStack.Pose p = ms.last();
        Anatomia.mira(p);
        float t = o.tiempo, R = 1.5f;
        int filas = 6, n = 16;
        for (int f = 0; f < filas; f++) {
            float a0 = Mth.HALF_PI * f / filas, a1 = Mth.HALF_PI * (f + 0.97f) / filas, r0 = R * Mth.cos(a0), r1 = R * Mth.cos(a1), y0 = R * 1.12f * Mth.sin(a0), y1 = R * 1.12f * Mth.sin(a1);
            for (int i = 0; i < n; i++) {
                float q = brota(o.k, f * n + i, filas * n), ang = (i + 0.5f) * Mth.TWO_PI / n;
                boolean puerta = f == 0 && i % 4 == 0, ventana = f < 5 && (i + f) % 2 == 1;
                if (q < 0.05f || puerta)
                    continue;
                if (ventana)
                    Obras.duela(vc, p, ang, Mth.PI / n * 0.95f * q, r0 * 0.97f, y0, Math.max(0.05f, r1 * 0.97f), y1, 0.02f, Anatomia.BABA, Celulas.entre(Celulas.mezcla(o.color, 0.5f + 0.2f * Mth.sin(t * 0.07f + i + f)), 0xFFFFFF, 0.15f), Anatomia.BRILLO);
                else
                    Obras.duela(vc, p, ang, Mth.PI / n * 0.97f * q, r0, y0, Math.max(0.04f, r1), y1, 0.06f, i % 3 == 0 ? Anatomia.CHAPA_B : Anatomia.CHAPA_A, Obras.metal(i + f * 17, 0.75f + 0.05f * f), luz);
            }
        }
        // los nervios que la aguantan y la punta
        for (int i = 0; i < 8; i++)
            Obras.arco(vc, p, luz, o, (i * 2 + 1) * Mth.PI / 8, 1.62f, 0, 1.62f, 1.62f, 0.1f, 1.86f, 9, 0.06f, 0.03f, i * 3, Mth.clamp(o.k * 1.6f - 0.3f, 0, 1));
        for (int i = 0; i < 4; i++) {
            float ang = (i * 4 + 0.5f) * Mth.TWO_PI / n, s = Mth.sin(ang), c = Mth.cos(ang);
            o.luz(s * 1.5f, 0.2f, c * 1.5f, 0.3f * o.k, 0.4f, o.color);
        }
        if (o.k > 0.9f) {
            Obras.gema(vc, p, 0, 2, 0, 0.09f, 0.2f, o.color);
            o.luz(0, 2, 0, 0.6f, 0.5f, o.color);
        }
    }

    /** La muralla, a escala: un anillo con torres y cuatro puertas, y el nido en medio. */
    public static void muralla(VertexConsumer vc, PoseStack ms, int luz, Obras.Obra o) {
        PoseStack.Pose p = ms.last();
        Anatomia.mira(p);
        float t = o.tiempo;
        int n = 32;
        for (int i = 0; i < n; i++) {
            float q = brota(o.k, i, n), ang = i * Mth.TWO_PI / n;
            boolean puerta = i % 8 == 0, torre = i % 8 == 1 || i % 8 == 7;
            if (q < 0.05f)
                continue;
            if (!puerta)
                for (int f = 0; f < (torre ? 4 : 3); f++)
                    Obras.duela(vc, p, ang, Mth.PI / n * 0.96f, 1.44f, 0.18f * f * q, 1.44f, (0.18f * f + 0.172f) * q, torre ? 0.16f : 0.1f, (i + f) % 3 == 0 ? Anatomia.CHAPA_B : Anatomia.CHAPA_A, Obras.metal(i * 5 + f, 0.82f), luz);
            else
                Obras.duela(vc, p, ang, Mth.PI / n * 0.96f, 1.48f, 0, 1.48f, 0.36f * q, 0.03f, Anatomia.BABA, Celulas.mezcla(o.color, 0.6f + 0.2f * Mth.sin(t * 0.1f + i)), Anatomia.BRILLO);
            float s = Mth.sin(ang), c = Mth.cos(ang);
            if (i % 2 == 0 && !puerta)
                placa(vc, p, s * 1.5f, 0.54f * q, c * 1.5f, s * 1.52f, 0.72f * q, c * 1.52f, c, -s, 0.05f, 0.04f, 0.004f, 0.004f, Anatomia.FILO, Obras.metal(i, 1), luz);
            if (torre)
                o.luz(s * 1.5f, 0.78f * q, c * 1.5f, 0.24f * q, 0.35f, o.color);
        }
        // el nido, que se queda dentro
        for (int i = 0; i < 6; i++)
            Obras.arco(vc, p, luz, o, i * Mth.TWO_PI / 6, 0.42f, 0, 0.5f, 0.5f, 0.1f, 0.62f, 6, 0.06f, 0.02f, i * 4, 1);
        Obras.gema(vc, p, 0, 0.34f, 0, 0.1f, 0.2f, o.color);
        o.luz(0, 0.34f, 0, 0.6f, 0.4f, o.color);
    }

    /** Un trozo de membrana para la pantalla: dos por dos bloques de celdas con luz por dentro. */
    public static void membrana(VertexConsumer vc, PoseStack ms, int luz, Obras.Obra o) {
        PoseStack.Pose p = ms.last();
        Anatomia.mira(p);
        float t = o.tiempo;
        int i = 0;
        for (int f = 0; f < 6; f++)
            for (int c = 0; c < 6; c++, i++) {
                float q = brota(o.k, i, 36), x = (c - 2.5f + (f % 2) * 0.5f - 0.25f) * 0.34f, y = 0.2f + f * 0.31f, r = 0.165f * q;
                if (q < 0.05f)
                    continue;
                for (int j = 0; j < 6; j++) {
                    // el marco de cada celda
                    float a = (j + 0.5f) * Mth.TWO_PI / 6, b = (j + 1.5f) * Mth.TWO_PI / 6;
                    placa(vc, p, x + Mth.cos(a) * r, y + Mth.sin(a) * r, 0, x + Mth.cos(b) * r, y + Mth.sin(b) * r, 0, 0, 1, 0.05f * q, 0.018f, 0.05f * q, 0.018f, Anatomia.FILO, Obras.metal(i + j, 0.8f), luz);
                }
                Anatomia.tramo(vc, p, x, y - r * 0.8f, 0, x, y + r * 0.8f, 0, 1, 0, 0, r * 0.78f, 0.01f, r * 0.78f, 0.01f, Anatomia.BABA, Celulas.entre(Celulas.mezcla(o.color, 0.45f + 0.25f * Mth.sin(t * 0.08f + i * 0.9f)), 0xFFFFFF, 0.1f), Anatomia.BRILLO, Anatomia.LIMPIO);
            }
        o.luz(0, 1, 0, 1, 0.25f * o.k, o.color);
    }

    // ------------------------------------------------------------------ el nido, del cuarto nivel en adelante

    /** Las aletas del cuarto nivel y la corona del quinto. {@code cuatro} y {@code cinco} van de 0 a 1. */
    static void nido(VertexConsumer vc, PoseStack ms, int luz, float t, float cuatro, float cinco, Obras.Obra o) {
        PoseStack.Pose p = ms.last();
        Anatomia.mira(p);
        for (int i = 0; i < 6; i++) {
            // costillas enormes, con una cuchilla y una fila de placas por fuera
            float a = (i + 0.5f) * Mth.TWO_PI / 6, s = Mth.sin(a), c = Mth.cos(a), m = 0.06f * Mth.sin(t * 0.045f + i);
            Obras.arco(vc, p, luz, o, a, 2.35f, 0, 3.5f + m, 3.1f, 1.3f + m, 5.3f, 12, 0.23f, 0.07f, i * 7, cuatro);
            if (cuatro < 0.6f)
                continue;
            float k = (cuatro - 0.6f) / 0.4f;
            for (int j = 1; j < 5; j++) {
                float q = j * 0.18f, r = (1 - q) * (1 - q) * 2.35f + 2 * q * (1 - q) * 3.5f + q * q * 1.3f, h = 2 * q * (1 - q) * 3.1f + q * q * 5.3f, l = (0.62f - 0.08f * j) * k;
                placa(vc, p, s * (r + 0.1f), h, c * (r + 0.1f), s * (r + 0.24f + l * 0.35f), h + l, c * (r + 0.24f + l * 0.35f), c, -s, 0.2f * k, 0.06f, 0.02f, 0.015f, Anatomia.CHAPA_C, Obras.metal(i * 3 + j, 0.95f), luz);
                vena(vc, p, s * (r + 0.19f), h + 0.02f, c * (r + 0.19f), s * (r + 0.28f + l * 0.3f), h + l * 0.85f, c * (r + 0.28f + l * 0.3f), c, -s, 0.022f * k, Celulas.mezcla(o.color, 0.55f + 0.45f * Mth.sin(t * 0.1f - j * 0.9f)));
            }
            Obras.gema(vc, p, s * (1.3f + m), 5.36f, c * (1.3f + m), 0.1f * k, 0.24f * k, o.color);
            o.luz(s * (1.3f + m), 5.4f, c * (1.3f + m), 0.5f * k, 0.5f, o.color);
        }
        if (cinco <= 0.02f)
            return;
        // la corona: dos coronas de pétalos que giran despacio y, en medio, una gema que late
        float y = 6.3f + 0.08f * Mth.sin(t * 0.05f), late = 0.5f + 0.5f * Mth.sin(t * 0.09f);
        for (int f = 0; f < 2; f++)
            for (int i = 0; i < 8; i++) {
                float a = i * Mth.TWO_PI / 8 + (f == 0 ? 0.012f : -0.009f) * t, abre = 0.12f * late, s = Mth.sin(a), c = Mth.cos(a), r = (f == 0 ? 0.5f : 0.34f) * cinco, r1 = (f == 0 ? 1.15f + abre : 0.62f + abre * 0.6f) * cinco, y1 = y + (f == 0 ? 0.35f : 1.05f) * cinco, y2 = y + (f == 0 ? 1.0f : 1.7f) * cinco, r2 = (f == 0 ? 1.05f : 0.3f) * cinco;
                placa(vc, p, s * r, y, c * r, s * r1, y1, c * r1, c, -s, 0.1f * cinco, 0.05f, 0.2f * cinco, 0.045f, f == 0 ? Anatomia.CHAPA_B : Anatomia.CHAPA_A, Obras.metal(i + f * 9, 0.9f), luz);
                placa(vc, p, s * r1, y1, c * r1, s * r2, y2, c * r2, c, -s, 0.2f * cinco, 0.045f, 0.01f, 0.01f, Anatomia.FILO, Obras.metal(i + 4, 1), luz);
                vena(vc, p, s * (r + 0.06f), y, c * (r + 0.06f), s * (r1 + 0.055f), y1, c * (r1 + 0.055f), c, -s, 0.025f * cinco, Celulas.mezcla(o.color, 0.6f + 0.4f * late));
            }
        Obras.gema(vc, p, 0, y + 0.75f, 0, (0.28f + 0.04f * late) * cinco, (0.7f + 0.06f * late) * cinco, o.color);
        for (int i = 0; i < 14; i++) {
            float a = i * 2.4f + t * (0.02f + 0.02f * Celulas.azar(i, 2)), r = (0.7f + 0.9f * Celulas.azar(i, 3)) * cinco;
            Celulas.nanite(vc, p, Mth.sin(a) * r, y + 1.4f * Celulas.azar(i, 4), Mth.cos(a) * r, 0.11f * cinco, a + Mth.HALF_PI, 0, i % 3 == 0, i % 3 == 0 ? o.color : 0xFF98A4AE, luz);
        }
        o.luz(0, y + 0.75f, 0, 1.9f * cinco, 0.5f + 0.25f * late, o.color);
    }
}
