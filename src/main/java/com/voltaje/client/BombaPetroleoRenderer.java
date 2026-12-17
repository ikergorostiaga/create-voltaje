package com.voltaje.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.petroleo.BombaPetroleoBlock;
import com.voltaje.petroleo.BombaPetroleoBlockEntity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** Hace cabecear el balancín de la bomba de petróleo. */
public class BombaPetroleoRenderer implements BlockEntityRenderer<BombaPetroleoBlockEntity> {

    private static final float PIVOTE_Y = 14 / 16f;

    public BombaPetroleoRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(BombaPetroleoBlockEntity be, float pt, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
        BlockState state = be.getBlockState();
        if (!state.hasProperty(BombaPetroleoBlock.FACING))
            return;
        Direction facing = state.getValue(BombaPetroleoBlock.FACING);
        float giro = (facing.toYRot() + 180f) % 360f;
        float fase = Mth.lerp(pt, be.faseAntes, be.fase);
        float incl = Mth.sin(fase) * 18f;
        ms.pushPose();
        ms.translate(0.5, PIVOTE_Y, 0.5);
        ms.mulPose(Axis.YP.rotationDegrees(-giro));
        ms.mulPose(Axis.XP.rotationDegrees(incl));
        ms.translate(-0.5, -PIVOTE_Y, -0.5);
        Minecraft.getInstance().getBlockRenderer().getModelRenderer().renderModel(ms.last(),
                buffer.getBuffer(RenderType.cutout()), state, VoltajePartials.BOMBA_BALANCIN.get(), 1f, 1f, 1f, light, overlay);
        ms.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(BombaPetroleoBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(1.5);
    }
}
