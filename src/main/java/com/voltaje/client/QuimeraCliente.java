package com.voltaje.client;

import com.voltaje.Voltaje;
import com.voltaje.genetica.Gen;
import com.voltaje.genetica.PoderPayload;
import com.voltaje.genetica.QuimeraEntity;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.HitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.CalculateDetachedCameraDistanceEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** Lo de ir montado en una quimera que pasa en el juego de quien la monta: las teclas, el poder con el clic izquierdo y su panel. */
@EventBusSubscriber(modid = Voltaje.MOD_ID, value = Dist.CLIENT)
public final class QuimeraCliente {

    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "quimera");

    private QuimeraCliente() {
    }

    private static QuimeraEntity mia() {
        var p = Minecraft.getInstance().player;
        return p != null && p.getVehicle() instanceof QuimeraEntity q && q.getControllingPassenger() == p ? q : null;
    }

    @SubscribeEvent
    public static void teclas(ClientTickEvent.Pre event) {
        QuimeraEntity q = mia();
        if (q != null) {
            Minecraft mc = Minecraft.getInstance();
            q.subir = mc.screen == null && mc.options.keyJump.isDown();
        }
    }

    /** Con el clic izquierdo usa su poder, menos cuando se está picando un bloque. */
    @SubscribeEvent
    public static void clic(InputEvent.InteractionKeyMappingTriggered event) {
        QuimeraEntity q = mia();
        Minecraft mc = Minecraft.getInstance();
        if (q == null || !event.isAttack() || event.getHand() != InteractionHand.MAIN_HAND || mc.hitResult != null && mc.hitResult.getType() == HitResult.Type.BLOCK)
            return;
        event.setCanceled(true);
        event.setSwingHand(false);
        if (!q.listo())
            return;
        PacketDistributor.sendToServer(new PoderPayload());
        q.impulso(mc.player.getLookAngle());
    }

    @SubscribeEvent
    public static void lejos(CalculateDetachedCameraDistanceEvent event) {
        QuimeraEntity q = mia();
        if (q != null)
            event.setDistance(Math.max(event.getDistance(), 4 + q.getBbWidth() * 1.4f));
    }

    /** Abajo a la derecha: cómo se llama, cómo está y si tiene listo el poder. */
    public static void dibujar(GuiGraphics g, DeltaTracker delta) {
        QuimeraEntity q = mia();
        Minecraft mc = Minecraft.getInstance();
        if (q == null || mc.options.hideGui)
            return;
        Gen gen = q.gen();
        int w = 118, h = 46, x = g.guiWidth() - w - 6, y = g.guiHeight() - h - 6;
        CampanaCliente.marco(g, x - 1, y - 1, w + 2, h + 2, 0xE01C1828);
        g.fill(x, y, x + w, y + 12, 0xFF000000 | mitad(gen.color));
        g.drawString(mc.font, CampanaCliente.corta(mc.font, q.getDisplayName().getString(), w - 8), x + 4, y + 2, 0xFFFFFFFF, true);
        float vida = Mth.clamp(q.getHealth() / q.getMaxHealth(), 0, 1);
        barra(g, x + 4, y + 16, w - 8, vida, vida > 0.35f ? 0xFFE84A4A : 0xFFFF2020);
        float falta = q.recarga(delta.getGameTimeDeltaPartialTick(true));
        g.drawString(mc.font, gen.poder, x + 4, y + 24, falta <= 0 ? 0xFFFFFFFF : 0xFF8A94A0, false);
        barra(g, x + 4, y + 36, w - 8, 1 - falta, 0xFF000000 | gen.color);
    }

    private static int mitad(int c) {
        return (c >> 1) & 0x7F7F7F;
    }

    private static void barra(GuiGraphics g, int x, int y, int w, float tanto, int color) {
        g.fill(x, y, x + w, y + 5, 0xFF07090D);
        int l = Math.round(w * Mth.clamp(tanto, 0, 1));
        g.fill(x, y, x + l, y + 5, color);
        g.fill(x, y, x + l, y + 1, 0x60FFFFFF);
    }
}
