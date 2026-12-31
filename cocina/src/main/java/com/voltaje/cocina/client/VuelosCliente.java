package com.voltaje.cocina.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.voltaje.cocina.VoltajeCocina;
import com.voltaje.cocina.efecto.Efectos;
import com.voltaje.cocina.red.Red;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** Lo que cruza el aire: las esmeraldas que van de la mesa a la caja y los rayos de la Tarta Tesla. Y el segundo salto del cocido. */
@EventBusSubscriber(modid = VoltajeCocina.MOD_ID, value = Dist.CLIENT)
public final class VuelosCliente {

    private static final int RAYO = 9, VIAJE = 24;

    private static final class Vuelo {
        final Vec3 de, a;
        final int cuantas;
        final long semilla;
        int edad = 0;

        Vuelo(Red.Vuelo v) {
            de = v.de();
            a = v.a();
            cuantas = v.cuantas();
            semilla = Double.doubleToLongBits(a.x * 31 + de.z);
        }

        int dura() {
            return cuantas == 0 ? RAYO : VIAJE + cuantas * 3;
        }
    }

    private static final List<Vuelo> HAY = new ArrayList<>();
    private static boolean saltaba = true, enAire = false;
    private static int espera = 0;

    private VuelosCliente() {
    }

    public static void nuevo(Red.Vuelo v) {
        if (HAY.size() < 80)
            HAY.add(new Vuelo(v));
    }

    @SubscribeEvent
    public static void cadaTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            HAY.clear();
            return;
        }
        if (mc.isPaused())
            return;
        HAY.removeIf(v -> ++v.edad > v.dura());
        gases(mc.player);
    }

    /** Volver a pulsar el salto en el aire da otro empujón, tantas veces como se quiera. */
    private static void gases(LocalPlayer p) {
        if (p == null)
            return;
        boolean salta = p.input != null && p.input.jumping;
        if (espera > 0)
            espera--;
        if (salta && !saltaba && enAire && espera == 0 && !p.onGround() && !p.isInWater() && !p.isPassenger() && !p.getAbilities().flying && p.hasEffect(Efectos.GASES)) {
            Vec3 v = p.getDeltaMovement(), mira = p.getLookAngle();
            p.setDeltaMovement(v.x + mira.x * 0.12, 0.72, v.z + mira.z * 0.12);
            espera = 7;
            PacketDistributor.sendToServer(new Red.Gas());
        }
        saltaba = salta;
        enAire = !p.onGround();
    }

    @SubscribeEvent
    public static void alDibujar(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES || HAY.isEmpty())
            return;
        Minecraft mc = Minecraft.getInstance();
        PoseStack ms = event.getPoseStack();
        MultiBufferSource.BufferSource b = mc.renderBuffers().bufferSource();
        Vec3 c = event.getCamera().getPosition();
        float pt = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        ms.pushPose();
        ms.translate(-c.x, -c.y, -c.z);
        for (Vuelo v : HAY)
            if (v.cuantas > 0)
                esmeraldas(mc, ms, b, v, pt);
            else
                rayo(ms, b, v, c);
        ms.popPose();
        b.endBatch();
    }

    private static void esmeraldas(Minecraft mc, PoseStack ms, MultiBufferSource b, Vuelo v, float pt) {
        ItemStack s = new ItemStack(Items.EMERALD);
        for (int i = 0; i < v.cuantas; i++) {
            float k = (v.edad + pt - i * 3) / VIAJE;
            if (k <= 0 || k >= 1)
                continue;
            k = k * k * (3 - 2 * k);
            Vec3 p = v.de.lerp(v.a, k).add(0, 1.4 * Mth.sin(k * Mth.PI), 0);
            ms.pushPose();
            ms.translate(p.x, p.y, p.z);
            ms.mulPose(Axis.YP.rotationDegrees((v.edad + pt) * 22 + i * 40));
            ms.scale(0.45f, 0.45f, 0.45f);
            mc.getItemRenderer().renderStatic(s, ItemDisplayContext.GROUND, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, ms, b, mc.level, 0);
            ms.popPose();
        }
    }

    /** Un rayo quebrado, que cambia de forma cada dos ticks: por dentro blanco y por fuera azul. */
    private static void rayo(PoseStack ms, MultiBufferSource b, Vuelo v, Vec3 camara) {
        Random r = new Random(v.semilla + v.edad / 2);
        VertexConsumer vc = b.getBuffer(RenderType.lightning());
        float fuerza = 1 - v.edad / (float) (RAYO + 1);
        Vec3 antes = v.de, va = v.a.subtract(v.de);
        int n = Math.max(3, (int) (va.length() * 2.2));
        for (int i = 1; i <= n; i++) {
            Vec3 p = v.de.add(va.scale(i / (double) n));
            if (i < n)
                p = p.add((r.nextDouble() - 0.5) * 0.42, (r.nextDouble() - 0.5) * 0.42, (r.nextDouble() - 0.5) * 0.42);
            Vec3 lado = p.subtract(antes).cross(camara.subtract(p)).normalize();
            // el trozo que pasa pegado a la cara, fino: si no, tapa la pantalla
            double fino = Math.min(1, Math.min(antes.distanceTo(camara), p.distanceTo(camara)) / 3.5);
            tira(ms, vc, antes, p, lado.scale(0.09 * fino), 0.25f, 0.6f, 1, 0.45f * fuerza);
            tira(ms, vc, antes, p, lado.scale(0.03 * fino), 0.9f, 0.97f, 1, fuerza);
            antes = p;
        }
    }

    private static void tira(PoseStack ms, VertexConsumer vc, Vec3 a, Vec3 c, Vec3 l, float r, float g, float b, float f) {
        var m = ms.last().pose();
        Vec3[] q = { a.subtract(l), a.add(l), c.add(l), c.subtract(l) };
        for (int k = 0; k < 2; k++)
            for (int i = 0; i < 4; i++) {
                Vec3 p = q[k == 0 ? i : 3 - i];
                vc.addVertex(m, (float) p.x, (float) p.y, (float) p.z).setColor(r, g, b, f);
            }
    }
}
