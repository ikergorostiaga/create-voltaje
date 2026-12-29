package com.voltaje.defensa.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.voltaje.defensa.VoltajeDefensa;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Telas que se mueven con el viento: las banderas y las velas. */
final class Bandera {

    static final ResourceLocation VOLTAJE = tela("bandera"), PIRATA = tela("bandera_pirata"), VELA = tela("vela"), VELA_CALAVERA = tela("vela_calavera"), ASTA = tela("asta"), JARCIA = tela("jarcia"), EQUIPO = tela("bandera_equipo");

    private Bandera() {
    }

    private static ResourceLocation tela(String n) {
        return ResourceLocation.fromNamespaceAndPath(VoltajeDefensa.MOD_ID, "textures/entity/barco/" + n + ".png");
    }

    private static void punto(PoseStack.Pose p, VertexConsumer vc, float x, float y, float z, float u, float v, float nx, float ny, float nz, int luz) {
        punto(p, vc, x, y, z, u, v, nx, ny, nz, luz, -1);
    }

    private static void punto(PoseStack.Pose p, VertexConsumer vc, float x, float y, float z, float u, float v, float nx, float ny, float nz, int luz, int color) {
        vc.addVertex(p, x, y, z).setColor(color).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(luz).setNormal(p, nx, ny, nz);
    }

    /** Un palo cuadrado desde el origen hacia arriba. */
    static void asta(PoseStack ms, MultiBufferSource buffer, int luz, float alto) {
        VertexConsumer vc = buffer.getBuffer(RenderType.entityCutoutNoCull(ASTA));
        PoseStack.Pose p = ms.last();
        float g = 0.04f;
        for (int i = 0; i < 4; i++) {
            float c = i % 2 == 0 ? 0 : i == 1 ? 1 : -1, s = i % 2 == 1 ? 0 : i == 0 ? 1 : -1;
            float ax = (c - s) * g, az = (s + c) * g, bx = (c + s) * g, bz = (s - c) * g;
            punto(p, vc, ax, 0, az, 0, 1, c, 0, s, luz);
            punto(p, vc, bx, 0, bz, 1, 1, c, 0, s, luz);
            punto(p, vc, bx, alto, bz, 1, 0, c, 0, s, luz);
            punto(p, vc, ax, alto, az, 0, 0, c, 0, s, luz);
        }
    }

    /** Una bandera colgada del origen (su esquina de arriba) que ondea hacia +z. viento: de 0, caída, a 1, bien tiesa. */
    static void dibujar(PoseStack ms, MultiBufferSource buffer, int luz, ResourceLocation tela, float t, float ancho, float alto, float viento) {
        dibujar(ms, buffer, luz, tela, t, ancho, alto, viento, -1);
    }

    /** Teñida de ese color. */
    static void dibujar(PoseStack ms, MultiBufferSource buffer, int luz, ResourceLocation tela, float t, float ancho, float alto, float viento, int color) {
        VertexConsumer vc = buffer.getBuffer(RenderType.entityCutoutNoCull(tela));
        PoseStack.Pose p = ms.last();
        int n = 8;
        viento = Mth.clamp(viento, 0, 1);
        float cae = (1 - viento) * 0.55f;
        for (int i = 0; i < n; i++) {
            float a = (float) i / n, b = (float) (i + 1) / n;
            float xa = onda(a, t, viento) * ancho, xb = onda(b, t, viento) * ancho, ya = -cae * a * a * ancho, yb = -cae * b * b * ancho;
            float za = a * ancho * (1 - cae * 0.4f), zb = b * ancho * (1 - cae * 0.4f), l = Mth.sqrt((xb - xa) * (xb - xa) + (zb - za) * (zb - za));
            float nx = (zb - za) / l, nz = -(xb - xa) / l;
            punto(p, vc, xa, ya, za, a, 0, nx, 0, nz, luz, color);
            punto(p, vc, xb, yb, zb, b, 0, nx, 0, nz, luz, color);
            punto(p, vc, xb, yb - alto, zb, b, 1, nx, 0, nz, luz, color);
            punto(p, vc, xa, ya - alto, za, a, 1, nx, 0, nz, luz, color);
        }
    }

    private static float onda(float f, float t, float viento) {
        return Mth.sin(f * 7 - t * (0.12f + 0.2f * viento)) * 0.09f * f * (0.5f + viento);
    }

