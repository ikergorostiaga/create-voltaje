package com.voltaje.defensa.client;

import org.joml.Vector3f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.voltaje.defensa.VoltajeDefensa;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * El casco de un barco, hecho uniendo cuadernas como en un astillero. Cada cuaderna son siete números en bloques: z (popa negativa),
 * media manga en la borda, media manga en el agua, media manga abajo, altura de la borda, altura de la cubierta y altura de la quilla.
 *
 * La textura tiene arriba el costado (de proa a popa) y a su derecha el espejo de popa, debajo la cubierta vista desde arriba y al
 * final una tira con la baranda. La dibuja herramientas/texturas/barcos.py leyendo estas mismas cuadernas.
 */
final class Casco {

    /** Por dónde pasa el agua, y lo gruesa que es la borda. */
    static final float AGUA = 1, GRUESO = 0.14f;
    private static final int BARANDA = 12;

    /** El barco de guerra. */
    static final Casco GUERRA = new Casco("guerra", true, new float[][] {
            { -9f, 1.6f, 1.35f, 0.6f, 2.35f, 2.25f, 0.55f },
            { -8.2f, 1.95f, 1.75f, 1f, 2.3f, 2.2f, 0.25f },
            { -5.5f, 2.25f, 2.15f, 1.5f, 2.25f, 2.15f, 0f },
            { -2f, 2.35f, 2.3f, 1.7f, 2.25f, 2.15f, 0f },
            { 1.5f, 2.35f, 2.2f, 1.6f, 2.25f, 2.15f, 0f },
            { 4f, 2.15f, 1.75f, 1.1f, 2.4f, 2.3f, 0f },
            { 6f, 1.7f, 1.15f, 0.6f, 2.65f, 2.55f, 0.05f },
            { 7.8f, 1.05f, 0.55f, 0.25f, 3f, 2.9f, 0.2f },
            { 9.2f, 0.4f, 0.16f, 0.08f, 3.35f, 3.2f, 0.6f },
            { 9.9f, 0.06f, 0.05f, 0.04f, 3.55f, 3.35f, 1.1f } });

    /** La balandra pirata: baja, panzuda y con un mástil. */
    static final Casco BALANDRA = new Casco("balandra", false, new float[][] {
            { -5.6f, 1.25f, 0.9f, 0.35f, 3f, 2.35f, 0.7f },
            { -4.9f, 1.45f, 1.2f, 0.6f, 2.85f, 2.35f, 0.35f },
            { -3.1f, 1.6f, 1.55f, 0.95f, 2.65f, 2.35f, 0.1f },
            { -3f, 1.6f, 1.55f, 0.95f, 2.35f, 1.7f, 0.1f },
            { -0.5f, 1.7f, 1.7f, 1.05f, 2.25f, 1.7f, 0f },
            { 2f, 1.6f, 1.45f, 0.85f, 2.35f, 1.7f, 0.05f },
            { 4f, 1.15f, 0.8f, 0.4f, 2.65f, 1.85f, 0.25f },
            { 5.2f, 0.5f, 0.25f, 0.12f, 2.95f, 2.2f, 0.7f },
            { 5.8f, 0.08f, 0.06f, 0.05f, 3.15f, 2.5f, 1.2f } });

    /** El galeón: castillo alto en popa y otro más bajo en proa. */
    static final Casco GALEON = new Casco("galeon", false, new float[][] {
            { -10f, 1.9f, 1.35f, 0.5f, 6.6f, 5.7f, 0.9f },
            { -9f, 2.3f, 1.8f, 0.9f, 6.3f, 5.7f, 0.4f },
            { -6.6f, 2.55f, 2.35f, 1.5f, 6.1f, 5.7f, 0.1f },
            { -6.5f, 2.55f, 2.35f, 1.5f, 4.9f, 4.2f, 0.1f },
            { -3.6f, 2.7f, 2.65f, 1.75f, 4.7f, 4.2f, 0f },
            { -3.5f, 2.7f, 2.65f, 1.75f, 3.7f, 2.9f, 0f },
            { 0f, 2.75f, 2.75f, 1.8f, 3.6f, 2.9f, 0f },
            { 4.4f, 2.6f, 2.35f, 1.4f, 3.7f, 2.9f, 0f },
            { 4.5f, 2.6f, 2.35f, 1.4f, 4.6f, 3.9f, 0f },
            { 7f, 2f, 1.3f, 0.6f, 4.8f, 3.9f, 0.2f },
            { 9f, 1f, 0.45f, 0.2f, 5.1f, 4.1f, 0.7f },
            { 10f, 0.1f, 0.07f, 0.05f, 5.3f, 4.5f, 1.4f } });

