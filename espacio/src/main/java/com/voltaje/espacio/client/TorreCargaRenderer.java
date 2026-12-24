package com.voltaje.espacio.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.espacio.carga.TorreCargaBlock;
import com.voltaje.espacio.carga.TorreCargaBlockEntity;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;

/** Lo que se mueve en la torre de carga: el brazo, que se estira hasta el cohete, y las cajas que suben o bajan por el mástil. */
public class TorreCargaRenderer implements BlockEntityRenderer<TorreCargaBlockEntity> {

    /** Lo que se estira el brazo, y por dónde van las cajas (en bloques, desde el suelo de la torre). */
    private static final float SALE = 12 / 16f, ABAJO = 1.05f, ARRIBA = 2.76f, FUERA = 1.15f;
    private static final int CAJAS = 3;

    public TorreCargaRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(TorreCargaBlockEntity be, float pt, PoseStack ms, MultiBufferSource buffer, int luz, int overlay) {
        int alta = be.getLevel() == null ? luz : LevelRenderer.getLightColor(be.getLevel(), be.getBlockPos().above(2));
        float f = Mth.lerp(pt, be.brazoAntes, be.brazo), brazo = f * f * (3 - 2 * f);
        ms.pushPose();
        // los modelos miran al norte
        ms.translate(0.5, 0, 0.5);
        ms.mulPose(Axis.YP.rotationDegrees(180 - be.getBlockState().getValue(TorreCargaBlock.FRENTE).toYRot()));
        ms.pushPose();
        ms.translate(0, 2, -SALE * brazo);
        Dibujo.poner(EspacioPartials.TORRE_BRAZO, ms, buffer, alta, 8, 0, 8);
        ms.popPose();
        float fuerza = Mth.lerp(pt, be.fuerzaAntes, be.fuerza);
        if (brazo > 0.98f && fuerza > 0.05f)
            for (int i = 0; i < CAJAS; i++) {
                float u = Mth.frac((be.ticks + pt) / 60 + i / (float) CAJAS);
                if (be.descarga())
                    u = 1 - u;
                // primero por el mástil y luego por dentro del brazo
                float sube = ARRIBA - ABAJO, camino = (sube + FUERA) * u, y = ABAJO + Math.min(sube, camino), z = Math.max(0, camino - sube);
                ms.pushPose();
                ms.translate(0, y, -z);
                float tam = Math.min(1, Math.min(u, 1 - u) * 10) * fuerza;
                ms.scale(tam, tam, tam);
                Dibujo.poner(EspacioPartials.TORRE_CAJA, ms, buffer, alta);
                ms.popPose();
            }
        ms.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(TorreCargaBlockEntity be) {
        return new AABB(be.getBlockPos()).expandTowards(0, 3, 0).inflate(1, 0, 1);
    }

    @Override
    public int getViewDistance() {
        return 96;
    }
}
