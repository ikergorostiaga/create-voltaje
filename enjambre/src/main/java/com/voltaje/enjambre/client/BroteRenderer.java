package com.voltaje.enjambre.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;
import com.voltaje.enjambre.colmena.BroteBlockEntity;
import com.voltaje.enjambre.colmena.RivalEntity;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

/** El brote de la colmena rival. */
public class BroteRenderer extends SafeBlockEntityRenderer<BroteBlockEntity> {

    public BroteRenderer(BlockEntityRendererProvider.Context c) {
    }

    @Override
    protected void renderSafe(BroteBlockEntity be, float pt, PoseStack ms, MultiBufferSource b, int luz, int tapa) {
        int l = be.isVirtual() || be.getLevel() == null ? LightTexture.FULL_BRIGHT : LevelRenderer.getLightColor(be.getLevel(), be.getBlockPos().above());
        Obras.Obra o = EdificioRenderer.obra(be.ticks + pt + (be.getBlockPos().asLong() & 63), be.crecido(pt), RivalEntity.ROJO);
        ms.pushPose();
        ms.translate(0.5, 0, 0.5);
        Corte.brote(b.getBuffer(Celulas.tipo()), ms, l, o);
        EdificioRenderer.luces(ms, b, o);
        ms.popPose();
    }

    @Override
    public int getViewDistance() {
        return 96;
    }
}
