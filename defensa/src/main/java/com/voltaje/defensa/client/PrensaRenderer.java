package com.voltaje.defensa.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.defensa.trampa.PrensaBlock;
import com.voltaje.defensa.trampa.PrensaBlockEntity;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;

/** La placa de la prensa y el vástago que la empuja. Los modelos miran hacia arriba. */
public class PrensaRenderer implements BlockEntityRenderer<PrensaBlockEntity> {

    public PrensaRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(PrensaBlockEntity be, float pt, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
        if (be.getLevel() == null || !(be.getBlockState().getBlock() instanceof PrensaBlock))
            return;
        Direction d = be.getBlockState().getValue(PrensaBlock.FACING);
        float fuera = be.fuera(pt);
        ms.pushPose();
        ms.translate(0.5, 0.5, 0.5);
        if (d == Direction.DOWN)
            ms.mulPose(Axis.XP.rotationDegrees(180));
        else if (d != Direction.UP) {
            ms.mulPose(Axis.YP.rotationDegrees(-d.toYRot()));
            ms.mulPose(Axis.XP.rotationDegrees(90));
        }
        ms.translate(-0.5, -0.5, -0.5);
        int luz = LevelRenderer.getLightColor(be.getLevel(), be.getBlockPos().relative(d, Math.max(1, Math.round(fuera))));
        if (fuera > 0.01f) {
            ms.pushPose();
            ms.translate(0, 0.75, 0);
            ms.scale(1, fuera, 1);
            poner(DefensaPartials.PRENSA_VASTAGO, ms, buffer, luz);
            ms.popPose();
        }
        ms.translate(0, fuera, 0);
        poner(DefensaPartials.PRENSA_PLACA, ms, buffer, luz);
        ms.popPose();
    }

    private static void poner(PartialModel m, PoseStack ms, MultiBufferSource buffer, int luz) {
        Minecraft.getInstance().getBlockRenderer().getModelRenderer().renderModel(ms.last(), buffer.getBuffer(RenderType.cutout()), null, m.get(), 1, 1, 1, luz, OverlayTexture.NO_OVERLAY);
    }

    @Override
    public boolean shouldRenderOffScreen(PrensaBlockEntity be) {
        return true;
    }

    @Override
    public AABB getRenderBoundingBox(PrensaBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(PrensaBlockEntity.ALCANCE);
    }
}
