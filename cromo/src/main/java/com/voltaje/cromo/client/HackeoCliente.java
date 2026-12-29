package com.voltaje.cromo.client;

import java.util.Iterator;
import java.util.Map;
import java.util.WeakHashMap;

import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.voltaje.cromo.VoltajeCromo;
import com.voltaje.cromo.cuerpo.Cerebro;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

/** El hackeo a la vista: el hilo de datos hasta el blanco, la barra de subida y los aros verdes de los que ya están hackeados. */
@EventBusSubscriber(modid = VoltajeCromo.MOD_ID, value = Dist.CLIENT)
public final class HackeoCliente {

    /** Quién está subiendo, a quién (o a qué bloque), y los ticks que lleva y que tarda. */
    private static final class Subida {
        LivingEntity a;
        BlockPos bloque;
        int lleva = 0, tarda;
    }

    private static final Map<LivingEntity, Subida> SUBIDAS = new WeakHashMap<>();
    private static final Map<LivingEntity, Integer> HACKEADOS = new WeakHashMap<>();
    private static int fallo = 0, hecho = 0;

    private HackeoCliente() {
    }

    static boolean subiendo() {
        return SUBIDAS.containsKey(Minecraft.getInstance().player);
    }

    static void subir(LivingEntity e, int a) {
        boolean yo = e == Minecraft.getInstance().player;
        if (a == -1) {
            SUBIDAS.remove(e);
            if (yo)
                fallo = 24;
            return;
        }
        Subida s = new Subida();
        s.a = e.level().getEntity(a) instanceof LivingEntity x ? x : null;
        s.bloque = s.a == null ? Cerebro.bloqueMirado(e, 40) : null;
        if (s.a == null && s.bloque == null)
            return;
        s.tarda = Cerebro.tarda(s.a);
        SUBIDAS.put(e, s);
    }

    static void hackeado(LivingEntity e, int ticks) {
        if (ticks > 0)
            HACKEADOS.put(e, ticks);
        else
            HACKEADOS.remove(e);
    }

