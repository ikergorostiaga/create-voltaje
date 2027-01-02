package com.voltaje.enjambre.client;

import java.util.EnumMap;
import java.util.Map;

import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.voltaje.enjambre.ser.Cuerpo;
import com.voltaje.enjambre.ser.Materia;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;

/**
 * La forma del cuerpo de nanites. Cada miembro es una malla que se estrecha y se ensancha como un músculo, cubierta de escamas diminutas, que se dobla por el
 * codo o la rodilla. Encima van las chapas, las venas de luz que salen del núcleo y las nanites que corren por la superficie.
 * Las medidas van en píxeles del modelo (16 por bloque), con la vertical hacia abajo y el frente hacia -z.
 */
public final class Anatomia {

    public enum Miembro {
        CABEZA(0, 24), CUERPO(0, 12), BRAZO_D(-1, 22), BRAZO_I(1, 22), PIERNA_D(-1, 12), PIERNA_I(1, 12);

        /** Hacia dónde queda su parte de fuera: -1 a la derecha del cuerpo, 1 a la izquierda. */
        final int lado;
        /** Lo alto que cuelga del suelo, para saber cuándo le llegan las piezas. */
        final float alto;

        Miembro(int lado, float alto) {
            this.lado = lado;
            this.alto = alto;
        }

        boolean brazo() {
            return this == BRAZO_D || this == BRAZO_I;
        }

        boolean pierna() {
            return this == PIERNA_D || this == PIERNA_I;
        }

        /** El centro del miembro: los brazos cuelgan un poco por fuera del hombro. */
        float cx() {
            return brazo() ? lado * 0.85f : 0;
        }

        /** La altura a la que se dobla. */
        float junta() {
            return brazo() ? 4.1f : 5.9f;
        }
    }

    /** Todo lo que hace falta para dibujar un cuerpo. */
    public static class Vista {
        public int color = Cuerpo.COLORES[0], tono = 0, vistas = 0, filo = 0, pinchos = 0, denso = 0;
        public float masa = 100, formado = 1, tiempo = 0, dolor = 0, come = 0, martillo = 0, corta = 0, pulso = 0;
        /** Lo que empuja el tentáculo desde el brazo. */
        public float tira = 0;
        /** De 0 a 1, lo que se ha hecho titán. */
        public float titan = 0;
        /** Lo deprisa que va, para que las piezas sueltas se queden atrás. */
        public float prisa = 0;
        public boolean furia = false;

        /** Con un peto puesto, la columna no asoma por la espalda. */
        public boolean peto = false;
        /** La materia que le cubre, la de antes, y por dónde va el cambio (de 0 a 1, del pecho a las puntas). */
        public Materia piel, pielAntes;
        public float muda = 1;
        /** Lo que se doblan el codo, la rodilla, el tobillo y las manos. Lo pone {@link Postura}. */
        public float codoD = -0.25f, codoI = -0.25f, rodillaD = 0.1f, rodillaI = 0.1f, pieD = 0, pieI = 0;
        /** De 0 (abierta) a 1 (puño), lo que se separan los dedos, y lo que gira y se levanta la muñeca. */
        public float punoD = 0.2f, punoI = 0.2f, abreD = 0, abreI = 0, giroD = 0, giroI = 0, munecaD = 0, munecaI = 0;
        /** Desde los ojos de uno mismo: la mano se ve de cerca. */
        public boolean cerca = false;

        float dobla(Miembro m) {
            return switch (m) {
                case BRAZO_D -> codoD;
                case BRAZO_I -> codoI;
                case PIERNA_D -> rodillaD;
                case PIERNA_I -> rodillaI;
                default -> 0;
            };
        }
    }

    // ------------------------------------------------------------------ la textura

    /** Un trozo de la textura (128x256): esquina y lado, en puntos. */
    record Tela(int x, int y, int lado) {
    }

    static final Tela ESCAMAS = new Tela(0, 128, 64), PIEL = new Tela(8, 136, 16), CHAPA_A = new Tela(64, 128, 32), CHAPA_B = new Tela(96, 128, 32), CHAPA_C = new Tela(64, 160, 32), FILO = new Tela(96, 160, 32), ROCA = new Tela(0, 192, 32),
            CRISTAL = new Tela(32, 192, 32), BABA = new Tela(64, 192, 32), CORTEZA = new Tela(96, 192, 32), LUZ = new Tela(0, 224, 32), VENA = new Tela(32, 224, 32), OJO = new Tela(64, 224, 32);
    /** Puntos de la textura por cada píxel del modelo: las nanites de la piel son más finas que un píxel. */
    private static final float FINO = 4.4f;
    static final int BRILLO = LightTexture.FULL_BRIGHT, LIMPIO = OverlayTexture.NO_OVERLAY;

    // ------------------------------------------------------------------ las medidas

    /** Los cortes de cada miembro, de arriba abajo: altura, centro hacia atrás, medio ancho y medio fondo. */
    private static final Map<Miembro, float[][]> CORTES = new EnumMap<>(Miembro.class);
    private static final float[][] CABEZA = { { -8.1f, 1.9f, 0.5f, 0.9f }, { -7.7f, 1.4f, 1.5f, 2.2f }, { -6.8f, 0.9f, 2.5f, 3.15f }, { -5.7f, 0.45f, 3.05f, 3.6f }, { -4.5f, 0.1f, 3.15f, 3.6f }, { -3.2f, -0.25f, 2.9f, 3.2f },
            { -1.9f, -0.75f, 2.35f, 2.6f }, { -0.7f, -1.3f, 1.7f, 1.95f }, { 0.15f, -1.55f, 0.95f, 1.15f } };
    private static final float[][] CUERPO = { { -1.9f, 0.2f, 1.35f, 1.4f }, { -0.5f, 0.35f, 1.6f, 1.45f }, { 0.35f, 0.3f, 3.2f, 1.75f }, { 1.3f, 0.1f, 4.2f, 2.1f }, { 2.9f, -0.1f, 4.35f, 2.4f }, { 4.6f, -0.05f, 3.85f, 2.25f }, { 6.4f, 0.1f, 2.95f, 1.75f },
            { 8, 0.15f, 2.55f, 1.55f }, { 9.5f, 0.05f, 2.9f, 1.75f }, { 11, 0, 3.55f, 2.05f }, { 12.4f, 0, 2.5f, 1.6f } };
    private static final float[][] BRAZO = { { -2.3f, 0, 0.9f, 0.9f }, { -1.5f, 0, 1.7f, 1.7f }, { 0.3f, 0, 1.85f, 1.9f }, { 2.1f, 0, 1.45f, 1.55f }, { 3.6f, 0, 1.12f, 1.25f }, { 4.6f, 0, 1.25f, 1.35f }, { 5.8f, 0, 1.58f, 1.7f }, { 7.2f, 0, 1.3f, 1.45f },
            { 8.5f, 0, 0.88f, 1.02f }, { 9.3f, 0, 0.8f, 0.95f } };
    private static final float[][] PIERNA = { { -0.9f, 0, 1.55f, 1.6f }, { 0.6f, 0, 1.95f, 2.1f }, { 2.4f, 0.05f, 1.85f, 2.05f }, { 4.4f, 0, 1.4f, 1.6f }, { 5.7f, -0.05f, 1.2f, 1.4f }, { 6.8f, 0.15f, 1.3f, 1.5f }, { 8, 0.35f, 1.38f, 1.7f },
            { 9.5f, 0.2f, 0.98f, 1.2f }, { 10.9f, 0.1f, 0.88f, 1.05f } };

    static {
        CORTES.put(Miembro.CABEZA, CABEZA);
        CORTES.put(Miembro.CUERPO, CUERPO);
        CORTES.put(Miembro.BRAZO_D, BRAZO);
        CORTES.put(Miembro.BRAZO_I, BRAZO);
        CORTES.put(Miembro.PIERNA_D, PIERNA);
        CORTES.put(Miembro.PIERNA_I, PIERNA);
    }

    /** Lo comidas que están las esquinas de cada corte. */
    private static final float CHAFLAN = 0.46f;
    /** Las vueltas de la malla: de 0 a 1 es el frente, de 2 a 3 la izquierda del cuerpo (+x), de 4 a 5 la espalda y de 6 a 7 la derecha. */
    private static final float[] FINAS = { 0, 1, 2, 3, 4, 5, 6, 7, 8 }, ANCHAS = { 0, 0.33f, 0.67f, 1, 2, 3, 4, 4.33f, 4.67f, 5, 6, 7, 8 };

    private Anatomia() {
    }

    // ------------------------------------------------------------------ un punto de la superficie

    /** El sitio y la normal de lo último que se ha pedido. Solo se usa al dibujar, que va en un solo hilo. */
    private static float px, py, pz, nx, ny, nz;
    private static float corteZ, corteW, corteD, sube;

    private static float curva(float a, float b, float c, float d, float k) {
        return b + 0.5f * k * (c - a + k * (2 * a - 5 * b + 4 * c - d + k * (3 * (b - c) + d - a)));
    }

    private static void corte(Miembro m, float y) {
        float[][] r = CORTES.get(m);
        int i = 0;
        while (i < r.length - 2 && y > r[i + 1][0])
            i++;
        float[] a = r[Math.max(0, i - 1)], b = r[i], c = r[i + 1], d = r[Math.min(r.length - 1, i + 2)];
        float k = Mth.clamp((y - b[0]) / (c[0] - b[0]), 0, 1);
        corteZ = curva(a[1], b[1], c[1], d[1], k);
        corteW = Math.max(0.1f, curva(a[2], b[2], c[2], d[2], k));
        corteD = Math.max(0.1f, curva(a[3], b[3], c[3], d[3], k));
        sube = (c[2] + c[3] - b[2] - b[3]) * 0.5f / (c[0] - b[0]);
    }

    /** Un punto de la piel sin doblar: la vuelta (de 0 a 8), la altura y lo que sobresale. */
    private static void piel(Miembro m, float u, float y, float fuera, float gordo) {
        corte(m, y);
        float w = corteW * gordo, d = corteD * gordo, c = CHAFLAN, q = Mth.frac(u / 8) * 8, x, z;
        int lado = (int) q;
        float k = q - lado, a = 1 - c;
        switch (lado) {
            case 0 -> {
                x = Mth.lerp(k, -w * a, w * a);
                z = -d;
            }
            case 1 -> {
                x = Mth.lerp(k, w * a, w);
                z = Mth.lerp(k, -d, -d * a);
            }
            case 2 -> {
                x = w;
                z = Mth.lerp(k, -d * a, d * a);
            }
            case 3 -> {
                x = Mth.lerp(k, w, w * a);
                z = Mth.lerp(k, d * a, d);
            }
            case 4 -> {
                x = Mth.lerp(k, w * a, -w * a);
                z = d;
            }
            case 5 -> {
                x = Mth.lerp(k, -w * a, -w);
                z = Mth.lerp(k, d, d * a);
            }
            case 6 -> {
                x = -w;
                z = Mth.lerp(k, d * a, -d * a);
            }
            default -> {
                x = Mth.lerp(k, -w, -w * a);
                z = Mth.lerp(k, -d * a, -d);
            }
        }
        // la normal de una elipse: redondea la luz aunque la malla tenga pocos lados
        float ex = x / (w * w), ez = z / (d * d), l = Mth.sqrt(ex * ex + ez * ez);
        ex /= l;
        ez /= l;
        float s = Mth.sqrt(1 + sube * sube);
        nx = ex / s;
        nz = ez / s;
        ny = -sube / s;
        px = m.cx() + x + nx * fuera;
        py = y + ny * fuera;
        pz = corteZ + z + nz * fuera;
    }

