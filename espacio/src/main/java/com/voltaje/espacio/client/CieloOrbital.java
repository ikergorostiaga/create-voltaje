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
import com.voltaje.espacio.orbita.Orbita;

import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

/**
 * El cielo de la órbita: la Tierra ocupa medio cielo por debajo y va pasando, con sus nubes, sus ciudades encendidas de noche, las
 * tormentas y el borde azul del aire, que se pone naranja cuando sale el sol. El mapa es la franja entre 67,5 grados norte y sur.
 */
public class CieloOrbital extends DimensionSpecialEffects {

    private static final int GAJOS = 64, ANILLOS = 12;
    /** A qué distancia se dibuja el centro de la Tierra, y su radio respecto a esa distancia (cuanto más cerca de 1, más bajo se está). */
    private static final float CENTRO = 250, ALTO = 0.92f, BAJO = 0.985f;
    /** Lo que se tarda en dar una vuelta, lo inclinada que va, y hasta qué latitud llega el mapa. */
    private static final double VUELTA = 72_000, INCLINADA = Math.toRadians(42), MAPA = Math.toRadians(67.5);
    /** El sitio que tiene debajo a mediodía del primer día es España. Cada vuelta pasa un poco más al oeste. */
    private static final double EMPIEZA = 94 / 360.0, CORRE = 1 / 16.0;
    /** A cuántos grados por encima del borde se calcula el color del aire. */
    private static final float[] AIRE = { 0, 0.2f, 0.5f, 0.9f, 1.3f, 1.7f, 2.1f, 2.8f, 4, 5.5f, 8 };

    private final int n = (ANILLOS + 1) * (GAJOS + 1);
    /** De cada punto de la malla: dónde está, hacia dónde mira, qué trozo del mapa le toca y cuánta luz le da. */
    private final float[] px = new float[n], py = new float[n], pz = new float[n], u = new float[n], v = new float[n], dia = new float[n], sol = new float[n], borde = new float[n];
    private VertexBuffer estrellas;

    public CieloOrbital() {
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
            estrellas = CieloLunar.hacerEstrellas();
        RenderSystem.setShaderColor(1, 1, 1, 1);
        estrellas.bind();
        estrellas.drawWithShader(ms.last().pose(), proyeccion, GameRenderer.getPositionColorShader());
        VertexBuffer.unbind();
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        Matrix4f m = ms.last().pose();
        CieloLunar.cuadro(m, "brillo", 52, 0.55f, 0.5f, 0.42f);
        CieloLunar.cuadro(m, "brillo", 24, 0.9f, 0.85f, 0.75f);
        CieloLunar.cuadro(m, "sol", 9, 1, 1, 1);
        // la Luna, siempre llena, al otro lado
        RenderSystem.defaultBlendFunc();
        ms.mulPose(Axis.XP.rotationDegrees(158));
        ms.mulPose(Axis.ZP.rotationDegrees(14));
        CieloLunar.cuadro(ms.last().pose(), "luna", 3.4f, 1, 1, 1);
        ms.popPose();

        Vector3f s = new Vector3f(0, 1, 0).rotate(new Quaternionf().rotateY(-Mth.HALF_PI).rotateX(hora * Mth.TWO_PI));
        float k = Mth.lerp(Orbita.roce(camara.getPosition().y), ALTO, BAJO);
        double t = level.getDayTime() + pt;
        calcular(k, t, s);
        m = ms.last().pose();
        RenderSystem.disableBlend();
        malla(m, "orbita_tierra", 0);
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
        malla(m, "orbita_luces", 0);
        RenderSystem.defaultBlendFunc();
        // las nubes van un poco a su aire
        malla(m, "orbita_nubes", (float) (t / 1_900_000 % 1));
        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
        reflejo(m, k, s);
        relampagos(m, k, s, level.getGameTime(), pt);
        aire(m, k, s);

        RenderSystem.setShaderColor(1, 1, 1, 1);
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
        return true;
    }

