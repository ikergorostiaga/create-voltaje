package com.voltaje.planeta.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.voltaje.planeta.VoltajePlaneta;
import com.voltaje.planeta.desastre.OlaEntity;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** La cresta del tsunami: una pared de agua que se riza por arriba, con la espuma en el filo y al pie. */
public class OlaRenderer extends EntityRenderer<OlaEntity> {

    private static final ResourceLocation AGUA = VoltajePlaneta.rl("textures/entity/ola.png"), ESPUMA = VoltajePlaneta.rl("textures/entity/ola_espuma.png");
    /** El perfil, de atrás hacia delante: cuánto avanza (en bloques por cada diez de alto) y a qué altura va. */
    private static final float[][] PERFIL = { { -13, 0.80f }, { -8, 0.97f }, { -4, 1.12f }, { -1, 1.24f }, { 2, 1.26f }, { 4.4f, 1.14f }, { 5.4f, 0.94f }, { 4.2f, 0.90f }, { 2.4f, 0.74f }, { 1.6f, 0.50f }, { 2.4f, 0.24f },
            { 5, -0.06f } };

    public OlaRenderer(EntityRendererProvider.Context c) {
        super(c);
    }

    @Override
    public void render(OlaEntity e, float yaw, float pt, PoseStack ms, MultiBufferSource b, int luz) {
        float alto = e.alto(pt), t = e.tickCount + pt, medio = e.ancho() / 2f;
        if (alto < 0.2f)
            return;
        int l = LevelRenderer.getLightColor(e.level(), BlockPos.containing(e.getX(), e.getY() + alto + 3, e.getZ())), n = Math.max(12, e.ancho() / 3);
        ms.pushPose();
        ms.mulPose(Axis.YP.rotationDegrees(-e.getYRot()));
        PoseStack.Pose p = ms.last();
        VertexConsumer v = b.getBuffer(RenderType.entityTranslucent(AGUA));
        for (int i = 0; i < n; i++)
            for (int j = 0; j < PERFIL.length - 1; j++)
                for (int k = 0; k < 4; k++) {
                    int q = j + (k == 1 || k == 2 ? 1 : 0);
                    float u = -medio + e.ancho() * (i + (k > 1 ? 1 : 0)) / (float) n, claro = 0.62f + 0.38f * Mth.clamp(PERFIL[q][1], 0, 1);
                    punto(v, p, u, PERFIL[q][0], PERFIL[q][1], alto, medio, t, 0.42f * claro, 0.70f * claro, 0.92f * claro, q == 0 ? 0 : 0.93f, u / 8, q * 0.35f - t * 0.045f, l);
                }
        // la espuma: en el filo que se riza, por la cara, y al pie
        v = b.getBuffer(RenderType.entityTranslucent(ESPUMA));
        for (int[] f : new int[][] { { 3, 4 }, { 4, 5 }, { 5, 6 }, { 6, 7 }, { 10, 11 } })
            for (int i = 0; i < n; i++)
                for (int k = 0; k < 4; k++) {
                    int q = k == 1 || k == 2 ? f[1] : f[0];
                    float u = -medio + e.ancho() * (i + (k > 1 ? 1 : 0)) / (float) n, mas = f[0] == 10 ? 1.25f : 1;
                    punto(v, p, u, PERFIL[q][0] * mas + 0.15f, PERFIL[q][1] + 0.02f, alto, medio, t, 1, 1, 1, f[0] == 3 && q == 3 ? 0.25f : 0.95f, u / 8 + f[0] * 0.3f, q * 0.33f - t * 0.03f, l);
                }
        ms.popPose();
    }

    private static void punto(VertexConsumer v, PoseStack.Pose p, float u, float z, float y, float alto, float medio, float t, float r, float g, float b, float a, float tu, float tv, int luz) {
        float punta = (float) OlaEntity.altura(u / medio), h = alto * punta * (1 + 0.05f * Mth.sin(u * 0.31f + t * 0.13f));
        float adelante = Mth.sin(u * 0.17f + t * 0.06f) * 1.1f + Mth.sin(u * 0.41f - t * 0.09f) * 0.5f - (1 - punta) * 5;
        v.addVertex(p, u, y * h - 0.1f, z * Math.max(0.35f, h / 10) + adelante + 1).setColor(r, g, b, a * Mth.clamp(punta * 3, 0, 1)).setUv(tu, tv).setOverlay(OverlayTexture.NO_OVERLAY).setLight(luz)
                .setNormal(p, 0, 1, 0);
    }

    @Override
    public ResourceLocation getTextureLocation(OlaEntity e) {
        return AGUA;
    }
}
