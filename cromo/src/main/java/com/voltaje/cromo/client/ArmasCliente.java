package com.voltaje.cromo.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.voltaje.client.Temblor;
import com.voltaje.cromo.VoltajeCromo;
import com.voltaje.cromo.cuerpo.Armas;
import com.voltaje.cromo.cuerpo.Cuerpo;
import com.voltaje.cromo.cuerpo.Implante;
import com.voltaje.cromo.red.OrdenPayload;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

/** Las armas de los brazos vistas desde tu juego: los clics, los dos brazos en primera persona, los tajos, el látigo y la mira de los misiles. */
@EventBusSubscriber(modid = VoltajeCromo.MOD_ID, value = Dist.CLIENT)
public final class ArmasCliente {

    /** Lo fuera que están las hojas de cada uno, de 0 a 1: antes y ahora. */
    private static final Map<LivingEntity, float[]> FUERA = new WeakHashMap<>();
    /** Los ticks que lleva cada golpe que se ve en la pantalla: el del brazo derecho y el del izquierdo. */
    private static final float[] GOLPE = { 99, 99 };
    private static int turno = 0;

    /** Un tajo de luz delante de alguien, o un latigazo: se dibujan solos hasta que se apagan. */
    private record Tajo(LivingEntity quien, int tipo, int dato, int desde, float yaw, float pitch, Vec3 ojo) {
    }

    private static final int CORTE = 0, LATIGO = 1, ENGANCHE = 2;
    private static final List<Tajo> TAJOS = new ArrayList<>();
    private static int reloj = 0;

    private ArmasCliente() {
    }

    // ------------------------------------------------------------------ lo que avisa el servidor

    static void corte(LivingEntity e, int cual) {
        TAJOS.add(new Tajo(e, CORTE, cual, reloj, e.getYRot(), e.getXRot(), e.getEyePosition()));
        golpear(e, cual == 4);
    }

    static void latigazo(LivingEntity e, int lado) {
        TAJOS.add(new Tajo(e, LATIGO, lado, reloj, e.getYRot(), e.getXRot(), e.getEyePosition()));
        golpear(e, false);
    }

    static void enganche(LivingEntity e, int a) {
        TAJOS.add(new Tajo(e, ENGANCHE, a, reloj, e.getYRot(), e.getXRot(), e.getEyePosition()));
        golpear(e, false);
    }

    /** Mueve los brazos de la primera persona: uno cada vez, o los dos. */
    static void golpear(LivingEntity e, boolean dos) {
        if (e != Minecraft.getInstance().player)
            return;
        turno ^= 1;
        GOLPE[turno] = 0;
        if (dos)
            GOLPE[turno ^ 1] = 0;
    }

    // ------------------------------------------------------------------ las hojas

    static float fuera(LivingEntity e, float pt) {
        // en los tutoriales no hay ticks: están fuera o dentro
        if (e.level() != Minecraft.getInstance().level)
            return Cuerpo.si(e) != null && Cuerpo.si(e).armas > 0 ? 1 : 0;
        float[] f = FUERA.get(e);
        return f == null ? 0 : Mth.lerp(pt, f[0], f[1]);
    }

