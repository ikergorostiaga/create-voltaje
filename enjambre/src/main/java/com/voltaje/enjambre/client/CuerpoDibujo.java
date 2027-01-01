package com.voltaje.enjambre.client;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.voltaje.enjambre.ser.Ataque;
import com.voltaje.enjambre.ser.Cuerpo;
import com.voltaje.enjambre.ser.Habilidad;
import com.voltaje.enjambre.ser.Materia;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

/**
 * El cuerpo de nanites: cientos de piezas colgadas de un cuerpo humano, que respiran, se recolocan y saltan con los golpes, con la luz del núcleo saliendo
 * por las rendijas. Las medidas van en píxeles del modelo (16 por bloque), con la vertical hacia abajo.
 */
public final class CuerpoDibujo {

    public enum Miembro {
        CABEZA(-4, -8, -4, 8, 8, 8, 24), CUERPO(-4, 0, -2, 8, 12, 4, 12), BRAZO_D(-3, -2, -2, 4, 12, 4, 22), BRAZO_I(-1, -2, -2, 4, 12, 4, 22), PIERNA_D(-2, 0, -2, 4, 12, 4, 12), PIERNA_I(-2, 0, -2, 4, 12, 4, 12);

        final float x, y, z, w, h, d;
        /** Lo alto que cuelga del suelo, para saber cuándo le llegan las piezas. */
        final float alto;

        Miembro(float x, float y, float z, float w, float h, float d, float alto) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.w = w;
            this.h = h;
            this.d = d;
            this.alto = alto;
        }

        boolean brazo() {
            return this == BRAZO_D || this == BRAZO_I;
        }

        boolean pierna() {
            return this == PIERNA_D || this == PIERNA_I;
        }

        float cx() {
            return x + w / 2;
        }