    // ------------------------------------------------------------------ la Tierra

    private static float suave(float a, float x, float b) {
        float t = Mth.clamp((x - a) / (b - a), 0, 1);
        return t * t * (3 - 2 * t);
    }

    /** El casquete que se ve: anillos desde justo debajo hasta el borde, repartidos según el ángulo con que se miran. */
    private void calcular(float k, double t, Vector3f s) {
        double giro = Math.PI / 2 + (t - 6000) / VUELTA * Math.PI * 2, corrido = EMPIEZA + (t - 6000) / VUELTA * CORRE;
        double cg = Math.cos(giro), sg = Math.sin(giro), si = Math.sin(INCLINADA), ci = Math.cos(INCLINADA);
        // los ejes del mundo vistos desde la Tierra: hacia arriba, hacia donde se avanza (el este) y hacia el sur
        double ax = cg, ay = sg * si, az = -sg * ci, fx = -sg, fy = cg * si, fz = -cg * ci;
        double dx = fy * az - fz * ay, dy = fz * ax - fx * az, dz = fx * ay - fy * ax;
        float r = k * CENTRO;
        double limite = Math.asin(k);
        for (int j = 0, i = 0; j <= ANILLOS; j++) {
            double mira = limite * Math.sin(Math.PI / 2 * j / ANILLOS);
            double g = Math.asin(Math.min(1, Math.sin(mira) / k)) - mira;
            float alto = (float) Math.cos(g), lado = (float) Math.sin(g);
            for (int q = 0; q <= GAJOS; q++, i++) {
                float a = Mth.TWO_PI * q / GAJOS, nx = lado * Mth.cos(a), nz = lado * Mth.sin(a);
                px[i] = nx * r;
                py[i] = alto * r - CENTRO;
                pz[i] = nz * r;
                double ex = nx * fx + alto * ax + nz * dx, ey = nx * fy + alto * ay + nz * dy, ez = nx * fz + alto * az + nz * dz;
                u[i] = (float) Mth.positiveModulo(Math.atan2(-ez, ex) / (Math.PI * 2) + 0.5 - corrido, 1);
                v[i] = (float) Mth.clamp(0.5 - Math.asin(Mth.clamp(ey, -1, 1)) / MAPA / 2, 0.001, 0.999);
                sol[i] = nx * s.x + alto * s.y + nz * s.z;
                dia[i] = suave(-0.06f, sol[i], 0.30f);
                float lejos = Mth.sqrt(px[i] * px[i] + py[i] * py[i] + pz[i] * pz[i]);
                float frente = Mth.clamp(-(nx * px[i] + alto * py[i] + nz * pz[i]) / lejos, 0, 1);
                borde[i] = (1 - frente) * (1 - frente) * (1 - frente);
            }
        }
    }

    private void malla(Matrix4f m, String textura, float corre) {
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        RenderSystem.setShaderTexture(0, Luz.textura(textura));
        BufferBuilder bb = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        int que = textura.endsWith("luces") ? 1 : textura.endsWith("nubes") ? 2 : 0, f = GAJOS + 1;
        for (int j = 0; j < ANILLOS; j++)
            for (int q = 0; q < GAJOS; q++) {
                int i = j * f + q;
                if (que == 1 && sol[i] > 0 && sol[i + 1] > 0 && sol[i + f] > 0 && sol[i + f + 1] > 0)
                    continue;
                float u0 = u[i + f];
                punto(bb, m, i, u0, corre, que);
                punto(bb, m, i + f, u0, corre, que);
                punto(bb, m, i + f + 1, u0, corre, que);
                punto(bb, m, i + 1, u0, corre, que);
            }
        var datos = bb.build();
        if (datos != null)
            BufferUploader.drawWithShader(datos);
    }

