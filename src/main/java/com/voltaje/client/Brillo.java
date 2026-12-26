package com.voltaje.client;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.voltaje.Voltaje;

import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

/** Resplandores: suman su luz a lo que hay detrás, sin sombras y sin tapar nada. */
final class Brillo extends RenderStateShard {

    static final RenderType TIPO = RenderType.create("voltaje_brillo", DefaultVertexFormat.POSITION_TEX_COLOR, VertexFormat.Mode.QUADS, 4096, false, false,
            RenderType.CompositeState.builder()
                    .setShaderState(new ShaderStateShard(GameRenderer::getPositionTexColorShader))
                    .setTextureState(new TextureStateShard(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "textures/luz/brillo.png"), true, false))
                    .setTransparencyState(LIGHTNING_TRANSPARENCY)
                    .setCullState(NO_CULL)
                    .setWriteMaskState(COLOR_WRITE)
                    .createCompositeState(false));

    private Brillo() {
        super("voltaje_brillo", () -> {
        }, () -> {
        });
    }

    /** Un resplandor en el origen que se ve igual desde cualquier lado: tres cuadrados cruzados. */
    static void cruz(VertexConsumer vc, Matrix4f m, float t, float r, float g, float b, float a) {
        cruz(vc, m, Vec3.ZERO, t, r, g, b, a);
    }

    static void cruz(VertexConsumer vc, Matrix4f m, Vec3 c, float t, float r, float g, float b, float a) {
        float[][] ejes = { { 1, 0, 0, 0, 1, 0 }, { 0, 0, 1, 0, 1, 0 }, { 1, 0, 0, 0, 0, 1 } };
        for (float[] e : ejes)
            for (int k = 0; k < 4; k++) {
                float u = k == 0 || k == 1 ? -1 : 1, v = k == 0 || k == 3 ? -1 : 1;
                vc.addVertex(m, (float) c.x + (e[0] * u + e[3] * v) * t, (float) c.y + (e[1] * u + e[4] * v) * t, (float) c.z + (e[2] * u + e[5] * v) * t)
                        .setUv((u + 1) / 2, (v + 1) / 2).setColor(r * a, g * a, b * a, 1f);
            }
    }
}
