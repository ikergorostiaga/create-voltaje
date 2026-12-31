package com.voltaje.cromo.client.ciber;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.voltaje.cromo.CromoRegistro;
import com.voltaje.cromo.ciber.AnclaEntity;
import com.voltaje.cromo.ciber.CentinelaEntity;
import com.voltaje.cromo.ciber.CiberBlocks;
import com.voltaje.cromo.ciber.DaemonEntity;
import com.voltaje.cromo.ciber.MascotaEntity;
import com.voltaje.cromo.ciber.ProgramaMalo;
import com.voltaje.cromo.ciber.PulsoEntity;
import com.voltaje.cromo.ciber.RastreadorEntity;
import com.voltaje.cromo.ciber.TroyanoEntity;
import com.voltaje.cromo.ciber.VirusEntity;
import com.voltaje.cromo.client.LuzCromo;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Cómo es cada bicho de la red. */
public final class Bichos {

    private Bichos() {
    }

    public static void registrar(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(CromoRegistro.VIRUS.get(), c -> new BichoRenderer<>(c, Bichos::virus, ProgramaMalo::color, 0.3f));
        event.registerEntityRenderer(CromoRegistro.RASTREADOR.get(), c -> new BichoRenderer<>(c, Bichos::rastreador, ProgramaMalo::color, 0.45f));
        event.registerEntityRenderer(CromoRegistro.CENTINELA.get(), c -> new BichoRenderer<>(c, Bichos::centinela, ProgramaMalo::color, 0.4f));
        event.registerEntityRenderer(CromoRegistro.TROYANO.get(), c -> new BichoRenderer<>(c, Bichos::troyano, ProgramaMalo::color, 0.5f));
        event.registerEntityRenderer(CromoRegistro.ANCLA.get(), AnclaRenderer::new);
        event.registerEntityRenderer(CromoRegistro.DAEMON.get(), DaemonRenderer::new);
        event.registerEntityRenderer(CromoRegistro.PULSO.get(), PulsoRenderer::new);
        event.registerEntityRenderer(CromoRegistro.MASCOTA.get(), c -> new BichoRenderer<>(c, Bichos::mascota, m -> 0x38F0FF, 0.2f));
        event.registerEntityRenderer(CromoRegistro.CUERPO_RED.get(), CuerpoRedRenderer::new);
    }

    private static float anda(net.minecraft.world.entity.LivingEntity e, float pt) {
        return e.walkAnimation.position(pt);
    }

    private static float fuerza(net.minecraft.world.entity.LivingEntity e, float pt) {
        return Math.min(1, e.walkAnimation.speed(pt));
    }

    /** De vez en cuando, un tirón: se le va una rodaja a un lado. */
    private static double fallo(float t, int n) {
        int k = (int) (t / 3) * 31 + n * 17;
        return (k * 2654435761L >>> 7 & 31) < 3 ? ((k & 1) == 0 ? 0.09 : -0.09) : 0;
    }

    // ------------------------------------------------------------------ el virus

    private static void virus(VirusEntity e, Forma f, float t, float pt) {
        PoseStack ms = f.ms;
        float paso = anda(e, pt), fu = fuerza(e, pt), bota = Math.abs(Mth.sin(paso * 0.9f)) * 0.14f * fu + 0.03f * Mth.sin(t * 0.18f);
        // las patas: cuatro cubos que corren por debajo
        for (int i = 0; i < 4; i++) {
            float a = paso * 0.9f + (i % 3 == 0 ? 0 : Mth.PI);
            double x = i % 2 == 0 ? -0.27 : 0.27, z = (i < 2 ? 0.24 : -0.24) + Mth.sin(a) * 0.16 * fu, y = 0.09 + Math.max(0, Mth.cos(a)) * 0.14 * fu;
            f.cubo(Forma.en(x, y, z, 0.17, 0.17, 0.2), 0.012f);
        }
        ms.pushPose();
        ms.translate(0, 0.5 + bota, 0);
        ms.mulPose(Axis.XP.rotationDegrees(-Mth.lerp(pt, e.xRotO, e.getXRot()) * 0.3f + 6 * Mth.sin(t * 0.13f)));
        // el cuerpo, en tres rodajas que a veces se descolocan
        for (int i = 0; i < 3; i++)
            f.cubo(Forma.en(fallo(t, i + e.getId()), -0.2 + i * 0.2, 0, 0.62, 0.17, 0.62), 0.015f);
        // los pinchos, que entran y salen
        for (int i = 0; i < 8; i++) {
            float s = 0.36f + 0.06f * Mth.sin(t * 0.35f + i * 1.7f);
            f.cubo(Forma.en((i & 1) == 0 ? -s : s, (i & 2) == 0 ? -s : s, (i & 4) == 0 ? -s : s, 0.13, 0.13, 0.13), 0.012f);
        }
        ojos(f, t + e.getId() * 13, 0.32, 0.14, 0.06, 0.13, 0.11, true);
        ms.popPose();
        ms.pushPose();
        ms.translate(0, 0.5, 0);
        f.resplandor(0.95f, 0.22f + 0.08f * Mth.sin(t * 0.3f));
        ms.popPose();
    }

