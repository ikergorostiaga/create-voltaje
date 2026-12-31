package com.voltaje.cocina.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;
import com.voltaje.cocina.AparatoBlock;
import com.voltaje.cocina.sala.CajaBlockEntity;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;

/** La caja: en la pantalla de los clientes, las estrellas y si está abierto; y en el luminoso de arriba, lo mismo pero en grande. */
public class CajaRenderer extends SafeBlockEntityRenderer<CajaBlockEntity> {

    public CajaRenderer(BlockEntityRendererProvider.Context c) {
    }

    @Override
    protected void renderSafe(CajaBlockEntity be, float pt, PoseStack ms, MultiBufferSource b, int luz, int tapa) {
        boolean va = be.enMarcha();
        int n = Math.round(be.estrellas());
        ms.pushPose();
        ms.translate(0.5, 0, 0.5);
        ms.mulPose(Axis.YP.rotationDegrees(-be.getBlockState().getValue(AparatoBlock.FRENTE).toYRot()));
        // la chapa de delante
        ms.pushPose();
        ms.translate(0, 8.4 / 16, 8.12 / 16);
        Letrero.poner(ms, b, va ? "ABIERTO" : "CERRADO", 0.014f, 0.7f, va ? 0xFF6FE08A : 0xFFFF6A5A);
        ms.translate(0, -0.17, 0);
        Letrero.poner(ms, b, "★".repeat(n) + "☆".repeat(5 - n), 0.013f, 0.7f, 0xFFFFD24A);
        ms.popPose();
        // el visor
        ms.pushPose();
        ms.translate(0, 19.4 / 16, 1.1 / 16);
        Letrero.poner(ms, b, String.valueOf(be.caja()), 0.016f, 0.4f, 0xFF8CFFB0);
        ms.popPose();
        ms.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(CajaBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(0.2).expandTowards(0, 0.6, 0);
    }
}
