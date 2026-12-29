package com.voltaje.cromo.client;

import org.jetbrains.annotations.Nullable;

import com.mojang.blaze3d.systems.RenderSystem;
import com.voltaje.cromo.VoltajeCromo;
import com.voltaje.cromo.cuerpo.Cuerpo;
import com.voltaje.cromo.cuerpo.Implante;
import com.voltaje.cromo.item.ImplanteItem;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.phys.HitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;

/** Lo que ves en la pantalla cuando llevas cromo: la batería del cuerpo, la mira del ojo, el camuflaje y los arranques. */
@EventBusSubscriber(modid = VoltajeCromo.MOD_ID, value = Dist.CLIENT)
public final class CromoHud {

    static final int ARRANQUE = 90, CORAZON = 60;
    private static final int CIAN = 0xFF38E8FF, ROSA = 0xFFFF3CBE, ROJO = 0xFFFF4A5A, CLARO = 0xFFDCEBF5;
    private static final ResourceLocation TRAMA = VoltajeCromo.rl("textures/gui/camuflaje_vista.png"), BORDE = VoltajeCromo.rl("textures/gui/ojo_vista.png"),
            AIRE = ResourceLocation.fromNamespaceAndPath("voltaje_espacio", "aire");

    private CromoHud() {
    }

    // ------------------------------------------------------------------ la batería y los implantes, abajo a la izquierda

    static void cuerpo(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        Cuerpo c = Cuerpo.si(p);
        if (c == null || c.vacio() || mc.options.hideGui || p.isSpectator())
            return;
        int n = c.puestos().size(), w = Math.max(74, 8 + n * 12), x = 5, y = g.guiHeight() - 33;
        float parte = c.energia() / (float) Math.max(1, c.capacidad());
        boolean poca = parte < 0.15f;
        g.fill(x, y, x + w, y + 28, 0xB0080C14);
        g.fill(x, y, x + 2, y + 28, ROSA);
        g.fill(x + 2, y, x + w, y + 1, 0x8038E8FF);
        g.fill(x + w - 6, y + 27, x + w, y + 28, CIAN);
        g.fill(x + w - 1, y + 22, x + w, y + 28, CIAN);
        String s = Math.round(parte * 100) + " %";
        int color = poca ? p.tickCount / 6 % 2 == 0 ? 0xFFFFFFFF : ROJO : CIAN;
        g.drawString(mc.font, s, x + w - 4 - mc.font.width(s), y + 4, color, false);
        int bx = x + 6, bw = w - 14 - mc.font.width("100 %");
        g.fill(bx, y + 4, bx + bw, y + 11, 0xFF1A2430);
        g.fill(bx, y + 4, bx + Math.round(bw * parte), y + 11, color);
        g.fill(bx, y + 4, bx + Math.round(bw * parte), y + 5, 0x70FFFFFF);
        for (int i = 4; i < bw; i += 5)
            g.fill(bx + i, y + 4, bx + i + 1, y + 11, 0xFF080C14);
        int i = 0;
        for (Cuerpo.Puesto q : c.puestos().values()) {
            int ix = x + 6 + i++ * 12, iy = y + 14;
            g.pose().pushPose();
            g.pose().translate(ix, iy, 0);
            g.pose().scale(0.68f, 0.68f, 1);
            g.renderItem(ImplanteItem.con(q), 0, 0);
            g.pose().popPose();
            g.pose().pushPose();
            g.pose().translate(0, 0, 200);
            boolean apagado = !q.encendido || c.frito > 0 || c.energia() < q.implante.gasto(q.calidad);
            if (apagado)
                g.fill(ix, iy, ix + 11, iy + 11, 0xB0080C14);
            else if (q.recarga > 0) {
                float total = Math.max(1, q.implante.recarga(q.calidad) * 20);
                g.fill(ix, iy + Math.round(11 * (1 - Math.min(1, q.recarga / total))), ix + 11, iy + 11, 0xB0202C40);
            }
            g.pose().popPose();
        }
    }

    /** El aviso de "sin traje" del mod del espacio sobra si respiras con los pulmones nuevos. */
    @SubscribeEvent
    public static void sinTraje(RenderGuiLayerEvent.Pre event) {
        if (event.getName().equals(AIRE) && Cuerpo.activo(Minecraft.getInstance().player, Implante.BRANQUIAS) != null)
            event.setCanceled(true);
    }

    // ------------------------------------------------------------------ encima de la vista