    /** Dobla el último punto por la junta del miembro, en arco. */
    private static void doblar(Miembro m, float ang) {
        if (ang == 0)
            return;
        float r = 1.7f, y0 = m.junta() - r;
        if (py <= y0)
            return;
        float t = Math.min(1, (py - y0) / (2 * r)), a = ang * t, k = 2 * r / ang, ey = y0 + k * Mth.sin(a), ez = k * (1 - Mth.cos(a)), sobra = Math.max(0, py - y0 - 2 * r), c = Mth.cos(a), s = Mth.sin(a), z = pz;
        py = ey + sobra * c - z * s;
        pz = ez + sobra * s + z * c;
        float n = ny;
        ny = n * c - nz * s;
        nz = n * s + nz * c;
    }

    /** Coloca lo que va rígido por debajo de la junta: el antebrazo con su mano, o la espinilla con su pie. */
    private static void debajo(PoseStack ms, Miembro m, float ang) {
        if (Math.abs(ang) < 1e-3f)
            return;
        float r = 1.7f, y0 = m.junta() - r, k = 2 * r / ang;
        ms.translate(0, y0 + k * Mth.sin(ang), k * (1 - Mth.cos(ang)));
        ms.mulPose(Axis.XP.rotation(ang));
        ms.translate(0, -(y0 + 2 * r), 0);
    }

    /** Lleva el origen a la muñeca de ese brazo, en bloques. */
    public static void hastaLaMano(PoseStack ms, Miembro m, Vista v) {
        ms.scale(1 / 16f, 1 / 16f, 1 / 16f);
        debajo(ms, m, v.dobla(m));
        ms.translate(m.cx(), 8.9f, 0);
        ms.scale(16, 16, 16);
    }

    // ------------------------------------------------------------------ los vértices

    private static final Vector3f V = new Vector3f(), N = new Vector3f();

    /** Cuánto se ve de canto: los bordes del cuerpo cogen un filo de luz, como el metal pulido. */
    static float canto(PoseStack.Pose p, float x, float y, float z, float ax, float ay, float az) {
        Matrix4f m = p.pose();
        Matrix3f n = p.normal();
        // en una pantalla se mira siempre de frente; en el mundo, desde la cámara, que está en el origen
        if (pantalla)
            V.set(0, 0, 1);
        else
            m.transformPosition(x, y, z, V);
        n.transform(ax, ay, az, N);
        float l = V.length() * N.length();
        float q = l < 1e-5f ? 1 : Math.abs(V.dot(N)) / l;
        q = 1 - q;
        return q * q * q;
    }

    static void punto(VertexConsumer vc, PoseStack.Pose p, float x, float y, float z, float ax, float ay, float az, float u, float v, int color, int luz, int tinte) {
        vc.addVertex(p.pose(), x, y, z).setColor(color).setUv(u / 128, v / 256).setOverlay(tinte).setLight(luz).setNormal(p, ax, ay, az);
    }

    static int suma(int c, float k, int filo, float q) {
        int r = (int) Math.min(255, (c >> 16 & 255) * k + (filo >> 16 & 255) * q), g = (int) Math.min(255, (c >> 8 & 255) * k + (filo >> 8 & 255) * q), b = (int) Math.min(255, (c & 255) * k + (filo & 255) * q);
        return 0xFF000000 | r << 16 | g << 8 | b;
    }

    /** Hacia dónde queda el cielo en lo que se está dibujando: lo que brilla mira hacia ahí, para que no le salgan sombras. */
    private static final Vector3f CIELO = new Vector3f(0, 1, 0);

    /** Hay que llamarlo antes de los miembros, con el cuerpo de pie (o sin nada, para lo que va pegado a la cámara). */
    public static void cielo(PoseStack ms) {
        pantalla = false;
        if (ms == null)
            CIELO.set(0, 1, 0);
        else {
            mira(ms.last());
            ms.last().transformNormal(0, -1, 0, CIELO);
            raiz = ms.last().copy();
            raiz.pose().invert(DE_VUELTA);
        }
    }

    private static boolean pantalla = false;

    /** Mira si se está dibujando en una pantalla (o en una escena de ayuda), donde un bloque mide muchos puntos. */
    static void mira(PoseStack.Pose p) {
        Matrix4f m = p.pose();
        pantalla = m.m00() * m.m00() + m.m01() * m.m01() + m.m02() * m.m02() > 64;
    }

    /** El cuerpo entero, de pie y en bloques, y cómo volver a él desde donde esté cada miembro: el remolino al formarse da vueltas a todo él. */
    private static PoseStack.Pose raiz;
    private static final Matrix4f DE_VUELTA = new Matrix4f();

    static void plano(VertexConsumer vc, PoseStack.Pose p, float[] a, float u, float v, int color) {
        vc.addVertex(p.pose(), a[0], a[1], a[2]).setColor(color).setUv(u / 128, v / 256).setOverlay(LIMPIO).setLight(BRILLO).setNormal(CIELO.x, CIELO.y, CIELO.z);
    }

    /** Una cara plana de cuatro puntos, con su normal. */
    static void cara(VertexConsumer vc, PoseStack.Pose p, float[] a, float[] b, float[] c, float[] d, Tela t, float u0, float v0, float u1, float v1, int color, int luz, int tinte) {
        float ax = b[0] - a[0], ay = b[1] - a[1], az = b[2] - a[2], bx = d[0] - a[0], by = d[1] - a[1], bz = d[2] - a[2];
        if (ax * ax + ay * ay + az * az < 1e-6f) {
            ax = c[0] - d[0];
            ay = c[1] - d[1];
            az = c[2] - d[2];
        }
        if (bx * bx + by * by + bz * bz < 1e-6f) {
            bx = c[0] - b[0];
            by = c[1] - b[1];
            bz = c[2] - b[2];
        }
        float x = az * by - ay * bz, y = ax * bz - az * bx, z = ay * bx - ax * by, l = Mth.sqrt(x * x + y * y + z * z);
        if (l < 1e-6f)
            return;
        x /= l;
        y /= l;
        z /= l;
        boolean luce = luz == BRILLO && tinte == LIMPIO;
        float e = 0.3f, uu0 = t.x + e + (t.lado - 2 * e) * u0, uu1 = t.x + e + (t.lado - 2 * e) * u1, vv0 = t.y + e + (t.lado - 2 * e) * v0, vv1 = t.y + e + (t.lado - 2 * e) * v1;
        if (luce) {
            plano(vc, p, a, uu0, vv0, color);
            plano(vc, p, b, uu1, vv0, color);
            plano(vc, p, c, uu1, vv1, color);
            plano(vc, p, d, uu0, vv1, color);
            return;
        }
        color = suma(color, 1, 0xFFFFFF, 0.16f * canto(p, (a[0] + c[0]) / 2, (a[1] + c[1]) / 2, (a[2] + c[2]) / 2, x, y, z));
        punto(vc, p, a[0], a[1], a[2], x, y, z, uu0, vv0, color, luz, tinte);
        punto(vc, p, b[0], b[1], b[2], x, y, z, uu1, vv0, color, luz, tinte);
        punto(vc, p, c[0], c[1], c[2], x, y, z, uu1, vv1, color, luz, tinte);
        punto(vc, p, d[0], d[1], d[2], x, y, z, uu0, vv1, color, luz, tinte);
    }

    private static final float[][] A4 = new float[4][3], B4 = new float[4][3];

    /**
     * Un tramo de cuchilla, garra o cuerno: de un punto a otro, con la sección en rombo. El ancho va en la dirección que se dice (hacia x, y, z) y el grueso en la que queda.
     */
    static void tramo(VertexConsumer vc, PoseStack.Pose p, float ax, float ay, float az, float bx, float by, float bz, float hx, float hy, float hz, float w0, float g0, float w1, float g1, Tela t, int color, int luz, int tinte) {
        float dx = bx - ax, dy = by - ay, dz = bz - az, l = Mth.sqrt(dx * dx + dy * dy + dz * dz);
        if (l < 1e-4f)
            return;
        // el grueso va perpendicular al largo y al ancho
        float gx = dy * hz - dz * hy, gy = dz * hx - dx * hz, gz = dx * hy - dy * hx, gl = Mth.sqrt(gx * gx + gy * gy + gz * gz);
        if (gl < 1e-4f) {
            gx = dz;
            gy = dx;
            gz = dy;
            gl = l;
        }
        gx /= gl;
        gy /= gl;
        gz /= gl;
        float wx = (gy * dz - gz * dy) / l, wy = (gz * dx - gx * dz) / l, wz = (gx * dy - gy * dx) / l;
        for (int i = 0; i < 4; i++) {
            float s = i == 0 ? 1 : i == 2 ? -1 : 0, q = i == 1 ? 1 : i == 3 ? -1 : 0;
            A4[i][0] = ax + wx * s * w0 + gx * q * g0;
            A4[i][1] = ay + wy * s * w0 + gy * q * g0;
            A4[i][2] = az + wz * s * w0 + gz * q * g0;
            B4[i][0] = bx + wx * s * w1 + gx * q * g1;
            B4[i][1] = by + wy * s * w1 + gy * q * g1;
            B4[i][2] = bz + wz * s * w1 + gz * q * g1;
        }
        for (int i = 0; i < 4; i++) {
            int j = (i + 1) % 4;
            cara(vc, p, A4[j], A4[i], B4[i], B4[j], t, i % 2 == 0 ? 1 : 0, 0, i % 2 == 0 ? 0 : 1, 1, color, luz, tinte);
        }
    }

    /** Una caja con las esquinas comidas (un prisma de ocho lados) entre dos alturas, con tapas. Para manos, pies, rodilleras y martillos. */
    private static void bloque(VertexConsumer vc, PoseStack.Pose p, float x, float y0, float z, float w0, float d0, float x1, float y1, float z1, float w1, float d1, float c, Tela t, int color, int luz, int tinte) {
        for (int i = 0; i < 8; i++) {
            esquina(OCHO_A[i], i, x, y0, z, w0, d0, c);
            esquina(OCHO_B[i], i, x1, y1, z1, w1, d1, c);
        }
        for (int i = 0; i < 8; i++) {
            int j = (i + 1) % 8;
            boolean corta = i % 2 == 1;
            cara(vc, p, OCHO_A[i], OCHO_A[j], OCHO_B[j], OCHO_B[i], t, corta ? 0.3f : 0, 0, corta ? 0.45f : 1, 1, color, luz, tinte);
        }
        for (int k = 0; k < 2; k++) {
            float[][] o = k == 0 ? OCHO_A : OCHO_B;
            int[][] tres = k == 0 ? TAPA : FONDO;
            for (int i = 0; i < 3; i++)
                cara(vc, p, o[tres[i][0]], o[tres[i][1]], o[tres[i][2]], o[tres[i][3]], t, i == 1 ? 0 : 0.25f, i * 0.34f, i == 1 ? 1 : 0.75f, i * 0.34f + 0.3f, color, luz, tinte);
        }
    }