    private void punto(BufferBuilder bb, Matrix4f m, int i, float cerca, float corre, int que) {
        // donde el mapa da la vuelta, se sigue contando
        float uu = u[i] - cerca > 0.5f ? u[i] - 1 : u[i] - cerca < -0.5f ? u[i] + 1 : u[i];
        bb.addVertex(m, px[i], py[i], pz[i]).setUv(uu + corre, v[i]);
        float l = dia[i], d = sol[i];
        if (que == 1) {
            float n = suave(0.08f, -d, 0.22f);
            bb.setColor(n, n, n, 1);
            return;
        }
        // cerca de donde amanece, la luz es naranja; de noche queda la de la Luna
        float r = l, g = l * (0.72f + 0.28f * suave(0, d, 0.34f)), b = l * (0.5f + 0.5f * suave(0.02f, d, 0.42f));
        if (que == 0)
            bb.setColor(Math.max(r, 0.10f), Math.max(g, 0.12f), Math.max(b, 0.17f), 1);
        else
            bb.setColor(Math.max(r, 0.035f), Math.max(g, 0.04f), Math.max(b, 0.06f), 0.45f + 0.55f * l);
    }

    // ------------------------------------------------------------------ el aire

    /** La neblina azul de encima y el anillo de alrededor. */
    private void aire(Matrix4f m, float k, Vector3f s) {
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        BufferBuilder bb = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        int f = GAJOS + 1;
        for (int j = 0; j < ANILLOS; j++)
            for (int q = 0; q < GAJOS; q++) {
                int i = j * f + q;
                for (int e : new int[] { i, i + f, i + f + 1, i + 1 }) {
                    float a = borde[e] * dia[e] * 0.85f;
                    bb.addVertex(m, px[e], py[e], pz[e]).setColor(0.32f * a, 0.56f * a, 0.95f * a, 1);
                }
            }
        double limite = Math.asin(k), g = Math.acos(k);
        float gs = (float) Math.sin(g), gc = (float) Math.cos(g), lejos = (float) (CENTRO * Math.sqrt(1 - k * k));
        float[][] c = new float[2][AIRE.length * 3];
        for (int q = 0; q <= GAJOS; q++) {
            float a = Mth.TWO_PI * q / GAJOS, d = gs * Mth.cos(a) * s.x + gc * s.y + gs * Mth.sin(a) * s.z;
            float[] ahora = c[q & 1];
            for (int e = 0; e < AIRE.length; e++)
                color(AIRE[e], d, ahora, e * 3);
            if (q == 0)
                continue;
            for (int e = 0; e < AIRE.length - 1; e++) {
                float a0 = a - Mth.TWO_PI / GAJOS;
                anillo(bb, m, limite, lejos, a0, e, c[1 - (q & 1)]);
                anillo(bb, m, limite, lejos, a0, e + 1, c[1 - (q & 1)]);
                anillo(bb, m, limite, lejos, a, e + 1, ahora);
                anillo(bb, m, limite, lejos, a, e, ahora);
            }
        }
        BufferUploader.drawWithShader(bb.buildOrThrow());
    }

    private static void anillo(BufferBuilder bb, Matrix4f m, double limite, float lejos, float a, int e, float[] c) {
        double b = limite + Math.toRadians(AIRE[e]);
        float lado = (float) Math.sin(b) * lejos;
        bb.addVertex(m, lado * Mth.cos(a), (float) -Math.cos(b) * lejos, lado * Mth.sin(a)).setColor(c[e * 3], c[e * 3 + 1], c[e * 3 + 2], 1);
    }

