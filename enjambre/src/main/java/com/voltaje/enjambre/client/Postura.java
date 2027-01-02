package com.voltaje.enjambre.client;

import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * Cómo se mueve el cuerpo de nanites: coloca las caderas, el tronco, la cabeza y los brazos, y dobla las piernas para que los pies pisen donde toca.
 * Solo hace cuentas con lo que se le da, así que vale para cualquier cuerpo. Medidas en píxeles del modelo: el suelo está en y = 24 y el frente en -z.
 */
public final class Postura {

    /** Lo que está haciendo el cuerpo, ya suavizado. */
    public static class Datos {
        public float tiempo = 0;
        /** Los pasos que lleva (1 son dos pisadas), lo deprisa que va (1 es andando) y cuánto de eso es hacia los lados. */
        public float paso = 0, ritmo = 0, lado = 0;
        public float corre = 0, aire = 0, sube = 0, planta = 0, agacha = 0, vuela = 0, curva = 0;
        /** Hacia dónde mira la cabeza, respecto al cuerpo. */
        public float giro = 0, cabeceo = 0;
        /** El manotazo (de 0 a 1), el brazo tendido al absorber y al lanzar el tentáculo, y los ticks que lleva de martillazo. */
        public float tajo = 0, absorbe = 0, tira = 0, golpe = 0, calambre = 0, titan = 0, formado = 1;
        public boolean monta = false, llevaD = false, llevaI = false, usa = false, brazosTiesos = false, piernasTiesas = false;
        /** El manotazo es con la garra, y no con lo que lleva en la mano. */
        public boolean garra = true;
        /** Cuánto manda la postura del juego (nadando, con élitros, durmiendo): de 0 a 1. */
        public float juego = 0;
        /** Lo que ha bajado el juego el cuerpo entero por ir agachado, y los ticks del martillazo: cuándo pega y cuánto dura. */
        public float hunde = 0, pega = 13, dura = 26;
    }

    /** Del muslo y de la espinilla, lo que miden; y lo que levanta el tobillo del suelo. */
    private static final float MUSLO = 5.9f, ESPINILLA = 4.7f, TOBILLO = 1.4f, SUELO = 24;

    private Postura() {
    }

    private static float suave(float k) {
        k = Mth.clamp(k, 0, 1);
        return k * k * (3 - 2 * k);
    }

    /** Cuánto de un gesto toca entre esos dos momentos. */
    private static float tramo(float t, float a, float b) {
        return suave((t - a) / (b - a));
    }

    // ------------------------------------------------------------------ lo que se va decidiendo

    private static float hx, hy, hz, bx, by, bz, cabX, cabY, cabZ;
    /** Cada brazo (0 el derecho, 1 el izquierdo): los giros respecto al tronco, el codo y la mano. Y cada pie: dónde va el tobillo, y lo que se inclina. */
    private static final float[][] B = new float[2][8], P = new float[2][5];
    private static final int X = 0, Y = 1, Z = 2, CODO = 3, PUNO = 4, ABRE = 5, GIRO = 6, MUNECA = 7, PIE = 3, ABRE_PIE = 4;
    private static final Quaternionf TRONCO = new Quaternionf(), Q = new Quaternionf();
    private static final Vector3f V = new Vector3f();

    /** Lleva un brazo hacia una postura. Los signos son los del derecho: el izquierdo va en espejo. */
    private static void brazo(int cual, float k, float x, float y, float z, float codo, float puno, float abre, float giro, float muneca) {
        if (k <= 0)
            return;
        float s = cual == 0 ? 1 : -1;
        float[] b = B[cual];
        b[X] = Mth.lerp(k, b[X], x);
        b[Y] = Mth.lerp(k, b[Y], y * s);
        b[Z] = Mth.lerp(k, b[Z], z * s);
        b[CODO] = Mth.lerp(k, b[CODO], codo);
        b[PUNO] = Mth.lerp(k, b[PUNO], puno);
        b[ABRE] = Mth.lerp(k, b[ABRE], abre);
        b[GIRO] = Mth.lerp(k, b[GIRO], giro);
        b[MUNECA] = Mth.lerp(k, b[MUNECA], muneca);
    }

    /** Lleva un pie a un sitio: hacia fuera de su cadera, lo que se levanta y hacia atrás; y lo que apunta con la punta hacia abajo. */
    private static void pie(int cual, float k, float fuera, float alza, float z, float punta) {
        if (k <= 0)
            return;
        float s = cual == 0 ? -1 : 1;
        float[] p = P[cual];
        p[X] = Mth.lerp(k, p[X], s * (1.9f + fuera));
        p[Y] = Mth.lerp(k, p[Y], SUELO - TOBILLO - alza);
        p[Z] = Mth.lerp(k, p[Z], z);
        p[PIE] = Mth.lerp(k, p[PIE], punta);
    }