    /** Las caras de las tapas de un bloque, mirando hacia fuera. */
    private static final int[][] TAPA = { { 1, 0, 7, 2 }, { 2, 7, 6, 3 }, { 3, 6, 5, 4 } }, FONDO = { { 0, 1, 2, 7 }, { 7, 2, 3, 6 }, { 6, 3, 4, 5 } };
    private static final float[][] OCHO_A = new float[8][3], OCHO_B = new float[8][3];

    private static void esquina(float[] o, int i, float x, float y, float z, float w, float d, float c) {
        float a = 1 - c;
        o[0] = x + w * switch (i) {
            case 0, 5 -> -a;
            case 1, 4 -> a;
            case 2, 3 -> 1;
            default -> -1;
        };
        o[1] = y;
        o[2] = z + d * switch (i) {
            case 0, 1 -> -1;
            case 2, 7 -> -a;
            case 3, 6 -> a;
            default -> 1;
        };
    }

    // ------------------------------------------------------------------ los colores

    static int tono(Vista v, float k) {
        int t = v.piel == null ? Cuerpo.TONOS[v.tono] : Celulas.entre(Cuerpo.TONOS[v.tono], base(v.piel), 0.72f * v.muda);
        return Celulas.mezcla(t, k);
    }

    static int base(Materia m) {
        return switch (m) {
            case CARBON -> 0x34343E;
            case OBSIDIANA -> 0x4A2E84;
            case PIEDRA -> 0x8E8E96;
            case FUEGO -> 0x6A3018;
            case REDSTONE -> 0xC03024;
            case ORO -> 0xFFC038;
            case COBRE -> 0xF08A54;
            default -> m.color;
        };
    }

    static Tela tela(Materia m) {
        return m == null ? ESCAMAS : switch (m) {
            case PIEDRA, CARBON, OBSIDIANA, FUEGO -> ROCA;
            case CRISTAL, DIAMANTE -> CRISTAL;
            case SLIME, ENDER -> BABA;
            case ORGANICO -> CORTEZA;
            default -> ESCAMAS;
        };
    }

    /** El color de las venas: el suyo, y con algunas pieles el de la materia. */
    static int vena(Vista v) {
        if (v.piel == null)
            return v.color;
        return switch (v.piel) {
            case FUEGO -> 0xFF8A2A;
            case REDSTONE -> 0xFF4030;
            case CRISTAL, DIAMANTE, SLIME, ENDER -> Celulas.entre(v.piel.color, 0xFFFFFF, 0.3f);
            default -> v.color;
        };
    }

    // ------------------------------------------------------------------ el miembro entero

    /** Un miembro ya colocado, con el origen en su hombro, su cadera o el cuello, y en bloques. */
    public static void miembro(PoseStack ms, VertexConsumer vc, int luz, int tinte, Miembro m, Vista v) {
        ms.pushPose();
        ms.scale(1 / 16f, 1 / 16f, 1 / 16f);
        float dobla = v.dobla(m), entero = Mth.clamp((v.formado - 0.8f) * 5, 0, 1);
        PoseStack.Pose p = ms.last();
        if (v.formado < 1 || v.masa < 45 || v.dolor > 0.15f)
            dentro(vc, p, m, v, dobla);
        malla(vc, p, luz, tinte, m, v, dobla);
        if (entero > 0) {
            costura = Celulas.mezcla(vena(v), (0.55f + 0.25f * Mth.sin(v.tiempo * 0.08f - m.ordinal()) + 0.3f * v.pulso + 0.2f * v.titan) * entero);
            venas(vc, p, m, v, dobla, entero);
            nanites(vc, p, luz, tinte, m, v, dobla);
            switch (m) {
                case CABEZA -> cabeza(vc, p, luz, tinte, v, entero);
                case CUERPO -> cuerpo(vc, p, luz, tinte, v, entero);
                case BRAZO_D, BRAZO_I -> brazo(ms, vc, luz, tinte, m, v, entero, dobla);
                case PIERNA_D, PIERNA_I -> pierna(ms, vc, luz, tinte, m, v, entero, dobla);
            }
            if (v.titan > 0.02f)
                titan(vc, p, luz, tinte, m, v, v.titan * v.titan * (3 - 2 * v.titan) * entero, dobla);
            if (v.piel == Materia.CRISTAL || v.piel == Materia.DIAMANTE)
                cristales(vc, p, luz, tinte, m, v, entero * Mth.clamp(v.muda * 2 - 1, 0, 1), dobla);
        }
        ms.popPose();
    }

    /** Lo que lleva de camino una pieza: de 0 (en el suelo, dando vueltas) a 1 (en su sitio). */
    private static float llega(Miembro m, Vista v, float y, int n) {
        if (v.formado >= 1)
            return 1;
        float h = (m.alto - y) / 32, k = Mth.clamp(v.formado * 1.75f - h * 0.55f - Celulas.azar(n, 4) * 0.2f, 0, 1);
        return k * k * (3 - 2 * k);
    }

    /** Lo lejos que está del núcleo, en píxeles: la luz y los cambios salen de él. */
    private static float lejos(Miembro m, float y) {
        return switch (m) {
            case CUERPO -> Math.abs(y - 3.6f);
            case CABEZA -> 4 - y;
            case BRAZO_D, BRAZO_I -> 6 + Math.max(0, y);
            default -> 9 + Math.max(0, y);
        };
    }

    /** Cuánto le ha llegado el cambio de piel: por debajo de 0, nada; cerca de 0, está cambiando. */
    private static float mudado(Miembro m, Vista v, float y, int n) {
        return v.muda >= 1 ? 1 : v.muda * 1.5f - lejos(m, y) / 20 - 0.14f * Celulas.azar(n, 8);
    }

    /** Lo que se levanta la piel en cada punto: respira, late con el núcleo, traga por el brazo y se eriza con los golpes. */
    private static float bulto(Miembro m, Vista v, float u, float y) {
        float t = v.tiempo, b = 0.07f * Mth.sin(t * 0.09f + y * 0.7f + u * 1.57f);
        if (m == Miembro.CUERPO)
            b += 0.14f * Mth.sin(t * 0.07f) * Mth.clamp(1 - Math.abs(y - 3) / 5, 0, 1);
        if (v.pulso > 0) {
            float q = lejos(m, y) - 22 * (1 - v.pulso);
            b += 0.55f * v.pulso * (float) Math.exp(-q * q / 9);
        }
        if (m == Miembro.BRAZO_D) {
            if (v.come > 0)
                b += 0.5f * v.come * Math.max(0, Mth.sin(t * 0.75f + y * 1.1f));
            if (v.tira > 0)
                b += 0.35f * v.tira * Math.max(0, Mth.sin(t * 0.9f - y * 1.1f));
        }
        if (v.piel == Materia.SLIME && v.muda >= 1)
            b += 0.28f * Mth.sin(t * 0.22f + y * 0.8f + u * 0.9f);
        return b;
    }

    private static final int FILAS = 24, COLS = 13;
    private static final float[][][] MX = new float[FILAS][COLS][7];

    private static float gordo(Vista v) {
        return 0.9f + 0.1f * Mth.clamp(v.masa / 90, 0, 1);
    }

    /** La piel: una malla que sigue los cortes, con escamas. */
    private static void malla(VertexConsumer vc, PoseStack.Pose p, int luz, int tinte, Miembro m, Vista v, float dobla) {
        float[][] r = CORTES.get(m);
        float[] us = m == Miembro.CABEZA || m == Miembro.CUERPO ? ANCHAS : FINAS;
        float y0 = r[0][0], y1 = r[r.length - 1][0], g = gordo(v), t = v.tiempo;
        int filas = Math.min(FILAS - 1, Math.round((y1 - y0) / 0.95f));
        for (int j = 0; j <= filas; j++) {
            float y = Mth.lerp((float) j / filas, y0, y1);
            for (int i = 0; i < us.length; i++) {
                float b = bulto(m, v, us[i], y);
                if (v.dolor > 0)
                    b += v.dolor * v.dolor * 0.3f * Celulas.azar((i % (us.length - 1)) * 31 + j * 7, 1);
                piel(m, us[i], y, b, g);
                doblar(m, dobla);
                float[] o = MX[j][i];
                o[0] = px;
                o[1] = py;
                o[2] = pz;
                o[3] = nx;
                o[4] = ny;
                o[5] = nz;
                o[6] = canto(p, px, py, pz, nx, ny, nz);
            }
        }
        float hay = 0.5f + v.masa / 80;
        for (int j = 0; j < filas; j++)
            for (int i = 0; i < us.length - 1; i++) {
                int n = m.ordinal() * 400 + j * 16 + i;
                float azar = Celulas.azar(n, 1), y = Mth.lerp((j + 0.5f) / filas, y0, y1), k = llega(m, v, y, n);
                if (Celulas.azar(n, 3) > hay)
                    continue;
                float[] a = MX[j][i], b = MX[j][i + 1], c = MX[j + 1][i + 1], d = MX[j + 1][i];
                float mud = mudado(m, v, y, n);
                Materia cubre = mud > 0 ? v.piel : v.pielAntes;
                boolean cambia = Math.abs(mud) < 0.09f && v.muda < 1;
                if (k < 1 || v.dolor > 0.1f && azar > 1.05f - v.dolor * 0.5f) {
                    suelta(vc, p, luz, m, v, a, c, n, k, cubre);
                    if (k < 1)
                        continue;
                }
                float ancho = Mth.sqrt((b[0] - a[0]) * (b[0] - a[0]) + (b[1] - a[1]) * (b[1] - a[1]) + (b[2] - a[2]) * (b[2] - a[2])), alto = Mth.sqrt((d[0] - a[0]) * (d[0] - a[0]) + (d[1] - a[1]) * (d[1] - a[1]) + (d[2] - a[2]) * (d[2] - a[2]));
                Tela tela = cambia ? ESCAMAS : tela(cubre);
                // las escamas van seguidas; las demás telas, cada trozo de un sitio distinto
                float tu = Math.min(tela.lado, ancho * FINO), tv = Math.min(tela.lado, alto * FINO), ou, ov;
                if (tela == ESCAMAS) {
                    // dan la vuelta entera al miembro y casan unas con otras: el dibujo se repite cada 8 puntos
                    ou = vuelta(m, us[i]);
                    tu = vuelta(m, us[i + 1]) - ou;
                    ou %= 64;
                    if (ou + tu > 64)
                        ou -= 32;
                    ov = Math.min(j * (y1 - y0) / filas * FINO, tela.lado - tv);
                } else {
                    ou = (int) ((tela.lado - tu) * Celulas.azar(n, 2));
                    ov = (int) ((tela.lado - tv) * Celulas.azar(n, 5));
                }
                float u0 = tela.x + ou + 0.02f, v0 = tela.y + ov + 0.02f, u1 = u0 + tu - 0.04f, v1 = v0 + tv - 0.04f;
                int l = luz, color;
                float filo = 0.3f;
                if (cambia) {
                    color = Celulas.entre(v.piel == null ? v.color : v.piel.color, 0xFFFFFF, 0.55f);
                    l = BRILLO;
                    filo = 0;
                } else if (cubre != null) {
                    color = Celulas.mezcla(base(cubre), 0.72f + 0.2f * azar);
                    filo = tela == CRISTAL || tela == BABA ? 0.6f : 0.35f;
                } else {
                    // un brillo que recorre la piel, como si las nanites se fueran recolocando
                    float ola = 0.5f + 0.5f * Mth.sin(t * 0.06f - lejos(m, y) * 0.35f + azar * 2.2f);
                    color = Celulas.mezcla(Cuerpo.TONOS[v.tono], 0.5f + 0.1f * azar + 0.07f * ola);
                }
                int canto = cubre == null ? Celulas.entre(0xC8D8E8, v.color, 0.35f) : Celulas.entre(0xFFFFFF, cubre.color, 0.5f);
                punto(vc, p, a[0], a[1], a[2], a[3], a[4], a[5], u0, v0, suma(color, 1, canto, filo * a[6]), l, tinte);
                punto(vc, p, b[0], b[1], b[2], b[3], b[4], b[5], u1, v0, suma(color, 1, canto, filo * b[6]), l, tinte);
                punto(vc, p, c[0], c[1], c[2], c[3], c[4], c[5], u1, v1, suma(color, 1, canto, filo * c[6]), l, tinte);
                punto(vc, p, d[0], d[1], d[2], d[3], d[4], d[5], u0, v1, suma(color, 1, canto, filo * d[6]), l, tinte);
            }
    }

