package com.voltaje.cromo.client.ciber;

import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.voltaje.cromo.VoltajeCromo;
import com.voltaje.cromo.ciber.Ciber;
import com.voltaje.cromo.ciber.CiberPayload;
import com.voltaje.cromo.ciber.Fortaleza;
import com.voltaje.cromo.ciber.ProgramaItem;
import com.voltaje.cromo.client.LuzCromo;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

/** Lo que el jugador ve de su partida: el rastro, la memoria, los datos, los láseres, y cómo se entra y se sale de la red. */
@EventBusSubscriber(modid = VoltajeCromo.MOD_ID, value = Dist.CLIENT)
public final class CiberCliente {

    @Nullable
    private static CompoundTag partida;
    @Nullable
    private static Fortaleza plano;
    private static int nivel = 0, datosAntes = 0, suben = 0;
    private static float memoria = 100, rastro = 0;
    /** Los ticks que lleva durmiéndose (o -1), los que le quedan de despertar y si lo han echado. */
    private static int duerme = -1, dura = 50, llega = 0, despierta = 0;
    private static boolean echado = false;

    private CiberCliente() {
    }

    static int nivel() {
        return Math.clamp(nivel, 0, 3);
    }

    public static void recibir(CompoundTag t) {
        Minecraft mc = Minecraft.getInstance();
        switch (t.getInt("Tipo")) {
            case CiberPayload.PARTIDA -> {
                partida = t;
                nivel = t.getInt("Nivel");
                long s = t.getLong("Semilla");
                if (plano == null || plano.semilla != s || plano.celda != t.getInt("Celda"))
                    plano = new Fortaleza(s, t.getInt("Celda"), nivel);
                if (t.getInt("Datos") > datosAntes)
                    suben = 16;
                datosAntes = t.getInt("Datos");
                memoria = t.getFloat("Memoria");
            }
            case CiberPayload.FUERA -> {
                partida = null;
                plano = null;
                datosAntes = 0;
                rastro = 0;
                if (mc.screen instanceof PantallaCodigo)
                    mc.setScreen(null);
            }
            case CiberPayload.PANEL -> {
                if (mc.screen instanceof PantallaRed p)
                    p.leer(t);
                else
                    mc.setScreen(new PantallaRed(t));
            }
            default -> {
            }
        }
    }

    public static void codigo(BlockPos nodo, long codigo, int dificultad) {
        Minecraft.getInstance().setScreen(new PantallaCodigo(nodo, codigo, dificultad));
    }

    public static void dormirse(int ticks) {
        duerme = 0;
        dura = Math.max(1, ticks);
        despierta = 0;
    }

    public static void despertar(boolean bien) {
        // si se ha cancelado antes de entrar, no hay de qué despertarse
        if (duerme >= 0 && partida == null) {
            duerme = -1;
            return;
        }
        duerme = -1;
        llega = 0;
        despierta = 34;
        echado = !bien;
    }

    // ------------------------------------------------------------------ cada tick