    private static void tronco(float k, float x, float y, float z) {
        bx = Mth.lerp(k, bx, x);
        by = Mth.lerp(k, by, y);
        bz = Mth.lerp(k, bz, z);
    }

    private static void cadera(float k, float x, float y, float z) {
        hx = Mth.lerp(k, hx, x);
        hy = Mth.lerp(k, hy, y);
        hz = Mth.lerp(k, hz, z);
    }

    // ------------------------------------------------------------------ las posturas, una encima de otra

    private static void quieto(Datos d, float t) {
        float resp = Mth.sin(t * 0.07f), peso = Mth.sin(t * 0.017f) + 0.3f * Mth.sin(t * 0.041f);
        hx = 0.5f * peso;
        hy = 0.75f + 0.12f * resp;
        hz = 0.25f;
        bx = 0.07f + 0.018f * resp;
        by = 0.05f * Mth.sin(t * 0.013f);
        bz = -0.028f * peso;
        cabX = 0.02f * Mth.sin(t * 0.07f - 0.8f);
        cabY = 0;
        cabZ = 0.03f * Mth.sin(t * 0.023f);
        for (int i = 0; i < 2; i++) {
            float s = Mth.sin(t * 0.07f - 0.7f - i * 0.5f), q = Mth.sin(t * 0.031f + i * 2.1f);
            brazo(i, 1, -0.04f + 0.03f * s, 0.12f, 0.2f + 0.03f * s, -0.42f - 0.05f * s, 0.26f + 0.1f * q, 0.15f, 0.1f, 0);
            pie(i, 1, 0.45f, 0, i == 0 ? -0.9f : 1, 0);
            P[i][ABRE_PIE] = i == 0 ? 0.16f : -0.2f;
        }
        // de vez en cuando levanta la mano y se mira los dedos mientras se recolocan
        float mira = tramo(Mth.sin(t * 0.0052f + 1.2f), 0.955f, 0.975f) * (1 - Math.min(1, d.ritmo * 4));
        if (mira > 0 && !d.llevaD) {
            brazo(0, mira, -0.62f, -0.25f, 0.06f, -1.55f, 0.5f + 0.5f * Mth.sin(t * 0.13f), 0.7f, 0.9f + 0.4f * Mth.sin(t * 0.05f), 0.2f);
            cabX += 0.22f * mira;
            cabY -= 0.16f * mira;
        }
    }

    private static void anda(Datos d, float t) {
        float k = Mth.clamp(d.ritmo * 3.4f, 0, 1), r = Mth.clamp((d.ritmo - 0.45f) / 0.55f, 0, 1), c = d.corre, p = d.paso * Mth.TWO_PI;
        if (k <= 0)
            return;
        // lo que dura cada pie en el suelo, y lo que da de sí la zancada
        float suelo = Mth.lerp(r, 0.6f, 0.43f) - 0.05f * c, largo = (Mth.lerp(r, 4.6f, 7) + 1.1f * c) * Mth.clamp(d.ritmo * 4, 0.25f, 1), alza = 1.3f + 1.7f * r + 1.5f * c;
        for (int i = 0; i < 2; i++) {
            float f = Mth.frac(d.paso + i * 0.5f), z, y, punta;
            if (f < suelo) {
                float q = f / suelo, talon = tramo(q, 0.62f, 1);
                z = Mth.lerp(q, -largo, largo);
                y = 1.5f * talon;
                punta = -0.35f * (1 - tramo(q, 0, 0.18f)) + 0.75f * talon;
            } else {
                float q = (f - suelo) / (1 - suelo), e = q * q * (3 - 2 * q);
                z = Mth.lerp(e, largo, -largo) + 1.2f * r * Mth.sin(q * Mth.PI);
                y = 1.5f * (1 - tramo(q, 0, 0.3f)) + alza * Mth.sin(Mth.PI * (float) Math.pow(q, 0.75));
                punta = Mth.lerp(suave(q * 1.15f), 1.05f, -0.35f);
            }
            pie(i, k, 0.1f - 0.35f * r + 0.3f * d.lado * (i == 0 ? -1 : 1) * (float) Math.cos(f * Mth.TWO_PI), y, z, punta);
        }
        // las caderas bajan al apoyar y suben en el aire; van hacia el pie que pisa
        float bota = Mth.lerp(r, -0.35f, 0.95f + 0.25f * c), apoyo = d.paso - suelo / 2;
        cadera(k, -0.55f * Mth.cos(p - suelo * Mth.PI) * (1 - 0.4f * r), 0.9f + 0.9f * r + 0.3f * c + bota * Mth.cos(apoyo * 2 * Mth.TWO_PI), 0.5f + 0.6f * c);
        float balanceo = Mth.cos(p), mece = Mth.sin(p * 2 + 0.6f);
        tronco(k, 0.1f + 0.1f * r + 0.3f * c + 0.03f * mece, 0.2f * balanceo * (1 - 0.35f * c) + 0.18f * d.lado, 0.045f * Mth.sin(p) - 0.14f * d.curva - 0.1f * d.lado);
        float amplio = Mth.lerp(r, 0.35f, 0.72f);
        for (int i = 0; i < 2; i++) {
            float v = i == 0 ? balanceo : -balanceo, delante = Math.max(0, -v);
            brazo(i, k * (1 - c), amplio * v - 0.05f, 0.05f, 0.17f + 0.04f * mece, -0.5f - 0.35f * r - 0.5f * r * delante, 0.35f, 0.1f, 0.1f, 0);
            // corriendo van los dos hacia atrás, con las garras abiertas
            brazo(i, k * c, 0.72f + 0.13f * v - bx * 0.2f, 0, 0.42f + 0.07f * mece, -0.3f - 0.12f * delante, 0.12f, 0.7f, 0.5f, 0.25f);
        }
        cabX -= 0.03f * mece * k;
    }

