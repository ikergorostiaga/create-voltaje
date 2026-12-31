package com.voltaje.jurasico.client;

import com.voltaje.client.CampanaCliente;
import com.voltaje.jurasico.VoltajeJurasico;
import com.voltaje.jurasico.dino.DinoEntity;
import com.voltaje.jurasico.red.OrdenDinoPayload;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.CalculateDetachedCameraDistanceEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** Montar un dinosaurio: el mordisco con el clic izquierdo, la cámara más lejos y sus barras. */
@EventBusSubscriber(modid = VoltajeJurasico.MOD_ID, value = Dist.CLIENT)
public final class DinoCliente {

    private static int espera = 0;

    private DinoCliente() {
    }

    private static DinoEntity mio() {
        var p = Minecraft.getInstance().player;
        return p != null && p.getVehicle() instanceof DinoEntity d && d.getControllingPassenger() == p ? d : null;
    }

    /** Si va montado en él quien mira, y con sus propios ojos: entonces lleva la cabeza baja para que no le tape la vista. */
    static boolean conSusOjos(DinoEntity d) {
        Minecraft mc = Minecraft.getInstance();
        return mc.player != null && mc.player.getVehicle() == d && mc.getCameraEntity() == mc.player && mc.options.getCameraType().isFirstPerson() && !(mc.screen instanceof PantallaDino);
    }

    @SubscribeEvent
    public static void teclas(ClientTickEvent.Pre event) {
        if (espera > 0)
            espera--;
        DinoEntity d = mio();
        if (d != null) {
            Minecraft mc = Minecraft.getInstance();
            d.subir = mc.screen == null && mc.options.keyJump.isDown();
        }
    }

    @SubscribeEvent
    public static void clic(InputEvent.InteractionKeyMappingTriggered event) {
        DinoEntity d = mio();
        if (d == null || !event.isAttack())
            return;
        event.setCanceled(true);
        event.setSwingHand(false);
        if (espera > 0)
            return;
        espera = 10;
        PacketDistributor.sendToServer(new OrdenDinoPayload(d.getId(), OrdenDinoPayload.MORDER));
        // el picado del pteranodon: el acelerón se nota al momento
        d.picado(Minecraft.getInstance().player.getLookAngle());
    }

    @SubscribeEvent
    public static void lejos(CalculateDetachedCameraDistanceEvent event) {
        var p = Minecraft.getInstance().player;
        if (p != null && p.getVehicle() instanceof DinoEntity d)
            event.setDistance(Math.max(event.getDistance(), 4 + d.getBbWidth() * 1.6f + d.getBbHeight() * 0.6f));
    }

    public static void temblor(DinoEntity d, float fuerza, int ticks, double lejos) {
        var p = Minecraft.getInstance().player;
        com.voltaje.client.Temblor.sumar(d.position(), p != null && p.getVehicle() == d ? fuerza * 0.35f : fuerza, ticks, lejos);
    }

    /** Abajo a la derecha: cómo está y si tiene listo el poder. */
    public static void dibujar(GuiGraphics g, DeltaTracker delta) {
        DinoEntity d = mio();
        Minecraft mc = Minecraft.getInstance();
        if (d == null || mc.options.hideGui)
            return;
        int w = 124, h = 58, x = g.guiWidth() - w - 6, y = g.guiHeight() - h - 6, c = d.especie().color;
        CampanaCliente.marco(g, x - 1, y - 1, w + 2, h + 2, 0xE0181C14);
        g.fill(x, y, x + w, y + 12, 0xFF000000 | c >> 1 & 0x7F7F7F);
        g.drawString(mc.font, CampanaCliente.corta(mc.font, d.getDisplayName().getString(), w - 8), x + 4, y + 2, 0xFFFFFFFF, true);
        float vida = Mth.clamp(d.getHealth() / d.getMaxHealth(), 0, 1), falta = d.recarga(delta.getGameTimeDeltaPartialTick(true));
        barra(g, x + 4, y + 16, w - 8, vida, vida > 0.35f ? 0xFFE84A4A : 0xFFFF2020);
        barra(g, x + 4, y + 24, w - 8, d.saciado() / 100f, d.hambriento() ? 0xFFFF7A20 : 0xFFD8A048);
        g.drawString(mc.font, d.especie().poder, x + 4, y + 34, falta <= 0 ? 0xFFFFFFFF : 0xFF8A94A0, false);
        barra(g, x + 4, y + 46, w - 8, 1 - falta, 0xFF000000 | c);
    }

    static void barra(GuiGraphics g, int x, int y, int w, float tanto, int color) {
        g.fill(x, y, x + w, y + 5, 0xFF07090D);
        int l = Math.round(w * Mth.clamp(tanto, 0, 1));
        g.fill(x, y, x + l, y + 5, color);
        g.fill(x, y, x + l, y + 1, 0x60FFFFFF);
    }
}