    /** Dos ojos de luz en la cara (z hacia delante). Enfadados, van torcidos. */
    private static void ojos(Forma f, float t, double z, double lado, double alto, double ancho, double grande, boolean enfadado) {
        float parpado = t % 70 < 4 ? 0.15f : 1;
        for (int s = -1; s <= 1; s += 2) {
            f.ms.pushPose();
            f.ms.translate(s * lado, alto, z);
            if (enfadado)
                f.ms.mulPose(Axis.ZP.rotationDegrees(s * 22));
            f.luz(Forma.en(0, 0, 0, ancho, grande * parpado * (enfadado ? 0.7 : 1), 0.03), 1.5f);
            f.ms.popPose();
        }
    }

    // ------------------------------------------------------------------ el perro

    private static void rastreador(RastreadorEntity e, Forma f, float t, float pt) {
        PoseStack ms = f.ms;
        float paso = anda(e, pt), fu = fuerza(e, pt), bota = Mth.sin(paso * 1.1f) * 0.05f * fu;
        for (int i = 0; i < 4; i++) {
            float a = Mth.sin(paso * 0.75f + (i < 2 ? 0 : 2.4f) + (i % 2) * 0.5f) * 50 * fu;
            ms.pushPose();
            ms.translate(i % 2 == 0 ? -0.22 : 0.22, 0.62 + bota, i < 2 ? 0.38 : -0.4);
            ms.mulPose(Axis.XP.rotationDegrees(a));
            f.cubo(Forma.en(0, -0.15, 0, 0.14, 0.34, 0.17), 0.011f);
            ms.translate(0, -0.3, 0);
            ms.mulPose(Axis.XP.rotationDegrees(i < 2 ? 14 + Math.max(0, -a) * 0.7f : -24 + Math.max(0, a) * 0.6f));
            f.cubo(Forma.en(0, -0.14, 0, 0.1, 0.32, 0.1), 0.01f);
            ms.popPose();
        }
        ms.pushPose();
        ms.translate(0, 0.74 + bota, 0);
        // el lomo, en tres vagones, y las placas
        for (int i = 0; i < 3; i++)
            f.cubo(Forma.en(fallo(t, i + e.getId()) * 0.6, 0.02 * Mth.sin(paso * 1.1f + i), 0.36 - i * 0.37, 0.46 - i * 0.05, 0.4 - i * 0.04, 0.33), 0.014f);
        for (int i = 0; i < 4; i++)
            f.luz(Forma.en(0, 0.25 - i * 0.012, 0.42 - i * 0.26, 0.07, 0.1, 0.13), 0.8f + 0.5f * Mth.sin(t * 0.35f - i));
        // la cola
        for (int i = 0; i < 4; i++)
            f.cubo(Forma.en(0.05 * i * Mth.sin(t * 0.3f - i * 0.6f), 0.08 + i * 0.07, -0.62 - i * 0.16, 0.12 - i * 0.02, 0.12 - i * 0.02, 0.14), 0.009f);
        // la cabeza, con la quijada que se abre
        ms.translate(0, 0.18, 0.58);
        ms.mulPose(Axis.XP.rotationDegrees(10 + 5 * Mth.sin(t * 0.12f)));
        f.cubo(Forma.en(0, 0.05, 0.12, 0.38, 0.28, 0.36), 0.013f);
        f.cubo(Forma.en(0, 0.02, 0.4, 0.24, 0.16, 0.24), 0.011f);
        f.luz(Forma.en(0, 0.11, 0.31, 0.32, 0.055, 0.03), 1.4f);
        for (int s = -1; s <= 1; s += 2)
            f.cubo(Forma.en(s * 0.14, 0.27, 0.02, 0.09, 0.2, 0.07), 0.01f);
        ms.translate(0, -0.08, 0.2);
        ms.mulPose(Axis.XP.rotationDegrees(18 + 16 * Math.max(0, Mth.sin(t * 0.4f))));
        f.cubo(Forma.en(0, -0.03, 0.17, 0.2, 0.07, 0.34), 0.01f);
        ms.popPose();
    }

