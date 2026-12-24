package com.voltaje.espacio.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.espacio.carga.CoheteCargaEntity;
import com.voltaje.espacio.cohete.CoheteLunarEntity;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** El cohete de carga: cuatro tramos, las patas, y las aletas de rejilla, que abre para frenar al bajar. */
public class CoheteCargaRenderer extends EntityRenderer<CoheteCargaEntity> {

    /** Las alturas de cada tramo, en píxeles (las mismas que en herramientas/texturas/arte_espacio4.py). */
    private static final int BODEGA = 20, PILOTO = 52, PUNTA = 76, ALETAS = 72;

    public CoheteCargaRenderer(EntityRendererProvider.Context context) {
        super(context);
        shadowRadius = 1.2f;
    }

    @Override
    public void render(CoheteCargaEntity e, float yaw, float pt, PoseStack ms, MultiBufferSource buffer, int luz) {
        float t = e.ticks + pt, reloj = e.tickCount + pt, p = CoheteRenderer.potencia(e, t), tiembla = CoheteRenderer.temblor(e, t);
        ms.pushPose();
        ms.mulPose(Axis.YP.rotationDegrees(-yaw));
        ms.translate(Mth.sin(reloj * 7.1f) * tiembla, 0, Mth.sin(reloj * 8.3f + 1) * tiembla);
        CoheteRenderer.tramo(EspacioPartials.CARGA_MOTOR, 0, ms, buffer, luz);
        CoheteRenderer.tramo(EspacioPartials.CARGA_BODEGA, BODEGA, ms, buffer, luz);
        CoheteRenderer.tramo(EspacioPartials.CARGA_PILOTO, PILOTO, ms, buffer, luz);
        CoheteRenderer.tramo(EspacioPartials.CARGA_PUNTA, PUNTA, ms, buffer, luz);
        // recién posado, las aletas se recogen despacio
        float aletas = e.estado() == CoheteLunarEntity.BAJANDO ? Mth.clamp(t / 25, 0, 1) : 0;
        for (int i = 0; i < 4; i++) {
            CoheteRenderer.pata(EspacioPartials.COHETE_PATA, 45 + 90 * i, 20, 13.5f, 22, CoheteRenderer.patas(e, t), ms, buffer, luz);
            ms.pushPose();
            ms.mulPose(Axis.YP.rotationDegrees(45 + 90 * i));
            ms.translate(0, ALETAS / 16f, 13.4f / 16);
            // bajando corrigen el rumbo
            ms.mulPose(Axis.XP.rotationDegrees(-88 * (1 - aletas)));
            ms.mulPose(Axis.ZP.rotationDegrees(aletas * 14 * Mth.sin(reloj * 0.13f + i * 2)));
            Dibujo.poner(EspacioPartials.CARGA_ALETA, ms, buffer, luz, 8, 8, 7);
            ms.popPose();
        }
        CoheteRenderer.llama(ms, buffer, 0, 0, 0, 1.7f, p, reloj, 0);
        CoheteRenderer.resplandor(ms, buffer, 0, -0.3, 0, 0.9f, p, reloj);
        ms.popPose();
        super.render(e, yaw, pt, ms, buffer, luz);
    }

    @Override
    public ResourceLocation getTextureLocation(CoheteCargaEntity e) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