    @SubscribeEvent
    public static void alTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            SUBIDAS.clear();
            HACKEADOS.clear();
            return;
        }
        if (mc.isPaused())
            return;
        if (fallo > 0)
            fallo--;
        if (hecho > 0)
            hecho--;
        for (var i = SUBIDAS.entrySet().iterator(); i.hasNext();) {
            var x = i.next();
            if (++x.getValue().lleva > x.getValue().tarda + 1) {
                if (x.getKey() == mc.player)
                    hecho = 24;
                i.remove();
            }
        }
        for (Iterator<Map.Entry<LivingEntity, Integer>> i = HACKEADOS.entrySet().iterator(); i.hasNext();) {
            var x = i.next();
            LivingEntity e = x.getKey();
            if (x.getValue() <= 1 || !e.isAlive() || e.level() != mc.level) {
                i.remove();
                continue;
            }
            x.setValue(x.getValue() - 1);
            RandomSource r = e.getRandom();
            if (r.nextInt(5) == 0)
                e.level().addParticle(ParticleTypes.ELECTRIC_SPARK, e.getX() + (r.nextDouble() - 0.5) * e.getBbWidth(), e.getY() + e.getBbHeight() * (0.6 + 0.4 * r.nextDouble()),
                        e.getZ() + (r.nextDouble() - 0.5) * e.getBbWidth(), 0, 0.05, 0);
        }
    }

    @SubscribeEvent
    public static void dibujar(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || SUBIDAS.isEmpty() && HACKEADOS.isEmpty())
            return;
        Minecraft mc = Minecraft.getInstance();
        Vec3 cam = event.getCamera().getPosition();
        PoseStack ms = event.getPoseStack();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        float pt = event.getPartialTick().getGameTimeDeltaPartialTick(false), t = mc.level.getGameTime() % 24000 + pt;
        VertexConsumer vc = buffers.getBuffer(LuzCromo.HAZ);
        ms.pushPose();
        ms.translate(-cam.x, -cam.y, -cam.z);
        Matrix4f m = ms.last().pose();
        // los hackeados: dos aros cuadrados que suben y bajan, y una marca encima
        for (LivingEntity e : HACKEADOS.keySet()) {
            if (e == mc.player && mc.options.getCameraType().isFirstPerson())
                continue;
            Vec3 p = e.getPosition(pt);
            double w = e.getBbWidth() * 0.62 + 0.05, h = e.getBbHeight();
            for (int i = 0; i < 2; i++) {
                double y = p.y + h * (0.5 + 0.48 * Mth.sin(t * 0.14f + i * Mth.PI));
                LuzCromo.marco(vc, m, new AABB(p.x - w, y, p.z - w, p.x + w, y + 0.01, p.z + w), 0.014f, 0.15f, 1, 0.45f, 0.9f);
            }
            double y = p.y + h + 0.35 + 0.05 * Mth.sin(t * 0.2f);
            boolean parpadea = (int) (t / 3) % 7 == 0;
            for (int k = 0; k < 3 && !parpadea; k++)
                LuzCromo.caja(vc, m, new AABB(p.x - 0.13 + k * 0.1, y, p.z - 0.03, p.x - 0.07 + k * 0.1, y + (((int) (t / 4) + k * 3) % 4 + 1) * 0.05, p.z + 0.03), 0.15f, 1, 0.45f, 0.9f);
        }
        // las subidas: un hilo de trocitos que corren hacia el blanco
        for (var x : SUBIDAS.entrySet()) {
            Subida s = x.getValue();
            Vec3 a = ArmasCliente.mano(x.getKey(), pt), b = s.a != null ? s.a.getPosition(pt).add(0, s.a.getBbHeight() * 0.7, 0) : Vec3.atCenterOf(s.bloque);
            double d = a.distanceTo(b);
            int n = Math.max(6, (int) (d * 2.2));
            for (int i = 0; i < n; i++) {
                double u = (i + t * 0.35 % 1) / n;
                Vec3 q = a.lerp(b, u).add(0, 0.05 * Math.sin(u * 20 + t * 0.6), 0);
                double g = 0.016 + 0.012 * ((i * 7 + (int) (t / 2)) % 3);
                LuzCromo.caja(vc, m, new AABB(q.x - g, q.y - g, q.z - g, q.x + g, q.y + g, q.z + g), 0.15f, 1, 0.45f, 0.85f);
            }
            float k = Mth.clamp((s.lleva + pt) / s.tarda, 0, 1);
            AABB c = s.a != null ? s.a.getBoundingBox().move(s.a.getPosition(pt).subtract(s.a.position())).inflate(0.06) : new AABB(s.bloque).inflate(0.01);
            // el marco se va cerrando de abajo arriba
            LuzCromo.marco(vc, m, new AABB(c.minX, c.minY, c.minZ, c.maxX, c.minY + (c.maxY - c.minY) * k, c.maxZ), 0.012f, 0.15f, 1, 0.45f, 0.8f);
        }
        ms.popPose();
        buffers.endBatch(LuzCromo.HAZ);
    }

    /** La barra de subida, debajo de la mira. */
    static void barra(GuiGraphics g, Font f, int w, int h, float pt) {
        @Nullable
        Subida s = SUBIDAS.get(Minecraft.getInstance().player);
        int y = h / 2 + 16, verde = 0xFF4AFF9A;
        String texto = null;
        int color = verde;
        if (s != null) {
            float k = Mth.clamp((s.lleva + pt) / s.tarda, 0, 1);
            g.fill(w / 2 - 40, y, w / 2 + 40, y + 5, 0xB0080C14);
            for (int i = 0; i < 16 * k; i++)
                g.fill(w / 2 - 40 + i * 5, y + 1, w / 2 - 36 + i * 5, y + 4, verde);
            texto = "SUBIENDO VIRUS " + Math.round(k * 100) + " %";
        } else if (hecho > 0)
            texto = "HACKEADO";
        else if (fallo > 0) {
            texto = "CONEXIÓN CORTADA";
            color = 0xFFFF4A5A;
        }
        if (texto != null && (s != null || (hecho + fallo) / 3 % 2 == 0))
            g.drawString(f, texto, w / 2 - f.width(texto) / 2, y + 9, color, true);
    }
}
