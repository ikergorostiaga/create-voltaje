package com.voltaje.enjambre.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;
import com.voltaje.enjambre.colmena.CorazonBlockEntity;
import com.voltaje.enjambre.colmena.ReinaEntity;
import com.voltaje.enjambre.colmena.RivalEntity;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;

/** El corazón rival: late dentro de una garra. Al despertar, la garra se abre y la reina se forma encima, pieza a pieza. */
public class CorazonRenderer extends SafeBlockEntityRenderer<CorazonBlockEntity> {


    public CorazonRenderer(BlockEntityRendererProvider.Context c) {
    }

    @Override
    protected void renderSafe(CorazonBlockEntity be, float pt, PoseStack ms, MultiBufferSource b, int luz, int tapa) {
        int l = be.isVirtual() || be.getLevel() == null ? LightTexture.FULL_BRIGHT : LevelRenderer.getLightColor(be.getLevel(), be.getBlockPos().above());
        float t = be.ticks + pt, sale = be.despierta > 0 ? Mth.clamp((be.despierta + pt) / CorazonBlockEntity.SALE, 0, 1) : 0;
        boolean late = be.late(), nuestro = be.nuestro(), vacio = be.vacio() && !nuestro;
        int rojo = nuestro ? be.color : RivalEntity.ROJO;
        float lr = (rojo >> 16 & 255) / 255f, lg = (rojo >> 8 & 255) / 255f, lb = (rojo & 255) / 255f;
        // dos golpes seguidos y una pausa, como un corazón de verdad
        float q = Mth.frac(t * (sale > 0 ? 0.07f : 0.032f)), golpe = late ? Math.max(pico(q, 0.1f), 0.7f * pico(q, 0.3f)) : 0, abre = vacio ? 1 : (float) Mth.smoothstep(Mth.clamp(sale * 2.2f, 0, 1)), vivo = late ? 1 : 0.25f;
        int fuego = Celulas.mezcla(Celulas.entre(rojo, nuestro ? 0xFFFFFF : 0xFFC080, 0.5f * golpe), late ? 0.75f + 0.25f * golpe : 0.3f);
        ms.pushPose();
        ms.translate(0.5, 0, 0.5);
        if (sale > 0)
            ms.translate(0.03 * Math.sin(t * 2.3), 0, 0.03 * Math.cos(t * 2.9));
        PoseStack.Pose p = ms.last();
        VertexConsumer vc = b.getBuffer(Celulas.tipo());
        // la garra
        for (int i = 0; i < 9; i++) {
            float a = i * Mth.TWO_PI / 9, h = 2.7f + 0.5f * (i % 2);
            NidoRenderer.curva(vc, p, a, 1.5f, 0, 2.15f + 0.5f * abre, h * 0.65f, 0.55f + 1.7f * abre, h * (1 - 0.18f * abre), 9, 0.3f, 0.05f, late ? rojo : 0x402020, t, l, i);
        }
        // las raíces
        for (int i = 0; i < 7; i++) {
            float a = i * Mth.TWO_PI / 7 + 0.3f;
            NidoRenderer.curva(vc, p, a, 0.5f, 0.7f, 1.6f, 0.75f, 2.7f + 0.5f * Celulas.azar(i, 2), 0.02f, 7, 0.26f, 0.12f, late ? rojo : 0x402020, t, l, i + 30);
        }
        if (!vacio) {
            // el corazón: dos lóbulos de piezas que se hinchan con cada latido y se deshacen al despertar
            float y = 1.75f, g = 1 + 0.13f * golpe;
            for (int i = 0; i < 130; i++) {
                float v = 1 - 2 * (i + 0.5f) / 130, r = Mth.sqrt(1 - v * v), a = i * 2.39996f, x = Mth.cos(a) * r, z = Mth.sin(a) * r;
                float ax = x * 0.62f * (0.72f + 0.32f * v), ay = v * 0.72f + 0.17f * Math.abs(x) * (v > 0 ? 1 : 0.2f), az = z * 0.48f * (0.75f + 0.3f * v), s = 0.2f + 0.05f * Celulas.azar(i, 1);
                if (sale > 0) {
                    float e = a + t * 0.25f, lejos = 0.8f + 1.5f * Celulas.azar(i, 2);
                    ax = Mth.lerp(sale, ax, Mth.cos(e) * lejos);
                    ay = Mth.lerp(sale, ay, -0.6f + 4 * Celulas.azar(i, 3));
                    az = Mth.lerp(sale, az, Mth.sin(e) * lejos);
                    s *= 1 - 0.5f * sale;
                }
                boolean luce = i % 4 == 0;
                Celulas.caja(vc, p, ax * g, y + ay * g, az * g, s / 2, s / 2, s / 2, a * 0.3f, 0.2f * v, (luce ? Celulas.LUZ : Celulas.METAL) + i % (luce ? 4 : 8), luce ? fuego : Celulas.mezcla(nuestro ? 0xA8B8C4 : late ? 0xC8908A : 0x807878, 0.7f + 0.3f * Celulas.azar(i, 4)), luce && late ? LightTexture.FULL_BRIGHT : l, OverlayTexture.NO_OVERLAY);
            }
            // las arterias que lo sujetan
            for (int i = 0; i < 3; i++) {
                float a = i * 2.1f + 0.4f;
                Celulas.palo(vc, p, Mth.cos(a) * 0.2f, y + 0.6f, Mth.sin(a) * 0.2f, Mth.cos(a) * 0.75f, y + 1.05f - 0.3f * sale, Mth.sin(a) * 0.75f, 0.16f, 0.16f, Celulas.METAL + i, Celulas.mezcla(nuestro ? 0xA8B8C4 : 0xC8908A, vivo), l, OverlayTexture.NO_OVERLAY);
            }
        }
        if (late) {
            ms.pushPose();
            ms.translate(0, 1.7, 0);
            LuzEnjambre.cruz(b.getBuffer(LuzEnjambre.BRILLO), ms.last().pose(), 1.5f + 0.6f * golpe + 1.6f * sale, lr, lg, lb, vacio ? 0.25f : 0.4f + 0.35f * golpe);
            ms.popPose();
            ms.pushPose();
            ms.translate(0, 0.06, 0);
            float o = Mth.frac(q + 0.9f);
            LuzEnjambre.aro(b.getBuffer(LuzEnjambre.ONDA), ms.last().pose(), 0.6f + 3.8f * o, lr, lg, lb, 0.55f * (1 - o) * (vacio ? 0.4f : 1));
            ms.popPose();
        }
        if (sale > 0.3f) {
            // la reina se va juntando encima
            ms.translate(0, 1.1, 0);
            ReinaRenderer.dibuja(ms, b, l, OverlayTexture.NO_OVERLAY, t, 0, 0, ReinaEntity.NADA, 0, 1, 1 - (float) Mth.smoothstep((sale - 0.3f) / 0.7f), false, 0, 0);
        }
        ms.popPose();
    }

    private static float pico(float q, float en) {
        return Math.max(0, 1 - Math.abs(q - en) * 9);
    }

    @Override
    public int getViewDistance() {
        return 128;
    }

    @Override
    public AABB getRenderBoundingBox(CorazonBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(4, 6, 4);
    }
}
