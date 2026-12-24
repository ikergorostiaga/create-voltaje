package com.voltaje.espacio.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.voltaje.espacio.helio.GeneradorHelioBlockEntity;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.Mth;

/** El generador de helio-3: una bola de plasma turquesa que late dentro de dos aros que giran al revés. */
public class HelioRenderer implements BlockEntityRenderer<GeneradorHelioBlockEntity> {

    public HelioRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(GeneradorHelioBlockEntity be, float pt, PoseStack ms, MultiBufferSource buffer, int luz, int overlay) {
        float f = Mth.lerp(pt, be.fuerzaAntes, be.fuerza), t = be.ticks + pt;
        ms.pushPose();
        ms.translate(0.5, 0.5, 0.5);
        for (int i = 0; i < 2; i++) {
            ms.pushPose();
            ms.mulPose(Axis.YP.rotationDegrees((i == 0 ? 5 : -7) * t * f));
            ms.mulPose(Axis.ZP.rotationDegrees(i == 0 ? 20 : -30));
            float k = i == 0 ? 1 : 0.8f;
            ms.scale(k, k, k);
            Dibujo.poner(EspacioPartials.HELIO_ARO, ms, buffer, luz);
            ms.popPose();
        }
        if (f > 0.01f) {
            float late = 1 + 0.08f * Mth.sin(t * 0.45f) + 0.05f * Mth.sin(t * 1.13f);
            VertexConsumer br = buffer.getBuffer(Luz.BRILLO);
            ms.mulPose(Axis.YP.rotationDegrees(t * 4));
            Luz.cruz(br, ms.last().pose(), 0.62f * f * late, 0.15f, 0.85f, 0.95f, 0.8f * f);
            Luz.cruz(br, ms.last().pose(), 0.34f * f * late, 0.5f, 1, 0.95f, f);
            Luz.cruz(br, ms.last().pose(), 0.16f * f, 1, 1, 1, f);
        }
        ms.popPose();
    }
}