    @SubscribeEvent
    public static void alTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) {
            partida = null;
            plano = null;
            duerme = -1;
            despierta = llega = 0;
            return;
        }
        if (duerme >= 0 && (Ciber.es(mc.level) || ++duerme > dura + 60)) {
            llega = Ciber.es(mc.level) ? 26 : 0;
            duerme = -1;
        }
        if (llega > 0 && !(mc.screen instanceof net.minecraft.client.gui.screens.ReceivingLevelScreen))
            llega--;
        if (despierta > 0)
            despierta--;
        if (suben > 0)
            suben--;
        memoria = Math.min(100, memoria + 0.45f);
        if (partida != null)
            rastro += (partida.getFloat("Rastro") - rastro) * 0.2f;
    }

    @SubscribeEvent
    public static void niebla(ViewportEvent.RenderFog event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || !Ciber.es(mc.level) || event.getType() != net.minecraft.world.level.material.FogType.NONE)
            return;
        float f = Math.min(event.getFarPlaneDistance(), 190);
        event.setNearPlaneDistance(f * 0.35f);
        event.setFarPlaneDistance(f);
        event.setCanceled(true);
    }

    /** Aquí no hay hambre, armadura ni experiencia. */
    @SubscribeEvent
    public static void quitar(RenderGuiLayerEvent.Pre event) {
        if (partida != null && (event.getName().equals(VanillaGuiLayers.FOOD_LEVEL) || event.getName().equals(VanillaGuiLayers.EXPERIENCE_BAR) || event.getName().equals(VanillaGuiLayers.EXPERIENCE_LEVEL)))
            event.setCanceled(true);
    }

    // ------------------------------------------------------------------ en el mundo: los láseres

    @SubscribeEvent
    public static void laseres(RenderLevelStageEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES || plano == null || mc.level == null || !Ciber.es(mc.level))
            return;
        Vec3 ojo = event.getCamera().getPosition();
        PoseStack ms = event.getPoseStack();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        ms.pushPose();
        ms.translate(-ojo.x, -ojo.y, -ojo.z);
        Matrix4f m = ms.last().pose();
        VertexConsumer vc = buffers.getBuffer(LuzCromo.HAZ);
        long g = mc.level.getGameTime();
        float t = g % 72000 + event.getPartialTick().getGameTimeDeltaPartialTick(false);
        for (Fortaleza.Sala s : plano.salas) {
            if (s.clase() != Fortaleza.Clase.LASERES || ojo.distanceToSqr(s.centro()) > 80 * 80)
                continue;
            Direction d = s.desde(), lado = d.getClockWise();
            for (int f = 0; f < 5; f++) {
                int v = -8 + f * 4;
                boolean si = Fortaleza.encendido(f, g), pronto = !si && Fortaleza.encendido(f, g + 9);
                double largo = Math.min(s.r() - 1, s.r() + s.r() / 2 - Math.abs(v)) + 0.3, cx = s.x() + 0.5 + d.getStepX() * v, cz = s.z() + 0.5 + d.getStepZ() * v;
                float fuerza = si ? 0.85f + 0.15f * Mth.sin(t * 1.9f + f) : pronto ? 0.25f + 0.2f * Mth.sin(t * 2.6f) : 0.06f, w = si ? 0.05f : 0.02f;
                for (int k = 0; k < 4; k++) {
                    double y = s.y() + 1.3 + k * 0.72, ax = lado.getStepX() * largo, az = lado.getStepZ() * largo;
                    double gx = Math.abs(lado.getStepX()) > 0 ? 0 : w, gz = Math.abs(lado.getStepZ()) > 0 ? 0 : w;
                    AABB c = new AABB(cx - ax, y, cz - az, cx + ax, y, cz + az);
                    LuzCromo.caja(vc, m, c.inflate(gx, w, gz), 1, 0.12f, 0.2f, fuerza);
                    if (si) {
                        LuzCromo.caja(vc, m, c.inflate(gx * 0.4, w * 0.4, gz * 0.4), 1, 0.8f, 0.8f, 0.9f);
                        LuzCromo.caja(vc, m, c.inflate(gx * 3, w * 3, gz * 3), 1, 0.1f, 0.2f, 0.18f);
                    }
                }
            }
        }
        ms.popPose();
        buffers.endBatch(LuzCromo.HAZ);
    }

    // ------------------------------------------------------------------ en la pantalla

    private static final int CIAN = 0xFF38E8FF, ROJO = 0xFFFF2A4A, AMBAR = 0xFFFFC24A, BLANCO = 0xFFE8F6FF;

    public static void dibujar(GuiGraphics g, DeltaTracker dt) {
        Minecraft mc = Minecraft.getInstance();
        if (partida != null && mc.player != null && !mc.options.hideGui && Ciber.es(mc.player.level()))
            marcador(g, mc);
    }

    private static void marcador(GuiGraphics g, Minecraft mc) {
        Font font = mc.font;
        int w = g.guiWidth(), h = g.guiHeight(), cx = w / 2;
        // arriba, en el centro: el rastro (si hay un jefe, más abajo, que ahí va su barra)
        int y = mc.level.getEntitiesOfClass(com.voltaje.cromo.ciber.DaemonEntity.class, mc.player.getBoundingBox().inflate(70)).isEmpty() ? 6 : 26;
        boolean mal = rastro >= 99.5f;
        int color = mal ? ROJO : rastro > 60 ? AMBAR : CIAN;
        g.fill(cx - 82, y, cx + 82, y + 26, 0x90060A14);
        g.fill(cx - 82, y, cx - 80, y + 26, color);
        g.fill(cx + 80, y, cx + 82, y + 26, color);
        String s = mal ? "¡LOCALIZADO!" : "RASTRO " + Math.round(rastro) + "%";
        g.drawString(font, s, cx - 74, y + 4, mal && mc.level.getGameTime() % 10 < 5 ? 0xFFFFFFFF : color, false);
        String d = partida.getInt("Datos") + " datos";
        g.drawString(font, d, cx + 74 - font.width(d), y + 4, suben > 0 ? 0xFFFFFFFF : AMBAR, false);
        for (int i = 0; i < 36; i++) {
            float f = i / 36f * 100;
            int c = f < rastro ? f > 60 ? f > 85 ? ROJO : AMBAR : CIAN : 0x30FFFFFF;
            g.fill(cx - 74 + i * 4 + 2, y + 16, cx - 74 + i * 4 + 5, y + 21, c);
        }
        // qué hay que hacer
        String o = partida.getString("Objetivo");
        g.drawCenteredString(font, o, cx, y + 31, BLANCO);
        // abajo, encima de los programas: la memoria
        int mx = cx + 10, my = h - 39;
        g.fill(mx, my, mx + 81, my + 9, 0x90060A14);
        g.fill(mx + 1, my + 1, mx + 1 + Math.round(79 * memoria / 100), my + 8, 0xFF1686B0);
        g.fill(mx + 1, my + 1, mx + 1 + Math.round(79 * memoria / 100), my + 3, CIAN);
        // la raya de lo que gasta el programa que lleva en la mano
        if (mc.player.getMainHandItem().getItem() instanceof ProgramaItem p && p.programa.memoria > 0) {
            int x = mx + 1 + Math.round(79 * p.programa.memoria / 100f);
            g.fill(x, my, x + 1, my + 9, memoria >= p.programa.memoria ? BLANCO : ROJO);
        }
        g.drawString(font, "MEM", mx + 60, my + 1, 0xC0FFFFFF, false);
        // el nombre del servidor, en la esquina
        String n = Ciber.SERVIDORES[nivel()].toUpperCase();
        g.fill(6, 6, 14 + font.width(n), 20, 0x90060A14);
        g.fill(6, 6, 8, 20, CIAN);
        g.drawString(font, n, 11, 9, BLANCO, false);
        int sale = partida.getInt("Saliendo");
        if (sale > 0) {
            int k = Math.round(100f * sale / com.voltaje.cromo.ciber.Sesiones.SALIDA);
            g.fill(cx - 51, h / 2 + 24, cx + 51, h / 2 + 31, 0xA0060A14);
            g.fill(cx - 50, h / 2 + 25, cx - 50 + Math.min(100, k), h / 2 + 30, CIAN);
            g.drawCenteredString(font, "Desconectando", cx, h / 2 + 34, BLANCO);
        }
    }

    /** Por encima de todo: la lluvia de código al dormirse, y el fogonazo al llegar y al despertar. */
    public static void velo(GuiGraphics g, DeltaTracker dt) {
        float pt = dt.getGameTimeDeltaPartialTick(false);
        int w = g.guiWidth(), h = g.guiHeight();
        if (duerme >= 0) {
            float k = Math.min(1, (duerme + pt) / dura);
            codigo(g, w, h, k, duerme + pt, 0x38E8FF);
            // y al final, todo blanco
            float b = Mth.clamp((k - 0.82f) / 0.18f, 0, 1);
            g.fill(0, 0, w, h, (int) (b * 255) << 24 | 0xD8FBFF);
        } else if (llega > 0) {
            float k = Mth.clamp((llega - pt) / 26, 0, 1);
            codigo(g, w, h, k * 0.6f, llega, 0x38E8FF);
            g.fill(0, 0, w, h, (int) (k * k * 255) << 24 | 0xD8FBFF);
        } else if (despierta > 0) {
            float k = Mth.clamp((despierta - pt) / 34, 0, 1);
            if (echado) {
                // rotura: franjas rojas que saltan
                var r = net.minecraft.util.RandomSource.create(despierta / 2 * 31L);
                for (int i = 0; i < 14 * k; i++) {
                    int y = r.nextInt(h), l = 2 + r.nextInt(18);
                    g.fill(0, y, w, y + l, (int) (k * (90 + r.nextInt(120))) << 24 | (r.nextInt(3) == 0 ? 0x38E8FF : 0xFF2040));
                }
            }
            g.fill(0, 0, w, h, (int) (k * k * 245) << 24 | (echado ? 0x200006 : 0x050A10));
        }
    }

    private static void codigo(GuiGraphics g, int w, int h, float k, float t, int color) {
        g.fill(0, 0, w, h, (int) (k * 210) << 24 | 0x02060C);
        Font font = Minecraft.getInstance().font;
        var r = net.minecraft.util.RandomSource.create(77);
        int columnas = w / 9;
        for (int i = 0; i < columnas; i++) {
            float vel = 3 + r.nextFloat() * 6;
            int largo = 6 + r.nextInt(14), sale = r.nextInt(h);
            if (r.nextFloat() > k * 1.3f)
                continue;
            float y = (t * vel + sale) % (h + largo * 9) - largo * 9;
            for (int j = 0; j < largo; j++) {
                int yy = (int) (y + j * 9);
                if (yy < -9 || yy > h)
                    continue;
                int a = (int) (255 * k * (j + 1) / largo), c = j == largo - 1 ? 0xFFFFFF : color;
                if (a > 8)
                    g.drawString(font, "" + "0123456789ABCDEF<>/#".charAt(Math.floorMod((int) (t / 2) * 7 + i * 13 + j * 5, 20)), i * 9 + 2, yy, a << 24 | c, false);
            }
        }
    }

    static void sonar(java.util.function.Supplier<net.minecraft.sounds.SoundEvent> s, float tono) {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(s.get(), tono, 0.6f));
    }
}
