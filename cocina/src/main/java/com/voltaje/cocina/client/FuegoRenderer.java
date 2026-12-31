package com.voltaje.cocina.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;
import com.voltaje.cocina.AparatoBlock;
import com.voltaje.cocina.CocinaItems;
import com.voltaje.cocina.carta.Plato;
import com.voltaje.cocina.carta.Puesto;
import com.voltaje.cocina.fogon.FuegoBlockEntity;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;

/** Lo que hay al fuego: la sartén o la olla con lo que lleva dentro dando saltos, la cesta de la freidora y la pizza dentro del horno. */
public class FuegoRenderer extends SafeBlockEntityRenderer<FuegoBlockEntity> {

    /** De qué color queda el caldo de cada guiso. */
    private static int caldo(FuegoBlockEntity be) {
        Plato p = be.receta == null ? null : be.receta.plato();
        return p == Plato.CURRY ? 0xE08A1E : p == Plato.COCIDO ? 0xB8742C : p == Plato.CREMA ? 0xD8C48A : p == Plato.PULPO ? 0x9A4A6A : be.receta != null ? 0xF4F0E0 : 0x4A8ACC;
    }

    public FuegoRenderer(BlockEntityRendererProvider.Context c) {
    }

    @Override
    protected void renderSafe(FuegoBlockEntity be, float pt, PoseStack ms, MultiBufferSource b, int luz, int tapa) {
        if (be.getLevel() == null)
            return;
        Puesto que = be.puesto();
        if (que == null)
            return;
        int l = be.isVirtual() ? LightTexture.FULL_BRIGHT : LevelRenderer.getLightColor(be.getLevel(), be.getBlockPos().above());
        float t = be.ticks + pt;
        boolean va = be.enMarcha() && be.receta != null;
        ms.pushPose();
        ms.translate(0.5, 0, 0.5);
        ms.mulPose(Axis.YP.rotationDegrees(-be.getBlockState().getValue(AparatoBlock.FRENTE).toYRot()));
        float avisa = 1.62f;
        switch (que) {
            case SARTEN -> {
                float tiembla = va ? 0.008f * Mth.sin(t * 1.7f) : 0;
                ms.pushPose();
                ms.translate(0, 1.0 + tiembla, 0);
                CocinaPartials.poner(CocinaPartials.SARTEN, ms, b, l);
                ms.translate(0, 1.7 / 16, 0);
                dentro(be, ms, b, l, t, va, 0.62f, 0.17f, 0.05f);
                ms.popPose();
            }
            case OLLA -> {
                ms.pushPose();
                ms.translate(0, 1.0, 0);
                CocinaPartials.poner(CocinaPartials.OLLA, ms, b, l);
                if (!be.dentro.isEmpty()) {
                    ms.translate(0, 6.2 / 16 + (va ? 0.006 * Mth.sin(t * 0.8f) : 0), 0);
                    CocinaPartials.tinte(CocinaPartials.CALDO, ms, b, l, be.quemado() ? 0x1A1410 : caldo(be));
                    if (!be.quemado())
                        flotando(be, ms, b, l, t, va);
                }
                ms.popPose();
                avisa = 1.85f;
            }
            case FREIDORA -> {
                // la cesta baja al aceite, y sube sola cuando está hecho
                float baja = be.receta == null ? 0 : be.hecho() ? Math.max(0, 1 - (be.avance - be.receta.tarda() + pt) / 8) : Math.min(1, (be.avance + pt) / 8);
                ms.pushPose();
                ms.translate(0, 1.13 - baja * 0.3 + (va && !be.hecho() ? 0.006 * Mth.sin(t * 2) : 0), 0);
                CocinaPartials.poner(CocinaPartials.CESTA, ms, b, l);
                ms.translate(0, 0.05, 0);
                dentro(be, ms, b, l, t, va, 0.55f, 0.14f, 0.03f);
                ms.popPose();
            }
            case HORNO -> {
                int brasa = va || be.quemado() ? LightTexture.FULL_BRIGHT : l;
                ms.pushPose();
                ms.translate(0, 9.1 / 16, 0.06);
                dentro(be, ms, b, brasa, t, false, 0.72f, 0.2f, 0);
                ms.popPose();
                if (va) {
                    // el resplandor del fuego en el fondo
                    ms.pushPose();
                    ms.translate(0, 0.72, -0.22);
                    float k = 0.8f + 0.12f * Mth.sin(t * 0.9f) + 0.08f * Mth.sin(t * 2.3f);
                    Luz.cruz(b.getBuffer(Luz.BRILLO), ms.last().pose(), 0.42f * k, 1, 0.5f, 0.12f, 0.85f);
                    ms.popPose();
                }
                avisa = 1.75f;
            }
            default -> {
            }
        }
        if (!be.isVirtual() && Avisos.cerca(be.getBlockPos(), 14))
            avisos(be, ms, b, avisa, t);
        ms.popPose();
    }

