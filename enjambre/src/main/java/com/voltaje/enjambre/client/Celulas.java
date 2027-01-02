package com.voltaje.enjambre.client;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.voltaje.enjambre.VoltajeEnjambre;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Las piezas de las que está hecho todo: esquirlas y cubos diminutos de metal, con una textura que tiene ocho fichas por fila (debajo, las telas de {@link Anatomia}). */
public final class Celulas {

    public static final ResourceLocation TEXTURA = VoltajeEnjambre.rl("textures/entity/celulas.png");
    /** Las filas de la textura: metal oscuro, metal claro (para teñirlo) y luz. */
    public static final int METAL = 0, CLARO = 8, LUZ = 16;
    /** El borde de cada cara, con su normal: cuatro esquinas en ejes (x, y, z). */
    private static final float[][] CARAS = { { 0, 0, -1, 1, 0, 0, 0, 1, 0 }, { 0, 0, 1, -1, 0, 0, 0, 1, 0 }, { -1, 0, 0, 0, 0, -1, 0, 1, 0 }, { 1, 0, 0, 0, 0, 1, 0, 1, 0 }, { 0, -1, 0, 1, 0, 0, 0, 0, -1 }, { 0, 1, 0, 1, 0, 0, 0, 0, 1 } };

    private Celulas() {
    }

    public static RenderType tipo() {
        return RenderType.entityCutoutNoCull(TEXTURA);
    }

    /** Un número entre 0 y 1 que siempre sale igual para lo mismo. */
    public static float azar(int n, int cual) {
        return Mth.frac(Mth.sin(n * 12.9898f + cual * 78.233f + 0.5f) * 43758.547f + 1);
    }

    public static void cubo(VertexConsumer vc, PoseStack.Pose p, float x, float y, float z, float lado, int ficha, int color, int luz) {
        caja(vc, p, x, y, z, lado / 2, lado / 2, lado / 2, 0, 0, ficha, color, luz, OverlayTexture.NO_OVERLAY);
    }

    /** Una caja con su centro, la mitad de cada lado y dos giros (sobre la vertical y luego cabeceando). */
    public static void caja(VertexConsumer vc, PoseStack.Pose p, float x, float y, float z, float hx, float hy, float hz, float gira, float cabecea, int ficha, int color, int luz, int tinte) {
        Matrix4f m = p.pose();
        boolean recta = gira == 0 && cabecea == 0;
        float cg = 1, sg = 0, cc = 1, sc = 0;
        if (!recta) {
            cg = Mth.cos(gira);
            sg = Mth.sin(gira);
            cc = Mth.cos(cabecea);
            sc = Mth.sin(cabecea);
        }
        float u0 = (ficha & 7) / 8f + 0.002f, v0 = (ficha >> 3) / 16f + 0.001f, t = 0.121f;
        for (float[] c : CARAS) {
            float nx = c[0], ny = c[1], nz = c[2];
            if (!recta) {
                float y1 = ny * cc - nz * sc, z1 = ny * sc + nz * cc, x1 = nx;
                nx = x1 * cg + z1 * sg;
                nz = -x1 * sg + z1 * cg;
                ny = y1;
            }
            for (int k = 0; k < 4; k++) {
                float a = k == 0 || k == 3 ? -1 : 1, b = k < 2 ? -1 : 1;
                float px = (c[0] + c[3] * a + c[6] * b) * hx, py = (c[1] + c[4] * a + c[7] * b) * hy, pz = (c[2] + c[5] * a + c[8] * b) * hz;
                if (!recta) {
                    float y1 = py * cc - pz * sc, z1 = py * sc + pz * cc, x1 = px;
                    px = x1 * cg + z1 * sg;
                    pz = -x1 * sg + z1 * cg;
                    py = y1;
                }
                vc.addVertex(m, x + px, y + py, z + pz).setColor(color).setUv(u0 + (a + 1) / 2 * t, v0 + (1 - b) / 4 * t).setOverlay(tinte).setLight(luz).setNormal(p, nx, ny, nz);
            }
        }
    }

    /** La nanite: una esquirla alargada, más gorda por delante, que mira hacia +z antes de girar. Ocho caras: x, y, z de la punta y los cuatro lados. */
    private static final float[][] LADOS = { { 0.5f, 0 }, { 0, 0.3f }, { -0.5f, 0 }, { 0, -0.3f } };

