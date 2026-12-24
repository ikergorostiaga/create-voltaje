package com.voltaje.espacio.client;

import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;

import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

/** El cielo de la Luna: negro también de día, con miles de estrellas, la Vía Láctea, un sol que deslumbra y la Tierra dando vueltas. */
public class CieloLunar extends DimensionSpecialEffects {

    /** Dónde está la Tierra: siempre en el mismo sitio, como la vería alguien en la Luna de verdad. */
    private static final Vector3f TIERRA = new Vector3f(0.25f, 0.62f, -0.75f).normalize();
    private static final float LEJOS = 100, RADIO = 13;
    private static final int GAJOS = 32, FRANJAS = 18;
    private VertexBuffer estrellas;

    public CieloLunar() {
        super(Float.NaN, true, SkyType.NONE, false, false);
    }

    @Override
    public Vec3 getBrightnessDependentFogColor(Vec3 color, float brillo) {
        return Vec3.ZERO;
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
    public boolean renderSnowAndRain(ClientLevel level, int ticks, float pt, LightTexture luz, double x, double y, double z) {
        return true;
    }

    @Override
    public boolean tickRain(ClientLevel level, int ticks, Camera camara) {
        return true;
    }

    @Override
    public boolean renderSky(ClientLevel level, int ticks, float pt, Matrix4f vista, Camera camara, Matrix4f proyeccion, boolean niebla, Runnable ponerNiebla) {
        PoseStack ms = new PoseStack();
        ms.mulPose(vista);
        float hora = level.getTimeOfDay(pt);
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);

        ms.pushPose();
        ms.mulPose(Axis.YP.rotationDegrees(-90));
        ms.mulPose(Axis.XP.rotationDegrees(hora * 360));
        if (estrellas == null)
            estrellas = hacerEstrellas();
        RenderSystem.setShaderColor(1, 1, 1, 1);
        estrellas.bind();
        estrellas.drawWithShader(ms.last().pose(), proyeccion, GameRenderer.getPositionColorShader());
        VertexBuffer.unbind();

        // el sol: un disco blanco y su resplandor
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        Matrix4f m = ms.last().pose();
        cuadro(m, "brillo", 46, 0.55f, 0.5f, 0.42f);
        cuadro(m, "brillo", 22, 0.9f, 0.85f, 0.75f);
        cuadro(m, "sol", 9, 1, 1, 1);
        ms.popPose();

        Vector3f sol = new Vector3f(0, 1, 0).rotate(new Quaternionf().rotateY(-Mth.HALF_PI).rotateX(hora * Mth.TWO_PI));
        tierra(ms.last().pose(), sol, (level.getDayTime() % 24000 + pt) / 24000f);

        RenderSystem.setShaderColor(1, 1, 1, 1);
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
        return true;
    }

    /** Un cuadrado mirando a la cámara, arriba del todo (donde está el sol antes de girar). */
    private static void cuadro(Matrix4f m, String textura, float t, float r, float g, float b) {
        RenderSystem.setShaderTexture(0, Luz.textura(textura));
        BufferBuilder bb = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        bb.addVertex(m, -t, LEJOS, -t).setUv(0, 0).setColor(r, g, b, 1);
        bb.addVertex(m, t, LEJOS, -t).setUv(1, 0).setColor(r, g, b, 1);
        bb.addVertex(m, t, LEJOS, t).setUv(1, 1).setColor(r, g, b, 1);
        bb.addVertex(m, -t, LEJOS, t).setUv(0, 1).setColor(r, g, b, 1);
        BufferUploader.drawWithShader(bb.buildOrThrow());
    }

