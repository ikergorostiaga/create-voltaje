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
import com.voltaje.espacio.venus.Venus;

import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * El cielo de Venus, que son tres: por encima de las nubes, un azul lavado con el horizonte de oro, un sol grande y, debajo, un mar de
 * nubes amarillas que se mueve; dentro de ellas, nada; y abajo, una penumbra naranja sin sol, con los fogonazos de los rayos.
 */
public class CieloVenus extends DimensionSpecialEffects {

    private static final int GAJOS = 28, FRANJAS = 14;
    private static final float LEJOS = 100;
    private static final float[] CENIT = { 0.33f, 0.46f, 0.74f }, MEDIO = { 0.80f, 0.76f, 0.70f }, HORIZONTE = { 1, 0.86f, 0.58f }, MAR = { 0.95f, 0.78f, 0.47f };
    private static final float[] NOCHE_CENIT = { 0.012f, 0.014f, 0.04f }, NOCHE = { 0.12f, 0.08f, 0.07f };
    private static final float[] DENTRO = { 0.84f, 0.70f, 0.38f }, ABAJO = { 0.66f, 0.33f, 0.10f }, TECHO = { 0.86f, 0.50f, 0.18f };
    private VertexBuffer estrellas;

    public CieloVenus() {
        super(Float.NaN, true, SkyType.NONE, false, false);
    }

    /** De 0 (de noche) a 1 (de día). */
    static float dia(Level level, float pt) {
        return Mth.clamp(Mth.cos(level.getTimeOfDay(pt) * Mth.TWO_PI) * 2 + 0.5f, 0, 1);
    }

    /** 0 por debajo de las nubes, 1 por encima, y entre medias al cruzarlas. */
    static float encima(double y) {
        return (float) Mth.clamp((y - (Venus.CIMA - 3)) / 6, 0, 1);
    }

    /** 1 dentro de las nubes. */
    static float dentro(double y) {
        return (float) Math.min(Mth.clamp((y - (Venus.NUBES - 5)) / 7, 0, 1), Mth.clamp((Venus.CIMA + 3 - y) / 6, 0, 1));
    }

    /** El color de la niebla a esa altura. De noche abajo no se queda a oscuras: la lava la tiñe de rojo. */
    static float[] niebla(Level level, double y, float pt) {
        float d = dia(level, pt), en = dentro(y), arriba = encima(y), rayo = VenusCliente.rayo(pt);
        float[] c = new float[3];
        for (int k = 0; k < 3; k++) {
            float alta = Mth.lerp(d, NOCHE[k], HORIZONTE[k]), nube = DENTRO[k] * (0.16f + 0.84f * d), baja = ABAJO[k] * (0.30f + 0.70f * d);
            c[k] = Mth.clamp(Mth.lerp(en, y >= Venus.CIMA ? alta : y <= Venus.NUBES ? baja : nube, nube) + rayo * (1 - arriba) * new float[] { 0.45f, 0.38f, 0.30f }[k], 0, 1);
        }
        return c;
    }

    @Override
    public Vec3 getBrightnessDependentFogColor(Vec3 color, float brillo) {
        return color;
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

    /** Las suyas las dibuja VenusCliente, antes que los cristales: si no, por las ventanas se vería el suelo. */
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
        double y = camara.getPosition().y;
        float hora = level.getTimeOfDay(pt), dia = dia(level, pt), arriba = encima(y);
        Vector3f sol = new Vector3f(0, 1, 0).rotate(new Quaternionf().rotateY(-Mth.HALF_PI).rotateX(hora * Mth.TWO_PI));
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.disableBlend();
        RenderSystem.setShaderColor(1, 1, 1, 1);
        boveda(ms.last().pose(), sol, dia, arriba, niebla(level, y, pt), y);
        if (arriba > 0.02f) {
            RenderSystem.enableBlend();
            RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
            float noche = (1 - dia) * (1 - dia) * arriba;
            ms.pushPose();
            ms.mulPose(Axis.YP.rotationDegrees(-90));
            ms.mulPose(Axis.XP.rotationDegrees(hora * 360));
            if (noche > 0.02f) {
                if (estrellas == null)
                    estrellas = CieloLunar.hacerEstrellas();
                RenderSystem.setShaderColor(1, 1, 1, noche);
                estrellas.bind();
                estrellas.drawWithShader(ms.last().pose(), proyeccion, GameRenderer.getPositionColorShader());
                VertexBuffer.unbind();
                RenderSystem.setShaderColor(1, 1, 1, 1);
            }
            // el sol, casi la mitad más grande que en la Tierra
            RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
            Matrix4f m = ms.last().pose();
            CieloLunar.cuadro(m, "brillo", 78, 0.46f * arriba, 0.36f * arriba, 0.18f * arriba);
            CieloLunar.cuadro(m, "brillo", 30, 0.9f * arriba, 0.85f * arriba, 0.6f * arriba);
            CieloLunar.cuadro(m, "sol", 12.5f, arriba, arriba, arriba);
            // la Tierra, el lucero más brillante de la noche
            if (noche > 0.02f) {
                ms.mulPose(Axis.XP.rotationDegrees(151));
                ms.mulPose(Axis.ZP.rotationDegrees(-14));
                m = ms.last().pose();
                CieloLunar.cuadro(m, "brillo", 3.4f, 0.3f * noche, 0.55f * noche, noche);
                CieloLunar.cuadro(m, "brillo", 1.0f, 0.85f * noche, 0.95f * noche, noche);
            }
            ms.popPose();
            RenderSystem.defaultBlendFunc();
        }
        RenderSystem.setShaderColor(1, 1, 1, 1);
        RenderSystem.disableBlend();
        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
        return true;
    }

