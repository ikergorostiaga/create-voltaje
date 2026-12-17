package com.voltaje.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.vehiculo.PatineteEntity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;

/** Dibuja el patinete (con las ruedas girando según la velocidad). */
public class PatineteRenderer extends EntityRenderer<PatineteEntity> {

    /** Centro de cada rueda en píxeles (z delante y detrás), a 2 píxeles del suelo. El modelo de la rueda está en z = 8. */
    private static final float[] RUEDAS_Z = { 2.5f, 13.5f };

    public PatineteRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.35f;
    }

    @Override
    public void render(PatineteEntity p, float yaw, float pt, PoseStack ms, MultiBufferSource buffer, int light) {
        var mr = Minecraft.getInstance().getBlockRenderer().getModelRenderer();
        var vc = buffer.getBuffer(RenderType.cutout());
        ms.pushPose();
        ms.mulPose(Axis.YP.rotationDegrees(-yaw));
        ms.translate(-0.5, 0, -0.5);
        mr.renderModel(ms.last(), vc, null, VoltajePartials.PATINETE.get(), 1f, 1f, 1f, light, OverlayTexture.NO_OVERLAY);
        float giro = (p.tickCount + pt) * p.getVelocidad() * 60f;
        for (float z : RUEDAS_Z) {
            ms.pushPose();
            ms.translate(0.5, 2 / 16f, z / 16f);
            ms.mulPose(Axis.XP.rotationDegrees(giro));
            ms.translate(-0.5, -2 / 16f, -0.5);
            mr.renderModel(ms.last(), vc, null, VoltajePartials.PATINETE_RUEDA.get(), 1f, 1f, 1f, light, OverlayTexture.NO_OVERLAY);
            ms.popPose();
        }
        ms.popPose();
        super.render(p, yaw, pt, ms, buffer, light);
    }

    @Override
    public ResourceLocation getTextureLocation(PatineteEntity p) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
