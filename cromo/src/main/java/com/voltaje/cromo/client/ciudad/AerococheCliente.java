package com.voltaje.cromo.client.ciudad;

import com.mojang.blaze3d.vertex.PoseStack;
import com.voltaje.cromo.CromoRegistro;
import com.voltaje.cromo.VoltajeCromo;
import com.voltaje.cromo.ciudad.AerococheEntity;
import com.voltaje.cromo.client.CromoTeclas;
import com.voltaje.cromo.moto.MotoEntity;
import com.voltaje.cromo.red.OrdenPayload;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.CalculateDetachedCameraDistanceEvent;
import net.neoforged.neoforge.client.event.ComputeFovModifierEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

/** Lo que pasa en el juego de quien va en un aerocoche: las teclas de subir y bajar, el ruido, la cámara y el cuadro de mandos. */
@EventBusSubscriber(modid = VoltajeCromo.MOD_ID, value = Dist.CLIENT)
public final class AerococheCliente {

    private static final String SUENA = VoltajeCromo.MOD_ID + "_aerocoche";

    private AerococheCliente() {
    }

    private static AerococheEntity mio() {
        LocalPlayer p = Minecraft.getInstance().player;
        return p != null && p.getVehicle() instanceof AerococheEntity c ? c : null;
    }

    /** 1 para subir y -1 para bajar, si el que conduce es este jugador. */
    public static int vertical(LivingEntity piloto) {
        return piloto instanceof LocalPlayer p ? (p.input.jumping ? 1 : 0) - (Minecraft.getInstance().options.keySprint.isDown() ? 1 : 0) : 0;
    }

    /** Se ha dado contra algo: lo cuenta al servidor, que es quien lleva los daños. */
    public static void choque(AerococheEntity c, float v) {
        if (mio() != c || c.sacude > 0)
            return;
        c.sacude = 10;
        CromoTeclas.orden(OrdenPayload.CHOQUE, Math.round(v * 100), 0);
    }

    @SubscribeEvent
    public static void mano(RenderHandEvent event) {
        AerococheEntity c = mio();
        if (c != null && (event.getItemStack().isEmpty() || c.getControllingPassenger() == Minecraft.getInstance().player))
            event.setCanceled(true);
    }

    @SubscribeEvent
    public static void lejos(CalculateDetachedCameraDistanceEvent event) {
        AerococheEntity c = mio();
        if (c != null)
            event.setDistance(Math.max(event.getDistance(), 7.5f + c.rapidez() * 1.8f));
    }

    @SubscribeEvent
    public static void camara(ViewportEvent.ComputeCameraAngles event) {
        AerococheEntity c = mio();
        if (c != null)
            event.setRoll(event.getRoll() + c.ladeo((float) event.getPartialTick()) * (Minecraft.getInstance().options.getCameraType().isFirstPerson() ? 0.35f : 0.12f));
    }

    @SubscribeEvent
    public static void vista(ComputeFovModifierEvent event) {
        AerococheEntity c = mio();
        if (c != null && event.getPlayer() == Minecraft.getInstance().player)
            event.setNewFovModifier(event.getNewFovModifier() * (1 + 0.14f * Mth.clamp(c.rapidez() - 0.4f, 0, 1.2f)));
    }

    /** Lo llama el coche en cada tick, si va encendido. */
    public static void efectos(AerococheEntity c) {
        Minecraft mc = Minecraft.getInstance();
        if (c.level() != mc.level || mc.player == null || c.distanceToSqr(mc.player) > 44 * 44)
            return;
        var datos = c.getPersistentData();
        if (!datos.getBoolean(SUENA)) {
            datos.putBoolean(SUENA, true);
            mc.getSoundManager().play(new Motor(c));
        }
    }

    /** Un zumbido grave, que sube con la velocidad. */
    private static class Motor extends AbstractTickableSoundInstance {

        private final AerococheEntity c;

        Motor(AerococheEntity c) {
            super(CromoRegistro.SON_AEROCOCHE_MOTOR.get(), SoundSource.NEUTRAL, SoundInstance.createUnseededRandom());
            this.c = c;
            looping = true;
            volume = 0.01f;
            tick();
        }

        @Override
        public boolean canStartSilent() {
            return true;
        }

        @Override
        public void tick() {
            LocalPlayer p = Minecraft.getInstance().player;
            if (c.isRemoved() || !c.encendido() || p == null || c.distanceToSqr(p) > 48 * 48) {
                c.getPersistentData().putBoolean(SUENA, false);
                stop();
                return;
            }
            x = c.getX();
            y = c.getY();
            z = c.getZ();
            float v = Math.min(1.5f, c.rapidez());
            volume += ((c == p.getVehicle() ? 0.30f : 0.42f) + v * 0.35f - volume) * 0.2f;
            pitch += (0.75f + v * 0.5f - pitch) * 0.2f;
        }
    }

    /** Velocidad, altura y batería, abajo a la derecha. */
    public static void dibujar(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        AerococheEntity c = mio();
        if (c == null || c.modo() != AerococheEntity.LIBRE || mc.options.hideGui || mc.getDebugOverlay().showDebugScreen())
            return;
        int color = 0xFF000000 | MotoEntity.neon(c.color()), x = g.guiWidth() - 112, y = g.guiHeight() - 58;
        Font f = mc.font;
        PoseStack ms = g.pose();
        g.fill(x, y, x + 104, y + 50, 0x90070510);
        g.fill(x, y, x + 104, y + 1, color);
        g.fill(x, y, x + 1, y + 12, color);
        g.fill(x + 103, y, x + 104, y + 12, color);
        float v = c.rapidez();
        ms.pushPose();
        ms.translate(x + 8, y + 8, 0);
        ms.scale(2, 2, 1);
        g.drawString(f, String.valueOf(Math.round(v * 144)), 0, 0, 0xFFFFFFFF, true);
        ms.popPose();
        g.drawString(f, "km/h", x + 48, y + 14, 0xFF9FB4C4, false);
        String alto = Math.round(c.getY()) + " m";
        g.drawString(f, alto, x + 98 - f.width(alto), y + 6, 0xFFB8C6D4, false);
        // la velocidad, en rayitas
        for (int i = 0; i < 24; i++) {
            boolean lleno = i / 24f < v / 1.45f;
            g.fill(x + 7 + i * 4, y + 28, x + 9 + i * 4, y + 33, lleno ? i > 18 ? 0xFFFFFFFF : color : 0x50FFFFFF);
        }
        float llena = c.getEnergia() / (float) AerococheEntity.CAPACIDAD, salud = c.salud() / (float) AerococheEntity.VIDA;
        barra(g, x + 7, y + 37, 90, llena, llena < 0.15f ? 0xFFFF4040 : 0xFF45E0FF);
        if (salud < 1)
            barra(g, x + 7, y + 43, 90, salud, salud < 0.3f ? 0xFFFF4040 : 0xFFFFB040);
        if (c.getFirstPassenger() == mc.player && c.tickCount % 400 < 100 && c.onGround())
            g.drawCenteredString(f, "Espacio sube, correr baja", x + 52, y - 11, 0xFF9FB4C4);
    }

    private static void barra(GuiGraphics g, int x, int y, int w, float parte, int color) {
        g.fill(x, y, x + w, y + 4, 0xC0101820);
        g.fill(x, y, x + Math.round(w * Mth.clamp(parte, 0, 1)), y + 4, color);
    }
}
