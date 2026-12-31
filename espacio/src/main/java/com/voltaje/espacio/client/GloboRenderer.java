package com.voltaje.espacio.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.espacio.venus.GloboEntity;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** El globo: la cesta, el quemador con su llama y la lona, de ocho gajos, que se hincha y se ilumina por dentro. */
public class GloboRenderer extends EntityRenderer<GloboEntity> {

    /** Dónde empieza la lona, y lo que se agranda su modelo. */
    private static final float BOCA = 2.75f, ESCALA = 2;

    public GloboRenderer(EntityRendererProvider.Context context) {
        super(context);
        shadowRadius = 2;
    }

    @Override
    public void render(GloboEntity g, float yaw, float pt, PoseStack ms, MultiBufferSource buffer, int luz) {
        float t = g.tickCount + pt, h = Mth.lerp(pt, g.hinchadoAntes, g.hinchado), f = Mth.lerp(pt, g.fuegoAntes, g.fuego);
        float lx = Mth.lerp(pt, g.ladeoXAntes, g.ladeoX), lz = Mth.lerp(pt, g.ladeoZAntes, g.ladeoZ);
        ms.pushPose();
        ms.mulPose(Axis.YP.rotationDegrees(-yaw));
        // todo cuelga de la lona: la cesta se balancea por debajo
        ms.translate(0, 7, 0);
        ms.mulPose(Axis.XP.rotationDegrees(lx));
        ms.mulPose(Axis.ZP.rotationDegrees(lz));
        ms.translate(0, -7, 0);
        Dibujo.poner(EspacioPartials.GLOBO_CESTA, ms, buffer, luz, 8, -8, 8);
        if (f > 0.02f) {
            ms.pushPose();
            ms.translate(0, 2.35, 0);
            // la llama de Luz va hacia abajo: se le da la vuelta
            ms.mulPose(Axis.XP.rotationDegrees(180));
            Luz.llama(buffer.getBuffer(Luz.LLAMA), ms.last().pose(), 0.42f, 1.9f * f, t, 1, 0.62f, 0.2f, f);
            Luz.cruz(buffer.getBuffer(Luz.BRILLO), ms.last().pose(), 0.9f * f, 1, 0.6f, 0.2f, 0.8f * f);
            ms.popPose();
        }
        // la lona brilla con el quemador encendido
        int bloque = Math.max(LightTexture.block(luz), Math.round(11 * f)), claro = LightTexture.pack(bloque, LightTexture.sky(luz));
        float ancho = 0.86f + 0.14f * h + 0.008f * Mth.sin(t * 0.13f), alto = 0.90f + 0.10f * h;
        ms.translate(0, BOCA, 0);
        ms.scale(ancho * ESCALA, alto * ESCALA, ancho * ESCALA);
        for (int i = 0; i < 8; i++) {
            ms.pushPose();
            ms.mulPose(Axis.YP.rotationDegrees(i * 45));
            Dibujo.poner(i % 2 == 0 ? EspacioPartials.GLOBO_GAJO : EspacioPartials.GLOBO_GAJO_2, ms, buffer, claro, 8, -8, 8);
            ms.popPose();
        }
        ms.popPose();
        super.render(g, yaw, pt, ms, buffer, luz);
    }

    @Override
    public ResourceLocation getTextureLocation(GloboEntity g) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
