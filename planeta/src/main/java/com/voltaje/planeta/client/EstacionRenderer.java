package com.voltaje.planeta.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.planeta.AparatoBlock;
import com.voltaje.planeta.estacion.EstacionBlockEntity;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.Mth;

/** La antena que da vueltas, el molinillo que mide el viento y la baliza roja, que gira cuando hay una alerta. */
public class EstacionRenderer implements BlockEntityRenderer<EstacionBlockEntity> {

    public EstacionRenderer(BlockEntityRendererProvider.Context c) {
    }

    @Override
    public void render(EstacionBlockEntity be, float pt, PoseStack ms, MultiBufferSource b, int luz, int overlay) {
        float f = Mth.lerp(pt, be.fuerzaAntes, be.fuerza), t = be.ticks + pt;
        ms.pushPose();
        ms.translate(0.5, 0, 0.5);
        ms.mulPose(Axis.YP.rotationDegrees(-be.getBlockState().getValue(AparatoBlock.FRENTE).toYRot()));
        ms.pushPose();
        ms.translate(-2.5 / 16, 14.0 / 16, -2.5 / 16);
        ms.mulPose(Axis.YP.rotationDegrees(f > 0 ? t * 2.6f : 25));
        PlanetaPartials.poner(PlanetaPartials.ANTENA, ms, b, luz);
        ms.popPose();
        ms.pushPose();
        ms.translate(5.0 / 16, 14.0 / 16, -5.0 / 16);
        ms.mulPose(Axis.YP.rotationDegrees(t * (be.alerta() ? 21 : 5)));
        PlanetaPartials.poner(PlanetaPartials.VELETA, ms, b, luz);
        ms.popPose();
        boolean roja = be.enMarcha() && be.alerta();
        ms.pushPose();
        ms.translate(5.0 / 16, 14.0 / 16, 1.0 / 16);
        PlanetaPartials.poner(PlanetaPartials.BALIZA, ms, b, roja ? LightTexture.FULL_BRIGHT : luz);
        if (roja) {
            ms.translate(0, 2.0 / 16, 0);
            float k = 0.6f + 0.4f * Mth.sin(t * 0.5f);
            Luz.cruz(b.getBuffer(Luz.BRILLO), ms.last().pose(), 0.55f * k, 1, 0.16f, 0.1f, k);
        }
        ms.popPose();
        ms.popPose();
    }
}
