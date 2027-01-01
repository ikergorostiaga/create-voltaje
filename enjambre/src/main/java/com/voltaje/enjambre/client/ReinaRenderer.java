package com.voltaje.enjambre.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.voltaje.enjambre.colmena.ReinaEntity;
import com.voltaje.enjambre.colmena.RivalEntity;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** La reina: abdomen, pecho abierto con el núcleo dentro, cabeza con corona, seis patas de cuchilla y dos guadañas. Cada ataque mueve sus propias piezas. */
public class ReinaRenderer extends EntityRenderer<ReinaEntity> {

    private static final int ROJO = RivalEntity.ROJO, METAL = 0xB8A09A;
    /** Las posturas de una guadaña: codo, muñeca, curva de la hoja y punta. */
    private static final float[][] QUIETA = { { 1.25f, 3.3f, -0.6f }, { 1.15f, 2.55f, -1.45f }, { 1.05f, 1.5f, -2.25f }, { 0.55f, 0.95f, -1.35f } }, ALTA = { { 1.45f, 3.95f, 0.05f }, { 1.75f, 4.85f, -0.1f }, { 1.7f, 6, -0.9f }, { 0.95f, 5.7f, -2.1f } },
            CORTE = { { 1.05f, 2.7f, -1.25f }, { 0.55f, 1.95f, -2.25f }, { -0.3f, 1.55f, -3.3f }, { -1.5f, 0.9f, -2.9f } }, CLAVADA = { { 1.15f, 2.65f, -1.15f }, { 1, 1.75f, -2 }, { 0.95f, 0.95f, -2.6f }, { 0.7f, -0.5f, -2.35f } },
            ABIERTA = { { 1.75f, 3.6f, 0 }, { 2.5f, 4.2f, -0.4f }, { 3, 5.1f, -1 }, { 2.3f, 5.6f, -1.8f } };

    public ReinaRenderer(EntityRendererProvider.Context c) {
        super(c);
        shadowRadius = 1.9f;
    }

    /** De 0 a 1 entre dos momentos, suave. */
    private static float entre(float t, float a, float b) {
        return (float) Mth.smoothstep(Mth.clamp((t - a) / (b - a), 0, 1));
    }

    @Override
    public void render(ReinaEntity e, float yaw, float pt, PoseStack ms, MultiBufferSource b, int luz) {
        float anda = Mth.lerp(pt, e.andaAntes, e.anda), va = Mth.clamp((e.anda - e.andaAntes) * 9, 0, 1), muere = e.deathTime > 0 ? Mth.clamp((e.deathTime + pt) / 14, 0, 1) : 0;
        ms.pushPose();
        ms.mulPose(Axis.YP.rotationDegrees(180 - Mth.rotLerp(pt, e.yBodyRotO, e.yBodyRot)));
        dibuja(ms, b, luz, e.hurtTime > 0 ? OverlayTexture.pack(0, 3) : OverlayTexture.NO_OVERLAY, e.tickCount + pt, anda, va, e.ataque(), e.ataque() == ReinaEntity.NADA ? 0 : e.ticks + pt, e.fase(), muere, !e.onGround() && e.ataque() == ReinaEntity.SALTO && e.ticks > 12,
                Mth.clamp(Mth.wrapDegrees(Mth.rotLerp(pt, e.yHeadRotO, e.yHeadRot) - Mth.rotLerp(pt, e.yBodyRotO, e.yBodyRot)), -50, 50), e.getViewXRot(pt));
        ms.popPose();
        super.render(e, yaw, pt, ms, b, luz);
    }

