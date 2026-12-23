package com.voltaje.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.voltaje.mueble.AltavozBlock;
import com.voltaje.mueble.AltavozBlockEntity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;

/** Los conos del altavoz, que se mueven con la música. */
public class AltavozRenderer implements BlockEntityRenderer<AltavozBlockEntity> {

    public AltavozRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(AltavozBlockEntity be, float pt, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
        if (be.getLevel() == null || !(be.getBlockState().getBlock() instanceof AltavozBlock))
            return;
        Direction f = be.getBlockState().getValue(AltavozBlock.FACING);
        int luz = LevelRenderer.getLightColor(be.getLevel(), be.getBlockPos().relative(f));
        float g = be.golpe(pt);
        ms.pushPose();
        EstacionRenderer.girar(ms, f);
        cono(ms, buffer, luz, VoltajePartials.ALTAVOZ_GRAVE, g * 1.5f, 1 + g * 0.05f, 6);
        cono(ms, buffer, luz, VoltajePartials.ALTAVOZ_AGUDO, g * 0.5f, 1, 12);
        ms.popPose();
    }

    private static void cono(PoseStack ms, MultiBufferSource buffer, int luz, dev.engine_room.flywheel.lib.model.baked.PartialModel m, float sale, float k, float cy) {
        ms.pushPose();
        ms.translate(0.5, cy / 16, -sale / 16);
        ms.scale(k, k, 1);
        ms.translate(-0.5, -cy / 16, 0);
        Minecraft.getInstance().getBlockRenderer().getModelRenderer().renderModel(ms.last(), buffer.getBuffer(RenderType.cutout()), null, m.get(), 1, 1, 1, luz, OverlayTexture.NO_OVERLAY);
        ms.popPose();
    }
}
