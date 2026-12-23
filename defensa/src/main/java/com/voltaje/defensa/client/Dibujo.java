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

    private static void punto(VertexConsumer vc, Matrix4f m, Vec3 p, float r, float g, float b, float a) {
        vc.addVertex(m, (float) p.x, (float) p.y, (float) p.z).setColor(r, g, b, a);
    }
}
