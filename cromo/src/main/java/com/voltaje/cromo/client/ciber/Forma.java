package com.voltaje.cromo.client.ciber;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.voltaje.cromo.client.LuzCromo;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.phys.AABB;

/** Con lo que se dibuja todo lo de la red: cajas negras con las aristas de luz. */
final class Forma {

    final PoseStack ms;
    private final MultiBufferSource buffers;
    /** El color de las aristas, lo oscuro del relleno, y si acaba de recibir un golpe. */
    float r, g, b, golpe;

    Forma(PoseStack ms, MultiBufferSource buffers, int color, float golpe) {
        this.ms = ms;
        this.buffers = buffers;
        this.golpe = golpe;
        color(color);
    }

    Forma color(int c) {
        r = (c >> 16 & 255) / 255f;
        g = (c >> 8 & 255) / 255f;
        b = (c & 255) / 255f;
        return this;
    }

    Matrix4f m() {
        return ms.last().pose();
    }

    VertexConsumer haz() {
        return buffers.getBuffer(LuzCromo.HAZ);
    }

    VertexConsumer brillo() {
        return buffers.getBuffer(LuzCromo.BRILLO);
    }

    /** Una caja centrada en ese punto. */
    static AABB en(double x, double y, double z, double ancho, double alto, double fondo) {
        return new AABB(x - ancho / 2, y - alto / 2, z - fondo / 2, x + ancho / 2, y + alto / 2, z + fondo / 2);
    }

    /** El relleno: cada cara con su sombra, para que se vea el bulto. */
    void lleno(AABB c, float cr, float cg, float cb) {
        VertexConsumer vc = buffers.getBuffer(LuzCromo.SOLIDO);
        Matrix4f m = m();
        float x0 = (float) c.minX, y0 = (float) c.minY, z0 = (float) c.minZ, x1 = (float) c.maxX, y1 = (float) c.maxY, z1 = (float) c.maxZ;
        float[][] v = { { x0, y0, z0, x0, y1, z0, x1, y1, z0, x1, y0, z0 }, { x1, y0, z1, x1, y1, z1, x0, y1, z1, x0, y0, z1 }, { x0, y0, z1, x0, y1, z1, x0, y1, z0, x0, y0, z0 },
                { x1, y0, z0, x1, y1, z0, x1, y1, z1, x1, y0, z1 }, { x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0 }, { x0, y0, z1, x0, y0, z0, x1, y0, z0, x1, y0, z1 } };
        float[] luz = { 0.8f, 0.8f, 0.6f, 0.6f, 1, 0.45f };
        for (int i = 0; i < 6; i++)
            for (int k = 0; k < 4; k++)
                vc.addVertex(m, v[i][k * 3], v[i][k * 3 + 1], v[i][k * 3 + 2]).setColor(Math.min(1, cr * luz[i] + golpe * 0.7f), Math.min(1, cg * luz[i] + golpe * 0.1f), Math.min(1, cb * luz[i] + golpe * 0.1f), 1);
    }

    /** La caja de siempre: casi negra, teñida del color de sus aristas. */
    void cubo(AABB c, float grosor) {
        lleno(c, 0.03f + r * 0.09f, 0.03f + g * 0.09f, 0.04f + b * 0.09f);
        aristas(c, grosor, 0.95f);
    }

    /** Las aristas, macizas por dentro y con un poco de resplandor por fuera. */
    void aristas(AABB c, float t, float fuerza) {
        double[] x = { c.minX, c.maxX }, y = { c.minY, c.maxY }, z = { c.minZ, c.maxZ };
        for (int pasada = 0; pasada < 2; pasada++) {
            float w = pasada == 0 ? t : t * 2.4f;
            for (int i = 0; i < 2; i++)
                for (int j = 0; j < 2; j++) {
                    linea(new AABB(x[0] - w, y[i] - w, z[j] - w, x[1] + w, y[i] + w, z[j] + w), pasada, fuerza);
                    linea(new AABB(x[i] - w, y[0] - w, z[j] - w, x[i] + w, y[1] + w, z[j] + w), pasada, fuerza);
                    linea(new AABB(x[i] - w, y[j] - w, z[0] - w, x[i] + w, y[j] + w, z[1] + w), pasada, fuerza);
                }
        }
    }

    private void linea(AABB c, int pasada, float fuerza) {
        if (pasada == 0)
            luz(c, fuerza);
        else
            LuzCromo.caja(haz(), m(), c, r, g, b, 0.16f * fuerza);
    }

    /** Un bloque que es todo luz, con el centro más claro. */
    void luz(AABB c, float fuerza) {
        VertexConsumer vc = buffers.getBuffer(LuzCromo.SOLIDO);
        float k = 0.25f * fuerza;
        float cr = Math.min(1, r * fuerza + k), cg = Math.min(1, g * fuerza + k), cb = Math.min(1, b * fuerza + k);
        solida(vc, m(), c, cr, cg, cb);
    }

    private static void solida(VertexConsumer vc, Matrix4f m, AABB c, float r, float g, float b) {
        float x0 = (float) c.minX, y0 = (float) c.minY, z0 = (float) c.minZ, x1 = (float) c.maxX, y1 = (float) c.maxY, z1 = (float) c.maxZ;
        float[][] v = { { x0, y0, z0, x0, y1, z0, x1, y1, z0, x1, y0, z0 }, { x1, y0, z1, x1, y1, z1, x0, y1, z1, x0, y0, z1 }, { x0, y0, z1, x0, y1, z1, x0, y1, z0, x0, y0, z0 },
                { x1, y0, z0, x1, y1, z0, x1, y1, z1, x1, y0, z1 }, { x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0 }, { x0, y0, z1, x0, y0, z0, x1, y0, z0, x1, y0, z1 } };
        for (float[] f : v)
            for (int k = 0; k < 4; k++)
                vc.addVertex(m, f[k * 3], f[k * 3 + 1], f[k * 3 + 2]).setColor(r, g, b, 1);
    }

    void resplandor(float t, float fuerza) {
        LuzCromo.cruz(brillo(), m(), t, r, g, b, fuerza);
    }

    /** Un cuadro de luz sin relleno, de lado l: con dos o tres girando se hace una jaula. */
    void aro(float l, float grosor, float fuerza) {
        double h = l / 2;
        for (int s = -1; s <= 1; s += 2) {
            luz(new AABB(-h - grosor, s * h - grosor, -grosor, h + grosor, s * h + grosor, grosor), fuerza);
            luz(new AABB(s * h - grosor, -h - grosor, -grosor, s * h + grosor, h + grosor, grosor), fuerza);
            LuzCromo.caja(haz(), m(), new AABB(-h - grosor * 2.5, s * h - grosor * 2.5, -grosor * 2.5, h + grosor * 2.5, s * h + grosor * 2.5, grosor * 2.5), r, g, b, 0.16f * fuerza);
            LuzCromo.caja(haz(), m(), new AABB(s * h - grosor * 2.5, -h - grosor * 2.5, -grosor * 2.5, s * h + grosor * 2.5, h + grosor * 2.5, grosor * 2.5), r, g, b, 0.16f * fuerza);
        }
    }
}
