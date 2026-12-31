package com.voltaje.infeccion.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;
import com.voltaje.infeccion.bicho.Cepa;
import com.voltaje.infeccion.cura.MicroscopioBlockEntity;
import com.voltaje.infeccion.cura.MuestraItem;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.Mth;

/** El microscopio: encima flota el virus de la muestra, en grande, y a su alrededor los que ya están aislados. */
public class MicroscopioRenderer extends SafeBlockEntityRenderer<MicroscopioBlockEntity> {

    public MicroscopioRenderer(BlockEntityRendererProvider.Context c) {
    }

    @Override
    protected void renderSafe(MicroscopioBlockEntity be, float pt, PoseStack ms, MultiBufferSource b, int luz, int tapa) {
        float f = Mth.lerp(pt, be.fuerzaAntes, be.fuerza), t = be.ticks + pt;
        if (f < 0.02f)
            return;
        ms.pushPose();
        ms.translate(0.5, 1.42 + 0.03 * Mth.sin(t * 0.07f), 0.5);
        if (!be.muestra().isEmpty()) {
            Cepa c = MuestraItem.cepa(be.muestra());
            ms.pushPose();
            ms.mulPose(Axis.YP.rotationDegrees(t * 2.1f % 360));
            ms.mulPose(Axis.XP.rotationDegrees(20 + 8 * Mth.sin(t * 0.05f)));
            InfeccionPartials.virus(ms, b, c.color, f * (0.62f + 0.03f * Mth.sin(t * 0.2f)));
            Luz.cruz(b.getBuffer(Luz.BRILLO), ms.last().pose(), 0.42f * f, (c.color >> 16 & 255) / 255f, (c.color >> 8 & 255) / 255f, (c.color & 255) / 255f, 0.3f * f);
            ms.popPose();
        }
        for (int i = 0; i < Cepa.NECESARIAS; i++) {
            Cepa c = Cepa.values()[i];
            if (!be.tiene(c))
                continue;
            double a = t * 0.03 + i * Math.PI / 2;
            ms.pushPose();
            ms.translate(Math.cos(a) * 0.42, 0.06 * Math.sin(t * 0.09 + i), Math.sin(a) * 0.42);
            ms.mulPose(Axis.YP.rotationDegrees(-t * 4 % 360));
            InfeccionPartials.virus(ms, b, c.color, 0.22f * f);
            ms.popPose();
        }
        ms.popPose();
    }
}
