package com.voltaje.client;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.voltaje.vehiculo.CocheEntity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

/**
 * Dibuja el coche (modelo de bloque de 2,5 x 1,5 bloques) con las ruedas girando y, si está oscuro, los haces
 * de luz de los faros.
 */
public class CocheRenderer extends EntityRenderer<CocheEntity> {

    /** Centro de cada rueda en píxeles del modelo: x (izquierda/derecha) y z (detrás/delante). */
    private static final float[][] RUEDAS = { { -3.5f, -9f }, { 19.5f, -9f }, { -3.5f, 25f }, { 19.5f, 25f } };

    public CocheRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.9f;
    }

    @Override
    public void render(CocheEntity c, float yaw, float pt, PoseStack ms, MultiBufferSource buffer, int light) {
        var mr = Minecraft.getInstance().getBlockRenderer().getModelRenderer();
        VertexConsumer vc = buffer.getBuffer(RenderType.cutout());
        ms.pushPose();
        ms.mulPose(Axis.YP.rotationDegrees(-yaw));
        ms.translate(-0.5, 0, -0.5);
        mr.renderModel(ms.last(), vc, null, VoltajePartials.COCHE.get(), 1f, 1f, 1f, light, OverlayTexture.NO_OVERLAY);
        float giro = (c.tickCount + pt) * c.getVelocidad() * 45f;
        for (float[] r : RUEDAS) {
            ms.pushPose();
            ms.translate(r[0] / 16f, 4 / 16f, r[1] / 16f);
            ms.mulPose(Axis.XP.rotationDegrees(giro));
            ms.translate(-0.5, -0.5, -0.5);
            mr.renderModel(ms.last(), vc, null, VoltajePartials.COCHE_RUEDA.get(), 1f, 1f, 1f, light, OverlayTexture.NO_OVERLAY);
            ms.popPose();
        }
        if (c.faros()) {
            // dos haces de luz que salen de los faros (delante = +z en el modelo)
            VertexConsumer l = buffer.getBuffer(RenderType.lightning());
            Matrix4f m = ms.last().pose();
            for (float x : new float[] { -1f / 16f, 17f / 16f }) {
                Vec3 a = new Vec3(x, 9 / 16f, 29.5f / 16f);
                Efectos.rayo(l, m, a, a.add(0, -0.25, 3.5), 0.18f, 1f, 0.97f, 0.8f, 0.10f);
                Efectos.rayo(l, m, a, a.add(0, -0.1, 1.2), 0.08f, 1f, 1f, 0.9f, 0.25f);
            }
        }
        ms.popPose();
        super.render(c, yaw, pt, ms, buffer, light);
    }

    @Override
    public ResourceLocation getTextureLocation(CocheEntity c) {
        return TextureAtlas.LOCATION_BLOCKS;
    }

    @Override
    protected int getBlockLightLevel(CocheEntity c, net.minecraft.core.BlockPos pos) {
        return c.faros() ? 15 : super.getBlockLightLevel(c, pos);
    }

    static int luzFaros() {
        return LightTexture.FULL_BRIGHT;
    }
}