    private final float[][] c;
    private final boolean baranda;
    private final float z0, largo, alto, bajo, manga;
    /** Dónde acaban el costado y la cubierta dentro de la textura (de 0 a 1), y dónde empieza a lo ancho el espejo de popa. */
    private final float v1, v2, uPopa;
    private final ResourceLocation piel;

    private Casco(String nombre, boolean baranda, float[][] cuadernas) {
        c = cuadernas;
        this.baranda = baranda;
        z0 = c[0][0];
        largo = c[c.length - 1][0] - z0;
        float a = 0, b = 9, m = 0;
        for (float[] q : c) {
            a = Math.max(a, q[4]);
            b = Math.min(b, q[6]);
            m = Math.max(m, q[1]);
        }
        alto = a;
        bajo = b;
        manga = m;
        int costado = Math.round((alto - bajo) * 16), cubierta = Math.round(manga * 32);
        float total = costado + cubierta + BARANDA;
        v1 = costado / total;
        v2 = (costado + cubierta) / total;
        uPopa = largo / (largo + 2 * manga);
        piel = ResourceLocation.fromNamespaceAndPath(VoltajeDefensa.MOD_ID, "textures/entity/barco/" + nombre + ".png");
    }

    /** La altura de la cubierta en esa z. */
    float cubierta(float z) {
        return entre(z, 5);
    }

    /** La altura de la borda en esa z. */
    float borda(float z) {
        return entre(z, 4);
    }

    /** Media manga en la borda en esa z. */
    float manga(float z) {
        return entre(z, 1);
    }

    private float entre(float z, int dato) {
        for (int i = 0; i + 1 < c.length; i++)
            if (z <= c[i + 1][0])
                return Mth.lerp(Mth.clamp((z - c[i][0]) / (c[i + 1][0] - c[i][0]), 0, 1), c[i][dato], c[i + 1][dato]);
        return c[c.length - 1][dato];
    }

    void dibujar(PoseStack ms, MultiBufferSource buffer, int luz, int golpe, int color) {
        VertexConsumer vc = buffer.getBuffer(RenderType.entityCutoutNoCull(piel));
        PoseStack.Pose p = ms.last();
        for (int i = 0; i + 1 < c.length; i++) {
            float[] a = c[i], b = c[i + 1];
            for (int lado = -1; lado <= 1; lado += 2) {
                float[][] pa = perfil(a, lado), pb = perfil(b, lado);
                // del centro de la cubierta a la borda, y por fuera hasta la quilla
                for (int k = 0; k + 1 < pa.length; k++)
                    cara(p, vc, pa[k], pb[k], pb[k + 1], pa[k + 1], a[0], b[0], k, lado, luz, golpe, color);
                if (baranda)
                    baranda(p, vc, a, b, lado, luz, golpe, color);
            }
        }
        // el espejo de popa
        float[][] d = perfil(c[0], 1);
        for (int k = 3; k + 1 < d.length; k++) {
            float[] q = d[k], r = d[k + 1];
            punto(p, vc, q[0], q[1], z0, popa(q[0]), costado(q[1]), 0, 0, -1, luz, golpe, color);
            punto(p, vc, -q[0], q[1], z0, popa(-q[0]), costado(q[1]), 0, 0, -1, luz, golpe, color);
            punto(p, vc, -r[0], r[1], z0, popa(-r[0]), costado(r[1]), 0, 0, -1, luz, golpe, color);
            punto(p, vc, r[0], r[1], z0, popa(r[0]), costado(r[1]), 0, 0, -1, luz, golpe, color);
        }
    }

