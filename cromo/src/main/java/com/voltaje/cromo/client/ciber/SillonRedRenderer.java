package com.voltaje.cromo.client.ciber;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;
import com.voltaje.client.Reloj;
import com.voltaje.cromo.ciber.SillonRedBlockEntity;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;

/** Lo que se mueve en el sillón de inmersión: los aros alrededor de la cabeza y, con alguien dentro, los datos que le entran y le salen. */
public class SillonRedRenderer extends SafeBlockEntityRenderer<SillonRedBlockEntity> {

    public SillonRedRenderer(BlockEntityRendererProvider.Context ctx) {
    }

    @Override
    protected void renderSafe(SillonRedBlockEntity be, float pt, PoseStack ms, MultiBufferSource buffers, int luz, int overlay) {
        float t = Reloj.de(be.getLevel()) % 72000 + pt, brillo = Mth.lerp(pt, be.brilloAntes, be.brillo), gira = Mth.lerp(pt, be.giraAntes, be.gira);
        if (brillo < 0.02f)
            return;
        ms.pushPose();
        // desde el centro del bloque de los pies, mirando a la cabecera
        ms.translate(0.5, 0, 0.5);
        ms.mulPose(Axis.YP.rotationDegrees(-be.hacia().toYRot()));
        // la cabeza: 45 grados hacia atrás
        ms.translate(0, 1.27, 1.33);
        ms.mulPose(Axis.XP.rotationDegrees(-45));
        Forma f = new Forma(ms, buffers, 0x38E8FF, 0);
        for (int i = 0; i < 3; i++) {
            ms.pushPose();
            ms.translate(0, 0, -0.16 + i * 0.16 + (be.ocupado() ? 0.05 * Mth.sin(t * 0.12f + i * 2) : 0));
            ms.mulPose(Axis.ZP.rotationDegrees((i % 2 == 0 ? 1 : -1) * gira * (0.6f + i * 0.25f)));
            f.color(i == 1 ? 0xFF4FD8 : 0x38E8FF).aro(0.86f + i * 0.07f, 0.011f, brillo);
            ms.popPose();
        }
        if (be.ocupado()) {
            // los paquetes de datos que suben desde la cabeza y se pierden en el aire
            f.color(0x38E8FF);
            for (int i = 0; i < 16; i++) {
                float k = (t * 0.018f + i / 16f) % 1, a = i * 2.4f + k * 3;
                double r = 0.12 + k * 0.5, l = 0.055 * (1 - k);
                f.luz(Forma.en(Math.cos(a) * r, Math.sin(a) * r, 0.25 + k * 1.3, l, l, l), 1.1f);
            }
            f.resplandor(0.9f, 0.35f + 0.1f * Mth.sin(t * 0.3f));
        }
        ms.popPose();
    }

    @Override
    public boolean shouldRenderOffScreen(SillonRedBlockEntity be) {
        return false;
    }

    @Override
    public AABB getRenderBoundingBox(SillonRedBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(3);
    }
}
