package com.voltaje.defensa.client;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.phys.Vec3;

/** Trocitos de dibujo que comparten los renderizadores: modelos sueltos, rayos y fogonazos. */
final class Dibujo {

    private Dibujo() {
    }

    /** Un modelo suelto, con el origen en la esquina del bloque. */
    static void modelo(PartialModel modelo, PoseStack ms, MultiBufferSource buffer, int light) {
        Minecraft.getInstance().getBlockRenderer().getModelRenderer().renderModel(ms.last(), buffer.getBuffer(RenderType.cutout()),
                null, modelo.get(), 1f, 1f, 1f, light, OverlayTexture.NO_OVERLAY);
    }

    /** Lo mismo, con las caras que se pueden teñir de ese color. */
    static void tenido(PartialModel modelo, PoseStack ms, MultiBufferSource buffer, int light, float r, float g, float b) {
        Minecraft.getInstance().getBlockRenderer().getModelRenderer().renderModel(ms.last(), buffer.getBuffer(RenderType.cutout()),
                null, modelo.get(), r, g, b, light, OverlayTexture.NO_OVERLAY);
    }

    /** Lo mismo para los cristales: se ve lo que hay detrás. */
    static void cristal(PartialModel modelo, PoseStack ms, MultiBufferSource buffer, int light) {
        Minecraft.getInstance().getBlockRenderer().getModelRenderer().renderModel(ms.last(), buffer.getBuffer(Luz.CRISTAL),
                null, modelo.get(), 1f, 1f, 1f, light, OverlayTexture.NO_OVERLAY);
    }

    /** Un prisma de sección cuadrada de a a b, visible por los dos lados (usa RenderType.lightning()). */
    static void rayo(VertexConsumer vc, Matrix4f m, Vec3 a, Vec3 b, float ancho, float r, float g, float bl, float al) {
        Vec3 d = b.subtract(a);
        if (d.lengthSqr() < 1e-6)
            return;
        d = d.normalize();
        Vec3 ref = Math.abs(d.y) > 0.9 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0);
        Vec3 u = d.cross(ref).normalize().scale(ancho);
        Vec3 v = d.cross(u).normalize().scale(ancho);
        Vec3[] esq = { u.add(v), u.subtract(v), u.scale(-1).subtract(v), v.subtract(u) };
        for (int i = 0; i < 4; i++) {
            Vec3 p = esq[i], q = esq[(i + 1) % 4];
            punto(vc, m, a.add(p), r, g, bl, al);
            punto(vc, m, b.add(p), r, g, bl, al);
            punto(vc, m, b.add(q), r, g, bl, al);
            punto(vc, m, a.add(q), r, g, bl, al);
            punto(vc, m, a.add(q), r, g, bl, al);
            punto(vc, m, b.add(q), r, g, bl, al);
            punto(vc, m, b.add(p), r, g, bl, al);
            punto(vc, m, a.add(p), r, g, bl, al);
        }
    }

    /** Un anillo de luz, mirando hacia {@code dir}. */
    static void anillo(VertexConsumer vc, Matrix4f m, Vec3 c, Vec3 dir, double radio, float ancho, float r, float g, float bl, float al) {
        Vec3 d = dir.normalize();
        Vec3 u = d.cross(Math.abs(d.y) > 0.9 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0)).normalize();
        Vec3 v = d.cross(u).normalize();
        int n = 20;
        Vec3 antes = null;
        for (int i = 0; i <= n; i++) {
            double a = 2 * Math.PI * i / n;
            Vec3 p = c.add(u.scale(Math.cos(a) * radio)).add(v.scale(Math.sin(a) * radio));
            if (antes != null)
                rayo(vc, m, antes, p, ancho, r, g, bl, al);
            antes = p;
        }
    }

    /** Una caja de luz, por fuera y por dentro (usa RenderType.lightning()). */
    static void caja(VertexConsumer vc, Matrix4f m, double x0, double y0, double z0, double x1, double y1, double z1, float r, float g, float bl, float al) {
        double[][] caras = {
                { x0, y0, z0, x1, y0, z0, x1, y1, z0, x0, y1, z0 }, { x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1 },
                { x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0 }, { x1, y0, z0, x1, y0, z1, x1, y1, z1, x1, y1, z0 },
                { x0, y1, z0, x1, y1, z0, x1, y1, z1, x0, y1, z1 }, { x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1 } };
        for (double[] c : caras) {
            for (int i = 0; i < 4; i++)
                punto(vc, m, new Vec3(c[i * 3], c[i * 3 + 1], c[i * 3 + 2]), r, g, bl, al);
            for (int i = 3; i >= 0; i--)
                punto(vc, m, new Vec3(c[i * 3], c[i * 3 + 1], c[i * 3 + 2]), r, g, bl, al);
        }
    }

    /** Una burbuja transparente (usa RenderType.lightning()). */
    static void esfera(VertexConsumer vc, Matrix4f m, Vec3 c, double radio, float r, float g, float bl, float al) {
        int nv = 8, nh = 16;
        for (int i = 0; i < nv; i++) {
            double a0 = Math.PI * i / nv - Math.PI / 2, a1 = Math.PI * (i + 1) / nv - Math.PI / 2;
            for (int j = 0; j < nh; j++) {
                double b0 = 2 * Math.PI * j / nh, b1 = 2 * Math.PI * (j + 1) / nh;
                Vec3[] q = { bola(c, radio, a0, b0), bola(c, radio, a0, b1), bola(c, radio, a1, b1), bola(c, radio, a1, b0) };
                // a cuadros: unas caras brillan un poco más que otras
                float f = (i + j) % 2 == 0 ? al : al * 0.6f;
                for (int k = 0; k < 4; k++)
                    punto(vc, m, q[k], r, g, bl, f);
                for (int k = 3; k >= 0; k--)
                    punto(vc, m, q[k], r, g, bl, f);
            }
        }
    }

    private static Vec3 bola(Vec3 c, double r, double a, double b) {
        return c.add(Math.cos(a) * Math.cos(b) * r, Math.sin(a) * r, Math.cos(a) * Math.sin(b) * r);
    }

    private static void punto(VertexConsumer vc, Matrix4f m, Vec3 p, float r, float g, float b, float a) {
        vc.addVertex(m, (float) p.x, (float) p.y, (float) p.z).setColor(r, g, b, a);
    }
}
