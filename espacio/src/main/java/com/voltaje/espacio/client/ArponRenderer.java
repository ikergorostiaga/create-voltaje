package com.voltaje.espacio.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.espacio.europa.ArponEntity;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** El arpón volando: el hierro apuntando hacia donde va y la punta, echando chispas. */
public class ArponRenderer extends EntityRenderer<ArponEntity> {

    public ArponRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(ArponEntity e, float yaw, float pt, PoseStack ms, MultiBufferSource buffer, int luz) {
        float t = e.tickCount + pt;
        ms.pushPose();
        ms.translate(0, e.getBbHeight() / 2, 0);
        // las flechas del juego guardan el giro así: +z es hacia donde van
        ms.mulPose(Axis.YP.rotationDegrees(Mth.rotLerp(pt, e.yRotO, e.getYRot())));
        ms.mulPose(Axis.XP.rotationDegrees(-Mth.lerp(pt, e.xRotO, e.getXRot())));
        Dibujo.poner(EspacioPartials.ARPON, ms, buffer, luz);
        ms.translate(0, 0, 0.45);
        Luz.cruz(buffer.getBuffer(Luz.BRILLO), ms.last().pose(), 0.32f + 0.12f * Mth.sin(t * 2.7f), 0.35f, 0.85f, 1, 0.9f);
        Luz.cruz(buffer.getBuffer(Luz.BRILLO), ms.last().pose(), 0.13f, 0.9f, 1, 1, 1);
        ms.popPose();
        super.render(e, yaw, pt, ms, buffer, luz);
    }

    @Override
    public ResourceLocation getTextureLocation(ArponEntity e) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
