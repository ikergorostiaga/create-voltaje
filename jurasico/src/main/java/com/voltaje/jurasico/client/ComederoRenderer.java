package com.voltaje.jurasico.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.jurasico.parque.ComederoBlockEntity;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** La comida que hay, tirada por encima de la paja. */
public class ComederoRenderer implements BlockEntityRenderer<ComederoBlockEntity> {

    private static final float[][] SITIOS = { { -2.6f, -2.4f, 20 }, { 2.8f, -1.8f, 130 }, { -2, 2.8f, 250 }, { 3, 2.6f, 310 } };

    private final ItemRenderer objetos;

    public ComederoRenderer(BlockEntityRendererProvider.Context c) {
        objetos = c.getItemRenderer();
    }

    @Override
    public void render(ComederoBlockEntity be, float pt, PoseStack ms, MultiBufferSource b, int luz, int overlay) {
        int l = be.getLevel() == null ? luz : LevelRenderer.getLightColor(be.getLevel(), be.getBlockPos().above());
        for (int i = 0; i < SITIOS.length; i++) {
            ItemStack s = be.visto(i);
            if (s.isEmpty())
                continue;
            // cuanta más hay, más alto el montón
            int capas = 1 + Math.min(2, s.getCount() / 22);
            for (int k = 0; k < capas; k++) {
                ms.pushPose();
                ms.translate(0.5 + SITIOS[i][0] / 16, (7.9f + i * 0.2f + k * 0.9f) / 16, 0.5 + SITIOS[i][1] / 16);
                ms.mulPose(Axis.YP.rotationDegrees(SITIOS[i][2] + k * 67));
                ms.mulPose(Axis.XP.rotationDegrees(84));
                ms.scale(0.5f, 0.5f, 0.5f);
                objetos.renderStatic(s, ItemDisplayContext.FIXED, l, OverlayTexture.NO_OVERLAY, ms, b, be.getLevel(), i);
                ms.popPose();
            }
        }
    }
}
