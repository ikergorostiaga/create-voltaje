package com.voltaje.espacio.client;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.voltaje.espacio.VoltajeEspacio;
import com.voltaje.espacio.asteroides.DronMineroEntity;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/** El dron de perforación: cabecea al flotar, su ojo se enciende al apuntar, y se ven la raya con la que avisa y el disparo. */
public class DronMineroRenderer extends EntityRenderer<DronMineroEntity> {

    public DronMineroRenderer(EntityRendererProvider.Context context) {
        super(context);
        shadowRadius = 0.5f;
    }

    @Override
    public void render(DronMineroEntity e, float yaw, float pt, PoseStack ms, MultiBufferSource buffer, int luz) {
        float t = e.tickCount + pt, sube = Mth.sin(t * 0.11f) * 0.07f;
        // rojo y a sacudidas cuando le dan
        float golpe = e.hurtTime > 0 ? Mth.sin(t * 3) * 12 : 0;
        ms.pushPose();
        ms.translate(0, 0.5 + sube, 0);
        ms.pushPose();
        ms.mulPose(Axis.YP.rotationDegrees(-Mth.rotLerp(pt, e.yRotO, e.getYRot())));
        ms.mulPose(Axis.XP.rotationDegrees(Mth.lerp(pt, e.xRotO, e.getXRot())));
        ms.mulPose(Axis.ZP.rotationDegrees(Mth.sin(t * 0.07f) * 5 + golpe));
        Dibujo.poner(EspacioPartials.DRON_MINERO, ms, buffer, luz);
        ms.pushPose();
        ms.translate(0, -5.4 / 16, 3 / 16.0);
        ms.mulPose(Axis.ZP.rotationDegrees(Mth.lerp(pt, e.brocaAntes, e.broca)));
        Dibujo.poner(EspacioPartials.DRON_MINERO_BROCA, ms, buffer, luz);
        ms.popPose();
        Entity b = e.blanco();
        VertexConsumer vc = buffer.getBuffer(Luz.BRILLO);
        ms.translate(0, 0, 0.44);
        float f = b != null ? 0.5f + 0.15f * Mth.sin(t * 1.8f) : 0.22f;
        Luz.cruz(vc, ms.last().pose(), f, 1, 0.2f, 0.1f, 0.9f);
        ms.popPose();
        for (int lado = -1; lado <= 1; lado += 2) {
            // los propulsores de debajo de los brazos
            ms.pushPose();
            float rad = -Mth.rotLerp(pt, e.yRotO, e.getYRot()) * Mth.DEG_TO_RAD;
            ms.translate(Mth.cos(rad) * 0.5 * lado, -0.28, -Mth.sin(rad) * 0.5 * lado);
            Luz.llama(buffer.getBuffer(Luz.LLAMA), ms.last().pose(), 0.1f, 0.34f, t, 0.3f, 0.8f, 1, 0.8f);
            ms.popPose();
        }
        if (b != null)
            raya(ms, vc, e, b.getPosition(pt).add(0, b.getBbHeight() / 2, 0), pt, sube, 0.022f, 1, 0.12f, 0.08f, 0.55f + 0.4f * Mth.sin(t * 2.4f));
        if (e.fogonazo > 0 && e.punta != null) {
            float k = (e.fogonazo - pt) / 6;
            raya(ms, vc, e, e.punta, pt, sube, 0.22f * k, 1, 0.3f, 0.12f, 0.9f * k);
            raya(ms, vc, e, e.punta, pt, sube, 0.07f * k, 1, 0.95f, 0.85f, k);
        }
        ms.popPose();
        super.render(e, yaw, pt, ms, buffer, luz);
    }

    private static void raya(PoseStack ms, VertexConsumer vc, DronMineroEntity e, Vec3 hasta, float pt, float sube, float ancho, float r, float g, float b, float a) {
        Vec3 aqui = e.getPosition(pt).add(0, 0.5 + sube, 0), o = e.getViewVector(pt).scale(0.5), d = hasta.subtract(aqui), l = d.subtract(o);
        Vec3 x = l.cross(new Vec3(0, 1, 0)).normalize().scale(ancho), y = l.cross(x).normalize().scale(ancho);
        Matrix4f m = ms.last().pose();
        a = Math.max(0, a);
        for (Vec3 w : new Vec3[] { x, y })
            for (int k = 0; k < 4; k++) {
                float u = k < 2 ? -1 : 1;
                Vec3 p = (k == 1 || k == 2 ? d : o).add(w.scale(u));
                vc.addVertex(m, (float) p.x, (float) p.y, (float) p.z).setUv((u + 1) / 2, 0.5f).setColor(r * a, g * a, b * a, 1);
            }
    }

    @Override
    public boolean shouldRender(DronMineroEntity e, Frustum f, double x, double y, double z) {
        return e.blanco() != null || e.fogonazo > 0 ? e.shouldRender(x, y, z) : super.shouldRender(e, f, x, y, z);
    }

    @Override
    public ResourceLocation getTextureLocation(DronMineroEntity e) {
        return VoltajeEspacio.rl("textures/luz/brillo.png");
    }
}