    /** Una vela cuadrada, con su centro de arriba en el origen, hinchada hacia +z. De ancha tiene ancho arriba y abajo bajo. */
    static void vela(PoseStack ms, MultiBufferSource buffer, int luz, ResourceLocation tela, float t, float ancho, float bajo, float alto, float hincha) {
        VertexConsumer vc = buffer.getBuffer(RenderType.entityCutoutNoCull(tela));
        PoseStack.Pose p = ms.last();
        int n = 6;
        float late = hincha * (1 + 0.07f * Mth.sin(t * 0.06f));
        for (int i = 0; i < n; i++)
            for (int j = 0; j < n; j++) {
                float[][] q = new float[4][];
                for (int k = 0; k < 4; k++) {
                    float u = (i + (k == 1 || k == 2 ? 1 : 0)) / (float) n, v = (j + (k > 1 ? 1 : 0)) / (float) n;
                    q[k] = new float[] { (u - 0.5f) * Mth.lerp(v, ancho, bajo), -v * alto, late * Mth.sin(u * Mth.PI) * Mth.sin(v * Mth.PI * 0.86f) + 0.02f * Mth.sin(t * 0.11f + u * 9 + v * 5), u, v };
                }
                float ax = q[1][0] - q[0][0], az = q[1][2] - q[0][2], by = q[3][1] - q[0][1], bz = q[3][2] - q[0][2], bx = q[3][0] - q[0][0], ay = q[1][1] - q[0][1];
                float nx = ay * bz - az * by, ny = az * bx - ax * bz, nz = ax * by - ay * bx, l = Mth.sqrt(nx * nx + ny * ny + nz * nz);
                for (float[] c : q)
                    punto(p, vc, c[0], c[1], c[2], c[3], c[4], -nx / l, -ny / l, -nz / l, luz);
            }
    }

    /** Una vela de cuchillo: un triángulo entre tres puntos, algo hinchado hacia +x. */
    static void foque(PoseStack ms, MultiBufferSource buffer, int luz, ResourceLocation tela, float t, float[] a, float[] b, float[] c, float hincha) {
        VertexConsumer vc = buffer.getBuffer(RenderType.entityCutoutNoCull(tela));
        PoseStack.Pose p = ms.last();
        int n = 4;
        for (int i = 0; i < n; i++) {
            float f = (float) i / n, g = (float) (i + 1) / n;
            float[][] q = { entre(a, b, f), entre(a, b, g), entre(a, c, g), entre(a, c, f) };
            float late = hincha * (1 + 0.1f * Mth.sin(t * 0.07f)), bf = late * Mth.sin(f * Mth.PI), bg = late * Mth.sin(g * Mth.PI);
            float[] mf = entre(q[0], q[3], 0.5f), mg = entre(q[1], q[2], 0.5f);
            mf[0] += bf;
            mg[0] += bg;
            // dos tiras, con la barriga en medio
            tira(p, vc, q[0], q[1], mg, mf, f, g, 0, 0.5f, luz);
            tira(p, vc, mf, mg, q[2], q[3], f, g, 0.5f, 1, luz);
        }
    }

    /** Las escalas de cuerda, de lo alto del palo a las dos bordas. */
    static void jarcia(PoseStack ms, MultiBufferSource buffer, int luz, float z, float x, float y, float ancho, float arriba) {
        VertexConsumer vc = buffer.getBuffer(RenderType.entityCutoutNoCull(JARCIA));
        PoseStack.Pose p = ms.last();
        for (int s = -1; s <= 1; s += 2) {
            punto(p, vc, s * 0.2f, arriba, z - 0.15f, 0.4f, 0, s, 0.2f, 0, luz);
            punto(p, vc, s * 0.2f, arriba, z + 0.15f, 0.6f, 0, s, 0.2f, 0, luz);
            punto(p, vc, s * x, y, z + ancho, 1, 1, s, 0.2f, 0, luz);
            punto(p, vc, s * x, y, z - ancho, 0, 1, s, 0.2f, 0, luz);
        }
    }

    private static float[] entre(float[] a, float[] b, float f) {
        return new float[] { Mth.lerp(f, a[0], b[0]), Mth.lerp(f, a[1], b[1]), Mth.lerp(f, a[2], b[2]) };
    }

    private static void tira(PoseStack.Pose p, VertexConsumer vc, float[] a, float[] b, float[] c, float[] d, float f, float g, float u0, float u1, int luz) {
        punto(p, vc, a[0], a[1], a[2], u0, f, 1, 0, 0, luz);
        punto(p, vc, b[0], b[1], b[2], u0, g, 1, 0, 0, luz);
        punto(p, vc, c[0], c[1], c[2], u1, g, 1, 0, 0, luz);
        punto(p, vc, d[0], d[1], d[2], u1, f, 1, 0, 0, luz);
    }
}
