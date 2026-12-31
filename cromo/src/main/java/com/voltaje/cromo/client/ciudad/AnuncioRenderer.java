package com.voltaje.cromo.client.ciudad;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.voltaje.cromo.VoltajeCromo;
import com.voltaje.cromo.ciudad.bloque.AnuncioBlock;
import com.voltaje.cromo.ciudad.bloque.AnuncioBlockEntity;
import com.voltaje.cromo.client.LuzCromo;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Los anuncios: en una pared, una pantalla enorme que de vez en cuando falla; en el suelo, un holograma que siempre te mira. */
public class AnuncioRenderer implements BlockEntityRenderer<AnuncioBlockEntity> {

    private static final ResourceLocation[] DIBUJOS = new ResourceLocation[AnuncioBlockEntity.NOMBRES.length];
    /** El color de la luz que sale del proyector de cada holograma y de los rótulos. */
    private static final int[] LUCES = { 0x35E0FF, 0xFF48C8, 0xFF3A60, 0x46A8FF };

    static {
        for (int i = 0; i < DIBUJOS.length; i++)
            DIBUJOS[i] = VoltajeCromo.rl("textures/anuncio/" + i + ".png");
    }

    public AnuncioRenderer(BlockEntityRendererProvider.Context c) {
    }

    /** Cuando una pantalla falla: de 0 (apagada) a 1. */
    private static float fallo(long semilla, float t) {
        long tramo = (long) (t / 70) + semilla;
        if ((tramo * 0x9E3779B97F4A7C15L >>> 58) > 4)
            return 1;
        float f = t % 70;
        return f < 12 ? ((int) (f * 1.7f) % 3 == 0 ? 0.25f : 0.9f) : 1;
    }

    @Override
    public void render(AnuncioBlockEntity be, float pt, PoseStack ms, MultiBufferSource buffers, int luz, int capa) {
        float t = be.getLevel() == null ? 0 : (be.getLevel().getGameTime() % 240_000) + pt, w = be.ancho() / 2f, h = be.alto();
        long s = be.getBlockPos().asLong();
        int n = be.cual();
        ms.pushPose();
        ms.translate(0.5, 0, 0.5);
        if (be.holograma()) {
            float base = 0.32f;
            boolean gira = n >= 12 && n < 16;
            if (gira) {
                Vec3 c = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
                double dx = c.x - be.getBlockPos().getX() - 0.5, dz = c.z - be.getBlockPos().getZ() - 0.5;
                ms.mulPose(Axis.YP.rotationDegrees((float) Math.toDegrees(Math.atan2(dx, dz)) + 9 * Mth.sin(t * 0.021f + s)));
                base = 1.1f + 0.35f * Mth.sin(t * 0.03f);
            } else
                ms.mulPose(Axis.YP.rotationDegrees(-be.getBlockState().getValue(AnuncioBlock.FACING).toYRot()));
            Matrix4f m = ms.last().pose();
            int c = LUCES[(gira ? n - 12 : n) & 3];
            float r = (c >> 16 & 255) / 255f, g = (c >> 8 & 255) / 255f, b = (c & 255) / 255f;
            // el haz que sube del proyector
            VertexConsumer haz = buffers.getBuffer(LuzCromo.HAZ);
            float a = 0.13f + 0.03f * Mth.sin(t * 0.4f);
            haz.addVertex(m, -0.2f, 0.3f, 0).setColor(r * a * 2, g * a * 2, b * a * 2, 1);
            haz.addVertex(m, 0.2f, 0.3f, 0).setColor(r * a * 2, g * a * 2, b * a * 2, 1);
            haz.addVertex(m, w, base + h * 0.75f, 0).setColor(0f, 0f, 0f, 1);
            haz.addVertex(m, -w, base + h * 0.75f, 0).setColor(0f, 0f, 0f, 1);
            VertexConsumer vc = buffers.getBuffer(LuzCromo.holograma(DIBUJOS[n]));
            holograma(vc, m, w, base, h, t, s, gira ? 0.95f : 1.1f);
        } else {
            ms.mulPose(Axis.YP.rotationDegrees(-be.getBlockState().getValue(AnuncioBlock.FACING).toYRot()));
            Matrix4f m = ms.last().pose();
            float f = fallo(s, t), z = -0.32f;
            VertexConsumer vc = buffers.getBuffer(LuzCromo.pantalla(DIBUJOS[n]));
            cuadro(vc, m, -w, 0, w, h, z, 0, 0, 1, 1, f, f, f, 1);
            // la caja por detrás y por los lados, para que no sea una lámina
            float k = 0.05f;
            borde(vc, m, w, h, z, -0.5f, k);
        }
        ms.popPose();
    }

