package com.voltaje.enjambre.client;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.voltaje.enjambre.VoltajeEnjambre;

import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Maneras de dibujar luz: suma su brillo a lo que hay detrás.  */
public final class LuzEnjambre extends RenderStateShard {

    public static final RenderType BRILLO = de("brillo"), LLAMA = de("llama"), ONDA = de("onda");

    /** Un rayo o una caja de luz normal, que se tapa con lo que tenga delante. */
    public static final RenderType HAZ = RenderType.create("voltaje_enjambre_haz", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS, 4096, false, false,
            RenderType.CompositeState.builder()
                    .setShaderState(POSITION_COLOR_SHADER)
                    .setTransparencyState(LIGHTNING_TRANSPARENCY)
                    .setCullState(NO_CULL)
                    .setWriteMaskState(COLOR_WRITE)
                    .createCompositeState(false));

    /** Lo que se ve siempre, haya lo que haya delante. */
    public static final RenderType ENCIMA = RenderType.create("voltaje_enjambre_encima", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS, 65536, false, false,
            RenderType.CompositeState.builder()
                    .setShaderState(POSITION_COLOR_SHADER)
                    .setTransparencyState(LIGHTNING_TRANSPARENCY)
                    .setDepthTestState(NO_DEPTH_TEST)
                    .setCullState(NO_CULL)
                    .setWriteMaskState(COLOR_WRITE)
                    .createCompositeState(false));

    private LuzEnjambre() {
        super("voltaje_enjambre_luz", () -> {
        }, () -> {
        });
    }

    public static ResourceLocation textura(String nombre) {
        return VoltajeEnjambre.rl("textures/luz/" + nombre + ".png");
    }

    private static RenderType de(String nombre) {
        return RenderType.create("voltaje_enjambre_luz_" + nombre, DefaultVertexFormat.POSITION_TEX_COLOR, VertexFormat.Mode.QUADS, 4096, false, false,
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

    /** Una cinta de luz entre dos puntos, siempre de cara a quien mira. Lo de cerca del ojo se afina para que no tape. */
    public static void haz(VertexConsumer vc, Matrix4f m, Vec3 a, Vec3 b, Vec3 ojo, float ancho, float r, float g, float bl, float alfa) {
        Vec3 d = b.subtract(a);
        if (d.lengthSqr() < 1e-4)
            return;
        Vec3 la = d.cross(a.subtract(ojo)), lb = d.cross(b.subtract(ojo));
        la = la.lengthSqr() < 1e-8 ? new Vec3(0, 1, 0) : la.normalize();
        lb = lb.lengthSqr() < 1e-8 ? la : lb.normalize();
        la = la.scale(ancho * Math.min(1, 0.12 + a.distanceTo(ojo) * 0.16));
        lb = lb.scale(ancho * Math.min(1, 0.12 + b.distanceTo(ojo) * 0.16));
        float rr = r * alfa, gg = g * alfa, bb = bl * alfa;
        // dos mitades: fuerte en el centro y nada en los bordes
        for (int k = -1; k <= 1; k += 2) {
            vc.addVertex(m, (float) a.x, (float) a.y, (float) a.z).setColor(rr, gg, bb, 1f);
            vc.addVertex(m, (float) b.x, (float) b.y, (float) b.z).setColor(rr, gg, bb, 1f);
            vc.addVertex(m, (float) (b.x + lb.x * k), (float) (b.y + lb.y * k), (float) (b.z + lb.z * k)).setColor(0f, 0f, 0f, 1f);
            vc.addVertex(m, (float) (a.x + la.x * k), (float) (a.y + la.y * k), (float) (a.z + la.z * k)).setColor(0f, 0f, 0f, 1f);
        }
    }

    /** El chorro de un propulsor: dos llamas cruzadas que salen hacia +y, con la punta a {@code largo}. Usa LLAMA. */
    public static void chorro(VertexConsumer vc, Matrix4f m, float ancho, float largo, float r, float g, float b, float a) {
        for (int e = 0; e < 2; e++) {
            float x = e == 0 ? ancho : 0, z = e == 0 ? 0 : ancho;
            vc.addVertex(m, -x, 0, -z).setUv(0, 0).setColor(r * a, g * a, b * a, 1f);
            vc.addVertex(m, x, 0, z).setUv(1, 0).setColor(r * a, g * a, b * a, 1f);
            vc.addVertex(m, x, largo, z).setUv(1, 1).setColor(r * a, g * a, b * a, 1f);
            vc.addVertex(m, -x, largo, -z).setUv(0, 1).setColor(r * a, g * a, b * a, 1f);
        }
    }

    /** Un aro tumbado en el suelo (usa ONDA). */
    public static void aro(VertexConsumer vc, Matrix4f m, float t, float r, float g, float b, float a) {
        for (int k = 0; k < 4; k++) {
            float u = k == 0 || k == 1 ? -1 : 1, v = k == 0 || k == 3 ? -1 : 1;
            vc.addVertex(m, u * t, 0, v * t).setUv((u + 1) / 2, (v + 1) / 2).setColor(r * a, g * a, b * a, 1f);
        }
    }
}
