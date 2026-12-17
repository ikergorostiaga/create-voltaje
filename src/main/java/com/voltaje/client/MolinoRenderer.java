package com.voltaje.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.molino.MolinoBlock;
import com.voltaje.molino.MolinoBlockEntity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** Dibuja las aspas del molino girando delante de su cara. */
public class MolinoRenderer implements BlockEntityRenderer<MolinoBlockEntity> {

    public MolinoRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(MolinoBlockEntity be, float partialTick, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
        BlockState state = be.getBlockState();
        if (!state.hasProperty(MolinoBlock.FACING))
            return;
        Direction facing = state.getValue(MolinoBlock.FACING);
        float giro = (facing.toYRot() + 180f) % 360f;
        float angulo = Mth.lerp(partialTick, be.anguloAntes, be.angulo);
        ms.pushPose();
        ms.translate(0.5, 0.5, 0.5);
        ms.mulPose(Axis.YP.rotationDegrees(-giro));
        ms.mulPose(Axis.ZP.rotationDegrees(angulo));
        ms.translate(-0.5, -0.5, -0.5);
        Minecraft.getInstance().getBlockRenderer().getModelRenderer().renderModel(ms.last(),
                buffer.getBuffer(RenderType.cutout()), state, VoltajePartials.ASPAS.get(), 1f, 1f, 1f, light, overlay);
        ms.popPose();
    }

    @Override
    public boolean shouldRenderOffScreen(MolinoBlockEntity be) {
        return true;
    }

    @Override
    public AABB getRenderBoundingBox(MolinoBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(1.5);
    }
}