    private static void aire(Datos d, float t) {
        float k = d.aire;
        if (k <= 0)
            return;
        float arriba = tramo(d.sube, 0.05f, 0.6f), cae = tramo(-d.sube, 0.12f, 0.85f), flota = (1 - arriba) * (1 - cae), ala = Mth.sin(t * 0.9f), ola = Mth.sin(t * 0.08f), va = Mth.clamp(d.ritmo, 0, 1.4f) * d.vuela;
        cadera(k, 0, 0.2f - 0.3f * arriba + 0.5f * ola * d.vuela, 0.3f);
        tronco(k, 0.05f + 0.16f * arriba - 0.06f * cae + 0.55f * va, 0.1f * ola * flota, -0.16f * d.curva);
        // subiendo recoge una pierna; cayendo las abre buscando el suelo; flotando le cuelgan
        pie(0, k * arriba, 0.2f, 5.6f, -3.2f, 0.45f);
        pie(1, k * arriba, 0.1f, 1.2f, 3.6f, 1.1f);
        pie(0, k * cae, 0.9f, 2.6f + 0.25f * ala, -2.6f, -0.2f);
        pie(1, k * cae, 0.9f, 1.1f - 0.25f * ala, 2.4f, 0.5f);
        pie(0, k * flota, 0.2f, 2.9f + 0.3f * ola + 1.4f * va, -0.4f + 5 * va, 0.85f);
        pie(1, k * flota, 0.3f, 1.3f - 0.3f * ola + 1.6f * va, 1.5f + 5.6f * va, 1.1f);
        for (int i = 0; i < 2; i++) {
            brazo(i, k * arriba, i == 0 ? -0.55f : 0.5f, 0, 0.45f, -0.75f, 0.4f, 0.3f, 0.2f, 0.1f);
            brazo(i, k * cae, -0.3f + 0.05f * ala, 0, 1.25f + 0.09f * ala * (i == 0 ? 1 : -1), -0.55f, 0.08f, 0.9f, 0.4f, 0.35f);
            brazo(i, k * flota, 0.1f + 0.8f * va, 0, 0.42f + 0.06f * ola, -0.55f + 0.3f * va, 0.18f, 0.5f, 0.3f, 0.15f);
        }
    }

