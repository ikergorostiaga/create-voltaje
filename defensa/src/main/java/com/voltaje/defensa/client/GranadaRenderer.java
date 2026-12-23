package com.voltaje.defensa.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.defensa.granada.GranadaEntity;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Una granada dando vueltas, con su luz que parpadea cada vez más deprisa. */
public class GranadaRenderer extends EntityRenderer<GranadaEntity> {

    public GranadaRenderer(EntityRendererProvider.Context context) {
        super(context);
        shadowRadius = 0.12f;
    }

    @Override
    public void render(GranadaEntity e, float yaw, float pt, PoseStack ms, MultiBufferSource buffer, int luz) {
        float t = e.tickCount + pt;
        ms.pushPose();
        ms.translate(0, 0.16, 0);
        ms.pushPose();
        ms.mulPose(Axis.YP.rotationDegrees(-e.getYRot()));
        ms.mulPose(Axis.XP.rotationDegrees(Mth.lerp(pt, e.giroAntes, e.giro)));
        ms.scale(0.75f, 0.75f, 0.75f);
        ms.translate(-0.5, -0.5, -0.5);
        Dibujo.modelo(switch (e.getTipo()) {
            case EXPLOSIVA -> DefensaPartials.GRANADA_EXPLOSIVA;
            case CONGELANTE -> DefensaPartials.GRANADA_CONGELANTE;
            case ELECTRICA -> DefensaPartials.GRANADA_ELECTRICA;
            case GRAVEDAD -> DefensaPartials.GRANADA_GRAVEDAD;
        }, ms, buffer, Math.max(luz, LightTexture.pack(6, 6)));
        ms.popPose();
        float late = 0.5f + 0.5f * Mth.sin(t * t * 0.022f), r = 1f, g = 0.4f, b = 0.15f;
        switch (e.getTipo()) {
            case CONGELANTE -> {
                r = 0.4f;
                g = 0.85f;
                b = 1f;
            }
            case ELECTRICA -> {
                r = 1f;
                g = 0.9f;
                b = 0.3f;
            }
            case GRAVEDAD -> {
                r = 0.7f;
                g = 0.3f;
                b = 1f;
            }
            default -> {
            }
        }
        ms.mulPose(entityRenderDispatcher.cameraOrientation());
        Luz.cruz(buffer.getBuffer(Luz.BRILLO), ms.last().pose(), 0.4f, r, g, b, 0.8f * late);
        ms.popPose();
        super.render(e, yaw, pt, ms, buffer, luz);
    }

    @Override
    public ResourceLocation getTextureLocation(GranadaEntity e) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
