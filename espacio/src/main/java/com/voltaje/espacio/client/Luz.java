package com.voltaje.espacio.client;

import java.util.OptionalDouble;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.voltaje.espacio.VoltajeEspacio;

import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;

/** Maneras de dibujar luz con textura: suma su brillo a lo que hay detrás, sin sombras y sin tapar nada. */
final class Luz extends RenderStateShard {

    /** Un resplandor redondo, la llama de un cohete (la base arriba) y las rayas de una burbuja. */
    static final RenderType BRILLO = de("brillo"), LLAMA = de("llama"), BURBUJA = de("burbuja");

    /** El agua del portal estelar: una capa que tapa lo de detrás y otra que solo suma brillo. */
    static final RenderType AGUA = RenderType.create("voltaje_espacio_agua", DefaultVertexFormat.POSITION_TEX_COLOR, VertexFormat.Mode.QUADS, 65536, false, false,
            RenderType.CompositeState.builder()
                    .setShaderState(new ShaderStateShard(GameRenderer::getPositionTexColorShader))
                    .setTextureState(new TextureStateShard(textura("portal"), true, false))
                    .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                    .setCullState(NO_CULL)
                    .setDepthTestState(LEQUAL_DEPTH_TEST)
                    .setWriteMaskState(COLOR_DEPTH_WRITE)
                    .createCompositeState(false)), REFLEJO = de("portal");

    /** Los cristales de la cabina: como el cristal tintado, pero sin tapar lo que queda detrás. */
    static final RenderType CRISTAL = RenderType.create("voltaje_espacio_cristal", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 1536, false, true,
            RenderType.CompositeState.builder()
                    .setShaderState(RENDERTYPE_ENTITY_TRANSLUCENT_CULL_SHADER)
                    .setTextureState(new TextureStateShard(TextureAtlas.LOCATION_BLOCKS, false, false))
                    .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                    .setLightmapState(LIGHTMAP)
                    .setOverlayState(OVERLAY)
                    .setWriteMaskState(COLOR_WRITE)
                    .createCompositeState(false));

    /** Líneas que se ven a través de la roca: las del escáner de la nave minera. */
    static final RenderType LINEAS = RenderType.create("voltaje_espacio_lineas", DefaultVertexFormat.POSITION_COLOR_NORMAL, VertexFormat.Mode.LINES, 1536,
            RenderType.CompositeState.builder()
                    .setShaderState(RENDERTYPE_LINES_SHADER)
                    .setLineState(new LineStateShard(OptionalDouble.of(2.5)))
                    .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                    .setDepthTestState(NO_DEPTH_TEST)
                    .setCullState(NO_CULL)
                    .setWriteMaskState(COLOR_WRITE)
                    .createCompositeState(false));

    private Luz() {
        super("voltaje_espacio_luz", () -> {
        }, () -> {
        });
    }

    static ResourceLocation textura(String nombre) {
        return VoltajeEspacio.rl("textures/luz/" + nombre + ".png");
    }

    private static RenderType de(String nombre) {
        return RenderType.create("voltaje_espacio_luz_" + nombre, DefaultVertexFormat.POSITION_TEX_COLOR, VertexFormat.Mode.QUADS, 4096, false, false,
                RenderType.CompositeState.builder()
                        .setShaderState(new ShaderStateShard(GameRenderer::getPositionTexColorShader))
                        .setTextureState(new TextureStateShard(textura(nombre), true, false))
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

    /** Una llama hacia abajo desde el origen, de ese ancho y ese largo: dos planos cruzados que ondean (usa LLAMA). */
    static void llama(VertexConsumer vc, Matrix4f m, float ancho, float largo, float t, float r, float g, float b, float a) {
        for (int plano = 0; plano < 3; plano++) {
            float ang = plano * 1.0472f + t * 0.35f, cx = (float) Math.cos(ang) * ancho, cz = (float) Math.sin(ang) * ancho;
            float largoP = largo * (1 + 0.08f * (float) Math.sin(t * 2.3f + plano * 2));
            for (int k = 0; k < 4; k++) {
                float u = k == 0 || k == 1 ? -1 : 1;
                boolean abajo = k == 1 || k == 2;
                vc.addVertex(m, cx * u, abajo ? -largoP : 0, cz * u).setUv((u + 1) / 2, abajo ? 1 : 0).setColor(r * a, g * a, b * a, 1f);
            }
        }
    }
}
