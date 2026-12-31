package com.voltaje.infeccion.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.voltaje.infeccion.InfeccionItems;
import com.voltaje.infeccion.VoltajeInfeccion;
import com.voltaje.infeccion.mal.Contagio;
import com.voltaje.infeccion.red.Red;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** Lo enfermo que está cada uno, visto desde aquí: el tubo de al lado de la barra, las venas en los bordes de la pantalla y la máscara puesta. */
@EventBusSubscriber(modid = VoltajeInfeccion.MOD_ID, value = Dist.CLIENT)
public final class EnfermoCliente {

    private static final ResourceLocation TUBO = VoltajeInfeccion.rl("textures/gui/tubo.png"), VENAS = VoltajeInfeccion.rl("textures/gui/enfermo.png"), MASCARA = VoltajeInfeccion.rl("textures/gui/mascara.png"),
            BIO = VoltajeInfeccion.rl("textures/gui/bio.png"), ESCUDO = VoltajeInfeccion.rl("textures/gui/escudo.png");
    /** Lo que se nota el último empujón de la enfermedad. */
    private static float susto = 0;

    private EnfermoCliente() {
    }

    public static void saber(Red.Enfermo m) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || !(mc.level.getEntity(m.id()) instanceof LivingEntity e))
            return;
        Contagio c = Contagio.de(e);
        if (e == mc.player && m.nivel() > c.nivel + 2)
            susto = 1;
        c.nivel = m.nivel();
        c.inmune = m.inmune();
        c.freno = m.freno();
    }

    /** De 0 a 100, sin saltos. */
    public static float nivel(LivingEntity e) {
        Contagio c = Contagio.si(e);
        return c == null ? 0 : c.suave;
    }

    @SubscribeEvent
    public static void cadaTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.isPaused())
            return;
        susto *= 0.93f;
        for (Entity e : mc.level.entitiesForRendering())
            if (e instanceof LivingEntity v) {
                Contagio c = Contagio.si(v);
                if (c == null)
                    continue;
                c.suave = Math.abs(c.nivel - c.suave) < 0.05f ? c.nivel : c.suave + (c.nivel - c.suave) * 0.08f;
                if (c.inmune > 0)
                    c.inmune--;
                if (c.freno > 0)
                    c.freno--;
            }
    }

    private static boolean fuera(Minecraft mc, LocalPlayer p) {
        return p == null || mc.options.hideGui || p.isSpectator();
    }

    /** La máscara puesta, en primera persona. */
    static void mascara(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (fuera(mc, mc.player) || !mc.options.getCameraType().isFirstPerson() || !mc.player.getItemBySlot(EquipmentSlot.HEAD).is(InfeccionItems.MASCARA.get()))
            return;
        // el aliento empaña un poco los cristales
        float vaho = 0.5f + 0.5f * Mth.sin((mc.player.tickCount + delta.getGameTimeDeltaPartialTick(false)) * 0.08f);
        entera(g, MASCARA, 1);
        g.fillGradient(0, g.guiHeight() / 2, g.guiWidth(), g.guiHeight(), 0x00DDEEE4, (int) (vaho * 26) << 24 | 0xDDEEE4);
    }

    /** Las venas que entran desde los bordes, al ritmo del corazón. */
    static void venas(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (fuera(mc, p) || !mc.options.getCameraType().isFirstPerson())
            return;
        float n = nivel(p), t = p.tickCount + delta.getGameTimeDeltaPartialTick(false), ritmo = n > 75 ? 0.32f : 0.2f, late = (float) Math.pow(0.5 + 0.5 * Mth.sin(t * ritmo), 6);
        float a = Mth.clamp((n - 20) / 80, 0, 1) * (0.72f + 0.28f * late) + susto * 0.5f;
        if (a > 0.01f)
            entera(g, VENAS, Math.min(1, a));
    }

    private static void entera(GuiGraphics g, ResourceLocation que, float a) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        g.setColor(1, 1, 1, a);
        g.blit(que, 0, 0, g.guiWidth(), g.guiHeight(), 0, 0, 256, 144, 256, 144);
        g.setColor(1, 1, 1, 1);
        RenderSystem.disableBlend();
    }

    /** El tubo de la derecha: verde al principio, y rojo cuando ya queda poco para convertirse. */
    static void tubo(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        Contagio c = p == null ? null : Contagio.si(p);
        if (fuera(mc, p) || c == null || c.suave < 0.5f && c.inmune <= 0)
            return;
        float n = c.suave, t = p.tickCount + delta.getGameTimeDeltaPartialTick(false);
        int x = g.guiWidth() / 2 + 98, y = g.guiHeight() - 56;
        if (n >= 75)
            x += Math.round(Mth.sin(t * 1.7f) * (n - 70) / 30);
        RenderSystem.enableBlend();
        g.blit(TUBO, x, y, 0, 0, 16, 54, 32, 64);
        int lleno = Math.round(45 * n / 100);
        float rojo = Mth.clamp((n - 45) / 40, 0, 1);
        g.setColor(1, 1 - rojo * 0.75f, 1 - rojo * 0.6f, 1);
        // el líquido se estrecha abajo, como el tubo
        for (int i = 0; i < lleno; i++) {
            int fila = 50 - i, m = fila < 46 ? 0 : (fila - 45) / 2;
            g.blit(TUBO, x + 3 + m, y + fila, 18 + m, fila, 10 - 2 * m, 1, 32, 64);
        }
        g.setColor(1, 1, 1, 1);
        // las burbujas que suben
        for (int i = 0; i < 3 && lleno > 8; i++) {
            float k = (t * 0.02f + i * 0.37f) % 1;
            int by = y + 50 - (int) (k * (lleno - 4));
            g.fill(x + 5 + i * 2, by, x + 6 + i * 2, by + 1, 0x90FFFFFF);
        }
        if (c.inmune > 0)
            g.blit(ESCUDO, x + 17, y + 36, 0, 0, 16, 16, 16, 16);
        else if (n >= 25)
            g.blit(BIO, x + 17, y + 36, 0, 0, 16, 16, 16, 16);
        RenderSystem.disableBlend();
        String s = c.inmune > 0 ? reloj(c.inmune) : Math.round(n) + "%";
        g.drawString(mc.font, s, x + 18, y + 26, c.inmune > 0 ? 0xFF8FE8FF : n >= 75 ? 0xFFFF5A4A : n >= 50 ? 0xFFFFB84A : 0xFFB4E64A, true);
        if (c.freno > 0 && c.inmune <= 0)
            g.drawString(mc.font, reloj(c.freno), x + 18, y + 15, 0xFFFFD98A, true);
    }

    private static String reloj(int ticks) {
        int s = ticks / 20;
        return s / 60 + ":" + (s % 60 < 10 ? "0" : "") + s % 60;
    }
}