    /** Con el origen en el suelo y mirando hacia -z. {@code deshecha} va de 0 (entera) a 1 (una nube de piezas). */
    static void dibuja(PoseStack ms, MultiBufferSource b, int luz, int tinte, float t, float anda, float va, int ataque, float k, int fase, float deshecha, boolean vuela, float gira, float mira) {
        float alza = 0, corte = 0, clava = 0, abre = 0, agacha = 0, inclina = 0, suelta = deshecha;
        switch (ataque) {
            case ReinaEntity.TAJO -> {
                alza = entre(k, 0, 8);
                corte = entre(k, 8, 11.5f);
                float fin = entre(k, 15, 24);
                alza *= 1 - fin;
                corte *= 1 - fin;
                inclina = 0.34f * corte - 0.22f * alza * (1 - corte);
            }
            case ReinaEntity.PINCHOS -> {
                alza = entre(k, 0, 11);
                clava = entre(k, 11, 14);
                float fin = entre(k, 25, 34);
                alza *= 1 - fin;
                clava *= 1 - fin;
                inclina = 0.42f * clava - 0.28f * alza * (1 - clava);
                agacha = 0.35f * clava;
            }
            case ReinaEntity.SALTO -> {
                agacha = vuela ? 0 : k < 14 ? 0.75f * entre(k, 0, 10) : 0.8f * (1 - entre(k, 49, 60));
                alza = vuela ? 0.8f : k < 14 ? 0 : 0.8f * (1 - entre(k, 48, 51));
                clava = vuela || k < 14 ? 0 : entre(k, 48, 50) * (1 - entre(k, 53, 60));
                inclina = vuela ? -0.15f : 0.2f * agacha;
            }
            case ReinaEntity.CRIAS -> {
                abre = entre(k, 0, 14) * (1 - entre(k, 25, 34));
                inclina = -0.4f * abre;
            }
            case ReinaEntity.NUBE -> suelta = Math.max(suelta, entre(k, 5, 15) * (1 - entre(k, 19, 29)));
            default -> {
            }
        }
        float entera = 1 - suelta, late = 0.5f + 0.5f * Mth.sin(t * (0.16f + 0.07f * fase)), alto = 0.06f * Mth.sin(t * 0.09f) - agacha + 0.25f * abre, rabia = (fase - 1) / 2f;
        int fuego = Celulas.entre(ROJO, 0xFFB060, 0.25f * late + 0.3f * rabia);
        VertexConsumer vc = b.getBuffer(Celulas.tipo());
        PoseStack.Pose p = ms.last();

        // el abdomen, que se hincha cuando suelta crías
        float hincha = 1 + 0.22f * abre * (1 + 0.3f * Mth.sin(t * 1.4f)) + 0.03f * Mth.sin(t * 0.12f);
        for (int i = 0; i < 96; i++) {
            float y = 1 - 2 * (i + 0.5f) / 96, r = Mth.sqrt(1 - y * y), a = i * 2.39996f;
            float x = Mth.cos(a) * r, z = y;
            boolean luce = i % 7 == 3;
            pieza(vc, p, x * 0.72f * hincha, 1.72f + alto + Mth.sin(a) * r * 0.6f * hincha - 0.16f * z, 1.25f + z * 1.15f, 0.3f - 0.07f * Math.abs(z), a * 0.2f, 0.25f * z, i, luce, fuego, suelta, t, luz, tinte);
        }
        // las placas del lomo y el aguijón
        for (int i = 0; i < 6; i++) {
            float z = 0.45f + 0.34f * i, y = 2.36f - 0.06f * i * i * 0.35f + alto, l = 0.5f - 0.045f * i;
            Celulas.caja(vc, p, 0, y, z, l * entera, 0.06f * entera, 0.2f * entera, 0, 0.35f, Celulas.CLARO + i, 0xFF6E2A28, luz, tinte);
            Celulas.palo(vc, p, 0, y, z, 0, y + (0.5f - 0.05f * i) * entera, z + 0.24f, 0.09f * entera, 0.16f * entera, Celulas.METAL + i, 0xFF000000 | METAL, luz, tinte);
        }
        if (entera > 0.05f) {
            float ax = 0, ay = 1.5f + alto, az = 2.3f;
            for (int i = 0; i < 5; i++) {
                float bx = 0.06f * Mth.sin(t * 0.08f + i), by = ay + 0.05f + 0.09f * i, bz = az + 0.27f - 0.02f * i;
                Celulas.palo(vc, p, ax, ay, az, bx, by, bz, (0.26f - 0.045f * i) * entera, (0.26f - 0.045f * i) * entera, i % 2 == 0 ? Celulas.METAL + i : Celulas.CLARO + i, i % 2 == 0 ? 0xFF000000 | METAL : 0xFF7E302C, luz, tinte);
                ax = bx;
                ay = by;
                az = bz;
            }
        }
        patas(vc, p, t, anda, va, alto, entera, vuela, fuego, luz, tinte);

        // de la cintura para arriba se inclina entera
        ms.pushPose();
        ms.translate(0, 1.85 + alto, 0.15);
        ms.mulPose(Axis.XP.rotation(-inclina));
        ms.translate(0, -1.85, -0.15);
        p = ms.last();
        for (int i = 0; i < 84; i++) {
            // el torso: un anillo que se estrecha en la cintura, con el pecho abierto por delante
            float h = (i + 0.5f) / 84, a = i * 2.39996f, d = Mth.cos(a), ancho = 0.34f + 0.3f * Mth.sin(Mth.clamp(h * 1.15f, 0, 1) * Mth.PI * 0.8f);
            if (d < -0.72f && h > 0.35f && h < 0.85f)
                continue;
            pieza(vc, p, Mth.sin(a) * ancho * 1.25f, 1.75f + 1.5f * h, 0.1f - 0.45f * h + d * ancho, 0.24f, a, 0.15f, i + 100, i % 11 == 5, fuego, suelta, t, luz, tinte);
        }
        if (entera > 0.05f)
            for (int l = -1; l <= 1; l += 2) {
                // costillas que enmarcan el núcleo y hombreras de púas
                for (int i = 0; i < 4; i++) {
                    float y = 2.25f + 0.24f * i, s = 0.07f * late;
                    Celulas.palo(vc, p, 0.56f * l, y + 0.06f, -0.3f, (0.34f + s) * l, y, -0.86f, 0.07f * entera, 0.11f * entera, Celulas.CLARO + i, 0xFF8A3632, luz, tinte);
                    Celulas.palo(vc, p, (0.34f + s) * l, y, -0.86f, (0.12f + s) * l, y - 0.05f, -0.92f, 0.05f * entera, 0.08f * entera, Celulas.CLARO + i, 0xFFB0584C, luz, tinte);
                }
                Celulas.caja(vc, p, 0.74f * l, 3.16f, -0.3f, 0.26f * entera, 0.16f * entera, 0.32f * entera, 0, 0, Celulas.CLARO + 3, 0xFF6E2A28, luz, tinte);
                for (int i = 0; i < 3; i++)
                    Celulas.palo(vc, p, (0.68f + 0.1f * i) * l, 3.24f, -0.44f + 0.22f * i, (0.86f + 0.2f * i) * l, 3.24f + (0.62f - 0.12f * i) * entera, -0.4f + 0.32f * i, 0.09f * entera, 0.12f * entera, Celulas.METAL + i, 0xFF000000 | METAL, luz, tinte);
            }
        float nu = (0.21f + 0.05f * late + 0.05f * rabia) * (0.5f + 0.5f * entera);
        Celulas.caja(vc, p, 0, 2.62f, -0.5f, nu, nu, nu, t * 0.05f, t * 0.035f, Celulas.LUZ + 4, Celulas.entre(ROJO, 0xFFE0B0, 0.45f + 0.3f * late), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        for (int i = 0; i < 10; i++) {
            float a = t * 0.09f + i * Mth.TWO_PI / 10;
            Celulas.caja(vc, p, Mth.cos(a) * 0.36f, 2.62f + 0.1f * Mth.sin(a * 2 + t * 0.05f), -0.5f + Mth.sin(a) * 0.3f, 0.035f, 0.035f, 0.035f, a, 0, Celulas.LUZ + i % 4, fuego, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        }
        for (int l = -1; l <= 1; l += 2)
            guadana(vc, p, l, alza, corte, clava, abre, entera, t, fuego, luz, tinte);
        cabeza(ms, b, t, gira, mira, abre, entera, suelta, late, fuego, luz, tinte);
        ms.pushPose();
        ms.translate(0, 2.62, -0.6);
        LuzEnjambre.cruz(b.getBuffer(LuzEnjambre.BRILLO), ms.last().pose(), 1.1f + 0.35f * late + 0.6f * abre, 1, 0.26f, 0.16f, 0.55f + 0.2f * rabia);
        ms.popPose();
        ms.popPose();

        // las piezas sueltas que siempre le dan vueltas, más cuanto peor está
        vc = b.getBuffer(Celulas.tipo());
        p = ms.last();
        for (int i = 0; i < 26 + 24 * fase; i++) {
            float a = t * (0.03f + 0.04f * Celulas.azar(i, 11)) + i * 2.4f, r = 1.3f + 1.3f * Celulas.azar(i, 12), y = 0.3f + 4.2f * Mth.frac(Celulas.azar(i, 13) + t * 0.004f);
            boolean luce = i % 4 == 0;
            Celulas.cubo(vc, p, Mth.cos(a) * r, y, Mth.sin(a) * r, (0.05f + 0.06f * Celulas.azar(i, 14)) * Mth.sin(Mth.PI * y / 4.6f), (luce ? Celulas.LUZ : Celulas.METAL) + i % 4, luce ? fuego : 0xFF000000 | METAL, luce ? LightTexture.FULL_BRIGHT : luz);
        }
    }

    /** Una pieza del cuerpo que, si está deshecha, vuela en remolino alrededor. */
    private static void pieza(VertexConsumer vc, PoseStack.Pose p, float x, float y, float z, float lado, float gira, float cabecea, int i, boolean luce, int fuego, float suelta, float t, int luz, int tinte) {
        float s = lado * (0.85f + 0.3f * Celulas.azar(i, 1));
        if (suelta > 0) {
            float a = i * 2.4f + t * (0.12f + 0.15f * Celulas.azar(i, 2)), r = 0.5f + 1.9f * Celulas.azar(i, 3);
            x = Mth.lerp(suelta, x, Mth.cos(a) * r);
            y = Mth.lerp(suelta, y, 0.3f + 3.8f * Celulas.azar(i, 4) + 0.3f * Mth.sin(t * 0.2f + i));
            z = Mth.lerp(suelta, z, Mth.sin(a) * r);
            s *= 1 - 0.45f * suelta;
            gira += t * 0.2f * suelta;
        }
        Celulas.caja(vc, p, x, y, z, s / 2, s / 2, s / 2, gira, cabecea, (luce ? Celulas.LUZ : Celulas.METAL) + i % (luce ? 4 : 8), luce ? Celulas.mezcla(fuego, 0.75f + 0.25f * Mth.sin(t * 0.2f + i)) : Celulas.mezcla(METAL, 0.7f + 0.3f * Celulas.azar(i, 5)), luce ? LightTexture.FULL_BRIGHT : luz, tinte);
    }

    private static void patas(VertexConsumer vc, PoseStack.Pose p, float t, float anda, float va, float alto, float entera, boolean vuela, int fuego, int luz, int tinte) {
        if (entera < 0.05f)
            return;
        for (int i = 0; i < 6; i++) {
            int l = i < 3 ? -1 : 1, fila = i % 3;
            float fase = anda * 2.8f + ((fila + (l > 0 ? 1 : 0)) % 2) * Mth.PI, paso = -Mth.sin(fase) * 0.55f * va, alza = Math.max(0, Mth.cos(fase)) * 0.55f * va;
            float abre = new float[] { 1.55f, 2.05f, 1.6f }[fila], lejos = new float[] { -1.45f, 0.35f, 2.05f }[fila];
            float hx = 0.52f * l, hy = 1.75f + alto, hz = -0.15f + 0.45f * fila, fx = abre * l, fy = alza, fz = lejos + paso;
            if (vuela) {
                fx *= 0.75f;
                fy = 0.5f + 0.15f * Mth.sin(t * 0.7f + i);
                fz = lejos * 0.7f + 0.9f;
            }
            float kx = Mth.lerp(0.55f, hx, fx) + 0.25f * l, ky = hy + 1.15f - 0.35f * Math.max(0, alto) + alza * 0.5f - (vuela ? 0.4f : 0), kz = Mth.lerp(0.5f, hz, fz);
            // muslo, articulación con luz y cuchilla en dos tramos hasta el suelo
            Celulas.palo(vc, p, hx, hy, hz, kx, ky, kz, 0.24f * entera, 0.28f * entera, Celulas.METAL + i, 0xFF000000 | METAL, luz, tinte);
            Celulas.palo(vc, p, Mth.lerp(0.25f, hx, kx), Mth.lerp(0.25f, hy, ky) + 0.1f, Mth.lerp(0.25f, hz, kz), Mth.lerp(0.9f, hx, kx), Mth.lerp(0.9f, hy, ky) + 0.12f, Mth.lerp(0.9f, hz, kz), 0.16f * entera, 0.14f * entera, Celulas.CLARO + i, 0xFF7E302C, luz, tinte);
            Celulas.caja(vc, p, kx, ky, kz, 0.14f * entera, 0.14f * entera, 0.14f * entera, 0.6f, 0.4f, Celulas.LUZ + i % 4, fuego, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
            float mx = Mth.lerp(0.45f, kx, fx) + 0.2f * l, my = Mth.lerp(0.45f, ky, fy), mz = Mth.lerp(0.45f, kz, fz);
            Celulas.palo(vc, p, kx, ky, kz, mx, my, mz, 0.17f * entera, 0.24f * entera, Celulas.CLARO + i, 0xFF9A9AA4, luz, tinte);
            Celulas.palo(vc, p, mx, my, mz, fx, fy - 0.05f, fz, 0.09f * entera, 0.16f * entera, Celulas.CLARO + i + 1 - i / 5, 0xFFC8CCD6, luz, tinte);
            Celulas.palo(vc, p, kx + 0.04f * l, ky - 0.05f, kz, mx + 0.06f * l, my, mz, 0.05f * entera, 0.06f * entera, Celulas.LUZ + 4, fuego, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
            // una púa en la rodilla
            Celulas.palo(vc, p, kx, ky, kz, kx + 0.1f * l, ky + 0.45f * entera, kz + 0.12f, 0.08f * entera, 0.1f * entera, Celulas.METAL + i, 0xFF000000 | METAL, luz, tinte);
        }
    }

    private static void guadana(VertexConsumer vc, PoseStack.Pose p, int l, float alza, float corte, float clava, float abre, float entera, float t, int fuego, int luz, int tinte) {
        if (entera < 0.05f)
            return;
        float[][] q = new float[4][3];
        float flota = 0.07f * Mth.sin(t * 0.09f + l);
        for (int i = 0; i < 4; i++)
            for (int j = 0; j < 3; j++) {
                float v = Mth.lerp(alza, QUIETA[i][j], ALTA[i][j]);
                v = Mth.lerp(corte, v, CORTE[i][j]);
                v = Mth.lerp(clava, v, CLAVADA[i][j]);
                v = Mth.lerp(abre, v, ABIERTA[i][j]);
                q[i][j] = (j == 0 ? l * v : v) + (j == 1 ? flota * (1 - clava) : 0);
            }
        float[] h = { 0.72f * l, 3.05f, -0.3f };
        Celulas.palo(vc, p, h[0], h[1], h[2], q[0][0], q[0][1], q[0][2], 0.22f * entera, 0.24f * entera, Celulas.METAL + 2, 0xFF000000 | METAL, luz, tinte);
        Celulas.caja(vc, p, q[0][0], q[0][1], q[0][2], 0.15f * entera, 0.15f * entera, 0.15f * entera, 0.5f, 0.5f, Celulas.LUZ + 1, fuego, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        Celulas.palo(vc, p, q[0][0], q[0][1], q[0][2], q[1][0], q[1][1], q[1][2], 0.18f * entera, 0.24f * entera, Celulas.METAL + 4, 0xFF000000 | METAL, luz, tinte);
        Celulas.palo(vc, p, q[0][0], q[0][1] + 0.1f, q[0][2], q[1][0], q[1][1] + 0.12f, q[1][2], 0.24f * entera, 0.1f * entera, Celulas.CLARO + 4, 0xFF7E302C, luz, tinte);
        Celulas.caja(vc, p, q[1][0], q[1][1], q[1][2], 0.16f * entera, 0.16f * entera, 0.16f * entera, 0, 0.7f, Celulas.METAL + 5, 0xFF000000 | METAL, luz, tinte);
        // la hoja es una curva de la muñeca a la punta, con el filo encendido
        float[] a = q[1];
        for (int i = 1; i <= 8; i++) {
            float s = i / 8f;
            float[] c = new float[3];
            for (int j = 0; j < 3; j++)
                c[j] = (1 - s) * (1 - s) * q[1][j] + 2 * s * (1 - s) * q[2][j] + s * s * q[3][j];
            float w = (0.44f * (1 - s * 0.85f) + 0.03f) * entera;
            Celulas.palo(vc, p, a[0], a[1], a[2], c[0], c[1], c[2], 0.07f * entera, w, Celulas.CLARO + i % 8, Celulas.mezcla(0xD4D8E2, 0.8f + 0.2f * (i % 2)), luz, tinte);
            float cae = (w * 0.5f + 0.015f) * (a[2] > c[2] ? -1 : 1);
            Celulas.palo(vc, p, a[0], a[1] + cae, a[2], c[0], c[1] + cae * 0.9f, c[2], 0.045f * entera, 0.05f * entera, Celulas.LUZ + 4, fuego, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
            a = c;
        }
    }

    private static void cabeza(PoseStack ms, MultiBufferSource b, float t, float gira, float mira, float abre, float entera, float suelta, float late, int fuego, int luz, int tinte) {
        VertexConsumer vc = b.getBuffer(Celulas.tipo());
        // el cuello
        PoseStack.Pose p = ms.last();
        for (int i = 0; i < 4; i++)
            Celulas.caja(vc, p, 0, 3.22f + 0.11f * i, -0.38f - 0.1f * i, (0.17f - 0.01f * i) * entera, 0.07f * entera, (0.17f - 0.01f * i) * entera, 0, 0.3f, Celulas.METAL + i, 0xFF000000 | METAL, luz, tinte);
        ms.pushPose();
        ms.translate(0, 3.72, -0.78);
        ms.mulPose(Axis.YP.rotationDegrees(-gira));
        ms.mulPose(Axis.XP.rotationDegrees(-Mth.clamp(mira, -40, 40) + 28 * abre));
        p = ms.last();
        for (int i = 0; i < 40; i++) {
            float y = 1 - 2 * (i + 0.5f) / 40, r = Mth.sqrt(1 - y * y), a = i * 2.39996f, z = Mth.sin(a) * r;
            pieza(vc, p, Mth.cos(a) * r * 0.27f * (1 + 0.25f * z), y * 0.22f + 0.06f * z, z * 0.42f, 0.19f, a * 0.2f, 0, i + 200, false, fuego, suelta, t, luz, tinte);
        }
        if (entera > 0.05f) {
            // la placa de la frente, el hocico y las dos mandíbulas
            Celulas.caja(vc, p, 0, 0.2f, -0.18f, 0.25f * entera, 0.06f * entera, 0.34f * entera, 0, -0.3f, Celulas.CLARO + 2, 0xFF7E302C, luz, tinte);
            Celulas.caja(vc, p, 0, -0.04f, -0.5f, 0.16f * entera, 0.1f * entera, 0.18f * entera, 0, -0.25f, Celulas.METAL + 6, 0xFF000000 | METAL, luz, tinte);
            float boca = 0.08f + 0.05f * Mth.sin(t * 0.3f) + 0.22f * abre;
            for (int l = -1; l <= 1; l += 2) {
                Celulas.palo(vc, p, 0.17f * l, -0.1f, -0.36f, (0.2f + boca) * l, -0.2f, -0.68f, 0.08f * entera, 0.1f * entera, Celulas.CLARO + 1, 0xFFB8BCC8, luz, tinte);
                Celulas.palo(vc, p, (0.2f + boca) * l, -0.2f, -0.68f, (0.03f + boca * 0.5f) * l, -0.24f, -0.94f, 0.05f * entera, 0.08f * entera, Celulas.CLARO + 2, 0xFFE0E4EC, luz, tinte);
                // tres ojos a cada lado, rasgados
                for (int i = 0; i < 3; i++)
                    Celulas.caja(vc, p, (0.13f + 0.075f * i) * l, 0.09f + 0.055f * i, -0.49f + 0.13f * i, (0.062f - 0.012f * i) * entera, (0.034f - 0.005f * i) * entera, 0.05f * entera, 0.45f * l, 0, Celulas.LUZ + 4, Celulas.entre(ROJO, 0xFFF0C0, 0.55f + 0.3f * late), LightTexture.FULL_BRIGHT,
                            OverlayTexture.NO_OVERLAY);
            }
            // la corona: nueve cuchillas en abanico con la punta encendida
            for (int i = 0; i < 9; i++) {
                float a = (i - 4) * 0.34f, l = (1.15f - 0.075f * Math.abs(i - 4)) * entera * (1 + 0.15f * abre), x = Mth.sin(a), y = Mth.cos(a), z = 0.28f + 0.3f * y * 0.5f;
                float ax = x * 0.2f, ay = 0.12f + y * 0.12f, mx = x * (0.2f + l * 0.6f), my = 0.12f + y * l * 0.6f, tx = x * (0.16f + l * 0.95f), ty = 0.2f + y * l;
                Celulas.palo(vc, p, ax, ay, 0.16f, mx, my, z, 0.1f * entera, 0.13f * entera, Celulas.METAL + i % 8, 0xFF000000 | METAL, luz, tinte);
                Celulas.palo(vc, p, mx, my, z, tx, ty, z + 0.05f, 0.05f * entera, 0.09f * entera, Celulas.CLARO + i % 8, 0xFFC0C4D0, luz, tinte);
                Celulas.caja(vc, p, tx, ty, z + 0.05f, 0.04f * entera, 0.04f * entera, 0.04f * entera, 0.7f, 0.7f, Celulas.LUZ + i % 4, fuego, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
            }
        }
        ms.translate(0, 0.08, -0.5);
        LuzEnjambre.cruz(b.getBuffer(LuzEnjambre.BRILLO), ms.last().pose(), 0.55f, 1, 0.3f, 0.18f, 0.4f * entera);
        ms.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(ReinaEntity e) {
        return Celulas.TEXTURA;
    }
}
