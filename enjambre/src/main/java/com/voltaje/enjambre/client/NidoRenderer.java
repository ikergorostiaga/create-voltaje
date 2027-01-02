package com.voltaje.enjambre.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;
import com.voltaje.enjambre.nido.NidoBlockEntity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;

/** El nido: unas costillas que guardan la masa, tentáculos con bulbos al segundo nivel y, al tercero, una aguja trenzada con anillos. Crece a la vista. */
public class NidoRenderer extends SafeBlockEntityRenderer<NidoBlockEntity> {

    public NidoRenderer(BlockEntityRendererProvider.Context c) {
    }

    @Override
    protected void renderSafe(NidoBlockEntity be, float pt, PoseStack ms, MultiBufferSource b, int luz, int tapa) {
        int l = be.isVirtual() || be.getLevel() == null ? LightTexture.FULL_BRIGHT : LevelRenderer.getLightColor(be.getLevel(), be.getBlockPos().above());
        dibuja(be, pt, ms, b, l);
    }

    /** El nido con esa luz, esté en el mundo o encima de la base andante. */
    static void dibuja(NidoBlockEntity be, float pt, PoseStack ms, MultiBufferSource b, int l) {
        float t = be.ticks + pt, n = be.isVirtual() ? be.nivel : Mth.lerp(pt, be.crecidoAntes, be.crecido);
        float uno = crece(n, 0), dos = crece(n, 1), tres = crece(n, 2), late = 0.5f + 0.5f * Mth.sin(t * (be.trabaja() ? 0.24f : 0.09f)), lleno = Mth.clamp(be.masa / be.cabe(), 0, 1);
        int c = be.color;
        ms.pushPose();
        ms.translate(0.5, 0, 0.5);
        PoseStack.Pose p = ms.last();
        VertexConsumer vc = b.getBuffer(Celulas.tipo());
        // el montón de la base
        for (int i = 0; i < 54; i++) {
            float a = i * 2.39996f, r = 0.55f + 0.75f * Celulas.azar(i, 1) * uno, s = (0.16f + 0.16f * Celulas.azar(i, 2)) * (1.25f - 0.45f * r) * uno, y = 0.42f * (1.3f - r) * Celulas.azar(i, 3);
            boolean luce = i % 9 == 2;
            Celulas.caja(vc, p, Mth.cos(a) * r, Math.max(0.03f, y), Mth.sin(a) * r, s / 2, s / 2, s / 2, a, 0.2f, (luce ? Celulas.LUZ : Celulas.METAL) + i % (luce ? 4 : 8), luce ? Celulas.mezcla(c, 0.5f + 0.5f * Mth.sin(t * 0.1f + i)) : Celulas.mezcla(0xFFFFFF, 0.65f + 0.35f * Celulas.azar(i, 4)),
                    luce ? LightTexture.FULL_BRIGHT : l, OverlayTexture.NO_OVERLAY);
        }
        // las costillas
        for (int i = 0; i < 8; i++) {
            float a = i * Mth.TWO_PI / 8 + 0.2f, h = (1.45f + 0.25f * (i % 2)) * uno, resp = 0.05f * late;
            curva(vc, p, a, 1.12f, 0, 1.35f + resp, h * 0.75f, 0.42f + resp, h, 7, 0.2f * uno, 0.05f, c, t, l, i);
        }
        // tentáculos con un bulbo en la punta
        if (dos > 0)
            for (int i = 0; i < 5; i++) {
                float a = i * Mth.TWO_PI / 5 + 0.5f, h = (2.1f + 0.5f * (i % 2)) * dos, m = 0.16f * Mth.sin(t * 0.05f + i * 1.9f);
                curva(vc, p, a + m * 0.3f, 1.9f, 0, 2.35f + m, h * 0.9f, 1.65f + m, h, 9, 0.24f * dos, 0.09f, c, t, l, i + 20);
                float x = Mth.sin(a + m * 0.3f) * (1.65f + m), z = Mth.cos(a + m * 0.3f) * (1.65f + m), s = (0.13f + 0.03f * Mth.sin(t * 0.12f + i)) * dos;
                Celulas.caja(vc, p, x, h + 0.12f, z, s, s, s, t * 0.03f, 0.6f, Celulas.LUZ + 4, Celulas.entre(c, 0xFFFFFF, 0.3f), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
                for (int k = 0; k < 4; k++)
                    Celulas.palo(vc, p, x, h - 0.02f, z, x + Mth.cos(k * 1.571f + t * 0.01f) * 0.17f * dos, h + 0.24f * dos, z + Mth.sin(k * 1.571f + t * 0.01f) * 0.17f * dos, 0.045f * dos, 0.06f * dos, Celulas.METAL + k, 0xFFFFFFFF, l, OverlayTexture.NO_OVERLAY);
            }
        // la aguja: tres hebras trenzadas
        if (tres > 0) {
            float alto = 4.6f * tres;
            for (int h = 0; h < 3; h++) {
                float ax = 0, ay = 0, az = 0;
                for (int i = 0; i <= 18; i++) {
                    float q = i / 18f, a = h * Mth.TWO_PI / 3 + q * 7.5f + 0.06f * Mth.sin(t * 0.04f), r = 0.78f * (1 - q) * (1 - 0.5f * q) + 0.09f, x = Mth.cos(a) * r, y = 0.25f + q * alto, z = Mth.sin(a) * r, g = 0.24f * (1 - 0.72f * q);
                    if (i > 0) {
                        Celulas.palo(vc, p, ax, ay, az, x, y, z, g, g, Celulas.METAL + (i + h) % 8, Celulas.mezcla(0xFFFFFF, 0.8f + 0.2f * (i % 2)), l, OverlayTexture.NO_OVERLAY);
                        float pulso = Mth.clamp(1 - Math.abs(Mth.frac(t * 0.022f + h / 3f) * 1.3f - q) * 6, 0, 1);
                        Celulas.palo(vc, p, ax * 1.16f, ay, az * 1.16f, x * 1.16f, y, z * 1.16f, 0.05f, 0.05f, Celulas.LUZ + 4, Celulas.entre(Celulas.mezcla(c, 0.45f), 0xFFFFFF, pulso * 0.7f), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
                    }
                    ax = x;
                    ay = y;
                    az = z;
                }
            }
            for (int k = 0; k < 2; k++) {
                float y = 0.25f + alto * (0.58f + 0.24f * k) + 0.1f * Mth.sin(t * 0.06f + k), r = 1.05f - 0.4f * k;
                for (int i = 0; i < 26; i++) {
                    float a = i * Mth.TWO_PI / 26 + t * (k == 0 ? 0.03f : -0.045f);
                    boolean luce = i % 3 == 0;
                    Celulas.caja(vc, p, Mth.cos(a) * r, y + 0.13f * Mth.sin(a + t * 0.03f), Mth.sin(a) * r, 0.045f * tres, 0.03f * tres, 0.09f * tres, -a, 0, (luce ? Celulas.LUZ : Celulas.METAL) + i % 4, luce ? 0xFF000000 | c : 0xFFFFFFFF, luce ? LightTexture.FULL_BRIGHT : l, OverlayTexture.NO_OVERLAY);
                }
            }
        }
        float cuatro = crece(n, 3), cinco = crece(n, 4);
        if (cuatro > 0) {
            Obras.Obra o = EdificioRenderer.obra(t, 1, c);
            Anatomia.cielo(null);
            Corte.nido(vc, ms, l, t, cuatro, cinco, o);
            EdificioRenderer.luces(ms, b, o);
            vc = b.getBuffer(Celulas.tipo());
        }
        // la masa que guarda: un remolino más gordo cuanta más hay, y el núcleo
        float y = 1.12f * uno + 0.04f * Mth.sin(t * 0.07f), nu = (0.15f + 0.04f * late) * uno;
        Celulas.caja(vc, p, 0, y, 0, nu, nu, nu, t * 0.03f, t * 0.021f, Celulas.LUZ + 4, Celulas.entre(c, 0xFFFFFF, 0.25f + 0.25f * late), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        int cuantas = 20 + (int) (110 * lleno);
        for (int i = 0; i < cuantas; i++) {
            float a = i * 2.39996f + t * (0.02f + 0.04f * Celulas.azar(i, 5)), r = (0.26f + 0.3f * Celulas.azar(i, 6)) * uno, dy = (Celulas.azar(i, 7) - 0.5f) * (0.35f + 0.75f * lleno);
            boolean luce = i % 6 == 0;
            Celulas.cubo(vc, p, Mth.cos(a) * r, y + dy, Mth.sin(a) * r, 0.05f + 0.06f * Celulas.azar(i, 8), (luce ? Celulas.LUZ : Celulas.METAL) + i % 4, luce ? Celulas.mezcla(c, 0.9f) : 0xFFFFFFFF, luce ? LightTexture.FULL_BRIGHT : l);
        }
        float r = (c >> 16 & 255) / 255f, g = (c >> 8 & 255) / 255f, a = (c & 255) / 255f;
        ItemStack s = be.trabaja() ? be.dentro() : ItemStack.EMPTY;
        if (!s.isEmpty()) {
            // lo que está deshaciendo baja dando vueltas hacia el núcleo
            float q = Mth.clamp((be.avance + pt) / be.tarda(), 0, 1);
            ms.pushPose();
            ms.translate(Mth.cos(t * 0.15f) * 0.5f * (1 - q), y + 0.75f * (1 - q), Mth.sin(t * 0.15f) * 0.5f * (1 - q));
            ms.mulPose(Axis.YP.rotation(t * 0.2f));
            float k = 0.55f * (1 - 0.7f * q);
            ms.scale(k, k, k);
            Minecraft.getInstance().getItemRenderer().renderStatic(s, ItemDisplayContext.FIXED, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, ms, b, be.getLevel(), 0);
            ms.popPose();
        }
        ms.translate(0, y, 0);
        LuzEnjambre.cruz(b.getBuffer(LuzEnjambre.BRILLO), ms.last().pose(), (0.8f + 0.2f * late + 0.3f * lleno) * uno, r, g, a, 0.4f + 0.3f * lleno);
        if (tres > 0) {
            ms.translate(0, 0.3 + 4.6 * tres - y, 0);
            LuzEnjambre.cruz(b.getBuffer(LuzEnjambre.BRILLO), ms.last().pose(), (0.7f + 0.2f * late) * tres, r, g, a, 0.6f);
        }
        ms.popPose();
    }

    private static float crece(float n, int desde) {
        float q = Mth.clamp(n - desde, 0, 1);
        return q * q * (3 - 2 * q);
    }

    /** Una pieza curva que sale del suelo: del radio r0, pasando cerca de r1 a la altura h1, hasta r2 a la altura h2; con una vena de luz por fuera. */
    static void curva(VertexConsumer vc, PoseStack.Pose p, float ang, float r0, float h0, float r1, float h1, float r2, float h2, int tramos, float gordo, float punta, int color, float t, int luz, int n) {
        float s = Mth.sin(ang), c = Mth.cos(ang), ar = r0, ah = h0;
        for (int i = 1; i <= tramos; i++) {
            float q = (float) i / tramos, r = (1 - q) * (1 - q) * r0 + 2 * q * (1 - q) * r1 + q * q * r2, h = (1 - q) * (1 - q) * h0 + 2 * q * (1 - q) * h1 + q * q * h2, g = Mth.lerp(q, gordo, punta);
            Celulas.palo(vc, p, s * ar, ah, c * ar, s * r, h, c * r, g, g * 1.25f, Celulas.METAL + (i + n) % 8, Celulas.mezcla(0xFFFFFF, 0.78f + 0.22f * (i % 2)), luz, OverlayTexture.NO_OVERLAY);
            float pulso = Mth.clamp(1 - Math.abs(Mth.frac(t * 0.018f + n * 0.21f) * 1.4f - 0.2f - q) * 5, 0, 1), f = g * 0.62f;
            Celulas.palo(vc, p, s * (ar + f), ah + f * 0.3f, c * (ar + f), s * (r + f), h + f * 0.3f, c * (r + f), g * 0.3f, g * 0.3f, Celulas.LUZ + 4, Celulas.entre(Celulas.mezcla(color, 0.5f), 0xFFFFFF, pulso * 0.6f), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
            ar = r;
            ah = h;
        }
    }

    @Override
    public int getViewDistance() {
        return 128;
    }

    @Override
    public AABB getRenderBoundingBox(NidoBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(4, 9, 4);
    }
}
