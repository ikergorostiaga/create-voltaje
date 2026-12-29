package com.voltaje.defensa.client;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.voltaje.defensa.VoltajeDefensa;
import com.voltaje.defensa.mar.Estela;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

/** La espuma de los barcos: la estela que dejan por la popa y las dos olas que abre la proa. Va después del agua, que si no la tapa. */
@EventBusSubscriber(modid = VoltajeDefensa.MOD_ID, value = Dist.CLIENT)
public class EstelaCliente {

    @SubscribeEvent
    public static void dibujar(RenderLevelStageEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS || mc.level == null)
            return;
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        boolean hay = false;
        Vec3 cam = event.getCamera().getPosition();
        for (Entity e : mc.level.entitiesForRendering()) {
            if (!(e instanceof Estela.Barco b) || b.estela().puntos.size() < 2 || e.distanceToSqr(cam) > 200 * 200)
                continue;
            float pt = event.getPartialTick().getGameTimeDeltaPartialTick(false), claro = 0.3f + 0.7f * mc.level.getSkyDarken(pt);
            double y = Mth.lerp(pt, e.yo, e.getY()) + b.calado() + 0.03;
            PoseStack ms = event.getPoseStack();
            ms.pushPose();
            ms.translate(-cam.x, y - cam.y, -cam.z);
            Matrix4f m = ms.last().pose();
            VertexConsumer vc = buffers.getBuffer(Luz.ESPUMA);
            hay = true;
            Estela.Punto antes = null;
            for (Estela.Punto p : b.estela().puntos) {
                if (antes != null && antes.fuerza() + p.fuerza() > 0.03f) {
                    float a = e.tickCount - antes.tick() + pt, c = e.tickCount - p.tick() + pt;
                    popa(vc, m, b, antes, p, a, c, claro);
                    for (int lado = -1; lado <= 1; lado += 2)
                        proa(vc, m, b, antes, p, a, c, lado, claro);
                }
                antes = p;
            }
            ms.popPose();
        }
        if (hay)
            buffers.endBatch(Luz.ESPUMA);
    }

    /** El agua revuelta de detrás: se ensancha y se borra. */
    private static void popa(VertexConsumer vc, Matrix4f m, Estela.Barco b, Estela.Punto p, Estela.Punto q, float a, float c, float claro) {
        float na = b.mangas() * (0.75f + a * 0.012f), nc = b.mangas() * (0.75f + c * 0.012f);
        double[] pa = punto(p, 0, -b.popa()), pc = punto(q, 0, -b.popa());
        tira(vc, m, p, q, pa, pc, -na, na, -nc, nc, fuerza(p, a) * 0.85f, fuerza(q, c) * 0.85f, claro, 0, 0.5f);
    }

    /** Las dos olas en V que salen de la proa. */
    private static void proa(VertexConsumer vc, Matrix4f m, Estela.Barco b, Estela.Punto p, Estela.Punto q, float a, float c, int lado, float claro) {
        float da = 0.25f + a * 0.085f, dc = 0.25f + c * 0.085f, wa = 0.45f + a * 0.018f, wc = 0.45f + c * 0.018f;
        double[] pa = punto(p, 0, b.proa()), pc = punto(q, 0, b.proa());
        tira(vc, m, p, q, pa, pc, lado * da, lado * (da + wa), lado * dc, lado * (dc + wc), fuerza(p, a) * 0.7f, fuerza(q, c) * 0.7f, claro, 0.5f, 1);
    }

    private static float fuerza(Estela.Punto p, float edad) {
        return p.fuerza() * Mth.clamp(1 - edad / Estela.DURA, 0, 1) * Mth.clamp(edad / 3, 0.4f, 1);
    }

    private static double[] punto(Estela.Punto p, double x, double z) {
        double s = Mth.sin(p.rumbo()), c = Mth.cos(p.rumbo());
        return new double[] { p.x() + x * c - z * s, p.z() + x * s + z * c, c, s };
    }

    private static void tira(VertexConsumer vc, Matrix4f m, Estela.Punto p, Estela.Punto q, double[] a, double[] c, float a0, float a1, float c0, float c1, float fa, float fc, float claro, float u0, float u1) {
        // el dibujo se queda pegado al agua: va con el tick en que se hizo cada punto
        float va = p.tick() / 32f, vc2 = q.tick() / 32f, base = (float) Math.floor(vc2);
        va -= base;
        vc2 -= base;
        vertice(vc, m, a, a0, u0, va, fa, claro);
        vertice(vc, m, a, a1, u1, va, fa, claro);
        vertice(vc, m, c, c1, u1, vc2, fc, claro);
        vertice(vc, m, c, c0, u0, vc2, fc, claro);
    }

    private static void vertice(VertexConsumer vc, Matrix4f m, double[] p, float lado, float u, float v, float alfa, float claro) {
        vc.addVertex(m, (float) (p[0] + p[2] * lado), 0, (float) (p[1] + p[3] * lado)).setUv(u, v).setColor(claro, claro, claro, Mth.clamp(alfa, 0, 1));
    }
}
