package com.voltaje.feria.client;

import com.voltaje.feria.VoltajeFeria;
import com.voltaje.feria.choque.AutoChoqueEntity;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

/** Los coches de choque para quien conduce: la vista tiembla con los golpes, y arriba salen los puntos y el tiempo. */
@EventBusSubscriber(modid = VoltajeFeria.MOD_ID, value = Dist.CLIENT)
public final class ChoqueCliente {

    private static float golpe = 0, golpeAntes = 0;

    private ChoqueCliente() {
    }

    /** Lo llama el coche cuando le dan. */
    public static void golpe(AutoChoqueEntity a, float fuerza) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && mc.player.getVehicle() == a)
            golpe = Math.max(golpe, fuerza);
    }

    @SubscribeEvent
    public static void cadaTick(ClientTickEvent.Post event) {
        golpeAntes = golpe;
        golpe = golpe < 0.02f ? 0 : golpe * 0.8f;
    }

    @SubscribeEvent
    public static void camara(ViewportEvent.ComputeCameraAngles event) {
        Minecraft mc = Minecraft.getInstance();
        if (golpe <= 0 || mc.player == null || mc.screen instanceof ConstructorScreen)
            return;
        float pt = (float) event.getPartialTick(), t = mc.player.tickCount + pt, f = Mth.lerp(pt, golpeAntes, golpe) * mc.options.screenEffectScale().get().floatValue();
        event.setPitch(event.getPitch() + f * 5 * Mth.sin(t * 2.7f));
        event.setRoll(event.getRoll() + f * 7 * Mth.sin(t * 2.1f + 1));
    }

    public static void panel(GuiGraphics g, DeltaTracker reloj) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui || !(mc.player.getVehicle() instanceof AutoChoqueEntity a))
            return;
        int cx = g.guiWidth() / 2, q = a.queda() / 20;
        String s = a.queda() > 0 ? q / 60 + ":" + String.format("%02d", q % 60) : "Espera a que empiece la ronda";
        int an = a.queda() > 0 ? 96 : mc.font.width(s) + 12;
        g.fill(cx - an / 2, 6, cx + an / 2, 24, 0xA0101620);
        g.fill(cx - an / 2, 23, cx + an / 2, 24, 0xFFFF7AB8);
        if (a.queda() <= 0) {
            g.drawCenteredString(mc.font, s, cx, 11, 0xFFFFE8A0);
            return;
        }
        g.drawString(mc.font, s, cx - 40, 11, q < 6 && q % 2 == 0 ? 0xFFFF5A4A : 0xFFFFFFFF);
        String p = a.puntos() + (a.puntos() == 1 ? " punto" : " puntos");
        g.drawString(mc.font, p, cx + 42 - mc.font.width(p), 11, 0xFFFFD24A);
    }
}
