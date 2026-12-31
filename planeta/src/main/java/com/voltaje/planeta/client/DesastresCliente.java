package com.voltaje.planeta.client;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.mojang.math.Axis;
import com.voltaje.planeta.PlanetaRegistro;
import com.voltaje.planeta.VoltajePlaneta;
import com.voltaje.planeta.desastre.OlaEntity;
import com.voltaje.planeta.desastre.Tipo;
import com.voltaje.planeta.desastre.TornadoEntity;
import com.voltaje.planeta.red.Aviso;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Block;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

/** Lo que sabe el juego de cada jugador de los desastres: los avisos de la pantalla, el rugido y lo oscuro que se pone todo cerca de un tornado. */
@EventBusSubscriber(modid = VoltajePlaneta.MOD_ID, value = Dist.CLIENT)
public final class DesastresCliente {

    private static final String[] RUMBOS = { "al sur", "al suroeste", "al oeste", "al noroeste", "al norte", "al noreste", "al este", "al sureste" };

    private static List<Aviso> avisos = List.of();
    /** Los ticks que han pasado desde el último mensaje del servidor. */
    private static int hace = 0;
    private static final Map<Integer, Bramido> SUENAN = new HashMap<>();
    /** De 0 a 1: lo que oscurece un tornado cercano. */
    private static float sombra = 0;

    private DesastresCliente() {
    }

    public static void saber(List<Aviso> l) {
        avisos = l;
        hace = 0;
    }

    static List<Aviso> avisos() {
        return avisos;
    }

    /** Lo que falta para que empiece, en ticks. */
    static int falta(Aviso a) {
        return Math.max(0, a.espera() - hace);
    }

