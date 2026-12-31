package com.voltaje.infeccion.client;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.voltaje.infeccion.VoltajeInfeccion;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** Una cuerda de carne entre dos puntos, que ondula: el tentáculo con el que el Paciente Cero arrastra a la gente. */
final class Cuerda {

    private static final ResourceLocation CARNE = VoltajeInfeccion.rl("textures/entity/cuerda.png");

    private Cuerda() {
    }

    static void dibujar(PoseStack ms, MultiBufferSource buffers, Vec3 a, Vec3 b, float grueso, float edad, int luz) {
        VertexConsumer vc = buffers.getBuffer(RenderType.entityCutoutNoCull(CARNE));
        PoseStack.Pose pose = ms.last();
        Vec3 d = b.subtract(a);
        double largo = d.length();
        if (largo < 0.05)
            return;
        Vec3 eje = d.scale(1 / largo), lado = eje.cross(Math.abs(eje.y) > 0.9 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0)).normalize(), alto = lado.cross(eje);
        int n = Math.max(3, (int) (largo * 2.5));
        Vec3 antes = null;
        for (int i = 0; i <= n; i++) {
            float k = i / (float) n;
            double onda = Mth.sin(k * Mth.PI) * 0.35;
            Vec3 p = a.add(d.scale(k)).add(lado.scale(Mth.sin(k * 9 - edad * 0.9f) * onda)).add(alto.scale(Mth.cos(k * 7 - edad * 0.7f) * onda));
            if (antes != null)
                tubo(vc, pose, antes, p, lado, alto, grueso * (1.15f - 0.55f * (k - 1f / n)), grueso * (1.15f - 0.55f * k), (float) ((k - 1f / n) * largo), (float) (k * largo), luz);
            antes = p;
        }
    }

    private static void tubo(VertexConsumer vc, PoseStack.Pose pose, Vec3 a, Vec3 b, Vec3 lado, Vec3 alto, float ga, float gb, float va, float vb, int luz) {
        Matrix4f m = pose.pose();
        for (int c = 0; c < 4; c++) {
            Vec3 u = c == 0 ? alto : c == 1 ? lado : c == 2 ? alto.scale(-1) : lado.scale(-1), v = c == 0 ? lado : c == 1 ? alto.scale(-1) : c == 2 ? lado.scale(-1) : alto;
            Vec3[] q = { a.add(u.scale(ga)).add(v.scale(-ga)), a.add(u.scale(ga)).add(v.scale(ga)), b.add(u.scale(gb)).add(v.scale(gb)), b.add(u.scale(gb)).add(v.scale(-gb)) };
            float[][] uv = { { 0, va }, { 1, va }, { 1, vb }, { 0, vb } };
            for (int i = 0; i < 4; i++)
                vc.addVertex(m, (float) q[i].x, (float) q[i].y, (float) q[i].z).setColor(255, 255, 255, 255).setUv(uv[i][0], uv[i][1]).setOverlay(OverlayTexture.NO_OVERLAY).setLight(luz)
                        .setNormal(pose, (float) u.x, (float) u.y, (float) u.z);
        }
    }
}