    private static void boveda(Matrix4f m, Vector3f sol, float dia, float arriba, float[] niebla, double alto) {
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        BufferBuilder bb = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        float bajo = (float) Math.exp(-Mth.square((sol.y - 0.02f) / 0.24f));
        // debajo de las nubes, el techo se ve más claro cuanto más cerca está
        float techo = (float) Mth.clamp((alto - 60) / (Venus.NUBES - 60), 0, 1) * (1 - dentro(alto)) * (0.2f + 0.8f * dia);
        float[][][] colores = new float[FRANJAS + 1][GAJOS + 1][];
        Vector3f[][] puntos = new Vector3f[FRANJAS + 1][GAJOS + 1];
        for (int j = 0; j <= FRANJAS; j++) {
            float s = j / (float) FRANJAS * 2 - 1, alt = Math.signum(s) * s * s * Mth.HALF_PI;
            for (int i = 0; i <= GAJOS; i++) {
                float a = i * Mth.TWO_PI / GAJOS;
                Vector3f d = new Vector3f(Mth.cos(a) * Mth.cos(alt), Mth.sin(alt), Mth.sin(a) * Mth.cos(alt));
                puntos[j][i] = d;
                float[] c = new float[3];
                float sube = Math.max(0, d.y), hacia = Math.max(0, d.dot(sol)), halo = (float) Math.pow(hacia, 6) * (0.35f + 0.65f * bajo);
                for (int k = 0; k < 3; k++) {
                    float deDia = sube < 0.22f ? Mth.lerp(sube / 0.22f, HORIZONTE[k], MEDIO[k]) : Mth.lerp((float) Math.pow((sube - 0.22f) / 0.78f, 0.7), MEDIO[k], CENIT[k]);
                    float deNoche = Mth.lerp((float) Math.pow(sube, 0.5), NOCHE[k], NOCHE_CENIT[k]);
                    float alta = Mth.lerp(dia, deNoche, deDia);
                    // al ponerse, un incendio de naranja y rosa hacia el sol
                    alta = Mth.lerp(halo * 0.8f, alta, new float[] { 1, 0.56f, 0.30f }[k]);
                    if (d.y < 0)
                        alta = Mth.lerp(Math.min(1, -d.y * 14), alta, MAR[k] * (0.10f + 0.90f * dia));
                    float baja = Mth.lerp(techo * (float) Math.pow(sube, 0.8), niebla[k], Math.min(1, TECHO[k] + niebla[k] * 0.2f));
                    c[k] = Mth.clamp(Mth.lerp(arriba, baja, alta), 0, 1);
                }
                colores[j][i] = c;
            }
        }
        for (int j = 0; j < FRANJAS; j++)
            for (int i = 0; i < GAJOS; i++) {
                punto(bb, m, puntos[j][i], colores[j][i]);
                punto(bb, m, puntos[j + 1][i], colores[j + 1][i]);
                punto(bb, m, puntos[j + 1][i + 1], colores[j + 1][i + 1]);
                punto(bb, m, puntos[j][i + 1], colores[j][i + 1]);
            }
        BufferUploader.drawWithShader(bb.buildOrThrow());
    }

    private static void punto(BufferBuilder bb, Matrix4f m, Vector3f d, float[] c) {
        bb.addVertex(m, d.x * LEJOS, d.y * LEJOS, d.z * LEJOS).setColor(c[0], c[1], c[2], 1);
    }

    // ------------------------------------------------------------------ el mar de nubes

