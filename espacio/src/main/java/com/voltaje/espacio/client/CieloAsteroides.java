package com.voltaje.espacio.client;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;

import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

/** El cielo del cinturón: el Sol pequeño y siempre arriba, y una cinta de miles de rocas que da la vuelta entera, muy despacio. */
public class CieloAsteroides extends CieloLunar {

    /** Hacia dónde está el Sol, para saber qué lado de cada roca está iluminado. */
    private static final Vector3f SOL = new Vector3f(0, 1, 0);
    private VertexBuffer estrellas, cinta;

    @Override
    public boolean renderSky(ClientLevel level, int ticks, float pt, Matrix4f vista, Camera camara, Matrix4f proyeccion, boolean niebla, Runnable ponerNiebla) {
        if (estrellas == null) {
            estrellas = hacerEstrellas();
            cinta = hacerCinta();
        }
        PoseStack ms = new PoseStack();
        ms.mulPose(vista);
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
        RenderSystem.setShaderColor(1, 1, 1, 1);
        pintar(estrellas, ms.last().pose(), proyeccion);

        ms.pushPose();
        ms.mulPose(Axis.XP.rotationDegrees(38));
        ms.mulPose(Axis.ZP.rotationDegrees(-24));
        // el sol se ve la mitad de grande que desde la Tierra, y Júpiter como una estrella gorda
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        Matrix4f m = ms.last().pose();
        cuadro(m, "brillo", 34, 0.42f, 0.38f, 0.32f);
        cuadro(m, "brillo", 13, 0.9f, 0.85f, 0.75f);
        cuadro(m, "sol", 4.6f, 1, 1, 1);
        ms.mulPose(Axis.XP.rotationDegrees(-83));
        cuadro(ms.last().pose(), "brillo", 2.6f, 1, 0.82f, 0.62f);
        ms.mulPose(Axis.ZP.rotationDegrees(140));
        cuadro(ms.last().pose(), "brillo", 1.5f, 1, 0.5f, 0.3f);
        ms.popPose();

        // las rocas tapan las estrellas
        RenderSystem.defaultBlendFunc();
        ms.mulPose(Axis.ZP.rotationDegrees(17));
        ms.mulPose(Axis.YP.rotationDegrees((level.getGameTime() % 144_000 + pt) / 400));
        pintar(cinta, ms.last().pose(), proyeccion);

        RenderSystem.disableBlend();
        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
        return true;
    }

    private static void pintar(VertexBuffer b, Matrix4f m, Matrix4f proyeccion) {
        b.bind();
        b.drawWithShader(m, proyeccion, GameRenderer.getPositionColorShader());
        VertexBuffer.unbind();
    }

    /** Polvo, miles de piedras de un par de píxeles, y un centenar en las que ya se distingue la forma. */
    private static VertexBuffer hacerCinta() {
        RandomSource r = RandomSource.create(433);
        BufferBuilder bb = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        // el polvo: una banda muy tenue
        int gajos = 48;
        float[] alto = { -0.17f, -0.06f, 0, 0.06f, 0.17f }, a = { 0, 0.09f, 0.14f, 0.09f, 0 };
        for (int i = 0; i < gajos; i++)
            for (int j = 0; j < 4; j++)
                for (int k = 0; k < 4; k++) {
                    int q = k == 1 || k == 2 ? j + 1 : j;
                    float ang = (i + (k > 1 ? 1 : 0)) * Mth.TWO_PI / gajos;
                    bb.addVertex(Mth.cos(ang) * 98, alto[q] * 98, Mth.sin(ang) * 98).setColor(0.62f, 0.53f, 0.44f, a[q]);
                }
        for (int i = 0; i < 5200; i++) {
            float ang = r.nextFloat() * Mth.TWO_PI, y = (float) r.nextGaussian() * 0.075f, t = 0.08f + (float) Math.pow(r.nextFloat(), 4) * 0.34f, luz = 0.22f + r.nextFloat() * 0.5f;
            piedra(bb, r, direccion(ang, y), 95, t, luz, r.nextFloat());
        }
        for (int i = 0; i < 120; i++)
            roca(bb, r, direccion(r.nextFloat() * Mth.TWO_PI, (float) r.nextGaussian() * 0.09f), 90, 0.5f + (float) Math.pow(r.nextFloat(), 3) * 2.2f, r.nextFloat());
        VertexBuffer vb = new VertexBuffer(VertexBuffer.Usage.STATIC);
        vb.bind();
        vb.upload(bb.buildOrThrow());
        VertexBuffer.unbind();
        return vb;
    }

