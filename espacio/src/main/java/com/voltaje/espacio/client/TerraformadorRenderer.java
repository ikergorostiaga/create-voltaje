package com.voltaje.espacio.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.voltaje.espacio.gigante.GiganteBlock;
import com.voltaje.espacio.marte.TerraformadorBlockEntity;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;

/** El terraformador: dentro del cristal crece un árbol según avanza, dos anillos dan vueltas y la copa sopla aire nuevo. */
public class TerraformadorRenderer implements BlockEntityRenderer<TerraformadorBlockEntity> {

    public TerraformadorRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(TerraformadorBlockEntity be, float pt, PoseStack ms, MultiBufferSource buffer, int luz, int overlay) {
        float f = Mth.lerp(pt, be.fuerzaAntes, be.fuerza), t = be.ticks + pt;
        // la luz de fuera: el bloque de dentro está a oscuras
        int fuera = be.getLevel() == null ? luz : LevelRenderer.getLightColor(be.getLevel(), be.getBlockPos().relative(be.getBlockState().getValue(GiganteBlock.FRENTE), 2).above());
        ms.pushPose();
        ms.translate(0.5, 0, 0.5);
        ms.mulPose(Axis.YP.rotationDegrees(-be.getBlockState().getValue(GiganteBlock.FRENTE).toYRot()));
        poner(EspacioPartials.TERRA_BASE, ms, buffer, fuera, 0);
        poner(EspacioPartials.TERRA_CUERPO, ms, buffer, fuera, 32);
        poner(EspacioPartials.TERRA_COPA, ms, buffer, fuera, 72);
        // el árbol, que crece con la zona
        float crece = 0.3f + 0.9f * be.hecho();
        ms.pushPose();
        ms.translate(0, 38 / 16.0, 0);
        ms.mulPose(Axis.YP.rotationDegrees(t * 0.4f * f));
        ms.scale(crece, crece, crece);
        poner(EspacioPartials.TERRA_ARBOL, ms, buffer, fuera, 0);
        ms.popPose();
        for (int i = 0; i < 2; i++) {
            ms.pushPose();
            ms.translate(0, (44 + i * 16 + 3 * f * Mth.sin(t * 0.05f + i * 2.2f)) / 16, 0);
            ms.mulPose(Axis.YP.rotationDegrees((be.giroAntes + (be.giro - be.giroAntes) * pt) * (i == 0 ? 1 : -1.4f)));
            poner(EspacioPartials.TERRA_ANILLO, ms, buffer, fuera, 0);
            ms.popPose();
        }
        ms.pushPose();
        ms.translate(0, 96 / 16.0, 0);
        ms.mulPose(Axis.YP.rotationDegrees((be.giroAntes + (be.giro - be.giroAntes) * pt) * 5));
        poner(EspacioPartials.TERRA_HELICE, ms, buffer, fuera, 0);
        ms.popPose();
        if (f > 0.02f) {
            VertexConsumer vc = buffer.getBuffer(Luz.BRILLO);
            float late = 0.8f + 0.2f * Mth.sin(t * 0.09f);
            ms.pushPose();
            ms.translate(0, 52 / 16.0, 0);
            Luz.cruz(vc, ms.last().pose(), 1.7f, 0.25f, 1, 0.55f, 0.5f * f * late);
            ms.translate(0, 58 / 16.0, 0);
            Luz.cruz(vc, ms.last().pose(), 2.2f, 0.3f, 1, 0.7f, 0.42f * f * late);
            ms.popPose();
            if (be.crece()) {
                // el chorro que sube al cielo
                ms.pushPose();
                ms.translate(0, 104 / 16.0, 0);
                ms.mulPose(Axis.XP.rotationDegrees(180));
                Luz.llama(buffer.getBuffer(Luz.LLAMA), ms.last().pose(), 1.1f, 7 + Mth.sin(t * 0.13f), t, 0.35f, 1, 0.7f, 0.5f * f);
                ms.popPose();
            }
        }
        ms.pushPose();
        ms.translate(0, 32 / 16.0, 0);
        Dibujo.cristal(EspacioPartials.TERRA_CRISTAL, ms, buffer, fuera, 8, -8, 8);
        ms.popPose();
        ms.popPose();
    }

    /** Una pieza con el centro de su base en el eje, a esa altura en píxeles. */
    private static void poner(PartialModel m, PoseStack ms, MultiBufferSource buffer, int luz, double alto) {
        Dibujo.poner(m, ms, buffer, luz, 8, -8 - alto, 8);
    }

    @Override
    public AABB getRenderBoundingBox(TerraformadorBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(1.5, 0, 1.5).expandTowards(0, 14, 0);
    }

    @Override
    public boolean shouldRenderOffScreen(TerraformadorBlockEntity be) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 192;
    }
}