    /** Por qué punto de las escamas va la textura en esa vuelta: las caras son más anchas que las esquinas. */
    private static float vuelta(Miembro m, float u) {
        int i = (int) (u / 2);
        float q = u - i * 2, hecho = i * 0.25f + (q < 1 ? q * 0.156f : 0.156f + (q - 1) * 0.094f);
        return hecho * (m == Miembro.CABEZA || m == Miembro.CUERPO ? 96 : m.brazo() ? 40 : 48);
    }

    /** Una nanite fuera de su sitio: viniendo del suelo mientras se forma, o saltando por un golpe. */
    private static void suelta(VertexConsumer vc, PoseStack.Pose p, int luz, Miembro m, Vista v, float[] a, float[] c, int n, float k, Materia cubre) {
        float t = v.tiempo, x = (a[0] + c[0]) / 2, y = (a[1] + c[1]) / 2, z = (a[2] + c[2]) / 2, r = Celulas.azar(n, 1), lado = 0.75f, gira = r * 6, cabecea = r * 4;
        boolean luce = Celulas.azar(n, 7) > 0.85f;
        int color = luce ? v.color : cubre != null ? base(cubre) : tono(v, 0.9f);
        if (k < 1 && raiz != null) {
            p.pose().transformPosition(x, y, z, V);
            DE_VUELTA.transformPosition(V);
            float f = 1 - k, radio = Mth.sqrt(V.x * V.x + V.z * V.z) * (1 - f) + f * (0.55f + 0.85f * Celulas.azar(n, 2)) * (0.5f + 0.5f * f), an = (float) Mth.atan2(V.z, V.x) + f * f * (5 + 4 * r) + 0.05f * t * f, baja = f * f * (3 - 2 * f);
            float alto = Mth.lerp(baja, V.y, 1.47f) - 0.3f * Mth.sin(f * Mth.PI) * Celulas.azar(n, 6);
            Celulas.nanite(vc, raiz, Mth.cos(an) * radio, alto, Mth.sin(an) * radio, (0.4f + 0.45f * k) / 16, -an + Mth.PI * f, 0.4f * (r - 0.5f) + 0.5f * Mth.sin(f * Mth.PI), luce, color, luz);
            return;
        }
        if (k < 1) {
            lado = 0.8f * k;
        } else {
            float s = v.dolor * v.dolor * (2.5f + 4 * Celulas.azar(n, 2));
            x += a[3] * s;
            y += a[4] * s - v.dolor * 1.5f;
            z += a[5] * s;
            gira += v.dolor * 5;
            lado = 0.55f;
        }
        Celulas.nanite(vc, p, x, y, z, lado, gira, cabecea, luce, color, luz);
    }

    /** La luz de dentro, que se ve por los huecos cuando le falta masa. */
    private static void dentro(VertexConsumer vc, PoseStack.Pose p, Miembro m, Vista v, float dobla) {
        float[][] r = CORTES.get(m);
        float y0 = r[0][0] + 0.7f, y1 = r[r.length - 1][0] - 0.5f;
        int filas = 7;
        for (int j = 0; j <= filas; j++) {
            float y = Mth.lerp((float) j / filas, y0, y1);
            for (int i = 0; i <= 8; i++) {
                piel(m, i, y, 0, 0.74f);
                doblar(m, dobla);
                float[] o = MX[j][i];
                o[0] = px;
                o[1] = py;
                o[2] = pz;
            }
        }
        for (int j = 0; j < filas; j++) {
            float y = Mth.lerp((j + 0.5f) / filas, y0, y1);
            if (llega(m, v, y, 1) < 0.9f)
                continue;
            float late = 0.5f + 0.5f * Mth.sin(v.tiempo * 0.11f - lejos(m, y) * 0.28f);
            int color = Celulas.mezcla(Celulas.entre(v.color, 0xFFFFFF, 0.15f), 0.6f + 0.4f * late * late + 0.3f * v.pulso + 0.3f * v.dolor);
            for (int i = 0; i < 8; i++)
                cara(vc, p, MX[j][i], MX[j][i + 1], MX[j + 1][i + 1], MX[j + 1][i], PIEL, 0, 0, 1, 1, color, BRILLO, LIMPIO);
        }
    }

    // ------------------------------------------------------------------ las chapas

    /** El color de la luz que asoma por debajo de las chapas grandes (0 si no asoma). */
    private static int costura = 0;
    private static final float[][][] CH = new float[6][9][3];
    private static final float[] US = new float[9];

    /**
     * Una chapa que se ciñe a la piel, en un trozo de la vuelta (de u0 a u1) y de la altura (de y0 a y1). Con los picos, los bordes de arriba y de abajo se
     * hacen en punta: positivo, hacia fuera por el medio.
     */
    private static void chapa(VertexConsumer vc, PoseStack.Pose p, int luz, int tinte, Miembro m, float u0, float u1, float y0, float y1, float picoA, float picoB, float gordo, Tela t, int color, float dobla, float g) {
        // los puntos de la vuelta, pasando por las esquinas del corte para no atravesarlo
        int n = 0;
        US[n++] = u0;
        for (float u = Mth.floor(u0) + 1; u < u1 - 0.05f && n < 7; u++)
            if (u > u0 + 0.05f)
                US[n++] = u;
        if (n == 1)
            US[n++] = (u0 + u1) / 2;
        US[n++] = u1;
        int filas = y1 - y0 > 3.5f ? 3 : 2;
        // filas de dentro, más la de los bordes, que se mete en la piel
        for (int j = 0; j <= filas + 2; j++)
            for (int i = 0; i < n; i++) {
                float q = (US[i] - u0) / (u1 - u0), c = 1 - Math.abs(2 * q - 1), ya = y0 - picoA * c, yb = y1 + picoB * c;
                boolean borde = j == 0 || j == filas + 2;
                float k = Mth.clamp((j - 1f) / filas, 0, 1), y = Mth.lerp(k, ya, yb) + (j == 0 ? -0.22f : borde ? 0.22f : 0);
                piel(m, US[i], y, borde ? -0.12f : gordo * (0.82f + 0.18f * Mth.sin(Mth.PI * q)), g);
                doblar(m, dobla);
                CH[j][i][0] = px;
                CH[j][i][1] = py;
                CH[j][i][2] = pz;
            }
        for (int j = 0; j < filas + 2; j++) {
            float v0 = Mth.clamp((j - 1f) / filas, 0, 1), v1 = Mth.clamp((float) j / filas, 0, 1);
            boolean borde = j == 0 || j == filas + 1;
            for (int i = 0; i < n - 1; i++) {
                float a = (US[i] - u0) / (u1 - u0), b = (US[i + 1] - u0) / (u1 - u0);
                if (t == CHAPA_A && j == filas + 1 && costura != 0) {
                    cara(vc, p, CH[j][i], CH[j][i + 1], CH[j + 1][i + 1], CH[j + 1][i], VENA, 0.3f, 0.3f, 0.7f, 0.7f, costura, BRILLO, LIMPIO);
                    continue;
                }
                cara(vc, p, CH[j][i], CH[j][i + 1], CH[j + 1][i + 1], CH[j + 1][i], t, a, borde ? j == 0 ? 0 : 0.94f : v0, b, borde ? j == 0 ? 0.06f : 1 : v1, borde ? Celulas.mezcla(color, j == 0 ? 1 : 0.6f) : color, luz, tinte);
            }
        }
        // los cantos de los lados
        for (int s = 0; s < 2; s++) {
            int i = s == 0 ? 0 : n - 1;
            float u = s == 0 ? u0 - 0.1f : u1 + 0.1f;
            for (int j = 1; j <= filas + 1; j++) {
                float k = (j - 1f) / filas, y = Mth.lerp(k, y0, y1);
                piel(m, u, y, -0.12f, g);
                doblar(m, dobla);
                A4[j % 2][0] = px;
                A4[j % 2][1] = py;
                A4[j % 2][2] = pz;
                if (j > 1 && s == 0)
                    cara(vc, p, A4[(j + 1) % 2], CH[j - 1][i], CH[j][i], A4[j % 2], t, 0, (j - 2f) / filas, 0.06f, k, Celulas.mezcla(color, 0.8f), luz, tinte);
                else if (j > 1)
                    cara(vc, p, CH[j - 1][i], A4[(j + 1) % 2], A4[j % 2], CH[j][i], t, 0.94f, (j - 2f) / filas, 1, k, Celulas.mezcla(color, 0.8f), luz, tinte);
            }
        }
    }

    /** La misma vuelta, en el otro lado del cuerpo. */
    private static void chapaDe(VertexConsumer vc, PoseStack.Pose p, int luz, int tinte, Miembro m, int lado, float u0, float u1, float y0, float y1, float picoA, float picoB, float gordo, Tela t, int color, float dobla, float g) {
        if (lado >= 0)
            chapa(vc, p, luz, tinte, m, u0, u1, y0, y1, picoA, picoB, gordo, t, color, dobla, g);
        else
            chapa(vc, p, luz, tinte, m, 1 - u1, 1 - u0, y0, y1, picoA, picoB, gordo, t, color, dobla, g);
    }

    private static int chapaColor(Vista v, int n) {
        float k = 0.66f + 0.13f * Celulas.azar(n, 5);
        return tono(v, v.piel == null ? k : k + 0.22f);
    }

    // ------------------------------------------------------------------ las venas

