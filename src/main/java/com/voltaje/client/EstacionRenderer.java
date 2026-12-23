package com.voltaje.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.viaje.EstacionTuboBlockEntity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;

/** Las dos hojas de la compuerta de la estación, que se recogen a los lados cuando pasa alguien. */
public class EstacionRenderer implements BlockEntityRenderer<EstacionTuboBlockEntity> {

    public EstacionRenderer(BlockEntityRendererProvider.Context context) {
    }

    /** Deja el modelo (que mira al norte) mirando hacia ese lado. */
    static void girar(PoseStack ms, Direction d) {
        ms.translate(0.5, 0.5, 0.5);
        switch (d) {
            case UP -> ms.mulPose(Axis.XP.rotationDegrees(90));
            case DOWN -> ms.mulPose(Axis.XP.rotationDegrees(-90));
            default -> ms.mulPose(Axis.YP.rotationDegrees(180 - d.toYRot()));
        }
        ms.translate(-0.5, -0.5, -0.5);
    }

    @Override
    public void render(EstacionTuboBlockEntity be, float pt, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
        if (be.getLevel() == null)
            return;
        // la luz de delante: el propio bloque es opaco
        int luz = LevelRenderer.getLightColor(be.getLevel(), be.getBlockPos().relative(be.frente()));
        float a = be.puerta(pt);
        a = a * a * (3 - 2 * a);
        var mr = Minecraft.getInstance().getBlockRenderer().getModelRenderer();
        ms.pushPose();
        girar(ms, be.frente());
        for (int s = -1; s <= 1; s += 2) {
            ms.pushPose();
            // cada hoja se recoge hacia su lado, dentro del marco
            float x = (s < 0 ? 3 : 13) / 16f;
            ms.translate(x, 0, 0);
            ms.scale(1 - 0.94f * a, 1, 1);
            ms.translate(-x, 0, 0);
            mr.renderModel(ms.last(), buffer.getBuffer(RenderType.cutout()), null, (s < 0 ? VoltajePartials.ESTACION_HOJA_I : VoltajePartials.ESTACION_HOJA_D).get(), 1, 1, 1, luz, OverlayTexture.NO_OVERLAY);
            ms.popPose();
        }
        ms.popPose();
    }
}
