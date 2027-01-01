package com.voltaje.heroe.client;

import java.util.EnumMap;
import java.util.Map;

import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.voltaje.heroe.VoltajeHeroe;
import com.voltaje.heroe.traje.Modelo;
import com.voltaje.heroe.traje.Pieza;
import com.voltaje.heroe.traje.Puesto;
import com.voltaje.heroe.traje.TrajeItem;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Cómo se dibuja un traje: sus piezas colgadas de un cuerpo, o de camino hacia él, y la luz que echa. */
public final class TrajeDibujo {

    /** Los trozos de una pieza según de qué se tiñen: el color principal, el secundario, el metal y la luz. */
    private record Trozos(@Nullable ModelPart a, @Nullable ModelPart b, @Nullable ModelPart m, @Nullable ModelPart l) {
    }

    /** Todo lo que hace falta para dibujar un traje. */
    public static final class Vista {
        public Modelo modelo = Modelo.CLASICO;
        public int a, b, luz;
        /** Por dónde va el montaje (1, entero), de dónde vienen las piezas y desde dónde, en el espacio del modelo. */
        public float montaje = 1;
        public int como = Puesto.MALETA;
        public Vec3 origen = Vec3.ZERO;
        /** La visera, de 0 (cerrada) a 1, y lo encendido que está. */
        public float visera = 0, brillo = 1;
        /** Con el camuflaje del Sombra, casi transparente. */
        public float alfa = 1;
        /** Las piezas que no lleva (un bit cada una). */
        public int sin = 0;
        /** Los propulsores, el rayo de cada mano y el pecho: de 0 a 1. */
        public float propulsor = 0, manoD = 0, manoI = 0, pecho = 0, tiempo = 0;

        public static Vista de(ItemStack s) {
            Vista v = new Vista();
            Modelo m = TrajeItem.modelo(s);
            if (m != null)
                v.modelo = m;
            v.a = TrajeItem.color(s, 0);
            v.b = TrajeItem.color(s, 1);
            v.luz = TrajeItem.color(s, 2);
            v.brillo = com.voltaje.item.ObjetoConEnergia.energia(s) > 0 ? 1 : 0.12f;
            return v;
        }
    }

    private static final Map<Modelo, ModelLayerLocation> CAPAS = new EnumMap<>(Modelo.class);
    private static final Map<Modelo, ResourceLocation> TEXTURAS = new EnumMap<>(Modelo.class);
    private static final Map<Modelo, Map<Pieza, Trozos>> MALLAS = new EnumMap<>(Modelo.class);

    static {
        for (Modelo m : Modelo.TODOS) {
            CAPAS.put(m, new ModelLayerLocation(VoltajeHeroe.rl("traje_" + m.id), "main"));
            TEXTURAS.put(m, VoltajeHeroe.rl("textures/entity/traje_" + m.id + ".png"));
        }
    }

    private TrajeDibujo() {
    }

    static void registrar(EntityRenderersEvent.RegisterLayerDefinitions e) {
        for (Modelo m : Modelo.TODOS)
            e.registerLayerDefinition(CAPAS.get(m), () -> malla(m));
    }

    private static LayerDefinition malla(Modelo m) {
        return switch (m) {
            case CHATARRA -> MallasHeroe.chatarra();
            case CLASICO -> MallasHeroe.clasico();
            case SOMBRA -> MallasHeroe.sombra();
            case COLOSO -> MallasHeroe.coloso();
        };
    }

    static void olvidar() {
        MALLAS.clear();
    }

    private static Map<Pieza, Trozos> piezas(Modelo m) {
        return MALLAS.computeIfAbsent(m, x -> {
            ModelPart raiz = Minecraft.getInstance().getEntityModels().bakeLayer(CAPAS.get(x));
            Map<Pieza, Trozos> r = new EnumMap<>(Pieza.class);
            for (Pieza p : Pieza.TODAS) {
                ModelPart q = raiz.getChild(p.id);
                r.put(p, new Trozos(hijo(q, "a"), hijo(q, "b"), hijo(q, "m"), hijo(q, "l")));
            }
            return r;
        });
    }