    @SubscribeEvent
    public static void alTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.isPaused())
            return;
        reloj++;
        TAJOS.removeIf(t -> reloj - t.desde > 9 || t.quien.level() != mc.level);
        for (int i = 0; i < 2; i++)
            GOLPE[i] = Math.min(99, GOLPE[i] + 1);
        for (Entity x : mc.level.entitiesForRendering()) {
            if (!(x instanceof LivingEntity e))
                continue;
            Cuerpo c = Cuerpo.si(e);
            if (c == null || c.puesto(Implante.CUCHILLAS_MANTIS) == null)
                continue;
            float[] f = FUERA.computeIfAbsent(e, k -> new float[2]);
            f[0] = f[1];
            // salen de golpe y entran despacio
            f[1] = c.armas > 0 || c.caza > 0 ? Math.min(1, f[1] + 0.34f) : Math.max(0, f[1] - 0.12f);
        }
        LocalPlayer p = mc.player;
        Cuerpo c = Cuerpo.si(p);
        if (c != null && c.caza > 0 && p.tickCount % 2 == 0)
            for (int i = -1; i <= 1; i += 2) {
                Vec3 l = Vec3.directionFromRotation(0, p.getYRot() + 90).scale(0.45 * i);
                p.level().addParticle(ParticleTypes.ELECTRIC_SPARK, p.getX() + l.x, p.getY() + 1, p.getZ() + l.z, 0, 0, 0);
            }
    }

    // ------------------------------------------------------------------ los clics

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void alPulsar(InputEvent.InteractionKeyMappingTriggered event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        Cuerpo c = Cuerpo.si(p);
        if (c == null || mc.hitResult == null)
            return;
        // en pleno ataque de ciberpsicosis las manos no obedecen
        if (c.psicosis > 0) {
            event.setCanceled(true);
            event.setSwingHand(false);
            return;
        }
        Cuerpo.Puesto a = Armas.arma(p);
        if (a == null)
            return;
        HitResult.Type que = mc.hitResult.getType();
        if (event.isAttack()) {
            if (que == HitResult.Type.MISS)
                CromoTeclas.orden(OrdenPayload.AL_AIRE, 0, 0);
            return;
        }
        if (!event.isUseItem() || event.getHand() != InteractionHand.MAIN_HAND || p.isPassenger())
            return;
        Entity x = mc.hitResult instanceof EntityHitResult h ? h.getEntity() : null;
        boolean malo = x instanceof Enemy;
        boolean usa = switch (a.implante) {
            // lo que se puede usar (un aldeano, un cofre) se sigue usando
            case CUCHILLAS_MANTIS -> (x == null ? que == HitResult.Type.MISS : malo) && c.cansado <= 0;
            case BRAZOS_GORILA -> c.agarrado >= 0 || malo || x instanceof LivingEntity && p.isShiftKeyDown() || p.isShiftKeyDown() && que != HitResult.Type.ENTITY && c.cansado <= 0;
            case LATIGO_ENERGIA -> x == null ? que == HitResult.Type.MISS : malo;
            default -> false;
        };
        if (!usa)
            return;
        event.setCanceled(true);
        event.setSwingHand(false);
        if (a.implante == Implante.CUCHILLAS_MANTIS) {
            if (c.energia() < Armas.FE_CAZA)
                return;
            // el salto lo hace este juego, que es el que mueve al jugador
            Vec3 mira = p.getLookAngle();
            double v = a.valor(1) / 8.3;
            Vec3 plano = new Vec3(mira.x, 0, mira.z).normalize();
            p.setDeltaMovement(plano.x * v, 0.36 + Math.max(0, mira.y) * 0.75, plano.z * v);
            p.hasImpulse = true;
        }
        CromoTeclas.orden(OrdenPayload.ESPECIAL, x == null ? -1 : x.getId(), 0);
    }

    // ------------------------------------------------------------------ los dos brazos en primera persona

    @SubscribeEvent
    public static void manos(RenderHandEvent event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        Cuerpo c = Cuerpo.si(p);
        if (c == null || c.camuflaje > 0)
            return;
        Cuerpo.Puesto a = Armas.arma(p);
        boolean armado = a != null && (c.armas > 0 || c.agarrado >= 0 || a.implante == Implante.CUCHILLAS_MANTIS && fuera(p, 1) > 0.01f), furia = c.furia > 0 && p.getMainHandItem().isEmpty(), loco = c.psicosis > 0;
        if (!armado && !furia && !loco || !p.getOffhandItem().isEmpty() && !loco)
            return;
        event.setCanceled(true);
        if (event.getHand() != InteractionHand.MAIN_HAND || !(mc.getEntityRenderDispatcher().getRenderer(p) instanceof PlayerRenderer r))
            return;
        float pt = event.getPartialTick(), t = p.tickCount + pt;
        boolean lleva = c.agarrado >= 0;
        for (int i = 0; i < 2; i++) {
            HumanoidArm lado = i == 0 ? HumanoidArm.RIGHT : HumanoidArm.LEFT;
            float g = Mth.clamp((GOLPE[i] + pt) / 7, 0, 1);
            if (g >= 1)
                g = 0;
            PoseStack ms = event.getPoseStack();
            ms.pushPose();
            float tiembla = furia || loco ? 0.012f : 0.003f;
            ms.translate(Mth.sin(t * (furia ? 2.1f : 0.09f) + i * 2) * tiembla, Mth.cos(t * (furia ? 1.7f : 0.11f) + i) * tiembla, 0);
            if (lleva) {
                // agarrando: los brazos estirados
                ms.translate((i == 0 ? -1 : 1) * 0.12f, 0.14f, -0.22f);
            }
            brazo(ms, event.getMultiBufferSource(), event.getPackedLight(), g, lado, p, r);
            ms.popPose();
        }
    }

    /** Las mismas cuentas que hace el juego con el brazo derecho, pero para los dos. */
    private static void brazo(PoseStack ms, MultiBufferSource buffers, int luz, float golpe, HumanoidArm lado, AbstractClientPlayer p, PlayerRenderer r) {
        boolean der = lado == HumanoidArm.RIGHT;
        float f = der ? 1 : -1, r1 = Mth.sqrt(golpe);
        ms.translate(f * (-0.3f * Mth.sin(r1 * Mth.PI) + 0.64000005f), 0.4f * Mth.sin(r1 * Mth.TWO_PI) - 0.6f, -0.4f * Mth.sin(golpe * Mth.PI) - 0.71999997f);
        ms.mulPose(Axis.YP.rotationDegrees(f * 45));
        ms.mulPose(Axis.YP.rotationDegrees(f * Mth.sin(r1 * Mth.PI) * 70));
        ms.mulPose(Axis.ZP.rotationDegrees(f * Mth.sin(golpe * golpe * Mth.PI) * -20));
        ms.translate(f * -1, 3.6f, 3.5f);
        ms.mulPose(Axis.ZP.rotationDegrees(f * 120));
        ms.mulPose(Axis.XP.rotationDegrees(200));
        ms.mulPose(Axis.YP.rotationDegrees(f * -135));
        ms.translate(f * 5.6f, 0, 0);
        if (der)
            r.renderRightHand(ms, buffers, luz, p);
        else
            r.renderLeftHand(ms, buffers, luz, p);
    }

    // ------------------------------------------------------------------ los tajos y el látigo

    /** Dónde tiene la mano, más o menos: en primera persona, abajo a la derecha de la pantalla. */
    static Vec3 mano(LivingEntity e, float pt) {
        Vec3 pos = e.getPosition(pt);
        if (e == Minecraft.getInstance().player && Minecraft.getInstance().options.getCameraType().isFirstPerson()) {
            Vec3 mira = e.getViewVector(pt), der = Vec3.directionFromRotation(0, e.getViewYRot(pt) + 90);
            return e.getEyePosition(pt).add(mira.scale(0.7)).add(der.scale(0.38)).add(0, -0.32, 0);
        }
        float yaw = Mth.rotLerp(pt, e.yBodyRotO, e.yBodyRot);
        return pos.add(Vec3.directionFromRotation(0, yaw + 90).scale(0.42)).add(Vec3.directionFromRotation(0, yaw).scale(0.55)).add(0, e.getBbHeight() * 0.68, 0);
    }

    @SubscribeEvent
    public static void dibujar(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES)
            return;
        Minecraft mc = Minecraft.getInstance();
        boolean misiles = CromoTeclas.apuntando();
        LivingEntity pistola = misiles ? null : PistolaCliente.blanco(mc);
        List<LivingEntity> miras = misiles ? miras(mc.player) : pistola == null ? List.of() : List.of(pistola);
        if (TAJOS.isEmpty() && miras.isEmpty())
            return;
        Vec3 cam = event.getCamera().getPosition();
        PoseStack ms = event.getPoseStack();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        float pt = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        ms.pushPose();
        ms.translate(-cam.x, -cam.y, -cam.z);
        Matrix4f m = ms.last().pose();
        VertexConsumer vc = buffers.getBuffer(LuzCromo.HAZ);
        for (Tajo t : TAJOS) {
            float edad = reloj - t.desde + pt;
            switch (t.tipo) {
                case CORTE -> corte(vc, m, t, edad, pt);
                case LATIGO -> latigo(vc, m, t, edad, pt);
                default -> cuerda(vc, m, t, edad, pt, mc.level.getEntity(t.dato));
            }
        }
        buffers.endBatch(LuzCromo.HAZ);
        ms.popPose();
        if (!miras.isEmpty()) {
            VertexConsumer v2 = buffers.getBuffer(LuzCromo.ENCIMA);
            float giro = (reloj + pt) * 5;
            for (LivingEntity x : miras) {
                Vec3 q = x.getPosition(pt).add(0, x.getBbHeight() * 0.55, 0).subtract(cam);
                ms.pushPose();
                ms.translate(q.x, q.y, q.z);
                ms.mulPose(event.getCamera().rotation());
                ms.mulPose(Axis.ZP.rotationDegrees(giro));
                float r = (float) (0.35 + x.getBbWidth() * 0.4 + q.length() * 0.012), g = r * 0.09f;
                Matrix4f mm = ms.last().pose();
                for (int i = -1; i <= 1; i += 2)
                    for (int j = -1; j <= 1; j += 2) {
                        LuzCromo.caja(v2, mm, new AABB(i * r, j * r - g, 0, i * r * 0.45, j * r + g, 0.001), 1, misiles ? 0.25f : 0.24f, misiles ? 0.3f : 0.75f, 0.95f);
                        LuzCromo.caja(v2, mm, new AABB(i * r - g, j * r, 0, i * r + g, j * r * 0.45, 0.001), 1, misiles ? 0.25f : 0.24f, misiles ? 0.3f : 0.75f, 0.95f);
                    }
                ms.popPose();
            }
            buffers.endBatch(LuzCromo.ENCIMA);
        }
    }

    private static List<LivingEntity> miras(@Nullable LocalPlayer p) {
        Cuerpo c = Cuerpo.si(p);
        Cuerpo.Puesto m = c == null ? null : c.puesto(Implante.LANZAMISILES);
        return m == null ? List.of() : Armas.blancos(p, Math.round(m.valor(0)));
    }

    private static void tira(VertexConsumer vc, Matrix4f m, Vec3 a, Vec3 b, Vec3 a2, Vec3 b2, float r, float g, float bl, float f, float f2) {
        vc.addVertex(m, (float) a.x, (float) a.y, (float) a.z).setColor(r * f, g * f, bl * f, 1f);
        vc.addVertex(m, (float) b.x, (float) b.y, (float) b.z).setColor(r * f, g * f, bl * f, 1f);
        vc.addVertex(m, (float) b2.x, (float) b2.y, (float) b2.z).setColor(r * f2, g * f2, bl * f2, 1f);
        vc.addVertex(m, (float) a2.x, (float) a2.y, (float) a2.z).setColor(r * f2, g * f2, bl * f2, 1f);
    }

    /** Un arco de luz rosa que barre por delante. El 4 es el doble, en aspa. */
    private static void corte(VertexConsumer vc, Matrix4f m, Tajo t, float edad, float pt) {
        float vida = 1 - edad / 6;
        if (vida <= 0)
            return;
        Vec3 centro = t.quien.getEyePosition(pt).add(0, -0.25, 0), mira = Vec3.directionFromRotation(t.pitch, t.yaw), der = Vec3.directionFromRotation(0, t.yaw + 90), arriba = der.cross(mira);
        for (int k = 0; k < (t.dato == 4 ? 2 : 1); k++) {
            // cada corte cae con su inclinación, y alternan de lado
            double inclina = Math.toRadians(t.dato == 4 ? (k == 0 ? 42 : -42) : new int[] { 28, -28, 62, -62 }[t.dato & 3]);
            Vec3 eje = der.scale(Math.cos(inclina)).add(arriba.scale(Math.sin(inclina)));
            int lado = (t.dato + k) % 2 == 0 ? 1 : -1, trozos = 14;
            float punta = Math.min(1, edad / 2.2f + 0.25f);
            Vec3 a = null, b = null;
            for (int i = 0; i <= trozos; i++) {
                double u = i / (double) trozos * punta, ang = (u * 2 - 1) * 1.15 * lado;
                Vec3 v = mira.scale(Math.cos(ang)).add(eje.scale(Math.sin(ang)));
                double gordo = 0.5 * Math.sin(Math.PI * Math.min(1, u * 0.9 + 0.05));
                Vec3 a2 = centro.add(v.scale(2.05)), b2 = centro.add(v.scale(2.05 - gordo));
                if (a != null) {
                    float f = vida * (float) (0.15 + 0.85 * u);
                    tira(vc, m, a, b, a2, b2, 1, 0.25f, 0.75f, f * 0.8f, f);
                    // el filo, casi blanco
                    tira(vc, m, a, a.add(a.subtract(centro).normalize().scale(0.05)), a2, a2.add(v.scale(0.05)), 1, 0.85f, 1, f, f);
                }
                a = a2;
                b = b2;
            }
        }
    }

    /** El hilo de energía: sale de la mano y barre de un lado al otro, con la punta detrás. */
    private static void latigo(VertexConsumer vc, Matrix4f m, Tajo t, float edad, float pt) {
        float vida = 1 - Math.max(0, edad - 5) / 4;
        Cuerpo c = Cuerpo.si(t.quien);
        Cuerpo.Puesto a = c == null ? null : c.puesto(Implante.LATIGO_ENERGIA);
        if (vida <= 0 || a == null)
            return;
        float largo = a.valor(1), k = Mth.clamp(edad / 6, 0, 1), barre = (k * k * (3 - 2 * k) * 2 - 1) * (t.dato == 0 ? 1 : -1);
        Vec3 mano = mano(t.quien, pt), antes = null;
        int n = 22;
        for (int i = 0; i <= n; i++) {
            float u = i / (float) n;
            // la punta va retrasada: hace la curva del látigo
            double ang = t.yaw + (barre * 80 - (1 - Math.abs(barre)) * 55 * u * (t.dato == 0 ? 1 : -1));
            double r = largo * u * Math.min(1, 0.35 + k * 1.5);
            Vec3 d = Vec3.directionFromRotation(t.pitch * 0.6f, (float) ang);
            Vec3 p = mano.add(d.scale(r)).add(0, Math.sin(u * 5 + edad * 1.6) * 0.28 * u, 0);
            if (antes != null)
                hilo(vc, m, antes, p, 0.035f * (1.25f - u), vida);
            antes = p;
        }
    }

    /** El enganche: el hilo tenso hasta el enemigo. */
    private static void cuerda(VertexConsumer vc, Matrix4f m, Tajo t, float edad, float pt, @Nullable Entity x) {
        if (x == null || edad > 8)
            return;
        Vec3 a = mano(t.quien, pt), b = x.getPosition(pt).add(0, x.getBbHeight() * 0.55, 0), antes = a;
        float llega = Math.min(1, edad / 2), vida = 1 - Math.max(0, edad - 4) / 4;
        for (int i = 1; i <= 16; i++) {
            float u = i / 16f * llega;
            Vec3 p = a.lerp(b, u).add(0, Math.sin(u * 12 + edad * 2) * 0.12 * Math.sin(u * Math.PI), Math.cos(u * 10 + edad * 2) * 0.08 * Math.sin(u * Math.PI));
            hilo(vc, m, antes, p, 0.03f, vida);
            antes = p;
        }
        if (llega >= 1)
            // dos vueltas alrededor
            for (int v = 0; v < 2; v++) {
                Vec3 q = null;
                for (int i = 0; i <= 12; i++) {
                    double g = i * Math.PI / 6 + edad;
                    Vec3 p = b.add(Math.cos(g) * x.getBbWidth() * 0.7, (v - 0.5) * 0.3, Math.sin(g) * x.getBbWidth() * 0.7);
                    if (q != null)
                        hilo(vc, m, q, p, 0.025f, vida);
                    q = p;
                }
            }
    }

    /** Un trozo de hilo: el centro blanco y alrededor el resplandor, en dos planos cruzados. */
    static void hilo(VertexConsumer vc, Matrix4f m, Vec3 a, Vec3 b, float g, float f) {
        Vec3 v = b.subtract(a);
        if (v.lengthSqr() < 1e-7)
            return;
        v = v.normalize();
        Vec3 x = Math.abs(v.y) > 0.95 ? new Vec3(1, 0, 0) : new Vec3(-v.z, 0, v.x).normalize(), y = v.cross(x);
        for (Vec3 e : new Vec3[] { x, y }) {
            tira(vc, m, a.add(e.scale(g * 3)), a.subtract(e.scale(g * 3)), b.add(e.scale(g * 3)), b.subtract(e.scale(g * 3)), 0.1f, 0.65f, 1, f * 0.45f, f * 0.45f);
            tira(vc, m, a.add(e.scale(g)), a.subtract(e.scale(g)), b.add(e.scale(g)), b.subtract(e.scale(g)), 0.75f, 1, 1, f, f);
        }
    }
}
