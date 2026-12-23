package com.voltaje.defensa.client;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.voltaje.defensa.VoltajeDefensa;

import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

/** Maneras de dibujar luz con textura: suma su brillo a lo que hay detrás, sin sombras y sin tapar nada. */
final class Luz extends RenderStateShard {

    static final RenderType HAZ = de("haz"), PLASMA = de("plasma"), BRILLO = de("brillo"), ONDA = de("onda"), DIANA = de("diana");
    /** El plasma, pero tapando lo que hay detrás (las nubes, el agua...): se dibuja el último. */
    static final RenderType PLASMA_TAPA = crear("voltaje_defensa_luz_tapa", textura("plasma"), false, true);
    /** La diana vista a través del suelo y de las paredes. */
    static final RenderType DIANA_TRAS = crear("voltaje_defensa_luz_tras", textura("diana"), true, false);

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
