package com.voltaje.espacio.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.texture.OverlayTexture;

/** Trocitos de dibujo que comparten los renderizadores. */
final class Dibujo {

    private Dibujo() {
    }

    private static void modelo(PartialModel modelo, PoseStack ms, VertexConsumer vc, int luz) {
        Minecraft.getInstance().getBlockRenderer().getModelRenderer().renderModel(ms.last(), vc, null, modelo.get(), 1f, 1f, 1f, luz, OverlayTexture.NO_OVERLAY);
    }

    /** Un modelo con su punto (px, py, pz), en píxeles, en el origen. */
    static void poner(PartialModel modelo, PoseStack ms, MultiBufferSource buffer, int luz, double px, double py, double pz) {
        ms.pushPose();
        ms.translate(-px / 16, -py / 16, -pz / 16);
        modelo(modelo, ms, buffer.getBuffer(Sheets.cutoutBlockSheet()), luz);
        ms.popPose();
    }

    /** Lo mismo para los cristales: se ve lo que hay detrás. */
    static void cristal(PartialModel modelo, PoseStack ms, MultiBufferSource buffer, int luz, double px, double py, double pz) {
        ms.pushPose();
        ms.translate(-px / 16, -py / 16, -pz / 16);
        modelo(modelo, ms, buffer.getBuffer(Luz.CRISTAL), luz);
        ms.popPose();
    }

    /** Una pieza de una máquina: su centro es el del bloque (8, 8, 8). */
    static void poner(PartialModel modelo, PoseStack ms, MultiBufferSource buffer, int luz) {
        poner(modelo, ms, buffer, luz, 8, 8, 8);
    }
}
