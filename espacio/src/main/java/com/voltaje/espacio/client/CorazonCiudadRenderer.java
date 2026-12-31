package com.voltaje.espacio.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.espacio.venus.CorazonCiudadBlockEntity;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.Mth;

/** El corazón de la ciudad: una gota de aire que late flotando sobre su pie, con dos aros que le dan vueltas. */
public class CorazonCiudadRenderer implements BlockEntityRenderer<CorazonCiudadBlockEntity> {

    public CorazonCiudadRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(CorazonCiudadBlockEntity be, float pt, PoseStack ms, MultiBufferSource buffer, int luz, int overlay) {
        float t = be.ticks + pt, f = be.enMarcha() ? 1 : 0;
        ms.pushPose();
        ms.translate(0.5, 1.15 + 0.06 * Mth.sin(t * 0.06f) * f, 0.5);
        for (int i = 0; i < 2; i++) {
            ms.pushPose();
            ms.mulPose(Axis.ZP.rotationDegrees((i == 0 ? 24 : -31) * f));
            ms.mulPose(Axis.YP.rotationDegrees(t * (i == 0 ? 2.2f : -3.1f) * f));
            float s = i == 0 ? 1 : 0.74f;
            ms.scale(s, s, s);
            Dibujo.poner(EspacioPartials.CORAZON_ARO, ms, buffer, luz);
            ms.popPose();
        }
        float late = 1 + 0.07f * Math.max(0, Mth.sin(t * 0.14f)) * f;
        ms.mulPose(Axis.YP.rotationDegrees(t * 1.1f * f));
        ms.scale(late, late, late);
        Dibujo.poner(EspacioPartials.CORAZON_NUCLEO, ms, buffer, f > 0 ? LightTexture.FULL_BRIGHT : luz);
        if (f > 0) {
            Luz.cruz(buffer.getBuffer(Luz.BRILLO), ms.last().pose(), 1.5f * late, 1, 0.72f, 0.3f, 0.55f);
            Luz.cruz(buffer.getBuffer(Luz.BRILLO), ms.last().pose(), 0.6f * late, 1, 0.95f, 0.75f, 0.8f);
        }
        ms.popPose();
    }
}