    /** El color del aire a tantos grados del borde, según cómo le dé el sol a ese trozo: azul, naranja al amanecer o el verdoso de la noche. */
    private static void color(float grados, float d, float[] c, int i) {
        float l = suave(-0.22f, d, 0.25f), rojo = (float) Math.exp(-(d / 0.13f) * (d / 0.13f));
        float a = (float) Math.exp(-grados / 1.5f), b = (float) Math.exp(-grados / 0.5f), alba = (float) Math.exp(-grados / 0.9f) * rojo;
        float noche = (float) Math.exp(-((grados - 1.7f) / 0.35f) * ((grados - 1.7f) / 0.35f)) * (1 - l), dd = l * (1 - 0.55f * rojo);
        c[i] = Math.min(1, (a * 0.42f + b * 0.5f) * dd + alba * 1.1f + noche * 0.08f);
        c[i + 1] = Math.min(1, (a * 0.68f + b * 0.4f) * dd + alba * 0.42f + noche * 0.22f);
        c[i + 2] = Math.min(1, (a + b * 0.25f) * dd + alba * 0.10f + noche * 0.11f);
        if (grados >= AIRE[AIRE.length - 1])
            c[i] = c[i + 1] = c[i + 2] = 0;
    }

    // ------------------------------------------------------------------ brillos

    /** El sol reflejado en el mar: en el punto que mira a medio camino entre el sol y quien lo ve. */
    private static void reflejo(Matrix4f m, float k, Vector3f s) {
        Vector3f h = new Vector3f(0, 1, 0), p = new Vector3f();
        for (int i = 0; i < 6; i++) {
            p.set(h).mul(k * CENTRO).sub(0, CENTRO, 0);
            h.set(p).negate().normalize().add(s).normalize();
        }
        float fuerza = suave(0, h.dot(s), 0.3f) * suave(k + 0.002f, h.y, 1);
        if (fuerza > 0.01f)
            mancha(m, h, k, 9, 0.75f * fuerza, 0.68f * fuerza, 0.5f * fuerza);
    }

    /** Las tormentas eléctricas del lado de noche: cada poco parpadea una nube. */
    private static void relampagos(Matrix4f m, float k, Vector3f s, long hora, float pt) {
        float limite = (float) Math.acos(k);
        for (int i = 0; i < 5; i++) {
            long t = hora + i * 23L, turno = t / 60;
            float dentro = t % 60 + pt;
            RandomSource r = RandomSource.create(turno * 31 + i * 7919L);
            float g = limite * Mth.sqrt(r.nextFloat()) * 0.93f, a = r.nextFloat() * Mth.TWO_PI, empieza = r.nextFloat() * 40, tam = 1.4f + r.nextFloat() * 2.4f;
            float x = dentro - empieza;
            if (x < 0 || x > 9)
                continue;
            Vector3f n = new Vector3f(Mth.sin(g) * Mth.cos(a), Mth.cos(g), Mth.sin(g) * Mth.sin(a));
            float fuerza = (1 - x / 9) * (0.55f + 0.45f * Mth.sin(x * 4.1f + i)) * suave(0.05f, -n.dot(s), 0.2f);
            if (fuerza > 0.02f)
                mancha(m, n, k, tam, 0.62f * fuerza, 0.72f * fuerza, fuerza);
        }
    }

    /** Un resplandor pegado al suelo en el sitio que mira hacia ahí. */
    private static void mancha(Matrix4f m, Vector3f n, float k, float tam, float r, float g, float b) {
        Vector3f p = new Vector3f(n).mul(k * CENTRO).sub(0, CENTRO, 0);
        Vector3f x = new Vector3f(n).cross(Math.abs(n.z) > 0.9f ? new Vector3f(1, 0, 0) : new Vector3f(0, 0, 1)).normalize().mul(tam), y = new Vector3f(n).cross(x);
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        RenderSystem.setShaderTexture(0, Luz.textura("brillo"));
        BufferBuilder bb = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        for (int i = 0; i < 4; i++) {
            float a = i == 0 || i == 3 ? -1 : 1, c = i < 2 ? -1 : 1;
            bb.addVertex(m, p.x + x.x * a + y.x * c, p.y + x.y * a + y.y * c, p.z + x.z * a + y.z * c).setUv((a + 1) / 2, (c + 1) / 2).setColor(r, g, b, 1);
        }
        BufferUploader.drawWithShader(bb.buildOrThrow());
    }
}
