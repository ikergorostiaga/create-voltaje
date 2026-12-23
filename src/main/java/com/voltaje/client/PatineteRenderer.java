package com.voltaje.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.voltaje.vehiculo.PatineteEntity;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;

/** Dibuja el patinete: la tabla con la rueda de atrás y, girando con la dirección, el manillar con la de delante. */
public class PatineteRenderer extends EntityRenderer<PatineteEntity> {

    /** Dónde está el eje de cada rueda (en bloques, desde el centro del modelo) y lo que se inclina el manillar hacia atrás. */
    private static final float EJE = 3 / 16f, DETRAS = -3 / 16f, DELANTE = 18 / 16f, INCLINACION = -12f;

    public PatineteRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.35f;
    }

    @Override
    public void render(PatineteEntity p, float yaw, float pt, PoseStack ms, MultiBufferSource buffer, int light) {
        VertexConsumer vc = buffer.getBuffer(RenderType.cutout());
        float giro = p.getGiroRuedas(pt);
        ms.pushPose();
        ms.mulPose(Axis.YP.rotationDegrees(-yaw));
        ms.translate(-0.5, 0, -0.5);
        pieza(VoltajePartials.PATINETE, ms, vc, light);

        ms.pushPose();
        ms.translate(0.5, EJE, DETRAS);
        rueda(giro, ms, vc, light);
        ms.popPose();

        ms.pushPose();
        ms.translate(0.5, EJE, DELANTE);
        ms.mulPose(Axis.XP.rotationDegrees(INCLINACION));
        ms.mulPose(Axis.YP.rotationDegrees(-p.getDireccion(pt)));
        ms.pushPose();
        ms.translate(-0.5, -EJE, -0.5);
        pieza(VoltajePartials.PATINETE_MANILLAR, ms, vc, light);
        ms.popPose();
        rueda(giro, ms, vc, light);
        ms.popPose();

        ms.popPose();
        super.render(p, yaw, pt, ms, buffer, light);
    }

    private static void rueda(float giro, PoseStack ms, VertexConsumer vc, int light) {
        ms.mulPose(Axis.XP.rotation(giro));
        ms.translate(-0.5, -EJE, -0.5);
        pieza(VoltajePartials.PATINETE_RUEDA, ms, vc, light);
    }

    private static void pieza(PartialModel m, PoseStack ms, VertexConsumer vc, int light) {
        Minecraft.getInstance().getBlockRenderer().getModelRenderer().renderModel(ms.last(), vc, null, m.get(), 1f, 1f, 1f, light,
                OverlayTexture.NO_OVERLAY);
    }

    @Override
    public ResourceLocation getTextureLocation(PatineteEntity p) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
