package com.voltaje.feria.client;

import org.joml.Quaternionf;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.feria.VoltajeFeria;
import com.voltaje.feria.montana.EstacionBlockEntity;
import com.voltaje.feria.montana.Tren;
import com.voltaje.feria.montana.VagonEntity;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Un vagón de la montaña rusa, puesto como va la vía. El primero lleva el morro. */
public class VagonRenderer extends EntityRenderer<VagonEntity> {

    public VagonRenderer(EntityRendererProvider.Context c) {
        super(c);
    }

    /** El modelo del vagón, con el origen en los raíles. La barra va de 0 (levantada) a 1 (echada). */
    static void dibujar(PoseStack ms, MultiBufferSource b, int luz, Quaternionf pose, boolean primero, int color, float barra) {
        ms.pushPose();
        ms.mulPose(pose);
        FeriaPartials.tinte(FeriaPartials.VAGON, ms, b, luz, color);
        if (primero)
            FeriaPartials.tinte(FeriaPartials.MORRO, ms, b, luz, color);
        ms.translate(0, 13 / 16.0, 9 / 16.0);
        ms.mulPose(Axis.XP.rotationDegrees(-74 * (1 - barra)));
        ms.translate(0, -13 / 16.0, -9 / 16.0);
        FeriaPartials.poner(FeriaPartials.BARRA, ms, b, luz);
        ms.popPose();
    }

    @Override
    public void render(VagonEntity v, float yaw, float pt, PoseStack ms, MultiBufferSource b, int luz) {
        EstacionBlockEntity e = v.estacion();
        if (e == null)
            return;
        // la barra se echa en los últimos segundos antes de salir
        float barra = e.tren.estado != Tren.EMBARCA ? 1 : e.cuenta() > 0 ? Mth.clamp((50 - e.cuenta() + pt) / 14, 0, 1) : 0;
        dibujar(ms, b, luz, v.pose(pt), v.numero() == 0, FeriaPartials.tinte(e.colorTren), barra);
    }

    @Override
    public ResourceLocation getTextureLocation(VagonEntity v) {
        return VoltajeFeria.rl("textures/entity/via.png");
    }
}
