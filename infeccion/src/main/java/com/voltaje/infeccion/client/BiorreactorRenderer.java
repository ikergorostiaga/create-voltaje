package com.voltaje.infeccion.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;
import com.voltaje.infeccion.cura.BiorreactorBlockEntity;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.Mth;

/** El tanque: las aspas que remueven, el líquido del color de lo que se hace, las burbujas y el cristal. */
public class BiorreactorRenderer extends SafeBlockEntityRenderer<BiorreactorBlockEntity> {

    private static final float SUELO = 9.4f / 16, ALTO = 14.6f / 16;

    public BiorreactorRenderer(BlockEntityRendererProvider.Context c) {
    }

    @Override
    protected void renderSafe(BiorreactorBlockEntity be, float pt, PoseStack ms, MultiBufferSource b, int luz, int tapa) {
        float f = Mth.lerp(pt, be.fuerzaAntes, be.fuerza), t = be.ticks + pt, n = Mth.lerp(pt, be.nivelAntes, be.nivel);
        int l = be.getLevel() == null ? luz : LevelRenderer.getLightColor(be.getLevel(), be.getBlockPos().above());
        ms.pushPose();
        ms.translate(0.5, SUELO, 0.5);
        ms.pushPose();
        ms.mulPose(Axis.YP.rotationDegrees(f > 0 ? t * 9 * f % 360 : 0));
        InfeccionPartials.poner(InfeccionPartials.ASPAS, ms, b, l);
        ms.popPose();
        if (f > 0.02f) {
            VertexConsumer v = b.getBuffer(Luz.BRILLO);
            for (int i = 0; i < 12; i++) {
                float k = (t * (0.012f + i % 4 * 0.003f) + i * 0.37f) % 1, a = i * 2.4f + Mth.sin(t * 0.07f + i) * 0.4f, r = 0.10f + 0.16f * (i * 0.618f % 1);
                ms.pushPose();
                ms.translate(Mth.cos(a) * r, k * n * ALTO, Mth.sin(a) * r);
                Luz.cruz(v, ms.last().pose(), 0.035f + 0.03f * (i % 3), 0.5f + be.rojo * 0.5f, 0.5f + be.verde * 0.5f, 0.5f + be.azul * 0.5f, f * 0.8f);
                ms.popPose();
            }
            ms.pushPose();
            ms.translate(0, n * ALTO / 2, 0);
            Luz.cruz(v, ms.last().pose(), 0.7f, be.rojo, be.verde, be.azul, f * (0.28f + 0.07f * Mth.sin(t * 0.13f)));
            ms.popPose();
        }
        ms.pushPose();
        ms.scale(1, Math.max(0.02f, n), 1);
        InfeccionPartials.dibujar(InfeccionPartials.LIQUIDO, ms, b, Luz.CRISTAL, f > 0.1f ? LightTexture.FULL_BRIGHT : l, be.rojo, be.verde, be.azul);
        ms.popPose();
        InfeccionPartials.cristal(InfeccionPartials.VASO, ms, b, l);
        ms.popPose();
    }
}
