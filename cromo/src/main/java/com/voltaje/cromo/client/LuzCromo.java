package com.voltaje.cromo.client;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.voltaje.cromo.VoltajeCromo;

import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.AABB;

/** Maneras de dibujar luz: suma su brillo a lo que hay detrás. Y las dos del ojo táctico, que se ven a través de las paredes. */
public final class LuzCromo extends RenderStateShard {

    public static final RenderType BRILLO = de("brillo"), MONITOR = de("monitor"), ONDA = de("onda");

    /** Lo que queda tapado por algo: solo se dibuja detrás de las paredes. */
    public static final RenderType DETRAS = RenderType.create("voltaje_cromo_detras", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS, 65536, false, false,
            RenderType.CompositeState.builder()
                    .setShaderState(POSITION_COLOR_SHADER)
                    .setTransparencyState(LIGHTNING_TRANSPARENCY)
                    .setDepthTestState(GREATER_DEPTH_TEST)
                    .setWriteMaskState(COLOR_WRITE)
                    .createCompositeState(false));

    /** Un rayo o una caja de luz normal, que se tapa con lo que tenga delante. */
    public static final RenderType HAZ = RenderType.create("voltaje_cromo_haz", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS, 4096, false, false,
            RenderType.CompositeState.builder()
                    .setShaderState(POSITION_COLOR_SHADER)
                    .setTransparencyState(LIGHTNING_TRANSPARENCY)
                    .setCullState(NO_CULL)
                    .setWriteMaskState(COLOR_WRITE)
                    .createCompositeState(false));

    /** Lo que se ve siempre, haya lo que haya delante. */
    public static final RenderType ENCIMA = RenderType.create("voltaje_cromo_encima", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS, 65536, false, false,
            RenderType.CompositeState.builder()
                    .setShaderState(POSITION_COLOR_SHADER)
                    .setTransparencyState(LIGHTNING_TRANSPARENCY)
                    .setDepthTestState(NO_DEPTH_TEST)
                    .setCullState(NO_CULL)
                    .setWriteMaskState(COLOR_WRITE)
                    .createCompositeState(false));

    /** Cajas lisas de un color, que tapan lo de detrás: con ellas está hecho lo que vive en la red. */
    public static final RenderType SOLIDO = RenderType.create("voltaje_cromo_solido", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS, 65536, false, false,
            RenderType.CompositeState.builder()
                    .setShaderState(POSITION_COLOR_SHADER)
                    .setTransparencyState(NO_TRANSPARENCY)
                    .setCullState(NO_CULL)
                    .createCompositeState(false));

    private LuzCromo() {
        super("voltaje_cromo_luz", () -> {
        }, () -> {
        });
    }

    public static ResourceLocation textura(String nombre) {
        return VoltajeCromo.rl("textures/luz/" + nombre + ".png");
    }

    private static final java.util.Map<ResourceLocation, RenderType> PANTALLAS = new java.util.HashMap<>(), HOLOGRAMAS = new java.util.HashMap<>();

    /** Una pantalla encendida: su dibujo tal cual, sin sombras. */
    public static RenderType pantalla(ResourceLocation t) {
        return PANTALLAS.computeIfAbsent(t, x -> RenderType.create("voltaje_cromo_pantalla", DefaultVertexFormat.POSITION_TEX_COLOR, VertexFormat.Mode.QUADS, 512, false, false,
                RenderType.CompositeState.builder()
                        .setShaderState(new ShaderStateShard(GameRenderer::getPositionTexColorShader))
                        .setTextureState(new TextureStateShard(x, true, false))
                        .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                        .setCullState(NO_CULL)
                        .createCompositeState(false)));
    }

    /** Lo mismo, pero hecho de luz: se ve a través. */
    public static RenderType holograma(ResourceLocation t) {
        return HOLOGRAMAS.computeIfAbsent(t, x -> RenderType.create("voltaje_cromo_holograma", DefaultVertexFormat.POSITION_TEX_COLOR, VertexFormat.Mode.QUADS, 2048, false, true,
                RenderType.CompositeState.builder()
                        .setShaderState(new ShaderStateShard(GameRenderer::getPositionTexColorShader))
                        .setTextureState(new TextureStateShard(x, true, false))
                        .setTransparencyState(LIGHTNING_TRANSPARENCY)
                        .setCullState(NO_CULL)
                        .setWriteMaskState(COLOR_WRITE)
                        .createCompositeState(false)));
    }

    private static RenderType de(String nombre) {
        return RenderType.create("voltaje_cromo_luz_" + nombre, DefaultVertexFormat.POSITION_TEX_COLOR, VertexFormat.Mode.QUADS, 4096, false, false,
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
    public static void cruz(VertexConsumer vc, Matrix4f m, float t, float r, float g, float b, float a) {
        float[][] ejes = { { 1, 0, 0, 0, 1, 0 }, { 0, 0, 1, 0, 1, 0 }, { 1, 0, 0, 0, 0, 1 } };
        for (float[] e : ejes)
            for (int k = 0; k < 4; k++) {
                float u = k == 0 || k == 1 ? -1 : 1, v = k == 0 || k == 3 ? -1 : 1;
                vc.addVertex(m, (e[0] * u + e[3] * v) * t, (e[1] * u + e[4] * v) * t, (e[2] * u + e[5] * v) * t)
                        .setUv((u + 1) / 2, (v + 1) / 2).setColor(r * a, g * a, b * a, 1f);
            }
    }

    /** Las seis caras de una caja, de un color. */
    public static void caja(VertexConsumer vc, Matrix4f m, AABB c, float r, float g, float b, float a) {
        float x0 = (float) c.minX, y0 = (float) c.minY, z0 = (float) c.minZ, x1 = (float) c.maxX, y1 = (float) c.maxY, z1 = (float) c.maxZ;
        float[][] v = { { x0, y0, z0, x0, y1, z0, x1, y1, z0, x1, y0, z0 }, { x1, y0, z1, x1, y1, z1, x0, y1, z1, x0, y0, z1 },
                { x0, y0, z1, x0, y1, z1, x0, y1, z0, x0, y0, z0 }, { x1, y0, z0, x1, y1, z0, x1, y1, z1, x1, y0, z1 },
                { x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0 }, { x0, y0, z1, x0, y0, z0, x1, y0, z0, x1, y0, z1 } };
        for (float[] f : v)
            for (int k = 0; k < 4; k++)
                vc.addVertex(m, f[k * 3], f[k * 3 + 1], f[k * 3 + 2]).setColor(r * a, g * a, b * a, 1f);
    }

    /** Las doce aristas, gordas. */
    public static void marco(VertexConsumer vc, Matrix4f m, AABB c, float t, float r, float g, float b, float a) {
        double[] x = { c.minX, c.maxX }, y = { c.minY, c.maxY }, z = { c.minZ, c.maxZ };
        for (int i = 0; i < 2; i++)
            for (int j = 0; j < 2; j++) {
                caja(vc, m, new AABB(x[0], y[i] - t, z[j] - t, x[1], y[i] + t, z[j] + t), r, g, b, a);
                caja(vc, m, new AABB(x[i] - t, y[0], z[j] - t, x[i] + t, y[1], z[j] + t), r, g, b, a);
                caja(vc, m, new AABB(x[i] - t, y[j] - t, z[0], x[i] + t, y[j] + t, z[1]), r, g, b, a);
            }
    }
}
