package com.voltaje.heroe.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.voltaje.heroe.VoltajeHeroe;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.texture.OverlayTexture;

/** Los modelos sueltos que se dibujan aparte de su bloque: los brazos de la plataforma, la maleta, el meteorito, el avión y lo que gira en la central. */
public final class HeroePartials {

    public static final PartialModel MISIL = parte("misil"), MALETA = parte("maleta"), HOMBRO = parte("brazo_hombro"), BRAZO = parte("brazo_tramo"), ANTEBRAZO = parte("brazo_antebrazo"), PINZA = parte("brazo_pinza"),
            ANTENA = parte("central_antena"), SIRENA = parte("central_sirena"), PUERTA = parte("vitrina_puerta"), METEORITO = parte("meteorito"), GRIETAS = parte("meteorito_grietas"), MORRO = parte("avion_morro"),
            MEDIO = parte("avion_medio"), COLA = parte("avion_cola"), ALA_D = parte("avion_ala_d"), ALA_I = parte("avion_ala_i"), HELICE = parte("avion_turbina");

    private HeroePartials() {
    }

    private static PartialModel parte(String nombre) {
        return PartialModel.of(VoltajeHeroe.rl("block/" + nombre));
    }

    /** Se llama al arrancar el juego: Flywheel tiene que conocerlos antes de cargar los modelos. */
    public static void init() {
    }

    static void poner(PartialModel p, PoseStack ms, MultiBufferSource b, int luz) {
        dibujar(p, ms, b, Sheets.cutoutBlockSheet(), luz, 0xFFFFFF);
    }

    /** Con el centro del modelo (8, 8, 8) en el origen. */
    static void centrado(PartialModel p, PoseStack ms, MultiBufferSource b, int luz, int color) {
        ms.pushPose();
        ms.translate(0, -0.5, 0);
        dibujar(p, ms, b, Sheets.cutoutBlockSheet(), luz, color);
        ms.popPose();
    }

    static void dibujar(PartialModel p, PoseStack ms, MultiBufferSource b, RenderType tipo, int luz, int color) {
        ms.pushPose();
        ms.translate(-0.5, 0, -0.5);
        Minecraft.getInstance().getBlockRenderer().getModelRenderer().renderModel(ms.last(), b.getBuffer(tipo), null, p.get(), (color >> 16 & 255) / 255f, (color >> 8 & 255) / 255f, (color & 255) / 255f, luz,
                OverlayTexture.NO_OVERLAY);
        ms.popPose();
    }
}
