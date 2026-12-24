package com.voltaje.defensa.client;

import java.util.function.Function;

import org.joml.Matrix4f;
import org.joml.Quaternionf;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.voltaje.defensa.VoltajeDefensa;

import net.minecraft.Util;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * Un cuerpo redondo hecho dando la vuelta a un perfil, como en un torno: los platillos. El perfil son parejas (radio, altura)
 * en bloques, desde el centro de arriba hacia fuera y de vuelta al centro de abajo.
 *
 * La textura tiene arriba a la izquierda la nave vista desde arriba, a la derecha vista desde abajo y, debajo de las dos, una
 * tira con lo que se ve de lado. La dibuja herramientas/texturas/naves.py leyendo estos mismos perfiles.
 */
final class Torno {

    /** Por debajo de esto una cara cuenta como pared y usa la tira de los lados. */
    private static final float PARED = 0.45f;
    private static final Function<ResourceLocation, RenderType> CRISTAL = Util.memoize(Luz::cristalDe);

    private final float[] perfil;
    private final int gajos, vueltas;
    private final float radio, bajo, alto, corte;
    private final ResourceLocation piel, brillo;

    /** gajos: caras que tiene la vuelta entera. vueltas: veces que se repite la tira de los lados. */
    Torno(String textura, int gajos, int vueltas, float... perfil) {
        this.perfil = perfil;
        this.gajos = gajos;
        this.vueltas = vueltas;
        float r = 0, y0 = Float.MAX_VALUE, y1 = -Float.MAX_VALUE;
        for (int i = 0; i < perfil.length; i += 2) {
            r = Math.max(r, perfil[i]);
            y0 = Math.min(y0, perfil[i + 1]);
            y1 = Math.max(y1, perfil[i + 1]);
        }
        radio = r;
        bajo = y0;
        alto = y1;
        corte = 2 * r / (2 * r + y1 - y0);
        piel = ResourceLocation.fromNamespaceAndPath(VoltajeDefensa.MOD_ID, "textures/entity/nave/" + textura + ".png");
        brillo = ResourceLocation.fromNamespaceAndPath(VoltajeDefensa.MOD_ID, "textures/entity/nave/" + textura + "_brillo.png");
    }

    void dibujar(PoseStack ms, MultiBufferSource buffer, int luz, int golpe) {
        dibujar(ms, buffer, luz, golpe, 1);
    }

    /** claro: de 0 (negro, quemado) a 1. */
    void dibujar(PoseStack ms, MultiBufferSource buffer, int luz, int golpe, float claro) {
        vuelta(ms.last(), buffer.getBuffer(RenderType.entityCutoutNoCull(piel)), luz, golpe, gris(claro));
    }

    /** Las luces: suman su color a lo ya dibujado y se ven igual de noche. */
    void brillar(PoseStack ms, MultiBufferSource buffer, float fuerza) {
        if (fuerza > 0.01f)
            vuelta(ms.last(), buffer.getBuffer(RenderType.eyes(brillo)), 0xF000F0, OverlayTexture.NO_OVERLAY, gris(fuerza));
    }

    /** Como cristal: se ve lo de dentro, y va después de todo lo demás. */
    void cristal(PoseStack ms, MultiBufferSource buffer, int luz) {
        vuelta(ms.last(), buffer.getBuffer(CRISTAL.apply(piel)), luz, OverlayTexture.NO_OVERLAY, -1);
    }

    private static int gris(float f) {
        int g = Math.round(Mth.clamp(f, 0, 1) * 255);
        return 0xFF000000 | g << 16 | g << 8 | g;
    }

    private void vuelta(PoseStack.Pose p, VertexConsumer vc, int luz, int golpe, int color) {
        int por = gajos / vueltas;
        for (int i = 0; i + 3 < perfil.length; i += 2) {
            float r0 = perfil[i], y0 = perfil[i + 1], r1 = perfil[i + 2], y1 = perfil[i + 3];
            float l = Mth.sqrt((r1 - r0) * (r1 - r0) + (y1 - y0) * (y1 - y0));
            // hacia fuera y hacia arriba de esa banda
            float nr = -(y1 - y0) / l, ny = (r1 - r0) / l;
            for (int g = 0; g < gajos; g++) {
                float a0 = Mth.TWO_PI * g / gajos, a1 = Mth.TWO_PI * (g + 1) / gajos, am = (a0 + a1) / 2;
                float nx = Mth.cos(am) * nr, nz = Mth.sin(am) * nr, u0 = g % por / (float) por, u1 = u0 + 1f / por;
                punto(p, vc, r0, y0, a0, u0, nx, ny, nz, luz, golpe, color);
                punto(p, vc, r0, y0, a1, u1, nx, ny, nz, luz, golpe, color);
                punto(p, vc, r1, y1, a1, u1, nx, ny, nz, luz, golpe, color);
                punto(p, vc, r1, y1, a0, u0, nx, ny, nz, luz, golpe, color);
            }
        }
    }

