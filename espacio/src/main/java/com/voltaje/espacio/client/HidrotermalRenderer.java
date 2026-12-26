package com.voltaje.espacio.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.espacio.europa.GeneradorHidrotermalBlockEntity;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.Mth;

/** El generador hidrotermal: la turbina que gira dentro del tubo y el agua caliente que la mueve, por debajo. */
public class HidrotermalRenderer implements BlockEntityRenderer<GeneradorHidrotermalBlockEntity> {

    public HidrotermalRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(GeneradorHidrotermalBlockEntity be, float pt, PoseStack ms, MultiBufferSource buffer, int luz, int overlay) {
        float f = Mth.lerp(pt, be.fuerzaAntes, be.fuerza), t = be.ticks + pt;
        ms.pushPose();
        ms.translate(0.5, 0.5, 0.5);
        ms.pushPose();
        ms.mulPose(Axis.YP.rotationDegrees(t * 17 * f));
        Dibujo.poner(EspacioPartials.HIDROTERMAL_TURBINA, ms, buffer, luz);
        ms.popPose();
        if (f > 0.01f) {
            float late = 1 + 0.1f * Mth.sin(t * 0.3f);
            ms.translate(0, -0.22, 0);
            Luz.cruz(buffer.getBuffer(Luz.BRILLO), ms.last().pose(), 0.55f * late, 1, 0.42f, 0.1f, 0.75f * f);
            Luz.cruz(buffer.getBuffer(Luz.BRILLO), ms.last().pose(), 0.26f * late, 1, 0.8f, 0.4f, f);
        }
        ms.popPose();
    }
}