    // ------------------------------------------------------------------ el ojo que vuela

    private static void centinela(CentinelaEntity e, Forma f, float t, float pt) {
        PoseStack ms = f.ms;
        boolean carga = e.cargando();
        ms.pushPose();
        ms.translate(0, 0.45, 0);
        ms.mulPose(Axis.XP.rotationDegrees(Mth.lerp(pt, e.xRotO, e.getXRot())));
        f.cubo(Forma.en(0, 0, 0, 0.5, 0.5, 0.5), 0.015f);
        f.cubo(Forma.en(0, 0, 0.27, 0.34, 0.34, 0.1), 0.012f);
        // la pupila: se estrecha y se pone blanca al cargar
        float p = carga ? 0.13f + 0.05f * Mth.sin(t * 1.6f) : 0.2f;
        f.luz(Forma.en(0, 0, 0.34, p, p, 0.04), carga ? 2.6f : 1.2f);
        for (int s = -1; s <= 1; s += 2) {
            f.cubo(Forma.en(s * 0.42, 0, -0.08, 0.2, 0.12, 0.34), 0.011f);
            f.cubo(Forma.en(s * 0.58, 0.04 * Mth.sin(t * 0.25f), -0.2, 0.1, 0.34, 0.14), 0.01f);
        }
        if (carga) {
            ms.pushPose();
            ms.translate(0, 0, 0.45);
            f.resplandor(0.55f, 0.9f);
            ms.popPose();
        }
        ms.mulPose(Axis.ZP.rotationDegrees(t * (carga ? 14 : 3)));
        f.aro(1.05f, 0.016f, 0.9f);
        ms.mulPose(Axis.YP.rotationDegrees(90));
        ms.mulPose(Axis.ZP.rotationDegrees(t * 2.2f));
        f.aro(0.92f, 0.012f, 0.6f);
        ms.popPose();
    }

    // ------------------------------------------------------------------ el que se hace pasar por un nodo

