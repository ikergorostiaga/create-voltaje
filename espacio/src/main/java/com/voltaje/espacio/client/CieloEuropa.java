package com.voltaje.espacio.client;

import org.jetbrains.annotations.Nullable;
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
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.Vec3;

/**
 * El cielo de Europa: negro y con estrellas también de día, porque no hay aire. Júpiter está siempre quieto en el mismo sitio (Europa le
 * enseña siempre la misma cara), enorme, dando vueltas sobre sí mismo con su mancha roja y con sus fases según dónde esté el sol. El sol
 * es un punto, y las otras lunas pasan por delante.
 */
public class CieloEuropa extends DimensionSpecialEffects {

    /** Hacia dónde está Júpiter y lo grande que se ve (el seno de medio ángulo). */
    private static final Vector3f DONDE = new Vector3f(0.42f, 0.55f, -0.72f).normalize();
    private static final float TAM = 0.30f, LEJOS = 100;
    private static final int PASOS = 26;
    /** Los ticks que tarda en dar una vuelta. */
    private static final double VUELTA = 9_000;
    private VertexBuffer estrellas;

    public CieloEuropa() {
        super(Float.NaN, true, SkyType.NONE, false, false);
    }

    @Override
    public Vec3 getBrightnessDependentFogColor(Vec3 color, float brillo) {
        return new Vec3(0.004, 0.006, 0.012);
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
    public boolean renderSnowAndRain(ClientLevel level, int ticks, float pt, LightTexture luz, double x, double y, double z) {
        return true;
    }

    @Override
    public boolean tickRain(ClientLevel level, int ticks, Camera camara) {
        return true;
    }

    @Override
    public boolean renderSky(ClientLevel level, int ticks, float pt, Matrix4f vista, Camera camara, Matrix4f proyeccion, boolean niebla, Runnable ponerNiebla) {
        // debajo del agua hay treinta metros de hielo: no se ve
        if (camara.getFluidInCamera() == FogType.WATER)
            return true;
        PoseStack ms = new PoseStack();
        ms.mulPose(vista);
        float hora = level.getTimeOfDay(pt);
        double t = level.getDayTime() + pt;
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
        ms.pushPose();
        ms.mulPose(Axis.YP.rotationDegrees(-90));
        ms.mulPose(Axis.XP.rotationDegrees(hora * 360));
        if (estrellas == null)
            estrellas = CieloLunar.hacerEstrellas();
        RenderSystem.setShaderColor(1, 1, 1, 0.95f);
        estrellas.bind();
        estrellas.drawWithShader(ms.last().pose(), proyeccion, GameRenderer.getPositionColorShader());
        VertexBuffer.unbind();
        RenderSystem.setShaderColor(1, 1, 1, 1);
        // el sol, cinco veces más lejos: muy pequeño, pero todavía deslumbra
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        Matrix4f m = ms.last().pose();
        CieloLunar.cuadro(m, "brillo", 26, 0.42f, 0.42f, 0.44f);
        CieloLunar.cuadro(m, "brillo", 8, 0.95f, 0.95f, 0.92f);
        CieloLunar.cuadro(m, "sol", 2.1f, 1, 1, 1);
        ms.popPose();

        Vector3f sol = new Vector3f(0, 1, 0).rotate(new Quaternionf().rotateY(-Mth.HALF_PI).rotateX(hora * Mth.TWO_PI));
        m = ms.last().pose();
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        // un resplandor cálido alrededor
        halo(m, DONDE, TAM * 175, 0.20f, 0.15f, 0.11f);
        RenderSystem.defaultBlendFunc();
        bola(m, "jupiter", DONDE, TAM, (float) (t / VUELTA % 1), sol, 0.035f);
        // las otras lunas: Ío, amarilla y deprisa; Ganimedes, más grande y despacio
        luna(m, "io", t / 5_200, 0.030f, 0.16f, sol);
        luna(m, "ganimedes", t / 15_000 + 0.4, 0.040f, -0.24f, sol);

        RenderSystem.setShaderColor(1, 1, 1, 1);
        RenderSystem.disableBlend();
        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
        return true;
    }

    /** Las otras lunas dan vueltas a Júpiter: a ratos pasan por delante y a ratos se esconden detrás. */
    private static void luna(Matrix4f m, String cual, double vuelta, float tam, float sube, Vector3f sol) {
        double a = vuelta * Math.PI * 2;
        Vector3f lado = new Vector3f(DONDE).cross(0, 1, 0).normalize(), alto = new Vector3f(lado).cross(DONDE).normalize();
        float x = (float) Math.sin(a) * 0.95f, y = sube * (float) Math.cos(a) * 0.5f + sube * 0.4f;
        boolean detras = Math.cos(a) < 0;
        if (detras && x * x + y * y < TAM * TAM)
            return;
        Vector3f d = new Vector3f(DONDE).add(new Vector3f(lado).mul(x)).add(new Vector3f(alto).mul(y)).normalize();
        bola(m, cual, d, detras ? tam * 0.8f : tam, (float) (vuelta % 1), sol, 0.02f);
    }

    /** Un planeta redondo de verdad: cada punto sabe hacia dónde mira, y de ahí salen su trozo de mapa y su sombra. */
    private static void bola(Matrix4f m, String textura, Vector3f donde, float tam, float giro, Vector3f sol, float noche) {
        Vector3f lado = new Vector3f(donde).cross(0, 1, 0).normalize(), alto = new Vector3f(lado).cross(donde).normalize();
        // el eje, un poco torcido
        float c = Mth.cos(0.22f), s = Mth.sin(0.22f);
        Vector3f ex = new Vector3f(lado).mul(c).add(new Vector3f(alto).mul(s)), ey = new Vector3f(alto).mul(c).sub(new Vector3f(lado).mul(s));
        Vector3f fuera = new Vector3f(donde).negate();
        float sx = ex.dot(sol), sy = ey.dot(sol), sz = fuera.dot(sol);
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        RenderSystem.setShaderTexture(0, Luz.textura(textura));
        BufferBuilder bb = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        int gajos = PASOS * 2;
        for (int j = 0; j < PASOS; j++)
            for (int i = 0; i < gajos; i++)
                for (int k = 0; k < 4; k++) {
                    float r = Mth.sin(Mth.HALF_PI * (j + (k == 1 || k == 2 ? 1 : 0)) / PASOS), a = (i + (k > 1 ? 1 : 0)) * Mth.TWO_PI / gajos;
                    float x = r * Mth.cos(a), y = r * Mth.sin(a), z = Mth.sqrt(Math.max(0, 1 - r * r));
                    float u = (float) (Math.atan2(x, z) / (Math.PI * 2)) * 0.96f + 0.5f + giro, v = (float) (0.5 - Math.asin(Mth.clamp(y, -1, 1)) / Math.PI);
                    float luz = CieloEuropa.suave(-0.10f, x * sx + y * sy + z * sz, 0.42f) * (0.55f + 0.45f * z), borde = Mth.clamp((1 - r) * 60 * tam / 0.3f, 0, 1);
                    float l = noche + (1 - noche) * luz;
                    bb.addVertex(m, (donde.x + (ex.x * x + ey.x * y) * tam) * LEJOS, (donde.y + (ex.y * x + ey.y * y) * tam) * LEJOS, (donde.z + (ex.z * x + ey.z * y) * tam) * LEJOS)
                            .setUv(u, v).setColor(l, l, l, borde);
                }
        BufferUploader.drawWithShader(bb.buildOrThrow());
    }

    private static void halo(Matrix4f m, Vector3f d, float tam, float r, float g, float b) {
        Vector3f x = new Vector3f(d).cross(0, 1, 0).normalize().mul(tam), y = new Vector3f(d).cross(new Vector3f(x).normalize()).mul(tam);
        RenderSystem.setShaderTexture(0, Luz.textura("brillo"));
        BufferBuilder bb = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        for (int i = 0; i < 4; i++) {
            float a = i == 0 || i == 3 ? -1 : 1, c = i < 2 ? -1 : 1;
            bb.addVertex(m, d.x * LEJOS + x.x * a + y.x * c, d.y * LEJOS + x.y * a + y.y * c, d.z * LEJOS + x.z * a + y.z * c).setUv((a + 1) / 2, (c + 1) / 2).setColor(r, g, b, 1);
        }
        BufferUploader.drawWithShader(bb.buildOrThrow());
    }

    private static float suave(float a, float x, float b) {
        float t = Mth.clamp((x - a) / (b - a), 0, 1);
        return t * t * (3 - 2 * t);
    }
}
