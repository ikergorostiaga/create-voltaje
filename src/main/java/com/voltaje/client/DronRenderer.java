package com.voltaje.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.dron.DronEntity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** Dibuja el dron (cuerpo y cuatro hélices girando) con su carga colgando debajo. */
public class DronRenderer extends EntityRenderer<DronEntity> {

    private static final float[][] ROTORES = { { 2.5f, 2.5f }, { 13.5f, 2.5f }, { 2.5f, 13.5f }, { 13.5f, 13.5f } };

    public DronRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.3f;
    }

    @Override
    public void render(DronEntity dron, float yaw, float pt, PoseStack ms, MultiBufferSource buffer, int light) {
        var mr = Minecraft.getInstance().getBlockRenderer().getModelRenderer();
        float t = dron.tickCount + pt;
        ms.pushPose();
        ms.translate(0, Math.sin(t * 0.15) * 0.03, 0);
        ms.mulPose(Axis.YP.rotationDegrees(-yaw));
        ms.pushPose();
        ms.translate(-0.5, 0, -0.5);
        mr.renderModel(ms.last(), buffer.getBuffer(RenderType.cutout()), null, VoltajePartials.DRON_CUERPO.get(), 1f, 1f, 1f,
                light, OverlayTexture.NO_OVERLAY);
        for (int i = 0; i < ROTORES.length; i++) {
            ms.pushPose();
            ms.translate(ROTORES[i][0] / 16f, 0, ROTORES[i][1] / 16f);
            ms.mulPose(Axis.YP.rotationDegrees((i % 2 == 0 ? 1 : -1) * t * 47f));
            ms.translate(-0.5, 0, -0.5);
            mr.renderModel(ms.last(), buffer.getBuffer(RenderType.cutout()), null, VoltajePartials.DRON_HELICE.get(), 1f, 1f, 1f,
                    light, OverlayTexture.NO_OVERLAY);
            ms.popPose();
        }
        ms.popPose();
        ItemStack carga = dron.getCarga();
        if (!carga.isEmpty()) {
            ms.translate(0, -0.18, 0);
            ms.scale(0.6f, 0.6f, 0.6f);
            Minecraft.getInstance().getItemRenderer().renderStatic(carga, ItemDisplayContext.GROUND, light,
                    OverlayTexture.NO_OVERLAY, ms, buffer, dron.level(), dron.getId());
        }
        ms.popPose();
        super.render(dron, yaw, pt, ms, buffer, light);
    }

    @Override
    public ResourceLocation getTextureLocation(DronEntity dron) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
