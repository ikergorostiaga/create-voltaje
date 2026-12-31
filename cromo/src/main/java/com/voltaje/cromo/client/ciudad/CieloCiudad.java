package com.voltaje.cromo.client.ciudad;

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
import com.voltaje.cromo.client.LuzCromo;

import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** El cielo de la ciudad: siempre de noche, con el resplandor morado de tanta luz, más rascacielos en el horizonte, focos que barren las nubes y luces que van y vienen. */
public class CieloCiudad extends DimensionSpecialEffects {

    private static final int LADOS = 48;
    /** El color de la bruma, que es el del horizonte: así no se nota dónde se acaba lo que está cargado. */
    static final float NR = 0.135f, NG = 0.055f, NB = 0.185f;

    public CieloCiudad() {
        super(Float.NaN, true, SkyType.NONE, false, false);
    }

    @Override
    public Vec3 getBrightnessDependentFogColor(Vec3 color, float brillo) {
        return new Vec3(NR, NG, NB);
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

    @Override
    public boolean renderClouds(ClientLevel level, int ticks, float pt, PoseStack ms, double x, double y, double z, Matrix4f vista, Matrix4f proyeccion) {
        return true;
    }

    @Override
    public boolean renderSky(ClientLevel level, int ticks, float pt, Matrix4f vista, Camera camara, Matrix4f proyeccion, boolean niebla, Runnable ponerNiebla) {
        PoseStack ms = new PoseStack();
        ms.mulPose(vista);
        float t = ticks + pt;
        // cuanto más arriba se está, más se baja el horizonte
        float baja = Mth.clamp((float) (camara.getPosition().y - 60) / 180, 0, 1) * 9;
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.disableBlend();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        Matrix4f m = ms.last().pose();
        // la bóveda: del color de la bruma abajo a casi negro arriba
        float[] alto = { -100, -8, 6, 22, 55, 100 };
        float[][] c = { { 0.05f, 0.02f, 0.08f }, { NR, NG, NB }, { NR * 1.25f, NG * 1.1f, NB * 1.15f }, { 0.085f, 0.035f, 0.135f }, { 0.03f, 0.015f, 0.06f }, { 0.012f, 0.008f, 0.03f } };
        for (int k = 0; k + 1 < alto.length; k++) {
            BufferBuilder bb = Tesselator.getInstance().begin(VertexFormat.Mode.TRIANGLE_STRIP, DefaultVertexFormat.POSITION_COLOR);
            for (int i = 0; i <= LADOS; i++) {
                float a = i * Mth.TWO_PI / LADOS;
                // hacia un lado, el centro: más claro y más rosa
                float mas = 1 + 0.35f * Math.max(0, Mth.cos(a - 0.8f)), y0 = alto[k], y1 = alto[k + 1], r0 = radio(y0), r1 = radio(y1);
                bb.addVertex(m, Mth.cos(a) * r0, y0, Mth.sin(a) * r0).setColor(Math.min(1, c[k][0] * mas), c[k][1], c[k][2], 1);
                bb.addVertex(m, Mth.cos(a) * r1, y1, Mth.sin(a) * r1).setColor(Math.min(1, c[k + 1][0] * mas), c[k + 1][1], c[k + 1][2], 1);
            }
            BufferUploader.drawWithShader(bb.buildOrThrow());
        }
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        // dos filas de rascacielos: la de atrás, más alta y más borrosa
        horizonte(m, "horizonte_lejos", 98, 34 - baja, -7 - baja, 0.62f, t * 0.0000f, 3);
        horizonte(m, "horizonte", 90, 21 - baja, -7 - baja, 0.95f, 0.37f, 4);
        // los focos, por delante de la noche y por detrás de nada
        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        for (int i = 0; i < 5; i++)
            foco(ms, i * 1.31f + 0.4f, 24 * Mth.sin(t * 0.006f + i * 2.1f), 10 * Mth.sin(t * 0.0045f + i * 1.3f), i);
        // y el tráfico de muy lejos: puntos que siguen su carril
        RenderSystem.setShaderTexture(0, LuzCromo.textura("brillo"));
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        BufferBuilder bb = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        for (int i = 0; i < 90; i++) {
            int fila = i % 6;
            float sentido = fila % 2 == 0 ? 1 : -1, a = i * 2.39996f + sentido * t * (0.00035f + fila * 0.00006f), y = 3 + fila * 3.1f - baja + 0.6f * Mth.sin(a * 3 + fila);
            float s = 0.45f + (i * 37 % 10) * 0.03f;
            boolean rojo = sentido > 0;
            punto(bb, m, a, y, s, rojo ? 0.95f : 0.85f, rojo ? 0.22f : 0.88f, rojo ? 0.20f : 1);
        }
        BufferUploader.drawWithShader(bb.buildOrThrow());
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
        return true;
    }

    private static float radio(float y) {
        return Mth.sqrt(Math.max(0, 101 * 101 - y * y));
    }

    /** Un cilindro con el dibujo dando la vuelta varias veces. */
    private static void horizonte(Matrix4f m, String dibujo, float r, float arriba, float abajo, float luz, float giro, int veces) {
        RenderSystem.setShaderTexture(0, LuzCromo.textura(dibujo));
        BufferBuilder bb = Tesselator.getInstance().begin(VertexFormat.Mode.TRIANGLE_STRIP, DefaultVertexFormat.POSITION_TEX_COLOR);
        for (int i = 0; i <= LADOS; i++) {
            float a = i * Mth.TWO_PI / LADOS + giro, u = i * veces / (float) LADOS;
            bb.addVertex(m, Mth.cos(a) * r, abajo, Mth.sin(a) * r).setUv(u, 1).setColor(luz, luz, luz, 1);
            bb.addVertex(m, Mth.cos(a) * r, arriba, Mth.sin(a) * r).setUv(u, 0).setColor(luz, luz, luz, 1);
        }
        BufferUploader.drawWithShader(bb.buildOrThrow());
    }

    private static void foco(PoseStack ms, float donde, float lado, float inclina, int cual) {
        ms.pushPose();
        ms.mulPose(Axis.YP.rotation(donde));
        ms.translate(0, -6, 86);
        ms.mulPose(Axis.ZP.rotationDegrees(lado));
        ms.mulPose(Axis.XP.rotationDegrees(-14 + inclina));
        Matrix4f m = ms.last().pose();
        float[] c = cual % 2 == 0 ? new float[] { 0.45f, 0.65f, 1 } : new float[] { 0.95f, 0.45f, 0.85f };
        BufferBuilder bb = Tesselator.getInstance().begin(VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION_COLOR);
        for (int s = -1; s <= 1; s += 2) {
            bb.addVertex(m, 0, 0, 0).setColor(c[0], c[1], c[2], 0.20f);
            bb.addVertex(m, 0, 75, 0).setColor(c[0], c[1], c[2], 0.03f);
            bb.addVertex(m, s * 7, 75, 0).setColor(c[0], c[1], c[2], 0f);
        }
        BufferUploader.drawWithShader(bb.buildOrThrow());
        ms.popPose();
    }

    private static void punto(BufferBuilder bb, Matrix4f m, float a, float y, float s, float r, float g, float b) {
        float x = Mth.cos(a) * 84, z = Mth.sin(a) * 84, lx = -Mth.sin(a) * s, lz = Mth.cos(a) * s;
        bb.addVertex(m, x - lx, y - s, z - lz).setUv(0, 0).setColor(r, g, b, 1);
        bb.addVertex(m, x + lx, y - s, z + lz).setUv(1, 0).setColor(r, g, b, 1);
        bb.addVertex(m, x + lx, y + s, z + lz).setUv(1, 1).setColor(r, g, b, 1);
        bb.addVertex(m, x - lx, y + s, z - lz).setUv(0, 1).setColor(r, g, b, 1);
    }
}