    /** Una vena de luz sobre la piel, por los puntos que se dan (vuelta y altura). La luz sale del núcleo y va hacia la punta. */
    private static void vena(VertexConsumer vc, PoseStack.Pose p, Miembro m, Vista v, float dobla, float k, float ancho, boolean espejo, float... ruta) {
        float g = gordo(v), t = v.tiempo;
        int color = vena(v);
        for (int i = 0; i + 3 < ruta.length; i += 2) {
            float ua = ruta[i], ya = ruta[i + 1], ub = ruta[i + 2], yb = ruta[i + 3];
            if (espejo) {
                ua = 1 - ua;
                ub = 1 - ub;
            }
            int trozos = Math.max(1, Math.round(Math.max(Math.abs(yb - ya) / 1.1f, Math.abs(ub - ua))));
            // el ancho va cruzado al camino: si sube, hacia los lados; si da la vuelta, hacia arriba
            boolean sube = Math.abs(yb - ya) > Math.abs(ub - ua) * 1.2f;
            for (int j = 0; j < trozos; j++) {
                float q0 = (float) j / trozos, q1 = (j + 1f) / trozos;
                for (int e = 0; e < 4; e++) {
                    float q = e < 2 ? q0 : q1, s = (e == 0 || e == 3 ? -1 : 1) * ancho / 2, u = Mth.lerp(q, ua, ub), y = Mth.lerp(q, ya, yb);
                    corte(m, y);
                    float vuelta = (corteW + corteD) * 0.62f;
                    piel(m, sube ? u + s / vuelta : u, sube ? y : y + s, bulto(m, v, u, y) + 0.07f, g);
                    doblar(m, dobla);
                    B4[e][0] = px;
                    B4[e][1] = py;
                    B4[e][2] = pz;
                }
                float y = Mth.lerp((q0 + q1) / 2, ya, yb), d = lejos(m, y), f = Mth.frac(t * 0.022f - d / 34), pasa = f * f * f, l = (0.42f + 0.58f * pasa + 0.3f * v.pulso + (v.furia ? 0.2f : 0)) * k;
                cara(vc, p, B4[0], B4[1], B4[2], B4[3], VENA, 0.1f, 0.4f, 0.9f, 0.6f, Celulas.entre(Celulas.mezcla(color, l), 0xFFFFFF, 0.35f * pasa * k), BRILLO, LIMPIO);
            }
        }
    }

    private static void venas(VertexConsumer vc, PoseStack.Pose p, Miembro m, Vista v, float dobla, float k) {
        for (int s = 0; s < 2; s++) {
            boolean e = s == 1;
            switch (m) {
                case CUERPO -> {
                    // del núcleo a los hombros, por los costados hasta la cadera y por la espalda
                    vena(vc, p, m, v, 0, k, 0.3f, e, 0.72f, 3.1f, 1.5f, 1.3f);
                    vena(vc, p, m, v, 0, k, 0.3f, e, 0.7f, 4.7f, 1.4f, 6.2f, 1.5f, 8.6f, 1.25f, 10.9f);
                    vena(vc, p, m, v, 0, k, 0.26f, e, 4.3f, 1, 3.5f, 3.2f, 3.6f, 6);
                }
                case CABEZA -> {
                    vena(vc, p, m, v, 0, k, 0.24f, e, 1.9f, -4.4f, 2.6f, -4.9f, 3.5f, -6.3f);
                    vena(vc, p, m, v, 0, k, 0.2f, e, 1.1f, -2.6f, 1.5f, -1.1f);
                }
                case BRAZO_D, BRAZO_I -> {
                    if (m.lado < 0 != e)
                        continue;
                    vena(vc, p, m, v, dobla, k, 0.3f, e, 1.5f, 1.3f, 1.5f, 3.4f, 1.9f, 5, 1.6f, 7.4f, 1.5f, 9);
                    vena(vc, p, m, v, dobla, k, 0.24f, e, 4.4f, 1.6f, 4.5f, 5.2f, 4.1f, 8.4f);
                }
                default -> {
                    if (m.lado < 0 != e)
                        continue;
                    vena(vc, p, m, v, dobla, k, 0.32f, e, 2.5f, 0.2f, 2.2f, 2.6f, 1.6f, 4.9f);
                    vena(vc, p, m, v, dobla, k, 0.28f, e, 2.6f, 6.4f, 2.8f, 8.2f, 2.5f, 10.4f);
                }
            }
        }
    }

    // ------------------------------------------------------------------ las nanites que corren

    private static void nanites(VertexConsumer vc, PoseStack.Pose p, int luz, int tinte, Miembro m, Vista v, float dobla) {
        float[][] r = CORTES.get(m);
        float y0 = r[0][0] + 0.8f, y1 = r[r.length - 1][0] - 0.4f, t = v.tiempo, g = gordo(v);
        int corren = Math.round((m == Miembro.CUERPO ? 20 : 11) * Mth.clamp(0.5f + v.masa / 160, 0.5f, 1.5f));
        float prisa = m == Miembro.BRAZO_D ? 1 + 2.5f * v.come + v.tira : 1;
        for (int i = 0; i < corren; i++) {
            int n = 3000 + m.ordinal() * 100 + i;
            float a = Celulas.azar(n, 1), q = Mth.frac(t * (0.004f + 0.007f * a) * prisa + Celulas.azar(n, 2));
            boolean baja = a < 0.5f && v.come < 0.2f;
            float y = Mth.lerp(baja ? q : 1 - q, y0, y1), u = Celulas.azar(n, 3) * 8 + 0.9f * Mth.sin(t * 0.021f * (0.5f + a) + y * 0.5f + i);
            // la ranura de los ojos y el núcleo se dejan libres
            if (m == Miembro.CABEZA && (Mth.frac(u / 8) * 8 < 1.6f || Mth.frac(u / 8) * 8 > 7.4f) && y > -6.2f && y < -3)
                continue;
            piel(m, u, y, bulto(m, v, u, y) + 0.12f, g);
            float s = Mth.clamp(Math.min(q, 1 - q) * 10, 0, 1) * (0.3f + 0.22f * Celulas.azar(n, 5)), giro = (float) Mth.atan2(nx, nz);
            doblar(m, dobla);
            boolean luce = Celulas.azar(n, 6) > 0.7f;
            Celulas.nanite(vc, p, px, py, pz, s, giro, (baja ? 1 : -1) * 1.35f + 0.25f * Mth.sin(t * 0.9f + i), luce, luce ? v.color : v.piel != null ? base(v.piel) : tono(v, 1), luz);
        }
        // las que se sueltan por detrás y vuelven: más cuanto más deprisa va
        int sueltas = m == Miembro.CUERPO ? 9 : m == Miembro.CABEZA ? 7 : 6;
        for (int i = 0; i < sueltas; i++) {
            int n = 5000 + m.ordinal() * 100 + i;
            float a = Celulas.azar(n, 1), q = Mth.frac(t * (0.011f + 0.01f * a) + Celulas.azar(n, 2)), y = Mth.lerp(Celulas.azar(n, 3), y0, y1), u = 3.2f + 2.6f * Celulas.azar(n, 4), ida = Mth.sin(q * Mth.PI);
            piel(m, u, y, 0.1f + ida * (0.9f + 1.3f * a + 1.2f * v.titan), g);
            doblar(m, dobla);
            float s = (0.32f + 0.25f * Celulas.azar(n, 5)) * Mth.clamp(ida * 3, 0, 1);
            boolean luce = a > 0.62f;
            Celulas.nanite(vc, p, px + 0.35f * Mth.sin(t * 0.13f + i * 2), py - ida * 0.8f, pz + ida * ida * 3.2f * v.prisa, s, t * 0.15f + i, t * 0.11f + i * 2, luce, luce ? v.color : v.piel != null ? base(v.piel) : tono(v, 0.95f), luz);
        }
    }

    // ------------------------------------------------------------------ la cabeza

    private static void cabeza(VertexConsumer vc, PoseStack.Pose p, int luz, int tinte, Vista v, float k) {
        float t = v.tiempo, g = gordo(v);
        Miembro m = Miembro.CABEZA;
        for (int s = -1; s <= 1; s += 2) {
            // las cejas, la mandíbula y los lados del cráneo
            chapaDe(vc, p, luz, tinte, m, s, 0.52f, 2.05f, -6.15f, -4.95f, 0.1f, 0.05f, 0.42f * k, CHAPA_A, chapaColor(v, 20 + s), 0, g);
            chapaDe(vc, p, luz, tinte, m, s, 1.15f, 3.1f, -3.2f, -1.4f, 0.1f, 0.3f, 0.34f * k, CHAPA_B, chapaColor(v, 23 + s), 0, g);
            chapaDe(vc, p, luz, tinte, m, s, 2.2f, 3.9f, -6.4f, -3.9f, 0.35f, 0.2f, 0.3f * k, CHAPA_C, chapaColor(v, 26 + s), 0, g);
            ojo(vc, p, v, s, k);
        }
        // la frente, que baja en pico entre los ojos
        chapa(vc, p, luz, tinte, m, 0.18f, 0.82f, -7.2f, -4.75f, 0.2f, 0.85f, 0.5f * k, CHAPA_A, chapaColor(v, 29), 0, g);
        // la barbilla
        chapa(vc, p, luz, tinte, m, 0.02f, 0.98f, -2.1f, -0.4f, 0.35f, 0.2f, 0.28f * k, CHAPA_B, chapaColor(v, 30), 0, g);
        // la cresta: cinco cuchillas echadas hacia atrás, que se mecen
        for (int i = -2; i <= 2; i++) {
            float a = Math.abs(i), largo = (5.2f - 0.9f * a + 0.25f * v.denso) * k * (1 + 0.35f * v.titan), mece = 0.25f * Mth.sin(t * 0.07f + i) + 0.5f * v.prisa, abre = i * (0.9f + 0.1f * Mth.sin(t * 0.05f));
            float x0 = i * 1.25f, y0 = -7.1f + 0.5f * a, z0 = -0.6f + 0.9f * a, x1 = x0 + abre * 0.45f, y1 = y0 - largo * 0.36f + mece * 0.3f, z1 = z0 + largo * 0.55f, x2 = x1 + abre * 0.55f, y2 = y1 - largo * 0.1f + mece, z2 = z1 + largo * 0.6f;
            int c = chapaColor(v, 40 + i);
            tramo(vc, p, x0, y0, z0, x1, y1, z1, 0, 1, 0.3f, 1.15f, 0.42f, 0.8f, 0.34f, FILO, c, luz, tinte);
            tramo(vc, p, x1, y1, z1, x2, y2, z2, 0, 1, 0.3f, 0.8f, 0.34f, 0.08f, 0.06f, FILO, c, luz, tinte);
            // el filo encendido
            float f = 0.55f + 0.45f * Mth.sin(t * 0.1f - a);
            tramo(vc, p, x0, y0 - 1, z0 + 0.5f, x1, y1 - 0.8f, z1 + 0.15f, 0, 1, 0.3f, 0.13f, 0.13f, 0.12f, 0.12f, VENA, Celulas.mezcla(vena(v), 0.6f + 0.4f * f), BRILLO, LIMPIO);
            tramo(vc, p, x1, y1 - 0.8f, z1 + 0.15f, x2, y2, z2, 0, 1, 0.3f, 0.12f, 0.12f, 0.03f, 0.03f, VENA, Celulas.mezcla(vena(v), 0.6f + 0.4f * f), BRILLO, LIMPIO);
        }
        if (v.titan > 0.02f) {
            // los cuernos del titán, curvados hacia delante
            float e = v.titan * v.titan * (3 - 2 * v.titan);
            for (int s = -1; s <= 1; s += 2) {
                int c = chapaColor(v, 50 + s);
                float x0 = s * 2.6f, x1 = s * (2.6f + 2.1f * e), x2 = s * (2.6f + 2.5f * e), y0 = -6.1f, y1 = y0 - 1.9f * e, y2 = y1 - 2.6f * e, z0 = 0.9f, z1 = 0.9f + 0.6f * e, z2 = z1 - 2.6f * e;
                tramo(vc, p, x0, y0, z0, x1, y1, z1, 0, 0, 1, 1.25f * e, 1.1f * e, 0.95f * e, 0.85f * e, FILO, c, luz, tinte);
                tramo(vc, p, x1, y1, z1, x2, y2, z2, 0, 0, 1, 0.95f * e, 0.85f * e, 0.1f, 0.1f, FILO, c, luz, tinte);
            }
        }
    }

