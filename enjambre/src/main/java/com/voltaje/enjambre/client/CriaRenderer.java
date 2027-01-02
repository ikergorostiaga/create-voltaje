package com.voltaje.enjambre.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.voltaje.enjambre.colmena.RivalEntity;
import com.voltaje.enjambre.ser.CriaEntity;
import com.voltaje.enjambre.ser.HijaEntity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/** Las crías: un puñado de piezas con seis patas de alambre, un ojo y la herramienta de su trabajo. Cuando se hacen nube, las piezas se sueltan. */
public class CriaRenderer extends EntityRenderer<CriaEntity> {

    public CriaRenderer(EntityRendererProvider.Context c) {
        super(c);
        shadowRadius = 0.28f;
    }

    @Override
    public void render(CriaEntity e, float yaw, float pt, PoseStack ms, MultiBufferSource b, int luz) {
        float talla = entera(e, pt, ms, b, luz), t = e.tickCount + pt + e.getId() * 11;
        ItemStack s = e.lleva();
        if (!s.isEmpty()) {
            ms.pushPose();
            ms.translate(0, 0.62 * talla + 0.03 * Mth.sin(t * 0.2f), 0);
            ms.mulPose(Axis.YP.rotationDegrees(t * 3));
            ms.scale(0.8f, 0.8f, 0.8f);
            Minecraft.getInstance().getItemRenderer().renderStatic(s, ItemDisplayContext.GROUND, luz, OverlayTexture.NO_OVERLAY, ms, b, e.level(), e.getId());
            ms.popPose();
        }
        BlockPos q = e.masca();
        if (q != null) {
            // el bloque, cubierto de piezas que se lo van comiendo
            Vec3 o = e.getPosition(pt);
            ms.pushPose();
            ms.translate(q.getX() + 0.5 - o.x, q.getY() - o.y, q.getZ() + 0.5 - o.z);
            EfectosCliente.remolino(b.getBuffer(Celulas.tipo()), ms.last(), 0.68f, 1.05f, 90, 1, t, e.color(), luz);
            ms.popPose();
        }
        super.render(e, yaw, pt, ms, b, luz);
    }

    /** Qué lleva puesto cada una según lo que hace, para {@link Corte#hija}. */
    static int casta(int trabajo) {
        return switch (trabajo) {
            case CriaEntity.LUCHAR -> 2;
            case CriaEntity.MINAR -> 0;
            case CriaEntity.RECOGER -> 4;
            default -> 3;
        };
    }

    /** El cuerpo entero, de una pieza, y las piezas sueltas cuando se hace nube. Devuelve su tamaño. */
    private static float entera(CriaEntity e, float pt, PoseStack ms, MultiBufferSource b, int luz) {
        boolean rival = e instanceof RivalEntity;
        int casta = rival ? 2 : e instanceof HijaEntity h ? h.casta() : casta(e.trabajo());
        float talla = e.getScale() * (rival ? 1.2f : 1), cae = e.deathTime > 0 ? Mth.clamp((e.deathTime + pt) / 12, 0, 1) : 0, suelta = Math.max(cae, Mth.lerp(pt, e.nubosaAntes, e.nubosa)), t = e.tickCount + pt + e.getId() * 11, k = talla * (1 - suelta);
        int tinte = e.hurtTime > 0 ? OverlayTexture.pack(0, 3) : OverlayTexture.NO_OVERLAY;
        ms.pushPose();
        ms.mulPose(Axis.YP.rotationDegrees(-Mth.rotLerp(pt, e.yBodyRotO, e.yBodyRot)));
        if (k > 0.05f) {
            ms.pushPose();
            ms.scale(k, k, k);
            Anatomia.cielo(null);
            Corte.hija(b.getBuffer(Celulas.tipo()), ms, luz, tinte, t, Mth.lerp(pt, e.andaAntes, e.anda), Mth.clamp((e.anda - e.andaAntes) * 12, 0, 1), e.color(), casta, e.masca() != null || e instanceof HijaEntity h && (casta == HijaEntity.CONSTRUCTORA && h.trabaja() || casta == HijaEntity.SOLDADO && h.isAggressive()) ? 1 : 0, rival);
            ms.popPose();
        }
        if (suelta > 0.02f) {
            ms.pushPose();
            ms.scale(talla * suelta, talla * suelta, talla * suelta);
            cuerpo(ms, b, luz, tinte, e.color(), t, 0, 1, 0, false, rival, e.getId());
            ms.popPose();
        }
        ms.translate(0, 0.3 * talla, 0);
        LuzEnjambre.cruz(b.getBuffer(LuzEnjambre.BRILLO), ms.last().pose(), 0.36f * talla, (e.color() >> 16 & 255) / 255f, (e.color() >> 8 & 255) / 255f, (e.color() & 255) / 255f, 0.35f);
        ms.popPose();
        return talla;
    }

