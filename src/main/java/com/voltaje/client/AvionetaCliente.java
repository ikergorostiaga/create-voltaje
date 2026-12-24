package com.voltaje.client;

import java.util.Map;
import java.util.WeakHashMap;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.Voltaje;
import com.voltaje.sonido.VoltajeSonidos;
import com.voltaje.vehiculo.AvionetaEntity;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.CalculateDetachedCameraDistanceEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

/** Lo de la avioneta que solo pasa en el juego de quien la usa: las teclas, la cámara, los relojes y el ruido del motor. */
@EventBusSubscriber(modid = Voltaje.MOD_ID, value = Dist.CLIENT)
public final class AvionetaCliente {

    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "avioneta");
    private static final ResourceLocation RELOJES = ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "textures/gui/avioneta.png");
    private static final int ANCHO = 146, ALTO = 58;

    private AvionetaCliente() {
    }

    private static AvionetaEntity mia() {
        var p = Minecraft.getInstance().player;
        return p != null && p.getVehicle() instanceof AvionetaEntity a ? a : null;
    }

    // ------------------------------------------------------------------ teclas y cámara

    @SubscribeEvent
    public static void teclas(ClientTickEvent.Pre event) {
        AvionetaEntity a = mia();
        if (a == null)
            return;
        Minecraft mc = Minecraft.getInstance();
        boolean manda = mc.screen == null && a.getControllingPassenger() == mc.player;
        a.tirar = manda && mc.options.keyJump.isDown();
        a.miraLibre = manda && mc.options.keySprint.isDown();
    }

    @SubscribeEvent
    public static void lejos(CalculateDetachedCameraDistanceEvent event) {
        AvionetaEntity a = mia();
        if (a != null)
            event.setDistance(Math.max(event.getDistance(), 9 + a.rapidez() * 2));
    }

    /** Desde dentro, el mundo se ladea un poco con la avioneta. */
    @SubscribeEvent
    public static void camara(ViewportEvent.ComputeCameraAngles event) {
        AvionetaEntity a = mia();
        if (a != null && Minecraft.getInstance().options.getCameraType().isFirstPerson())
            event.setRoll(event.getRoll() + Mth.lerp((float) event.getPartialTick(), a.alabeoAntes, a.alabeo) * 0.45f);
    }

    /** Los que van dentro se inclinan con ella. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void alDibujar(RenderLivingEvent.Pre<?, ?> event) {
        if (!(event.getEntity().getVehicle() instanceof AvionetaEntity a))
            return;
        float pt = event.getPartialTick();
        PoseStack ms = event.getPoseStack();
        ms.pushPose();
        // el asiento ya baja o sube con el morro: aquí solo falta girar alrededor de él
        Vec3 asiento = a.getPosition(pt).add(0, AvionetaEntity.PIVOTE, 0).subtract(event.getEntity().getPosition(pt));
        float yaw = a.getViewYRot(pt);
        double y = Math.min(asiento.y, 1.2);
        ms.translate(0, y, 0);
        ms.mulPose(Axis.YP.rotationDegrees(-yaw));
        ms.mulPose(Axis.XP.rotationDegrees(a.getViewXRot(pt)));
        ms.mulPose(Axis.ZP.rotationDegrees(Mth.lerp(pt, a.alabeoAntes, a.alabeo)));
        ms.mulPose(Axis.YP.rotationDegrees(yaw));
        ms.translate(0, -y, 0);
    }

    @SubscribeEvent
    public static void alAcabar(RenderLivingEvent.Post<?, ?> event) {
        if (event.getEntity().getVehicle() instanceof AvionetaEntity)
            event.getPoseStack().popPose();
    }

    // ------------------------------------------------------------------ los relojes

    public static void dibujar(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        AvionetaEntity a = mia();
        if (a == null || mc.options.hideGui || mc.getDebugOverlay().showDebugScreen())
            return;
        float pt = delta.getGameTimeDeltaPartialTick(false);
        Font f = mc.font;
        // junto a la barra de objetos si cabe; si no, encima
        boolean cabe = g.guiWidth() / 2 - 100 >= ANCHO;
        int x = g.guiWidth() - ANCHO - 4, y = g.guiHeight() - ALTO - (cabe ? 4 : 52);
        g.blit(RELOJES, x, y, 0, 0, ANCHO, ALTO, 256, 128);

        // el horizonte: la bola azul y marrón se mueve con el morro y se ladea
        float cab = a.getViewXRot(pt), ala = Mth.lerp(pt, a.alabeoAntes, a.alabeo);
        int cx = x + 73, cy = y + 24;
        g.enableScissor(cx - 17, cy - 17, cx + 17, cy + 17);
        g.pose().pushPose();
        g.pose().translate(cx, cy, 0);
        g.pose().mulPose(Axis.ZP.rotationDegrees(-ala));
        int alto = Math.round(cab * 0.55f);
        g.fill(-30, -60, 30, -alto, 0xFF3F8FD8);
        g.fill(-30, -alto, 30, 60, 0xFF7A4E28);
        g.fill(-30, -alto, 30, -alto + 1, 0xFFFFFFFF);
        for (int k = -40; k <= 40; k += 10)
            if (k != 0) {
                int w = k % 20 == 0 ? 6 : 3, yy = Math.round(-k * 0.55f) - alto;
                g.fill(-w, yy, w, yy + 1, 0xA0FFFFFF);
            }
        g.pose().popPose();
        g.disableScissor();
        // el aro tapa las esquinas, y la avioneta de en medio no se mueve
        g.blit(RELOJES, cx - 19, cy - 19, 150, 0, 38, 38, 256, 128);

        float v = a.rapidez() * 72;
        aguja(g, x + 26, y + 24, -130 + Math.min(1.05f, v / 200) * 260, 14);
        double altura = a.getY();
        aguja(g, x + 120, y + 24, (float) (altura % 100) * 3.6f, 14);
        aguja(g, x + 120, y + 24, (float) (altura / 1000) * 360, 9);
        texto(g, f, Math.round(v) + " km/h", x + 26, y + 32, 0xFFFFFFFF);
        texto(g, f, Math.round(altura) + " m", x + 120, y + 32, 0xFFFFFFFF);
        // motor y batería
        barra(g, x + 21, y + 48, 48, a.getGas(), 0xFFF2B33C);
        float carga = a.getEnergia() / (float) a.capacidad();
        barra(g, x + 92, y + 48, 48, carga, carga < 0.15f && a.tickCount / 8 % 2 == 0 ? 0xFFE04040 : 0xFF46D6E8);

        String aviso = aviso(a);
        if (aviso != null && (a.tickCount / 6 % 3 != 0 || !a.seCae())) {
            int w = f.width(aviso);
            g.fill(cx - w / 2 - 4, y - 14, cx + w / 2 + 4, y - 2, 0xC0101418);
            g.drawString(f, aviso, cx - w / 2, y - 12, a.seCae() || a.getEnergia() <= 0 ? 0xFFFF5A4A : 0xFFFFD25A, false);
        }
    }

    private static String aviso(AvionetaEntity a) {
        if (a.getControllingPassenger() != Minecraft.getInstance().player)
            return null;
        if (a.getEnergia() <= 0)
            return a.enElAire() ? "Sin batería: planea y aterriza" : "Sin batería";
        if (a.seCae())
            return "¡Muy despacio! Baja el morro";
        if (a.onGround() && a.getGas() < 0.05f && a.rapidez() < 0.05f)
            return "W: dar motor";
        if (a.onGround() && a.rapidez() >= AvionetaEntity.DESPEGUE)
            return "¡Mira hacia arriba para despegar!";
        double suelo = a.level().getHeight(Heightmap.Types.MOTION_BLOCKING, a.getBlockX(), a.getBlockZ());
        if (a.enElAire() && a.sube() < -0.75f && a.getY() - suelo < 40)
            return "¡El suelo! Sube el morro";
        return null;
    }

    private static void texto(GuiGraphics g, Font f, String s, int cx, int y, int color) {
        g.pose().pushPose();
        g.pose().translate(cx, y, 0);
        g.pose().scale(0.5f, 0.5f, 1);
        g.drawString(f, s, -f.width(s) / 2, 0, color, false);
        g.pose().popPose();
    }

    private static void aguja(GuiGraphics g, int cx, int cy, float grados, int largo) {
        g.pose().pushPose();
        g.pose().translate(cx, cy, 0);
        g.pose().mulPose(Axis.ZP.rotationDegrees(grados));
        g.fill(-1, -largo + 3, 1, 2, 0xFFE8483A);
        g.pose().translate(-0.5f, 0, 0);
        g.fill(0, -largo, 1, 0, 0xFFFF8A70);
        g.pose().popPose();
        g.fill(cx - 1, cy - 1, cx + 1, cy + 1, 0xFFE8E2D0);
    }

    private static void barra(GuiGraphics g, int x, int y, int w, float f, int color) {
        int n = Math.round(w * Mth.clamp(f, 0, 1));
        g.fill(x, y, x + n, y + 4, color);
        g.fill(x, y, x + n, y + 1, 0x50FFFFFF);
        for (int i = 6; i < w; i += 6)
            g.fill(x + i, y, x + i + 1, y + 4, 0x60000000);
    }

    // ------------------------------------------------------------------ el ruido del motor

    private static final Map<Entity, Ruido> SONANDO = new WeakHashMap<>();

    @SubscribeEvent
    public static void ruidos(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.isPaused() || mc.level.getGameTime() % 5 != 0)
            return;
        for (Entity e : mc.level.entitiesForRendering())
            if (e instanceof AvionetaEntity a && Ruido.fuerza(a) > 0.05f) {
                Ruido s = SONANDO.get(a);
                if (s == null || s.isStopped() || !mc.getSoundManager().isActive(s)) {
                    s = new Ruido(a);
                    SONANDO.put(a, s);
                    mc.getSoundManager().play(s);
                }
            }
    }

    /** El zumbido del motor y la hélice, que sube con el gas, y el del aire al ir deprisa. */
    private static final class Ruido extends AbstractTickableSoundInstance {

        private final AvionetaEntity a;

        Ruido(AvionetaEntity a) {
            super(VoltajeSonidos.AVIONETA.get(), SoundSource.PLAYERS, SoundInstance.createUnseededRandom());
            this.a = a;
            looping = true;
            delay = 0;
            volume = 0.01f;
            x = a.getX();
            y = a.getY();
            z = a.getZ();
        }

        static float fuerza(AvionetaEntity a) {
            return Math.max(a.getGas(), a.enElAire() ? Math.min(0.35f, a.rapidez() * 0.25f) : 0);
        }

        @Override
        public boolean canStartSilent() {
            return true;
        }

        @Override
        public void tick() {
            float f = a.isRemoved() ? 0 : fuerza(a);
            if (f <= 0.02f) {
                stop();
                return;
            }
            x = a.getX();
            y = a.getY();
            z = a.getZ();
            volume += (2.2f * f - volume) * 0.2f;
            pitch += (0.55f + 0.5f * f + a.rapidez() * 0.12f - pitch) * 0.2f;
        }
    }
}