    private static void agachado(Datos d, float t) {
        float a = d.agacha, pl = d.planta * (1 - 0.6f * a);
        if (a > 0) {
            float l = Mth.clamp(d.ritmo * 3, 0, 1), resp = Mth.sin(t * 0.06f);
            // al acecho: las caderas abajo y atrás, el tronco tendido y las garras por delante
            hy += 3.6f * a;
            hz += 3.3f * a;
            bx += (0.5f + 0.02f * resp) * a;
            for (int i = 0; i < 2; i++) {
                float s = i == 0 ? -1 : 1;
                P[i][X] += s * 0.75f * a;
                P[i][Z] += (i == 0 ? -1.3f : 1.3f) * a * (1 - l);
                P[i][ABRE_PIE] += -s * 0.12f * a;
                brazo(i, a * (d.absorbe > 0 && i == 0 ? 0 : 0.9f), -0.62f + 0.06f * resp + B[i][X] * 0.45f, -0.1f, 0.34f, -0.95f, 0.3f, 0.7f, 0.5f, 0.3f);
            }
            cabX -= 0.06f * a;
        }
        if (pl > 0) {
            hy += 3.4f * pl;
            hz += 1.4f * pl;
            bx += 0.3f * pl;
            for (int i = 0; i < 2; i++) {
                P[i][X] += (i == 0 ? -0.8f : 0.8f) * pl;
                B[i][X] += 0.35f * pl;
                B[i][Z] += (i == 0 ? 0.55f : -0.55f) * pl;
                B[i][CODO] -= 0.3f * pl;
            }
        }
    }

    private static void titan(Datos d, float t) {
        float e = suave(d.titan);
        if (e <= 0)
            return;
        // pesa: los hombros por delante, los brazos muy abiertos y se vence hacia cada pie
        float k = Mth.clamp(d.ritmo * 1.7f, 0, 1), p = d.paso * Mth.TWO_PI;
        bx += 0.13f * e;
        bz += 0.07f * e * k * Mth.sin(p);
        hx -= 0.5f * e * k * Mth.cos(p);
        hy += 0.5f * e;
        for (int i = 0; i < 2; i++) {
            B[i][Z] += (i == 0 ? 0.3f : -0.3f) * e;
            B[i][CODO] -= 0.28f * e;
            B[i][PUNO] = Mth.lerp(e, B[i][PUNO], 0.45f);
            P[i][X] += (i == 0 ? -0.7f : 0.7f) * e;
        }
    }

    /** Un manotazo con las garras, o con la hoja: la echa atrás, cruza el cuerpo y vuelve. */
    private static void tajo(Datos d) {
        if (d.tajo <= 0 || !d.garra)
            return;
        float q = d.tajo, arma = tramo(q, 0, 0.16f) * (1 - tramo(q, 0.16f, 0.3f)), corta = tramo(q, 0.16f, 0.45f), fin = 1 - tramo(q, 0.58f, 1), k = Math.max(arma, corta * fin);
        brazo(0, tramo(q, 0, 0.14f) * fin, Mth.lerp(corta, -2.25f, -0.85f) + 0.25f * Mth.sin(corta * Mth.PI), Mth.lerp(corta, 0.25f, -0.95f), Mth.lerp(corta, 0.75f, -0.15f), Mth.lerp(corta, -1.25f, -0.18f), Mth.lerp(corta, 0.05f, 0.35f), 0.8f, 0.4f, 0.3f * (1 - corta));
        float giro = 0.5f * arma - 0.62f * corta * fin;
        by += giro;
        bx += 0.16f * corta * fin;
        bz += 0.1f * corta * fin;
        hz -= 0.9f * corta * fin;
        hy += 0.6f * k;
        brazo(1, 0.8f * k, 0.55f * corta, 0, 0.45f, -0.9f, 0.6f, 0.3f, 0, 0);
        if (d.ritmo < 0.3f) {
            pie(0, corta * fin * (1 - d.aire), 0.5f, 0, -3, 0);
            pie(1, corta * fin * (1 - d.aire), 0.6f, 0.3f, 2.8f, 0.2f);
        }
    }

    private static final float[] FIJO = new float[2];

    private static void tiende(Datos d, float t) {
        float come = suave(d.absorbe), tira = suave(d.tira), k = Math.max(come, tira);
        FIJO[0] = k;
        FIJO[1] = 0;
        if (k <= 0)
            return;
        float tiembla = 0.03f * Mth.sin(t * 1.3f) * k, planta = k * (1 - Math.min(1, d.ritmo * 3)) * (1 - d.aire);
        // se afianza: un pie delante, el otro detrás, y el hombro hacia lo que se come
        pie(1, planta, 0.7f, 0, -2.6f, 0);
        pie(0, planta, 0.7f, 0.2f, 2.9f, 0.12f);
        hy += 0.9f * planta;
        hz += 0.5f * planta;
        tronco(0.8f * k, bx * 0.5f + 0.06f - 0.12f * tira, -0.3f + d.giro * 0.35f, 0.02f);
        // el brazo va derecho a donde mira, sin contar con el tronco
        brazo(0, k, d.cabeceo - Mth.HALF_PI + tiembla, d.giro - 0.06f, 0, -0.1f - 0.08f * Mth.sin(t * 0.5f) * come, 0.1f + 0.12f * Mth.sin(t * 0.7f), 1, 1.45f * come + 0.5f * tira * (1 - come), 1.2f * come);
        brazo(1, 0.85f * k, 0.35f + 0.05f * Mth.sin(t * 0.4f), 0, 0.42f, -1.1f, 0.75f, 0.2f, 0, 0);
    }

