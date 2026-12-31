package com.voltaje.infeccion.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;
import com.voltaje.infeccion.AparatoBlock;
import com.voltaje.infeccion.cura.CentrifugadoraBlockEntity;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.Mth;

/** La centrifugadora: el rotor con sus probetas, que acaba siendo un borrón, y la tapa de cristal, que se cierra al arrancar. */
public class CentrifugadoraRenderer extends SafeBlockEntityRenderer<CentrifugadoraBlockEntity> {

    public CentrifugadoraRenderer(BlockEntityRendererProvider.Context c) {
    }

    @Override
    protected void renderSafe(CentrifugadoraBlockEntity be, float pt, PoseStack ms, MultiBufferSource b, int luz, int tapa) {
        float f = Mth.lerp(pt, be.fuerzaAntes, be.fuerza);
        int l = be.getLevel() == null ? luz : LevelRenderer.getLightColor(be.getLevel(), be.getBlockPos().above());
        ms.pushPose();
        ms.translate(0.5, 0, 0.5);
        ms.mulPose(Axis.YP.rotationDegrees(-be.getBlockState().getValue(AparatoBlock.FRENTE).toYRot()));
        ms.pushPose();
        // a tope tiembla un poquito
        ms.translate(f * 0.004 * Mth.sin(be.ticks * 2.3f), 6.8 / 16, f * 0.004 * Mth.cos(be.ticks * 2.9f));
        ms.mulPose(Axis.YP.rotationDegrees(Mth.lerp(pt, be.giroAntes, be.giro)));
        InfeccionPartials.poner(InfeccionPartials.ROTOR, ms, b, l);
        ms.popPose();
        // la tapa tiene la bisagra detrás
        float cierra = Mth.clamp(f * 3, 0, 1);
        ms.translate(0, 11 / 16.0, -7 / 16.0);
        ms.mulPose(Axis.XP.rotationDegrees(-58 * (1 - cierra * cierra * (3 - 2 * cierra))));
        ms.translate(0, 0, 7 / 16.0);
        InfeccionPartials.cristal(InfeccionPartials.TAPA, ms, b, l);
        ms.popPose();
    }
}
