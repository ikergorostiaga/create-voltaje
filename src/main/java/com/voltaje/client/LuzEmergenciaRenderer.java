package com.voltaje.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.central.LuzEmergenciaBlock;
import com.voltaje.central.LuzEmergenciaBlockEntity;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Dos haces rojos que dan vueltas, como los de una ambulancia. */
public class LuzEmergenciaRenderer implements BlockEntityRenderer<LuzEmergenciaBlockEntity> {

    public LuzEmergenciaRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(LuzEmergenciaBlockEntity be, float pt, PoseStack ms, MultiBufferSource buffer, int luz, int overlay) {
        if (be.getLevel() == null || !be.getBlockState().getValue(LuzEmergenciaBlock.ENCENDIDA))
            return;
        float t = Reloj.de(be.getLevel()) + pt + Math.floorMod(be.getBlockPos().asLong(), 40);
        ms.pushPose();
        ms.translate(0.5, 0.5, 0.5);
        ms.mulPose(be.getBlockState().getValue(LuzEmergenciaBlock.FACING).getRotation());
        ms.translate(0, -0.16, 0);
        ms.mulPose(Axis.YP.rotationDegrees(t * 9));
        var m = ms.last().pose();
        for (int s = -1; s <= 1; s += 2)
            Efectos.cono(buffer.getBuffer(RenderType.lightning()), m, new Vec3(0.05 * s, 0, 0), new Vec3(3.4 * s, 0.25, 0), 0.08f, 0.85f, 1f, 0.1f, 0.05f, 0.34f, 0f);
        Brillo.cruz(buffer.getBuffer(Brillo.TIPO), m, 0.55f, 1f, 0.15f, 0.08f, 0.85f);
        ms.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(LuzEmergenciaBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(3.5);
    }
}