    private static void avisos(FuegoBlockEntity be, PoseStack ms, MultiBufferSource b, float alto, float t) {
        if (be.receta == null) {
            Avisos.fila(ms, b, alto - 0.1f, be.dentro);
            return;
        }
        int pasa = be.avance - be.receta.tarda();
        if (be.quemado())
            return;
        if (pasa < 0)
            Avisos.progreso(ms, b, alto, be.avance / (float) be.receta.tarda(), be.enMarcha() ? 0xFFFFA23C : 0xFF8A97A3);
        else if (pasa <= FuegoBlockEntity.BIEN)
            Avisos.listo(ms, b, alto, t, pasa <= FuegoBlockEntity.PERFECTO ? 1 - pasa / (float) FuegoBlockEntity.PERFECTO : 0);
        else
            Avisos.peligro(ms, b, alto, t, 1 - (pasa - FuegoBlockEntity.BIEN) / (float) (FuegoBlockEntity.QUEMA - FuegoBlockEntity.BIEN));
    }

    /** Los ingredientes sueltos al principio, y a partir de la mitad, lo que va a salir. */
    private static void dentro(FuegoBlockEntity be, PoseStack ms, MultiBufferSource b, int luz, float t, boolean salta, float grande, float ancho, float alto) {
        if (be.dentro.isEmpty())
            return;
        if (be.quemado()) {
            CocinaPartials.tumbado(CocinaItems.QUEMADO.asStack(), ms, b, luz, grande, 20);
            return;
        }
        Plato p = be.receta == null ? null : be.receta.plato();
        if (be.receta != null && be.avance > be.receta.tarda() * 0.55f) {
            if (p != null) {
                ms.pushPose();
                ms.translate(0, salta ? alto * 0.3 * Math.abs(Mth.sin(t * 0.5f)) : 0, 0);
                ms.scale(grande, grande, grande);
                CocinaPartials.poner(CocinaPartials.COMIDA.get(p), ms, b, luz);
                ms.popPose();
            } else
                CocinaPartials.tumbado(be.receta.salida(2), ms, b, luz, grande * 0.8f, 15);
            return;
        }
        int n = be.dentro.size(), veces = n == 1 ? 3 : n == 2 ? 2 : 1, i = 0;
        for (int v = 0; v < veces; v++)
            for (ItemStack s : be.dentro) {
                double g = i * Math.PI * 2 / (n * veces);
                ms.pushPose();
                ms.translate(Math.cos(g) * ancho, 0.015 + i * 0.004 + (salta ? alto * Math.abs(Mth.sin(t * 0.55f + i * 1.3f)) : 0), Math.sin(g) * ancho);
                CocinaPartials.tumbado(s, ms, b, luz, grande * 0.5f, i * 70 + (salta ? 10 * Mth.sin(t * 0.3f + i) : 0));
                ms.popPose();
                i++;
            }
    }

    private static void flotando(FuegoBlockEntity be, PoseStack ms, MultiBufferSource b, int luz, float t, boolean va) {
        int n = be.dentro.size();
        float gira = va ? t * 0.03f : 0;
        for (int i = 0; i < n; i++) {
            double g = i * Math.PI * 2 / n + gira;
            ms.pushPose();
            ms.translate(Math.cos(g) * 0.14, 0.01 + (va ? 0.02 * Mth.sin(t * 0.35f + i * 2) : 0), Math.sin(g) * 0.14);
            CocinaPartials.tumbado(be.dentro.get(i), ms, b, luz, 0.26f, (float) Math.toDegrees(-g));
            ms.popPose();
        }
    }

    @Override
    public AABB getRenderBoundingBox(FuegoBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(0.4).expandTowards(0, 1.2, 0);
    }
}
