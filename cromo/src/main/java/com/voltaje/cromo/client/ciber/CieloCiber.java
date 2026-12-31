package com.voltaje.cromo.client.ciber;

import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;

import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** El cielo de la red: la nada con una cuadrícula infinita abajo, columnas de datos que caen a lo lejos y el sol de alambre de cada servidor. */
public class CieloCiber extends DimensionSpecialEffects {

    /** El color de cada nivel de servidor. */
    static final float[][] COLOR = { { 0.12f, 0.75f, 1 }, { 1, 0.7f, 0.15f }, { 1, 0.16f, 0.3f }, { 0.68f, 0.25f, 1 } };

    public CieloCiber() {
        super(Float.NaN, false, SkyType.NONE, true, false);
    }

    /** El color que hace de fondo: casi negro, teñido. */
    static float[] fondo() {
        float[] c = COLOR[CiberCliente.nivel()];
        return new float[] { 0.012f + c[0] * 0.035f, 0.012f + c[1] * 0.03f, 0.028f + c[2] * 0.045f };
    }

    @Override
    public Vec3 getBrightnessDependentFogColor(Vec3 color, float brillo) {
        float[] f = fondo();
        return new Vec3(f[0], f[1], f[2]);
    }

    @Nullable
    @Override
    public float[] getSunriseColor(float hora, float pt) {
        return null;
    }

    @Override
    public boolean isFoggyAt(int x, int y) {
        return false;
    }

    /** Todo se ve: aquí la luz no viene de ninguna parte. */
    @Override
    public void adjustLightmapColors(ClientLevel level, float pt, float cielo, float bloque, float luzCielo, int pixelX, int pixelY, org.joml.Vector3f c) {
        c.set(Math.max(c.x, 0.62f), Math.max(c.y, 0.64f), Math.max(c.z, 0.7f));
    }

    @Override
    public boolean renderClouds(ClientLevel level, int ticks, float pt, PoseStack ms, double x, double y, double z, Matrix4f vista, Matrix4f proyeccion) {
        return true;
    }

    @Override
    public boolean renderSky(ClientLevel level, int ticks, float pt, Matrix4f vista, Camera camara, Matrix4f proyeccion, boolean niebla, Runnable ponerNiebla) {
        PoseStack ms = new PoseStack();
        ms.mulPose(vista);
        float t = ticks + pt;
        float[] c = COLOR[CiberCliente.nivel()], fondo = fondo();
        Vec3 ojo = camara.getPosition();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        Matrix4f m = ms.last().pose();
        // la bóveda
        BufferBuilder bb = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        float[] alto = { -100, -20, 8, 60, 100 };
        float[] claro = { 0.3f, 1, 1.9f, 0.7f, 0.25f };
        for (int k = 0; k + 1 < alto.length; k++)
            for (int i = 0; i < 24; i++) {
                float a = i * Mth.TWO_PI / 24, b = (i + 1) * Mth.TWO_PI / 24, r0 = radio(alto[k]), r1 = radio(alto[k + 1]);
                punto(bb, m, Mth.cos(a) * r0, alto[k], Mth.sin(a) * r0, fondo, claro[k], 1);
                punto(bb, m, Mth.cos(a) * r1, alto[k + 1], Mth.sin(a) * r1, fondo, claro[k + 1], 1);
                punto(bb, m, Mth.cos(b) * r1, alto[k + 1], Mth.sin(b) * r1, fondo, claro[k + 1], 1);
                punto(bb, m, Mth.cos(b) * r0, alto[k], Mth.sin(b) * r0, fondo, claro[k], 1);
            }
        BufferUploader.drawWithShader(bb.buildOrThrow());
        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        bb = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        // la cuadrícula: se mueve con quien mira, así que parece que está muy abajo
        float baja = -14 - (float) Mth.clamp((ojo.y - 70) * 0.12, 0, 14), paso = 9;
        float dx = (float) -Mth.positiveModulo(ojo.x * 0.25 + t * 0.02, paso), dz = (float) -Mth.positiveModulo(ojo.z * 0.25, paso);
        for (int i = -11; i <= 11; i++) {
            float x = i * paso + dx, z = i * paso + dz;
            for (int k = -11; k < 11; k++) {
                raya(bb, m, x, k * paso + dz, x, (k + 1) * paso + dz, baja, c, true);
                raya(bb, m, k * paso + dx, z, (k + 1) * paso + dx, z, baja, c, false);
            }
        }
        // los datos que corren por ella
        for (int i = 0; i < 26; i++) {
            float va = Mth.positiveModulo(t * (0.25f + i % 5 * 0.06f) + i * 53, 190) - 95, f = ((i * 7) % 21 - 10) * paso;
            boolean enX = i % 2 == 0;
            float x = enX ? va : f + dx, z = enX ? f + dz : va, l = 2.6f, w = 0.16f, alfa = 0.9f * Math.max(0, 1 - Mth.sqrt(x * x + z * z) / 96);
            caja(bb, m, x - (enX ? l : w), x + (enX ? l : w), z - (enX ? w : l), z + (enX ? w : l), baja + 0.02f, alfa);
        }
        // las columnas de datos, en el horizonte
        for (int i = 0; i < 64; i++) {
            float a = i * 2.39996f, r = 70 + (i * 37 % 25), x = Mth.cos(a) * r, z = Mth.sin(a) * r, ancho = 0.35f + (i % 4) * 0.22f, lx = -Mth.sin(a) * ancho, lz = Mth.cos(a) * ancho;
            float altura = 10 + (i * 13 % 40);
            quad(bb, m, x, z, lx, lz, -30, altura, c, 0.02f, 0.11f + 0.05f * Mth.sin(t * 0.03f + i));
            for (int k = 0; k < 3; k++) {
                float y = altura - Mth.positiveModulo(t * (0.2f + i % 7 * 0.05f) + k * 23 + i * 11, altura + 30);
                quad(bb, m, x, z, lx, lz, y - 3.5f, y, c, 0, 0.6f);
            }
        }
        BufferUploader.drawWithShader(bb.buildOrThrow());
        // el sol de alambre: cuadrados que giran uno dentro de otro, hacia el sur, que es hacia donde está el núcleo
        ms.pushPose();
        ms.translate(0, 26, 84);
        for (int i = 0; i < 7; i++) {
            ms.pushPose();
            ms.mulPose(Axis.ZP.rotationDegrees(t * (i % 2 == 0 ? 0.06f : -0.045f) * (1 + i * 0.35f) + i * 13));
            float l = 24 - i * 3.4f + 0.5f * Mth.sin(t * 0.02f + i), g = 0.22f;
            Matrix4f q = ms.last().pose();
            bb = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
            float alfa = 0.28f + i * 0.09f;
            for (int s = -1; s <= 1; s += 2) {
                plano(bb, q, -l, l, s * l - g, s * l + g, c, alfa);
                plano(bb, q, s * l - g, s * l + g, -l, l, c, alfa);
            }
            BufferUploader.drawWithShader(bb.buildOrThrow());
            ms.popPose();
        }
        ms.popPose();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
        return true;
    }

