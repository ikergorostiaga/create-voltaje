package com.voltaje.espacio.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.espacio.EspacioBlocks;
import com.voltaje.espacio.venus.PedruscoEntity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;

/** Una piedra al rojo que da vueltas por el aire, con su resplandor. */
public class PedruscoRenderer extends EntityRenderer<PedruscoEntity> {

    public PedruscoRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(PedruscoEntity e, float yaw, float pt, PoseStack ms, MultiBufferSource buffer, int luz) {
        float t = e.tickCount + pt;
        ms.pushPose();
        ms.translate(0, 0.55, 0);
        Luz.cruz(buffer.getBuffer(Luz.BRILLO), ms.last().pose(), 1.9f, 1, 0.42f, 0.08f, 0.6f);
        ms.mulPose(Axis.YP.rotationDegrees(t * 11 + e.getId() * 40));
        ms.mulPose(Axis.XP.rotationDegrees(t * 17));
        // tres cubos cruzados, para que no se vea tan cuadrada
        for (int i = 0; i < 3; i++) {
            ms.pushPose();
            ms.mulPose(Axis.of(new org.joml.Vector3f(i == 0 ? 1 : 0.3f, i == 1 ? 1 : 0.2f, i == 2 ? 1 : 0.4f).normalize()).rotationDegrees(i * 47));
            float s = 1.12f - i * 0.12f;
            ms.scale(s, s, s);
            ms.translate(-0.5, -0.5, -0.5);
            Minecraft.getInstance().getBlockRenderer().renderSingleBlock(EspacioBlocks.ROCA_CUARTEADA.getDefaultState(), ms, buffer, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
            ms.popPose();
        }
        ms.popPose();
        super.render(e, yaw, pt, ms, buffer, luz);
    }

    @Override
    public ResourceLocation getTextureLocation(PedruscoEntity e) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