    private static Vector3f direccion(float ang, float y) {
        return new Vector3f(Mth.cos(ang), y, Mth.sin(ang)).normalize();
    }

    /** Un cuadradito torcido. */
    private static void piedra(BufferBuilder bb, RandomSource r, Vector3f d, float lejos, float t, float luz, float tono) {
        Vector3f u = new Vector3f(d).cross(0, 1, 0).normalize(), v = new Vector3f(d).cross(u);
        float g = r.nextFloat() * Mth.TWO_PI;
        for (int k = 0; k < 4; k++) {
            float b = g + k * Mth.HALF_PI, s = t * (0.7f + r.nextFloat() * 0.6f);
            bb.addVertex(d.x * lejos + (u.x * Mth.cos(b) + v.x * Mth.sin(b)) * s, d.y * lejos + (u.y * Mth.cos(b) + v.y * Mth.sin(b)) * s, d.z * lejos + (u.z * Mth.cos(b) + v.z * Mth.sin(b)) * s)
                    .setColor(luz * (0.95f - tono * 0.1f), luz * (0.86f - tono * 0.08f), luz * (0.74f + tono * 0.14f), 1);
        }
    }

    /** Una roca de verdad, con bultos: solo la mitad que se ve, y más clara por arriba, por donde le da el Sol. */
    private static void roca(BufferBuilder bb, RandomSource r, Vector3f d, float lejos, float t, float tono) {
        Vector3f u = new Vector3f(d).cross(0, 1, 0).normalize(), v = new Vector3f(u).cross(d).normalize(), c = new Vector3f(d).mul(lejos);
        float alarga = 0.6f + r.nextFloat() * 0.4f, giro = r.nextFloat() * Mth.TWO_PI, fase = r.nextFloat() * 9;
        int n = 10, anillos = 4;
        Vector3f[][] p = new Vector3f[anillos + 1][n];
        for (int j = 0; j <= anillos; j++)
            for (int i = 0; i < n; i++) {
                float b = j * Mth.HALF_PI / anillos, g = i * Mth.TWO_PI / n;
                float bulto = 1 + 0.16f * Mth.sin(g * 2 + fase + b) + 0.11f * Mth.sin(g * 3 - fase * 2) * Mth.sin(b * 2);
                float x = Mth.cos(g) * Mth.sin(b) * bulto, y = Mth.sin(g) * Mth.sin(b) * bulto * alarga;
                // el eje largo, cada una para un lado
                float px = x * Mth.cos(giro) - y * Mth.sin(giro), py = x * Mth.sin(giro) + y * Mth.cos(giro);
                p[j][i] = new Vector3f(u).mul(px).add(new Vector3f(v).mul(py)).add(new Vector3f(d).mul(-Mth.cos(b)));
            }
        for (int j = 0; j < anillos; j++)
            for (int i = 0; i < n; i++) {
                int s = (i + 1) % n;
                Vector3f cara = new Vector3f(p[j][i]).add(p[j + 1][i]).add(p[j + 1][s]).add(p[j][s]).normalize();
                float luz = Mth.clamp(0.24f + 0.62f * cara.dot(SOL) - 0.12f * cara.dot(d), 0.045f, 0.85f) * (0.9f + 0.2f * ((i * 7 + j * 3) % 5) / 5);
                for (Vector3f q : new Vector3f[] { p[j][i], p[j + 1][i], p[j + 1][s], p[j][s] })
                    bb.addVertex(c.x + q.x * t, c.y + q.y * t, c.z + q.z * t).setColor(luz * (0.95f - tono * 0.12f), luz * (0.86f - tono * 0.08f), luz * (0.76f + tono * 0.12f), 1);
            }
    }
}
