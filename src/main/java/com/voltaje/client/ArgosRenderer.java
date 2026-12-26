package com.voltaje.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.voltaje.Voltaje;
import com.voltaje.central.ArgosEntity;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** Argos, pieza a pieza. Las patas se doblan solas para llegar a donde está clavado cada pie. Las medidas, en píxeles del modelo. */
public class ArgosRenderer extends EntityRenderer<ArgosEntity> {

    private static final PartialModel CHASIS = parte("chasis"), TORSO = parte("torso"), PUERTA_I = parte("compuerta_i"), PUERTA_D = parte("compuerta_d"), NUCLEO = parte("nucleo"),
            CABEZA = parte("cabeza"), BRAZO = parte("brazo"), ANTEBRAZO = parte("antebrazo"), DEDO = parte("dedo"), FEMUR = parte("femur"), TIBIA = parte("tibia"), PIE = parte("pie"),
            LANZADOR = parte("lanzador");
    /** Altura del chasis de pie; dónde nace cada pata; lo que miden sus dos tramos. */
    private static final double ALTO = 24, CADERA_X = 11, CADERA_Z = 10, FEMUR_L = 20, TIBIA_L = 24, TOBILLO = 3;

    public ArgosRenderer(EntityRendererProvider.Context context) {
        super(context);
        shadowRadius = 2.8f;
    }

    static void preparar() {
    }

