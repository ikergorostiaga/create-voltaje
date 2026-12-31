package com.voltaje.planeta.client;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.voltaje.planeta.VoltajePlaneta;

import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;

/** Maneras de dibujar luz con textura: suma su brillo a lo que hay detrás, sin sombras y sin tapar nada. */
final class Luz extends RenderStateShard {

    /** Un resplandor redondo, y la malla de la zona protegida. */
    static final RenderType BRILLO = de("brillo"), ZONA = de("zona");

    private Luz() {
        super("voltaje_planeta_luz", () -> {
        }, () -> {
        });
    }

    private static RenderType de(String nombre) {
        return RenderType.create("voltaje_planeta_luz_" + nombre, DefaultVertexFormat.POSITION_TEX_COLOR, VertexFormat.Mode.QUADS, 4096, false, false,
                RenderType.CompositeState.builder()
                        .setShaderState(new ShaderStateShard(GameRenderer::getPositionTexColorShader))
                        .setTextureState(new TextureStateShard(VoltajePlaneta.rl("textures/luz/" + nombre + ".png"), true, false))
                        .setTransparencyState(LIGHTNING_TRANSPARENCY)
                        .setCullState(NO_CULL)
                        .setDepthTestState(LEQUAL_DEPTH_TEST)
                        .setWriteMaskState(COLOR_WRITE)
                        .createCompositeState(false));
    }

    /** Un resplandor en el origen que se ve igual desde cualquier lado: tres cuadrados cruzados (usa BRILLO). */
    static void cruz(VertexConsumer vc, Matrix4f m, float t, float r, float g, float b, float a) {
        float[][] ejes = { { 1, 0, 0, 0, 1, 0 }, { 0, 0, 1, 0, 1, 0 }, { 1, 0, 0, 0, 0, 1 } };
        for (float[] e : ejes)
            for (int k = 0; k < 4; k++) {
                float u = k == 0 || k == 1 ? -1 : 1, v = k == 0 || k == 3 ? -1 : 1;
                vc.addVertex(m, (e[0] * u + e[3] * v) * t, (e[1] * u + e[4] * v) * t, (e[2] * u + e[5] * v) * t).setUv((u + 1) / 2, (v + 1) / 2)
                        .setColor(r * a, g * a, b * a, 1f);
            }
    }
}
