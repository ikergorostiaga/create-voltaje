package com.voltaje.espacio.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.espacio.cohete.CoheteLunarEntity;
import com.voltaje.espacio.cohete.CoheteMarcianoEntity;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** El cohete marciano: siete tramos, cuatro patas, y los dos propulsores de los lados, que se sueltan y caen dando vueltas. */
public class CoheteMarcianoRenderer extends EntityRenderer<CoheteMarcianoEntity> {

    /** Las alturas de cada tramo, en píxeles (las mismas que en herramientas/texturas/arte_espacio4.py). */
    private static final int DEPOSITO = 24, TANQUE = 28, BODEGA = 108, CABINA = 132, PUNTA = 172;
    /** A cuánto del centro van los propulsores, y lo que tardan en desaparecer cayendo. */
    private static final float LADO = 34 / 16f;
    private static final int CAEN = 160;

    public CoheteMarcianoRenderer(EntityRendererProvider.Context context) {
        super(context);
        shadowRadius = 2;
    }

    @Override
    public void render(CoheteMarcianoEntity e, float yaw, float pt, PoseStack ms, MultiBufferSource buffer, int luz) {
        float t = e.ticks + pt, reloj = e.tickCount + pt, p = CoheteRenderer.potencia(e, t), tiembla = CoheteRenderer.temblor(e, t);
        ms.pushPose();
        ms.mulPose(Axis.YP.rotationDegrees(-yaw));
        ms.translate(Mth.sin(reloj * 7.1f) * tiembla, 0, Mth.sin(reloj * 8.3f + 1) * tiembla);

        CoheteRenderer.tramo(EspacioPartials.MARTE_MOTORES, 0, ms, buffer, luz);
        for (int i = 0; i < 3; i++)
            CoheteRenderer.tramo(i == 1 ? EspacioPartials.MARTE_DEPOSITO_LOGO : EspacioPartials.MARTE_DEPOSITO, DEPOSITO + TANQUE * i, ms, buffer, luz);
        CoheteRenderer.tramo(EspacioPartials.MARTE_BODEGA, BODEGA, ms, buffer, luz);
        // la cabina empieza en y = -8, y la punta en y = -16
        CoheteRenderer.tramo(EspacioPartials.MARTE_CABINA, CABINA + 8, ms, buffer, luz);
        CoheteRenderer.tramo(EspacioPartials.MARTE_PUNTA, PUNTA + 16, ms, buffer, luz);
        for (int i = 0; i < 4; i++)
            CoheteRenderer.pata(EspacioPartials.MARTE_PATA, 45 + 90 * i, 23, 21, 28, CoheteRenderer.patas(e, t), ms, buffer, luz);
        for (int i = 0; i < 2; i++) {
            ms.pushPose();
            ms.mulPose(Axis.YP.rotationDegrees(180 * i));
            ms.translate(0, 2 / 16f, 0);
            Dibujo.poner(EspacioPartials.MARTE_ALETA, ms, buffer, luz, 8, 0, -18);
            ms.popPose();
        }
        propulsores(e, t, reloj, pt, p, ms, buffer, luz);
        for (int i = 0; i < 4; i++)
            CoheteRenderer.llama(ms, buffer, (i % 2 * 2 - 1) * 9 / 16.0, 0, (i / 2 * 2 - 1) * 9 / 16.0, 1.5f, p, reloj, i);
        CoheteRenderer.resplandor(ms, buffer, 0, -0.4, 0, 1.7f, p, reloj);
        ms.pushPose();
        ms.translate(0, (CABINA + 8) / 16f, 0);
        Dibujo.cristal(EspacioPartials.MARTE_CRISTAL, ms, buffer, luz, 8, 0, 8);
        ms.popPose();
        ms.popPose();
        super.render(e, yaw, pt, ms, buffer, luz);
    }

    private static void propulsores(CoheteMarcianoEntity e, float t, float reloj, float pt, float p, PoseStack ms, MultiBufferSource buffer, int luz) {
        float cae = e.estado() == CoheteLunarEntity.SUBIENDO ? t - CoheteMarcianoEntity.SUELTA : -1;
        boolean sueltos = cae > 0 && e.acoplados == CoheteMarcianoEntity.ACOPLA;
        if (sueltos ? cae > CAEN : !e.conPropulsores() || e.acoplados <= 0)
            return;
        // los nuevos suben desde la plataforma hasta su sitio
        float f = Mth.clamp((e.acoplados + (e.acoplados < CoheteMarcianoEntity.ACOPLA ? pt : 0)) / CoheteMarcianoEntity.ACOPLA, 0, 1);
        float falta = 1 - f * f * (3 - 2 * f);
        for (int i = 0; i < 2; i++) {
            ms.pushPose();
            ms.mulPose(Axis.YP.rotationDegrees(180 * i));
            if (sueltos) {
                // se quedan atrás, se abren hacia fuera y van volcando
                ms.translate(LADO + 0.045 * cae + 0.0004 * cae * cae, 2 / 16f - 0.018 * cae * cae, 0);
                ms.translate(0, 4, 0);
                ms.mulPose(Axis.ZP.rotationDegrees(-0.012f * cae * cae));
                ms.mulPose(Axis.YP.rotationDegrees(0.8f * cae));
                ms.translate(0, -4, 0);
            } else
                ms.translate(LADO, 2 / 16f - 8.7 * falta, 0);
            CoheteRenderer.tramo(EspacioPartials.MARTE_PROPULSOR_BASE, 0, ms, buffer, luz);
            for (int k = 0; k < 3; k++)
                CoheteRenderer.tramo(EspacioPartials.MARTE_PROPULSOR, 26 + 28 * k, ms, buffer, luz);
            CoheteRenderer.tramo(EspacioPartials.MARTE_PROPULSOR_PUNTA, 110, ms, buffer, luz);
            CoheteRenderer.tramo(EspacioPartials.MARTE_ANCLAJE, 28, ms, buffer, luz);
            CoheteRenderer.tramo(EspacioPartials.MARTE_ANCLAJE, 94, ms, buffer, luz);
            // al soltarse se les acaba el fuego poco a poco
            float q = sueltos ? Math.max(0, 1 - cae / 25) : e.estado() == CoheteLunarEntity.BAJANDO ? 0 : p;
            CoheteRenderer.llama(ms, buffer, 0, 0.05, 0, 2.1f, q, reloj, 6 + i);
            CoheteRenderer.resplandor(ms, buffer, 0, -0.3, 0, 1.2f, q, reloj + 9 * i);
            ms.popPose();
        }
    }

    @Override
    public ResourceLocation getTextureLocation(CoheteMarcianoEntity e) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