    private void punto(PoseStack.Pose p, VertexConsumer vc, float r, float y, float a, float u, float nx, float ny, float nz, int luz, int golpe, int color) {
        float x = Mth.cos(a) * r, z = Mth.sin(a) * r;
        boolean pared = Math.abs(ny) < PARED;
        vc.addVertex(p, x, y, z).setColor(color)
                .setUv(pared ? u : (x / radio + 1) / 4 + (ny < 0 ? 0.5f : 0), pared ? corte + (alto - y) / (alto - bajo) * (1 - corte) : (z / radio + 1) / 2 * corte)
                .setOverlay(golpe).setLight(luz).setNormal(p, nx, ny, nz);
    }

    /**
     * La compuerta de abajo: hojas de tarta con la bisagra en el borde de fuera, que se abren hacia abajo como una flor.
     * abre: de 0 (cerrada, sigue el dibujo de la panza) a 1.
     */
    void petalos(PoseStack ms, MultiBufferSource buffer, int luz, int golpe, float r, float y, int cuantos, float abre) {
        for (int i = 0; i < cuantos; i++) {
            float a0 = Mth.TWO_PI * i / cuantos, a1 = Mth.TWO_PI * (i + 1) / cuantos, am = (a0 + a1) / 2, c = Mth.cos(am), s = Mth.sin(am), h = r * Mth.cos((a1 - a0) / 2);
            ms.pushPose();
            ms.translate(c * h, y, s * h);
            ms.mulPose(new Quaternionf().rotateAxis(abre * 1.95f, -s, 0, c));
            ms.translate(-c * h, -y, -s * h);
            var p = ms.last();
            VertexConsumer vc = buffer.getBuffer(RenderType.entityCutoutNoCull(piel));
            float[][] esq = { { 0, a0 }, { r, a0 }, { r, a1 }, { 0, a1 } };
            for (int cara = 0; cara < 2; cara++)
                for (float[] e : esq)
                    punto(p, vc, e[0], y + cara * 0.22f, e[1], 0, 0, cara == 0 ? -1 : 1, 0, luz, golpe, -1);
            // los cantos
            for (float a : new float[] { a0, a1 }) {
                float nx = -Mth.sin(a) * (a == a0 ? -1 : 1), nz = Mth.cos(a) * (a == a0 ? -1 : 1);
                punto(p, vc, 0.1f, y, a, 0, nx, 0, nz, luz, golpe, -1);
                punto(p, vc, r, y, a, 1f / vueltas, nx, 0, nz, luz, golpe, -1);
                punto(p, vc, r, y + 0.22f, a, 1f / vueltas, nx, 0, nz, luz, golpe, -1);
                punto(p, vc, 0.1f, y + 0.22f, a, 0, nx, 0, nz, luz, golpe, -1);
            }
            ms.popPose();
        }
    }

    // ------------------------------------------------------------------ luz (con los RenderType de Luz)

    /** Un cono o un tubo de luz de plasma entre dos alturas, cada una con su radio y su fuerza. corre: lo que se mueve el dibujo. */
    static void tubo(VertexConsumer vc, Matrix4f m, float r0, float y0, float a0, float r1, float y1, float a1, float giro, float corre, float r, float g, float b) {
        int lados = 24;
        float v = Math.abs(y1 - y0) / 9;
        for (int i = 0; i < lados; i++) {
            float f0 = i / (float) lados, f1 = (i + 1) / (float) lados;
            float c0 = Mth.cos(f0 * Mth.TWO_PI), s0 = Mth.sin(f0 * Mth.TWO_PI), c1 = Mth.cos(f1 * Mth.TWO_PI), s1 = Mth.sin(f1 * Mth.TWO_PI);
            RayoOrbitalRenderer.punto(vc, m, c0 * r0, y0, s0 * r0, f0 * 2 + giro, corre, r, g, b, a0);
            RayoOrbitalRenderer.punto(vc, m, c0 * r1, y1, s0 * r1, f0 * 2 + giro, corre + v, r, g, b, a1);
            RayoOrbitalRenderer.punto(vc, m, c1 * r1, y1, s1 * r1, f1 * 2 + giro, corre + v, r, g, b, a1);
            RayoOrbitalRenderer.punto(vc, m, c1 * r0, y0, s1 * r0, f1 * 2 + giro, corre, r, g, b, a0);
        }
    }

