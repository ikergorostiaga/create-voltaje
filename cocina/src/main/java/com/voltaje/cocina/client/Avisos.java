package com.voltaje.cocina.client;

import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** Los avisos que flotan encima de los fogones: el anillo de lo que falta, el visto de que está listo y el peligro de que se queme. */
final class Avisos {

    private Avisos() {
    }

    /** Se pone mirando a la cámara, a esa altura. */
    private static void mira(PoseStack ms, float alto, float k) {
        ms.translate(0, alto, 0);
        // se quita el giro que ya lleve la máquina, para que mire siempre de frente
        var q = new org.joml.Quaternionf();
        ms.last().pose().getNormalizedRotation(q).invert();
        ms.mulPose(q);
        ms.mulPose(Minecraft.getInstance().getEntityRenderDispatcher().cameraOrientation());
        ms.scale(k, k, k);
    }

    static void progreso(PoseStack ms, MultiBufferSource b, float alto, float cuanto, int color) {
        ms.pushPose();
        mira(ms, alto, 0.2f);
        CocinaPartials.anillo(ms, b, 0.52f, 1.08f, 0, 1, 0xC0141A22);
        CocinaPartials.anillo(ms, b, 0.62f, 0.98f, 0.01f, cuanto, color);
        ms.popPose();
    }

    /** Está en su punto. Lo que queda es cuánto le falta para dejar de estarlo. */
    static void listo(PoseStack ms, MultiBufferSource b, float alto, float t, float queda) {
        ms.pushPose();
        mira(ms, alto + 0.03f * Mth.sin(t * 0.25f), 0.24f + 0.02f * Mth.sin(t * 0.5f));
        CocinaPartials.anillo(ms, b, 0, 1.08f, 0, 1, 0xE01E5A2C);
        CocinaPartials.anillo(ms, b, 0.8f, 1, 0.01f, queda, 0xFF7CF09A);
        ms.translate(0, 0, 0.03);
        Letrero.poner(ms, b, "✔", 0.14f, 1.2f, 0xFFFFFFFF);
        ms.popPose();
    }

    /** Se está pasando: parpadea cada vez más deprisa. */
    static void peligro(PoseStack ms, MultiBufferSource b, float alto, float t, float queda) {
        boolean rojo = Mth.sin(t * (0.6f + 1.1f * (1 - queda))) > 0;
        ms.pushPose();
        mira(ms, alto, rojo ? 0.27f : 0.24f);
        CocinaPartials.anillo(ms, b, 0, 1.08f, 0, 1, rojo ? 0xF0D8301E : 0xE0702014);
        CocinaPartials.anillo(ms, b, 0.8f, 1, 0.01f, queda, 0xFFFFD24A);
        ms.translate(0, 0, 0.03);
        Letrero.poner(ms, b, "!", 0.17f, 1.2f, 0xFFFFFFFF);
        ms.popPose();
    }

    /** Los ingredientes que lleva dentro, en fila. */
    static void fila(PoseStack ms, MultiBufferSource b, float alto, List<ItemStack> hay) {
        if (hay.isEmpty())
            return;
        Minecraft mc = Minecraft.getInstance();
        ms.pushPose();
        mira(ms, alto, 0.24f);
        float an = hay.size() * 1.1f;
        CocinaPartials.cuadro(ms, b, -an / 2 - 0.15f, -0.65f, an / 2 + 0.15f, 0.65f, -0.02f, 0xB0141A22);
        for (int i = 0; i < hay.size(); i++) {
            ms.pushPose();
            ms.translate(-an / 2 + 0.55f + i * 1.1f, 0, 0.03);
            ms.scale(1, 1, 0.05f);
            mc.getItemRenderer().renderStatic(hay.get(i), ItemDisplayContext.GUI, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, ms, b, mc.level, 0);
            ms.popPose();
        }
        ms.popPose();
    }

    /** Si el jugador está lo bastante cerca como para que le interesen los avisos. */
    static boolean cerca(net.minecraft.core.BlockPos p, double d) {
        var c = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        return c.distanceToSqr(p.getCenter()) < d * d;
    }
}