    /** La Tierra: una bola con su mapa, la mitad que mira al sol iluminada, y la atmósfera alrededor. */
    private static void tierra(Matrix4f m, Vector3f sol, float dia) {
        Vector3f c = new Vector3f(TIERRA).mul(LEJOS);
        Vector3f lado = new Vector3f(TIERRA).cross(0, 1, 0).normalize(), alto = new Vector3f(lado).cross(TIERRA).normalize();
        // la atmósfera, azul, más fuerte por donde le da el sol
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        RenderSystem.setShaderTexture(0, Luz.textura("atmosfera"));
        BufferBuilder bb = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        float t = RADIO * 1.42f;
        for (int k = 0; k < 4; k++) {
            float u = k == 0 || k == 1 ? -1 : 1, v = k == 0 || k == 3 ? -1 : 1;
            Vector3f d = new Vector3f(lado).mul(u).add(new Vector3f(alto).mul(v));
            float luz = Mth.clamp(0.45f + 0.5f * new Vector3f(d).normalize().sub(new Vector3f(TIERRA).mul(0.4f)).dot(sol), 0.06f, 1);
            bb.addVertex(m, c.x + d.x * t, c.y + d.y * t, c.z + d.z * t).setUv((u + 1) / 2, (v + 1) / 2).setColor(0.45f * luz, 0.7f * luz, luz, 1);
        }
        BufferUploader.drawWithShader(bb.buildOrThrow());

        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        RenderSystem.setShaderTexture(0, Luz.textura("tierra"));
        bb = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        // el eje, un poco torcido
        Vector3f eje = new Vector3f(alto).mul(0.92f).add(new Vector3f(lado).mul(0.39f)).normalize();
        Vector3f ex = new Vector3f(eje).cross(TIERRA).normalize(), ez = new Vector3f(ex).cross(eje).normalize();
        for (int i = 0; i < GAJOS; i++)
            for (int j = 0; j < FRANJAS; j++) {
                float u0 = i / (float) GAJOS, u1 = (i + 1) / (float) GAJOS, v0 = j / (float) FRANJAS, v1 = (j + 1) / (float) FRANJAS;
                Vector3f medio = bola(ex, eje, ez, (u0 + u1) / 2, (v0 + v1) / 2);
                if (medio.dot(TIERRA) > -0.06f)
                    continue;
                punto(bb, m, c, bola(ex, eje, ez, u0, v0), sol, u0 + dia, v0);
                punto(bb, m, c, bola(ex, eje, ez, u0, v1), sol, u0 + dia, v1);
                punto(bb, m, c, bola(ex, eje, ez, u1, v1), sol, u1 + dia, v1);
                punto(bb, m, c, bola(ex, eje, ez, u1, v0), sol, u1 + dia, v0);
            }
        BufferUploader.drawWithShader(bb.buildOrThrow());
    }

    private static Vector3f bola(Vector3f ex, Vector3f ey, Vector3f ez, float u, float v) {
        float a = u * Mth.TWO_PI, b = (0.5f - v) * Mth.PI, r = Mth.cos(b);
        return new Vector3f(ex).mul(Mth.cos(a) * r).add(new Vector3f(ey).mul(Mth.sin(b))).add(new Vector3f(ez).mul(Mth.sin(a) * r));
    }

    private static void punto(BufferBuilder bb, Matrix4f m, Vector3f c, Vector3f n, Vector3f sol, float u, float v) {
        float luz = Mth.clamp(0.5f + n.dot(sol) * 1.9f, 0.035f, 1);
        bb.addVertex(m, c.x + n.x * RADIO, c.y + n.y * RADIO, c.z + n.z * RADIO).setUv(u, v).setColor(luz, luz, Math.min(1, luz + 0.03f), 1);
    }

    /** Las estrellas, y más juntas en una franja: la Vía Láctea. */
    private static VertexBuffer hacerEstrellas() {
        RandomSource r = RandomSource.create(1969);
        BufferBuilder bb = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        for (int i = 0; i < 4200; i++) {
            boolean franja = i > 1700;
            Vector3f d = new Vector3f((float) r.nextGaussian(), (float) r.nextGaussian(), (float) r.nextGaussian());
            if (franja)
                d.y *= 0.16f;
            if (d.lengthSquared() < 0.01f)
                continue;
            d.normalize();
            // la franja va torcida
            d.rotateX(0.9f).rotateZ(0.5f);
            float t = franja ? 0.07f + r.nextFloat() * 0.13f : 0.09f + (float) Math.pow(r.nextFloat(), 5) * 0.42f, brillo = franja ? 0.2f + r.nextFloat() * 0.5f : 0.45f + r.nextFloat() * 0.55f;
            float tono = r.nextFloat();
            float cr = tono < 0.2f ? 0.75f : 1, cg = tono < 0.2f ? 0.85f : tono > 0.85f ? 0.8f : 0.97f, cb = tono > 0.85f ? 0.6f : 1;
            Vector3f u = new Vector3f(d).cross(Math.abs(d.y) > 0.9f ? new Vector3f(1, 0, 0) : new Vector3f(0, 1, 0)).normalize(), v = new Vector3f(d).cross(u);
            float g = r.nextFloat() * Mth.TWO_PI;
            for (int k = 0; k < 4; k++) {
                float a = g + k * Mth.HALF_PI;
                Vector3f p = new Vector3f(d).mul(LEJOS).add(new Vector3f(u).mul(Mth.cos(a) * t * 1.41f)).add(new Vector3f(v).mul(Mth.sin(a) * t * 1.41f));
                bb.addVertex(p.x, p.y, p.z).setColor(cr, cg, cb, brillo);
            }
        }
        VertexBuffer vb = new VertexBuffer(VertexBuffer.Usage.STATIC);
        vb.bind();
        vb.upload(bb.buildOrThrow());
        VertexBuffer.unbind();
        return vb;
    }
}
