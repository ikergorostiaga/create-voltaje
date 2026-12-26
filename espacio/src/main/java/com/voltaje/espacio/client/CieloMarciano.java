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
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * El cielo de Marte: color caramelo de día, con el sol más pequeño, y al revés que en la Tierra al ponerse el sol, que allí se
 * pone azul. De noche salen las estrellas, y la Tierra es un lucero azul. Las dos lunas, Fobos y Deimos, van cada una a su paso.
 */
public class CieloMarciano extends DimensionSpecialEffects {

    private static final int GAJOS = 28, FRANJAS = 12;
    private static final float LEJOS = 100;
    private static final float[] CENIT = { 0.56f, 0.37f, 0.25f }, HORIZONTE = { 0.86f, 0.63f, 0.42f };
    private static final float[] NOCHE_CENIT = { 0.012f, 0.010f, 0.018f }, NOCHE = { 0.055f, 0.036f, 0.034f };
    /** El de la zona terraformada: azul, como el de la Tierra. */
    private static final float[] AZUL_CENIT = { 0.30f, 0.52f, 0.92f }, AZUL = { 0.70f, 0.83f, 0.98f };
    private VertexBuffer estrellas;

    public CieloMarciano() {
        super(Float.NaN, true, SkyType.NONE, false, false);
    }

    /** De 0 (de noche) a 1 (de día). */
    private static float dia(Level level, float pt) {
        return Mth.clamp(Mth.cos(level.getTimeOfDay(pt) * Mth.TWO_PI) * 2 + 0.5f, 0, 1);
    }

    /** El color del polvo en lo peor de la tormenta. */
    static float[] tormenta(Level level, float pt) {
        float d = 0.1f + 0.9f * dia(level, pt);
        return new float[] { 0.60f * d, 0.35f * d, 0.19f * d };
    }

    @Override
    public Vec3 getBrightnessDependentFogColor(Vec3 color, float brillo) {
        float v = MarteCliente.verde(1);
        return new Vec3(Mth.lerp(brillo, NOCHE[0], Mth.lerp(v, HORIZONTE[0], AZUL[0])), Mth.lerp(brillo, NOCHE[1], Mth.lerp(v, HORIZONTE[1], AZUL[1])),
                Mth.lerp(brillo, NOCHE[2], Mth.lerp(v, HORIZONTE[2], AZUL[2])));
    }

    /** Sin el naranja de los atardeceres de la Tierra: el azul lo pone el dibujo del cielo. */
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
        PoseStack ms = new PoseStack();
        ms.mulPose(vista);
        float hora = level.getTimeOfDay(pt), dia = dia(level, pt), polvo = MarteCliente.fuerza(pt), rayo = MarteCliente.rayo(pt);
        Vector3f sol = new Vector3f(0, 1, 0).rotate(new Quaternionf().rotateY(-Mth.HALF_PI).rotateX(hora * Mth.TWO_PI));
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.disableBlend();
        RenderSystem.setShaderColor(1, 1, 1, 1);
        boveda(ms.last().pose(), sol, dia, polvo, rayo, tormenta(level, pt), MarteCliente.verde(pt));

        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
        float noche = (1 - dia) * (1 - dia) * (1 - Math.min(1, polvo * 1.4f)), limpio = 1 - 0.93f * polvo;
        ms.pushPose();
        ms.mulPose(Axis.YP.rotationDegrees(-90));
        ms.pushPose();
        ms.mulPose(Axis.XP.rotationDegrees(hora * 360));
        if (noche > 0.02f) {
            if (estrellas == null)
                estrellas = CieloLunar.hacerEstrellas();
            RenderSystem.setShaderColor(1, 1, 1, noche * 0.9f);
            estrellas.bind();
            estrellas.drawWithShader(ms.last().pose(), proyeccion, GameRenderer.getPositionColorShader());
            VertexBuffer.unbind();
            RenderSystem.setShaderColor(1, 1, 1, 1);
        }
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        // el sol se ve dos tercios de grande que en la Tierra; bajo, con un halo azul
        Matrix4f m = ms.last().pose();
        float bajo = ocaso(sol.y);
        CieloLunar.cuadro(m, "brillo", 40, Mth.lerp(bajo, 0.42f, 0.10f) * limpio, Mth.lerp(bajo, 0.34f, 0.26f) * limpio, Mth.lerp(bajo, 0.24f, 0.46f) * limpio);
        CieloLunar.cuadro(m, "brillo", 15, 0.8f * limpio, 0.8f * limpio, Mth.lerp(bajo, 0.7f, 1) * limpio);
        CieloLunar.cuadro(m, "sol", 5.6f, limpio, limpio, limpio);
        // la Tierra, cerca del sol, con su luna al lado: se ve al anochecer y antes de salir el sol
        if (noche > 0.02f) {
            ms.mulPose(Axis.XP.rotationDegrees(128));
            ms.mulPose(Axis.ZP.rotationDegrees(9));
            m = ms.last().pose();
            CieloLunar.cuadro(m, "brillo", 2.6f, 0.25f * noche, 0.5f * noche, noche);
            CieloLunar.cuadro(m, "brillo", 0.8f, 0.8f * noche, 0.95f * noche, noche);
            ms.translate(1.7f, 0, 0.6f);
            CieloLunar.cuadro(ms.last().pose(), "brillo", 0.5f, 0.7f * noche, 0.7f * noche, 0.7f * noche);
        }
        ms.popPose();