    /** Las parejas (x, y) de una cuaderna: centro de la cubierta, borde de la cubierta, borda por dentro, borda por fuera, agua, abajo y quilla. */
    private static float[][] perfil(float[] q, int lado) {
        float dentro = Math.max(0, q[1] - GRUESO);
        return new float[][] { { 0, q[5] }, { dentro * lado, q[5] }, { dentro * lado, q[4] }, { q[1] * lado, q[4] }, { q[2] * lado, AGUA }, { q[3] * lado, q[6] + (AGUA - q[6]) * 0.3f }, { 0, q[6] } };
    }

    private float costado(float y) {
        return (alto - y) / (alto - bajo) * v1;
    }

    private float popa(float x) {
        return uPopa + (1 - uPopa) * (1 - x / manga) / 2;
    }

    /** Una plancha entre dos cuadernas. k: qué tira es (0, cubierta; 1, borda por dentro; 2, borda por arriba; las demás, el costado). */
    private void cara(PoseStack.Pose p, VertexConsumer vc, float[] a, float[] b, float[] e, float[] d, float za, float zb, int k, int lado, int luz, int golpe, int color) {
        Vector3f n = new Vector3f(b[0] - a[0], b[1] - a[1], zb - za).cross(new Vector3f(d[0] - a[0], d[1] - a[1], 0));
        if (n.lengthSquared() < 1e-8f)
            n = new Vector3f(b[0] - a[0], b[1] - a[1], zb - za).cross(new Vector3f(e[0] - b[0], e[1] - b[1], 0));
        if (n.lengthSquared() < 1e-8f)
            return;
        n.normalize();
        // hacia fuera: arriba en la cubierta, hacia dentro en la cara interior de la borda y hacia su lado en el costado
        if ((k == 0 || k == 2 ? n.y : k == 1 ? -n.x * lado : n.x * lado - n.y * 0.3f) < 0)
            n.negate();
        float ua = (1 - (za - z0) / largo) * uPopa, ub = (1 - (zb - z0) / largo) * uPopa;
        boolean c = k < 2;
        punto(p, vc, a[0], a[1], za, ua, c ? tabla(a) : costado(a[1]), n.x, n.y, n.z, luz, golpe, color);
        punto(p, vc, b[0], b[1], zb, ub, c ? tabla(b) : costado(b[1]), n.x, n.y, n.z, luz, golpe, color);
        punto(p, vc, e[0], e[1], zb, ub, c ? tabla(e) : costado(e[1]), n.x, n.y, n.z, luz, golpe, color);
        punto(p, vc, d[0], d[1], za, ua, c ? tabla(d) : costado(d[1]), n.x, n.y, n.z, luz, golpe, color);
    }

    private float tabla(float[] q) {
        return Mth.lerp(Mth.clamp((q[0] / manga + 1) / 2, 0.005f, 0.995f), v1, v2);
    }

    private void baranda(PoseStack.Pose p, VertexConsumer vc, float[] a, float[] b, int lado, int luz, int golpe, int color) {
        float ua = (1 - (a[0] - z0) / largo) * uPopa, ub = (1 - (b[0] - z0) / largo) * uPopa, xa = Math.max(0, a[1] - 0.07f) * lado, xb = Math.max(0, b[1] - 0.07f) * lado, h = BARANDA / 16f;
        punto(p, vc, xa, a[4] + h, a[0], ua, v2, lado, 0, 0, luz, golpe, color);
        punto(p, vc, xb, b[4] + h, b[0], ub, v2, lado, 0, 0, luz, golpe, color);
        punto(p, vc, xb, b[4], b[0], ub, 1, lado, 0, 0, luz, golpe, color);
        punto(p, vc, xa, a[4], a[0], ua, 1, lado, 0, 0, luz, golpe, color);
    }

    private static void punto(PoseStack.Pose p, VertexConsumer vc, float x, float y, float z, float u, float v, float nx, float ny, float nz, int luz, int golpe, int color) {
        vc.addVertex(p, x, y, z).setColor(color).setUv(u, v).setOverlay(golpe).setLight(luz).setNormal(p, nx, ny, nz);
    }
}
