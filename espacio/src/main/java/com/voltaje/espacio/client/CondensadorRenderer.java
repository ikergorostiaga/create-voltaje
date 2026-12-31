package com.voltaje.espacio.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.espacio.venus.CondensadorBlockEntity;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

/** El condensador de nubes: un aspa en cada uno de sus cuatro lados, que se paran poco a poco al apagarlo. */
public class CondensadorRenderer implements BlockEntityRenderer<CondensadorBlockEntity> {

    public CondensadorRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(CondensadorBlockEntity be, float pt, PoseStack ms, MultiBufferSource buffer, int luz, int overlay) {
        float giro = be.enMarcha() ? (be.ticks + pt) * 24 : be.getBlockPos().getX() * 31 % 90;
        ms.pushPose();
        ms.translate(0.5, 0.5, 0.5);
        for (int i = 0; i < 4; i++) {
            ms.pushPose();
            ms.mulPose(Axis.YP.rotationDegrees(i * 90));
            ms.translate(0, 0, 0.40);
            ms.mulPose(Axis.ZP.rotationDegrees(giro));
            Dibujo.poner(EspacioPartials.CONDENSADOR_ASPA, ms, buffer, luz);
            ms.popPose();
        }
        ms.popPose();
    }
}
