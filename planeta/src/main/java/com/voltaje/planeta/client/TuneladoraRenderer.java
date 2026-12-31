package com.voltaje.planeta.client;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.voltaje.planeta.VoltajePlaneta;
import com.voltaje.planeta.centro.TuneladoraEntity;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** La Tuneladora: el casco, la broca que gira, las orugas eslabón a eslabón, los faros y el paracaídas. */
public class TuneladoraRenderer extends EntityRenderer<TuneladoraEntity> {

    private static final RenderType TELA = RenderType.entityCutoutNoCull(VoltajePlaneta.rl("textures/entity/paracaidas.png"));
    /** Las medidas de arte_centro.py, en píxeles desde el centro de la máquina. */
    private static final float EJE = -6.5f, MORRO = 22, OX = 19.6f, OY = -15.7f, ATRAS = -14.6f, DELANTE = 13.6f, RAD = 6.9f, LARGO = DELANTE - ATRAS, VUELTA = 2 * LARGO + Mth.TWO_PI * RAD;
    private static final int ESLABONES = 26, GAJOS = 12, AROS = 5;

    public TuneladoraRenderer(EntityRendererProvider.Context context) {
        super(context);
        shadowRadius = 1.7f;
    }

    @Override
    public void render(TuneladoraEntity e, float yaw, float pt, PoseStack ms, MultiBufferSource buffer, int luz) {
        float t = e.tickCount + pt, pitch = Mth.lerp(pt, e.xRotO, e.getXRot()), tela = Mth.lerp(pt, e.telaAntes, e.tela);
        if (tela > 0.02f)
            paracaidas(ms, buffer, luz, tela, t, -yaw);
        ms.pushPose();
        ms.mulPose(Axis.YP.rotationDegrees(-yaw));
        ms.translate(0, TuneladoraEntity.CENTRO, 0);
        ms.mulPose(Axis.XP.rotationDegrees(pitch));
        // mordiendo roca tiembla entera, y con el motor en marcha un poco
        float tiembla = e.muerde() && e.gas() ? 0.022f : e.faros() ? 0.004f : 0;
        ms.translate(Mth.sin(t * 5.3f) * tiembla, Mth.sin(t * 7.1f) * tiembla, 0);
        PlanetaPartials.centrada(PlanetaPartials.TUNELADORA, ms, buffer, luz);
        ms.pushPose();
        ms.translate(0, EJE / 16, MORRO / 16);
        ms.mulPose(Axis.ZP.rotationDegrees(Mth.lerp(pt, e.brocaAntes, e.broca)));
        if (e.carbonado())
            ms.scale(1.55f, 1.55f, 1.3f);
        PlanetaPartials.centrada(e.carbonado() ? PlanetaPartials.BROCA_CARBONADO : PlanetaPartials.BROCA, ms, buffer, luz);
        ms.popPose();
        orugas(ms, buffer, luz, Mth.lerp(pt, e.cadenaAntes, e.cadena) * 16);
        if (e.faros())
            focos(ms, buffer);
        PlanetaPartials.cristal(PlanetaPartials.TUNELADORA_CRISTAL, ms, buffer, luz);
        ms.popPose();
        super.render(e, yaw, pt, ms, buffer, luz);
    }

    /** andado: lo que ha avanzado, en píxeles. Los eslabones de abajo se quedan quietos en el suelo mientras la máquina pasa. */
    private static void orugas(PoseStack ms, MultiBufferSource buffer, int luz, float andado) {
        for (int lado = -1; lado <= 1; lado += 2) {
            for (float z : new float[] { ATRAS, DELANTE }) {
                ms.pushPose();
                ms.translate(lado * OX / 16, OY / 16, z / 16);
                ms.mulPose(Axis.XP.rotation(andado / RAD));
                PlanetaPartials.centrada(PlanetaPartials.RUEDA, ms, buffer, luz);
                ms.popPose();
            }
            for (int i = 0; i < ESLABONES; i++) {
                float d = Mth.positiveModulo(i * VUELTA / ESLABONES + andado, VUELTA), y, z, g;
                if (d < LARGO) {
                    y = OY - RAD;
                    z = DELANTE - d;
                    g = 0;
                } else if (d < LARGO + Mth.PI * RAD) {
                    g = (d - LARGO) / RAD;
                    y = OY - RAD * Mth.cos(g);
                    z = ATRAS - RAD * Mth.sin(g);
                } else if (d < 2 * LARGO + Mth.PI * RAD) {
                    y = OY + RAD;
                    z = ATRAS + d - LARGO - Mth.PI * RAD;
                    g = Mth.PI;
                } else {
                    float a = (d - 2 * LARGO - Mth.PI * RAD) / RAD;
                    y = OY + RAD * Mth.cos(a);
                    z = DELANTE + RAD * Mth.sin(a);
                    g = Mth.PI + a;
                }
                ms.pushPose();
                ms.translate(lado * OX / 16, y / 16, z / 16);
                ms.mulPose(Axis.XP.rotation(g));
                PlanetaPartials.centrada(PlanetaPartials.ESLABON, ms, buffer, luz);
                ms.popPose();
            }
        }
    }