    /** Lo levanta con todo el cuerpo y lo deja caer: la cadera baja de golpe al pegar. */
    private static void martillo(Datos d) {
        float g = d.golpe;
        if (g <= 0)
            return;
        float sube = tramo(g, 0, d.pega - 4), baja = Mth.clamp((g - d.pega + 4) / 4, 0, 1), fin = suave((d.dura - g) / 8), rebote = baja >= 1 ? (float) Math.exp(-(g - d.pega) * 0.35f) : 0;
        baja *= baja;
        FIJO[0] = Math.max(FIJO[0], fin);
        float e = fin * (1 - d.aire);
        brazo(0, fin, Mth.lerp(baja, -2.95f * sube, -0.72f) - 0.12f * rebote, Mth.lerp(baja, -0.2f * sube, -0.12f), 0.1f * sube, Mth.lerp(baja, -0.75f * sube, -0.12f), 0.6f, 0, 0, 0);
        brazo(1, fin * sube, Mth.lerp(baja, -1.1f, 0.75f), 0, Mth.lerp(baja, 0.5f, 0.6f), -0.7f, 0.5f, 0.3f, 0, 0);
        tronco(fin, Mth.lerp(baja, -0.22f * sube, 0.55f) + 0.08f * rebote, Mth.lerp(baja, 0.35f * sube, -0.35f), Mth.lerp(baja, -0.06f * sube, 0.08f));
        cadera(e, 0, Mth.lerp(baja, -0.3f * sube, 3.4f + 0.8f * rebote), Mth.lerp(baja, 0.9f * sube, 1.3f));
        pie(1, e * sube, 0.8f, 0, -3.4f, 0);
        pie(0, e * sube, 0.9f, 0.5f * baja, 3.2f, 0.25f * baja);
        cabX += 0.12f * fin * baja;
    }

    private static void calambre(Datos d, float t) {
        float k = Mth.clamp(d.calambre, 0, 1);
        if (k <= 0)
            return;
        float q = Mth.sin(t * 4.1f), r = Mth.sin(t * 5.3f + 1);
        for (int i = 0; i < 2; i++)
            brazo(i, k, -0.45f + 0.07f * (i == 0 ? q : r), -0.5f, 0.12f, -1.5f + 0.1f * r, 1, 0, 0, -0.3f);
        tronco(k, 0.28f + 0.03f * q, 0.05f * r, 0.03f * q);
        hy += 1.6f * k;
        cabX += (0.3f + 0.06f * q) * k;
        cabZ += 0.09f * r * k;
    }

    /** Mientras se junta, flota con los brazos abiertos y la cabeza echada atrás. */
    private static void nace(Datos d, float t) {
        if (d.formado >= 1)
            return;
        float k = suave(Math.min(d.formado * 5, (1 - d.formado) * 4)), s = Mth.sin(t * 0.1f);
        cadera(k, 0, -0.6f + 0.4f * s, 0);
        tronco(k, -0.16f, 0, 0);
        cabX -= 0.5f * k;
        for (int i = 0; i < 2; i++) {
            brazo(i, k, -0.25f + 0.05f * s, 0, 1 + 0.06f * s, -0.45f, 0.05f, 1, 0.9f, 0.5f);
            pie(i, k, 0.7f, 0.8f, i == 0 ? -0.5f : 0.9f, 0.7f);
        }
    }

    // ------------------------------------------------------------------ todo junto

    private static final float[][] ANTES = new float[6][6];

    private static ModelPart parte(HumanoidModel<?> m, int i) {
        return switch (i) {
            case 0 -> m.head;
            case 1 -> m.body;
            case 2 -> m.rightArm;
            case 3 -> m.leftArm;
            case 4 -> m.rightLeg;
            default -> m.leftLeg;
        };
    }

    private static void pon(ModelPart p, float x, float y, float z, float rx, float ry, float rz) {
        p.x = x;
        p.y = y;
        p.z = z;
        p.xRot = rx;
        p.yRot = ry;
        p.zRot = rz;
    }

