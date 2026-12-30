package com.voltaje.jurasico.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.jurasico.item.DardoEntity;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** El dardo, con la aguja por delante. */
public class DardoRenderer extends EntityRenderer<DardoEntity> {

    public DardoRenderer(EntityRendererProvider.Context c) {
        super(c);
    }

    @Override
    public void render(DardoEntity e, float yaw, float pt, PoseStack ms, MultiBufferSource b, int luz) {
        var v = e.getDeltaMovement();
        ms.pushPose();
        ms.translate(0, e.getBbHeight() / 2, 0);
        ms.mulPose(Axis.YP.rotationDegrees((float) (Mth.atan2(v.x, v.z) * Mth.RAD_TO_DEG)));
        ms.mulPose(Axis.XP.rotationDegrees((float) (-Mth.atan2(v.y, v.horizontalDistance()) * Mth.RAD_TO_DEG)));
        // el modelo tiene su centro a 8 píxeles de la base
        JurasicoPartials.poner(JurasicoPartials.DARDO, 0, -8, 0, ms, b, luz);
        ms.popPose();
        super.render(e, yaw, pt, ms, b, luz);
    }

    @Override
    public ResourceLocation getTextureLocation(DardoEntity e) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
