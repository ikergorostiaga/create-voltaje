package com.voltaje.defensa.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.defensa.radar.RadarBaseBlockEntity;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;

/** La antena del radar, que da vueltas mientras tiene energía. */
public class RadarBaseRenderer implements BlockEntityRenderer<RadarBaseBlockEntity> {

    public RadarBaseRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(RadarBaseBlockEntity be, float pt, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
        ms.pushPose();
        ms.translate(0.5, 0, 0.5);
        ms.mulPose(Axis.YP.rotationDegrees(-Mth.lerp(pt, be.giroAntes, be.giro)));
        ms.translate(-0.5, 0, -0.5);
        Dibujo.modelo(DefensaPartials.ANTENA, ms, buffer, light);
        ms.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(RadarBaseBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(1);
    }
}
