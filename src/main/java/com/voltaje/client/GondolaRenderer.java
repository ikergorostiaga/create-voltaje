package com.voltaje.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.aero.GondolaBlock;
import com.voltaje.aero.GondolaBlockEntity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** Dibuja el buje y las tres aspas gigantes del aerogenerador girando delante de la góndola. */
public class GondolaRenderer implements BlockEntityRenderer<GondolaBlockEntity> {

    public GondolaRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(GondolaBlockEntity be, float pt, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
        BlockState state = be.getBlockState();
        if (!state.hasProperty(GondolaBlock.FACING))
            return;
        Direction facing = state.getValue(GondolaBlock.FACING);
        float giro = (facing.toYRot() + 180f) % 360f;
        float angulo = Mth.lerp(pt, be.anguloAntes, be.angulo);
        ModelBlockRenderer mr = Minecraft.getInstance().getBlockRenderer().getModelRenderer();
        var vc = buffer.getBuffer(RenderType.cutout());
        ms.pushPose();
        ms.translate(0.5, 0.5, 0.5);
        ms.mulPose(Axis.YP.rotationDegrees(-giro));
        ms.mulPose(Axis.ZP.rotationDegrees(angulo));
        ms.translate(-0.5, -0.5, -0.5);
        mr.renderModel(ms.last(), vc, state, VoltajePartials.AERO_BUJE.get(), 1f, 1f, 1f, light, overlay);
        for (int i = 0; i < 3; i++) {
            ms.pushPose();
            ms.translate(0.5, 0.5, 0);
            ms.mulPose(Axis.ZP.rotationDegrees(120f * i));
            ms.scale(2.2f, GondolaBlockEntity.RADIO_ASPAS + 0.5f, 1f);
            ms.translate(-0.5, -0.5, 0);
            mr.renderModel(ms.last(), vc, state, VoltajePartials.AERO_ASPA.get(), 1f, 1f, 1f, light, overlay);
            ms.popPose();
        }
        ms.popPose();
    }

    @Override
    public boolean shouldRenderOffScreen(GondolaBlockEntity be) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 160;
    }

    @Override
    public AABB getRenderBoundingBox(GondolaBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(GondolaBlockEntity.RADIO_ASPAS + 2);
    }
}
