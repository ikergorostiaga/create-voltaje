package com.voltaje.client;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.voltaje.vehiculo.LanchaEntity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Dibuja la lancha (casco, consola, parabrisas y motor fueraborda) con la hélice girando cuando avanza. */
public class LanchaRenderer extends EntityRenderer<LanchaEntity> {

    public LanchaRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.8f;
    }

    @Override
    public void render(LanchaEntity l, float yaw, float pt, PoseStack ms, MultiBufferSource buffer, int light) {
        var mr = Minecraft.getInstance().getBlockRenderer().getModelRenderer();
        ms.pushPose();
        ms.mulPose(Axis.YP.rotationDegrees(-yaw));
        // balanceo al recibir golpes, como la barca
        float golpe = l.getHurtTime() - pt;
        float dano = Math.max(0, l.getDamage() - pt);
        if (golpe > 0)
            ms.mulPose(Axis.ZP.rotationDegrees(Mth.sin(golpe) * golpe * dano / 10f * l.getHurtDir()));
        ms.translate(-0.5, 0.05, -0.5);
        VertexConsumer vc = buffer.getBuffer(RenderType.cutout());
        mr.renderModel(ms.last(), vc, null, VoltajePartials.LANCHA.get(), 1f, 1f, 1f, light, OverlayTexture.NO_OVERLAY);

        boolean avanza = l.getEnergia() > 0 && l.getDeltaMovement().horizontalDistanceSqr() > 0.0004;
        float giro = avanza ? (l.tickCount + pt) * 47f : 0f;
        ms.pushPose();
        ms.translate(8 / 16f, -1 / 16f, -10.5f / 16f);
        ms.mulPose(Axis.ZP.rotationDegrees(giro));
        ms.translate(-0.5, -0.5, -0.5);
        mr.renderModel(ms.last(), vc, null, VoltajePartials.LANCHA_HELICE.get(), 1f, 1f, 1f, light, OverlayTexture.NO_OVERLAY);
        ms.popPose();

        // tapa invisible para que no se vea el agua dentro del casco
        if (!l.isUnderWater()) {
            VertexConsumer m = buffer.getBuffer(RenderType.waterMask());
            Matrix4f p = ms.last().pose();
            float x0 = 0 / 16f, x1 = 16 / 16f, z0 = -4 / 16f, z1 = 20 / 16f, y = 7 / 16f;
            m.addVertex(p, x0, y, z0);
            m.addVertex(p, x0, y, z1);
            m.addVertex(p, x1, y, z1);
            m.addVertex(p, x1, y, z0);
            m.addVertex(p, x1, y, z0);
            m.addVertex(p, x1, y, z1);
            m.addVertex(p, x0, y, z1);
            m.addVertex(p, x0, y, z0);
        }
        ms.popPose();
        super.render(l, yaw, pt, ms, buffer, light);
    }

    @Override
    public ResourceLocation getTextureLocation(LanchaEntity l) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
