package com.voltaje.enjambre.client;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.voltaje.client.Temblor;
import com.voltaje.enjambre.VoltajeEnjambre;
import com.voltaje.enjambre.caza.CazadorEntity;
import com.voltaje.enjambre.red.Red;
import com.voltaje.enjambre.ser.Absorber;
import com.voltaje.enjambre.ser.Cuerpo;
import com.voltaje.enjambre.ser.Devorar;
import com.voltaje.enjambre.ser.ReplicaEntity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

/** Lo que hacen las nanites fuera del cuerpo: cubrir y deshacer bloques, volver a la mano, los pinchos, el tentáculo y los golpes. */
@EventBusSubscriber(modid = VoltajeEnjambre.MOD_ID, value = Dist.CLIENT)
public final class EfectosCliente {

    private static final class Suceso {
        final int que, quien, color, dura, semilla;
        final Vec3 a;
        final float fuerza;
        int edad = 0;
        /** Quién lo hace, cuando es de una escena de ayuda y no se le puede buscar en el mundo. */
        LivingEntity dueno;

        Suceso(int que, int quien, Vec3 a, float fuerza, int color, int dura) {
            this.que = que;
            this.quien = quien;
            this.a = a;
            this.fuerza = fuerza;
            this.color = color;
            this.dura = dura;
            this.semilla = Mth.floor(a.x * 31 + a.y * 7 + a.z * 17) & 0xFFFF;
        }

        LivingEntity quien(Level l) {
            return dueno != null ? dueno : l.getEntity(quien) instanceof LivingEntity e ? e : null;
        }
    }

    private static final int BLOQUE = 100;
    private static final List<Suceso> SUCESOS = new ArrayList<>();

    /** Los bloques que se está comiendo alguien, que no hace falta buscar en cada fotograma. */
    private record Zona(BlockPos blanco, int cara, int modo, List<BlockPos> bloques) {
    }

    private static final Map<Integer, Zona> ZONAS = new HashMap<>();

    private EfectosCliente() {
    }

    private static int dura(int que) {
        return switch (que) {
            case Red.PINCHO -> 26;
            case Red.LATIGO -> 11;
            case Red.MARTILLO -> 20;
            case Red.SALPICA -> 16;
            case Red.TRAGA -> 20;
            case Red.ONDA -> 26;
            case Red.RAYO -> 9;
            default -> 34;
        };
    }

