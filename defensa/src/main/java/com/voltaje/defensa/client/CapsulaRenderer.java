package com.voltaje.defensa.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.defensa.capsula.CapsulaEntity;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** La cápsula rodando; al parar se pone de pie y parpadea cada vez más deprisa. */
public class CapsulaRenderer extends EntityRenderer<CapsulaEntity> {

    public CapsulaRenderer(EntityRendererProvider.Context context) {
        super(context);
        shadowRadius = 0.25f;
    }

    @Override
    public void render(CapsulaEntity e, float yaw, float pt, PoseStack ms, MultiBufferSource buffer, int luz) {
        float t = e.cuenta() > 0 ? e.cuenta() + pt : 0;
        ms.pushPose();
        ms.translate(0, 0.3, 0);
        ms.pushPose();
        ms.mulPose(Axis.YP.rotationDegrees(-e.getYRot()));
        if (t == 0)
            ms.mulPose(Axis.XP.rotationDegrees(Mth.lerp(pt, e.giroAntes, e.giro)));
        ms.translate(-0.5, -0.5, -0.5);
        Dibujo.modelo(DefensaPartials.CAPSULA, ms, buffer, luz);
        ms.popPose();
        float late = t == 0 ? 0.35f : 0.5f + 0.5f * Mth.sin(t * t * 0.03f);
        ms.translate(0, 0.32, 0);
        ms.mulPose(entityRenderDispatcher.cameraOrientation());
        Luz.cruz(buffer.getBuffer(Luz.BRILLO), ms.last().pose(), 0.5f, 0.2f, 0.9f, 1f, 0.9f * late);
        ms.popPose();
        super.render(e, yaw, pt, ms, buffer, luz);
    }

    @Override
    public ResourceLocation getTextureLocation(CapsulaEntity e) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
