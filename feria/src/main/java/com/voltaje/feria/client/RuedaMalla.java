package com.voltaje.feria.client;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.voltaje.feria.noria.NoriaBlockEntity;

import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.phys.Vec3;

/** El armazón de la noria: se calcula una vez para cada tamaño y luego se repite cada vez, ya girado y con su color. */
final class RuedaMalla {

    /** Lo que separa los dos aros del centro, y las patas. */
    static final double HONDO = 1.0, PATAS = 1.55, DENTRO = 1.7;
    private static final RuedaMalla[] RUEDAS = new RuedaMalla[NoriaBlockEntity.RADIOS.length], PIES = new RuedaMalla[NoriaBlockEntity.RADIOS.length];

    // cada punto: el sitio, hacia dónde mira, la textura, y si va del color elegido
    private float[] d = new float[4096];
    private int n = 0;

    private RuedaMalla() {
    }

    static RuedaMalla rueda(int talla) {
        if (RUEDAS[talla] == null)
            RUEDAS[talla] = hacerRueda(NoriaBlockEntity.RADIOS[talla], NoriaBlockEntity.CABINAS[talla]);
        return RUEDAS[talla];
    }

    static RuedaMalla pies(int talla) {
        if (PIES[talla] == null)
            PIES[talla] = hacerPies(NoriaBlockEntity.RADIOS[talla], NoriaBlockEntity.RADIOS[talla] + NoriaBlockEntity.CUELGA + 0.15);
        return PIES[talla];
    }

    private static Vec3 en(double r, double a, double z) {
        return new Vec3(Math.sin(a) * r, -Math.cos(a) * r, z);
    }

    private static RuedaMalla hacerRueda(double r, int cabinas) {
        RuedaMalla m = new RuedaMalla();
        MallaVia v = m.lapiz();
        int partes = cabinas * 3;
        double paso = Math.PI * 2 / partes;
        for (int lado = -1; lado <= 1; lado += 2) {
            double z = HONDO * lado;
            for (int i = 0; i < partes; i++) {
                double a = i * paso, b = a + paso;
                v.con(0xFF, 0).viga(en(r, a, z), en(r, b, z), 0.1f, MallaVia.PINTURA);
                v.con(0xFF, 0).viga(en(r - DENTRO, a, z), en(r - DENTRO, b, z), 0.07f, MallaVia.PINTURA);
                // el zigzag que une los dos aros
                v.con(0, 0).viga(en(i % 2 == 0 ? r : r - DENTRO, a, z), en(i % 2 == 0 ? r - DENTRO : r, b, z), 0.045f, MallaVia.LISO);
            }
            for (int i = 0; i < cabinas; i++) {
                double a = Math.PI * 2 * i / cabinas;
                v.con(0, 0).viga(en(0.5, a, z * 0.75), en(r, a, z), 0.075f, MallaVia.LISO);
            }
        }
        for (int i = 0; i < cabinas; i++) {
            double a = Math.PI * 2 * i / cabinas;
            v.con(0, 0).viga(en(r, a, -HONDO), en(r, a, HONDO), 0.06f, MallaVia.LISO);
            v.con(0, 0).viga(en(r - DENTRO, a, -HONDO), en(r - DENTRO, a, HONDO), 0.05f, MallaVia.LISO);
        }
        return m;
    }

    private static RuedaMalla hacerPies(double r, double alto) {
        RuedaMalla m = new RuedaMalla();
        MallaVia v = m.lapiz();
        double abre = r * 0.55;
        for (int lado = -1; lado <= 1; lado += 2) {
            double z = PATAS * lado;
            Vec3 eje = new Vec3(0, 0, z);
            for (int k = -1; k <= 1; k += 2) {
                Vec3 pie = new Vec3(abre * k, -alto, z + 0.35 * lado);
                v.con(0xFF, 0).viga(pie, eje, 0.17f, MallaVia.APOYO);
                v.con(0, 0).viga(pie, pie.add(0, 0.16, 0), 0.42f, MallaVia.LISO);
            }
            for (double t : new double[] { 0.3, 0.58 })
                v.con(0, 0).viga(new Vec3(-abre * (1 - t), -alto * (1 - t), z + 0.35 * lado * (1 - t)), new Vec3(abre * (1 - t), -alto * (1 - t), z + 0.35 * lado * (1 - t)), 0.09f, MallaVia.LISO);
        }
        v.con(0, 0).viga(new Vec3(0, 0, -PATAS - 0.25), new Vec3(0, 0, PATAS + 0.25), 0.24f, MallaVia.LISO);
        return m;
    }

    /** Un lápiz de los de la vía, que en vez de dibujar apunta los puntos. El azul puro quiere decir el elegido. */
    private MallaVia lapiz() {
        return new MallaVia(new Apunta(), new Matrix4f(), null, Vec3.ZERO, 1, true);
    }

    private final class Apunta implements VertexConsumer {

        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            if (n + 9 > d.length)
                d = java.util.Arrays.copyOf(d, d.length * 2);
            d[n] = x;
            d[n + 1] = y;
            d[n + 2] = z;
            return this;
        }

        @Override
        public VertexConsumer setColor(int r, int g, int b, int a) {
            d[n + 8] = b > 100 ? 1 : 0;
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            d[n + 6] = u;
            d[n + 7] = v;
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            return this;
        }

        /** Es lo último que se pone de cada punto. */
        @Override
        public VertexConsumer setNormal(float x, float y, float z) {
            d[n + 3] = x;
            d[n + 4] = y;
            d[n + 5] = z;
            n += 9;
            return this;
        }
    }

    void dibujar(PoseStack.Pose p, VertexConsumer vc, int color, int luz) {
        for (int i = 0; i < n; i += 9) {
            int c = d[i + 8] > 0 ? 0xFF000000 | color : 0xFFE6EAEE;
            vc.addVertex(p, d[i], d[i + 1], d[i + 2]).setColor(c).setUv(d[i + 6], d[i + 7]).setOverlay(OverlayTexture.NO_OVERLAY).setLight(luz).setNormal(p, d[i + 3], d[i + 4], d[i + 5]);
        }
    }
}
