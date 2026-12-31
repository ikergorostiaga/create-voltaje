package com.voltaje.feria.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;
import com.voltaje.feria.AparatoBlock;
import com.voltaje.feria.puesto.MartilloBlockEntity;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;

/** El martillo de fuerza: la torre con su escala de luces, la pieza que sube, la campana de arriba y el mazo, que pega solo. */
public class MartilloRenderer extends SafeBlockEntityRenderer<MartilloBlockEntity> {

    private static final int LUCES = 12;

    public MartilloRenderer(BlockEntityRendererProvider.Context c) {
    }

    @Override
    protected void renderSafe(MartilloBlockEntity be, float pt, PoseStack ms, MultiBufferSource b, int luz, int tapa) {
        int l = be.getLevel() == null || be.isVirtual() ? LightTexture.FULL_BRIGHT : LevelRenderer.getLightColor(be.getLevel(), be.getBlockPos().above());
        float t = be.ticks + pt, sube = be.pieza(pt);
        ms.pushPose();
        ms.translate(0.5, 0, 0.5);
        ms.mulPose(Axis.YP.rotationDegrees(-be.getBlockState().getValue(AparatoBlock.FRENTE).toYRot()));
        for (int i = 0; i < 2; i++) {
            ms.pushPose();
            ms.translate(0, 0.5 + i * 30 / 16.0, 0);
            FeriaPartials.poner(FeriaPartials.TORRE, ms, b, l);
            ms.popPose();
        }
        // la campana se mueve cuando le dan
        float toca = be.fase == MartilloBlockEntity.SUBE && be.fuerza100 >= 100 && be.desde > 13 ? Math.max(0, 1 - (be.desde + pt - 13) / 26) : 0;
        ms.pushPose();
        ms.translate(0, 4.25, 0);
        ms.mulPose(Axis.ZP.rotationDegrees(toca * 14 * Mth.sin(t * 1.7f)));
        FeriaPartials.poner(FeriaPartials.CABEZA, ms, b, l);
        ms.popPose();
        ms.pushPose();
        ms.translate(0, 0.68 + sube * 3.42, 0);
        FeriaPartials.poner(FeriaPartials.PIEZA, ms, b, l);
        ms.popPose();
        mazo(be, ms, b, l, pt);
        luces(be, ms, b, pt, toca);
        ms.popPose();
    }

    /** El mazo descansa a un lado; al pegar, cae sobre la almohadilla. */
    private static void mazo(MartilloBlockEntity be, PoseStack ms, MultiBufferSource b, int l, float pt) {
        float baja = be.fase == MartilloBlockEntity.SUBE ? Mth.clamp(1 - (be.desde + pt) / 12, 0, 1) : 0;
        ms.pushPose();
        ms.translate(Mth.lerp(baja, 0.62, 0.05), Mth.lerp(baja, 0, 0.56), Mth.lerp(baja, 0.1, 1.35));
        ms.mulPose(Axis.XP.rotationDegrees(-90 * baja));
        ms.mulPose(Axis.ZP.rotationDegrees(-14 * (1 - baja)));
        FeriaPartials.poner(FeriaPartials.MAZO, ms, b, l);
        ms.popPose();
    }

    private static void luces(MartilloBlockEntity be, PoseStack ms, MultiBufferSource b, float pt, float toca) {
        if (be.fe() < MartilloBlockEntity.GASTO && !be.isVirtual())
            return;
        var vc = b.getBuffer(Luz.BOMBILLA);
        float t = be.ticks + pt, hasta = be.fase == MartilloBlockEntity.LUZ ? be.luz(pt) : be.fase == MartilloBlockEntity.SUBE ? be.pieza(pt) : 0;
        for (int i = 0; i < LUCES; i++) {
            float h = (i + 0.5f) / LUCES, k = be.fase == MartilloBlockEntity.QUIETO ? 0.18f + 0.5f * Mth.square(Math.max(0, Mth.sin(t * 0.08f - i * 0.5f))) : h <= hasta ? 1 : 0.1f;
            if (toca > 0)
                k = 0.5f + 0.5f * Mth.sin(t * 1.3f + i);
            // de verde abajo a rojo arriba
            for (int lado = -1; lado <= 1; lado += 2) {
                ms.pushPose();
                ms.translate(lado * 3.1 / 16, 0.72 + h * 3.4, 2.7 / 16);
                Luz.cruz(vc, ms.last().pose(), 0.12f, Math.min(1, h * 2), Math.min(1, 2.2f - h * 2.1f), 0.25f, k);
                ms.popPose();
            }
        }
    }

    @Override
    public AABB getRenderBoundingBox(MartilloBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(1.5, 0, 1.5).expandTowards(0, 5, 0);
    }
}
