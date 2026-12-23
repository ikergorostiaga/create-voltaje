package com.voltaje.defensa.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.defensa.camara.CamaraBlockEntity;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.Vec3;

/** La cabeza de la cámara, que gira de lado a lado, y su piloto rojo. */
public class CamaraRenderer implements BlockEntityRenderer<CamaraBlockEntity> {

    public CamaraRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(CamaraBlockEntity be, float pt, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
        Vec3 c = be.eje().subtract(Vec3.atLowerCornerOf(be.getBlockPos()));
        ms.pushPose();
        ms.translate(c.x, c.y, c.z);
        ms.mulPose(Axis.YP.rotationDegrees(-be.getYaw(pt)));
        ms.mulPose(Axis.XP.rotationDegrees(be.getPitch(pt)));
        ms.pushPose();
        ms.translate(-0.5, -0.5, -0.5);
        // el modelo mira al sur, como los demás que giran
        Dibujo.modelo(DefensaPartials.CAMARA, ms, buffer, light);
        ms.popPose();
        // el piloto: parpadea despacio, y deprisa si ve a un enemigo
        float t = (System.currentTimeMillis() % 100_000) / 1000f;
        boolean on = be.enAlarma() ? t * 5 % 1 < 0.6f : t % 2 < 0.25f;
        if (on) {
            ms.translate(0.16, 0.14, 0.31);
            Luz.cruz(buffer.getBuffer(Luz.BRILLO), ms.last().pose(), be.enAlarma() ? 0.28f : 0.14f, 1f, 0.12f, 0.08f, 1f);
        }
        ms.popPose();
    }
}