    /** Coloca el modelo, que ya viene puesto como lo deja el juego, y apunta en la vista lo que se doblan las juntas. */
    public static void poner(HumanoidModel<?> m, Anatomia.Vista v, Datos d) {
        float t = d.tiempo;
        for (int i = 0; i < 6; i++) {
            ModelPart p = parte(m, i);
            float[] a = ANTES[i];
            a[0] = p.x;
            a[1] = p.y;
            a[2] = p.z;
            a[3] = p.xRot;
            a[4] = p.yRot;
            a[5] = p.zRot;
        }
        quieto(d, t);
        anda(d, t);
        aire(d, t);
        agachado(d, t);
        titan(d, t);
        tajo(d);
        tiende(d, t);
        martillo(d);
        calambre(d, t);
        nace(d, t);
        if (d.piernasTiesas)
            hy *= 0.3f;
        float hunde = d.hunde;

        // el tronco gira sobre las caderas
        TRONCO.rotationZYX(bz, by, bx);
        float cx = hx, cy = 12 + hy - hunde, cz = hz;
        V.set(0, 12, 0).rotate(TRONCO);
        float nx = cx - V.x, ny = cy - V.y, nz = cz - V.z;
        pon(m.body, nx, ny, nz, bx, by, bz);
        V.set(0, -0.3f, -0.1f).rotate(TRONCO);
        pon(m.head, nx + V.x, ny + V.y, nz + V.z, d.cabeceo + cabX, d.giro + cabY, bz * 0.4f + cabZ);

        float sube = 0.16f * Mth.sin(t * 0.07f - 0.5f) + 0.4f * suave(d.titan);
        for (int i = 0; i < 2; i++) {
            float[] b = B[i];
            boolean lleva = i == 0 ? d.llevaD : d.llevaI, suyo = lleva && (d.usa || d.tajo > 0);
            ModelPart p = i == 0 ? m.rightArm : m.leftArm;
            V.set((i == 0 ? -5 : 5) * (1 + 0.1f * suave(d.titan)), 2 - sube, 0).rotate(TRONCO);
            float ax = nx + V.x, ay = ny + V.y, az = nz + V.z;
            float fijo = i == 0 ? FIJO[0] : FIJO[1];
            if (lleva && fijo < 0.5f) {
                // con algo en la mano, el brazo va recto para que no se le separe
                float[] a = ANTES[i + 2];
                if (suyo)
                    pon(p, ax, ay, az, a[3], a[4], a[5]);
                else
                    pon(p, ax, ay, az, b[X] * 0.5f - 0.33f + bx * 0.5f, b[Y] * 0.5f, b[Z] * 0.6f);
                b[CODO] = 0;
                b[PUNO] = 0.72f;
                b[ABRE] = b[GIRO] = b[MUNECA] = 0;
                continue;
            }
            // respecto al tronco, menos cuando apunta
            Q.identity().slerp(TRONCO, 1 - fijo).mul(new Quaternionf().rotationZYX(b[Z], b[Y], b[X]));
            Q.getEulerAnglesZYX(V);
            pon(p, ax, ay, az, V.x, V.y, V.z);
            if (d.brazosTiesos)
                b[CODO] = 0;
        }

        for (int i = 0; i < 2; i++) {
            float[] q = P[i];
            float s = i == 0 ? -1 : 1, lx = cx + s * 1.9f * Mth.cos(by * 0.4f), ly = cy, lz = cz - s * 1.9f * Mth.sin(by * 0.4f), tx = q[X] - lx, ty = q[Y] - hunde - ly, tz = q[Z] - lz;
            float abajo = Mth.sqrt(tx * tx + ty * ty), largo = Mth.clamp(Mth.sqrt(abajo * abajo + tz * tz), 2.5f, MUSLO + ESPINILLA - 0.03f), va = (float) Mth.atan2(tz, abajo), muslo, rodilla;
            if (d.piernasTiesas) {
                muslo = va;
                rodilla = 0;
            } else {
                rodilla = Mth.PI - (float) Math.acos(Mth.clamp((MUSLO * MUSLO + ESPINILLA * ESPINILLA - largo * largo) / (2 * MUSLO * ESPINILLA), -1, 1));
                muslo = va - (float) Math.acos(Mth.clamp((MUSLO * MUSLO + largo * largo - ESPINILLA * ESPINILLA) / (2 * MUSLO * largo), -1, 1));
            }
            pon(i == 0 ? m.rightLeg : m.leftLeg, lx, ly, lz, muslo, q[ABRE_PIE] + by * 0.25f, -(float) Mth.atan2(tx, Math.max(0.5f, ty)));
            q[CODO] = Mth.clamp(q[PIE] - muslo - rodilla, -1.1f, 1.2f);
            if (i == 0) {
                v.rodillaD = rodilla;
                v.pieD = q[CODO];
            } else {
                v.rodillaI = rodilla;
                v.pieI = q[CODO];
            }
        }
        v.codoD = B[0][CODO];
        v.codoI = B[1][CODO];
        v.punoD = B[0][PUNO];
        v.punoI = B[1][PUNO];
        v.abreD = B[0][ABRE];
        v.abreI = B[1][ABRE];
        v.giroD = B[0][GIRO];
        v.giroI = B[1][GIRO];
        v.munecaD = B[0][MUNECA];
        v.munecaI = B[1][MUNECA];

        if (d.monta)
            sentado(m, v, d, t);
        else if (d.juego > 0)
            juego(m, v, d, t);
        m.hat.copyFrom(m.head);
    }

