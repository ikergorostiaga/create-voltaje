package com.voltaje.espacio.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.espacio.venus.CabrestanteBlockEntity;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.Mth;

/** El cabrestante: la torre con su brazo, que llega tres bloques más allá, el tambor del cable y la polea de la punta, que giran con la góndola. */
public class CabrestanteRenderer implements BlockEntityRenderer<CabrestanteBlockEntity> {

    public CabrestanteRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(CabrestanteBlockEntity be, float pt, PoseStack ms, MultiBufferSource buffer, int luz, int overlay) {
        float giro = Mth.lerp(pt, be.giroAntes, be.giro);
        // la grúa es más alta que su bloque: la luz de arriba
        int claro = be.getLevel() == null ? luz : LevelRenderer.getLightColor(be.getLevel(), be.getBlockPos().above(2));
        ms.pushPose();
        ms.translate(0.5, 0, 0.5);
        ms.mulPose(Axis.YP.rotationDegrees(-be.cara().toYRot()));
        ms.pushPose();
        ms.scale(1.5f, 1.5f, 1.5f);
        Dibujo.poner(EspacioPartials.CABRESTANTE_TORRE, ms, buffer, claro, 8, -16, -8);
        ms.popPose();
        ms.pushPose();
        ms.translate(0, 1.5, 0);
        ms.mulPose(Axis.XP.rotationDegrees(giro));
        Dibujo.poner(EspacioPartials.CABRESTANTE_TAMBOR, ms, buffer, claro);
        ms.popPose();
        ms.pushPose();
        ms.translate(0, CabrestanteBlockEntity.POLEA, CabrestanteBlockEntity.BRAZO - 0.28);
        ms.mulPose(Axis.XP.rotationDegrees(giro * 1.8f));
        Dibujo.poner(EspacioPartials.CABRESTANTE_POLEA, ms, buffer, claro);
        ms.popPose();
        if (be.enMarcha()) {
            ms.translate(0, 4.35, 0.2);
            Luz.cruz(buffer.getBuffer(Luz.BRILLO), ms.last().pose(), 0.4f + 0.12f * Mth.sin((be.ticks + pt) * 0.3f), 1, 0.6f, 0.15f, 0.9f);
        }
        ms.popPose();
    }

    @Override
    public boolean shouldRenderOffScreen(CabrestanteBlockEntity be) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 128;
    }
}
