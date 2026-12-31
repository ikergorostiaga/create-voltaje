package com.voltaje.cocina.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;
import com.voltaje.cocina.carta.Plato;
import com.voltaje.cocina.carta.Receta;
import com.voltaje.cocina.fogon.EncimeraBlock;
import com.voltaje.cocina.fogon.EncimeraBlockEntity;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.Mth;

/** Lo que hay en la tabla: un ingrediente que salta con cada golpe, los que se van amontonando, o el plato ya montado. */
public class EncimeraRenderer extends SafeBlockEntityRenderer<EncimeraBlockEntity> {

    public EncimeraRenderer(BlockEntityRendererProvider.Context c) {
    }

    @Override
    protected void renderSafe(EncimeraBlockEntity be, float pt, PoseStack ms, MultiBufferSource b, int luz, int tapa) {
        if (be.encima.isEmpty() || be.getLevel() == null)
            return;
        int l = be.isVirtual() ? LightTexture.FULL_BRIGHT : LevelRenderer.getLightColor(be.getLevel(), be.getBlockPos().above());
        ms.pushPose();
        ms.translate(0.5, 1.035, 0.5);
        ms.mulPose(Axis.YP.rotationDegrees(-be.getBlockState().getValue(EncimeraBlock.FRENTE).toYRot()));
        Receta r = be.receta();
        Plato p = r == null ? null : r.plato();
        if (p != null) {
            // ya está montado: solo le falta el plato
            ms.scale(0.8f, 0.8f, 0.8f);
            CocinaPartials.poner(CocinaPartials.COMIDA.get(p), ms, b, l);
            if (!be.isVirtual())
                Avisos.listo(ms, b, 1.05f, be.getLevel().getGameTime() + pt, 1);
        } else {
            float hace = be.getLevel().getGameTime() - be.ultimo + pt, salta = hace < 5 ? Mth.sin(hace / 5 * Mth.PI) * 0.09f : 0;
            for (int i = 0; i < be.encima.size(); i++) {
                ms.pushPose();
                ms.translate(i == 0 ? 0 : Mth.sin(i * 2.1f) * 0.05, 0.02 + i * 0.045 + salta, i == 0 ? 0 : Mth.cos(i * 1.7f) * 0.05);
                CocinaPartials.tumbado(be.encima.get(i), ms, b, l, 0.62f, i * 34 + be.golpes * 11);
                ms.popPose();
            }
            if (!be.isVirtual() && be.corte() != null && be.golpes > 0)
                Avisos.progreso(ms, b, 0.55f, be.golpes / (float) be.corte().golpes(), 0xFF7AD8FF);
        }
        ms.popPose();
    }
}