    static void vista(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null || mc.options.hideGui)
            return;
        float pt = delta.getGameTimeDeltaPartialTick(false);
        int w = g.guiWidth(), h = g.guiHeight();
        Cuerpo c = Cuerpo.si(p);
        if (c != null && c.camuflaje > 0)
            camuflaje(g, mc.font, c, w, h, p.tickCount + pt);
        cerebro(g, mc, p, c, w, h, pt);
        if (OjoCliente.aumento(pt) > 1.02f)
            mira(g, mc, p, w, h, pt);
        if (PiernasCliente.carga > 0 && mc.options.getCameraType().isFirstPerson())
            carga(g, w, h);
        if (EfectosCliente.corazon >= 0)
            corazon(g, mc.font, w, h, EfectosCliente.corazon + pt);
        if (EfectosCliente.arranque >= 0 && EfectosCliente.arranca != null)
            arranque(g, mc.font, w, h, EfectosCliente.arranque, EfectosCliente.arranca);
    }

    private static void entera(GuiGraphics g, ResourceLocation textura, int w, int h, float r, float gr, float b, float a) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        g.setColor(r, gr, b, a);
        g.blit(textura, 0, 0, w, h, 0, 0, 256, 144, 256, 144);
        g.setColor(1, 1, 1, 1);
        RenderSystem.disableBlend();
    }

    // ------------------------------------------------------------------ la cámara lenta, la furia, el hackeo y la cabeza

    private static final ResourceLocation LENTO = VoltajeCromo.rl("textures/gui/lento_vista.png"), FURIA = VoltajeCromo.rl("textures/gui/furia_vista.png");

    /** Una barra con su nombre, debajo de la mira. */
    private static void reloj(GuiGraphics g, Font f, String nombre, int quedan, float total, int w, int y, int color) {
        int x = w / 2 - 45;
        g.fill(x, y, x + 90, y + 3, 0xA0101824);
        g.fill(x, y, x + Math.round(90 * Mth.clamp(quedan / total, 0, 1)), y + 3, color);
        String s = nombre + " " + (quedan + 19) / 20 + " s";
        g.drawString(f, s, w / 2 - f.width(s) / 2, y - 10, color, false);
    }

    private static void cerebro(GuiGraphics g, Minecraft mc, LocalPlayer p, @Nullable Cuerpo c, int w, int h, float pt) {
        float t = p.tickCount + pt, dentro = Mth.lerp(pt, LentoCliente.dentroAntes, LentoCliente.dentro);
        int y = h - 62 - (c != null && c.camuflaje > 0 ? 18 : 0);
        if (dentro > 0.01f) {
            entera(g, LENTO, w, h, 1, 1, 1, dentro * (0.85f + 0.15f * Mth.sin(t * 0.25f)));
            Cuerpo.Puesto x = c == null ? null : c.puesto(Implante.ACELERADOR);
            if (x != null && c.lento > 0) {
                reloj(g, mc.font, "CÁMARA LENTA", c.lento, x.valor(0) * 20, w, y, 0xFF4AFFC8);
                y -= 18;
            }
        }
        if (c == null)
            return;
        if (c.furia > 0) {
            // late, como el corazón
            float late = (float) Math.pow(Math.max(0, Mth.sin(t * 0.5f)), 4);
            entera(g, FURIA, w, h, 1, 1, 1, 0.7f + 0.3f * late);
            Cuerpo.Puesto x = c.puesto(Implante.BERSERKER);
            if (x != null)
                reloj(g, mc.font, "BERSERKER", c.furia, x.valor(0) * 20, w, y, 0xFFFF2A3A);
            y -= 18;
        }
        if (c.frito > 0) {
            String s = "CROMO HACKEADO. REINICIANDO... " + (c.frito + 19) / 20 + " s";
            if (p.tickCount / 5 % 3 != 0)
                g.drawString(mc.font, s, w / 2 - mc.font.width(s) / 2, h / 2 + 28, ROSA, true);
        }
        HackeoCliente.barra(g, mc.font, w, h, pt);
        PsicosisCliente.pantalla(g, mc.font, c, w, h, t);
        // lo que le queda de persona, solo si ya va mal
        int real = c.humanidad() >= 50 ? 0 : c.humanidad() >= 25 ? 1 : c.humanidad() >= 8 ? 2 : 3;
        if (real > 0) {
            boolean tapado = c.inhibidor > 0;
            String s = tapado ? "Inhibidor " + (c.inhibidor + 1199) / 1200 + " min" : "Humanidad " + Math.max(0, c.humanidad()) + " %";
            g.pose().pushPose();
            g.pose().translate(5, h - 41, 0);
            g.pose().scale(0.75f, 0.75f, 1);
            g.drawString(mc.font, s, 0, 0, tapado ? 0xFF5AA0FF : real == 1 ? 0xFFFFC84A : real == 2 ? 0xFFFF7A3A : ROJO, true);
            g.pose().popPose();
        }
    }

    private static void camuflaje(GuiGraphics g, Font f, Cuerpo c, int w, int h, float t) {
        Cuerpo.Puesto p = c.puesto(Implante.CAMUFLAJE);
        float total = p == null ? 200 : p.valor(0) * 20, parte = Mth.clamp(c.camuflaje / total, 0, 1);
        // al acabarse parpadea
        float a = 0.55f + 0.12f * Mth.sin(t * 0.2f) - (c.camuflaje < 40 && c.camuflaje / 4 % 2 == 0 ? 0.35f : 0);
        entera(g, TRAMA, w, h, 0.5f, 0.95f, 1, a);
        int x = w / 2 - 45, y = h - 62;
        g.fill(x, y, x + 90, y + 3, 0xA0101824);
        g.fill(x, y, x + Math.round(90 * parte), y + 3, CIAN);
        String s = "CAMUFLAJE " + (c.camuflaje + 19) / 20 + " s";
        g.drawString(f, s, w / 2 - f.width(s) / 2, y - 10, CIAN, false);
    }

    /** El supersalto que se carga: una barra a cada lado de la mira. */
    private static void carga(GuiGraphics g, int w, int h) {
        float k = PiernasCliente.parteCarga();
        int alto = 22, lleno = Math.round(alto * k), y = h / 2 + 11, color = k >= 1 ? 0xFFFFFFFF : CIAN;
        for (int x : new int[] { w / 2 - 14, w / 2 + 12 }) {
            g.fill(x, y - alto, x + 2, y, 0x60101824);
            g.fill(x, y - lleno, x + 2, y, color);
        }
    }

    private static void mira(GuiGraphics g, Minecraft mc, LocalPlayer p, int w, int h, float pt) {
        float a = Mth.clamp((OjoCliente.aumento(pt) - 1) * 1.5f, 0, 1);
        entera(g, BORDE, w, h, 1, 1, 1, a);
        int cx = w / 2, cy = h / 2, r = Math.round(h * 0.33f), col = (int) (200 * a) << 24 | 0x38E8FF, tenue = (int) (90 * a) << 24 | 0x38E8FF;
        // la cruz con el hueco en medio, y las esquinas
        g.fill(cx - r, cy, cx - 14, cy + 1, tenue);
        g.fill(cx + 15, cy, cx + r + 1, cy + 1, tenue);
        g.fill(cx, cy - r, cx + 1, cy - 14, tenue);
        g.fill(cx, cy + 15, cx + 1, cy + r + 1, tenue);
        for (int i = 1; i < 6; i++) {
            int d = 14 + (r - 14) * i / 6;
            g.fill(cx - d, cy - 2, cx - d + 1, cy + 3, tenue);
            g.fill(cx + d, cy - 2, cx + d + 1, cy + 3, tenue);
            g.fill(cx - 2, cy + d, cx + 3, cy + d + 1, tenue);
        }
        for (int i = 0; i < 4; i++) {
            int sx = i % 2 == 0 ? -1 : 1, sy = i < 2 ? -1 : 1, ex = cx + sx * r, ey = cy + sy * r;
            g.fill(Math.min(ex, ex - sx * 18), ey, Math.max(ex, ex - sx * 18) + 1, ey + 1, col);
            g.fill(ex, Math.min(ey, ey - sy * 18), ex + 1, Math.max(ey, ey - sy * 18) + 1, col);
        }
        Font f = mc.font;
        g.drawString(f, "x" + Implante.coma(Math.round(OjoCliente.elegido() * 10) / 10f), cx + r - 26, cy + r - 12, col, false);
        HitResult donde = p.pick(200, pt, false);
        double lejos = donde.getType() == HitResult.Type.MISS ? -1 : donde.getLocation().distanceTo(p.getEyePosition(pt));
        g.drawString(f, lejos < 0 ? "--- m" : Math.round(lejos) + " m", cx - r + 4, cy + r - 12, col, false);
        LivingEntity e = OjoCliente.blanco;
        if (e != null)
            blanco(g, f, p, e, cx + 20, cy - 46);
    }

    /** La ficha del que está en la mira. */
    private static void blanco(GuiGraphics g, Font f, LocalPlayer p, LivingEntity e, int x, int y) {
        boolean malo = e instanceof Enemy;
        int color = malo ? ROJO : CIAN;
        Component nombre = e.getDisplayName();
        String vida = Math.round(e.getHealth()) + " / " + Math.round(e.getMaxHealth()), lejos = Math.round(e.distanceTo(p)) + " m";
        int w = Math.max(76, f.width(nombre) + 10);
        g.fill(x, y, x + w, y + 34, 0xB0080C14);
        g.fill(x, y, x + 2, y + 34, color);
        g.fill(x - 8, y + 34, x + 2, y + 35, color);
        g.drawString(f, nombre, x + 6, y + 3, CLARO, false);
        g.fill(x + 6, y + 14, x + w - 5, y + 18, 0xFF1A2430);
        g.fill(x + 6, y + 14, x + 6 + Math.round((w - 11) * Mth.clamp(e.getHealth() / e.getMaxHealth(), 0, 1)), y + 18, color);
        g.drawString(f, vida, x + 6, y + 22, color, false);
        g.drawString(f, lejos, x + w - 5 - f.width(lejos), y + 22, CLARO, false);
        if (e.getArmorValue() > 0) {
            String s = "Armadura " + e.getArmorValue();
            g.drawString(f, s, x + 6, y + 37, 0xFF8FA4B8, true);
        }
    }

    /** Has muerto y el segundo corazón arranca: todo negro, la línea plana, un latido y vuelta. */
    private static void corazon(GuiGraphics g, Font f, int w, int h, float t) {
        float negro = t < 22 ? 1 : Mth.clamp(1 - (t - 22) / 14, 0, 1);
        g.fill(0, 0, w, h, (int) (235 * negro) << 24 | 0x100004);
        int cy = h / 2, color = 0xFF000000 | 0xFF3A4A;
        float vivo = Mth.clamp((t - 16) / 6, 0, 1), fuera = Mth.clamp((CORAZON - t) / 12, 0, 1);
        if (fuera <= 0.04f)
            return;
        color = (int) (255 * fuera) << 24 | 0xFF3A4A;
        for (int x = 0; x < w; x += 2) {
            float u = (x / (float) w * 5 + t * 0.06f) % 1, pico = u > 0.42f && u < 0.58f ? Mth.sin((u - 0.42f) / 0.16f * Mth.TWO_PI) * (u < 0.5f ? 1 : 0.7f) : 0;
            int y = cy + Math.round(-pico * 46 * vivo);
            g.fill(x, y, x + 2, y + 2, color);
        }
        if (t > 14 && (int) (t / 4) % 2 == 0 || t > 30) {
            String s = t > 30 ? "SEGUNDO CORAZÓN EN MARCHA" : "SIN PULSO. REINICIANDO...";
            g.drawString(f, s, w / 2 - f.width(s) / 2, cy + 54, color, false);
        }
    }

    /** El implante recién puesto arranca: su nombre y sus líneas, que se van escribiendo. */
    private static void arranque(GuiGraphics g, Font f, int w, int h, int t, Implante i) {
        String nombre = Component.translatable(i.item().getDescriptionId()).getString().toUpperCase(java.util.Locale.ROOT);
        String uso = i.uso();
        String[] lineas = { "> CROMO OS", "> " + nombre, "> conectando nervios... OK", "> rechazo: 0 %", uso == null ? "> en marcha" : "> " + PantallaCuerpo.teclas(uso) };
        float a = t > ARRANQUE - 14 ? (ARRANQUE - t) / 14f : 1;
        if (a <= 0.05f)
            return;
        int alfa = (int) (255 * a) << 24, x = 12, y = 14, letras = t * 3;
        // las rayas de la imagen que se enciende
        if (t < 12)
            for (int k = 0; k < h; k += 3)
                g.fill(0, k, w, k + 1, (int) (90 * (1 - t / 12f)) << 24 | 0x38E8FF);
        for (int k = 0; k < lineas.length && letras > 0; k++) {
            String s = lineas[k].substring(0, Math.min(letras, lineas[k].length()));
            letras -= lineas[k].length();
            g.drawString(f, s + (letras <= 0 && t / 3 % 2 == 0 ? "_" : ""), x, y + k * 11, alfa | (k == 1 ? 0xFF3CBE : k == lineas.length - 1 ? 0xFFC86A : 0x38E8FF), true);
        }
    }
}
