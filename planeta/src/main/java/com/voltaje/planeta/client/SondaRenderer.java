package com.voltaje.planeta.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.planeta.item.SondaEntity;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class SondaRenderer extends EntityRenderer<SondaEntity> {

    public SondaRenderer(EntityRendererProvider.Context c) {
        super(c);
        shadowRadius = 0.5f;
    }

    @Override
    public void render(SondaEntity e, float yaw, float pt, PoseStack ms, MultiBufferSource b, int luz) {
        float g = Mth.lerp(pt, e.giroAntes, e.giro);
        ms.pushPose();
        ms.translate(0, 0.5, 0);
        ms.mulPose(Axis.YP.rotationDegrees(-yaw + g));
        ms.mulPose(Axis.XP.rotationDegrees(g * 0.6f));
        PlanetaPartials.poner(PlanetaPartials.SONDA, ms, b, luz, 8, 8, 8);
        ms.popPose();
        super.render(e, yaw, pt, ms, b, luz);
    }

    @Override
    public ResourceLocation getTextureLocation(SondaEntity e) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