    @Nullable
    private static ModelPart hijo(ModelPart p, String n) {
        return p.hasChild(n) ? p.getChild(n) : null;
    }

    static ModelPart miembro(HumanoidModel<?> m, Pieza.Miembro de) {
        return switch (de) {
            case CABEZA -> m.head;
            case CUERPO -> m.body;
            case BRAZO_D -> m.rightArm;
            case BRAZO_I -> m.leftArm;
            case PIERNA_D -> m.rightLeg;
            case PIERNA_I -> m.leftLeg;
        };
    }

    // ------------------------------------------------------------------ el traje entero

    public static void dibujar(PoseStack ms, MultiBufferSource b, int luz, int tinte, HumanoidModel<?> m, Vista v) {
        VertexConsumer vc = b.getBuffer(tipo(v));
        for (Pieza p : Pieza.TODAS) {
            if ((v.sin >> p.ordinal() & 1) != 0)
                continue;
            float k = v.montaje >= 1 ? 1 : p.avance(v.montaje);
            if (k <= 0)
                continue;
            ms.pushPose();
            if (k < 1) {
                Vec3 d = desvio(p, k, v.como, v.origen);
                ms.translate(d.x, d.y, d.z);
            }
            miembro(m, p.miembro).translateAndRotate(ms);
            if (k < 1)
                voltear(ms, p, k, v.como);
            if (p == Pieza.ANTIFAZ && v.visera > 0) {
                // sube girando sobre las orejas
                ms.translate(0, -5 / 16f, 0);
                ms.mulPose(Axis.XP.rotation(-1.15f * v.visera));
                ms.translate(0, 5 / 16f - 0.03f * v.visera, 0);
            }
            pieza(ms, vc, luz, tinte, v, p);
            ms.popPose();
        }
    }

    static RenderType tipo(Vista v) {
        return v.alfa < 0.99f ? RenderType.entityTranslucent(TEXTURAS.get(v.modelo)) : RenderType.entityCutoutNoCull(TEXTURAS.get(v.modelo));
    }

    /** Una pieza sola, ya colocada. */
    static void pieza(PoseStack ms, VertexConsumer vc, int luz, int tinte, Vista v, Pieza p) {
        Trozos t = piezas(v.modelo).get(p);
        int alfa = (int) (255 * v.alfa) << 24;
        if (t.m != null)
            t.m.render(ms, vc, luz, tinte, alfa | 0xFFFFFF);
        if (t.a != null)
            t.a.render(ms, vc, luz, tinte, alfa | v.a);
        if (t.b != null)
            t.b.render(ms, vc, luz, tinte, alfa | v.b);
        if (t.l != null) {
            float k = v.brillo * (0.85f + 0.15f * Mth.sin(v.tiempo * 0.12f));
            t.l.render(ms, vc, v.brillo > 0.3f ? 0xF000F0 : luz, OverlayTexture.NO_OVERLAY, alfa | mezcla(v.luz, k));
        }
    }

    static int mezcla(int c, float k) {
        k = Mth.clamp(k, 0, 1);
        return (int) ((c >> 16 & 255) * k) << 16 | (int) ((c >> 8 & 255) * k) << 8 | (int) ((c & 255) * k);
    }

    static ResourceLocation textura(Modelo m) {
        return TEXTURAS.get(m);
    }

    // ------------------------------------------------------------------ las piezas de camino

    private static float azar(Pieza p, int n) {
        return Mth.frac(Mth.sin(p.ordinal() * 12.9898f + n * 78.233f) * 43758.547f) * 2 - 1;
    }