    /** Un ojo rasgado, con otro más pequeño encima. Parpadean, y se afilan cuando ataca. */
    private static void ojo(VertexConsumer vc, PoseStack.Pose p, Vista v, int s, float k) {
        float t = v.tiempo, cierra = Mth.sin(t * 0.021f) > 0.985f || Mth.sin(t * 0.033f + 2) > 0.994f ? 0.12f : 1, abre = (v.furia ? 0.7f : 1) * cierra * k, sube = v.furia ? 0.35f : 0;
        int claro = Celulas.entre(v.color, 0xFFFFFF, 0.5f), suave = Celulas.mezcla(v.color, 0.55f);
        // de la nariz a la sien: x, lo alto del borde de arriba y del de abajo
        float[][] f = { { 0.55f, -3.85f, -3.55f }, { 1.35f, -4.5f - sube, -3.5f }, { 2.2f, -4.85f - sube, -3.9f }, { 2.95f, -5 - sube, -4.7f - sube } };
        for (int capa = 0; capa < 2; capa++) {
            float sale = capa == 0 ? -0.02f : 0.1f, mas = capa == 0 ? 0.28f : 0;
            for (int i = 0; i < 3; i++) {
                for (int e = 0; e < 4; e++) {
                    float[] q = f[e == 0 || e == 3 ? i : i + 1];
                    float medio = (q[1] + q[2]) / 2, alto = (q[2] - q[1]) / 2 * abre + mas * k, y = e < 2 ? medio - alto : medio + alto, x = q[0] + (capa == 0 ? i == 0 && (e == 0 || e == 3) ? -0.3f : i == 2 && (e == 1 || e == 2) ? 0.25f : 0 : 0);
                    frente(x, y, sale);
                    pone(B4[e], s * px, py, pz);
                }
                cara(vc, p, B4[0], B4[1], B4[2], B4[3], OJO, i / 3f, 0, (i + 1) / 3f, 1, capa == 0 ? Celulas.mezcla(suave, 0.5f) : claro, BRILLO, LIMPIO);
            }
        }
    }

    /** El punto de la cara que queda en esa x, por delante. */
    private static void frente(float x, float y, float sale) {
        corte(Miembro.CABEZA, y);
        float w = corteW, llano = w * (1 - CHAFLAN), u = x <= llano ? 0.5f + 0.5f * x / llano : 1 + Math.min(1, (x - llano) / (w - llano));
        piel(Miembro.CABEZA, u, y, sale, 1);
    }

    // ------------------------------------------------------------------ el tronco

    private static void cuerpo(VertexConsumer vc, PoseStack.Pose p, int luz, int tinte, Vista v, float k) {
        float t = v.tiempo, g = gordo(v), e = v.titan * v.titan * (3 - 2 * v.titan);
        Miembro m = Miembro.CUERPO;
        // el núcleo: una lente hundida en el pecho, con su anillo que gira
        float late = 1 + 0.07f * Mth.sin(t * 0.22f) + 0.25f * v.pulso, r = (1.15f + 0.45f * e) * k;
        corte(m, 3.6f);
        float z = corteZ - corteD * g - 0.18f - 0.1f * k;
        int claro = Celulas.entre(v.color, 0xFFFFFF, 0.55f);
        for (int i = 0; i < 6; i++) {
            float a = i * Mth.TWO_PI / 6, b = a + Mth.TWO_PI / 6;
            pone(B4[0], Mth.sin(a) * r * late, 3.6f - Mth.cos(a) * r * late, z - 0.28f);
            pone(B4[1], Mth.sin(b) * r * late, 3.6f - Mth.cos(b) * r * late, z - 0.28f);
            pone(B4[2], 0, 3.6f, z - 0.5f);
            pone(B4[3], 0, 3.6f, z - 0.5f);
            cara(vc, p, B4[0], B4[1], B4[2], B4[3], OJO, 0, 0, 1, 0.5f, claro, BRILLO, LIMPIO);
            // el marco
            float f = r + 0.12f, h = r + 0.85f * k;
            pone(A4[0], Mth.sin(a) * h, 3.6f - Mth.cos(a) * h, z + 0.15f);
            pone(A4[1], Mth.sin(b) * h, 3.6f - Mth.cos(b) * h, z + 0.15f);
            pone(A4[2], Mth.sin(b) * f, 3.6f - Mth.cos(b) * f, z - 0.5f);
            pone(A4[3], Mth.sin(a) * f, 3.6f - Mth.cos(a) * f, z - 0.5f);
            cara(vc, p, A4[0], A4[1], A4[2], A4[3], FILO, 0, 0, 1, 1, chapaColor(v, 60 + i), luz, tinte);
        }
        for (int i = 0; i < 6; i++) {
            float a = i * Mth.TWO_PI / 6 + t * 0.045f;
            Celulas.nanite(vc, p, Mth.sin(a) * (r + 0.5f), 3.6f - Mth.cos(a) * (r + 0.5f), z - 0.62f, 0.34f * k, 0, a, i % 2 == 0, i % 2 == 0 ? v.color : tono(v, 1), luz);
        }
        for (int s = -1; s <= 1; s += 2) {
            // el cuello, los pectorales, las costillas, los abdominales y la cadera
            chapaDe(vc, p, luz, tinte, m, s, 0.58f, 2, 0.75f, 2.25f, 0.15f, 0.1f, 0.5f * k, CHAPA_A, chapaColor(v, 70 + s), 0, g);
            chapaDe(vc, p, luz, tinte, m, s, 0.92f, 2.45f, 2.55f, 5.1f, 0, 0.35f, 0.55f * k, CHAPA_B, chapaColor(v, 72 + s), 0, g);
            for (int i = 0; i < 3; i++)
                chapaDe(vc, p, luz, tinte, m, s, 0.54f, 1.02f, 5.55f + i * 1.45f, 6.75f + i * 1.45f, 0, 0.08f, 0.3f * k, CHAPA_C, chapaColor(v, 74 + i * 2 + s), 0, g);
            chapaDe(vc, p, luz, tinte, m, s, 1.75f, 3.3f, 6, 7.4f, -0.1f, 0.2f, 0.26f * k, CHAPA_B, chapaColor(v, 82 + s), 0, g);
            chapaDe(vc, p, luz, tinte, m, s, 1.5f, 3.6f, 9.7f, 11.6f, 0.15f, 0.25f, 0.4f * k, CHAPA_A, chapaColor(v, 84 + s), 0, g);
            // los omóplatos
            chapaDe(vc, p, luz, tinte, m, s, 2.95f, 4.3f, 1, 4.9f, 0.1f, 0.6f, 0.45f * k, CHAPA_A, chapaColor(v, 86 + s), 0, g);
        }
        chapa(vc, p, luz, tinte, m, 0.1f, 0.9f, 10.1f, 11.7f, -0.3f, 0.9f, 0.5f * k, CHAPA_C, chapaColor(v, 90), 0, g);
        // la columna: una fila de vértebras con luz entre ellas
        int cuantas = v.peto ? 0 : 6;
        for (int i = 0; i < cuantas; i++) {
            float y = 0.9f + i * 1.85f, mece = 0.12f * Mth.sin(t * 0.08f - i * 0.7f), h = (1 + 0.35f * v.denso / 5f + 1.9f * e * Mth.sin((i + 1) * Mth.PI / (cuantas + 1))) * k;
            corte(m, y);
            float zz = corteZ + corteD * g;
            tramo(vc, p, 0, y - 0.3f, zz - 0.3f, 0, y + 0.5f + 0.5f * e, zz + h + mece, 1, 0, 0, 0.75f - 0.05f * i, 0.72f, 0.14f, 0.1f, FILO, chapaColor(v, 92 + i), luz, tinte);
            if (i < cuantas - 1) {
                float f = Mth.frac(t * 0.022f - i * 0.16f);
                pone(B4[0], -0.28f, y + 0.75f, zz + 0.16f);
                pone(B4[1], 0.28f, y + 0.75f, zz + 0.16f);
                pone(B4[2], 0.28f, y + 1.3f, zz + 0.16f);
                pone(B4[3], -0.28f, y + 1.3f, zz + 0.16f);
                cara(vc, p, B4[0], B4[1], B4[2], B4[3], LUZ, 0.1f, 0.1f, 0.9f, 0.9f, Celulas.mezcla(vena(v), (0.5f + 0.5f * f * f) * k), BRILLO, LIMPIO);
            }
        }
    }

    static void pone(float[] o, float x, float y, float z) {
        o[0] = x;
        o[1] = y;
        o[2] = z;
    }

    // ------------------------------------------------------------------ los brazos

    private static void brazo(PoseStack ms, VertexConsumer vc, int luz, int tinte, Miembro m, Vista v, float k, float dobla) {
        PoseStack.Pose p = ms.last();
        float t = v.tiempo, g = gordo(v), e = v.titan * v.titan * (3 - 2 * v.titan), s = m.lado, flota = 0.1f * Mth.sin(t * 0.07f + s);
        boolean der = m == Miembro.BRAZO_D;
        // la hombrera, en capas: una más por cada dos de densidad
        int capas = 1 + Math.min(2, v.denso / 2);
        for (int i = 0; i < capas; i++)
            chapaDe(vc, p, luz, tinte, m, m.lado, 0.7f + 0.15f * i, 4.3f - 0.15f * i, -1.95f + i * 1.35f, 0.15f + i * 1.3f, 0.1f, 0.55f, (0.95f - 0.2f * i + 0.7f * e) * k + flota * 0.5f, i == 0 ? CHAPA_A : CHAPA_C, chapaColor(v, 100 + i), dobla, g);
        if (v.denso >= 3 || e > 0)
            // la púa del hombro
            tramo(vc, p, m.cx() + s * 1.9f, -1.5f, 0.2f, m.cx() + s * (3.1f + 2.6f * e), -3.1f - 2.4f * e, 0.9f, 0, 0, 1, 0.75f + 0.5f * e, 0.55f + 0.4f * e, 0.08f, 0.06f, FILO, chapaColor(v, 104), luz, tinte);
        chapaDe(vc, p, luz, tinte, m, m.lado, 0.1f, 1.2f, 1.3f, 3.1f, 0, 0.1f, 0.24f * k, CHAPA_C, chapaColor(v, 105), dobla, g);
        ms.pushPose();
        debajo(ms, m, dobla);
        p = ms.last();
        // la codera
        corte(m, 4.4f);
        tramo(vc, p, m.cx(), 5, corteD * g - 0.2f, m.cx(), 3.9f, corteD * g + 0.75f * k + 0.9f * e, 1, 0, 0, 0.8f, 0.75f, 0.35f, 0.2f, FILO, chapaColor(v, 106), luz, tinte);
        // el guantelete: la chapa de fuera, la de dentro y las cuchillas si sabe sacarlas
        chapaDe(vc, p, luz, tinte, m, m.lado, 1.3f, 3.9f, 5.1f, 8.3f, 0.5f, 0.35f, (0.42f + 0.3f * e) * k, CHAPA_B, chapaColor(v, 107), 0, g);
        chapaDe(vc, p, luz, tinte, m, m.lado, 5.2f, 6.9f, 5.4f, 7.9f, 0.2f, 0.2f, 0.25f * k, CHAPA_C, chapaColor(v, 108), 0, g);
        int puas = Math.min(4, v.pinchos + (v.filo > 0 ? 1 : 0));
        for (int i = 0; i < puas; i++) {
            float y = 7.6f - i * 1.05f, l = (1.5f - 0.22f * i + 0.8f * e) * k;
            tramo(vc, p, m.cx() + s * 1.2f, y, 1, m.cx() + s * (1.5f + 0.2f * l), y - 0.9f * l, 1 + l, 0, 1, 0, 0.5f, 0.24f, 0.05f, 0.04f, FILO, chapaColor(v, 110 + i), luz, tinte);
        }
        if (der && v.martillo > 0.01f)
            martillo(vc, p, luz, tinte, v);
        if (!der || v.martillo < 0.35f) {
            ms.translate(m.cx(), 8.9f, 0);
            float q = der ? 1 - v.martillo * 2.8f : 1;
            mano(ms, vc, luz, tinte, m.lado, v, k * Mth.clamp(q, 0, 1) * (1 + 0.35f * e), der ? v.punoD : v.punoI, der ? v.abreD : v.abreI, der ? v.giroD : v.giroI, der ? v.munecaD : v.munecaI, der ? Math.max(v.come, v.tira * 0.6f) : 0);
        }
        ms.popPose();
        if (der && v.corta > 0.02f && v.martillo <= 0) {
            ms.pushPose();
            debajo(ms, m, dobla);
            hoja(vc, ms.last(), luz, v);
            ms.popPose();
        }
    }