    private static void troyano(TroyanoEntity e, Forma f, float t, float pt) {
        PoseStack ms = f.ms;
        float d = Mth.clamp((e.despierto() - 1 + (e.despierto() > 0 && e.despierto() < 20 ? pt : 0)) / 14f, 0, 1), sale = d * d * (3 - 2 * d);
        float paso = anda(e, pt), fu = fuerza(e, pt);
        ms.pushPose();
        ms.translate(0, sale * 0.55 + (e.despierto() > 0 && d < 1 ? 0.04 * Mth.sin(t * 3) : 0), 0);
        ms.mulPose(Axis.XP.rotationDegrees(sale * 14));
        ms.pushPose();
        ms.translate(-0.5, 0, -0.5);
        Minecraft.getInstance().getBlockRenderer().renderSingleBlock(CiberBlocks.NODO.getDefaultState(), ms, Minecraft.getInstance().renderBuffers().bufferSource(), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        ms.popPose();
        if (sale > 0) {
            // la boca con dientes, y los ojos, por delante
            float abre = sale * (0.12f + 0.1f * Math.max(0, Mth.sin(t * 0.35f)));
            f.lleno(Forma.en(0, 0.62, 0.36, 0.62 * sale, abre * 2, 0.1), 0.35f, 0, 0.02f);
            for (int i = 0; i < 5; i++)
                for (int s = -1; s <= 1; s += 2)
                    f.luz(Forma.en((-0.24 + i * 0.12) * sale, 0.62 + s * abre, 0.42, 0.055, 0.09 * sale, 0.05), 1.1f);
            ms.translate(0, 1.02, 0.36);
            ojos(f, t, 0.02, 0.17, 0, 0.2 * sale, 0.12 * sale, true);
        }
        ms.popPose();
        // seis patas de araña
        if (sale > 0)
            for (int i = 0; i < 6; i++) {
                int s = i % 2 == 0 ? -1 : 1;
                float a = paso * 0.8f + (i % 4 < 2 ? 0 : Mth.PI);
                ms.pushPose();
                ms.translate(s * 0.34, 0.75 * sale, (i / 2 - 1) * 0.3);
                ms.mulPose(Axis.YP.rotationDegrees(s * (i / 2 - 1) * -28 + Mth.sin(a) * 18 * fu * s));
                ms.mulPose(Axis.ZP.rotationDegrees(s * (28 * sale + Math.max(0, Mth.cos(a)) * 20 * fu)));
                f.cubo(new AABB(s < 0 ? -0.62 * sale : 0, -0.05, -0.05, s < 0 ? 0 : 0.62 * sale, 0.05, 0.05), 0.011f);
                ms.translate(s * 0.62 * sale, 0, 0);
                ms.mulPose(Axis.ZP.rotationDegrees(-s * 108 * sale));
                f.cubo(new AABB(s < 0 ? -1.05 * sale : 0, -0.035, -0.035, s < 0 ? 0 : 1.05 * sale, 0.035, 0.035), 0.009f);
                ms.popPose();
            }
    }

    // ------------------------------------------------------------------ la mascota

    private static void mascota(MascotaEntity e, Forma f, float t, float pt) {
        PoseStack ms = f.ms;
        ms.pushPose();
        ms.translate(0, 0.25 + 0.03 * Mth.sin(t * 0.12f), 0);
        ms.mulPose(Axis.ZP.rotationDegrees(5 * Mth.sin(t * 0.09f)));
        f.cubo(Forma.en(0, 0, 0, 0.36, 0.32, 0.36), 0.012f);
        for (int s = -1; s <= 1; s += 2) {
            f.cubo(Forma.en(s * 0.13, 0.22 + 0.015 * Mth.sin(t * 0.3f), 0, 0.09, 0.11, 0.09), 0.009f);
            f.cubo(Forma.en(s * 0.25, -0.04 + 0.03 * Mth.sin(t * 0.25f + s), 0.02, 0.08, 0.14, 0.12), 0.009f);
        }
        ojos(f, t + e.getId() * 7, 0.19, 0.085, 0.02, 0.08, 0.11, e.getTarget() != null);
        f.luz(Forma.en(0, -0.075, 0.19, 0.1, 0.02, 0.02), 1);
        f.resplandor(0.62f, 0.28f);
        ms.mulPose(Axis.XP.rotationDegrees(74));
        ms.mulPose(Axis.ZP.rotationDegrees(t * 4));
        f.aro(0.62f, 0.008f, 0.7f);
        ms.popPose();
    }

    // ------------------------------------------------------------------ las anclas

    private static class AnclaRenderer extends BichoRenderer<AnclaEntity> {

        AnclaRenderer(EntityRendererProvider.Context ctx) {
            super(ctx, AnclaRenderer::ancla, ProgramaMalo::color, 0.6f);
        }

        private static void ancla(AnclaEntity e, Forma f, float t, float pt) {
            PoseStack ms = f.ms;
            f.cubo(Forma.en(0, 0.15, 0, 1.1, 0.3, 1.1), 0.018f);
            for (int i = 0; i < 4; i++) {
                ms.pushPose();
                ms.translate(0, 0.62 + i * 0.44 + 0.03 * Mth.sin(t * 0.1f + i), 0);
                ms.mulPose(Axis.YP.rotationDegrees((i % 2 == 0 ? 1 : -1) * t * 1.6f + i * 45));
                double l = 0.72 - i * 0.1;
                f.cubo(Forma.en(0, 0, 0, l, 0.34, l), 0.015f);
                ms.popPose();
            }
            ms.pushPose();
            ms.translate(0, 2.55 + 0.05 * Mth.sin(t * 0.14f), 0);
            ms.mulPose(Axis.YP.rotationDegrees(t * 5));
            ms.mulPose(Axis.ZP.rotationDegrees(45));
            f.luz(Forma.en(0, 0, 0, 0.26, 0.26, 0.26), 1.3f);
            f.resplandor(0.9f, 0.7f + 0.2f * Mth.sin(t * 0.4f));
            ms.popPose();
        }

        /** El chorro que va del ancla al Daemon. */
        @Override
        public void render(AnclaEntity e, float yaw, float pt, PoseStack ms, MultiBufferSource buffers, int luz) {
            super.render(e, yaw, pt, ms, buffers, luz);
            if (!e.isAlive())
                return;
            DaemonEntity d = null;
            for (DaemonEntity x : e.level().getEntitiesOfClass(DaemonEntity.class, e.getBoundingBox().inflate(34)))
                if (x.isAlive())
                    d = x;
            if (d == null)
                return;
            Vec3 de = new Vec3(0, 2.55, 0), a = d.getPosition(pt).add(0, d.getBbHeight() / 2, 0).subtract(e.getPosition(pt));
            float t = e.tickCount + pt;
            rayo(ms, buffers, de, a, 0.05f + 0.015f * Mth.sin(t * 0.7f), 0.69f, 0.3f, 1, 0.5f);
            // los paquetes que suben por él
            Forma f = new Forma(ms, buffers, e.color(), 0);
            for (int i = 0; i < 5; i++) {
                Vec3 v = de.lerp(a, (t * 0.02 + i / 5.0) % 1);
                f.luz(Forma.en(v.x, v.y, v.z, 0.12, 0.12, 0.12), 1.4f);
            }
        }

        @Override
        public boolean shouldRender(AnclaEntity e, Frustum fr, double x, double y, double z) {
            return e.shouldRender(x, y, z);
        }
    }

    /** Una barra de luz de un punto a otro. */
    static void rayo(PoseStack ms, MultiBufferSource buffers, Vec3 de, Vec3 a, float grosor, float r, float g, float b, float fuerza) {
        Vec3 d = a.subtract(de);
        double l = d.length();
        if (l < 0.01)
            return;
        ms.pushPose();
        ms.translate(de.x, de.y, de.z);
        ms.mulPose(Axis.YP.rotation((float) Math.atan2(d.x, d.z)));
        ms.mulPose(Axis.XP.rotation((float) -Math.asin(d.y / l)));
        VertexConsumer vc = buffers.getBuffer(LuzCromo.HAZ);
        LuzCromo.caja(vc, ms.last().pose(), new AABB(-grosor, -grosor, 0, grosor, grosor, l), r, g, b, fuerza);
        LuzCromo.caja(vc, ms.last().pose(), new AABB(-grosor * 0.4, -grosor * 0.4, 0, grosor * 0.4, grosor * 0.4, l), 1, 1, 1, fuerza);
        ms.popPose();
    }

    // ------------------------------------------------------------------ el jefe

    private static class DaemonRenderer extends EntityRenderer<DaemonEntity> {

        DaemonRenderer(EntityRendererProvider.Context ctx) {
            super(ctx);
            shadowRadius = 2;
        }

        @Override
        public void render(DaemonEntity e, float yaw, float pt, PoseStack ms, MultiBufferSource buffers, int luz) {
            float t = e.tickCount + pt, va = e.va + pt, muere = e.deathTime > 0 ? Math.min(1, (e.deathTime + pt) / 60f) : 0;
            int ataque = e.isAlive() ? e.ataque() : 0;
            float aviso = ataque == 0 ? 0 : Mth.clamp(va / DaemonEntity.AVISO, 0, 1);
            boolean pega = ataque != 0 && va >= DaemonEntity.AVISO;
            double centro = e.getBbHeight() / 2;
            Forma f = new Forma(ms, buffers, e.color(), e.hurtTime > 0 ? e.hurtTime / 14f : 0);
            // lo que va por el suelo, sin girar con él
            Vec3 yo = e.getPosition(pt);
            if (ataque == DaemonEntity.ONDA)
                onda(ms, buffers, e.suelo() - yo.y, va);
            if (ataque == DaemonEntity.RAYO) {
                Vec3 p = e.punto().subtract(yo), ojo = new Vec3(0, centro, 0);
                float grosor = pega ? 0.24f + 0.05f * Mth.sin(t * 2.3f) : 0.02f;
                rayo(ms, buffers, ojo, p, grosor, 1, 0.22f, 0.12f, pega ? 0.95f : 0.5f + 0.4f * Mth.sin(t * 1.4f));
                ms.pushPose();
                ms.translate(p.x, p.y + 0.06, p.z);
                f.color(0xFF5030).resplandor(pega ? 2.3f : 0.9f, 0.9f);
                ms.popPose();
                f.color(e.color());
            }
            ms.pushPose();
            ms.translate(0, centro, 0);
            if (muere > 0) {
                float k = 1 + muere * 0.5f;
                ms.translate(0.12 * Mth.sin(t * 5), 0.12 * Mth.cos(t * 6), 0);
                ms.scale(k, k * (1 - muere * 0.6f), k);
            }
            // el escudo: una cáscara de placas que parpadea
            if (e.escudo() > 0) {
                f.color(0xB04CFF);
                for (int i = 0; i < 3; i++) {
                    ms.pushPose();
                    ms.mulPose(Axis.YP.rotationDegrees(t * (1.1f + i * 0.4f) + i * 60));
                    ms.mulPose(Axis.XP.rotationDegrees(i * 58 + t * 0.7f));
                    f.aristas(Forma.en(0, 0, 0, 3.3, 3.3, 3.3), 0.014f, 0.5f + 0.2f * Mth.sin(t * 0.2f + i * 2));
                    ms.popPose();
                }
                f.color(e.color());
            }
            // tres jaulas, que se aceleran al atacar
            float prisa = 1 + aviso * 4;
            for (int i = 0; i < 3; i++) {
                ms.pushPose();
                ms.mulPose((i == 0 ? Axis.YP : i == 1 ? Axis.XP : Axis.ZP).rotationDegrees(t * (1.4f + i * 0.5f) + (aviso > 0 ? va * prisa * 1.6f : 0)));
                if (i == 1)
                    ms.mulPose(Axis.YP.rotationDegrees(45));
                f.aro(2.5f + i * 0.34f, 0.045f - i * 0.008f, 0.9f + aviso * 0.4f);
                ms.popPose();
            }
            // las esquirlas que le dan vueltas
            for (int i = 0; i < 10; i++) {
                ms.pushPose();
                float a = i * 36 + t * 1.8f * (i % 2 == 0 ? 1 : -1);
                ms.mulPose(Axis.YP.rotationDegrees(a));
                ms.translate(1.95 + 0.2 * Mth.sin(t * 0.06f + i) + aviso * 0.5, 0.9 * Mth.sin(t * 0.045f + i * 2.1f), 0);
                ms.mulPose(Axis.XP.rotationDegrees(t * 3 + i * 40));
                double l = 0.2 + (i % 3) * 0.08;
                f.cubo(Forma.en(0, 0, 0, l, l * 1.8, l), 0.016f);
                ms.popPose();
            }
            // el ojo: mira a su presa
            ms.mulPose(Axis.YP.rotationDegrees(-Mth.rotLerp(pt, e.yRotO, e.getYRot())));
            ms.mulPose(Axis.XP.rotationDegrees(Mth.lerp(pt, e.xRotO, e.getXRot())));
            f.cubo(Forma.en(0, 0, 0, 1.5, 1.5, 1.5), 0.035f);
            for (int s = -1; s <= 1; s += 2) {
                f.cubo(Forma.en(s * 0.86, 0, 0, 0.22, 1.0, 1.0), 0.02f);
                f.cubo(Forma.en(0, s * 0.86, 0, 1.0, 0.22, 1.0), 0.02f);
                // los párpados: se cierran un poco al apuntar
                float cierra = (ataque == DaemonEntity.RAYO ? 0.17f : 0.06f) * aviso;
                f.cubo(Forma.en(0, s * (0.52 - cierra), 0.82, 1.24, 0.2, 0.22), 0.02f);
            }
            f.color(0xFFE0E6);
            f.lleno(Forma.en(0, 0, 0.77, 1.14, 0.78, 0.04), 0.22f, 0.02f, 0.05f);
            f.color(e.color());
            float iris = 0.56f + 0.04f * Mth.sin(t * 0.2f) - aviso * 0.12f;
            f.aristas(Forma.en(0, 0, 0.8, iris, iris, 0.02), 0.03f, 1.2f);
            f.luz(Forma.en(0, 0, 0.8, iris * 0.62, iris * 0.62, 0.04), 1.2f + aviso);
            f.lleno(Forma.en(0, 0, 0.83, 0.11, iris * 0.56, 0.02), 0.02f, 0, 0);
            ms.translate(0, 0, 0.95);
            f.resplandor(1.1f + aviso * 1.3f + (pega && ataque == DaemonEntity.RAFAGA ? 0.5f : 0), 0.55f + aviso * 0.45f);
            ms.popPose();
            super.render(e, yaw, pt, ms, buffers, luz);
        }

        /** El anillo que corre por el suelo, hecho de placas. Antes de salir, el aviso: un círculo que se cierra. */
        private static void onda(PoseStack ms, MultiBufferSource buffers, double suelo, float va) {
            VertexConsumer vc = buffers.getBuffer(LuzCromo.HAZ);
            boolean sale = va >= DaemonEntity.AVISO;
            float r = sale ? (va - DaemonEntity.AVISO) * DaemonEntity.VELOCIDAD_ONDA : 4 * (1 - va / DaemonEntity.AVISO) + 0.3f;
            int n = Math.max(24, (int) (r * 7));
            for (int i = 0; i < n; i++) {
                float a = i * Mth.TWO_PI / n;
                ms.pushPose();
                ms.translate(Mth.cos(a) * r, suelo, Mth.sin(a) * r);
                ms.mulPose(Axis.YP.rotation(-a));
                float l = r * Mth.PI / n * 0.92f, alto = sale ? 0.62f + 0.12f * Mth.sin(i * 2.4f + va) : 0.08f;
                LuzCromo.caja(vc, ms.last().pose(), new AABB(-0.28, 0.02, -l, 0.12, alto, l), 1, 0.16f, 0.28f, 0.55f);
                LuzCromo.caja(vc, ms.last().pose(), new AABB(-0.05, 0.02, -l, 0.09, alto * 0.6, l), 1, 0.7f, 0.7f, 0.7f);
                ms.popPose();
            }
        }

        @Override
        public boolean shouldRender(DaemonEntity e, Frustum fr, double x, double y, double z) {
            return true;
        }

        @Override
        public ResourceLocation getTextureLocation(DaemonEntity e) {
            return InventoryMenu.BLOCK_ATLAS;
        }
    }

    // ------------------------------------------------------------------ el pulso

    private static class PulsoRenderer extends EntityRenderer<PulsoEntity> {

        PulsoRenderer(EntityRendererProvider.Context ctx) {
            super(ctx);
        }

        @Override
        public void render(PulsoEntity e, float yaw, float pt, PoseStack ms, MultiBufferSource buffers, int luz) {
            float t = e.tickCount + pt;
            Forma f = new Forma(ms, buffers, e.color(), 0);
            ms.pushPose();
            ms.translate(0, 0.15, 0);
            // la estela
            Vec3 v = e.getDeltaMovement();
            for (int i = 1; i <= 4 && i < t + 1; i++) {
                Vec3 w = v.scale(-0.22 * i);
                f.luz(Forma.en(w.x, w.y, w.z, 0.15 - i * 0.03, 0.15 - i * 0.03, 0.15 - i * 0.03), 1 - i * 0.18f);
            }
            f.resplandor(0.55f, 0.9f);
            ms.mulPose(Axis.YP.rotationDegrees(t * 24));
            ms.mulPose(Axis.XP.rotationDegrees(t * 19));
            f.luz(Forma.en(0, 0, 0, 0.17, 0.17, 0.17), 1.6f);
            ms.popPose();
        }

        @Override
        public ResourceLocation getTextureLocation(PulsoEntity e) {
            return InventoryMenu.BLOCK_ATLAS;
        }
    }
}