    public static void escombro(int tornado, int bloque, BlockPos desde) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null && mc.level.getEntity(tornado) instanceof TornadoEntity t)
            t.escombro(Block.stateById(bloque), desde);
    }

    @SubscribeEvent
    public static void cadaTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.isPaused())
            return;
        // si el servidor se calla, es que ya no hay nada
        if (++hace > 60)
            avisos = List.of();
        SUENAN.values().removeIf(Bramido::isStopped);
        float quiere = 0;
        if (mc.player != null)
            for (Bramido b : SUENAN.values())
                if (b.quien instanceof TornadoEntity t && !t.mini())
                    quiere = Math.max(quiere, t.cuajo * (float) Mth.clamp(1.15 - Math.sqrt(t.distanceToSqr(mc.player)) / 110, 0, 1) * (0.4f + 0.12f * t.fuerza()));
        sombra += (quiere - sombra) * 0.03f;
    }

    @SubscribeEvent
    public static void alSalir(ClientPlayerNetworkEvent.LoggingOut event) {
        avisos = new ArrayList<>();
        SUENAN.clear();
        sombra = 0;
    }

    /** El aire se pone verdoso y oscuro. */
    @SubscribeEvent
    public static void niebla(ViewportEvent.ComputeFogColor e) {
        if (sombra < 0.01f)
            return;
        e.setRed(e.getRed() * (1 - 0.55f * sombra));
        e.setGreen(e.getGreen() * (1 - 0.42f * sombra));
        e.setBlue(e.getBlue() * (1 - 0.55f * sombra));
    }

    // ------------------------------------------------------------------ el rugido

    /** Cada tornado y cada ola, mientras existen, tienen su rugido. */
    public static void sonar(Entity e) {
        // en las escenas de ayuda no suenan
        if (SUENAN.containsKey(e.getId()) || e.level() != Minecraft.getInstance().level)
            return;
        Bramido b = new Bramido(e, e instanceof OlaEntity ? PlanetaRegistro.SON_OLA.get() : PlanetaRegistro.SON_TORNADO.get());
        SUENAN.put(e.getId(), b);
        Minecraft.getInstance().getSoundManager().play(b);
    }

    private static final class Bramido extends AbstractTickableSoundInstance {

        private final Entity quien;

        Bramido(Entity quien, SoundEvent s) {
            super(s, SoundSource.WEATHER, SoundInstance.createUnseededRandom());
            this.quien = quien;
            looping = true;
            delay = 0;
            volume = 0.01f;
            attenuation = Attenuation.NONE;
            relative = true;
        }

        @Override
        public boolean canStartSilent() {
            return true;
        }

        @Override
        public void tick() {
            LocalPlayer p = Minecraft.getInstance().player;
            if (quien.isRemoved() || p == null || p.level() != quien.level()) {
                volume -= 0.05f;
                if (volume <= 0)
                    stop();
                return;
            }
            double lejos = quien.position().subtract(p.position()).horizontalDistance(), hasta = 130;
            float f = 1;
            if (quien instanceof TornadoEntity t) {
                hasta = t.mini() ? 26 : 70 + t.fuerza() * 22;
                f = t.cuajo * (t.mini() ? 0.5f : 1);
                pitch = t.mini() ? 1.7f : 1.12f - t.fuerza() * 0.07f;
            } else if (quien instanceof OlaEntity o) {
                lejos = Math.max(0, lejos - o.ancho() * 0.3);
                f = Math.min(1, o.alto / 3);
            }
            float quiere = f * (float) Math.pow(Mth.clamp(1 - lejos / hasta, 0, 1), 1.4);
            // bajo techo se oye apagado
            if (!p.level().canSeeSky(BlockPos.containing(p.getEyePosition())))
                quiere *= 0.55f;
            volume += (quiere - volume) * 0.08f;
        }
    }

    // ------------------------------------------------------------------ los avisos de la pantalla

    static ResourceLocation icono(Tipo t) {
        return VoltajePlaneta.rl("textures/gui/" + t.name().toLowerCase(java.util.Locale.ROOT) + ".png");
    }

    static String reloj(int ticks) {
        int s = (ticks + 19) / 20;
        return s / 60 + ":" + (s % 60 < 10 ? "0" : "") + s % 60;
    }

    static double lejos(Aviso a, double x, double z) {
        return Math.sqrt(Mth.square(a.x() - x) + Mth.square(a.z() - z));
    }

    static String rumbo(double dx, double dz) {
        return RUMBOS[Math.floorMod(Math.round((float) (Mth.atan2(-dx, dz) * Mth.RAD_TO_DEG) / 45), 8)];
    }

    public static void dibujar(GuiGraphics g, DeltaTracker dt) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null || avisos.isEmpty() || mc.options.hideGui || mc.getDebugOverlay().showDebugScreen())
            return;
        int y = 22;
        for (Aviso a : avisos.stream().sorted(java.util.Comparator.comparingInt(Aviso::espera)).limit(3).toList()) {
            uno(g, mc, p, a, (g.guiWidth() - 204) / 2, y);
            y += 32;
        }
    }

    private static void uno(GuiGraphics g, Minecraft mc, LocalPlayer p, Aviso a, int x, int y) {
        int falta = falta(a), w = 204, h = 28, color = 0xFF000000 | a.tipo().color;
        boolean ya = falta == 0, parpadea = (ya || falta < 400) && p.tickCount / 8 % 2 == 0;
        g.fill(x, y, x + w, y + h, 0xD8101418);
        g.fill(x, y, x + 3, y + h, parpadea ? 0xFFFF3B2A : color);
        g.fill(x, y, x + w, y + 1, parpadea ? 0xFFFF3B2A : 0xFF55606C);
        g.fill(x, y + h - 1, x + w, y + h, 0xFF2A3138);
        g.blit(icono(a.tipo()), x + 7, y + 6, 0, 0, 16, 16, 16, 16);
        g.drawString(mc.font, a.tipo().nombre.toUpperCase(java.util.Locale.ROOT) + " " + a.tipo().fuerza(a.fuerza()), x + 28, y + 5, ya ? 0xFFFF6A5A : color, false);
        double dx = a.x() - p.getX(), dz = a.z() - p.getZ();
        // de la ola importa lo que le falta para llegar, no por dónde está su centro
        int lejos = a.tipo() == Tipo.TSUNAMI ? (int) Math.abs(dx * Mth.cos(a.rumbo()) + dz * Mth.sin(a.rumbo())) : (int) lejos(a, p.getX(), p.getZ());
        String t = !ya ? "Empieza en " + reloj(falta) + ", " + rumbo(dx, dz)
                : switch (a.tipo()) {
                    case TORNADO -> "A " + lejos + " m, " + rumbo(dx, dz) + (lejos < a.alcance() * 1.6 ? ". ¡A cubierto!" : "");
                    case TERREMOTO -> "¡Cuidado con los techos y las grietas!";
                    case TSUNAMI -> "A " + lejos + " m. ¡Sube a un sitio alto!";
                };
        g.drawString(mc.font, t, x + 28, y + 16, 0xFFD6DEE4, false);
        // la flecha: hacia dónde queda, según adónde miras
        g.pose().pushPose();
        g.pose().translate(x + w - 15, y + 14, 0);
        g.pose().mulPose(Axis.ZP.rotationDegrees((float) (Mth.atan2(-dx, dz) * Mth.RAD_TO_DEG) - p.getViewYRot(1) + 180));
        for (int i = 0; i < 7; i++)
            g.fill(-i / 2 - 1, -8 + i, i / 2 + 1, -7 + i, parpadea ? 0xFFFF6A5A : 0xFFFFFFFF);
        g.fill(-1, -1, 1, 7, parpadea ? 0xFFFF6A5A : 0xFFFFFFFF);
        g.pose().popPose();
    }
}