    /** La mano, con el origen en la muñeca: la palma, tres dedos largos y el pulgar, todos con su garra. La palma mira hacia el cuerpo. */
    private static void mano(PoseStack ms, VertexConsumer vc, int luz, int tinte, int s, Vista v, float k, float puno, float abre, float giro, float muneca, float luce) {
        if (k <= 0.05f)
            return;
        float t = v.tiempo;
        ms.pushPose();
        ms.scale(k, k, k);
        ms.mulPose(Axis.YP.rotation(s * giro));
        // hacia fuera: el dorso se acerca al antebrazo
        ms.mulPose(Axis.ZP.rotation(-s * muneca));
        PoseStack.Pose p = ms.last();
        int c = tono(v, 0.62f);
        bloque(vc, p, 0, -0.1f, 0, 0.72f, 0.95f, 0, 1.7f, -0.05f, 0.62f, 1.3f, 0.35f, PIEL, c, luz, tinte);
        // el dorso
        tramo(vc, p, s * 0.5f, 0, 0, s * 0.72f, 1.75f, 0, 0, 0, 1, 0.8f, 0.34f, 1.05f, 0.3f, CHAPA_A, chapaColor(v, 120), luz, tinte);
        // la luz de la palma
        float l = 0.3f + 0.7f * luce, r = 0.34f + 0.3f * luce;
        for (int i = 0; i < 4; i++) {
            float a = i * Mth.HALF_PI + 0.785f;
            pone(B4[i], -s * (0.7f + 0.06f), 0.95f + Mth.sin(a) * r, Mth.cos(a) * r);
        }
        cara(vc, p, B4[0], B4[1], B4[2], B4[3], OJO, 0, 0, 1, 1, Celulas.entre(Celulas.mezcla(v.color, l), 0xFFFFFF, 0.5f * luce), BRILLO, LIMPIO);
        for (int i = 0; i < 4; i++) {
            boolean pulgar = i == 3;
            float q = pulgar ? 0 : i - 1, tic = 0.06f * Mth.sin(t * 0.11f + i * 1.9f + s) + luce * 0.12f * Mth.sin(t * 0.7f + i * 2);
            float cierra = Mth.clamp(puno + tic, 0, 1);
            ms.pushPose();
            if (pulgar) {
                ms.translate(-s * 0.15f, 0.5f, -1);
                ms.mulPose(Axis.XP.rotation(-0.75f - 0.35f * abre + 0.35f * cierra));
                ms.mulPose(Axis.ZP.rotation(s * (0.15f + 0.55f * cierra)));
            } else {
                ms.translate(0, 1.6f, q * 0.86f);
                ms.mulPose(Axis.XP.rotation(q * (0.1f + 0.34f * abre)));
                // se cierran hacia la palma
                ms.mulPose(Axis.ZP.rotation(s * (1.25f * cierra - 0.12f)));
            }
            float uno = pulgar ? 1 : 1.25f - 0.12f * Math.abs(q), dos = pulgar ? 1.15f : 1.45f - 0.15f * Math.abs(q);
            p = ms.last();
            bloque(vc, p, 0, -0.15f, 0, 0.36f, 0.36f, 0, uno, 0, 0.3f, 0.3f, 0.35f, PIEL, c, luz, tinte);
            tramo(vc, p, s * 0.2f, 0, 0, s * 0.24f, uno, 0, 0, 0, 1, 0.3f, 0.2f, 0.26f, 0.18f, FILO, chapaColor(v, 122 + i), luz, tinte);
            ms.translate(0, uno, 0);
            ms.mulPose(Axis.ZP.rotation(s * (0.18f + 1.2f * cierra)));
            p = ms.last();
            float largo = dos * (1 + 0.14f * v.filo);
            tramo(vc, p, 0, -0.12f, 0, -s * 0.06f, largo * 0.55f, 0, 0, 0, 1, 0.34f, 0.34f, 0.3f, 0.26f, FILO, chapaColor(v, 126 + i), luz, tinte);
            tramo(vc, p, -s * 0.06f, largo * 0.55f, 0, -s * 0.4f, largo * 1.1f, 0, 0, 0, 1, 0.3f, 0.26f, 0.03f, 0.03f, FILO, Celulas.mezcla(tono(v, 1), 0.98f), luz, tinte);
            ms.popPose();
        }
        ms.popPose();
    }

    /** El brazo se vuelve una maza: dos bloques encajados, con la junta al rojo, que se arman con piezas que llegan de alrededor. */
    private static void martillo(VertexConsumer vc, PoseStack.Pose p, int luz, int tinte, Vista v) {
        float k = v.martillo, e = k * k * (3 - 2 * k), cx = Miembro.BRAZO_D.cx(), cy = 11, t = v.tiempo, a = 3.6f * e, h = 2.3f * e;
        int fuego = Celulas.entre(v.color, 0xFFFFFF, 0.25f + 0.25f * Mth.sin(t * 0.7f));
        if (e > 0.25f) {
            bloque(vc, p, cx, cy - 1.9f * e, 0, 1.6f * e, 1.7f * e, cx, cy + 0.2f, 0, a * 0.95f, a * 0.95f, 0.3f, CHAPA_B, chapaColor(v, 200), luz, tinte);
            bloque(vc, p, cx, cy, 0, a * 0.88f, a * 0.88f, cx, cy + 0.75f * e, 0, a * 0.88f, a * 0.88f, 0.3f, LUZ, fuego, BRILLO, LIMPIO);
            bloque(vc, p, cx, cy + 0.55f * e, 0, a, a, cx, cy + 0.55f * e + h, 0, a * 1.04f, a * 1.04f, 0.3f, CHAPA_A, chapaColor(v, 201), luz, tinte);
            bloque(vc, p, cx, cy + 0.55f * e + h, 0, a * 1.04f, a * 1.04f, cx, cy + 1.5f * e + h, 0, a * 0.7f, a * 0.7f, 0.3f, CHAPA_C, chapaColor(v, 202), luz, tinte);
            // los clavos de las esquinas
            for (int i = 0; i < 4; i++) {
                float an = i * Mth.HALF_PI + 0.785f, x = Mth.cos(an) * a * 0.86f, z = Mth.sin(an) * a * 0.86f;
                tramo(vc, p, cx + x, cy + 0.8f * e, z, cx + x * 1.5f, cy + 1.8f * e, z * 1.5f, 0, 1, 0, 0.8f * e, 0.8f * e, 0.05f, 0.05f, FILO, chapaColor(v, 203 + i), luz, tinte);
            }
        }
        if (e < 1)
            for (int i = 0; i < 60; i++) {
                float r = Celulas.azar(i, 1), an = r * 30 + t * 0.2f, f = (1 - e) * (3 + 8 * Celulas.azar(i, 2)) + 2.5f * e, y = cy + (Celulas.azar(i, 3) - 0.4f) * 7;
                Celulas.nanite(vc, p, cx + Mth.cos(an) * f, y, Mth.sin(an) * f, (0.5f + 0.5f * r) * Math.min(1, k * 4), an, t * 0.3f + i, i % 5 == 0, i % 5 == 0 ? v.color : tono(v, 0.95f), luz);
            }
    }

    /** Al golpear, del antebrazo sale una hoja curva con el filo encendido. */
    private static void hoja(VertexConsumer vc, PoseStack.Pose p, int luz, Vista v) {
        float k = v.corta, largo = (9 + 2.6f * v.filo) * k, x = Miembro.BRAZO_D.cx() - 1.2f, t = v.tiempo;
        int trozos = 5, filo = Celulas.entre(v.color, 0xFFFFFF, 0.45f);
        float ay = 6.2f, az = 0.5f;
        for (int i = 0; i < trozos; i++) {
            float q = (i + 1f) / trozos, by = 6.2f + (3 + largo) * q, bz = 0.5f - 2.6f * q * q * k, w0 = 1.5f * (1 - 0.75f * (float) i / trozos) * (0.4f + 0.6f * k), w1 = i == trozos - 1 ? 0.04f : 1.5f * (1 - 0.75f * q) * (0.4f + 0.6f * k);
            tramo(vc, p, x, ay, az, x, by, bz, 0, 0, 1, w0, 0.3f, w1, i == trozos - 1 ? 0.02f : 0.24f, FILO, chapaColor(v, 130 + i), luz, LIMPIO);
            tramo(vc, p, x, ay, az - w0 * 0.96f, x, by, bz - w1 * 0.96f, 0, 0, 1, 0.16f, 0.12f, 0.12f, 0.08f, VENA, filo, BRILLO, LIMPIO);
            Celulas.nanite(vc, p, x + 0.5f * Mth.sin(t + i * 2), by, bz + w1 + 0.3f, 0.4f * k, t * 0.4f + i, i, i % 2 == 0, i % 2 == 0 ? v.color : tono(v, 1), luz);
            ay = by;
            az = bz;
        }
    }

    // ------------------------------------------------------------------ las piernas

