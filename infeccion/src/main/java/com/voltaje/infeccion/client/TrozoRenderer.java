package com.voltaje.infeccion.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.infeccion.bicho.TrozoEntity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;

/** El pedazo de suelo que tira el mutante: unos cuantos bloques apelotonados, dando vueltas. */
public class TrozoRenderer extends EntityRenderer<TrozoEntity> {

    private static final float[][] SITIOS = { { 0, 0, 0, 1 }, { 0.42f, 0.2f, 0.15f, 0.62f }, { -0.36f, -0.22f, 0.25f, 0.7f }, { 0.1f, -0.35f, -0.38f, 0.6f }, { -0.2f, 0.42f, -0.2f, 0.55f } };

    public TrozoRenderer(EntityRendererProvider.Context c) {
        super(c);
        shadowRadius = 0.7f;
    }

    @Override
    public void render(TrozoEntity e, float yaw, float pt, PoseStack ms, MultiBufferSource b, int luz) {
        BlockState st = e.bloque();
        float t = e.tickCount + pt;
        ms.pushPose();
        ms.translate(0, 0.5, 0);
        ms.mulPose(Axis.YP.rotationDegrees(-e.getYRot()));
        ms.mulPose(Axis.XP.rotationDegrees(t * 14));
        for (float[] s : SITIOS) {
            ms.pushPose();
            ms.translate(s[0], s[1], s[2]);
            ms.mulPose(Axis.ZP.rotationDegrees(s[0] * 90 + s[1] * 50));
            ms.scale(s[3], s[3], s[3]);
            ms.translate(-0.5, -0.5, -0.5);
            Minecraft.getInstance().getBlockRenderer().renderSingleBlock(st, ms, b, luz, OverlayTexture.NO_OVERLAY);
            ms.popPose();
        }
        ms.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(TrozoEntity e) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