    /** Lo que le falta para llegar, en el espacio del modelo (y hacia abajo). */
    public static Vec3 desvio(Pieza p, float k, int como, Vec3 origen) {
        float s = 1 - k;
        switch (como) {
            case Puesto.PLATAFORMA: {
                // la trae un brazo: primero a su altura y luego, recta, a su sitio
                Vec3 lado = brazoDe(p);
                float fuera = Mth.clamp(s * 1.6f, 0, 1), sube = Mth.clamp((s - 0.45f) * 1.8f, 0, 1);
                fuera = fuera * fuera * (3 - 2 * fuera);
                return new Vec3(lado.x * fuera * 0.75, sube * 0.55, lado.z * fuera * 0.75);
            }
            case Puesto.MALETA: {
                // se despliega desde el pecho
                float e = s * s;
                return new Vec3(azar(p, 1) * 0.25 * e, (p.miembro == Pieza.Miembro.CABEZA ? 0.5 : 0.1) * e, -0.55 * e);
            }
            default: {
                // un vuelo en curva, cada una por su lado, que frena al llegar
                float e = s * s * (como == Puesto.CIELO ? 1 : 0.9f + 0.1f * s);
                double arco = Math.sin(Math.PI * k) * (como == Puesto.CIELO ? 1.2 : 2);
                Vec3 o = origen.scale(e);
                return o.add(azar(p, 1) * arco * 1.3, -Math.abs(azar(p, 2)) * arco, azar(p, 3) * arco * 1.3);
            }
        }
    }

    /** De qué brazo de la plataforma viene cada pieza (a la izquierda o a la derecha, por delante o por detrás). */
    public static Vec3 brazoDe(Pieza p) {
        int b = brazo(p);
        return new Vec3(b % 2 == 0 ? -1 : 1, 0, b < 2 ? -1 : 1);
    }

    public static int brazo(Pieza p) {
        boolean izq = p.name().endsWith("_I");
        return switch (p) {
            case ESPALDA -> 2;
            case CADERA -> 3;
            case TORSO -> 0;
            case CASCO -> 3;
            case ANTIFAZ -> 1;
            case MUSLO_D, MUSLO_I, HOMBRO_D, HOMBRO_I -> izq ? 3 : 2;
            default -> izq ? 1 : 0;
        };
    }

    private static void voltear(PoseStack ms, Pieza p, float k, int como) {
        float s = 1 - k;
        Vec3 c = centro(p);
        ms.translate(c.x, c.y, c.z);
        if (como == Puesto.MALETA) {
            float t = Mth.clamp(0.15f + k * 1.1f, 0, 1);
            ms.scale(t, t, t);
            ms.mulPose(Axis.XP.rotation(s * 2.2f * azar(p, 4)));
        } else if (como == Puesto.PLATAFORMA)
            ms.mulPose(Axis.YP.rotation(s * 0.5f * azar(p, 4)));
        else {
            ms.mulPose(Axis.XP.rotation(s * 9 * azar(p, 4)));
            ms.mulPose(Axis.YP.rotation(s * 11 * azar(p, 5)));
            ms.mulPose(Axis.ZP.rotation(s * 7 * azar(p, 6)));
        }
        ms.translate(-c.x, -c.y, -c.z);
    }

    /** El centro de cada pieza contando desde donde cuelga su miembro, en bloques. */
    static Vec3 centro(Pieza p) {
        return switch (p) {
            case BOTA_D, BOTA_I -> new Vec3(0, 0.66, -0.04);
            case ESPINILLA_D, ESPINILLA_I -> new Vec3(0, 0.44, 0);
            case MUSLO_D, MUSLO_I -> new Vec3(0, 0.14, 0);
            case CADERA -> new Vec3(0, 0.67, 0);
            case ESPALDA -> new Vec3(0, 0.25, 0.14);
            case TORSO -> new Vec3(0, 0.27, -0.05);
            case HOMBRO_D -> new Vec3(-0.09, 0.05, 0);
            case HOMBRO_I -> new Vec3(0.09, 0.05, 0);
            case ANTEBRAZO_D -> new Vec3(-0.07, 0.4, 0);
            case ANTEBRAZO_I -> new Vec3(0.07, 0.4, 0);
            case GUANTE_D -> new Vec3(-0.07, 0.62, 0);
            case GUANTE_I -> new Vec3(0.07, 0.62, 0);
            case CASCO -> new Vec3(0, -0.26, 0);
            case ANTIFAZ -> new Vec3(0, -0.23, -0.29);
        };
    }