    public static void nanite(VertexConsumer vc, PoseStack.Pose p, float x, float y, float z, float lado, float gira, float cabecea, boolean luce, int color, int luz) {
        if (lado <= 0.01f)
            return;
        float cg = Mth.cos(gira), sg = Mth.sin(gira), cc = Mth.cos(cabecea), sc = Mth.sin(cabecea);
        float u = luce ? 0.5f : 0.78f, v = luce ? 0.9375f : 0.66f;
        int l = luce ? LightTexture.FULL_BRIGHT : luz;
        if (luce)
            color = entre(color, 0xFFFFFF, 0.25f);
        for (int punta = 0; punta < 2; punta++) {
            float pz = punta == 0 ? 0.62f : -1.05f;
            for (int i = 0; i < 4; i++) {
                float[] a = LADOS[i], b = LADOS[(i + 1) % 4];
                float nx = (a[0] + b[0]) * 0.6f, ny = (a[1] + b[1]) * 1.67f, nz = punta == 0 ? 0.3f : -0.18f, n = Mth.sqrt(nx * nx + ny * ny + nz * nz);
                nx /= n;
                ny /= n;
                nz /= n;
                float y1 = ny * cc - nz * sc, z1 = ny * sc + nz * cc, mx = nx * cg + z1 * sg, mz = -nx * sg + z1 * cg;
                for (int k = 0; k < 4; k++) {
                    float qx = k == 0 ? a[0] : k == 1 ? b[0] : 0, qy = k == 0 ? a[1] : k == 1 ? b[1] : 0, qz = k < 2 ? 0 : pz;
                    float yy = qy * cc - qz * sc, zz = qy * sc + qz * cc;
                    vc.addVertex(p.pose(), x + (qx * cg + zz * sg) * lado, y + yy * lado, z + (-qx * sg + zz * cg) * lado).setColor(color).setUv(u + (k == 0 ? 0 : 0.06f), v + (k < 2 ? 0 : 0.03f)).setOverlay(OverlayTexture.NO_OVERLAY).setLight(l).setNormal(p, mx, y1, mz);
                }
            }
        }
    }

    /** Una nanite que va volando en esa dirección, con la punta gorda por delante. */
    public static void vuela(VertexConsumer vc, PoseStack.Pose p, float x, float y, float z, float dx, float dy, float dz, float lado, boolean luce, int color, int luz) {
        float l = Mth.sqrt(dx * dx + dy * dy + dz * dz);
        nanite(vc, p, x, y, z, lado, (float) Mth.atan2(dx, dz), l < 1e-5f ? 0 : -(float) Math.asin(Mth.clamp(dy / l, -1, 1)), luce, color, luz);
    }

    /** Una caja alargada de un punto a otro. */
    public static void palo(VertexConsumer vc, PoseStack.Pose p, float ax, float ay, float az, float bx, float by, float bz, float gordo, float plano, int ficha, int color, int luz, int tinte) {
        float dx = bx - ax, dy = by - ay, dz = bz - az, l = Mth.sqrt(dx * dx + dy * dy + dz * dz);
        if (l < 1e-4f)
            return;
        caja(vc, p, (ax + bx) / 2, (ay + by) / 2, (az + bz) / 2, gordo / 2, plano / 2, l / 2, (float) Mth.atan2(dx, dz), -(float) Math.asin(Mth.clamp(dy / l, -1, 1)), ficha, color, luz, tinte);
    }

    /** Cuánto hay que afinar una pieza que pasa pegada a la cámara, para que no tape la vista. */
    public static float fina(PoseStack.Pose p, float x, float y, float z) {
        return Mth.clamp((p.pose().transformPosition(x, y, z, new org.joml.Vector3f()).length() - 0.2f) * 0.42f, 0, 1);
    }

    /** Un color más oscuro o más claro. */
    public static int mezcla(int c, float k) {
        k = Mth.clamp(k, 0, 1);
        return 0xFF000000 | (int) ((c >> 16 & 255) * k) << 16 | (int) ((c >> 8 & 255) * k) << 8 | (int) ((c & 255) * k);
    }

    public static int entre(int a, int b, float k) {
        k = Mth.clamp(k, 0, 1);
        int r = (int) Mth.lerp(k, a >> 16 & 255, b >> 16 & 255), g = (int) Mth.lerp(k, a >> 8 & 255, b >> 8 & 255), z = (int) Mth.lerp(k, a & 255, b & 255);
        return 0xFF000000 | r << 16 | g << 8 | z;
    }
}