    /** El bulto de las nubes en ese punto, de -1 a 1 más o menos: ondas grandes y pequeñas que se cruzan. */
    static float bulto(double x, double z, float t) {
        float a = Mth.sin((float) (x * 0.021 + t * 0.011) + 1.7f * Mth.sin((float) (z * 0.017 - t * 0.006)));
        float b = Mth.sin((float) (z * 0.034 + t * 0.013) + 1.3f * Mth.sin((float) (x * 0.029)));
        float c = Mth.sin((float) (x * 0.083 + z * 0.061 + t * 0.03)), d = Mth.sin((float) (z * 0.097 - x * 0.052 - t * 0.026));
        return a * 0.42f + b * 0.30f + (c * d) * 0.26f + c * 0.10f;
    }

    /** Las nubes como una manta con bultos: la de arriba se ve desde las ciudades; la de abajo, desde el suelo. */
    static void nubes(ClientLevel level, PoseStack ms, Vec3 ojo, float pt, float lejos) {
        boolean arriba = ojo.y > Venus.CIMA - 6;
        if (!arriba && (ojo.y > Venus.NUBES + 4 || Venus.NUBES - ojo.y > lejos * 0.9))
            return;
        float dia = dia(level, pt), t = (level.getGameTime() % 240_000) + pt;
        float[] niebla = niebla(level, ojo.y, pt);
        Matrix4f m = ms.last().pose();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.disableBlend();
        RenderSystem.disableCull();
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(true);
        BufferBuilder bb = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        float tope = arriba ? Math.max(260, lejos * 2.4f) : lejos * 1.1f;
        malla(bb, m, ojo, t, dia, niebla, arriba, 6, Math.min(120, tope), 0, tope);
        if (tope > 120)
            malla(bb, m, ojo, t, dia, niebla, arriba, 24, tope, 108, tope);
        BufferUploader.drawWithShader(bb.buildOrThrow());
        RenderSystem.enableCull();
    }

    private static void malla(BufferBuilder bb, Matrix4f m, Vec3 ojo, float t, float dia, float[] niebla, boolean arriba, int paso, float radio, float hueco, float tope) {
        int n = Mth.ceil(radio / paso), x0 = Mth.floor(ojo.x / paso), z0 = Mth.floor(ojo.z / paso);
        float[][] h = new float[2 * n + 2][2 * n + 2];
        for (int i = 0; i <= 2 * n + 1; i++)
            for (int j = 0; j <= 2 * n + 1; j++)
                h[i][j] = bulto((x0 - n + i) * (double) paso, (z0 - n + j) * (double) paso, t);
        for (int i = 0; i < 2 * n; i++)
            for (int j = 0; j < 2 * n; j++) {
                double cx = (x0 - n + i + 0.5) * paso - ojo.x, cz = (z0 - n + j + 0.5) * paso - ojo.z, d = Math.max(Math.abs(cx), Math.abs(cz));
                if (d < hueco || cx * cx + cz * cz > (double) tope * tope * 1.02)
                    continue;
                for (int k = 0; k < 4; k++) {
                    int a = i + (k == 1 || k == 2 ? 1 : 0), b = j + (k >= 2 ? 1 : 0);
                    double x = (x0 - n + a) * (double) paso - ojo.x, z = (z0 - n + b) * (double) paso - ojo.z;
                    float f = h[a][b], ladera = Mth.clamp((h[Math.min(a + 1, 2 * n + 1)][b] - f) * (paso > 10 ? 0.9f : 2.6f), -1, 1);
                    double y = (arriba ? Venus.CIMA - 2.5 + f * 4 - (hueco > 0 ? 0.6 : 0) : Venus.NUBES + 1 - f * 3) - ojo.y;
                    float lejos = (float) Mth.clamp(Math.sqrt(x * x + z * z) / tope, 0, 1), rayo = VenusCliente.fogonazo(x + ojo.x, z + ojo.z);
                    float luz = arriba ? 0.90f + 0.13f * f - 0.13f * ladera : 0.72f - 0.16f * f + 0.08f * ladera, de = arriba ? 0.12f + 0.88f * dia : 0.25f + 0.75f * dia;
                    lejos = arriba ? (float) Math.pow(lejos, 2.2) : (float) Math.sqrt(lejos);
                    float[] base = arriba ? MAR : TECHO;
                    float[] c = new float[3];
                    for (int q = 0; q < 3; q++)
                        // en los valles, más naranja
                        c[q] = Mth.clamp(Mth.lerp(lejos, base[q] * luz * de * (q == 2 ? 0.92f + 0.14f * f : q == 1 ? 0.98f + 0.04f * f : 1) + rayo * (q == 2 ? 0.45f : 0.55f), niebla[q]), 0, 1);
                    bb.addVertex(m, (float) x, (float) y, (float) z).setColor(c[0], c[1], c[2], 1);
                }
            }
    }
}