    // ------------------------------------------------------------------ la luz

    /** Los propulsores, el núcleo del pecho y las palmas. Va en una pasada aparte, que suma luz. */
    public static void luces(PoseStack ms, MultiBufferSource b, HumanoidModel<?> m, Vista v) {
        float r = (v.luz >> 16 & 255) / 255f, g = (v.luz >> 8 & 255) / 255f, az = (v.luz & 255) / 255f;
        if (v.brillo < 0.3f)
            return;
        float t = v.tiempo;
        if (v.propulsor > 0.02f) {
            Pieza.Miembro[] q = { Pieza.Miembro.PIERNA_D, Pieza.Miembro.PIERNA_I, Pieza.Miembro.BRAZO_D, Pieza.Miembro.BRAZO_I };
            for (int i = 0; i < 4; i++) {
                float mano = i == 2 ? v.manoD : i == 3 ? v.manoI : 0, k = v.propulsor * (1 - mano) * (i < 2 ? 1 : 0.6f);
                if (k < 0.02f)
                    continue;
                ms.pushPose();
                miembro(m, q[i]).translateAndRotate(ms);
                ms.translate(i == 2 ? -0.07 : i == 3 ? 0.07 : 0, i < 2 ? 0.79 : 0.67, 0);
                float tiembla = 0.85f + 0.25f * Mth.sin(t * 2.3f + i * 1.7f) * Mth.sin(t * 1.1f + i);
                Matrix4f p = ms.last().pose();
                VertexConsumer vc = b.getBuffer(LuzHeroe.LLAMA);
                LuzHeroe.chorro(vc, p, 0.15f, (0.35f + 0.75f * k) * tiembla, r, g, az, 0.9f * k);
                LuzHeroe.chorro(vc, p, 0.075f, (0.22f + 0.4f * k) * tiembla, 1, 1, 1, 0.9f * k);
                LuzHeroe.cruz(b.getBuffer(LuzHeroe.BRILLO), p, 0.3f * k, r, g, az, 0.9f * k);
                ms.popPose();
            }
        }
        for (int i = 0; i < 2; i++) {
            float k = i == 0 ? v.manoD : v.manoI;
            if (k < 0.02f)
                continue;
            ms.pushPose();
            (i == 0 ? m.rightArm : m.leftArm).translateAndRotate(ms);
            ms.translate(i == 0 ? -0.07 : 0.07, 0.72, 0);
            LuzHeroe.cruz(b.getBuffer(LuzHeroe.BRILLO), ms.last().pose(), (0.2f + 0.22f * k) * (0.9f + 0.1f * Mth.sin(t * 3)), r, g, az, k);
            LuzHeroe.cruz(b.getBuffer(LuzHeroe.BRILLO), ms.last().pose(), 0.12f * k, 1, 1, 1, k);
            ms.popPose();
        }
        if (v.montaje >= Pieza.TORSO.encaja()) {
            ms.pushPose();
            m.body.translateAndRotate(ms);
            ms.translate(0, 0.26, -0.24);
            float k = 0.16f + v.pecho * 0.55f;
            LuzHeroe.cruz(b.getBuffer(LuzHeroe.BRILLO), ms.last().pose(), k * (0.92f + 0.08f * Mth.sin(t * (0.15f + v.pecho * 2))), r, g, az, 0.5f + 0.5f * v.pecho);
            ms.popPose();
        }
    }
}
