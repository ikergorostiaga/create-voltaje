package com.voltaje.defensa.client;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.voltaje.defensa.granada.PozoGravedadEntity;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** El agujero negro: una bola negra con un disco de luz que gira a su alrededor y anillos que caen hacia dentro. */
public class PozoGravedadRenderer extends EntityRenderer<PozoGravedadEntity> {

    public PozoGravedadRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(PozoGravedadEntity e, float yaw, float pt, PoseStack ms, MultiBufferSource buffer, int luz) {
        float t = e.tickCount + pt, dura = PozoGravedadEntity.DURA;
        // nace de golpe, y al final se encoge antes de estallar
        float k = Mth.clamp(t / 6, 0, 1) * Mth.clamp((dura - t) / 6, 0.05f, 1) * (1 + 0.05f * Mth.sin(t * 0.9f));
        ms.pushPose();
        ms.translate(0, 0.5, 0);

        // el resplandor de detrás y los anillos que lo rodean, de cara a quien mira
        ms.pushPose();
        ms.mulPose(entityRenderDispatcher.cameraOrientation());
        Matrix4f m = ms.last().pose();
        plano(buffer.getBuffer(Luz.BRILLO), m, 2.6f * k, 0.45f, 0.15f, 0.9f, 0.9f);
        for (int i = 0; i < 3; i++) {
            float f = 1 - (t / 18 + i / 3f) % 1;
            plano(buffer.getBuffer(Luz.ONDA), m, (0.8f + 3.6f * f) * k, 0.7f, 0.4f, 1f, 0.8f * (1 - f));
        }
        ms.popPose();

        // el disco, inclinado
        ms.pushPose();
        ms.mulPose(Axis.ZP.rotationDegrees(18));
        ms.mulPose(Axis.XP.rotationDegrees(78));
        ms.mulPose(Axis.ZP.rotationDegrees(t * 14));
        m = ms.last().pose();
        plano(buffer.getBuffer(Luz.DIANA), m, 2.1f * k, 1f, 0.6f, 0.95f, 1f);
        ms.mulPose(Axis.ZP.rotationDegrees(-t * 31));
        plano(buffer.getBuffer(Luz.DIANA), ms.last().pose(), 1.5f * k, 0.75f, 0.45f, 1f, 1f);
        ms.popPose();

        // la bola negra
        bola(buffer.getBuffer(RenderType.debugQuads()), ms.last().pose(), 0.55f * k);
        ms.popPose();
        super.render(e, yaw, pt, ms, buffer, luz);
    }

    private static void plano(VertexConsumer vc, Matrix4f m, float t, float r, float g, float b, float a) {
        vc.addVertex(m, -t, -t, 0).setUv(0, 0).setColor(r * a, g * a, b * a, 1f);
        vc.addVertex(m, -t, t, 0).setUv(0, 1).setColor(r * a, g * a, b * a, 1f);
        vc.addVertex(m, t, t, 0).setUv(1, 1).setColor(r * a, g * a, b * a, 1f);
        vc.addVertex(m, t, -t, 0).setUv(1, 0).setColor(r * a, g * a, b * a, 1f);
    }

    private static void bola(VertexConsumer vc, Matrix4f m, float r) {
        int nv = 10, nh = 18;
        for (int i = 0; i < nv; i++)
            for (int j = 0; j < nh; j++)
                for (int[] c : new int[][] { { 0, 0 }, { 1, 0 }, { 1, 1 }, { 0, 1 } }) {
                    float a = Mth.PI * (i + c[0]) / nv - Mth.HALF_PI, b = Mth.TWO_PI * (j + c[1]) / nh;
                    vc.addVertex(m, Mth.cos(a) * Mth.cos(b) * r, Mth.sin(a) * r, Mth.cos(a) * Mth.sin(b) * r).setColor(0.015f, 0f, 0.03f, 1f);
                }
    }

    @Override
    public ResourceLocation getTextureLocation(PozoGravedadEntity e) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
