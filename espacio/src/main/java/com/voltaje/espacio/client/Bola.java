package com.voltaje.espacio.client;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;

import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Una bola de verdad, hecha a gajos, con la textura enrollada: el centro del dibujo queda mirando hacia +z. */
final class Bola extends RenderStateShard {

    private Bola() {
        super("voltaje_espacio_bola", () -> {
        }, () -> {
        });
    }

    /** Cristal con su propia textura: se ve lo de dentro y lo de detrás. */
    static RenderType cristal(ResourceLocation t) {
        return RenderType.create("voltaje_espacio_bola", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 4096, false, true,
                RenderType.CompositeState.builder()
                        .setShaderState(RENDERTYPE_ENTITY_TRANSLUCENT_SHADER)
                        .setTextureState(new TextureStateShard(t, false, false))
                        .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                        .setCullState(NO_CULL)
                        .setLightmapState(LIGHTMAP)
                        .setOverlayState(OVERLAY)
                        .setWriteMaskState(COLOR_WRITE)
                        .createCompositeState(false));
    }

    static void dibujar(PoseStack.Pose p, VertexConsumer vc, float radio, int gajos, int bandas, int luz, int color) {
        for (int j = 0; j < bandas; j++)
            for (int i = 0; i < gajos; i++) {
                float u0 = i / (float) gajos, u1 = (i + 1) / (float) gajos, v0 = j / (float) bandas, v1 = (j + 1) / (float) bandas;
                punto(p, vc, radio, u0, v0, luz, color);
                punto(p, vc, radio, u0, v1, luz, color);
                punto(p, vc, radio, u1, v1, luz, color);
                punto(p, vc, radio, u1, v0, luz, color);
            }
    }

    private static void punto(PoseStack.Pose p, VertexConsumer vc, float radio, float u, float v, int luz, int color) {
        float a = (u - 0.5f) * Mth.TWO_PI, b = v * Mth.PI, s = Mth.sin(b), nx = Mth.sin(a) * s, ny = Mth.cos(b), nz = Mth.cos(a) * s;
        vc.addVertex(p, nx * radio, ny * radio, nz * radio).setColor(color).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(luz).setNormal(p, nx, ny, nz);
    }
}
