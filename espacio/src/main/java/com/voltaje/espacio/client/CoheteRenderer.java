package com.voltaje.espacio.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.espacio.cohete.CoheteLunarEntity;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** El cohete: cuatro tramos uno encima de otro, las aletas, las patas que se pliegan en vuelo y la llamarada de los motores. */
public class CoheteRenderer extends EntityRenderer<CoheteLunarEntity> {

    /** Las alturas de cada tramo, en píxeles (las mismas que en herramientas/texturas/arte_espacio.py). */
    private static final int DEPOSITO = 20, TANQUE = 28, CABINA = 76, PUNTA = 116;

    public CoheteRenderer(EntityRendererProvider.Context context) {
        super(context);
        shadowRadius = 1.3f;
    }

    @Override
    public void render(CoheteLunarEntity e, float yaw, float pt, PoseStack ms, MultiBufferSource buffer, int luz) {
        float t = e.ticks + pt, reloj = e.tickCount + pt;
        ms.pushPose();
        ms.mulPose(Axis.YP.rotationDegrees(-yaw));
        // tiembla al encender los motores
        float tiembla = temblor(e, t);
        ms.translate(Mth.sin(reloj * 7.1f) * tiembla, 0, Mth.sin(reloj * 8.3f + 1) * tiembla);

        tramo(EspacioPartials.COHETE_MOTORES, 0, ms, buffer, luz);
        tramo(EspacioPartials.COHETE_DEPOSITO, DEPOSITO, ms, buffer, luz);
        tramo(EspacioPartials.COHETE_DEPOSITO, DEPOSITO + TANQUE, ms, buffer, luz);
        // la cabina mide 40 píxeles: su modelo empieza en y = -8
        tramo(EspacioPartials.COHETE_CABINA, CABINA + 8, ms, buffer, luz);
        tramo(EspacioPartials.COHETE_PUNTA, PUNTA, ms, buffer, luz);
        for (int i = 0; i < 4; i++) {
            ms.pushPose();
            ms.mulPose(Axis.YP.rotationDegrees(45 + 90 * i));
            Dibujo.poner(EspacioPartials.COHETE_ALETA, ms, buffer, luz, 8, 0, -12);
            ms.popPose();
            pata(EspacioPartials.COHETE_PATA, 90 * i, 20, 14.5f, 22, patas(e, t), ms, buffer, luz);
        }
        llama(e, t, reloj, ms, buffer);
        ms.pushPose();
        ms.translate(0, (CABINA + 8) / 16f, 0);
        Dibujo.cristal(EspacioPartials.COHETE_CRISTAL, ms, buffer, luz, 8, 0, 8);
        ms.popPose();
        ms.popPose();
        super.render(e, yaw, pt, ms, buffer, luz);
    }

    /** Una pata: abierta en el suelo y pegada al cuerpo volando. Gira a esa altura y a esa distancia del centro, en píxeles. */
    static void pata(PartialModel modelo, float lado, float alto, float lejos, float pivote, float abierta, PoseStack ms, MultiBufferSource buffer, int luz) {
        ms.pushPose();
        ms.mulPose(Axis.YP.rotationDegrees(lado));
        ms.translate(0, alto / 16, lejos / 16);
        ms.mulPose(Axis.XP.rotationDegrees(-35 - 145 * (1 - abierta)));
        Dibujo.poner(modelo, ms, buffer, luz, 8, pivote, 8);
        ms.popPose();
    }

    /** Lo que tiembla al encender los motores. */
    static float temblor(CoheteLunarEntity e, float t) {
        return e.estado() == CoheteLunarEntity.CUENTA ? Mth.clamp((t - 60) / 40, 0, 1) * 0.02f : e.estado() == CoheteLunarEntity.SUBIENDO ? 0.02f * Math.max(0, 1 - t / 120) : 0;
    }

    static void tramo(PartialModel modelo, int y, PoseStack ms, MultiBufferSource buffer, int luz) {
        ms.pushPose();
        ms.translate(0, y / 16f, 0);
        Dibujo.poner(modelo, ms, buffer, luz, 8, 0, 8);
        ms.popPose();
    }

    /** 1: patas abiertas. 0: plegadas. */
    static float patas(CoheteLunarEntity e, float t) {
        return switch (e.estado()) {
            case CoheteLunarEntity.SUBIENDO -> 1 - Mth.clamp((t - 45) / 40, 0, 1);
            case CoheteLunarEntity.BAJANDO -> Mth.clamp((t - 30) / 40, 0, 1);
            default -> 1;
        };
    }

    /** Lo fuerte que van los motores, de 0 a 1. */
    static float potencia(CoheteLunarEntity e, float t) {
        return switch (e.estado()) {
            case CoheteLunarEntity.CUENTA -> Mth.clamp((t - 70) / 30, 0, 1) * 0.5f;
            case CoheteLunarEntity.SUBIENDO -> Mth.clamp(0.5f + t / 20, 0, 1);
            case CoheteLunarEntity.BAJANDO -> Mth.clamp((t - 15) / 25, 0, 1) * 0.7f;
            default -> 0;
        };
    }

    private static void llama(CoheteLunarEntity e, float t, float reloj, PoseStack ms, MultiBufferSource buffer) {
        float p = potencia(e, t);
        // cuatro toberas pequeñas y la grande del centro
        for (int i = 0; i < 5; i++) {
            double a = Math.PI / 4 + i * Math.PI / 2, r = i == 4 ? 0 : 8.5 / 16;
            llama(ms, buffer, Math.cos(a) * r, i == 4 ? 0 : 0.08, Math.sin(a) * r, i == 4 ? 1.35f : 0.8f, p, reloj, i);
        }
        resplandor(ms, buffer, 0, -0.3, 0, 1, p, reloj);
    }

    /** La llamarada de una tobera: por fuera naranja, luego amarilla y el corazón azulado. */
    static void llama(PoseStack ms, MultiBufferSource buffer, double x, double y, double z, float f, float p, float reloj, int i) {
        if (p <= 0.01f)
            return;
        var vc = buffer.getBuffer(Luz.LLAMA);
        ms.pushPose();
        ms.translate(x, y, z);
        Luz.llama(vc, ms.last().pose(), 0.62f * f * p, 5.6f * f * p, reloj + i * 3, 1, 0.42f, 0.12f, 0.8f);
        Luz.llama(vc, ms.last().pose(), 0.34f * f * p, 3.7f * f * p, reloj * 1.3f + i * 5, 1, 0.85f, 0.45f, 0.9f);
        Luz.llama(vc, ms.last().pose(), 0.16f * f * p, 2.1f * f * p, reloj * 1.7f + i, 0.75f, 0.9f, 1, 1);
        ms.popPose();
    }

    /** El resplandor que hay alrededor del fuego. */
    static void resplandor(PoseStack ms, MultiBufferSource buffer, double x, double y, double z, float f, float p, float reloj) {
        if (p <= 0.01f)
            return;
        ms.pushPose();
        ms.translate(x, y, z);
        var br = buffer.getBuffer(Luz.BRILLO);
        float late = 0.9f + 0.1f * Mth.sin(reloj * 1.9f);
        Luz.cruz(br, ms.last().pose(), 4.2f * f * p * late, 1, 0.5f, 0.15f, 0.55f * p);
        Luz.cruz(br, ms.last().pose(), 1.7f * f * p * late, 1, 0.9f, 0.7f, 0.9f * p);
        ms.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(CoheteLunarEntity e) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