    private static float radio(float y) {
        return Mth.sqrt(Math.max(0, 100.5f * 100.5f - y * y));
    }

    private static void punto(BufferBuilder bb, Matrix4f m, float x, float y, float z, float[] c, float k, float a) {
        bb.addVertex(m, x, y, z).setColor(Math.min(1, c[0] * k), Math.min(1, c[1] * k), Math.min(1, c[2] * k), a);
    }

    /** Un trozo de raya de la cuadrícula: cuanto más lejos, más apagada. */
    private static void raya(BufferBuilder bb, Matrix4f m, float x0, float z0, float x1, float z1, float y, float[] c, boolean enZ) {
        float a0 = 0.5f * Math.max(0, 1 - Mth.sqrt(x0 * x0 + z0 * z0) / 96), a1 = 0.5f * Math.max(0, 1 - Mth.sqrt(x1 * x1 + z1 * z1) / 96), g = 0.07f, gx = enZ ? g : 0, gz = enZ ? 0 : g;
        if (a0 <= 0 && a1 <= 0)
            return;
        bb.addVertex(m, x0 - gx, y, z0 - gz).setColor(c[0], c[1], c[2], a0);
        bb.addVertex(m, x0 + gx, y, z0 + gz).setColor(c[0], c[1], c[2], a0);
        bb.addVertex(m, x1 + gx, y, z1 + gz).setColor(c[0], c[1], c[2], a1);
        bb.addVertex(m, x1 - gx, y, z1 - gz).setColor(c[0], c[1], c[2], a1);
    }

    private static void caja(BufferBuilder bb, Matrix4f m, float x0, float x1, float z0, float z1, float y, float a) {
        if (a <= 0)
            return;
        bb.addVertex(m, x0, y, z0).setColor(1, 1, 1, a);
        bb.addVertex(m, x0, y, z1).setColor(1, 1, 1, a);
        bb.addVertex(m, x1, y, z1).setColor(1, 1, 1, a);
        bb.addVertex(m, x1, y, z0).setColor(1, 1, 1, a);
    }

    private static void quad(BufferBuilder bb, Matrix4f m, float x, float z, float lx, float lz, float y0, float y1, float[] c, float a0, float a1) {
        bb.addVertex(m, x - lx, y0, z - lz).setColor(c[0], c[1], c[2], a0);
        bb.addVertex(m, x + lx, y0, z + lz).setColor(c[0], c[1], c[2], a0);
        bb.addVertex(m, x + lx, y1, z + lz).setColor(c[0], c[1], c[2], a1);
        bb.addVertex(m, x - lx, y1, z - lz).setColor(c[0], c[1], c[2], a1);
    }

    private static void plano(BufferBuilder bb, Matrix4f m, float x0, float x1, float y0, float y1, float[] c, float a) {
        bb.addVertex(m, x0, y0, 0).setColor(c[0], c[1], c[2], a);
        bb.addVertex(m, x1, y0, 0).setColor(c[0], c[1], c[2], a);
        bb.addVertex(m, x1, y1, 0).setColor(c[0], c[1], c[2], a);
        bb.addVertex(m, x0, y1, 0).setColor(c[0], c[1], c[2], a);
    }
}