    /** Con el origen en el suelo y mirando hacia -z. */
    static void cuerpo(PoseStack ms, MultiBufferSource b, int luz, int tinte, int color, float t, float anda, float suelta, int trabajo, boolean masca, boolean rival, int semilla) {
        PoseStack.Pose p = ms.last();
        VertexConsumer vc = b.getBuffer(Celulas.tipo());
        float alto = 0.27f + 0.015f * Mth.sin(t * 0.17f), k = 1 - suelta;
        // el núcleo
        float n = (0.085f + 0.01f * Mth.sin(t * 0.25f)) * (1 - 0.3f * suelta);
        Celulas.caja(vc, p, 0, alto, 0, n, n, n, t * 0.03f, t * 0.02f, Celulas.LUZ + 4, Celulas.entre(color, 0xFFFFFF, 0.35f), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        // el caparazón, que al hacerse nube se dispersa dando vueltas
        int piezas = rival ? 46 : 38;
        for (int i = 0; i < piezas; i++) {
            float r1 = Celulas.azar(semilla + i, 1), r2 = Celulas.azar(semilla + i, 2), an = i * 2.4f, sube = (i + 0.5f) / piezas, y = -0.05f + 0.17f * sube, r = 0.19f * Mth.sqrt(Math.max(0.02f, 1 - sube * sube * 0.92f));
            float x = Mth.cos(an) * r * 0.92f, z = Mth.sin(an) * r * 1.25f + 0.03f, lado = 0.068f + 0.03f * r1, gira = an * 0.3f, cab = 0.3f * (r2 - 0.5f);
            if (suelta > 0) {
                float a2 = an + t * (0.16f + 0.2f * r1), lejos = 0.18f + 0.34f * r2;
                x = Mth.lerp(suelta, x, Mth.cos(a2) * lejos);
                z = Mth.lerp(suelta, z, Mth.sin(a2) * lejos);
                y = Mth.lerp(suelta, y, 0.1f + 0.34f * Mth.sin(t * 0.1f + i * 1.7f));
                lado *= 1 - 0.35f * suelta;
                gira += t * 0.1f * suelta;
            }
            boolean luce = i % 9 == 4;
            Celulas.caja(vc, p, x, alto + y, z, lado / 2, lado / 2, lado / 2, gira, cab, (luce ? Celulas.LUZ : Celulas.METAL) + i % (luce ? 4 : 8), luce ? Celulas.mezcla(color, 0.7f + 0.3f * Mth.sin(t * 0.2f + i)) : Celulas.mezcla(rival ? 0xB09890 : 0xFFFFFF, 0.72f + 0.28f * r2),
                    luce ? LightTexture.FULL_BRIGHT : luz, tinte);
        }
        if (k > 0.05f) {
            // las patas: cadera, rodilla y punta; van de tres en tres
            for (int i = 0; i < 6; i++) {
                int lado = i < 3 ? -1 : 1, fila = i % 3;
                float a = (fila - 1) * 0.75f, fase = anda * 4.4f + ((i + lado) % 2 == 0 ? 0 : Mth.PI), paso = -Mth.sin(fase) * 0.09f, alza = Math.max(0, Mth.cos(fase)) * 0.07f * Math.min(1, Math.abs(anda) * 20);
                float dx = lado * Mth.cos(a), dz = Mth.sin(a) * 1.1f;
                float cx = dx * 0.14f, cz = dz * 0.16f, rx = dx * 0.34f * k, rz = dz * 0.32f * k + paso * 0.5f, ry = alto + 0.13f * k + alza, fx = dx * 0.47f * k, fz = dz * 0.44f * k + paso;
                Celulas.palo(vc, p, cx, alto, cz, rx, ry, rz, 0.045f * k, 0.045f * k, Celulas.METAL + i, 0xFFFFFFFF, luz, tinte);
                Celulas.palo(vc, p, rx, ry, rz, fx, alza, fz, 0.034f * k, 0.034f * k, Celulas.METAL + i + 1, 0xFFD8D8D8, luz, tinte);
                Celulas.caja(vc, p, rx, ry, rz, 0.032f * k, 0.032f * k, 0.032f * k, 0, 0, Celulas.LUZ + i % 4, Celulas.mezcla(color, 0.85f), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
            }
            // la cabeza y los ojos
            float z = -0.27f;
            Celulas.caja(vc, p, 0, alto + 0.02f, z, 0.085f * k, 0.062f * k, 0.07f * k, 0, 0.1f, Celulas.METAL + 3, 0xFFFFFFFF, luz, tinte);
            for (int i = -1; i <= 1; i += 2)
                Celulas.caja(vc, p, 0.042f * i, alto + 0.03f, z - 0.066f, 0.026f * k, (Mth.sin(t * 0.03f + semilla) > 0.98f ? 0.005f : 0.022f) * k, 0.014f, 0, 0, Celulas.LUZ + 4, Celulas.entre(color, 0xFFFFFF, 0.5f), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
            if (trabajo == CriaEntity.LUCHAR || rival)
                // dos cuchillas por delante y púas en el lomo
                for (int i = -1; i <= 1; i += 2) {
                    float abre = 0.05f * Mth.sin(t * 0.3f);
                    Celulas.palo(vc, p, 0.09f * i, alto, z + 0.02f, (0.17f + abre) * i, alto + 0.02f, z - 0.12f, 0.03f, 0.05f, Celulas.CLARO + 1, 0xFFD0D8E0, luz, tinte);
                    Celulas.palo(vc, p, (0.17f + abre) * i, alto + 0.02f, z - 0.12f, 0.05f * i, alto - 0.02f, z - 0.25f, 0.018f, 0.05f, Celulas.CLARO + 2, 0xFFF0F4F8, luz, tinte);
                    for (int j = 0; j < (rival ? 3 : 2); j++)
                        Celulas.palo(vc, p, 0.07f * i, alto + 0.1f, -0.05f + 0.11f * j, 0.12f * i, alto + 0.24f - 0.02f * j, 0.03f + 0.12f * j, 0.03f, 0.03f, Celulas.METAL + j, Celulas.mezcla(color, 0.55f), luz, tinte);
                }
            else if (trabajo == CriaEntity.MINAR) {
                // una broca de tres tramos
                float g = masca ? t * 1.3f : t * 0.06f;
                for (int j = 0; j < 4; j++) {
                    float l = 0.05f - 0.011f * j;
                    Celulas.caja(vc, p, 0, alto - 0.015f, z - 0.1f - 0.045f * j, l, l, 0.024f, 0, 0, Celulas.CLARO + j, j % 2 == 0 ? 0xFFE8C060 : 0xFFB8C0C8, luz, tinte);
                    for (int i = 0; i < 2; i++)
                        Celulas.caja(vc, p, Mth.cos(g + j + i * Mth.PI) * l, alto - 0.015f + Mth.sin(g + j + i * Mth.PI) * l, z - 0.1f - 0.045f * j, 0.014f, 0.014f, 0.02f, 0, 0, Celulas.LUZ + 4, masca ? 0xFFFFE0A0 : Celulas.mezcla(color, 0.7f), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
                }
            } else if (trabajo == CriaEntity.RECOGER)
                // los brazos para llevar cosas encima
                for (int i = -1; i <= 1; i += 2) {
                    Celulas.palo(vc, p, 0.12f * i, alto + 0.06f, -0.06f, 0.22f * i, alto + 0.22f, -0.04f, 0.03f, 0.03f, Celulas.METAL + 2, 0xFFFFFFFF, luz, tinte);
                    Celulas.palo(vc, p, 0.22f * i, alto + 0.22f, -0.04f, 0.14f * i, alto + 0.31f, 0, 0.026f, 0.04f, Celulas.CLARO + 4, 0xFF9CE0A8, luz, tinte);
                }
        }
        ms.pushPose();
        ms.translate(0, alto, 0);
        LuzEnjambre.cruz(b.getBuffer(LuzEnjambre.BRILLO), ms.last().pose(), 0.34f + 0.14f * suelta, (color >> 16 & 255) / 255f, (color >> 8 & 255) / 255f, (color & 255) / 255f, 0.45f);
        ms.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(CriaEntity e) {
        return Celulas.TEXTURA;
    }
}