    /** Montado: las piernas por delante, dobladas, y las manos sobre las rodillas. */
    private static void sentado(HumanoidModel<?> m, Anatomia.Vista v, Datos d, float t) {
        for (int i = 0; i < 2; i++) {
            float s = i == 0 ? 1 : -1;
            float[] a = ANTES[i + 4];
            pon(i == 0 ? m.rightLeg : m.leftLeg, a[0], 12, 0.1f, -1.42f, s * 0.3f, s * 0.08f);
        }
        float rodilla = d.piernasTiesas ? 0 : 1.3f + 0.05f * Mth.sin(t * 0.05f);
        v.rodillaD = v.rodillaI = rodilla;
        v.pieD = v.pieI = d.piernasTiesas ? 0 : 0.15f;
        if (d.golpe > 0 || d.absorbe > 0 || d.tira > 0)
            return;
        for (int i = 0; i < 2; i++) {
            boolean lleva = i == 0 ? d.llevaD : d.llevaI;
            if (lleva || i == 0 && d.tajo > 0)
                continue;
            ModelPart p = i == 0 ? m.rightArm : m.leftArm;
            p.xRot = -0.55f + 0.02f * Mth.sin(t * 0.07f + i);
            p.zRot = i == 0 ? 0.14f : -0.14f;
            p.yRot = 0;
            if (i == 0)
                v.codoD = d.brazosTiesos ? 0 : -0.5f;
            else
                v.codoI = d.brazosTiesos ? 0 : -0.5f;
        }
    }

    /** Nadando, planeando o dormido manda la postura del juego, con las juntas algo dobladas. */
    private static void juego(HumanoidModel<?> m, Anatomia.Vista v, Datos d, float t) {
        float k = d.juego, p = d.paso * Mth.TWO_PI;
        for (int i = 0; i < 6; i++) {
            ModelPart q = parte(m, i);
            float[] a = ANTES[i];
            pon(q, Mth.lerp(k, q.x, a[0]), Mth.lerp(k, q.y, a[1]), Mth.lerp(k, q.z, a[2]), Mth.lerp(k, q.xRot, a[3]), Mth.lerp(k, q.yRot, a[4]), Mth.lerp(k, q.zRot, a[5]));
        }
        float nada = Mth.clamp(d.ritmo * 2, 0, 1), patada = Mth.sin(t * 0.55f) * nada;
        m.rightLeg.xRot += k * 0.32f * patada;
        m.leftLeg.xRot -= k * 0.32f * patada;
        v.rodillaD = Mth.lerp(k, v.rodillaD, d.piernasTiesas ? 0 : 0.28f + 0.26f * Mth.sin(t * 0.55f - 1.1f) * nada);
        v.rodillaI = Mth.lerp(k, v.rodillaI, d.piernasTiesas ? 0 : 0.28f - 0.26f * Mth.sin(t * 0.55f - 1.1f) * nada);
        v.pieD = Mth.lerp(k, v.pieD, 0.9f);
        v.pieI = Mth.lerp(k, v.pieI, 0.9f);
        if (!d.llevaD)
            v.codoD = Mth.lerp(k, v.codoD, d.brazosTiesos ? 0 : -0.35f);
        if (!d.llevaI)
            v.codoI = Mth.lerp(k, v.codoI, d.brazosTiesos ? 0 : -0.35f);
    }

    // ------------------------------------------------------------------ desde los propios ojos

