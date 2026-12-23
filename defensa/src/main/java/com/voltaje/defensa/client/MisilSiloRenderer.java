package com.voltaje.defensa.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.defensa.silo.MisilSiloEntity;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** El misil del silo volando, con el chorro de fuego por detrás. */
public class MisilSiloRenderer extends EntityRenderer<MisilSiloEntity> {

    public MisilSiloRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(MisilSiloEntity e, float yaw, float pt, PoseStack ms, MultiBufferSource buffer, int luz) {
        float t = e.tickCount + pt, f = 1 + 0.15f * Mth.sin(t * 2.3f);
        ms.pushPose();
        if (e.baja()) {
            // cae de punta
            ms.translate(0, 2.6, 0);
            ms.mulPose(Axis.XP.rotationDegrees(180));
        }
        ms.mulPose(Axis.YP.rotationDegrees(t * 4));
        SiloRenderer.misil(e.getTipo(), ms, buffer, luz, OverlayTexture.NO_OVERLAY);
        for (int i = 0; i < 7; i++) {
            ms.pushPose();
            ms.translate(0, -0.1 - i * 0.42, 0);
            float k = (1.5f - i * 0.17f) * f;
            Luz.cruz(buffer.getBuffer(Luz.BRILLO), ms.last().pose(), k, 1f, 0.5f - i * 0.04f, 0.12f, 0.9f - i * 0.1f);
            if (i < 4)
                Luz.cruz(buffer.getBuffer(Luz.BRILLO), ms.last().pose(), k * 0.5f, 1f, 0.95f, 0.7f, 1f - i * 0.2f);
            ms.popPose();
        }
        ms.popPose();
        super.render(e, yaw, pt, ms, buffer, luz);
    }

    @Override
    public ResourceLocation getTextureLocation(MisilSiloEntity e) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
