package com.voltaje.defensa.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.voltaje.defensa.vehiculo.VehiculoBlindado;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

/** Lo común a los dibujos del mecha y del tanque: poner cada pieza en su articulación, y los fogonazos. */
abstract class VehiculoRenderer<T extends VehiculoBlindado> extends EntityRenderer<T> {

    protected VehiculoRenderer(EntityRendererProvider.Context context, float sombra) {
        super(context);
        shadowRadius = sombra;
    }

    /** Lleva el origen a (x, y, z), en píxeles. */
    static void ir(PoseStack ms, double x, double y, double z) {
        ms.translate(x / 16, y / 16, z / 16);
    }

    /** Dibuja un modelo con su punto (px, py, pz), en píxeles, en el origen. */
    static void poner(PartialModel modelo, PoseStack ms, MultiBufferSource buffer, int luz, double px, double py, double pz) {
        ms.pushPose();
        ms.translate(-px / 16, -py / 16, -pz / 16);
        Dibujo.modelo(modelo, ms, buffer, luz);
        ms.popPose();
    }

    /** Lo de siempre: la articulación está en el centro del bloque. */
    static void poner(PartialModel modelo, PoseStack ms, MultiBufferSource buffer, int luz) {
        poner(modelo, ms, buffer, luz, 8, 8, 8);
    }

    /** Un cristal, con su punto (px, py, pz) en el origen: se dibuja después de todo lo demás del vehículo. */
    static void cristal(PartialModel modelo, PoseStack ms, MultiBufferSource buffer, int luz, double px, double py, double pz) {
        ms.pushPose();
        ms.translate(-px / 16, -py / 16, -pz / 16);
        Dibujo.cristal(modelo, ms, buffer, luz);
        ms.popPose();
    }

    /** El fogonazo en la boca de un arma que apunta a +z. edad: ticks desde el disparo. */
    static void fogonazo(PoseStack ms, MultiBufferSource buffer, float edad, float dura, float tam, float largo) {
        if (edad < 0 || edad >= dura)
            return;
        float f = 1 - edad / dura;
        ms.pushPose();
        ms.mulPose(Axis.ZP.rotationDegrees(edad * 97));
        VertexConsumer vc = buffer.getBuffer(Luz.BRILLO);
        Luz.cruz(vc, ms.last().pose(), tam * 1.6f * f, 1f, 0.55f, 0.15f, 0.9f * f);
        Luz.cruz(vc, ms.last().pose(), tam * 0.8f * f, 1f, 0.95f, 0.75f, f);
        ms.popPose();
        if (largo > 0 && edad < 1)
            Dibujo.rayo(buffer.getBuffer(RenderType.lightning()), ms.last().pose(), Vec3.ZERO, new Vec3(0, 0, largo), 0.02f, 1f, 0.85f, 0.4f, 0.6f * (1 - edad));
    }

    @Override
    public ResourceLocation getTextureLocation(T e) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
