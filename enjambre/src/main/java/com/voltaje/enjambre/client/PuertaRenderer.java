package com.voltaje.enjambre.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;
import com.voltaje.enjambre.base.PuertaBlockEntity;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;

/** La puerta viva: placas que se apartan hacia el borde más cercano de toda la puerta. */
public class PuertaRenderer extends SafeBlockEntityRenderer<PuertaBlockEntity> {

    public PuertaRenderer(BlockEntityRendererProvider.Context c) {
    }

    @Override
    protected void renderSafe(PuertaBlockEntity be, float pt, PoseStack ms, MultiBufferSource b, int luz, int tapa) {
        boolean ficha = be.getLevel() == null || be.isVirtual();
        float t = ficha ? 40 : be.getLevel().getGameTime() % 24_000 + pt;
        Obras.Obra o = EdificioRenderer.obra(t, 1, be.color);
        o.avance = Mth.lerp(pt, be.abreAntes, be.abre);
        o.semilla = Math.floorMod(be.getBlockPos().hashCode(), 97);
        ms.pushPose();
        ms.translate(0.5, 0, 0.5);
        if (be.eje() == Direction.Axis.X)
            ms.mulPose(Axis.YP.rotationDegrees(-90));
        Anatomia.cielo(null);
        Obras.puerta(b.getBuffer(Celulas.tipo()), ms, ficha ? LightTexture.FULL_BRIGHT : LevelRenderer.getLightColor(be.getLevel(), be.getBlockPos()), o, be.bordes);
        EdificioRenderer.luces(ms, b, o);
        ms.popPose();
    }

    @Override
    public int getViewDistance() {
        return 80;
    }
}
