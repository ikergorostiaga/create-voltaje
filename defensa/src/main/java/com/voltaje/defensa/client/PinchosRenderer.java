package com.voltaje.defensa.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.voltaje.defensa.barrera.PinchosBlockEntity;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;

/** Los pinchos asomando por los agujeros del suelo. */
public class PinchosRenderer implements BlockEntityRenderer<PinchosBlockEntity> {

    public PinchosRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(PinchosBlockEntity be, float pt, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
        float f = be.fuera(pt);
        if (f <= 0 || be.getLevel() == null)
            return;
        ms.pushPose();
        // el modelo está hecho con los pinchos fuera del todo
        ms.translate(0, -0.8f * (1 - f), 0);
        Dibujo.modelo(DefensaPartials.PINCHOS, ms, buffer, LevelRenderer.getLightColor(be.getLevel(), be.getBlockPos().above()));
        ms.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(PinchosBlockEntity be) {
        return new AABB(be.getBlockPos()).expandTowards(0, 1, 0);
    }
}