    public static void nuevo(Red.Efecto e) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null)
            return;
        if (e.que() == Red.PISA) {
            if (mc.level.getEntity(e.quien()) instanceof com.voltaje.enjambre.nido.AndanteEntity b)
                b.golpea(e.a());
            return;
        }
        if (e.que() == Red.MARTILLO)
            Temblor.sumar(e.a(), 1.5f, 12, 18);
        if (e.que() == Red.IMPACTO)
            Temblor.sumar(e.a(), 4, 34, 60);
        if (e.que() == Red.LATIGO && mc.level.getEntity(e.quien()) instanceof Player p && Cuerpo.alien(p) != null)
            Cuerpo.de(p).ataca = 9;
        if (e.que() == Red.RAYO && mc.level.getEntity(e.quien()) instanceof CazadorEntity z)
            z.fogonazo = 5;
        if (e.que() == Red.REVIENTA)
            Temblor.sumar(e.a(), 2.5f, 16, 24);
        SUCESOS.add(new Suceso(e.que(), e.quien(), e.a(), e.fuerza(), e.color(), e.que() == Red.REVIENTA ? Math.round(e.fuerza()) + 3 : dura(e.que())));
    }

    public static void devorado(Red.Devorado e) {
        ClientLevel l = Minecraft.getInstance().level;
        if (l == null)
            return;
        int n = e.donde().size(), salta = Math.max(1, n / 40);
        for (int i = 0; i < n; i += salta) {
            BlockPos q = e.donde().get(i);
            SUCESOS.add(new Suceso(BLOQUE, e.quien(), q.getCenter(), n > 6 ? 2 : 3, tinte(l, q, Block.stateById(e.que().get(i))), 15 + (n > 1 ? i * 14 / n : 0)));
        }
    }

    private static int tinte(Level l, BlockPos q, BlockState st) {
        int c = st.getMapColor(l, q).col;
        return c == 0 ? 0xB0B0B0 : Celulas.entre(c, 0xFFFFFF, 0.25f) & 0xFFFFFF;
    }

    // ------------------------------------------------------------------ en las escenas de ayuda

    private static final Map<ReplicaEntity, List<Suceso>> ESCENA = new WeakHashMap<>();

    /** Lo mismo, pero dentro de una escena de ayuda. */
    public static void enEscena(ReplicaEntity e, int que, Vec3 a, float fuerza) {
        Suceso s = new Suceso(que, 0, a, fuerza, e.cuerpo.color, que == Red.REVIENTA ? Math.round(fuerza) + 3 : dura(que));
        s.dueno = e;
        ESCENA.computeIfAbsent(e, x -> new ArrayList<>()).add(s);
    }

    /** El disparo de un cazador. */
    public static void disparaEnEscena(ReplicaEntity e, CazadorEntity z, Vec3 a) {
        Suceso s = new Suceso(Red.RAYO, 0, a, 1, 0x8ACBFF, dura(Red.RAYO));
        s.dueno = z;
        z.fogonazo = 5;
        z.posa = null;
        ESCENA.computeIfAbsent(e, x -> new ArrayList<>()).add(s);
    }

    public static void comeEnEscena(ReplicaEntity e, BlockPos q, BlockState st) {
        Suceso s = new Suceso(BLOQUE, 0, q.getCenter(), 3, tinte(e.level(), q, st), 15);
        s.dueno = e;
        ESCENA.computeIfAbsent(e, x -> new ArrayList<>()).add(s);
    }

    public static void tickEscena(ReplicaEntity e) {
        List<Suceso> l = ESCENA.get(e);
        if (l != null)
            l.removeIf(s -> ++s.edad > s.dura);
    }

    /** Lo que hace fuera del cuerpo uno que no es un jugador. La matriz viene puesta en sus pies. */
    static void replica(PoseStack ms, MultiBufferSource b, ReplicaEntity e, float pt) {
        Vec3 o = e.getPosition(pt);
        ms.pushPose();
        ms.translate(-o.x, -o.y, -o.z);
        for (Suceso s : ESCENA.getOrDefault(e, List.of()))
            suceso(ms, b, e.level(), s, pt);
        fuera(ms, b, e.level(), e, e.cuerpo, pt);
        ms.popPose();
    }

    static void tick() {
        SUCESOS.removeIf(s -> ++s.edad > s.dura);
        if (Minecraft.getInstance().level == null) {
            SUCESOS.clear();
            ZONAS.clear();
        }
    }

    // ------------------------------------------------------------------ sitios

    /** La palma de la mano derecha: en primera persona, la que se ve. */
    static Vec3 mano(LivingEntity e, float pt) {
        Minecraft mc = Minecraft.getInstance();
        Vec3 m = e.getViewVector(pt), der = new Vec3(-m.z, 0, m.x);
        der = der.lengthSqr() < 1e-5 ? new Vec3(1, 0, 0) : der.normalize();
        Vec3 alto = der.cross(m);
        float t = e.getScale();
        if (e == mc.player && mc.options.getCameraType().isFirstPerson())
            return e.getEyePosition(pt).add(m.scale(0.85)).add(der.scale(0.3)).add(alto.scale(-0.3));
        return e.getEyePosition(pt).add(m.scale(0.72 * t)).add(der.scale(0.33 * t)).add(0, -0.27 * t, 0);
    }

    /** Lo que está pegado a la cámara se afina, para que no tape la vista. */
    private static float fino(Vec3 a) {
        return Mth.clamp(0.22f + (float) a.distanceTo(Minecraft.getInstance().gameRenderer.getMainCamera().getPosition()) * 0.3f, 0.25f, 1);
    }

    /** ¿Está la cámara casi dentro de ese bloque? Entonces no se dibuja. */
    private static boolean encima(Vec3 centro) {
        return centro.distanceToSqr(Minecraft.getInstance().gameRenderer.getMainCamera().getPosition()) < 1.3;
    }

    private static int luz(Level l, Vec3 a) {
        return LevelRenderer.getLightColor(l, BlockPos.containing(a.x, a.y + 0.3, a.z));
    }

    // ------------------------------------------------------------------ el dibujo

    @SubscribeEvent
    public static void dibujar(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_BLOCK_ENTITIES)
            return;
        Minecraft mc = Minecraft.getInstance();
        ClientLevel l = mc.level;
        if (l == null)
            return;
        float pt = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        Vec3 ojo = event.getCamera().getPosition();
        PoseStack ms = event.getPoseStack();
        MultiBufferSource.BufferSource b = mc.renderBuffers().bufferSource();
        ms.pushPose();
        ms.translate(-ojo.x, -ojo.y, -ojo.z);
        for (Suceso s : SUCESOS)
            suceso(ms, b, l, s, pt);
        for (Player p : l.players()) {
            Cuerpo c = Cuerpo.alien(p);
            if (c == null || p.isInvisible())
                continue;
            // desde dentro, el charco propio se ve por debajo de los ojos
            if (p == mc.player && c.charco > 0.02f && mc.options.getCameraType().isFirstPerson()) {
                Vec3 o = p.getPosition(pt);
                ms.pushPose();
                ms.translate(o.x, o.y - 0.04, o.z);
                JugadorCliente.charco(p, c, ms, b, luz(l, o), pt, Mth.lerp(pt, c.charcoAntes, c.charco), true);
                ms.popPose();
            }
            fuera(ms, b, l, p, c, pt);
        }
        ms.popPose();
        b.endBatch(Celulas.tipo());
        b.endBatch(LuzEnjambre.BRILLO);
        b.endBatch(LuzEnjambre.ONDA);
        b.endBatch(LuzEnjambre.HAZ);
    }

    private static void fuera(PoseStack ms, MultiBufferSource b, Level l, LivingEntity p, Cuerpo c, float pt) {
        if (c.calambre > 0 && !(p == Minecraft.getInstance().player && Minecraft.getInstance().options.getCameraType().isFirstPerson()))
            calambre(ms, b, p, pt);
        if (c.blanco != null && c.formado())
            absorber(ms, b, l, p, c, pt);
        else
            ZONAS.remove(p.getId());
        if (c.copiado >= 0 && l.getEntity(c.copiado) instanceof LivingEntity v) {
            // las nanites le recorren mientras aprenden cómo es, y vuelven a la mano con lo que han visto
            float q = Mth.clamp((c.avance + pt) / c.total, 0, 1), t = p.tickCount + pt;
            Vec3 a = v.getPosition(pt).add(0, v.getBbHeight() * (0.15 + 0.7 * q), 0);
            remolino(b.getBuffer(Celulas.tipo()), en(ms, v.getPosition(pt)), v.getBbWidth() * 0.62f + 0.1f, v.getBbHeight() * (0.15f + 0.85f * q), 110, 0.35f + 0.65f * q, t, c.color, luz(l, a));
            corriente(b.getBuffer(Celulas.tipo()), ms, l, a, mano(p, pt), t, 34, c.color, true, 1);
            brillo(b, en(ms, a), 0.5f + 0.4f * q, c.color, 0.5f);
        }
        if (c.presa >= 0 && l.getEntity(c.presa) instanceof LivingEntity v) {
            Vec3 a = v.getPosition(pt).add(0, v.getBbHeight() * 0.55, 0);
            tentaculo(ms, b, l, mano(p, pt), a, 1, c, p.tickCount + pt, v.getBbWidth());
            enroscado(ms, b, l, v, c, pt);
        } else if (c.agarre != null)
            tentaculo(ms, b, l, mano(p, pt), c.agarre, Mth.lerp(pt, c.tiraAntes, c.tira), c, p.tickCount + pt, 0.4f);
    }

    private static PoseStack.Pose en(PoseStack ms, Vec3 a) {
        ms.pushPose();
        ms.translate(a.x, a.y, a.z);
        PoseStack.Pose p = ms.last().copy();
        ms.popPose();
        return p;
    }

    private static int acero(int n) {
        return Celulas.mezcla(0xFFFFFF, 0.72f + 0.28f * Celulas.azar(n, 5));
    }

    private static void brillo(MultiBufferSource b, PoseStack.Pose p, float t, int color, float a) {
        LuzEnjambre.cruz(b.getBuffer(LuzEnjambre.BRILLO), p.pose(), t, (color >> 16 & 255) / 255f, (color >> 8 & 255) / 255f, (color & 255) / 255f, a);
    }

    private static Cuerpo cuerpo(LivingEntity e) {
        return e instanceof ReplicaEntity r ? r.cuerpo : Cuerpo.alien(e);
    }

    private static void suceso(PoseStack ms, MultiBufferSource b, Level l, Suceso s, float pt) {
        float t = s.edad + pt, k = Mth.clamp(t / s.dura, 0, 1);
        PoseStack.Pose p = en(ms, s.a);
        int luz = luz(l, s.a);
        switch (s.que) {
            case Red.PINCHO -> {
                float sube = t < 3 ? t / 3 : t < 15 ? 1 + 0.06f * Mth.sin(t * 2) * Math.max(0, 1 - (t - 3) / 6) : Mth.clamp(1 - (t - 15) / 10, 0, 1);
                pincho(b.getBuffer(Celulas.tipo()), p, 0, 0, s.fuerza, sube, s.semilla, s.color, luz);
                for (int i = 0; i < 4; i++) {
                    float a = i * 1.57f + Celulas.azar(s.semilla, i) * 1.2f, d = 0.3f + 0.25f * Celulas.azar(s.semilla, i + 9);
                    pincho(b.getBuffer(Celulas.tipo()), p, Mth.cos(a) * d * s.fuerza, Mth.sin(a) * d * s.fuerza, s.fuerza * (0.3f + 0.28f * Celulas.azar(s.semilla, i + 4)), Mth.clamp(sube * 1.15f - 0.05f * i, 0, 1), s.semilla + i * 7, s.color, luz);
                }
                if (t < 7)
                    brillo(b, en(ms, s.a.add(0, 0.4, 0)), 0.9f * s.fuerza, s.color, 0.8f * (1 - t / 7));
            }
            case Red.LATIGO -> {
                LivingEntity q = s.quien(l);
                Cuerpo c = cuerpo(q);
                if (c != null)
                    tentaculo(ms, b, l, mano(q, pt), s.a, Mth.sin(k * Mth.PI), c, q.tickCount + pt, 0);
            }
            case Red.MARTILLO -> {
                float r = s.fuerza * (1 - (1 - k) * (1 - k)), baja = 1 - k;
                aro(b, en(ms, s.a.add(0, 0.06, 0)), r * 1.25f, s.color, baja);
                brillo(b, en(ms, s.a.add(0, 0.3, 0)), s.fuerza * 0.7f * baja, s.color, baja * baja);
                VertexConsumer vc = b.getBuffer(Celulas.tipo());
                for (int i = 0; i < 64; i++) {
                    float a = i * Mth.TWO_PI / 64 + Celulas.azar(i, 1) * 0.2f, d = r * (0.72f + 0.28f * Celulas.azar(i, 2)), y = Mth.sin(k * Mth.PI) * (0.35f + 0.9f * Celulas.azar(i, 3));
                    boolean luce = i % 6 == 0;
                    Celulas.vuela(vc, p, Mth.cos(a) * d, y, Mth.sin(a) * d, Mth.cos(a), Mth.cos(k * Mth.PI) * 0.8f, Mth.sin(a), (0.13f + 0.17f * Celulas.azar(i, 4)) * Math.min(1, baja * 2), luce, luce ? s.color : acero(i), luz);
                }
            }
            case Red.SALPICA -> {
                VertexConsumer vc = b.getBuffer(Celulas.tipo());
                for (int i = 0; i < 46; i++) {
                    float a = i * 2.4f, d = (0.3f + 1.5f * s.fuerza * Celulas.azar(i, 2)) * Mth.sin(k * Mth.PI), y = 0.05f + 0.5f * Celulas.azar(i, 3) * Mth.sin(Math.min(1, k * 1.6f) * Mth.PI);
                    Celulas.vuela(vc, p, Mth.cos(a) * d, y, Mth.sin(a) * d, Mth.cos(a), Mth.cos(k * Mth.PI), Mth.sin(a), 0.12f + 0.08f * Celulas.azar(i, 4), i % 5 == 0, i % 5 == 0 ? s.color : acero(i), luz);
                }
                aro(b, en(ms, s.a.add(0, 0.05, 0)), 2.2f * k, s.color, (1 - k) * 0.6f);
            }
            case Red.TRAGA -> {
                LivingEntity q = s.quien(l);
                if (q == null)
                    return;
                vuelve(b.getBuffer(Celulas.tipo()), ms, s, q.getPosition(pt).add(0, q.getBbHeight() * 0.6, 0), k, 60, 0.35f + s.fuerza * 0.5f, 0.09f, 0x9A4038, luz);
            }
            case Red.RAYO -> {
                LivingEntity q = s.quien(l);
                Vec3 de = q instanceof CazadorEntity z ? z.boca(pt) : q != null ? mano(q, pt) : l.getEntity(s.quien) instanceof com.voltaje.enjambre.nido.AndanteEntity a ? a.boca() : s.a.add(0, 2, 0);
                float baja = (1 - k) * (1 - k * 0.5f);
                relampago(ms, b, de, s.a, 0.3f, 0.13f * baja, s.semilla + s.edad / 2 * 31, s.color, 1);
                relampago(ms, b, de, s.a, 0.14f, 0.06f * baja, s.semilla + s.edad / 2 * 17, 0xFFFFFF, 1);
                if (s.edad < 4)
                    relampago(ms, b, de, s.a, 0.75f, 0.05f * baja, s.semilla + s.edad * 13, s.color, 0.8f);
                brillo(b, en(ms, de), 0.75f * baja, s.color, 0.9f * baja);
                brillo(b, p, 1.1f * baja, s.color, 0.9f * baja);
            }
            case Red.REVIENTA -> revienta(ms, b, l, s, t, k, luz, pt);
            case Red.ONDA -> {
                for (int i = 0; i < 3; i++) {
                    float q = Mth.clamp(k * 1.4f - i * 0.2f, 0, 1);
                    if (q > 0 && q < 1)
                        aro(b, en(ms, s.a.add(0, 0.1 + i * 0.5, 0)), s.fuerza * 1.6f * q, s.color, (1 - q) * 0.9f);
                }
            }
            case BLOQUE -> {
                LivingEntity q = s.quien(l);
                Cuerpo c = cuerpo(q);
                Vec3 a = q != null ? mano(q, pt) : s.a;
                deshecho(b.getBuffer(Celulas.tipo()), ms, s, a, t, luz);
                if (k < 0.5f)
                    brillo(b, p, 0.7f * (1 - k), c == null ? 0x3CE8FF : c.color, 0.5f * (1 - k * 2));
            }
            default -> {
                float r = 2 + s.fuerza * (1 - (1 - k) * (1 - k));
                aro(b, en(ms, s.a.add(0, 0.6, 0)), r, 0xFFA848, 1 - k);
                aro(b, en(ms, s.a.add(0, 1.2, 0)), r * 0.7f, s.color, 1 - k);
                brillo(b, en(ms, s.a.add(0, 1, 0)), s.fuerza * 0.6f * (1 - k), 0xFFD090, (1 - k) * (1 - k));
            }
        }
    }

    /** Un rayo en zigzag de un sitio a otro. Cada semilla da un camino distinto. */
    static void relampago(PoseStack ms, MultiBufferSource b, Vec3 de, Vec3 a, float salta, float ancho, int semilla, int color, float alfa) {
        Vec3 d = a.subtract(de), ojo = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        int n = Mth.clamp((int) (d.length() * 1.6), 4, 24);
        VertexConsumer vc = b.getBuffer(LuzEnjambre.HAZ);
        Vec3 antes = de;
        for (int i = 1; i <= n; i++) {
            double k = (double) i / n, s = i == n ? 0 : salta * Math.min(1, d.length() / 4 + 0.3);
            Vec3 q = de.add(d.scale(k)).add((Celulas.azar(semilla + i, 1) - 0.5) * 2 * s, (Celulas.azar(semilla + i, 2) - 0.5) * 2 * s, (Celulas.azar(semilla + i, 3) - 0.5) * 2 * s);
            LuzEnjambre.haz(vc, ms.last().pose(), antes, q, ojo, ancho, (color >> 16 & 255) / 255f, (color >> 8 & 255) / 255f, (color & 255) / 255f, alfa);
            antes = q;
        }
    }

    /** El calambre: los cables de la red le aprietan y los rayos le recorren de arriba abajo. */
    static void calambre(PoseStack ms, MultiBufferSource b, LivingEntity p, float pt) {
        Vec3 o = p.getPosition(pt);
        float t = p.tickCount + pt, h = p.getBbHeight(), r = p.getBbWidth() * 0.72f;
        PoseStack.Pose q = en(ms, o);
        VertexConsumer vc = b.getBuffer(Celulas.tipo());
        for (int i = 0; i < 5; i++) {
            float y = h * (0.14f + 0.18f * i), ax = 0, ay = 0, az = 0;
            for (int j = 0; j <= 10; j++) {
                float a = j * Mth.TWO_PI / 10 + i, x = Mth.cos(a) * r, yy = y + 0.07f * Mth.sin(a * 2 + i * 1.7f), z = Mth.sin(a) * r;
                if (j > 0)
                    Celulas.palo(vc, q, ax, ay, az, x, yy, z, 0.03f, 0.03f, Celulas.LUZ + 4, Celulas.mezcla(0x9CE0FF, 0.55f + 0.45f * Mth.sin(t * 1.3f + j + i * 2)), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
                ax = x;
                ay = yy;
                az = z;
            }
        }
        for (int i = 0; i < 6; i++) {
            int n = (int) (t / 2) * 7 + i * 41;
            float a = Celulas.azar(n, 1) * Mth.TWO_PI, c = a + 1.2f + Celulas.azar(n, 2);
            relampago(ms, b, o.add(Mth.cos(a) * r, h * Celulas.azar(n, 3), Mth.sin(a) * r), o.add(Mth.cos(c) * r, h * Celulas.azar(n, 4), Mth.sin(c) * r), 0.2f, 0.035f, n, 0x9CD8FF, 0.9f);
        }
        brillo(b, en(ms, o.add(0, h * 0.55, 0)), 1.1f + 0.2f * Mth.sin(t * 1.7f), 0x6CB8FF, 0.35f);
    }

    /** Piezas que dan vueltas alrededor de algo, cubriéndolo de arriba abajo. Con el origen en sus pies. */
    static void remolino(VertexConsumer vc, PoseStack.Pose p, float ancho, float alto, int cuantas, float fuerza, float t, int color, int luz) {
        for (int i = 0; i < cuantas; i++) {
            float r1 = Celulas.azar(i, 1), y = alto * (Celulas.azar(i, 2) + 0.06f * Mth.sin(t * 0.2f + i)), va = i % 3 == 0 ? -1 : 1, a = Celulas.azar(i, 3) * Mth.TWO_PI + t * (0.1f + 0.22f * r1) * va, q = (y / alto - 0.5f) * 2;
            // más ancho por el medio, como si lo envolviera
            float r = ancho * (0.72f + 0.4f * Mth.sqrt(Math.max(0, 1 - q * q))) + 0.07f * Mth.sin(t * 0.3f + i * 2), s = (0.08f + 0.075f * Celulas.azar(i, 4)) * Math.min(1, fuerza * 1.5f);
            if (Celulas.azar(i, 5) > 0.25f + 0.75f * fuerza)
                continue;
            boolean luce = i % 7 == 0;
            Celulas.vuela(vc, p, Mth.cos(a) * r, y, Mth.sin(a) * r, -Mth.sin(a) * va, 0.5f * Mth.sin(t * 0.13f + i * 1.7f), Mth.cos(a) * va, s, luce, luce ? color : acero(i), luz);
        }
    }

    /** El cuerpo salta en pedazos, los pedazos caen al suelo y vuelven arrastrándose al núcleo. */
    private static void revienta(PoseStack ms, MultiBufferSource b, Level l, Suceso s, float t, float k, int luz, float pt) {
        LivingEntity q = s.quien(l);
        Vec3 meta = (q == null ? s.a.add(0, -0.7, 0) : q.getPosition(pt).add(0, 0.2, 0)).subtract(s.a);
        PoseStack.Pose p = en(ms, s.a);
        VertexConsumer vc = b.getBuffer(Celulas.tipo());
        float suelo = -0.84f;
        for (int i = 0; i < 260; i++) {
            float a = Celulas.azar(i, 1) * Mth.TWO_PI, v = 0.05f + 0.2f * Celulas.azar(i, 2), y0 = (Celulas.azar(i, 3) - 0.5f) * 1.7f, vy = 0.1f + 0.34f * Celulas.azar(i, 4), g = 0.035f;
            // cuándo toca el suelo: se queda donde cayó
            float cae = (vy + Mth.sqrt(vy * vy + 2 * g * (y0 - suelo))) / g, vuela = Math.min(t, cae), r = 0.15f + v * vuela, y = Math.max(suelo + 0.03f, y0 + vy * vuela - g * vuela * vuela / 2);
            float x = Mth.cos(a) * r, z = Mth.sin(a) * r, lado = 0.045f + 0.035f * Celulas.azar(i, 5), vuelve = Mth.clamp((t - s.dura * (0.32f + 0.42f * Celulas.azar(i, 6))) / (s.dura * 0.24f), 0, 1), e = vuelve * vuelve * (3 - 2 * vuelve);
            if (vuelve >= 1)
                continue;
            if (e > 0) {
                x = Mth.lerp(e, x, (float) meta.x);
                y = Mth.lerp(e, y, (float) meta.y) + 0.12f * Math.abs(Mth.sin(e * 14 + i)) * (1 - e);
                z = Mth.lerp(e, z, (float) meta.z);
            }
            boolean luce = i % 8 == 0;
            // en el aire da tumbos; en el suelo queda tendida; y al volver corre hacia el núcleo
            float gira = e > 0 ? (float) Mth.atan2(meta.x - x, meta.z - z) + 0.4f * Mth.sin(t * 0.9f + i) : vuela < cae ? t * 0.5f * (Celulas.azar(i, 7) - 0.5f) : i;
            Celulas.nanite(vc, p, x, y, z, lado * 2.5f, gira, vuela < cae ? t * 0.4f : 0, luce, luce ? s.color : acero(i), luz);
        }
        if (t < 14) {
            brillo(b, p, 2.4f * (1 - t / 14), s.color, 1 - t / 14);
            aro(b, en(ms, s.a.add(0, -0.8, 0)), 4.5f * t / 14, s.color, 1 - t / 14);
        }
    }

    private static void aro(MultiBufferSource b, PoseStack.Pose p, float t, int color, float a) {
        LuzEnjambre.aro(b.getBuffer(LuzEnjambre.ONDA), p.pose(), t, (color >> 16 & 255) / 255f, (color >> 8 & 255) / 255f, (color & 255) / 255f, a);
    }

    /** Una púa de metal que se estrecha hacia la punta, con los filos encendidos. */
    private static void pincho(VertexConsumer vc, PoseStack.Pose p, float x, float z, float talla, float sube, int n, int color, int luz) {
        if (sube <= 0.01f)
            return;
        float alto = 2.45f * talla * sube;
        Metal.pua(vc, p, x, -0.06f, z, x * 0.35f + 0.1f * alto * (Celulas.azar(n, 4) - 0.5f), alto, z * 0.35f + 0.1f * alto * (Celulas.azar(n, 5) - 0.5f), (0.05f + 0.27f * talla) * Math.min(1, sube * 1.3f), 0.1f * (Celulas.azar(n, 3) - 0.5f), n, color, luz);
        // las nanites que trepan por ella
        for (int i = 0; i < 7; i++) {
            float q = Mth.frac(Celulas.azar(n + i, 6) + sube * 0.8f), a = Celulas.azar(n + i, 7) * Mth.TWO_PI, r = (0.06f + 0.26f * talla) * (1 - q * 0.85f) * 0.8f;
            Celulas.nanite(vc, p, x * (1 + 0.35f * q) + Mth.cos(a) * r, alto * q, z * (1 + 0.35f * q) + Mth.sin(a) * r, 0.1f, a, -1.3f, i % 3 == 0, i % 3 == 0 ? color : acero(n + i), luz);
        }
    }

    /** Un montón de piezas que van de un sitio a otro en curva, cada una a su aire. */
    private static void vuelve(VertexConsumer vc, PoseStack ms, Suceso s, Vec3 a, float k, int cuantas, float ancho, float lado, int color, int luz) {
        PoseStack.Pose p = en(ms, s.a);
        Vec3 d = a.subtract(s.a);
        for (int i = 0; i < cuantas; i++) {
            float q = Mth.clamp(k * 1.6f - 0.6f * Celulas.azar(i, 1), 0, 1), e = q * q * (3 - 2 * q), f = 1 - e, an = Celulas.azar(i, 2) * 50 + q * 5, arco = Mth.sin(e * Mth.PI) * 0.5f;
            if (q >= 1)
                continue;
            double x = d.x * e + Mth.cos(an) * (ancho * f * Celulas.azar(i, 3) + arco * 0.4f), y = d.y * e + (Celulas.azar(i, 4) - 0.5f) * 2 * ancho * f + arco, z = d.z * e + Mth.sin(an) * (ancho * f * Celulas.azar(i, 3) + arco * 0.4f);
            boolean suyo = i % 3 == 0;
            float h = lado * 1.3f * Celulas.fina(p, (float) x, (float) y, (float) z);
            Celulas.vuela(vc, p, (float) x, (float) y, (float) z, (float) d.x - 0.4f * Mth.sin(an), (float) d.y + 0.5f * Mth.cos(e * Mth.PI), (float) d.z + 0.4f * Mth.cos(an), h, false, suyo ? Celulas.mezcla(color, 1) : acero(i), luz);
        }
    }

    /** El cubo de piezas que queda donde estaba el bloque: se encoge y se va a la mano. */
    private static void deshecho(VertexConsumer vc, PoseStack ms, Suceso s, Vec3 a, float t, int luz) {
        if (encima(s.a))
            return;
        PoseStack.Pose p = en(ms, s.a);
        int lado = (int) s.fuerza, n = s.semilla;
        float espera = Math.max(0, s.dura - 15), celda = 1f / lado;
        Vec3 d = a.subtract(s.a);
        for (int i = 0; i < lado; i++)
            for (int j = 0; j < lado; j++)
                for (int q = 0; q < lado; q++) {
                    n++;
                    float k = Mth.clamp((t - espera - 5 * Celulas.azar(n, 1)) / 10, 0, 1), e = k * k, f = 1 - e, arco = Mth.sin(e * Mth.PI) * (0.25f + 0.35f * Celulas.azar(n, 2));
                    if (k >= 1)
                        continue;
                    float an = n * 2.1f + k * 6;
                    double x = ((i + 0.5f) * celda - 0.5f) * f + d.x * e + Mth.cos(an) * arco, y = ((j + 0.5f) * celda - 0.5f) * f + d.y * e + arco * 0.7f, z = ((q + 0.5f) * celda - 0.5f) * f + d.z * e + Mth.sin(an) * arco;
                    float l = celda * (0.98f - 0.72f * Math.min(1, k * 1.6f)) / 2;
                    boolean suyo = n % 2 == 0;
                    if (k < 0.2f)
                        Celulas.caja(vc, p, (float) x, (float) y, (float) z, l, l, l, k * 5 * Celulas.azar(n, 3), k * 4, (suyo ? Celulas.CLARO : Celulas.METAL) + n % 8, suyo ? Celulas.mezcla(s.color, 1) : Celulas.mezcla(0xFFFFFF, 0.9f), luz, OverlayTexture.NO_OVERLAY);
                    else
                        // y se parte en dos nanites que salen volando
                        for (int g = 0; g < 2; g++)
                            Celulas.vuela(vc, p, (float) x + g * 0.07f * Mth.cos(an), (float) y + g * 0.05f, (float) z + g * 0.07f * Mth.sin(an), (float) d.x - 0.5f * Mth.sin(an), (float) d.y + 0.6f * Mth.cos(e * Mth.PI), (float) d.z + 0.5f * Mth.cos(an), l * 1.9f, false, suyo ? Celulas.mezcla(s.color, 1) : acero(n), luz);
                }
    }

    // ------------------------------------------------------------------ absorber

    private static void absorber(PoseStack ms, MultiBufferSource b, Level l, LivingEntity p, Cuerpo c, float pt) {
        BlockState st = l.getBlockState(c.blanco);
        float q = Mth.clamp((c.avance + pt) / c.total, 0, 1), t = p.tickCount + pt;
        Vec3 mano = mano(p, pt), centro = c.blanco.getCenter(), toca = centro.relative(Direction.from3DDataValue(c.cara), 0.5);
        VertexConsumer vc = b.getBuffer(Celulas.tipo());
        if (c.enchufado) {
            // la energía sale a chorro hacia la mano
            corriente(vc, ms, l, toca, mano, t, 34, c.color, true, 1);
            brillo(b, en(ms, toca), 0.45f + 0.08f * Mth.sin(t * 1.7f), c.color, 0.8f);
            return;
        }
        if (st.isAir())
            return;
        Devorar como = p instanceof Player x ? Absorber.modo(x, c) : Devorar.UNO;
        int modo = como.ordinal();
        Zona z = ZONAS.get(p.getId());
        if (z == null || !z.blanco.equals(c.blanco) || z.modo != modo || z.cara != c.cara)
            ZONAS.put(p.getId(), z = new Zona(c.blanco, c.cara, modo, como.zona(l, c.blanco, Direction.from3DDataValue(c.cara))));
        int n = z.bloques.size(), celdas = n > 30 ? 2 : n > 9 ? 3 : 4;
        double lejos = 1;
        for (BlockPos x : z.bloques)
            lejos = Math.max(lejos, Math.sqrt(x.distSqr(c.blanco)));
        for (BlockPos x : z.bloques)
            cubrir(vc, ms, l, x, toca, q, celdas, t, c, (float) (Math.sqrt(x.distSqr(c.blanco)) / lejos));
        // y lo que ya se ha soltado va entrando por la mano
        corriente(vc, ms, l, toca, mano, t, 26, tinte(l, c.blanco, st), false, Mth.clamp(q * 4, 0, 1));
        brillo(b, en(ms, toca), 0.3f + 0.25f * q, c.color, 0.45f);
    }

    /** Las piezas que trepan por las caras de un bloque hasta taparlo. */
    private static void cubrir(VertexConsumer vc, PoseStack ms, Level l, BlockPos x, Vec3 toca, float q, int celdas, float t, Cuerpo c, float lejos) {
        if (encima(x.getCenter()))
            return;
        PoseStack.Pose p = en(ms, Vec3.atLowerCornerOf(x));
        float celda = 1f / celdas;
        int base = x.hashCode() & 0xFFFF;
        for (Direction d : Direction.values()) {
            BlockPos v = x.relative(d);
            if (l.getBlockState(v).isSolidRender(l, v))
                continue;
            int luz = LevelRenderer.getLightColor(l, v);
            for (int i = 0; i < celdas; i++)
                for (int j = 0; j < celdas; j++) {
                    int n = base + d.ordinal() * 64 + i * 8 + j;
                    float a = (i + 0.5f) * celda, e = (j + 0.5f) * celda, r = Celulas.azar(n, 1);
                    float px = d.getAxis() == Direction.Axis.X ? d.getStepX() > 0 ? 1 : 0 : a, py = d.getAxis() == Direction.Axis.Y ? d.getStepY() > 0 ? 1 : 0 : d.getAxis() == Direction.Axis.X ? a : e, pz = d.getAxis() == Direction.Axis.Z ? d.getStepZ() > 0 ? 1 : 0 : e;
                    if (d.getAxis() == Direction.Axis.X) {
                        py = a;
                        pz = e;
                    }
                    double dx = x.getX() + px - toca.x, dy = x.getY() + py - toca.y, dz = x.getZ() + pz - toca.z;
                    // primero lo que toca la mano, y de ahí hacia fuera
                    float cuando = 0.55f * lejos + 0.3f * Mth.clamp((float) Math.sqrt(dx * dx + dy * dy + dz * dz) / 1.9f, 0, 1) + 0.12f * r, k = Mth.clamp((q - cuando * 0.85f) * 7, 0, 1);
                    if (k <= 0)
                        continue;
                    float late = 0.5f + 0.5f * Mth.sin(t * 0.5f + r * 9 + a * 4), s = celda * (0.35f + 0.62f * Mth.clamp(k * 2.2f - 1.2f, 0, 1)) / 2, sale = 0.01f + 0.035f * late * k, g = 0.05f;
                    boolean brilla = r > 0.86f;
                    if (k < 0.55f) {
                        // todavía van corriendo por la cara hacia su sitio
                        float f = 1 - k / 0.55f, ex = d.getAxis() == Direction.Axis.X ? 0 : (float) -dx * 0.5f * f, ey = d.getAxis() == Direction.Axis.Y ? 0 : (float) -dy * 0.5f * f, ez = d.getAxis() == Direction.Axis.Z ? 0 : (float) -dz * 0.5f * f, w = 0.07f * Mth.sin(t * 0.8f + n);
                        for (int par = 0; par < 2; par++)
                            Celulas.vuela(vc, p, px + ex + d.getStepX() * 0.03f + (par == 0 ? w : -w) * (d.getAxis() == Direction.Axis.X ? 0 : 1), py + ey + d.getStepY() * 0.03f, pz + ez + d.getStepZ() * 0.03f + (par == 0 ? -w : w) * (d.getAxis() == Direction.Axis.Z ? 0 : 1), -ex + w, -ey, -ez + w * 0.7f, 0.5f * celda, brilla && par == 0,
                                    brilla && par == 0 ? c.color : acero(n + par), luz);
                        continue;
                    }
                    Celulas.caja(vc, p, px + d.getStepX() * sale, py + d.getStepY() * sale, pz + d.getStepZ() * sale, d.getAxis() == Direction.Axis.X ? g : s, d.getAxis() == Direction.Axis.Y ? g : s, d.getAxis() == Direction.Axis.Z ? g : s, 0, 0,
                            brilla ? Celulas.LUZ + n % 4 : Celulas.METAL + n % 8, brilla ? Celulas.mezcla(c.color, 0.6f + 0.4f * late) : Celulas.mezcla(0xFFFFFF, 0.7f + 0.3f * r), brilla ? LightTexture.FULL_BRIGHT : luz, OverlayTexture.NO_OVERLAY);
                }
        }
    }

    /** Piezas en fila, en curva, del bloque a la mano. */
    private static void corriente(VertexConsumer vc, PoseStack ms, Level l, Vec3 de, Vec3 a, float t, int cuantas, int color, boolean luz, float fuerza) {
        if (fuerza <= 0.01f)
            return;
        PoseStack.Pose p = en(ms, de);
        Vec3 d = a.subtract(de);
        int claro = luz(l, a);
        for (int i = 0; i < cuantas; i++) {
            float q = Mth.frac(t * 0.055f * (0.8f + 0.4f * Celulas.azar(i, 1)) + Celulas.azar(i, 2)), ab = Mth.sin(q * Mth.PI), an = q * 9 + Celulas.azar(i, 3) * 6.3f + t * 0.05f, r = ab * (0.05f + 0.16f * Celulas.azar(i, 4));
            float lado = (0.05f + 0.06f * Celulas.azar(i, 5)) * (1 - 0.45f * q) * Math.min(1, q * 8) * fuerza;
            boolean suyo = luz || i % 2 == 0;
            Celulas.vuela(vc, p, (float) (d.x * q) + Mth.cos(an) * r, (float) (d.y * q) + Mth.sin(an) * r + ab * 0.12f, (float) (d.z * q) + Mth.sin(an + 1) * r, (float) d.x - Mth.sin(an) * r * 6, (float) d.y + Mth.cos(an) * r * 6, (float) d.z + Mth.cos(an + 1) * r * 6, lado * 1.3f, luz, suyo ? Celulas.mezcla(color, 1) : acero(i), claro);
        }
    }

    // ------------------------------------------------------------------ el tentáculo

    private static void tentaculo(PoseStack ms, MultiBufferSource b, Level l, Vec3 de, Vec3 a, float cuanto, Cuerpo c, float t, float punta) {
        if (cuanto <= 0.02f)
            return;
        Vec3 d = a.subtract(de).scale(cuanto);
        double largo = d.length();
        if (largo < 0.1)
            return;
        Vec3 u = d.scale(1 / largo), lado = Math.abs(u.y) > 0.95 ? new Vec3(1, 0, 0) : u.cross(new Vec3(0, 1, 0)).normalize(), alto = lado.cross(u);
        int n = Mth.clamp((int) (largo * 5), 8, 70);
        PoseStack.Pose p = en(ms, de);
        VertexConsumer vc = b.getBuffer(Celulas.tipo());
        float lx = (float) lado.x, ly = (float) lado.y, lz = (float) lado.z, hx = (float) alto.x, hy = (float) alto.y, hz = (float) alto.z, ga = 0;
        Vec3 antes = null;
        int canto = Celulas.entre(0xC8D8E8, c.color, 0.4f);
        for (int i = 0; i <= n; i++) {
            float q = (float) i / n, suelto = Mth.sin(q * Mth.PI), w = suelto * (0.22f + 0.3f * (1 - cuanto)), s1 = Mth.sin(q * 9 - t * 0.7f) * w, s2 = Mth.cos(q * 7 - t * 0.55f) * w;
            Vec3 x = d.scale(q).add(lado.scale(s1)).add(alto.scale(s2));
            // se estrecha hacia la punta, y lo que traga va pasando en bultos hacia el brazo
            float traga = Math.max(0, Mth.sin(q * 16 + t * 0.55f)), g = (0.13f - 0.065f * q + 0.035f * traga * traga * traga) * fino(de.add(x));
            int luz = i % 4 == 0 ? luz(l, de.add(x)) : ultima;
            ultima = luz;
            if (antes != null)
                Metal.tubo(vc, p, (float) antes.x, (float) antes.y, (float) antes.z, ga, (float) x.x, (float) x.y, (float) x.z, g, lx, ly, lz, hx, hy, hz, i, Celulas.mezcla(0xFFFFFF, 0.62f + 0.12f * (i % 2)), canto, Celulas.mezcla(c.color, 0.7f + 0.3f * Mth.sin(q * 16 + t * 0.55f)), i * 0.38f, luz);
            antes = x;
            ga = g;
            if (i % 2 == 0) {
                float an = i * 1.9f - t * 0.25f, r = g * 1.15f;
                Vec3 o = x.add(lado.scale(Mth.cos(an) * r)).add(alto.scale(Mth.sin(an) * r));
                Celulas.vuela(vc, p, (float) o.x, (float) o.y, (float) o.z, (float) -u.x, (float) -u.y, (float) -u.z, 0.11f * Math.min(1, g * 9), i % 6 == 0, i % 6 == 0 ? c.color : acero(i), luz);
            }
        }
        // la garra del final: tres garfios que se cierran
        float abre = 0.13f + 0.03f * Mth.sin(t * 0.3f);
        for (int i = 0; i < 3; i++) {
            float an = i * Mth.TWO_PI / 3 + t * 0.06f;
            Vec3 f = lado.scale(Mth.cos(an)).add(alto.scale(Mth.sin(an))), o = d.add(f.scale(0.04)), m = d.add(f.scale(abre)).add(u.scale(0.12)), z = d.add(f.scale(0.03)).add(u.scale(0.3)), tg = u.cross(f);
            Anatomia.tramo(vc, p, (float) o.x, (float) o.y, (float) o.z, (float) m.x, (float) m.y, (float) m.z, (float) tg.x, (float) tg.y, (float) tg.z, 0.05f, 0.03f, 0.045f, 0.028f, Anatomia.FILO, 0xFFE4E8F0, ultima, OverlayTexture.NO_OVERLAY);
            Anatomia.tramo(vc, p, (float) m.x, (float) m.y, (float) m.z, (float) z.x, (float) z.y, (float) z.z, (float) tg.x, (float) tg.y, (float) tg.z, 0.045f, 0.028f, 0.004f, 0.004f, Anatomia.FILO, 0xFFF0F4FA, ultima, OverlayTexture.NO_OVERLAY);
        }
        brillo(b, en(ms, de.add(d)), 0.35f + punta * 0.3f, c.color, 0.4f);
    }

    private static int ultima = LightTexture.FULL_BRIGHT;

    /** El trozo que se enrosca en lo que ha cogido. */
    private static void enroscado(PoseStack ms, MultiBufferSource b, Level l, LivingEntity v, Cuerpo c, float pt) {
        PoseStack.Pose p = en(ms, v.getPosition(pt));
        VertexConsumer vc = b.getBuffer(Celulas.tipo());
        int luz = luz(l, v.position()), n = Mth.clamp((int) (v.getBbWidth() * 45), 28, 80), canto = Celulas.entre(0xC8D8E8, c.color, 0.4f);
        float r = v.getBbWidth() * 0.62f + 0.06f, t = v.tickCount + pt, ax = 0, ay = 0, az = 0, ga = 0;
        for (int i = 0; i <= n; i++) {
            float q = (float) i / n, a = q * Mth.TWO_PI * 2.6f + t * 0.06f, s = Mth.sin(a), k = Mth.cos(a), y = v.getBbHeight() * (0.28f + 0.5f * q), g = 0.085f * (1 - 0.75f * q * q) * (1 + 0.15f * Mth.sin(i * 0.6f - t * 0.5f)), rr = r + 0.03f * Mth.sin(t * 0.25f);
            if (i > 0)
                Metal.tubo(vc, p, ax, ay, az, ga, k * rr, y, s * rr, g, k, 0, s, 0, 1, 0, i, Celulas.mezcla(0xFFFFFF, 0.62f + 0.12f * (i % 2)), canto, Celulas.mezcla(c.color, 0.95f), i * 0.38f, luz);
            ax = k * rr;
            ay = y;
            az = s * rr;
            ga = g;
        }
    }
}