    /** El rayo con el que suben y bajan cosas: un cono verde o azul con anillos que lo recorren. largo: hasta el suelo. */
    static void tractor(PoseStack ms, MultiBufferSource buffer, float arriba, float abajo, float largo, float t, float fuerza, float r, float g, float b) {
        if (fuerza <= 0.01f)
            return;
        Matrix4f m = ms.last().pose();
        VertexConsumer vc = buffer.getBuffer(RenderType.lightning());
        cono(vc, m, arriba, abajo, largo, r, g, b, 0.30f * fuerza, 0.07f * fuerza);
        cono(vc, m, arriba * 0.6f, abajo * 0.6f, largo, r, g, b, 0.30f * fuerza, 0.05f * fuerza);
        tubo(buffer.getBuffer(Luz.PLASMA), m, arriba, 0, 0.55f * fuerza, abajo, -largo, 0.25f * fuerza, t * 0.01f, t * 0.035f, r, g, b);
        vc = buffer.getBuffer(Luz.ONDA);
        for (int i = 0; i < 5; i++) {
            float f = 1 - (t / 34 + i / 5f) % 1;
            RayoOrbitalRenderer.suelo(vc, m, -largo * f, Mth.lerp(f, arriba, abajo) * 1.05f, 0, r, g, b, 0.75f * fuerza * Mth.sin(f * Mth.PI));
        }
        vc = buffer.getBuffer(Luz.BRILLO);
        RayoOrbitalRenderer.suelo(vc, m, -largo + 0.06f, abajo * 2, 0, r, g, b, 0.8f * fuerza);
        RayoOrbitalRenderer.suelo(vc, m, -0.05f, arriba * 2.2f, 0, r, g, b, 0.9f * fuerza);
    }

    private static void cono(VertexConsumer vc, Matrix4f m, float arriba, float abajo, float largo, float r, float g, float b, float a0, float a1) {
        int lados = 20;
        for (int i = 0; i < lados; i++) {
            float w0 = Mth.TWO_PI * i / lados, w1 = Mth.TWO_PI * (i + 1) / lados;
            for (int cara = 0; cara < 2; cara++) {
                float p = cara == 0 ? w0 : w1, q = cara == 0 ? w1 : w0;
                vc.addVertex(m, Mth.cos(p) * arriba, 0, Mth.sin(p) * arriba).setColor(r, g, b, a0);
                vc.addVertex(m, Mth.cos(q) * arriba, 0, Mth.sin(q) * arriba).setColor(r, g, b, a0);
                vc.addVertex(m, Mth.cos(q) * abajo, -largo, Mth.sin(q) * abajo).setColor(r, g, b, a1);
                vc.addVertex(m, Mth.cos(p) * abajo, -largo, Mth.sin(p) * abajo).setColor(r, g, b, a1);
            }
        }
    }

    /** Una cúpula aplastada de luz de plasma, de radio r y altura al, con el centro en el origen. */
    static void burbuja(VertexConsumer vc, Matrix4f m, float radio, float al, float t, float r, float g, float b, float a) {
        int filas = 10, lados = 28;
        for (int i = 0; i < filas; i++) {
            float f0 = i / (float) filas, f1 = (i + 1) / (float) filas, p0 = (f0 - 0.5f) * Mth.PI, p1 = (f1 - 0.5f) * Mth.PI;
            for (int j = 0; j < lados; j++) {
                float u0 = j / (float) lados, u1 = (j + 1) / (float) lados;
                float[][] q = { { p0, u0, f0 }, { p0, u1, f0 }, { p1, u1, f1 }, { p1, u0, f1 } };
                for (float[] k : q)
                    RayoOrbitalRenderer.punto(vc, m, Mth.cos(k[0]) * Mth.cos(k[1] * Mth.TWO_PI) * radio, Mth.sin(k[0]) * al, Mth.cos(k[0]) * Mth.sin(k[1] * Mth.TWO_PI) * radio,
                            k[1] * 5 + t * 0.004f, k[2] * 2 - t * 0.006f, r, g, b, a);
            }
        }
    }
}