    private static void cuadro(VertexConsumer vc, Matrix4f m, float x0, float y0, float x1, float y1, float z, float u0, float v0, float u1, float v1, float r, float g, float b, float a) {
        // visto desde delante (+z), la izquierda del dibujo queda en -x
        vc.addVertex(m, x0, y0, z).setUv(u0, v1).setColor(r, g, b, a);
        vc.addVertex(m, x1, y0, z).setUv(u1, v1).setColor(r, g, b, a);
        vc.addVertex(m, x1, y1, z).setUv(u1, v0).setColor(r, g, b, a);
        vc.addVertex(m, x0, y1, z).setUv(u0, v0).setColor(r, g, b, a);
    }

    private static void borde(VertexConsumer vc, Matrix4f m, float w, float h, float z, float atras, float k) {
        float[][] l = { { -w, 0, -w, h }, { w, 0, w, h }, { -w, 0, w, 0 }, { -w, h, w, h } };
        for (float[] e : l) {
            vc.addVertex(m, e[0], e[1], z).setUv(0.01f, 0.01f).setColor(k, k, k * 1.4f, 1f);
            vc.addVertex(m, e[2], e[3], z).setUv(0.01f, 0.01f).setColor(k, k, k * 1.4f, 1f);
            vc.addVertex(m, e[2], e[3], atras).setUv(0.01f, 0.01f).setColor(k, k, k * 1.4f, 1f);
            vc.addVertex(m, e[0], e[1], atras).setUv(0.01f, 0.01f).setColor(k, k, k * 1.4f, 1f);
        }
    }

    /** A tiras: cada una se mueve un poco por su cuenta, y una más brillante va subiendo. */
    private static void holograma(VertexConsumer vc, Matrix4f m, float w, float base, float h, float t, long s, float fuerza) {
        int n = Math.max(6, Math.min(30, Math.round(h * 2.5f)));
        float sube = t * 0.012f % 1.3f;
        boolean salta = (int) (t / 4 + s) % 37 == 0;
        for (int i = 0; i < n; i++) {
            float a = i / (float) n, b = (i + 1) / (float) n;
            float dx = 0.012f * w * Mth.sin(t * 0.21f + i * 1.9f) + (salta && (i * 7 + (int) t) % 5 == 0 ? 0.12f * w : 0);
            float br = fuerza * (0.80f + 0.12f * Mth.sin(t * 0.5f + i * 2.2f) + (Math.abs(a - sube) < 0.04f ? 0.5f : 0));
            cuadro(vc, m, -w + dx, base + a * h, w + dx, base + b * h - h * 0.004f, 0, 0, 1 - b, 1, 1 - a, br, br, br, 1);
        }
    }

    @Override
    public boolean shouldRenderOffScreen(AnuncioBlockEntity be) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 192;
    }

    @Override
    public AABB getRenderBoundingBox(AnuncioBlockEntity be) {
        double w = be.ancho() / 2.0 + 1;
        return new AABB(be.getBlockPos()).inflate(w, 0, w).expandTowards(0, be.alto() + 2, 0);
    }
}
