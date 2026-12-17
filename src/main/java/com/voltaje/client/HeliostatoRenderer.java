package com.voltaje.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.helio.HeliostatoBlockEntity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Gira el espejo del heliostato para que refleje el sol hacia su receptor. */
public class HeliostatoRenderer implements BlockEntityRenderer<HeliostatoBlockEntity> {

    private static final double PIVOTE = 10 / 16.0;

    public HeliostatoRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(HeliostatoBlockEntity be, float pt, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
        if (be.getLevel() == null)
            return;
        float ang = be.getLevel().getSunAngle(pt);
        Vec3 sol = new Vec3(-Mth.sin(ang), Mth.cos(ang), 0);
        Vec3 normal;
        BlockPos r = be.getReceptor();
        if (sol.y <= 0.05)
            normal = new Vec3(0, 1, 0.35).normalize(); // de noche, en reposo
        else if (r == null)
            normal = sol;
        else {
            Vec3 yo = Vec3.atLowerCornerOf(be.getBlockPos()).add(0.5, PIVOTE, 0.5);
            Vec3 hacia = Vec3.atCenterOf(r).subtract(yo).normalize();
            normal = sol.add(hacia).normalize();
        }
        float yaw = (float) Math.atan2(normal.x, normal.z);
        float incl = (float) Math.acos(Mth.clamp(normal.y, -1, 1));
        ms.pushPose();
        ms.translate(0.5, PIVOTE, 0.5);
        ms.mulPose(Axis.YP.rotation(yaw));
        ms.mulPose(Axis.XP.rotation(incl));
        ms.translate(-0.5, -PIVOTE, -0.5);
        Minecraft.getInstance().getBlockRenderer().getModelRenderer().renderModel(ms.last(),
                buffer.getBuffer(RenderType.cutout()), be.getBlockState(), VoltajePartials.HELIO_ESPEJO.get(), 1f, 1f, 1f, light, overlay);
        ms.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(HeliostatoBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(1);
    }
}
