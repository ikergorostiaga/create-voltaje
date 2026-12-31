package com.voltaje.feria.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;
import com.voltaje.feria.AparatoBlock;
import com.voltaje.feria.choque.ChoqueBlockEntity;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.Mth;

/** La cabina de los coches de choque: el marcador con el tiempo que queda, y las luces que corren alrededor. */
public class ChoqueRenderer extends SafeBlockEntityRenderer<ChoqueBlockEntity> {

    public ChoqueRenderer(BlockEntityRendererProvider.Context c) {
    }

    @Override
    protected void renderSafe(ChoqueBlockEntity be, float pt, PoseStack ms, MultiBufferSource b, int luz, int tapa) {
        ms.pushPose();
        ms.translate(0.5, 0, 0.5);
        ms.mulPose(Axis.YP.rotationDegrees(-be.getBlockState().getValue(AparatoBlock.FRENTE).toYRot()));
        int q = be.queda() / 20;
        String s = be.queda() > 0 || be.isVirtual() && be.enMarcha() ? q / 60 + ":" + String.format("%02d", q % 60) : be.losetas() < ChoqueBlockEntity.MINIMO && !be.isVirtual() ? "SIN PISTA" : "LISTO";
        ms.pushPose();
        ms.translate(0, 13.4 / 16, 6.35 / 16);
        ms.mulPose(Axis.XP.rotationDegrees(-22.5f));
        Letrero.poner(ms, b, s, 0.022f, 0.62f, be.queda() > 0 && q < 6 ? 0xFFFF6A5A : 0xFFFFE27A);
        ms.popPose();
        // las bombillas del techo corren cuando hay ronda
        var vc = b.getBuffer(Luz.BOMBILLA);
        float t = be.ticks + pt;
        for (int i = 0; i < 12; i++) {
            double l = (i % 3 - 1) * 0.3;
            float k = be.enMarcha() ? 0.25f + 0.75f * Mth.square(Mth.sin(t * 0.25f - i * 0.52f)) : 0.35f;
            ms.pushPose();
            ms.mulPose(Axis.YP.rotationDegrees(90 * (i / 3)));
            ms.translate(l, 17.4 / 16, 7.3 / 16);
            Luz.cruz(vc, ms.last().pose(), 0.09f, i % 2 == 0 ? 1 : 0.4f, 0.5f, i % 2 == 0 ? 0.5f : 1, k);
            ms.popPose();
        }
        ms.popPose();
    }
}
