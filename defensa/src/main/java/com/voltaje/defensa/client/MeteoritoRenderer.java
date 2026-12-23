package com.voltaje.defensa.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.defensa.nucleo.MeteoritoEntity;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

/** Una roca al rojo que cae dando vueltas, con su cola de fuego. */
public class MeteoritoRenderer extends EntityRenderer<MeteoritoEntity> {

    public MeteoritoRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(MeteoritoEntity e, float yaw, float pt, PoseStack ms, MultiBufferSource buffer, int luz) {
        float t = e.tickCount + pt;
        Vec3 cola = e.getDeltaMovement().normalize().scale(-1);
        ms.pushPose();
        ms.translate(0, 0.5, 0);
        for (int i = 0; i < 6; i++) {
            ms.pushPose();
            Vec3 p = cola.scale(i * 1.1);
            ms.translate(p.x, p.y, p.z);
            ms.mulPose(entityRenderDispatcher.cameraOrientation());
            float f = 1 - i / 6f;
            Luz.cruz(buffer.getBuffer(Luz.BRILLO), ms.last().pose(), 2.6f * f, 1f, 0.45f, 0.1f, 0.75f * f);
            if (i == 0)
                Luz.cruz(buffer.getBuffer(Luz.BRILLO), ms.last().pose(), 1.4f, 1f, 0.95f, 0.7f, 1f);
            ms.popPose();
        }
        Dibujo.rayo(buffer.getBuffer(RenderType.lightning()), ms.last().pose(), Vec3.ZERO, cola.scale(9), 0.16f, 1f, 0.5f, 0.12f, 0.45f);
        ms.mulPose(Axis.YP.rotationDegrees(t * 13));
        ms.mulPose(Axis.XP.rotationDegrees(t * 21));
        PiezasRenderer.pieza(DefensaPartials.METEORITO, ms, buffer, LightTexture.FULL_BRIGHT, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY);
        ms.popPose();
        super.render(e, yaw, pt, ms, buffer, luz);
    }

    @Override
    public ResourceLocation getTextureLocation(MeteoritoEntity e) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
