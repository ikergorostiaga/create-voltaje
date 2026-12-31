package com.voltaje.feria.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.feria.VoltajeFeria;
import com.voltaje.feria.carrera.BolidoEntity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** El bólido: el morro con su alerón, el chasis, las cuatro ruedas (las de delante giran con el volante), el número y el casco del piloto. */
public class BolidoRenderer extends EntityRenderer<BolidoEntity> {

    private static final float RUEDA = 5.8f / 16, ANCHO = 12.6f / 16, DELANTE = 21.5f / 16, DETRAS = -19 / 16f;

    public BolidoRenderer(EntityRendererProvider.Context c) {
        super(c);
        shadowRadius = 1.1f;
    }

    @Override
    public void render(BolidoEntity e, float yaw, float pt, PoseStack ms, MultiBufferSource b, int luz) {
        ms.pushPose();
        ms.mulPose(Axis.YP.rotationDegrees(-yaw));
        ms.mulPose(Axis.XP.rotationDegrees(-Mth.lerp(pt, e.morroAntes, e.morro)));
        ms.mulPose(Axis.ZP.rotationDegrees(Mth.lerp(pt, e.ladeoAntes, e.ladeo)));
        float volante = Mth.lerp(pt, e.volanteAntes, e.volante), rodado = Mth.lerp(pt, e.rodadoAntes, e.rodado);
        dibujar(ms, b, luz, FeriaPartials.tinte(e.color()), e.dorsal(), volante, rodado);
        // el casco de los rivales; el de los jugadores no, que se vería por dentro
        if (e.rival() && e.isVehicle()) {
            ms.pushPose();
            ms.translate(0, 0.82, -0.15);
            ms.mulPose(Axis.YP.rotationDegrees(-volante * 0.6f));
            FeriaPartials.tinte(FeriaPartials.CASCO, ms, b, luz, FeriaPartials.tinte((e.color() + 4) % 16));
            ms.popPose();
        }
        if (e.isVehicle() && !(b instanceof Velo)) {
            // la luz roja de atrás, y la llama del turbo
            var vc = b.getBuffer(Luz.BRILLO);
            ms.pushPose();
            ms.translate(0, 6.2 / 16, -29.6 / 16);
            Luz.cruz(vc, ms.last().pose(), 0.22f, 1, 0.12f, 0.08f, (e.tickCount / 3) % 2 == 0 ? 0.9f : 0.35f);
            ms.popPose();
            if (e.turbo())
                for (int k = -1; k <= 1; k += 2) {
                    ms.pushPose();
                    ms.translate(k * 2.2 / 16, 7.6 / 16, -24 / 16f - 0.1);
                    float t = 0.3f + 0.12f * Mth.sin((e.tickCount + pt) * 2.3f + k);
                    ms.scale(0.7f, 0.7f, 2.2f);
                    Luz.cruz(vc, ms.last().pose(), t, 0.4f, 0.65f, 1, 1);
                    ms.popPose();
                }
        }
        ms.popPose();
        super.render(e, yaw, pt, ms, b, luz);
    }

    /** Con +z hacia delante y el suelo en y = 0. */
    static void dibujar(PoseStack ms, MultiBufferSource b, int luz, int color, int dorsal, float volante, float rodado) {
        FeriaPartials.tinte(FeriaPartials.CHASIS, ms, b, luz, color);
        ms.pushPose();
        ms.translate(0, 0, 22 / 16.0);
        FeriaPartials.tinte(FeriaPartials.MORRO_BOLIDO, ms, b, luz, color);
        ms.popPose();
        ms.pushPose();
        ms.translate(0, 0, -22 / 16.0);
        FeriaPartials.tinte(FeriaPartials.ALERON, ms, b, luz, color);
        ms.popPose();
        for (int i = 0; i < 4; i++) {
            boolean del = i < 2;
            int lado = i % 2 == 0 ? 1 : -1;
            ms.pushPose();
            ms.translate(lado * ANCHO, RUEDA, del ? DELANTE : DETRAS);
            if (del)
                ms.mulPose(Axis.YP.rotationDegrees(-volante));
            if (lado < 0)
                ms.mulPose(Axis.YP.rotationDegrees(180));
            ms.mulPose(Axis.XP.rotationDegrees(lado * rodado));
            FeriaPartials.poner(FeriaPartials.RUEDA, ms, b, luz);
            ms.popPose();
        }
        ms.pushPose();
        ms.translate(0, 11 / 16.0, 7.4 / 16);
        ms.mulPose(Axis.XP.rotationDegrees(-62));
        ms.mulPose(Axis.YP.rotationDegrees(-volante * 2.6f));
        ms.scale(0.8f, 0.8f, 0.8f);
        FeriaPartials.poner(FeriaPartials.VOLANTE, ms, b, luz);
        ms.popPose();
        // el número: en el morro y a los dos lados de la toma de aire
        String n = String.valueOf(dorsal);
        ms.pushPose();
        ms.translate(0, 9.62 / 16, 18.6 / 16);
        ms.mulPose(Axis.XP.rotationDegrees(-90 + 7));
        ms.mulPose(Axis.ZP.rotationDegrees(180));
        Letrero.poner(ms, b, n, 0.026f, 0.3f, 0xFF10141C, luz);
        ms.popPose();
        for (int k = -1; k <= 1; k += 2) {
            ms.pushPose();
            ms.translate(k * 2.56 / 16, 12.6 / 16, -12 / 16.0);
            ms.mulPose(Axis.YP.rotationDegrees(k * 90));
            Letrero.poner(ms, b, n, 0.028f, 0.36f, 0xFF10141C, luz);
            ms.popPose();
        }
    }

    @Override
    protected boolean shouldShowName(BolidoEntity e) {
        return e.hasCustomName() && Minecraft.getInstance().crosshairPickEntity == e;
    }

    @Override
    public ResourceLocation getTextureLocation(BolidoEntity e) {
        return VoltajeFeria.rl("textures/entity/via.png");
    }
}
