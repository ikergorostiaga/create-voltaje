package com.voltaje.planeta.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.planeta.estacion.GeneradorDesastresBlockEntity;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.Mth;

/** El cristal que flota, la corona que da vueltas a su alrededor y, al lanzarlo, el rayo que sube al cielo del color del desastre. */
public class GeneradorRenderer implements BlockEntityRenderer<GeneradorDesastresBlockEntity> {

    public GeneradorRenderer(BlockEntityRendererProvider.Context c) {
    }

    @Override
    public void render(GeneradorDesastresBlockEntity be, float pt, PoseStack ms, MultiBufferSource b, int luz, int overlay) {
        float f = Mth.lerp(pt, be.fuerzaAntes, be.fuerza), t = be.ticks + pt, d = be.disparo < 0 ? 0 : Mth.clamp(1 - (be.disparo + pt) / 60f, 0, 1);
        int l = be.getLevel() == null ? luz : LevelRenderer.getLightColor(be.getLevel(), be.getBlockPos().above()), c = be.tipo().color;
        float cr = (c >> 16 & 255) / 255f, cg = (c >> 8 & 255) / 255f, cb = (c & 255) / 255f;
        ms.pushPose();
        ms.translate(0.5, 0, 0.5);
        ms.pushPose();
        ms.translate(0, 17.5 / 16 + 0.04 * f * Mth.sin(t * 0.1f), 0);
        ms.mulPose(Axis.YP.rotationDegrees(-t * (1 + 3 * f + 24 * d)));
        PlanetaPartials.poner(PlanetaPartials.CORONA, ms, b, l, 8, 8, 8);
        ms.popPose();
        ms.pushPose();
        ms.translate(0, 21.0 / 16 + 0.06 * f * Mth.sin(t * 0.07f), 0);
        ms.mulPose(Axis.YP.rotationDegrees(t * (0.6f + 2 * f)));
        PlanetaPartials.poner(PlanetaPartials.PUNTA, ms, b, f > 0.2f ? LightTexture.FULL_BRIGHT : l, 8, 8, 8);
        if (f > 0.02f || d > 0)
            Luz.cruz(b.getBuffer(Luz.BRILLO), ms.last().pose(), 0.5f + 0.15f * f + 2.4f * d, cr, cg, cb, Math.max(f * 0.7f, d));
        ms.popPose();
        if (d > 0) {
            var v = b.getBuffer(Luz.BRILLO);
            var m = ms.last().pose();
            for (int i = 0; i < 3; i++)
                for (int k = 0; k < 4; k++) {
                    float a = i * 1.0472f + t * 0.1f, w = (0.25f + 0.9f * d) * (k > 1 ? 1 : -1), y = k == 1 || k == 2 ? 120 : 1.2f;
                    v.addVertex(m, Mth.cos(a) * w, y, Mth.sin(a) * w).setUv(k > 1 ? 1 : 0, 0.5f).setColor(cr * d, cg * d, cb * d, 1f);
                }
        }
        ms.popPose();
    }

    @Override
    public boolean shouldRenderOffScreen(GeneradorDesastresBlockEntity be) {
        return true;
    }
}
