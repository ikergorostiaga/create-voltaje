package com.voltaje.enjambre.client;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.voltaje.enjambre.VoltajeEnjambre;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Las piezas de las que está hecho todo: cubos diminutos de metal, con una textura que tiene ocho fichas por fila. */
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
        float u0 = (ficha & 7) / 8f + 0.002f, v0 = (ficha >> 3) / 8f + 0.002f, t = 0.121f;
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
                vc.addVertex(m, x + px, y + py, z + pz).setColor(color).setUv(u0 + (a + 1) / 2 * t, v0 + (1 - b) / 2 * t).setOverlay(tinte).setLight(luz).setNormal(p, nx, ny, nz);
            }
        }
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
