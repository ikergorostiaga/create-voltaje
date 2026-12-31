package com.voltaje.planeta.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.voltaje.planeta.AparatoBlock;
import com.voltaje.planeta.estacion.SismografoBlockEntity;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

/** El tambor de papel, que gira, la aguja, que va y viene, y la línea que deja: por delante baja lo último que ha escrito. */
public class SismografoRenderer implements BlockEntityRenderer<SismografoBlockEntity> {

    /** El eje del tambor y su radio, en bloques. */
    private static final float Y = 7.5f / 16, Z = -1f / 16, R = 3.6f / 16, ANCHO = 4.2f / 16;

    public SismografoRenderer(BlockEntityRendererProvider.Context c) {
    }

    @Override
    public void render(SismografoBlockEntity be, float pt, PoseStack ms, MultiBufferSource b, int luz, int overlay) {
        ms.pushPose();
        ms.translate(0.5, 0, 0.5);
        ms.mulPose(Axis.YP.rotationDegrees(-be.getBlockState().getValue(AparatoBlock.FRENTE).toYRot()));
        ms.pushPose();
        ms.translate(0, Y, Z);
        ms.mulPose(Axis.XP.rotationDegrees(be.enMarcha() ? (be.ticks + pt) * 1.5f : 0));
        PlanetaPartials.poner(PlanetaPartials.TAMBOR, ms, b, luz, 8, 8, 8);
        ms.popPose();
        ms.pushPose();
        ms.translate(be.aguja(pt) * ANCHO, Y, Z + R);
        PlanetaPartials.poner(PlanetaPartials.AGUJA, ms, b, luz, 8, 8, 8);
        ms.popPose();
        trazo(be, pt, ms, b, luz);
        ms.popPose();
    }

    /** Lo escrito sale de la aguja y da la vuelta por debajo del tambor. */
    private void trazo(SismografoBlockEntity be, float pt, PoseStack ms, MultiBufferSource b, int luz) {
        if (!be.enMarcha())
            return;
        VertexConsumer v = b.getBuffer(RenderType.leash());
        var m = ms.last().pose();
        int n = 60;
        float g = 0.0045f, r = R + 0.004f;
        for (int i = 0; i < n; i++) {
            float x = be.trazo[be.trazo.length - 1 - i] * ANCHO, a = (i + pt) * 1.5f * (float) Math.PI / 180;
            float y = Y - (float) Math.sin(a) * r, z = Z + (float) Math.cos(a) * r;
            v.addVertex(m, x - g, y, z).setColor(0.72f, 0.10f, 0.08f, 1).setLight(luz);
            v.addVertex(m, x + g, y, z).setColor(0.72f, 0.10f, 0.08f, 1).setLight(luz);
        }
    }
}
