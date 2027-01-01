package com.voltaje.heroe.client;

import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.voltaje.heroe.VoltajeHeroe;
import com.voltaje.heroe.red.Red;
import com.voltaje.heroe.traje.Armas;
import com.voltaje.heroe.traje.EnTrajeEntity;
import com.voltaje.heroe.traje.Puesto;
import com.voltaje.heroe.traje.TrajeItem;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

/** Los rayos, las ondas y los estallidos, que duran lo que dura un parpadeo. */
@EventBusSubscriber(modid = VoltajeHeroe.MOD_ID, value = Dist.CLIENT)
public final class RayosCliente {

    private static final class Suceso {
        final Red.Efecto e;
        Vec3 de;
        int edad = 0;
        final int dura;

        Suceso(Red.Efecto e, Vec3 de, int dura) {
            this.e = e;
            this.de = de;
            this.dura = dura;
        }
    }

    private static final List<Suceso> SUCESOS = new ArrayList<>();
    private static final RandomSource AZAR = RandomSource.create();

    private RayosCliente() {
    }

    public static void nuevo(Red.Efecto e) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null)
            return;
        Entity q = mc.level.getEntity(e.quien());
        switch (e.que()) {
            case Red.RAYO_D, Red.RAYO_I -> {
                boolean izq = e.que() == Red.RAYO_I;
                Puesto x = Puesto.si(q);
                if (x != null && q != mc.player) {
                    x.apunta = 12;
                    x.izquierda = izq;
                }
                SUCESOS.add(new Suceso(e, q instanceof LivingEntity l ? mano(l, izq, 1) : e.a(), 7));
            }
            case Red.LLAMA -> {
                if (!(q instanceof LivingEntity l))
                    return;
                Puesto x = Puesto.si(q);
                if (x != null && q != mc.player) {
                    x.apunta = 6;
                    x.izquierda = false;
                }
                Vec3 de = mano(l, false, 1), d = e.a().subtract(de).normalize();
                for (int i = 0; i < 9; i++) {
                    double v = 0.55 + AZAR.nextDouble() * 0.35;
                    Vec3 w = d.add(AZAR.nextGaussian() * 0.06, AZAR.nextGaussian() * 0.06, AZAR.nextGaussian() * 0.06).scale(v), s = de.add(d.scale(0.5 + AZAR.nextDouble() * 0.6));
                    mc.level.addParticle(i % 5 == 0 ? ParticleTypes.LARGE_SMOKE : i % 3 == 0 ? ParticleTypes.SMALL_FLAME : ParticleTypes.FLAME, s.x, s.y, s.z, w.x, w.y, w.z);
                }
            }
            case Red.ONDA -> SUCESOS.add(new Suceso(e, e.a(), 16));
            case Red.ESTALLIDO -> SUCESOS.add(new Suceso(e, e.a(), 9));
            case Red.BOOM -> SUCESOS.add(new Suceso(e, q == null ? Vec3.ZERO : q.getLookAngle(), 14));
            default -> SUCESOS.add(new Suceso(e, q == null ? e.a() : q.position(), 8));
        }
    }

    /** De dónde sale el rayo: en primera persona, de la mano que se ve. */
    static Vec3 mano(LivingEntity e, boolean izq, float pt) {
        Minecraft mc = Minecraft.getInstance();
        if (e == mc.player && mc.options.getCameraType().isFirstPerson()) {
            Vec3 m = e.getViewVector(pt), der = new Vec3(-m.z, 0, m.x);
            der = der.lengthSqr() < 1e-5 ? new Vec3(1, 0, 0) : der.normalize();
            Vec3 alto = der.cross(m);
            return e.getEyePosition(pt).add(m.scale(0.95)).add(der.scale(izq ? -0.3 : 0.3)).add(alto.scale(-0.26));
        }
        return Armas.mano(e, izq);
    }

    static void tick() {
        SUCESOS.removeIf(s -> ++s.edad > s.dura);
        if (Minecraft.getInstance().level == null)
            SUCESOS.clear();
    }

    // ------------------------------------------------------------------ el dibujo

    @SubscribeEvent
    public static void dibujar(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES)
            return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null)
            return;
        float pt = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        Vec3 ojo = event.getCamera().getPosition();
        PoseStack ms = event.getPoseStack();
        MultiBufferSource.BufferSource b = mc.renderBuffers().bufferSource();
        for (Suceso s : SUCESOS)
            suceso(ms, b, s, ojo, Math.clamp((s.edad + pt) / s.dura, 0, 1), pt);
        for (Entity e : mc.level.entitiesForRendering()) {
            if (e instanceof Player p) {
                Puesto x = Puesto.listo(p);
                if (x == null)
                    continue;
                if (x.unirrayo >= Puesto.CARGA)
                    chorro(ms, b, p, ojo, TrajeItem.color(x.traje(), 2), pt, x.unirrayo - Puesto.CARGA + pt);
                if (x.escudo)
                    escudo(ms, b, p, ojo, TrajeItem.color(x.traje(), 2), pt);
            } else if (e instanceof EnTrajeEntity t && t.conElPecho() && t.pecho >= 24)
                chorro(ms, b, t, ojo, t.luz(), pt, t.pecho - 24 + pt);
        }
        b.endBatch(LuzHeroe.HAZ);
        b.endBatch(LuzHeroe.BRILLO);
        b.endBatch(LuzHeroe.ONDA);
    }

    private static Matrix4f en(PoseStack ms, Vec3 a, Vec3 ojo) {
        ms.pushPose();
        ms.translate(a.x - ojo.x, a.y - ojo.y, a.z - ojo.z);
        Matrix4f m = new Matrix4f(ms.last().pose());
        ms.popPose();
        return m;
    }

    private static void suceso(PoseStack ms, MultiBufferSource b, Suceso s, Vec3 ojo, float k, float pt) {
        float r = (s.e.color() >> 16 & 255) / 255f, g = (s.e.color() >> 8 & 255) / 255f, az = (s.e.color() & 255) / 255f, queda = (1 - k) * (1 - k), f = s.e.fuerza();
        switch (s.e.que()) {
            case Red.RAYO_D, Red.RAYO_I -> {
                Entity q = Minecraft.getInstance().level.getEntity(s.e.quien());
                if (q instanceof LivingEntity l)
                    s.de = mano(l, s.e.que() == Red.RAYO_I, pt);
                rayo(ms, b, s.de, s.e.a(), ojo, 0.34f * f * (0.5f + 0.5f * queda), r, g, az, queda);
                Vec3 luz = s.e.a().add(s.de.subtract(s.e.a()).normalize().scale(0.3));
                LuzHeroe.cruz(b.getBuffer(LuzHeroe.BRILLO), en(ms, luz, ojo), (0.5f + 1.3f * f) * (0.6f + 0.6f * k), r, g, az, queda);
                LuzHeroe.cruz(b.getBuffer(LuzHeroe.BRILLO), en(ms, luz, ojo), (0.25f + 0.6f * f) * (0.6f + 0.6f * k), 1, 1, 1, queda);
            }
            case Red.ONDA -> {
                float t = f * (1 - (1 - k) * (1 - k)) * 1.4f;
                Matrix4f m = en(ms, s.e.a().add(0, 0.12, 0), ojo);
                LuzHeroe.aro(b.getBuffer(LuzHeroe.ONDA), m, t, r, g, az, queda);
                LuzHeroe.aro(b.getBuffer(LuzHeroe.ONDA), m, t * 0.7f, 1, 1, 1, queda * 0.7f);
            }
            case Red.ESTALLIDO -> {
                Matrix4f m = en(ms, s.e.a(), ojo);
                LuzHeroe.cruz(b.getBuffer(LuzHeroe.BRILLO), m, f * (0.8f + 1.4f * k), r, g, az, queda);
                LuzHeroe.cruz(b.getBuffer(LuzHeroe.BRILLO), m, f * (0.5f + 0.6f * k), 1, 1, 1, queda * queda);
            }
            case Red.BOOM -> {
                // un anillo de aire, atravesado por quien vuela
                ms.pushPose();
                ms.translate(s.e.a().x - ojo.x, s.e.a().y - ojo.y, s.e.a().z - ojo.z);
                ms.mulPose(new org.joml.Quaternionf().rotationTo(0, 1, 0, (float) s.de.x, (float) s.de.y, (float) s.de.z));
                LuzHeroe.aro(b.getBuffer(LuzHeroe.ONDA), ms.last().pose(), 1 + f * 1.6f * k, 1, 1, 1, queda);
                LuzHeroe.aro(b.getBuffer(LuzHeroe.ONDA), ms.last().pose(), 1 + f * k, 0.8f, 0.9f, 1, queda * 0.8f);
                ms.popPose();
            }
            default -> {
                Vec3 m = s.de.add(0, 1.2, 0), d = s.e.a().subtract(m).normalize();
                LuzHeroe.cruz(b.getBuffer(LuzHeroe.BRILLO), en(ms, m.add(d.scale(1.1)), ojo), 0.5f + 0.9f * k, r, g, az, queda);
            }
        }
    }

    /** Un rayo: el halo de color, el centro blanco y unas chispas que se enroscan. */
    private static void rayo(PoseStack ms, MultiBufferSource b, Vec3 de, Vec3 a, Vec3 ojo, float ancho, float r, float g, float az, float alfa) {
        Matrix4f m = ms.last().pose();
        Vec3 o = Vec3.ZERO, x = de.subtract(ojo), y = a.subtract(ojo);
        VertexConsumer vc = b.getBuffer(LuzHeroe.HAZ);
        LuzHeroe.haz(vc, m, x, y, o, ancho * 2.4f, r, g, az, alfa * 0.55f);
        LuzHeroe.haz(vc, m, x, y, o, ancho, r, g, az, alfa);
        LuzHeroe.haz(vc, m, x, y, o, ancho * 0.45f, 1, 1, 1, alfa);
        Vec3 d = y.subtract(x), n = d.cross(new Vec3(0.3, 1, 0.2)).normalize(), n2 = d.normalize().cross(n);
        int trozos = (int) Mth.clamp(d.length() * 0.8, 3, 26);
        for (int h = 0; h < 2; h++) {
            Vec3 antes = x;
            double fase = AZAR.nextDouble() * 6.28;
            for (int i = 1; i <= trozos; i++) {
                double t = (double) i / trozos, an = fase + i * 1.3, ra = ancho * 1.2 * Math.sin(Math.PI * t) * (0.6 + AZAR.nextDouble() * 0.7);
                Vec3 p = x.add(d.scale(t)).add(n.scale(Math.cos(an) * ra)).add(n2.scale(Math.sin(an) * ra));
                LuzHeroe.haz(vc, m, antes, p, o, ancho * 0.16f, r * 0.5f + 0.5f, g * 0.5f + 0.5f, az * 0.5f + 0.5f, alfa * 0.8f);
                antes = p;
            }
        }
    }

    /** El unirrayo, mientras dure. */
    private static void chorro(PoseStack ms, MultiBufferSource b, LivingEntity e, Vec3 ojo, int color, float pt, float t) {
        Vec3 mira = e.getViewVector(pt), de = e.getPosition(pt).add(0, 1.2 * e.getScale(), 0).add(Vec3.directionFromRotation(0, e.getViewYRot(pt)).scale(0.32 * e.getScale()));
        boolean mia = e == Minecraft.getInstance().player && Minecraft.getInstance().options.getCameraType().isFirstPerson();
        if (mia) {
            // de justo debajo de la vista, para que no se vea dónde empieza
            Vec3 der = new Vec3(-mira.z, 0, mira.x);
            der = der.lengthSqr() < 1e-5 ? new Vec3(1, 0, 0) : der.normalize();
            de = e.getEyePosition(pt).add(mira.scale(0.45)).add(der.cross(mira).scale(-0.55));
        }
        Vec3 fin = Armas.pecho(e).add(mira.scale(Armas.ALCANCE));
        HitResult h = e.level().clip(new ClipContext(Armas.pecho(e), fin, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, e));
        if (h.getType() != HitResult.Type.MISS)
            fin = h.getLocation();
        float r = (color >> 16 & 255) / 255f, g = (color >> 8 & 255) / 255f, az = (color & 255) / 255f, sube = Mth.clamp(t / 5, 0, 1), late = 0.85f + 0.15f * Mth.sin(t * 1.9f);
        // el resplandor, un poco separado de la pared para que no lo tape
        Vec3 luz = fin.subtract(mira.scale(0.35));
        rayo(ms, b, de, fin, ojo, 0.75f * sube * late * e.getScale(), r, g, az, 1);
        float q = 2.8f * sube * late * e.getScale();
        LuzHeroe.cruz(b.getBuffer(LuzHeroe.BRILLO), en(ms, luz, ojo), q, r, g, az, 1);
        LuzHeroe.cruz(b.getBuffer(LuzHeroe.BRILLO), en(ms, luz, ojo), q * 0.5f, 1, 1, 1, 1);
        if (!mia)
            LuzHeroe.cruz(b.getBuffer(LuzHeroe.BRILLO), en(ms, de, ojo), 0.8f * sube * late * e.getScale(), r, g, az, 1);
    }

    /** El escudo: una rejilla de hexágonos en curva, por delante. */
    private static void escudo(PoseStack ms, MultiBufferSource b, Player p, Vec3 ojo, int color, float pt) {
        float t = p.tickCount + pt, r = (color >> 16 & 255) / 255f, g = (color >> 8 & 255) / 255f, az = (color & 255) / 255f;
        LocalPlayer yo = Minecraft.getInstance().player;
        float flojo = p == yo && Minecraft.getInstance().options.getCameraType().isFirstPerson() ? 0.35f : 1;
        ms.pushPose();
        Vec3 c = p.getPosition(pt);
        ms.translate(c.x - ojo.x, c.y - ojo.y, c.z - ojo.z);
        ms.mulPose(com.mojang.math.Axis.YP.rotationDegrees(-p.getViewYRot(pt)));
        ms.scale(p.getScale(), p.getScale(), p.getScale());
        Matrix4f m = ms.last().pose();
        VertexConsumer vc = b.getBuffer(LuzHeroe.HAZ);
        Vec3 o = ojo.subtract(c).yRot((float) Math.toRadians(p.getViewYRot(pt))).scale(1 / p.getScale());
        for (int f = 0; f < 7; f++)
            for (int k = -4; k <= 4; k++) {
                double an = (k + (f % 2) * 0.5) * 0.235, y = 0.12 + f * 0.27;
                float late = flojo * (0.35f + 0.3f * Mth.sin(t * 0.2f + f * 0.9f + k * 1.3f));
                Vec3[] v = new Vec3[6];
                for (int i = 0; i < 6; i++) {
                    double h = Math.PI / 3 * i + Math.PI / 6, x = an + Math.cos(h) * 0.13;
                    v[i] = new Vec3(Math.sin(x) * 1.25, y + Math.sin(h) * 0.175, Math.cos(x) * 1.25);
                }
                for (int i = 0; i < 6; i++)
                    LuzHeroe.haz(vc, m, v[i], v[(i + 1) % 6], o, 0.035f, r, g, az, late + 0.25f * flojo);
                vc.addVertex(m, (float) v[0].x, (float) v[0].y, (float) v[0].z).setColor(r * late * 0.35f, g * late * 0.35f, az * late * 0.35f, 1f);
                vc.addVertex(m, (float) v[1].x, (float) v[1].y, (float) v[1].z).setColor(r * late * 0.35f, g * late * 0.35f, az * late * 0.35f, 1f);
                vc.addVertex(m, (float) v[2].x, (float) v[2].y, (float) v[2].z).setColor(r * late * 0.35f, g * late * 0.35f, az * late * 0.35f, 1f);
                vc.addVertex(m, (float) v[3].x, (float) v[3].y, (float) v[3].z).setColor(r * late * 0.35f, g * late * 0.35f, az * late * 0.35f, 1f);
                vc.addVertex(m, (float) v[3].x, (float) v[3].y, (float) v[3].z).setColor(r * late * 0.35f, g * late * 0.35f, az * late * 0.35f, 1f);
                vc.addVertex(m, (float) v[4].x, (float) v[4].y, (float) v[4].z).setColor(r * late * 0.35f, g * late * 0.35f, az * late * 0.35f, 1f);
                vc.addVertex(m, (float) v[5].x, (float) v[5].y, (float) v[5].z).setColor(r * late * 0.35f, g * late * 0.35f, az * late * 0.35f, 1f);
                vc.addVertex(m, (float) v[0].x, (float) v[0].y, (float) v[0].z).setColor(r * late * 0.35f, g * late * 0.35f, az * late * 0.35f, 1f);
            }
        ms.popPose();
    }
}