    private static void focos(PoseStack ms, MultiBufferSource buffer) {
        VertexConsumer vc = buffer.getBuffer(Luz.BRILLO);
        float[][] donde = { { 8.7f, 22.2f, 9.8f, 0.24f }, { 12.6f, 10.4f, 18, 0.3f } };
        for (int lado = -1; lado <= 1; lado += 2)
            for (float[] f : donde) {
                ms.pushPose();
                ms.translate(lado * f[0] / 16, f[1] / 16, f[2] / 16);
                Luz.cruz(vc, ms.last().pose(), f[3], 1, 0.92f, 0.7f, 0.9f);
                Matrix4f m = ms.last().pose();
                // el haz: tres láminas cruzadas que se abren y se apagan
                for (int hoja = 0; hoja < 3; hoja++) {
                    float c = Mth.cos(hoja * 1.0472f), s = Mth.sin(hoja * 1.0472f);
                    for (int i = 0; i < 5; i++)
                        for (int k = 0; k < 4; k++) {
                            float w = (i + (k == 1 || k == 2 ? 1 : 0)) / 5f, u = k < 2 ? -1 : 1, a = 0.13f * (1 - w) * (1 - w), r = 0.1f + w * 1.4f;
                            vc.addVertex(m, u * r * c, u * r * s, w * 7).setUv((u + 1) / 2, 0.5f).setColor(a, a * 0.92f, a * 0.7f, 1);
                        }
                }
                ms.popPose();
            }
    }

    /** Una cúpula de doce gajos naranjas y blancos, con sus cuerdas. Se hincha al abrirse y se balancea. */
    private static void paracaidas(PoseStack ms, MultiBufferSource buffer, int luz, float abre, float t, float giro) {
        VertexConsumer vc = buffer.getBuffer(TELA);
        ms.pushPose();
        ms.translate(0, 2.9, 0);
        ms.mulPose(Axis.YP.rotationDegrees(giro));
        ms.mulPose(Axis.ZP.rotationDegrees(Mth.sin(t * 0.07f) * 4 * abre));
        ms.mulPose(Axis.XP.rotationDegrees(Mth.cos(t * 0.053f) * 3 * abre));
        PoseStack.Pose p = ms.last();
        float ancho = 4.6f * abre * abre, alto = 2.1f * (0.4f + 0.6f * abre), sube = 5.6f * abre;
        for (int g = 0; g < GAJOS; g++) {
            float a0 = g * Mth.TWO_PI / GAJOS, a1 = (g + 1) * Mth.TWO_PI / GAJOS, u0 = g % 2 == 0 ? 0 : 0.5f;
            for (int i = 0; i < AROS; i++) {
                float b0 = i * Mth.HALF_PI * 1.08f / AROS, b1 = (i + 1) * Mth.HALF_PI * 1.08f / AROS;
                // el borde late con el aire
                float r0 = Mth.sin(b0) * ancho * (1 + 0.02f * Mth.sin(t * 0.5f + g * 2) * i), r1 = Mth.sin(b1) * ancho * (1 + 0.02f * Mth.sin(t * 0.5f + g * 2) * (i + 1));
                float y0 = sube + Mth.cos(b0) * alto, y1 = sube + Mth.cos(b1) * alto;
                pico(vc, p, Mth.cos(a0) * r0, y0, Mth.sin(a0) * r0, u0, i / (float) AROS, luz);
                pico(vc, p, Mth.cos(a0) * r1, y1, Mth.sin(a0) * r1, u0, (i + 1) / (float) AROS, luz);
                pico(vc, p, Mth.cos(a1) * r1, y1, Mth.sin(a1) * r1, u0 + 0.5f, (i + 1) / (float) AROS, luz);
                pico(vc, p, Mth.cos(a1) * r0, y0, Mth.sin(a1) * r0, u0 + 0.5f, i / (float) AROS, luz);
            }
            // la cuerda, desde el techo de la cabina hasta el borde
            float bx = Mth.cos(a0) * ancho, bz = Mth.sin(a0) * ancho, q = 0.025f, lx = -Mth.sin(a0) * q, lz = Mth.cos(a0) * q, ax = Mth.cos(a0) * 0.6f, az = Mth.sin(a0) * 0.5f;
            pico(vc, p, ax - lx, 0, az - lz, 0.7f, 0.1f, luz);
            pico(vc, p, ax + lx, 0, az + lz, 0.72f, 0.1f, luz);
            pico(vc, p, bx + lx, sube, bz + lz, 0.72f, 0.12f, luz);
            pico(vc, p, bx - lx, sube, bz - lz, 0.7f, 0.12f, luz);
        }
        ms.popPose();
    }

    private static void pico(VertexConsumer vc, PoseStack.Pose p, float x, float y, float z, float u, float v, int luz) {
        vc.addVertex(p, x, y, z).setColor(-1).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(luz).setNormal(p, 0, 1, 0);
    }

    @Override
    protected int getBlockLightLevel(TuneladoraEntity e, BlockPos pos) {
        return e.faros() ? Math.max(11, super.getBlockLightLevel(e, pos)) : super.getBlockLightLevel(e, pos);
    }

    @Override
    public ResourceLocation getTextureLocation(TuneladoraEntity e) {
        return VoltajePlaneta.rl("textures/luz/brillo.png");
    }
}
