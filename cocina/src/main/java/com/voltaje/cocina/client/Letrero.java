package com.voltaje.cocina.client;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;

/** Letras encendidas puestas en el mundo. */
final class Letrero {

    private Letrero() {
    }

    /** Centrado en el origen, mirando hacia +z. El tamaño es lo que mide cada punto de la letra. */
    static void poner(PoseStack ms, MultiBufferSource b, String s, float tam, float maximo, int color) {
        poner(ms, b, s, tam, maximo, color, LightTexture.FULL_BRIGHT);
    }

    /** Pintadas, no encendidas: con la luz que haya. */
    static void poner(PoseStack ms, MultiBufferSource b, String s, float tam, float maximo, int color, int luz) {
        Font f = Minecraft.getInstance().font;
        float an = f.width(s), k = Math.min(tam, maximo / Math.max(1, an));
        ms.pushPose();
        ms.scale(k, -k, k);
        f.drawInBatch(s, -an / 2 + 0.5f, -3.5f, color, false, ms.last().pose(), b, Font.DisplayMode.NORMAL, 0, luz);
        ms.popPose();
    }
}
