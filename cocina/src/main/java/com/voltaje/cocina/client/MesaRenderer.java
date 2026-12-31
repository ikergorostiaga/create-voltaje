package com.voltaje.cocina.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;
import com.voltaje.cocina.sala.MesaBlockEntity;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

/** Lo que hay encima de la mesa: los platos de cada uno y el cartelito con el número. */
public class MesaRenderer extends SafeBlockEntityRenderer<MesaBlockEntity> {

    public MesaRenderer(BlockEntityRendererProvider.Context c) {
    }

    @Override
    protected void renderSafe(MesaBlockEntity be, float pt, PoseStack ms, MultiBufferSource b, int luz, int tapa) {
        if (be.getLevel() == null)
            return;
        int l = be.isVirtual() ? LightTexture.FULL_BRIGHT : LevelRenderer.getLightColor(be.getLevel(), be.getBlockPos().above());
        ms.pushPose();
        ms.translate(0.5, 15.1 / 16, 0.5);
        for (int i = 0; i < 4; i++) {
            if (be.platos[i].isEmpty())
                continue;
            ms.pushPose();
            // los lados van como los cuenta el juego: 0 es el sur (+z)
            ms.mulPose(Axis.YP.rotationDegrees(-90 * i));
            ms.translate(0, 0, 0.29);
            CocinaPartials.plato(be.platos[i], ms, b, l, 0.42f);
            ms.popPose();
        }
        if (be.numero > 0) {
            CocinaPartials.poner(CocinaPartials.MESA_NUMERO, ms, b, l);
            for (int i = 0; i < 4; i++) {
                ms.pushPose();
                ms.mulPose(Axis.YP.rotationDegrees(90 * i));
                ms.translate(0, 0.17, 1.55 / 16);
                Letrero.poner(ms, b, String.valueOf(be.numero), 0.016f, 0.16f, 0xFF3A2410, l);
                ms.popPose();
            }
        }
        ms.popPose();
    }
}
