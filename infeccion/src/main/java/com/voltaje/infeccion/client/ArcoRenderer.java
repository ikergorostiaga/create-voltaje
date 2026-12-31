package com.voltaje.infeccion.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;
import com.voltaje.infeccion.AparatoBlock;
import com.voltaje.infeccion.cura.ArcoBlockEntity;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.Mth;

/** El arco: su dintel, que no cabe en el bloque, y las barras de luz que te repasan de arriba abajo mientras te rocía. */
public class ArcoRenderer extends SafeBlockEntityRenderer<ArcoBlockEntity> {

    public ArcoRenderer(BlockEntityRendererProvider.Context c) {
    }

    @Override
    protected void renderSafe(ArcoBlockEntity be, float pt, PoseStack ms, MultiBufferSource b, int luz, int tapa) {
        float f = Mth.lerp(pt, be.fuerzaAntes, be.fuerza), t = be.ticks + pt;
        int l = be.getLevel() == null ? luz : LevelRenderer.getLightColor(be.getLevel(), be.getBlockPos().above(2));
        ms.pushPose();
        ms.translate(0.5, 0, 0.5);
        ms.mulPose(Axis.YP.rotationDegrees(-be.getBlockState().getValue(AparatoBlock.FRENTE).toYRot()));
        ms.pushPose();
        ms.translate(0, 2, 0);
        InfeccionPartials.poner(InfeccionPartials.DINTEL, ms, b, l);
        ms.popPose();
        if (f > 0.02f) {
            // un aro de luz que sube y baja
            float y = 1 + 0.88f * Mth.sin(t * 0.16f);
            var v = b.getBuffer(Luz.BRILLO);
            for (int i = 0; i < 5; i++) {
                ms.pushPose();
                ms.translate(-0.44 + i * 0.22, y, 0);
                Luz.cruz(v, ms.last().pose(), 0.3f, 0.35f, 0.9f, 1, f * 0.5f);
                ms.popPose();
            }
            for (int s = -1; s <= 1; s += 2)
                for (int k = 0; k < 4; k++) {
                    ms.pushPose();
                    ms.translate(s * 0.5, 0.375 + k * 0.5, 0);
                    Luz.cruz(v, ms.last().pose(), 0.16f, 0.4f, 0.9f, 1, f * 0.6f);
                    ms.popPose();
                }
        }
        ms.popPose();
    }
}