    private static void pierna(PoseStack ms, VertexConsumer vc, int luz, int tinte, Miembro m, Vista v, float k, float dobla) {
        PoseStack.Pose p = ms.last();
        float g = gordo(v), e = v.titan * v.titan * (3 - 2 * v.titan), pie = m == Miembro.PIERNA_D ? v.pieD : v.pieI;
        // el muslo: por fuera y por delante
        chapaDe(vc, p, luz, tinte, m, m.lado, 1.6f, 3.7f, 0.3f, 3.9f, 0.1f, 0.7f, (0.42f + 0.35f * e) * k, CHAPA_A, chapaColor(v, 140), dobla, g);
        chapaDe(vc, p, luz, tinte, m, m.lado, -0.3f, 1.25f, 1.1f, 4, 0.2f, 0.4f, 0.32f * k, CHAPA_C, chapaColor(v, 141), dobla, g);
        ms.pushPose();
        debajo(ms, m, dobla);
        p = ms.last();
        // la rodillera, la espinillera en punta y el gemelo
        corte(m, 6);
        float z = corteZ - corteD * g;
        tramo(vc, p, 0, 7.5f, z - 0.05f, 0, 5.9f, z - (0.75f + 0.8f * e) * k, 1, 0, 0, 0.9f, 0.5f, 0.85f, 0.45f, CHAPA_A, chapaColor(v, 142), luz, tinte);
        tramo(vc, p, 0, 5.9f, z - (0.75f + 0.8f * e) * k, 0, 4.6f - e, z - (0.95f + 1.6f * e) * k, 1, 0, 0, 0.85f, 0.45f, 0.06f, 0.05f, FILO, chapaColor(v, 142), luz, tinte);
        chapaDe(vc, p, luz, tinte, m, m.lado, -0.75f, 1.75f, 6.9f, 10.2f, 0.25f, 0.3f, 0.4f * k, CHAPA_B, chapaColor(v, 143), 0, g);
        chapaDe(vc, p, luz, tinte, m, m.lado, 3.4f, 5.6f, 6.7f, 9.3f, 0.2f, 0.5f, 0.32f * k, CHAPA_A, chapaColor(v, 144), 0, g);
        corte(m, 7.6f);
        tramo(vc, p, 0, 8.7f, corteZ + corteD * g - 0.2f, 0, 6.7f - 0.8f * e, corteZ + corteD * g + (0.9f + e) * k, 1, 0, 0, 0.5f, 0.5f, 0.1f, 0.08f, FILO, chapaColor(v, 145), luz, tinte);
        // el pie, con el talón y tres garras
        ms.translate(0, 10.6f, 0.1f);
        ms.mulPose(Axis.XP.rotation(pie));
        p = ms.last();
        int c = tono(v, 0.6f);
        bloque(vc, p, 0, -0.5f, 0, 0.95f, 1.1f, 0, 1.4f, -0.35f, 1.4f, 2, 0.35f, PIEL, c, luz, tinte);
        tramo(vc, p, 0, -0.35f, -1, 0, 0.75f, -2.5f, 1, 0, 0, 1.05f, 0.42f, 1.25f, 0.3f, CHAPA_A, chapaColor(v, 146), luz, tinte);
        for (int i = -1; i <= 1; i++) {
            float x = i * 0.95f, lx = i * 1.3f, l = (1.35f + 0.9f * e) * k * (i == 0 ? 1.15f : 1);
            tramo(vc, p, x, 0.85f, -1.9f, lx, 1.05f, -2.5f - 0.35f * l, 1, 0, 0, 0.5f, 0.45f, 0.38f, 0.34f, FILO, chapaColor(v, 147 + i), luz, tinte);
            tramo(vc, p, lx, 1.05f, -2.5f - 0.35f * l, lx * 1.05f, 1.38f, -2.5f - l, 1, 0, 0, 0.38f, 0.34f, 0.04f, 0.03f, FILO, tono(v, 0.98f), luz, tinte);
        }
        tramo(vc, p, 0, 0.9f, 1.2f, 0, 1.3f, 2.5f + 0.5f * e, 1, 0, 0, 0.5f, 0.5f, 0.05f, 0.05f, FILO, chapaColor(v, 150), luz, tinte);
        ms.popPose();
    }

    // ------------------------------------------------------------------ el titán

    /** Una cuchilla en dos tramos con el filo de luz: de la raíz, por el codo, a la punta. */
    private static void cuchilla(VertexConsumer vc, PoseStack.Pose p, int luz, int tinte, Vista v, float[] a, float[] b, float[] c, float hx, float hy, float hz, float gordo, int n) {
        int color = chapaColor(v, n), fuego = Celulas.entre(vena(v), 0xFFFFFF, 0.15f + 0.15f * Mth.sin(v.tiempo * 0.13f + n));
        tramo(vc, p, a[0], a[1], a[2], b[0], b[1], b[2], hx, hy, hz, gordo, gordo * 0.55f, gordo * 0.8f, gordo * 0.4f, FILO, color, luz, tinte);
        tramo(vc, p, b[0], b[1], b[2], c[0], c[1], c[2], hx, hy, hz, gordo * 0.8f, gordo * 0.4f, 0.05f, 0.04f, FILO, color, luz, tinte);
        float w = gordo * 0.8f;
        for (int s = -1; s <= 1; s += 2)
            tramo(vc, p, b[0] + s * hx * w, b[1] + s * hy * w, b[2] + s * hz * w, c[0], c[1], c[2], hx, hy, hz, 0.12f, 0.12f, 0.03f, 0.03f, VENA, fuego, BRILLO, LIMPIO);
    }

    private static float[] en(float x, float y, float z) {
        return new float[] { x, y, z };
    }

    /** Lo que le crece al titán: la boca de fuego con colmillos, más púas en los hombros, cuchillas por la espalda y grietas que salen del núcleo. */
    private static void titan(VertexConsumer vc, PoseStack.Pose p, int luz, int tinte, Miembro m, Vista v, float k, float dobla) {
        float t = v.tiempo;
        switch (m) {
            case CABEZA -> {
                // la boca: una raja de luz y los colmillos por delante
                int fuego = Celulas.entre(v.color, 0xFFFFFF, 0.3f + 0.2f * Mth.sin(t * 0.17f));
                for (int i = 0; i < 4; i++) {
                    float[] x = { -1.5f + i * 0.75f, -0.75f + i * 0.75f };
                    for (int e = 0; e < 4; e++) {
                        float q = x[e == 0 || e == 3 ? 0 : 1], y = (e < 2 ? -2.5f : -2.1f + 0.35f * k) + 0.14f * q * q * -1;
                        frente(Math.abs(q), y, 0.34f);
                        pone(B4[e], Math.signum(q) * px, py, pz);
                    }
                    cara(vc, p, B4[0], B4[1], B4[2], B4[3], OJO, 0.3f, 0.3f, 0.7f, 0.7f, fuego, BRILLO, LIMPIO);
                }
                for (int i = -2; i <= 2; i++) {
                    frente(Math.abs(i) * 0.62f, -2.5f, 0.3f);
                    float x = Math.signum(i) * px, l = (0.95f - 0.15f * Math.abs(i % 2)) * k;
                    tramo(vc, p, x, -2.65f, pz, x, -2.65f + l, pz - 0.28f, 1, 0, 0, 0.26f, 0.2f, 0.03f, 0.03f, FILO, tono(v, 1), luz, tinte);
                    frente(Math.abs(i) * 0.5f, -1.6f, 0.4f);
                    x = Math.signum(i) * (px + 0.15f);
                    tramo(vc, p, x, -1.35f, pz, x, -1.35f - l * 0.9f, pz - 0.4f, 1, 0, 0, 0.28f, 0.2f, 0.03f, 0.03f, FILO, tono(v, 1), luz, tinte);
                }
            }
            case CUERPO -> {
                for (int i = 0; i < 4; i++) {
                    float y = 1.2f + i * 2, l = (6.2f - 0.9f * i) * k, mece = 0.3f * Mth.sin(t * 0.06f - i * 0.8f);
                    corte(m, y);
                    float z = corteZ + corteD;
                    for (int s = -1; s <= 1; s += 2)
                        cuchilla(vc, p, luz, tinte, v, en(s * 1.5f, y, z - 0.5f), en(s * (1.9f + 0.32f * l), y - 0.32f * l, z + 0.5f * l), en(s * (2 + 0.42f * l + 0.3f * mece), y - 0.9f * l, z + (0.72f + 0.1f * mece) * l), s * 0.35f, 0.6f, 0.7f, 0.62f - 0.06f * i, 300 + i * 2 + s);
                }
                for (int s = 0; s < 2; s++) {
                    vena(vc, p, m, v, 0, k, 0.5f, s == 1, 0.72f, 2.9f, 1.1f, 2, 1.4f, 0.9f);
                    vena(vc, p, m, v, 0, k, 0.42f, s == 1, 0.62f, 4.8f, 0.52f, 7, 0.6f, 9.6f);
                    vena(vc, p, m, v, 0, k, 0.42f, s == 1, 0.8f, 4.2f, 1.9f, 5.4f, 2.8f, 5.6f);
                }
            }
            case BRAZO_D, BRAZO_I -> {
                float s = m.lado, cx = m.cx();
                for (int i = -1; i <= 1; i += 2) {
                    float l = 3.6f * k;
                    cuchilla(vc, p, luz, tinte, v, en(cx + s * 1.3f, -1.5f, i * 1.5f), en(cx + s * (1.9f + 0.35f * l), -2 - 0.5f * l, i * (1.7f + 0.2f * l)), en(cx + s * (2 + 0.45f * l), -2 - 1.15f * l, i * (1.8f + 0.25f * l)), 0, 0.2f, 1, 0.6f, 310 + i);
                }
                boolean e = m.lado < 0;
                vena(vc, p, m, v, dobla, k, 0.5f, e, 0.5f, 0.6f, 0.9f, 2.6f, 0.4f, 4.4f, 0.8f, 6.6f, 0.5f, 8.6f);
            }
            default -> vena(vc, p, m, v, dobla, k, 0.5f, m.lado < 0, 1.2f, 0.4f, 0.6f, 2.2f, 1.3f, 4.4f);
        }
    }

    // ------------------------------------------------------------------ los cristales de la piel

    private static void cristales(VertexConsumer vc, PoseStack.Pose p, int luz, int tinte, Miembro m, Vista v, float k, float dobla) {
        if (k <= 0.02f || m.pierna())
            return;
        int cuantos = m == Miembro.CUERPO ? 9 : 5;
        int claro = Celulas.entre(v.piel.color, 0xFFFFFF, 0.25f);
        for (int i = 0; i < cuantos; i++) {
            int n = 700 + m.ordinal() * 20 + i;
            float a = Celulas.azar(n, 1), b = Celulas.azar(n, 2), y, u;
            if (m == Miembro.CUERPO) {
                y = 0.6f + 6 * b;
                u = 3.3f + 2.4f * a;
            } else if (m == Miembro.CABEZA) {
                y = -7.6f + 1.4f * b;
                u = 2.4f + 4.2f * a;
            } else {
                y = -1.6f + i * 1.9f;
                u = m.lado > 0 ? 1.8f + 1.6f * a : -0.8f - 1.6f * a;
            }
            piel(m, u, y, -0.2f, 1);
            doblar(m, dobla);
            float l = (1.5f + 2.3f * Celulas.azar(n, 3)) * k, w = 0.35f + 0.3f * Celulas.azar(n, 4), x0 = px, y0 = py, z0 = pz, dx = nx, dy = ny - 0.55f, dz = nz;
            tramo(vc, p, x0, y0, z0, x0 + dx * l * 0.6f, y0 + dy * l * 0.6f, z0 + dz * l * 0.6f, dz, 0.2f, -dx, w, w, w * 1.15f, w * 1.15f, CRISTAL, claro, luz, tinte);
            tramo(vc, p, x0 + dx * l * 0.6f, y0 + dy * l * 0.6f, z0 + dz * l * 0.6f, x0 + dx * l, y0 + dy * l, z0 + dz * l, dz, 0.2f, -dx, w * 1.15f, w * 1.15f, 0.03f, 0.03f, CRISTAL, Celulas.entre(claro, 0xFFFFFF, 0.3f), luz, tinte);
        }
    }
}