        float cz() {
            return z + d / 2;
        }
    }

    /** Una pieza de la piel: su sitio, hacia dónde mira y su número, del que sale todo lo demás. */
    private record Celula(float x, float y, float z, float nx, float ny, float nz, int n) {
    }

    private static final Map<Miembro, List<Celula>> PIEL = new EnumMap<>(Miembro.class);

    static {
        int n = 0;
        for (Miembro m : Miembro.values()) {
            List<Celula> l = new ArrayList<>();
            int a = Math.round(m.w / 2), b = Math.round(m.h / 2), c = Math.round(m.d / 2);
            for (int j = 0; j < b; j++)
                for (int i = 0; i < a; i++)
                    for (int k = 0; k < c; k++) {
                        boolean borde = i == 0 || i == a - 1 || k == 0 || k == c - 1 || j == 0 || j == b - 1;
                        if (!borde)
                            continue;
                        float x = m.x + 1 + i * 2, y = m.y + 1 + j * 2, z = m.z + 1 + k * 2;
                        float nx = i == 0 ? -1 : i == a - 1 ? 1 : 0, nz = k == 0 ? -1 : k == c - 1 ? 1 : 0, ny = nx == 0 && nz == 0 ? j == 0 ? -1 : 1 : 0, t = Mth.sqrt(nx * nx + ny * ny + nz * nz);
                        // el hueco del núcleo, en el pecho, y la ranura de los ojos
                        if (m == Miembro.CUERPO && k == 0 && (j == 1 || j == 2) && (i == 1 || i == 2))
                            continue;
                        l.add(new Celula(x, y, z, nx / t, ny / t, nz / t, n++));
                    }
            PIEL.put(m, l);
        }
    }

    /** Todo lo que hace falta para dibujar un cuerpo. */
    public static final class Vista {
        public int color = Cuerpo.COLORES[0], tono = 0, vistas = 0, filo = 0, pinchos = 0, denso = 0;
        public float masa = 100, formado = 1, tiempo = 0, dolor = 0, come = 0, martillo = 0, corta = 0, pulso = 0;
        /** Lo que empuja el tentáculo desde el brazo. */
        public float tira = 0;
        /** De 0 a 1, lo que se ha hecho titán. */
        public float titan = 0;
        public boolean furia = false;
        /** La materia que le cubre, la de antes, y por dónde va el cambio (de 0 a 1, del pecho a las puntas). */
        public Materia piel, pielAntes;
        public float muda = 1;

        public static Vista de(Cuerpo c, LivingEntity e, float pt) {
            Vista v = new Vista();
            v.color = c.color;
            v.tono = c.tono;
            v.vistas = c.vistas;
            v.filo = c.nivel(Habilidad.FILO);
            v.pinchos = c.nivel(Habilidad.PINCHOS);
            v.denso = c.nivel(Habilidad.DENSIDAD);
            v.masa = Mth.lerp(pt, c.veAntes, c.ve);
            v.formado = c.formado(pt);
            v.tiempo = e.tickCount + pt + e.getId() % 97 * 13;
            v.dolor = e.hurtTime > 0 ? Mth.clamp((e.hurtTime - pt) / 10f, 0, 1) : 0;
            v.come = Mth.lerp(pt, c.brazoAntes, c.brazo);
            v.tira = Mth.lerp(pt, c.tiraAntes, c.tira);
            v.pulso = Mth.lerp(pt, c.pulsoAntes, c.pulso);
            v.martillo = martillo(c, pt);
            v.corta = v.filo > 0 && e.getMainHandItem().isEmpty() ? Mth.sin(Mth.clamp(e.getAttackAnim(pt) * 1.15f, 0, 1) * Mth.PI) : 0;
            v.piel = c.piel();
            v.pielAntes = c.pielAntes < 0 ? null : Materia.TODAS[c.pielAntes % Materia.TODAS.length];
            v.muda = Mth.clamp((c.muda + pt) / 16, 0, 1);
            v.titan = Mth.lerp(pt, c.giganteAntes, c.gigante);
            v.furia = c.golpe > 0 || c.presa >= 0 || e.swinging || c.titan;
            return v;
        }
    }

    private CuerpoDibujo() {
    }

    /** De 0 a 1, lo que se ha convertido el brazo en martillo. */
    static float martillo(Cuerpo c, float pt) {
        if (c.golpe <= 0)
            return 0;
        float t = c.golpe + pt;
        return Mth.clamp(Math.min(t / 8f, (Cuerpo.GOLPE - t) / 6f), 0, 1);
    }

    static ModelPart parte(HumanoidModel<?> m, Miembro de) {
        return switch (de) {
            case CABEZA -> m.head;
            case CUERPO -> m.body;
            case BRAZO_D -> m.rightArm;
            case BRAZO_I -> m.leftArm;
            case PIERNA_D -> m.rightLeg;
            case PIERNA_I -> m.leftLeg;
        };
    }

    // ------------------------------------------------------------------ la forma

    /** Lo ancho que es a cada altura: cintura fina, antebrazos gordos y un cráneo que se afila hacia la barbilla. */
    private static float ancho(Miembro m, float y) {
        return switch (m) {
            case CABEZA -> y < -5 ? 0.98f : Mth.lerp((y + 5) / 5, 0.98f, 0.62f);
            case CUERPO -> y < 7 ? Mth.lerp(y / 7, 1.14f, 0.7f) : Mth.lerp((y - 7) / 5, 0.7f, 0.96f);
            case BRAZO_D, BRAZO_I -> y < 3 ? Mth.lerp((y + 2) / 5, 1.08f, 0.76f) : y < 7 ? Mth.lerp((y - 3) / 4, 0.76f, 1.12f) : Mth.lerp((y - 7) / 3, 1.12f, 0.84f);
            default -> y < 5 ? Mth.lerp(y / 5, 1.05f, 0.78f) : y < 8 ? Mth.lerp((y - 5) / 3, 0.78f, 0.98f) : Mth.lerp((y - 8) / 4, 0.98f, 0.82f);
        };
    }

    /** El cráneo, echado hacia atrás por arriba. */
    private static float atras(Miembro m, float y, float z) {
        return m == Miembro.CABEZA ? Math.max(0, -y - 3) * 0.28f * (z > 0 ? 1 : 0.25f) + Math.max(0, y + 3) * -0.12f : 0;
    }

    private static int metal(Vista v, int n) {
        // los adornos también cogen algo del color de la piel
        int t = v.piel == null ? Cuerpo.TONOS[v.tono] : Celulas.entre(Cuerpo.TONOS[v.tono], v.piel.color, 0.55f * v.muda);
        float k = 0.72f + 0.28f * Celulas.azar(n, 5);
        return Celulas.mezcla(t, k);
    }

    // ------------------------------------------------------------------ el cuerpo entero

    public static void dibujar(PoseStack ms, MultiBufferSource b, int luz, int tinte, HumanoidModel<?> m, Vista v) {
        for (Miembro x : Miembro.values()) {
            ms.pushPose();
            parte(m, x).translateAndRotate(ms);
            miembro(ms, b, luz, tinte, x, v);
            ms.popPose();
        }
    }

    /** Un miembro suelto, ya colocado. */
    public static void miembro(PoseStack ms, MultiBufferSource b, int luz, int tinte, Miembro m, Vista v) {
        ms.pushPose();
        ms.scale(1 / 16f, 1 / 16f, 1 / 16f);
        PoseStack.Pose p = ms.last();
        VertexConsumer vc = b.getBuffer(Celulas.tipo());
        dentro(vc, p, m, v);
        piel(vc, p, luz, tinte, m, v);
        hormigas(vc, p, luz, tinte, m, v);
        if (v.formado > 0.8f)
            adornos(vc, p, luz, tinte, m, v, Mth.clamp((v.formado - 0.8f) * 5, 0, 1));
        if (v.titan > 0.02f)
            titan(vc, p, luz, tinte, m, v, v.titan * v.titan * (3 - 2 * v.titan));
        if (m == Miembro.BRAZO_D && v.martillo > 0.01f)
            martillo(vc, p, luz, tinte, v);
        if (m == Miembro.BRAZO_D && v.corta > 0.02f && v.martillo <= 0)
            hoja(vc, p, luz, v);
        ms.popPose();
    }

    /** Lo que lleva de camino una pieza: de 0 (en el suelo, dando vueltas) a 1 (en su sitio). */
    private static float llega(Miembro m, Vista v, float y, int n) {
        if (v.formado >= 1)
            return 1;
        float h = (m.alto - y) / 32;
        float k = Mth.clamp(v.formado * 1.75f - h * 0.55f - Celulas.azar(n, 4) * 0.2f, 0, 1);
        return k * k * (3 - 2 * k);
    }

    /** La luz de dentro, que late desde el pecho hacia las puntas. */
    private static void dentro(VertexConsumer vc, PoseStack.Pose p, Miembro m, Vista v) {
        int capas = Math.round(m.h / 2);
        float lejos = m == Miembro.CUERPO ? 0 : m == Miembro.CABEZA ? 6 : m.brazo() ? 7 : 14;
        for (int j = 0; j < capas; j++) {
            float y = m.y + 1 + j * 2, k = llega(m, v, y, j);
            if (k < 0.9f)
                continue;
            float a = ancho(m, y), d = lejos + (m == Miembro.CABEZA ? -y : Math.abs(y - 3)), late = 0.5f + 0.5f * Mth.sin(v.tiempo * 0.11f - d * 0.28f);
            float k2 = 0.3f + 0.34f * late * late + 0.4f * v.pulso + 0.3f * v.dolor;
            Celulas.caja(vc, p, m.cx() * 1, y, m.cz() + atras(m, y, 1) * 0.5f, (m.w / 2 - 1.05f) * a, 1.02f, (m.d / 2 - 1.05f) * a, 0, 0, Celulas.LUZ + j % 4, Celulas.mezcla(v.color, k2), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        }
    }

    /** Cuánto le ha llegado el cambio de piel a esa altura: por debajo de 0, nada; cerca de 0, está cambiando. */
    private static float mudado(Miembro m, Vista v, float y, int n) {
        if (v.muda >= 1)
            return 1;
        float lejos = m == Miembro.CUERPO ? Math.abs(y - 4) : m == Miembro.CABEZA ? 6 - y : m.brazo() ? 6 + Math.abs(y) : 9 + y;
        return v.muda * 1.5f - lejos / 20 - 0.14f * Celulas.azar(n, 8);
    }

    /** Las piezas que dan luz propia con cada piel, y el color de esa luz. */
    private static float brilla(Materia m) {
        return switch (m) {
            case FUEGO -> 0.34f;
            case REDSTONE, ENDER -> 0.17f;
            case CRISTAL -> 0.13f;
            case DIAMANTE, ALEACION -> 0.08f;
            default -> 0.03f;
        };
    }

    private static void piel(VertexConsumer vc, PoseStack.Pose p, int luz, int tinte, Miembro m, Vista v) {
        float t = v.tiempo, hay = (v.piel == null ? 0.46f : 0.8f) + v.masa / 150;
        int sabe = Integer.bitCount(v.vistas);
        for (Celula c : PIEL.get(m)) {
            float r = Celulas.azar(c.n, 1);
            if (Celulas.azar(c.n, 3) > hay)
                continue;
            float k = llega(m, v, c.y, c.n), a = ancho(m, c.y);
            float x = m.cx() + (c.x - m.cx()) * a, y = c.y, z = m.cz() + (c.z - m.cz()) * a + atras(m, c.y, c.z);
            // respira, y de vez en cuando una pieza se asoma y vuelve a entrar
            float asoma = Mth.sin(t * 0.045f + r * 40), sale = -0.12f + 0.2f * Mth.sin(t * 0.08f + c.y * 0.55f + r * 2) + (asoma > 0.9f ? (asoma - 0.9f) * 9 : 0) + v.dolor * v.dolor * r * 3.2f + v.pulso * 0.5f * r;
            if (m == Miembro.BRAZO_D && c.y > 3)
                sale += v.come * (0.5f + 0.7f * Mth.sin(t * 0.9f - c.y * 0.9f + r * 3)) + v.tira * 0.8f * r;
            // la ranura de los ojos queda hundida
            if (m == Miembro.CABEZA && c.nz < -0.5f && c.y > -6 && c.y < -4)
                sale = -1.15f;
            x += c.nx * sale;
            y += c.ny * sale;
            z += c.nz * sale;
            float lado = 1.86f - 0.16f * r, gira = 0, cabecea = 0, mud = mudado(m, v, c.y, c.n);
            Materia cubre = mud > 0 ? v.piel : v.pielAntes;
            if (cubre == Materia.SLIME) {
                float tiembla = 0.35f * Mth.sin(t * 0.22f + c.y * 0.8f + r * 3);
                x += c.nx * tiembla;
                z += c.nz * tiembla;
                lado = 2.05f;
            } else if (cubre == Materia.OBSIDIANA || cubre == Materia.ACERO || cubre == Materia.NETHERITA || cubre == Materia.PIEDRA)
                lado = 2.06f - 0.12f * r;
            if (Math.abs(mud) < 0.09f && v.muda < 1) {
                x += c.nx * 0.7f;
                y += c.ny * 0.7f;
                z += c.nz * 0.7f;
                gira = (r - 0.5f) * 3;
            }
            if (k < 1) {
                float f = 1 - k, an = r * Mth.TWO_PI + f * 7 + t * 0.12f, lejos = (10 + 14 * Celulas.azar(c.n, 2)) * f;
                x += Mth.cos(an) * lejos;
                z += Mth.sin(an) * lejos;
                y += (m.alto - c.y) * f * (0.96f - 0.3f * Celulas.azar(c.n, 6) * Mth.sin(an * 0.5f));
                gira = f * 9 * r;
                cabecea = f * 7 * (r - 0.5f);
                lado *= 0.62f + 0.38f * k;
            } else if (v.dolor > 0.05f) {
                gira = v.dolor * (r - 0.5f) * 1.6f;
                cabecea = v.dolor * (Celulas.azar(c.n, 2) - 0.5f) * 1.6f;
            }
            int ficha = Celulas.METAL + (int) (r * 7.99f), color = metal(v, c.n), l = luz;
            float quien = Celulas.azar(c.n, 7);
            if (Math.abs(mud) < 0.09f && v.muda < 1) {
                ficha = Celulas.LUZ + 4;
                color = Celulas.entre(v.piel == null ? v.color : v.piel.color, 0xFFFFFF, 0.5f);
                l = LightTexture.FULL_BRIGHT;
            } else if (cubre != null) {
                boolean luce = quien < brilla(cubre);
                ficha = (luce ? Celulas.LUZ : Celulas.CLARO) + c.n % (luce ? 4 : 8);
                int base = cubre == Materia.CARBON ? 0x2C2C34 : cubre == Materia.OBSIDIANA ? 0x3A2468 : cubre == Materia.PIEDRA ? 0x84848C : cubre.color;
                if (luce) {
                    color = Celulas.mezcla(cubre == Materia.FUEGO ? r > 0.5f ? 0xFFD060 : 0xFF7020 : Celulas.entre(base, 0xFFFFFF, 0.25f), 0.7f + 0.3f * Mth.sin(t * (cubre == Materia.FUEGO ? 0.5f : 0.15f) + r * 20));
                    l = LightTexture.FULL_BRIGHT;
                } else
                    color = Celulas.mezcla(cubre == Materia.FUEGO ? 0x5A2A18 : base, 0.68f + 0.32f * Celulas.azar(c.n, 5));
            } else if (sabe > 0 && quien < 0.01f * sabe + 0.03f) {
                // un trozo de algo que se comió
                ficha = Celulas.CLARO + c.n % 8;
                color = Celulas.mezcla(materia(v.vistas, c.n % sabe).color, 0.95f);
            } else if (Celulas.azar(c.n, 9) > 0.965f) {
                ficha = Celulas.LUZ + c.n % 4;
                color = Celulas.mezcla(v.color, 0.75f + 0.25f * Mth.sin(t * 0.2f + r * 9));
                l = LightTexture.FULL_BRIGHT;
            }
            Celulas.caja(vc, p, x, y, z, lado / 2, lado / 2, lado / 2, gira, cabecea, ficha, color, l, tinte);
        }
    }

    private static Materia materia(int vistas, int n) {
        for (Materia m : Materia.TODAS)
            if ((vistas & m.bit()) != 0 && n-- == 0)
                return m;
        return Materia.ALEACION;
    }

    /** Las piezas sueltas que corren por encima de las demás. */
    private static void hormigas(VertexConsumer vc, PoseStack.Pose p, int luz, int tinte, Miembro m, Vista v) {
        if (v.formado < 0.75f)
            return;
        int cuantas = Math.round((m == Miembro.CUERPO ? 22 : m == Miembro.CABEZA ? 12 : 11) * Mth.clamp(0.4f + v.masa / 160, 0.4f, 1.5f) * (1 + 1.6f * v.titan));
        float prisa = m == Miembro.BRAZO_D ? 1 + 3 * v.come : 1;
        for (int i = 0; i < cuantas; i++) {
            int n = 1000 + m.ordinal() * 100 + i;
            float r = Celulas.azar(n, 1), q = Mth.frac(v.tiempo * (0.006f + 0.012f * r) * prisa + Celulas.azar(n, 2));
            // unas suben y otras bajan, por cualquiera de los cuatro lados
            float y = m.y + 0.5f + (m.h - 1) * (r < 0.5f || v.come > 0.2f ? q : 1 - q), a = ancho(m, y), s = (Celulas.azar(n, 3) + 0.12f * Mth.sin(v.tiempo * 0.04f + r * 20)) * 2 - 1, hx = m.w / 2 * a, hz = m.d / 2 * a, x, z;
            int cara = n % 4;
            if (cara == 0) {
                x = -hx;
                z = s * hz;
            } else if (cara == 1) {
                x = hx;
                z = s * hz;
            } else {
                z = cara == 2 ? -hz : hz;
                x = s * hx;
            }
            if (m == Miembro.CABEZA && cara == 2 && y > -6.4f && y < -3.6f)
                continue;
            float l = (0.62f + 0.5f * Celulas.azar(n, 5)) * Mth.clamp(Math.min(q, 1 - q) * 9, 0, 1) * (1 - 0.35f * v.titan);
            boolean brilla = Celulas.azar(n, 6) > 0.72f;
            Celulas.caja(vc, p, m.cx() + x, y, m.cz() + z + atras(m, y, z), l / 2, l / 2, l / 2, v.tiempo * 0.03f * (r - 0.5f), 0, brilla ? Celulas.LUZ + n % 4 : Celulas.METAL + n % 8, brilla ? Celulas.mezcla(v.color, 0.9f) : metal(v, n),
                    brilla ? LightTexture.FULL_BRIGHT : luz, tinte);
        }
    }

    /** Los cristales que le crecen con la piel de cristal o de diamante, y las brasas de la de fuego. */
    private static void cristales(VertexConsumer vc, PoseStack.Pose p, int luz, int tinte, Miembro m, Vista v, float k) {
        if (v.piel != Materia.CRISTAL && v.piel != Materia.DIAMANTE || m.pierna())
            return;
        k *= Mth.clamp(v.muda * 2 - 1, 0, 1);
        if (k <= 0.02f)
            return;
        float s = m == Miembro.BRAZO_D ? -1 : 1;
        int cuantos = m == Miembro.CUERPO ? 6 : 4;
        for (int i = 0; i < cuantos; i++) {
            int n = 700 + m.ordinal() * 20 + i;
            float r = Celulas.azar(n, 1), q = Celulas.azar(n, 2), h = (1.3f + 1.9f * r) * k, x, y, z, gira = (q - 0.5f) * 1.6f, cae;
            if (m == Miembro.CUERPO) {
                x = (i % 2 == 0 ? -1 : 1) * (1 + 1.8f * q);
                y = 0.5f + i * 1.3f;
                z = 2.3f;
                cae = -2.1f + 0.5f * r;
            } else if (m == Miembro.CABEZA) {
                x = (q - 0.5f) * 6;
                y = -8;
                z = 1 + 2 * r;
                cae = -0.5f;
            } else {
                x = m.cx() + s * (1.6f + 0.6f * r);
                y = -2.2f + i * 2.4f;
                z = (q - 0.5f) * 2;
                gira = s * 1.57f;
                cae = -0.9f;
            }
            Celulas.caja(vc, p, x, y, z, 0.55f, h, 0.55f, gira, cae, Celulas.CLARO + i, Celulas.entre(v.piel.color, 0xFFFFFF, 0.2f + 0.3f * q), luz, tinte);
            Celulas.caja(vc, p, x, y, z, 0.24f, h * 1.25f, 0.24f, gira, cae, Celulas.LUZ + 4, Celulas.entre(v.piel.color, 0xFFFFFF, 0.5f), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        }
    }

    // ------------------------------------------------------------------ cuando no tiene cuerpo

    /** El charco: piezas planas que hacen olas, con los ojos asomando por delante. Con el origen en el suelo y en bloques. */
    public static void charco(PoseStack ms, MultiBufferSource b, int luz, Vista v, float k, float talla, float mira, float vx, float vz) {
        if (k <= 0.02f)
            return;
        PoseStack.Pose p = ms.last();
        VertexConsumer vc = b.getBuffer(Celulas.tipo());
        float t = v.tiempo, ancho = 0.72f * k * talla;
        for (int i = 0; i < 120; i++) {
            float r = Mth.sqrt(Celulas.azar(i, 1)), a = Celulas.azar(i, 2) * Mth.TWO_PI + t * 0.012f * (Celulas.azar(i, 6) - 0.5f) * 6, cola = Celulas.azar(i, 3) * 2.6f * r;
            float x = Mth.sin(a) * r * ancho * (1 + 0.1f * Mth.sin(t * 0.17f + a * 3)) - vx * cola, z = Mth.cos(a) * r * ancho * (1 + 0.1f * Mth.cos(t * 0.13f + a * 2)) - vz * cola;
            float y = 0.03f + 0.13f * (1 - r * r) * talla + 0.03f * Mth.sin(t * 0.25f - r * 7 + i), s = (0.085f + 0.05f * Celulas.azar(i, 4)) * talla, f = Math.min(1, Celulas.fina(p, x, y, z) * 2.6f);
            boolean luce = i % 9 == 0;
            Materia m = v.piel;
            int color = luce ? Celulas.mezcla(v.color, 0.7f + 0.3f * Mth.sin(t * 0.2f + i)) : m != null ? Celulas.mezcla(m.color, 0.7f + 0.3f * Celulas.azar(i, 5)) : metal(v, i);
            Celulas.caja(vc, p, x, y, z, s * 0.62f * f, (0.035f + 0.02f * Celulas.azar(i, 7)) * f, s * 0.62f * f, a + t * 0.01f, 0.25f * Mth.sin(t * 0.2f + i), (luce ? Celulas.LUZ : m != null ? Celulas.CLARO : Celulas.METAL) + i % (luce ? 4 : 8), color, luce ? LightTexture.FULL_BRIGHT : luz,
                    OverlayTexture.NO_OVERLAY);
        }
        // los ojos, que miran hacia donde va
        float sx = -Mth.sin(mira), sz = Mth.cos(mira), parpadea = Mth.sin(t * 0.021f) > 0.985f ? 0.2f : 1;
        float cerca = Math.min(1, Celulas.fina(p, sx * 0.34f, 0.17f, sz * 0.34f) * 3);
        for (int i = -1; i <= 1; i += 2)
            Celulas.caja(vc, p, sx * 0.34f * k * talla + sz * 0.13f * i * talla, 0.17f * talla + 0.02f * Mth.sin(t * 0.1f), sz * 0.34f * k * talla - sx * 0.13f * i * talla, 0.07f * talla * cerca, 0.035f * parpadea * talla * cerca, 0.05f * talla * cerca, -mira, 0, Celulas.LUZ + 4,
                    Celulas.entre(v.color, 0xFFFFFF, 0.55f), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        ms.pushPose();
        ms.translate(0, 0.1, 0);
        LuzEnjambre.cruz(b.getBuffer(LuzEnjambre.BRILLO), ms.last().pose(), 0.4f * k * talla, (v.color >> 16 & 255) / 255f, (v.color >> 8 & 255) / 255f, (v.color & 255) / 255f, 0.35f * cerca);
        ms.popPose();
    }

    /** El núcleo solo: un cubo de luz que rueda, con las pocas piezas que le quedan dando vueltas. */
    public static void nucleo(PoseStack ms, MultiBufferSource b, int luz, Vista v, float rueda, float mira) {
        PoseStack.Pose p = ms.last();
        VertexConsumer vc = b.getBuffer(Celulas.tipo());
        float t = v.tiempo, late = 1 + 0.16f * Mth.sin(t * 0.35f), y = 0.2f + 0.03f * Mth.sin(t * 0.2f);
        Celulas.caja(vc, p, 0, y, 0, 0.11f * late, 0.11f * late, 0.11f * late, -mira, rueda, Celulas.LUZ + 4, Celulas.entre(v.color, 0xFFFFFF, 0.6f), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        for (int i = 0; i < 14; i++) {
            float a = i * 2.4f + t * (0.09f + 0.05f * Celulas.azar(i, 1)), r = 0.2f + 0.07f * Celulas.azar(i, 2), h = y + 0.13f * Mth.sin(a * 0.7f + i);
            Celulas.caja(vc, p, Mth.cos(a) * r, h, Mth.sin(a) * r, 0.03f, 0.03f, 0.03f, a, i, Celulas.METAL + i % 8, metal(v, i), luz, OverlayTexture.NO_OVERLAY);
        }
        ms.pushPose();
        ms.translate(0, y, 0);
        LuzEnjambre.cruz(b.getBuffer(LuzEnjambre.BRILLO), ms.last().pose(), 0.55f * late, (v.color >> 16 & 255) / 255f, (v.color >> 8 & 255) / 255f, (v.color & 255) / 255f, 0.8f);
        ms.popPose();
    }

    private static void pieza(VertexConsumer vc, PoseStack.Pose p, float x, float y, float z, float hx, float hy, float hz, float gira, float cabecea, int n, int color, int luz, int tinte) {
        Celulas.caja(vc, p, x, y, z, hx, hy, hz, gira, cabecea, Celulas.METAL + n % 8, color, luz, tinte);
    }

    /** La cresta, los ojos, los hombros, las garras y el núcleo. Con más densidad, más placas. */
    private static void adornos(VertexConsumer vc, PoseStack.Pose p, int luz, int tinte, Miembro m, Vista v, float k) {
        float t = v.tiempo, flota = Mth.sin(t * 0.07f) * 0.25f;
        int brillo = LightTexture.FULL_BRIGHT, nada = OverlayTexture.NO_OVERLAY;
        cristales(vc, p, luz, tinte, m, v, k);
        switch (m) {
            case CABEZA -> {
                // cuatro ojos: dos grandes y dos pequeños, que parpadean y se afilan cuando ataca
                float cierra = Mth.sin(t * 0.021f) > 0.985f || Mth.sin(t * 0.033f + 2) > 0.994f ? 0.12f : 1, fiero = v.furia ? 0.72f : 1;
                int claro = Celulas.entre(v.color, 0xFFFFFF, 0.55f);
                for (int s = -1; s <= 1; s += 2) {
                    Celulas.caja(vc, p, s * 1.95f, -5, -3.62f, 1.15f * k, 0.52f * cierra * fiero * k, 0.3f, s * -0.22f, 0, Celulas.LUZ + 4, claro, brillo, nada);
                    Celulas.caja(vc, p, s * 2.95f, -6.9f, -3.98f, 0.42f * k, 0.34f * cierra * k, 0.25f, s * -0.3f, 0, Celulas.LUZ + 4, Celulas.mezcla(v.color, 1), brillo, nada);
                }
                for (int i = -2; i <= 2; i++) {
                    float h = (1.9f - 0.3f * Math.abs(i) + 0.1f * v.denso) * k;
                    pieza(vc, p, i * (1.35f + 0.12f * h), -8.6f - h * 0.35f + flota * (i % 2 == 0 ? 1 : -1), 2.2f + 0.3f * Math.abs(i) + h * 0.6f, 0.45f, h, 0.75f, i * 0.16f, -1.02f, i + 5, metal(v, 40 + i), luz, tinte);
                    Celulas.caja(vc, p, i * (1.35f + 0.12f * h) + i * 0.16f * h * 0.9f, -8.7f - h * 0.95f + flota * (i % 2 == 0 ? 1 : -1), 2.3f + 0.3f * Math.abs(i) + h * 1.6f, 0.22f, 0.34f * h, 0.26f, i * 0.16f, -1.02f, Celulas.LUZ + 1, Celulas.mezcla(v.color, 0.85f), brillo, nada);
                }
            }
            case CUERPO -> {
                // el núcleo: un cubo de luz de canto, con su anillo
                float late = 1 + 0.12f * Mth.sin(t * 0.22f) + 0.5f * v.pulso;
                Celulas.caja(vc, p, 0, 4, -1.75f, 0.95f * k * late, 0.95f * k * late, 0.95f * k * late, t * 0.06f, 0.78f, Celulas.LUZ + 4, Celulas.entre(v.color, 0xFFFFFF, 0.6f), brillo, nada);
                for (int i = 0; i < 8; i++) {
                    float a = i * Mth.TWO_PI / 8 + t * 0.03f;
                    pieza(vc, p, Mth.cos(a) * 2.35f, 4 + Mth.sin(a) * 2.35f, -2.5f - 0.15f * Mth.sin(t * 0.1f + i * 2), 0.42f, 0.42f, 0.3f, 0, 0, i, metal(v, 60 + i), luz, tinte);
                }
                // las placas de la espalda
                for (int i = 0; i < 3 + Math.min(2, v.denso / 2); i++)
                    pieza(vc, p, 0, 1.2f + i * 2.3f, 2.9f + 0.3f * Mth.sin(t * 0.06f + i), 0.7f - 0.07f * i, 1.25f - 0.12f * i, 1.1f * k, 0, 0.75f, i + 2, metal(v, 70 + i), luz, tinte);
            }
            case BRAZO_D, BRAZO_I -> {
                float s = m == Miembro.BRAZO_D ? -1 : 1, cx = m.cx();
                // hombrera: una placa flotando, y otra más por cada dos de densidad
                for (int i = 0; i <= Math.min(2, v.denso / 2); i++)
                    pieza(vc, p, cx + s * (2.3f + i * 0.75f), -2.5f + i * 1.5f + flota * 0.7f, 0, 0.45f, (1.7f - 0.2f * i) * k, 2.3f - 0.35f * i, 0, 0, i + 1, metal(v, 80 + i), luz, tinte);
                // púas del antebrazo si sabe hacer pinchos
                for (int i = 0; i < v.pinchos + (v.filo > 0 ? 1 : 0); i++)
                    pieza(vc, p, cx + s * 2.3f, 4.4f + i * 1.9f, 1.4f, 0.3f, 1.15f * k, 0.5f, 0, 0.7f, i, metal(v, 90 + i), luz, tinte);
                if (m == Miembro.BRAZO_D && v.martillo > 0.3f)
                    return;
                // tres garras, que se abren al absorber
                float abre = m == Miembro.BRAZO_D ? v.come + v.tira * 0.5f : 0;
                for (int i = 0; i < 3; i++) {
                    float a = (i - 1) * 0.95f + (abre > 0 ? Mth.sin(t * 0.5f + i * 2) * 0.1f * abre : 0), x = Mth.sin(a) * (1.1f + 1.3f * abre), z = -Mth.cos(a) * (0.9f + 1.4f * abre) + 0.5f;
                    pieza(vc, p, cx + x, 10.6f + 0.5f * k, z, 0.38f, 1.25f * k + 0.1f * v.filo, 0.42f, -a, -0.25f - 0.5f * abre, i, metal(v, 100 + i), luz, tinte);
                }
                if (abre > 0.05f)
                    Celulas.caja(vc, p, cx, 10.4f, -0.2f, 0.9f * abre, 0.4f * abre, 0.9f * abre, t * 0.2f, 0, Celulas.LUZ + 4, Celulas.entre(v.color, 0xFFFFFF, 0.5f), brillo, nada);
            }
            default -> {
                // rodillera y talón
                pieza(vc, p, 0, 5.2f + flota * 0.4f, -2.15f, 1.15f, 1.3f * k, 0.5f, 0, 0.1f, 3, metal(v, 110), luz, tinte);
                pieza(vc, p, 0, 10.9f, -2.3f, 1.35f, 0.8f, 0.9f * k, 0, 0, 5, metal(v, 111), luz, tinte);
                pieza(vc, p, 0, 9.6f, 2.1f, 0.4f, 1.5f * k, 0.5f, 0, -0.35f, 6, metal(v, 112), luz, tinte);
            }
        }
    }

    /** Una pieza alargada de un punto a otro, en píxeles. */
    private static void palo(VertexConsumer vc, PoseStack.Pose p, float ax, float ay, float az, float bx, float by, float bz, float gordo, float plano, int n, int color, int luz, int tinte) {
        Celulas.palo(vc, p, ax, ay, az, bx, by, bz, gordo, plano, n, color, luz, tinte);
    }

    /** Lo que le crece al titán: cuernos, hombreras con púas, una fila de cuchillas por la espalda, puños de piedra de molino y grietas de luz. */
    private static void titan(VertexConsumer vc, PoseStack.Pose p, int luz, int tinte, Miembro m, Vista v, float k) {
        float t = v.tiempo, late = 0.6f + 0.4f * Mth.sin(t * 0.12f);
        int brillo = LightTexture.FULL_BRIGHT, nada = OverlayTexture.NO_OVERLAY, fuego = Celulas.mezcla(Celulas.entre(v.color, 0xFFFFFF, 0.25f * late), 0.7f + 0.3f * late);
        switch (m) {
            case CABEZA -> {
                for (int s = -1; s <= 1; s += 2)
                    for (int i = 0; i < 3; i++) {
                        float x = s * (1.6f + 1.1f * i), y = -7.6f + 0.9f * i, l = (4.6f - 1.1f * i) * k;
                        palo(vc, p, x, y, 0.2f + i, x + s * l * 0.45f, y - l * 0.75f, 1.2f + i + l * 0.4f, 1.1f - 0.2f * i, 1.2f - 0.2f * i, i + 2, metal(v, 400 + i), luz, tinte);
                        palo(vc, p, x + s * l * 0.45f, y - l * 0.75f, 1.2f + i + l * 0.4f, x + s * l * 0.55f, y - l * 1.35f, 0.4f + i + l * 0.2f, 0.6f, 0.7f, Celulas.CLARO + i, 0xFFC8D0DA, luz, tinte);
                    }
                // la mandíbula
                for (int i = -2; i <= 2; i++)
                    palo(vc, p, i * 1.1f, -0.6f, -3.3f, i * 0.95f, 1.1f * k - 0.3f * Math.abs(i), -4.3f, 0.7f, 0.8f, Celulas.CLARO + i + 2, 0xFFC8D0DA, luz, tinte);
            }
            case CUERPO -> {
                for (int i = 0; i < 6; i++) {
                    float y = 0.2f + i * 1.9f, l = (5 - Math.abs(i - 1.5f) * 0.75f) * k;
                    palo(vc, p, 0, y, 2, 0, y - l * 0.75f, 2.4f + l, 0.8f, 1.6f, i, metal(v, 410 + i), luz, tinte);
                    palo(vc, p, 0, y - l * 0.6f, 2.3f + l * 0.8f, 0, y - l * 1.15f, 2.6f + l * 1.15f, 0.45f, 0.8f, Celulas.LUZ + 4, fuego, brillo, nada);
                    for (int s = -1; s <= 1; s += 2)
                        palo(vc, p, s * 2.1f, y + 0.6f, 1.9f, s * 3.1f, y - l * 0.3f, 2.4f + l * 0.5f, 0.6f, 1, i + 1, metal(v, 420 + i), luz, tinte);
                }
                // las grietas del pecho, que salen del núcleo
                float[][] g = { { -1, 3, -3.6f, 1.2f }, { -3.6f, 1.2f, -4.3f, -0.4f }, { 1, 3, 3.4f, 1 }, { 3.4f, 1, 4.3f, -0.3f }, { -1, 5, -2.6f, 7.4f }, { -2.6f, 7.4f, -1.6f, 10 }, { 1, 5, 2.5f, 7 }, { 2.5f, 7, 1.4f, 9.8f }, { 0, 5.4f, 0.1f, 8.6f } };
                for (float[] q : g)
                    palo(vc, p, q[0], q[1], -2.62f, q[2], q[3], -2.5f, 0.42f * k, 0.3f, Celulas.LUZ + 4, fuego, brillo, nada);
                for (int s = -1; s <= 1; s += 2)
                    for (int i = 0; i < 2; i++)
                        pieza(vc, p, s * (2.3f + 0.3f * i), 0.9f + 1.9f * i, -2.5f, 1.7f * k, 0.8f * k, 0.55f, s * -0.14f, 0.12f, i + 4, metal(v, 430 + i), luz, tinte);
            }
            case BRAZO_D, BRAZO_I -> {
                float s = m == Miembro.BRAZO_D ? -1 : 1, cx = m.cx();
                pieza(vc, p, cx + s * 0.9f, -2.6f, 0, 3 * k, 1.1f * k, 3.1f * k, 0, 0, 2, metal(v, 440), luz, tinte);
                pieza(vc, p, cx + s * 2.6f, -0.6f, 0, 0.6f * k, 2 * k, 2.6f * k, 0, 0, 3, metal(v, 441), luz, tinte);
                for (int i = 0; i < 3; i++) {
                    float z = (i - 1) * 1.9f, l = (4.4f - 1.1f * Math.abs(i - 1)) * k;
                    palo(vc, p, cx + s, -3, z, cx + s * (1 + l * 0.55f), -3 - l, z * 1.35f, 1, 1.1f, i + 3, metal(v, 445 + i), luz, tinte);
                    palo(vc, p, cx + s * (1 + l * 0.45f), -3 - l * 0.85f, z * 1.3f, cx + s * (1 + l * 0.75f), -3 - l * 1.3f, z * 1.45f, 0.5f, 0.5f, Celulas.LUZ + 4, fuego, brillo, nada);
                    // las cuchillas del antebrazo
                    palo(vc, p, cx + s * 2, 7.4f - 1.9f * i, 0.4f, cx + s * (2.4f + l * 0.4f), 5.2f - 1.9f * i - l * 0.35f, 1.6f, 0.6f, 1.1f, Celulas.CLARO + i, 0xFFB4BEC8, luz, tinte);
                }
                // el puño: un bloque de piezas apretadas con la luz asomando entre ellas
                Celulas.caja(vc, p, cx, 9.6f, 0, 2.35f * k, 2 * k, 2.35f * k, 0, 0, Celulas.LUZ + 2, fuego, brillo, nada);
                for (int i = -1; i <= 1; i++)
                    for (int j = -1; j <= 1; j++)
                        for (int q = -1; q <= 1; q++) {
                            if (i == 0 && q == 0 && j == 0)
                                continue;
                            int n = 450 + (i + 1) * 9 + (j + 1) * 3 + q + 1;
                            float r = 0.78f + 0.1f * Celulas.azar(n, 1);
                            pieza(vc, p, cx + i * 1.75f * k, 9.6f + j * 1.55f * k, q * 1.75f * k, r * k, r * 0.92f * k, r * k, 0, 0, n, metal(v, n), luz, tinte);
                        }
            }
            default -> {
                pieza(vc, p, 0, 5, -2.4f, 1.7f * k, 2 * k, 0.8f * k, 0, 0.1f, 4, metal(v, 480), luz, tinte);
                palo(vc, p, 0, 4.6f, -2.8f, 0, 2.6f, -2.8f - 2.6f * k, 0.9f, 1, 5, metal(v, 481), luz, tinte);
                palo(vc, p, 0, 7.4f, -2.45f, 0, 10.6f, -2.35f, 0.4f * k, 0.3f, Celulas.LUZ + 4, fuego, brillo, nada);
                for (int i = -1; i <= 1; i++)
                    palo(vc, p, i * 1.4f, 11, -1.8f, i * 1.9f, 11.7f, -2.4f - 2.2f * k, 1.1f, 0.8f, Celulas.CLARO + i + 1, 0xFFB4BEC8, luz, tinte);
                pieza(vc, p, 0, 10.4f, 0, 2.5f * k, 1.5f * k, 2.5f * k, 0, 0, 6, metal(v, 482), luz, tinte);
            }
        }
    }

    // ------------------------------------------------------------------ las armas del brazo

    /** El brazo se hincha y se vuelve un bloque macizo con las juntas al rojo. */
    private static void martillo(VertexConsumer vc, PoseStack.Pose p, int luz, int tinte, Vista v) {
        float k = v.martillo, e = k * k * (3 - 2 * k), paso = 2.5f * e;
        float cy = 12.5f + 2 * e;
        Celulas.caja(vc, p, -1, cy, 0, paso * 1.9f, paso * 1.45f, paso * 1.9f, 0, 0, Celulas.LUZ + 2, Celulas.mezcla(v.color, 0.75f + 0.25f * Mth.sin(v.tiempo * 0.7f)), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        int n = 300;
        for (int i = -2; i <= 2; i++)
            for (int j = -1; j <= 2; j++)
                for (int q = -2; q <= 2; q++) {
                    n++;
                    if (Math.abs(i) < 2 && Math.abs(q) < 2 && j != -1 && j != 2)
                        continue;
                    float r = Celulas.azar(n, 1), f = (1 - e) * (4 + 8 * r), a = r * 30;
                    pieza(vc, p, -1 + i * paso + Mth.cos(a) * f, cy + (j - 0.5f) * paso + (1 - e) * 3 * (r - 0.5f), q * paso + Mth.sin(a) * f, 1.16f * (0.4f + 0.6f * e), 1.16f * (0.4f + 0.6f * e), 1.16f * (0.4f + 0.6f * e), (1 - e) * 5 * r, 0, n, metal(v, n), luz,
                            tinte);
                }
    }

    /** Al golpear, la mano se estira en una hoja. */
    private static void hoja(VertexConsumer vc, PoseStack.Pose p, int luz, Vista v) {
        float k = v.corta, largo = (7 + 3 * v.filo) * k;
        for (int i = 0; i < 9; i++) {
            float q = i / 8f, y = 9.5f + largo * q, w = (1.7f - 1.35f * q) * (0.5f + 0.5f * k);
            pieza(vc, p, -1, y, -0.2f - q * 0.8f, 0.3f, largo / 15 + 0.35f, w, 0, 0, i, metal(v, 200 + i), luz, OverlayTexture.NO_OVERLAY);
            Celulas.caja(vc, p, -1, y, -0.2f - q * 0.8f - w, 0.14f, largo / 15 + 0.3f, 0.2f, 0, 0, Celulas.LUZ + 4, Celulas.entre(v.color, 0xFFFFFF, 0.4f), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        }
    }

    // ------------------------------------------------------------------ la luz

    /** El resplandor del núcleo, de los ojos y de la mano. Va en una pasada aparte, que suma luz. */
    public static void luces(PoseStack ms, MultiBufferSource b, HumanoidModel<?> m, Vista v) {
        float r = (v.color >> 16 & 255) / 255f, g = (v.color >> 8 & 255) / 255f, z = (v.color & 255) / 255f;
        if (v.formado < 0.55f) {
            // mientras se junta, un remolino de luz a ras de suelo
            ms.pushPose();
            ms.translate(0, 1.35, 0);
            LuzEnjambre.cruz(b.getBuffer(LuzEnjambre.BRILLO), ms.last().pose(), 0.9f * (1 - v.formado), r, g, z, 0.5f);
            ms.popPose();
            return;
        }
        ms.pushPose();
        m.body.translateAndRotate(ms);
        ms.translate(0, 0.25, -0.16);
        LuzEnjambre.cruz(b.getBuffer(LuzEnjambre.BRILLO), ms.last().pose(), 0.26f + 0.03f * Mth.sin(v.tiempo * 0.22f) + 0.35f * v.pulso, r, g, z, 0.55f + 0.4f * v.pulso);
        ms.popPose();
        ms.pushPose();
        m.head.translateAndRotate(ms);
        ms.translate(0, -0.31, -0.25);
        LuzEnjambre.cruz(b.getBuffer(LuzEnjambre.BRILLO), ms.last().pose(), v.furia ? 0.26f : 0.18f, r, g, z, v.furia ? 0.55f : 0.3f);
        ms.popPose();
        if (v.titan > 0.05f) {
            ms.pushPose();
            m.body.translateAndRotate(ms);
            ms.translate(0, 0.25, -0.2);
            LuzEnjambre.cruz(b.getBuffer(LuzEnjambre.BRILLO), ms.last().pose(), (0.52f + 0.06f * Mth.sin(v.tiempo * 0.12f)) * v.titan, r, g, z, 0.5f * v.titan);
            ms.popPose();
        }
        float mano = Math.max(v.come, Math.max(v.tira * 0.6f, v.martillo));
        if (mano > 0.03f) {
            ms.pushPose();
            m.rightArm.translateAndRotate(ms);
            ms.translate(-0.06, v.martillo > 0 ? 0.85 : 0.68, 0);
            LuzEnjambre.cruz(b.getBuffer(LuzEnjambre.BRILLO), ms.last().pose(), (v.martillo > 0 ? 0.75f : 0.34f) * mano * (0.9f + 0.1f * Mth.sin(v.tiempo)), r, g, z, 0.6f * mano);
            ms.popPose();
        }
    }

    /** El ataque que se ve en el dibujo de un objeto: su color. */
    static int color(Ataque a) {
        return switch (a) {
            case PINCHOS -> 0xFFB8C8D8;
            case TENTACULO -> 0xFF7CE0B0;
            case MARTILLO -> 0xFFFFB45C;
            case NUBE -> 0xFFB48CFF;
        };
    }
}
