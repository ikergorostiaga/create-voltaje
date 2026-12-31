package com.voltaje.feria.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;
import com.voltaje.feria.AparatoBlock;
import com.voltaje.feria.gente.TaquillaBlockEntity;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;

/** La taquilla: el toldo de rayas, el cartel con las estrellas del parque y lo que cuesta entrar. */
public class TaquillaRenderer extends SafeBlockEntityRenderer<TaquillaBlockEntity> {

    public TaquillaRenderer(BlockEntityRendererProvider.Context c) {
    }

    @Override
    protected void renderSafe(TaquillaBlockEntity be, float pt, PoseStack ms, MultiBufferSource b, int luz, int tapa) {
        int l = be.getLevel() == null || be.isVirtual() ? LightTexture.FULL_BRIGHT : LevelRenderer.getLightColor(be.getLevel(), be.getBlockPos().above(2));
        ms.pushPose();
        ms.translate(0.5, 0, 0.5);
        ms.mulPose(Axis.YP.rotationDegrees(-be.getBlockState().getValue(AparatoBlock.FRENTE).toYRot()));
        ms.pushPose();
        ms.translate(0, 2, 0);
        FeriaPartials.poner(FeriaPartials.TOLDO, ms, b, l);
        ms.popPose();
        boolean va = be.enMarcha();
        ms.pushPose();
        ms.translate(0, 2.86, 8.15 / 16);
        int n = Math.round(be.estrellas());
        Letrero.poner(ms, b, va ? "★".repeat(n) + "☆".repeat(5 - n) : "CERRADO", 0.022f, 1.1f, va ? 0xFFFFD24A : 0xFFFF6A5A);
        ms.translate(0, 0.22, 0);
        Letrero.poner(ms, b, "FERIA", 0.024f, 1.1f, 0xFFFFFFFF);
        ms.popPose();
        ms.pushPose();
        ms.translate(0, 11.4 / 16, 8.12 / 16);
        Letrero.poner(ms, b, "Entrada: " + be.precio, 0.013f, 0.8f, 0xFF6FE08A);
        ms.popPose();
        if (va) {
            var vc = b.getBuffer(Luz.BOMBILLA);
            float t = be.ticks + pt;
            for (int i = 0; i < 16; i++) {
                // alrededor del cartel
                float x = i < 6 ? -0.72f + i * 0.288f : i < 8 ? 0.72f : i < 14 ? 0.72f - (i - 8) * 0.288f : -0.72f, y = i < 6 ? 3.26f : i < 8 ? 3.08f - (i - 6) * 0.18f : i < 14 ? 2.7f : 2.88f + (i - 14) * 0.18f;
                float k = 0.3f + 0.7f * Mth.square(Mth.sin(t * 0.12f - i * 0.4f));
                ms.pushPose();
                ms.translate(x, y, 8.6 / 16);
                Luz.cruz(vc, ms.last().pose(), 0.085f, 1, 0.8f, 0.45f, k);
                ms.popPose();
            }
        }
        ms.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(TaquillaBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(1, 0, 1).expandTowards(0, 3, 0);
    }
}
