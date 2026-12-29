package com.voltaje.defensa.client;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.voltaje.defensa.VoltajeDefensa;

import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;

/** Maneras de dibujar luz con textura: suma su brillo a lo que hay detrás, sin sombras y sin tapar nada. */
final class Luz extends RenderStateShard {

    static final RenderType HAZ = de("haz"), PLASMA = de("plasma"), BRILLO = de("brillo"), ONDA = de("onda"), DIANA = de("diana");
    /** El plasma, pero tapando lo que hay detrás (las nubes, el agua...): se dibuja el último. */
    static final RenderType PLASMA_TAPA = crear("voltaje_defensa_luz_tapa", textura("plasma"), false, true);
    /** La diana vista a través del suelo y de las paredes. */
    static final RenderType DIANA_TRAS = crear("voltaje_defensa_luz_tras", textura("diana"), true, false);

    /** Humo y fuego de las explosiones grandes: tapa lo de detrás según lo espeso que sea, y se ordena de lejos a cerca. */
    static final RenderType HUMO = RenderType.create("voltaje_defensa_humo", DefaultVertexFormat.POSITION_TEX_COLOR, VertexFormat.Mode.QUADS, 65536, false, true,
            RenderType.CompositeState.builder()
                    .setShaderState(new ShaderStateShard(GameRenderer::getPositionTexColorShader))
                    .setTextureState(new TextureStateShard(textura("humo"), true, false))
                    .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                    .setCullState(NO_CULL)
                    .setDepthTestState(LEQUAL_DEPTH_TEST)
                    .setWriteMaskState(COLOR_WRITE)
                    .createCompositeState(false));

    /** La espuma de los barcos, encima del agua. */
    static final RenderType ESPUMA = RenderType.create("voltaje_defensa_espuma", DefaultVertexFormat.POSITION_TEX_COLOR, VertexFormat.Mode.QUADS, 65536, false, false,
            RenderType.CompositeState.builder()
                    .setShaderState(new ShaderStateShard(GameRenderer::getPositionTexColorShader))
                    .setTextureState(new TextureStateShard(textura("espuma"), false, false))
                    .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                    .setCullState(NO_CULL)
                    .setDepthTestState(LEQUAL_DEPTH_TEST)
                    .setWriteMaskState(COLOR_WRITE)
                    .createCompositeState(false));

    /** El disco borroso de un rotor: gris y medio transparente. */
    static final RenderType DISCO = RenderType.create("voltaje_defensa_disco", DefaultVertexFormat.POSITION_TEX_COLOR, VertexFormat.Mode.QUADS, 1536, false, true,
            RenderType.CompositeState.builder()
                    .setShaderState(new ShaderStateShard(GameRenderer::getPositionTexColorShader))
                    .setTextureState(new TextureStateShard(textura("disco"), true, false))
                    .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                    .setCullState(NO_CULL)
                    .setDepthTestState(LEQUAL_DEPTH_TEST)
                    .setWriteMaskState(COLOR_WRITE)
                    .createCompositeState(false));

    /** Los cristales de los vehículos: como el cristal tintado, pero sin tapar el agua ni las nubes que quedan detrás. */
    static final RenderType CRISTAL = RenderType.create("voltaje_defensa_cristal", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 1536, false, true,
            RenderType.CompositeState.builder()
                    .setShaderState(RENDERTYPE_ENTITY_TRANSLUCENT_CULL_SHADER)
                    .setTextureState(new TextureStateShard(TextureAtlas.LOCATION_BLOCKS, false, false))
                    .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                    .setLightmapState(LIGHTMAP)
                    .setOverlayState(OVERLAY)
                    .setWriteMaskState(COLOR_WRITE)
                    .createCompositeState(false));

    /** Lo mismo con una textura propia: las cúpulas de los platillos. */
    static RenderType cristalDe(ResourceLocation t) {
        return RenderType.create("voltaje_defensa_cupula", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 1536, false, true,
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

    private Luz() {
        super("voltaje_defensa_luz", () -> {
        }, () -> {
        });
    }

    private static ResourceLocation textura(String nombre) {
        return ResourceLocation.fromNamespaceAndPath(VoltajeDefensa.MOD_ID, "textures/luz/" + nombre + ".png");
    }

    private static RenderType de(String nombre) {
        return crear("voltaje_defensa_luz_" + nombre, textura(nombre), false, false);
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

    private static RenderType crear(String nombre, ResourceLocation t, boolean tras, boolean tapa) {
        return RenderType.create(nombre, DefaultVertexFormat.POSITION_TEX_COLOR, VertexFormat.Mode.QUADS, 4096, false, false,
                RenderType.CompositeState.builder()
                        .setShaderState(new ShaderStateShard(GameRenderer::getPositionTexColorShader))
                        .setTextureState(new TextureStateShard(t, true, false))
                        .setTransparencyState(LIGHTNING_TRANSPARENCY)
                        .setCullState(NO_CULL)
                        .setDepthTestState(tras ? NO_DEPTH_TEST : LEQUAL_DEPTH_TEST)
                        .setWriteMaskState(tapa ? COLOR_DEPTH_WRITE : COLOR_WRITE)
                        .createCompositeState(false));
    }
}