    private static PartialModel parte(String n) {
        return PartialModel.of(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "block/argos_" + n));
    }

    /** Una pieza con su eje (8, 8, 8) aquí. */
    static void poner(PartialModel p, PoseStack ms, MultiBufferSource buffer, int luz, int golpe) {
        ms.pushPose();
        ms.translate(-0.5, -0.5, -0.5);
        Minecraft.getInstance().getBlockRenderer().getModelRenderer().renderModel(ms.last(), buffer.getBuffer(Sheets.cutoutBlockSheet()), null, p.get(), 1, 1, 1, luz, golpe);
        ms.popPose();
    }

    static void ir(PoseStack ms, double x, double y, double z) {
        ms.translate(x / 16, y / 16, z / 16);
    }

    private static float suave(float x) {
        x = Mth.clamp(x, 0, 1);
        return x * x * (3 - 2 * x);
    }

    @Override
    public void render(ArgosEntity e, float yaw, float pt, PoseStack ms, MultiBufferSource buffer, int luz) {
        int estado = e.getEstado(), golpe = LivingEntityRenderer.getOverlayCoords(e, 0);
        float t = e.tickCount + pt, tiempo = e.tiempo(pt), esc = ArgosEntity.ESCALA * e.getEscala(), calor = e.getCalor() / 100;
        float baja = Mth.lerp(pt, e.bajaAntes, e.baja), abre = Mth.lerp(pt, e.abreAntes, e.abre), cuerpo = Mth.rotLerp(pt, e.yBodyRotO, e.yBodyRot);
        boolean apagado = estado == ArgosEntity.DORMIDO || estado == ArgosEntity.DESPIERTA && tiempo < 16;
        boolean muere = e.deathTime > 0;
        // sus propios focos lo alumbran un poco: que no sea una sombra en la penumbra
        luz = LightTexture.pack(Math.max(apagado ? 5 : 10, LightTexture.block(luz)), LightTexture.sky(luz));
        // se levanta de manos despacio y las clava de golpe
        float sube = estado != ArgosEntity.ONDA ? 0 : tiempo < ArgosEntity.GOLPE ? suave(tiempo / (ArgosEntity.GOLPE - 4)) : Math.max(0, 1 - (tiempo - ArgosEntity.GOLPE) * 0.7f);
        float clava = estado == ArgosEntity.ONDA && tiempo >= ArgosEntity.GOLPE ? Math.max(0, 1 - (tiempo - ArgosEntity.GOLPE) / 12) : 0;
        float misiles = estado == ArgosEntity.MISILES ? Math.min(suave(tiempo / 9), suave((ArgosEntity.FIN_MISILES - tiempo) / 8)) : 0;
        double respira = apagado || muere ? 0 : Mth.sin(t * 0.07f) * 0.5;
        double alto = ALTO - ArgosEntity.BAJA * 8 * baja + respira + 5 * sube - 3 * clava;
        float cabeceo = 24 * sube - 7 * clava - 5 * baja * (estado == ArgosEntity.ABIERTO || muere ? 1 : 0);
        double tiembla = muere ? Mth.sin(t * 2.9f) * 0.7 : estado == ArgosEntity.DESPIERTA ? Mth.sin(t * 2.3f) * 0.25 : calor > 0.8f ? Mth.sin(t * 3.1f) * 0.16 : 0;

        ms.pushPose();
        ms.scale(esc, esc, esc);
        patas(e, pt, ms, buffer, luz, golpe, cuerpo, alto, cabeceo, sube);
        ms.mulPose(Axis.YP.rotationDegrees(-cuerpo));
        ir(ms, tiembla, alto, 0);
        ms.mulPose(Axis.XP.rotationDegrees(-cabeceo));
        poner(CHASIS, ms, buffer, luz, golpe);
        ir(ms, 0, 5, 0);
        poner(TORSO, ms, buffer, luz, golpe);
        nucleo(e, ms, buffer, luz, golpe, t, abre, calor, apagado);

        // el lanzamisiles se levanta por detrás
        ms.pushPose();
        ir(ms, 0, 17, -11);
        ms.mulPose(Axis.XP.rotationDegrees(-18 + 18 * misiles));
        ir(ms, 0, 7 * misiles, 0);
        poner(LANZADOR, ms, buffer, luz, golpe);
        ms.popPose();

        brazos(e, ms, buffer, luz, golpe, estado, tiempo, t, sube, clava, baja, abre, apagado || muere);

        // la cabeza busca a su presa; apagado, le cuelga
        float mira = apagado ? 0 : Mth.clamp(Mth.wrapDegrees(Mth.rotLerp(pt, e.yHeadRotO, e.yHeadRot) - cuerpo), -70, 70);
        float pica = apagado || muere ? 24 : estado == ArgosEntity.ABIERTO ? 16 + 4 * Mth.sin(t * 0.4f) : estado == ArgosEntity.BARRIDO ? 14 : Mth.clamp(Mth.lerp(pt, e.xRotO, e.getXRot()), -20, 35);
        ms.pushPose();
        ir(ms, 0, 21, 2);
        ms.mulPose(Axis.YP.rotationDegrees(estado == ArgosEntity.BARRIDO ? 0 : -mira));
        ms.mulPose(Axis.XP.rotationDegrees(pica + cabeceo * 0.6f));
        poner(CABEZA, ms, buffer, luz, golpe);
        boolean falla = (estado == ArgosEntity.ABIERTO || muere) && (int) (t / 2) % 5 < 2;
        if (!apagado && !falla)
            ojos(ms, buffer, luz, t, estado == ArgosEntity.BARRIDO ? Math.min(1, tiempo / ArgosEntity.CARGA) : 0, e.protocoloFinal());
        ms.popPose();
        ms.popPose();

        if (estado == ArgosEntity.BARRIDO && tiempo > 2 && !muere)
            laser(e, tiempo, t, pt, ms, buffer);
        if (estado == ArgosEntity.ONDA && tiempo > ArgosEntity.GOLPE && !muere)
            onda(e, tiempo - ArgosEntity.GOLPE, cuerpo, ms, buffer);
        super.render(e, yaw, pt, ms, buffer, luz);
    }

    /** Dos tramos y un pie: se calcula cuánto se doblan para que el pie quede donde está clavado. */
    private static void patas(ArgosEntity e, float pt, PoseStack ms, MultiBufferSource buffer, int luz, int golpe, float cuerpo, double alto, float cabeceo, float sube) {
        Vec3 aqui = new Vec3(Mth.lerp(pt, e.xOld, e.getX()), Mth.lerp(pt, e.yOld, e.getY()), Mth.lerp(pt, e.zOld, e.getZ()));
        float g = -cuerpo * Mth.DEG_TO_RAD, c = cabeceo * Mth.DEG_TO_RAD;
        for (int i = 0; i < 4; i++) {
            double[] r = ArgosEntity.REPOSO[i];
            Vec3 cadera = new Vec3(CADERA_X * Math.signum(r[0]), 0, CADERA_Z * Math.signum(r[1])).xRot(c).yRot(g).add(0, alto, 0).scale(1 / 16.0);
            ArgosEntity.Pie p = e.pies[i];
            Vec3 pie = p.ahora == null || e.getEscala() != 1 ? new Vec3(r[0], 0, r[1]).yRot(g).scale(1 / ArgosEntity.ESCALA) : p.antes.lerp(p.ahora, pt).subtract(aqui).scale(1 / (ArgosEntity.ESCALA * e.getEscala()));
            if (r[1] > 0 && sube > 0)
                pie = pie.lerp(cadera.add(new Vec3(0.28 * Math.signum(r[0]), -0.35, 1.0).yRot(g)), sube);
            Vec3 tobillo = pie.add(0, TOBILLO / 16, 0), d = tobillo.subtract(cadera);
            double l1 = FEMUR_L / 16, l2 = TIBIA_L / 16, h = d.horizontalDistance(), largo = Mth.clamp(d.length(), l2 - l1 + 0.05, l1 + l2 - 0.02);
            double giro = Math.atan2(d.x, d.z), cae = Math.atan2(d.y, h);
            double a1 = cae + Math.acos(Mth.clamp((l1 * l1 + largo * largo - l2 * l2) / (2 * l1 * largo), -1, 1));
            double rh = Math.cos(a1) * l1, ry = Math.sin(a1) * l1, a2 = Math.atan2(Math.sin(cae) * largo - ry, Math.cos(cae) * largo - rh);
            ms.pushPose();
            ms.translate(cadera.x, cadera.y, cadera.z);
            ms.mulPose(Axis.YP.rotation((float) giro));
            ms.pushPose();
            ms.mulPose(Axis.XP.rotation((float) -a1));
            poner(FEMUR, ms, buffer, luz, golpe);
            ms.popPose();
            ms.translate(0, ry, rh);
            ms.pushPose();
            ms.mulPose(Axis.XP.rotation((float) -a2));
            poner(TIBIA, ms, buffer, luz, golpe);
            ms.popPose();
            ms.translate(0, Math.sin(a2) * l2 - TOBILLO / 16, Math.cos(a2) * l2);
            poner(PIE, ms, buffer, luz, golpe);
            ms.popPose();
        }
    }

    /** El reactor: detrás de dos compuertas, y rojo por las rendijas cuando se va calentando. */
    private static void nucleo(ArgosEntity e, PoseStack ms, MultiBufferSource buffer, int luz, int golpe, float t, float abre, float calor, boolean apagado) {
        ms.pushPose();
        ir(ms, 0, 12, 8);
        ms.pushPose();
        ms.mulPose(Axis.ZP.rotationDegrees(apagado ? 0 : t * (2 + 6 * calor)));
        poner(NUCLEO, ms, buffer, apagado ? luz : LightTexture.FULL_BRIGHT, golpe);
        ms.popPose();
        if (!apagado) {
            float late = 1 + 0.16f * Mth.sin(t * (0.3f + 0.6f * calor));
            VertexConsumer vc = buffer.getBuffer(Brillo.TIPO);
            ir(ms, 0, 0, 2 + 3 * abre);
            Brillo.cruz(vc, ms.last().pose(), (0.35f + 0.35f * calor + 0.7f * abre) * late, 1f, 0.75f - 0.45f * calor, 0.2f - 0.1f * calor, 0.35f + 0.55f * Math.max(abre, calor * 0.7f));
            if (abre > 0.05f)
                Brillo.cruz(vc, ms.last().pose(), 0.5f * abre * late, 0.8f, 1f, 0.6f, abre);
            ir(ms, 0, 0, -2 - 3 * abre);
        }
        for (int s = -1; s <= 1; s += 2) {
            ms.pushPose();
            ir(ms, 8 * s, 0, 2);
            ms.mulPose(Axis.YP.rotationDegrees(125 * abre * s));
            poner(s > 0 ? PUERTA_I : PUERTA_D, ms, buffer, luz, golpe);
            ms.popPose();
        }
        ms.popPose();
    }

    private static void brazos(ArgosEntity e, PoseStack ms, MultiBufferSource buffer, int luz, int golpe, int estado, float tiempo, float t, float sube, float clava, float baja, float abre, boolean floja) {
        for (int s = -1; s <= 1; s += 2) {
            // el zarpazo es con el derecho: lo echa atrás y lo cruza
            float atras = 0, cruza = 0;
            if (estado == ArgosEntity.GARRA && s < 0) {
                atras = tiempo < ArgosEntity.ZARPA - 3 ? suave(tiempo / (ArgosEntity.ZARPA - 3)) : 0;
                cruza = tiempo < ArgosEntity.ZARPA - 3 ? 0 : Math.min(suave((tiempo - ArgosEntity.ZARPA + 3) / 4), suave((ArgosEntity.FIN_GARRA - tiempo) / 9));
            }
            float mueve = floja ? 0 : Mth.sin(t * 0.06f + s) * 3;
            float hombro = floja || abre > 0.5f ? 42 : 18 + mueve - 62 * sube + 16 * clava - 46 * atras - 12 * cruza;
            float codo = floja || abre > 0.5f ? 22 : -58 - mueve + 24 * sube - 24 * atras + 52 * cruza;
            float garra = floja ? 14 : estado == ArgosEntity.GARRA ? 38 - 34 * cruza : 20 + 6 * Mth.sin(t * 0.11f + s * 2);
            ms.pushPose();
            ir(ms, 18 * s, 16, 3);
            ms.mulPose(Axis.YP.rotationDegrees(s * (26 * atras) - s * 48 * cruza));
            ms.mulPose(Axis.ZP.rotationDegrees(s * 7));
            ms.mulPose(Axis.XP.rotationDegrees(hombro));
            poner(BRAZO, ms, buffer, luz, golpe);
            ir(ms, 0, -13, 0);
            ms.mulPose(Axis.XP.rotationDegrees(codo));
            poner(ANTEBRAZO, ms, buffer, luz, golpe);
            ir(ms, 0, -15, 0);
            for (int k = 0; k < 3; k++) {
                ms.pushPose();
                ms.mulPose(Axis.YP.rotationDegrees(120 * k + (s > 0 ? 0 : 180)));
                ir(ms, 0, 0, 3.4);
                ms.mulPose(Axis.XP.rotationDegrees(-garra));
                poner(DEDO, ms, buffer, luz, golpe);
                ms.popPose();
            }
            ms.popPose();
        }
    }

    /** El ojo grande y los pequeños: rojos, y morados en el protocolo final. */
    private static void ojos(PoseStack ms, MultiBufferSource buffer, int luz, float t, float carga, boolean furia) {
        VertexConsumer vc = buffer.getBuffer(Brillo.TIPO);
        var m = ms.last().pose();
        float g = furia ? 0.12f : 0.32f, b = furia ? 0.75f : 0.08f, late = 0.94f + 0.06f * Mth.sin(t * 0.5f);
        Brillo.cruz(vc, m, new Vec3(0, 6, 10.4).scale(1 / 16.0), (0.5f + 0.9f * carga) * late, 1f, g, b, 0.8f);
        Brillo.cruz(vc, m, new Vec3(0, 6, 10.6).scale(1 / 16.0), 0.22f + 0.4f * carga, 1f, 0.9f, 0.75f, 0.9f);
        double[][] chicos = { { 7, 8.5, 7.6 }, { -7, 8.5, 7.6 }, { 7.6, 4, 7.4 }, { -7.6, 4, 7.4 }, { 9.6, 6.4, 2 }, { -9.6, 6.4, 2 }, { 3.6, 11.6, 7 }, { -3.6, 11.6, 7 } };
        for (int i = 0; i < chicos.length; i++)
            // cada uno parpadea a su aire
            if (Mth.sin(t * 0.09f + i * 2.1f) > -0.93f)
                Brillo.cruz(vc, m, new Vec3(chicos[i][0], chicos[i][1], chicos[i][2]).scale(1 / 16.0), 0.14f, 1f, g, b, 0.85f);
    }

    private static Vec3 desde(ArgosEntity e, float pt) {
        return new Vec3(Mth.lerp(pt, e.xOld, e.getX()), Mth.lerp(pt, e.yOld, e.getY()), Mth.lerp(pt, e.zOld, e.getZ()));
    }

    /** Mientras carga, una línea fina que avisa de dónde empieza; luego, el chorro. */
    private static void laser(ArgosEntity e, float tiempo, float t, float pt, PoseStack ms, MultiBufferSource buffer) {
        Vec3 a = e.ojo().subtract(e.position()), b = e.getDiana().subtract(desde(e, pt));
        float k = e.getEscala();
        a = a.scale(k);
        VertexConsumer vc = buffer.getBuffer(RenderType.lightning());
        var m = ms.last().pose();
        boolean furia = e.protocoloFinal();
        float g = furia ? 0.1f : 0.25f, bl = furia ? 0.8f : 0.06f;
        if (tiempo < ArgosEntity.CARGA) {
            float f = tiempo / ArgosEntity.CARGA;
            Efectos.rayo(vc, m, a, b, 0.02f + 0.02f * f, 1f, g, bl, 0.3f + 0.5f * f * (0.5f + 0.5f * Mth.sin(t * (1 + 2 * f))));
            return;
        }
        float sale = Math.min(1, (tiempo - ArgosEntity.CARGA) / 4), acaba = Mth.clamp((ArgosEntity.FIN_BARRIDO - tiempo) / 5, 0, 1), grueso = (1 + 0.14f * Mth.sin(t * 2.1f)) * sale * acaba * k;
        Efectos.rayo(vc, m, a, b, 0.42f * grueso, 1f, g, bl, 0.2f);
        Efectos.rayo(vc, m, a, b, 0.24f * grueso, 1f, g + 0.2f, bl + 0.05f, 0.42f);
        Efectos.rayo(vc, m, a, b, 0.1f * grueso, 1f, 0.92f, 0.8f, 0.95f);
        VertexConsumer br = buffer.getBuffer(Brillo.TIPO);
        Brillo.cruz(br, m, b, 2.2f * grueso, 1f, g + 0.15f, bl, 0.9f);
        Brillo.cruz(br, m, b, 0.9f * grueso, 1f, 0.9f, 0.7f, 1f);
        Brillo.cruz(br, m, a, 1.7f * grueso, 1f, g + 0.2f, bl, 0.8f);
    }

    /** El anillo del golpe: se ve venir por el suelo. */
    private static void onda(ArgosEntity e, float tiempo, float cuerpo, PoseStack ms, MultiBufferSource buffer) {
        Vec3 c = new Vec3(0, 0, 3.1).yRot(-cuerpo * Mth.DEG_TO_RAD).scale(e.getEscala());
        double r = tiempo * ArgosEntity.CORRE_ONDA * e.getEscala();
        float al = Mth.clamp((ArgosEntity.FIN_ONDA - ArgosEntity.GOLPE - tiempo) / 12, 0, 1);
        VertexConsumer vc = buffer.getBuffer(RenderType.lightning());
        var m = ms.last().pose();
        int n = 48;
        for (int i = 0; i < n; i++) {
            double a0 = i * Math.PI * 2 / n, a1 = (i + 1) * Math.PI * 2 / n;
            Vec3 p = c.add(Math.cos(a0) * r, 0.12, Math.sin(a0) * r), q = c.add(Math.cos(a1) * r, 0.12, Math.sin(a1) * r);
            Efectos.rayo(vc, m, p, q, 0.1f, 1f, 0.55f, 0.12f, 0.6f * al);
            // la pared de luz que lleva encima
            pared(vc, m, p, q, 0.75f * e.getEscala(), 0.45f * al);
        }
    }

    private static void pared(VertexConsumer vc, org.joml.Matrix4f m, Vec3 p, Vec3 q, float alto, float al) {
        for (int lado = 0; lado < 2; lado++) {
            Vec3 a = lado == 0 ? p : q, b = lado == 0 ? q : p;
            vc.addVertex(m, (float) a.x, (float) a.y, (float) a.z).setColor(1f, 0.5f, 0.1f, al);
            vc.addVertex(m, (float) b.x, (float) b.y, (float) b.z).setColor(1f, 0.5f, 0.1f, al);
            vc.addVertex(m, (float) b.x, (float) b.y + alto, (float) b.z).setColor(1f, 0.35f, 0.05f, 0f);
            vc.addVertex(m, (float) a.x, (float) a.y + alto, (float) a.z).setColor(1f, 0.35f, 0.05f, 0f);
        }
    }

    @Override
    public ResourceLocation getTextureLocation(ArgosEntity e) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