    /** Cada gesto del brazo derecho visto desde dentro: dónde queda el hombro (derecha, arriba y hacia uno, en bloques), cómo gira el brazo, el codo y la mano. */
    private static final float[] REPOSO = { 0.47f, -0.49f, 0.02f, 0.3f, -1.8f, 0.15f, -0.22f, 0.3f, 0.35f, 0.35f, 0.15f }, TIENDE = { 0.36f, -0.31f, 0.02f, 0.14f, -1.68f, 0, -0.06f, 0.1f, 1, 1.45f, 1.05f }, AGARRA = { 0.4f, -0.32f, 0.02f, 0.28f, -1.7f, 0, -0.06f, 0.12f, 1, 0.6f, 0.1f },
            ARMA = { 0.5f, -0.3f, -0.1f, 0.05f, -2.3f, -0.25f, -0.55f, 0.1f, 0.9f, 0.2f, 0.3f }, CORTA = { 0.3f, -0.4f, -0.12f, 0.95f, -1.68f, 0.7f, -0.1f, 0.3f, 0.6f, 0.3f, 0 }, ALZA = { 0.34f, -0.3f, -0.15f, 0.12f, -2.35f, 0, -0.25f, 0.6f, 0, 0, 0 },
            PEGA = { 0.34f, -0.36f, -0.2f, 0.26f, -1.5f, 0, -0.06f, 0.6f, 0, 0, 0 }, MIRA = { 0.42f, -0.5f, -0.1f, 0.62f, -2.05f, 0.1f, -0.5f, 0.4f, 0.8f, 1.5f, -0.1f };
    private static final float[] G = new float[11];

    private static void gesto(float[] a, float k) {
        for (int i = 0; i < G.length; i++)
            G[i] = Mth.lerp(k, G[i], a[i]);
    }

    /** Coloca el brazo derecho delante de la cámara. El origen de lo que se dibuje después es el hombro. */
    public static void desdeDentro(PoseStack ms, Anatomia.Vista v, Datos d, float equipa) {
        float t = d.tiempo, tira = suave(d.tira), come = suave(d.absorbe);
        System.arraycopy(REPOSO, 0, G, 0, G.length);
        // respira, los dedos no paran quietos y de vez en cuando se mira la palma
        float quieto = 1 - Mth.clamp(d.ritmo * 2, 0, 1), mira = tramo(Mth.sin(t * 0.0052f + 1.2f), 0.955f, 0.975f) * quieto;
        gesto(MIRA, mira);
        G[1] += 0.008f * Mth.sin(t * 0.07f) - 0.02f * d.corre + 0.05f * Mth.clamp(d.sube, -1, 1) * d.aire - 0.12f * d.planta;
        G[4] += 0.02f * Mth.sin(t * 0.07f - 0.6f) + 0.18f * d.corre;
        G[7] += 0.1f * Mth.sin(t * 0.06f) + mira * 0.3f * Mth.sin(t * 0.13f);
        G[8] += 0.35f * d.aire;
        if (d.tajo > 0) {
            float q = d.tajo, arma = tramo(q, 0, 0.15f), corta = tramo(q, 0.13f, 0.48f), fin = 1 - tramo(q, 0.6f, 1);
            gesto(ARMA, arma * fin);
            gesto(CORTA, corta * fin);
            // el juego baja la mano al pegar, hasta que recarga: la garra espera a acabar el tajo
            equipa *= 1 - fin;
        }
        gesto(AGARRA, tira);
        gesto(TIENDE, come);
        float k = Math.max(tira, come);
        G[0] += 0.006f * k * Mth.sin(t * 2.3f);
        G[1] += 0.006f * k * Mth.cos(t * 2.9f);
        G[7] += 0.12f * k * Mth.sin(t * 0.7f);
        if (d.golpe > 0) {
            float g = d.golpe, sube = tramo(g, 0, d.pega - 4), baja = Mth.clamp((g - d.pega + 4) / 4, 0, 1), fin = suave((d.dura - g) / 8);
            gesto(ALZA, sube * fin);
            gesto(PEGA, baja * baja * fin);
            if (baja >= 1)
                G[1] += 0.05f * Mth.sin(g * 2.6f) * (float) Math.exp(-(g - d.pega) * 0.4f);
        }
        ms.translate(G[0], G[1] - 0.62f * equipa, G[2]);
        ms.scale(-1, -1, 1);
        ms.mulPose(Axis.YP.rotation(-G[3]));
        ms.mulPose(Axis.XP.rotation(G[4]));
        ms.mulPose(Axis.YP.rotation(G[5]));
        v.codoD = d.brazosTiesos ? 0 : G[6];
        v.punoD = G[7];
        v.abreD = G[8];
        v.giroD = G[9];
        v.munecaD = G[10];
        v.cerca = true;
    }
}