        // Fobos da casi tres vueltas al día, y al revés; Deimos apenas se mueve
        RenderSystem.defaultBlendFunc();
        double t = level.getDayTime() + pt;
        luna(ms, "fobos", (float) (t / 24000 * -2.7 * 360 + 40), 11, 3.4f, dia, polvo);
        luna(ms, "deimos", (float) (t / 24000 * 0.8 * 360 + 200), -17, 1.35f, dia, polvo);
        ms.popPose();

        RenderSystem.setShaderColor(1, 1, 1, 1);
        RenderSystem.disableBlend();
        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
        return true;
    }

    /** Una de las lunas, que de día casi se confunde con el cielo. */
    private static void luna(PoseStack ms, String cual, float grados, float inclinada, float tam, float dia, float polvo) {
        float a = Mth.lerp(dia, 1, 0.42f) * (1 - Math.min(1, polvo * 1.4f));
        if (a <= 0.02f)
            return;
        ms.pushPose();
        ms.mulPose(Axis.ZP.rotationDegrees(inclinada));
        ms.mulPose(Axis.XP.rotationDegrees(grados));
        RenderSystem.setShaderColor(1, 1, 1, a);
        CieloLunar.cuadro(ms.last().pose(), cual, tam, 1, 1, 1);
        RenderSystem.setShaderColor(1, 1, 1, 1);
        ms.popPose();
    }

    /** 1 con el sol en el horizonte, y 0 alto o muy por debajo. */
    private static float ocaso(float altura) {
        return (float) Math.exp(-Mth.square((altura - 0.04f) / 0.2f));
    }

    /** El fondo: del horizonte al cenit, con el azul alrededor del sol cuando está bajo, y el polvo por encima de todo. */
    private static void boveda(Matrix4f m, Vector3f sol, float dia, float polvo, float rayo, float[] tormenta, float verde) {
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        BufferBuilder bb = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        float bajo = ocaso(sol.y);
        float[][][] colores = new float[FRANJAS + 1][GAJOS + 1][];
        Vector3f[][] puntos = new Vector3f[FRANJAS + 1][GAJOS + 1];
        for (int j = 0; j <= FRANJAS; j++) {
            // más franjas cerca del horizonte, que es donde cambia el color
            float s = j / (float) FRANJAS * 2 - 1, alt = Math.signum(s) * s * s * Mth.HALF_PI;
            for (int i = 0; i <= GAJOS; i++) {
                float a = i * Mth.TWO_PI / GAJOS;
                Vector3f d = new Vector3f(Mth.cos(a) * Mth.cos(alt), Mth.sin(alt), Mth.sin(a) * Mth.cos(alt));
                puntos[j][i] = d;
                float sube = (float) Math.pow(Math.max(0, d.y), 0.55), hacia = Math.max(0, d.dot(sol));
                float halo = bajo * (0.75f * (float) Math.pow(hacia, 9) + 0.25f * (float) Math.pow(hacia, 3)) * (1 - 0.6f * sube);
                float[] c = new float[3];
                for (int k = 0; k < 3; k++) {
                    float deDia = Mth.lerp(verde, Mth.lerp(sube, HORIZONTE[k], CENIT[k]), Mth.lerp(sube, AZUL[k], AZUL_CENIT[k])), deNoche = Mth.lerp(sube, NOCHE[k], NOCHE_CENIT[k]);
                    c[k] = Mth.lerp(dia, deNoche, deDia);
                }
                c[0] = Mth.lerp(halo, c[0], 0.42f);
                c[1] = Mth.lerp(halo, c[1], 0.62f);
                c[2] = Mth.lerp(halo, c[2], 0.86f);
                float[] centella = { 0.5f, 0.42f, 0.36f };
                for (int k = 0; k < 3; k++)
                    c[k] = Mth.clamp(Mth.lerp(Math.min(1, polvo * 1.15f), c[k], tormenta[k] * (1 - 0.12f * sube)) + rayo * centella[k], 0, 1);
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
}
