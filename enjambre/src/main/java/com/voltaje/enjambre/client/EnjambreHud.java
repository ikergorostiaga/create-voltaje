package com.voltaje.enjambre.client;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.voltaje.enjambre.VoltajeEnjambre;
import com.voltaje.enjambre.llegada.CapsulaEntity;
import com.voltaje.enjambre.ser.Absorber;
import com.voltaje.enjambre.ser.Ataque;
import com.voltaje.enjambre.ser.Cuerpo;
import com.voltaje.enjambre.ser.Devorar;
import com.voltaje.enjambre.ser.Materia;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.CustomizeGuiOverlayEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

/** Lo que ve el alien por encima del juego: la masa en vez de los corazones y la comida, el núcleo, el ataque y el modo puestos, y la voz del enjambre. */
@EventBusSubscriber(modid = VoltajeEnjambre.MOD_ID, value = Dist.CLIENT)
public final class EnjambreHud {

    private record Frase(String que, int dura) {
    }

    private record Gana(float cuanto, int desde, int materia) {
    }

    private static final Deque<Frase> VOZ = new ArrayDeque<>();
    private static final Deque<Gana> GANA = new ArrayDeque<>();
    private static final int[] ANTES = new int[Materia.TODAS.length];
    private static int reloj = 0, vozEdad = 0, dolor = 0, jefes = 0;
    private static float masaAntes = -1, junta = 0;
    private static boolean listo = false;

    private EnjambreHud() {
    }

    public static void voz(String que) {
        if (VOZ.stream().anyMatch(f -> f.que.equals(que)))
            return;
        VOZ.addLast(new Frase(que, (int) (que.length() / 1.7f) + 64));
        // si se acumulan, la que está saliendo acaba antes
        while (VOZ.size() > 4)
            VOZ.removeFirst();
    }

    static void tick(@Nullable LocalPlayer p) {
        reloj++;
        dolor = Math.max(0, dolor - 1);
        if (!VOZ.isEmpty() && ++vozEdad > (VOZ.size() > 1 ? VOZ.peekFirst().dura - 25 : VOZ.peekFirst().dura)) {
            VOZ.removeFirst();
            vozEdad = 0;
        }
        GANA.removeIf(x -> reloj - x.desde > 28);
        Cuerpo c = Cuerpo.alien(p);
        if (p == null || c == null) {
            masaAntes = -1;
            listo = false;
            if (p == null)
                VOZ.clear();
            return;
        }
        if (masaAntes >= 0 && c.masa < masaAntes - 1.5f)
            dolor = 10;
        // lo que va entrando: la masa se junta un momento para no llenar la pantalla de numeritos
        if (masaAntes >= 0 && c.masa > masaAntes + 0.01f)
            junta += c.masa - masaAntes;
        masaAntes = c.masa;
        if (junta > 0 && reloj % 8 == 0) {
            // lo poquito que se cura solo no se anuncia
            if (junta >= 1.6f || c.brazo > 0)
                GANA.addLast(new Gana(junta, reloj, -1));
            junta = 0;
        }
        for (Materia m : Materia.TODAS) {
            int i = m.ordinal(), n = c.materias[i];
            if (listo && n > ANTES[i])
                GANA.addLast(new Gana(n - ANTES[i], reloj, i));
            ANTES[i] = n;
        }
        while (GANA.size() > 7)
            GANA.removeFirst();
        listo = true;
    }

    // ------------------------------------------------------------------ lo que se quita

    @SubscribeEvent
    public static void alDibujarCapa(RenderGuiLayerEvent.Pre event) {
        LocalPlayer p = Minecraft.getInstance().player;
        var n = event.getName();
        if (p != null && p.getVehicle() instanceof CapsulaEntity) {
            if (n.equals(VanillaGuiLayers.HOTBAR) || n.equals(VanillaGuiLayers.EXPERIENCE_BAR) || n.equals(VanillaGuiLayers.EXPERIENCE_LEVEL) || n.equals(VanillaGuiLayers.CROSSHAIR) || n.equals(VanillaGuiLayers.PLAYER_HEALTH) || n.equals(VanillaGuiLayers.FOOD_LEVEL)
                    || n.equals(VanillaGuiLayers.ARMOR_LEVEL) || n.equals(VanillaGuiLayers.AIR_LEVEL) || n.equals(VanillaGuiLayers.OVERLAY_MESSAGE) || n.equals(VanillaGuiLayers.VEHICLE_HEALTH) || n.equals(VanillaGuiLayers.SELECTED_ITEM_NAME))
                event.setCanceled(true);
            return;
        }
        if (Cuerpo.alien(p) != null && (n.equals(VanillaGuiLayers.PLAYER_HEALTH) || n.equals(VanillaGuiLayers.FOOD_LEVEL) || n.equals(VanillaGuiLayers.ARMOR_LEVEL) || n.equals(VanillaGuiLayers.AIR_LEVEL)))
            event.setCanceled(true);
    }

    @SubscribeEvent
    public static void alPintarJefe(CustomizeGuiOverlayEvent.BossEventProgress event) {
        jefes = event.getY() - 12 + event.getIncrement();
    }

    // ------------------------------------------------------------------ el cuerpo

    public static void dibujar(GuiGraphics g, DeltaTracker d) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null || mc.options.hideGui)
            return;
        float pt = d.getGameTimeDeltaPartialTick(false);
        int w = g.guiWidth(), h = g.guiHeight(), arriba = jefes;
        jefes = 0;
        voz(g, mc.font, w, arriba, pt);
        Cuerpo c = Cuerpo.alien(p);
        if (c == null || p.isSpectator() || p.getVehicle() instanceof CapsulaEntity)
            return;
        mc.gui.leftHeight = Math.max(mc.gui.leftHeight, 54);
        mc.gui.rightHeight = Math.max(mc.gui.rightHeight, 54);
        if (c.nucleo > 0) {
            roto(g, mc.font, c, w, h, pt);
            return;
        }
        if (c.calambre > 0)
            calambre(g, w, h, pt);
        masa(g, mc.font, p, c, w, h, pt);
        atencion(g, mc.font, c, w, h, pt);
        if (c.colmena != null)
            colmena(g, mc.font, p, c, w, h, pt);
        if (p.getVehicle() instanceof com.voltaje.enjambre.nido.AndanteEntity b)
            andante(g, mc.font, b, w, h);
        puesto(g, mc.font, p, c, w, h);
        if (mc.screen == null && mc.options.getCameraType().isFirstPerson())
            mira(g, p, c, w, h, pt);
        gana(g, mc.font, w, h, pt);
    }

    private static void masa(GuiGraphics g, Font f, LocalPlayer p, Cuerpo c, int w, int h, float pt) {
        int x = w / 2 - 91, y = h - 40, color = 0xFF000000 | c.color;
        float max = c.max(), hay = Mth.lerp(pt, c.veAntes, c.ve);
        boolean poca = c.masa < 20;
        // el marco de acero, como el de las máquinas
        g.fill(x - 1, y - 1, x + 183, y + 9, 0xD0101418);
        g.fill(x, y, x + 182, y + 8, dolor > 0 ? 0xFFB04038 : 0xFF77828C);
        g.fill(x + 1, y + 1, x + 182, y + 8, dolor > 0 ? 0xFF702420 : 0xFF3C444C);
        g.fill(x + 1, y + 1, x + 181, y + 7, 0xFF080C10);
        // dentro, celdas que se encienden de una en una
        int celdas = 45;
        float lleno = hay / max * celdas;
        for (int i = 0; i < celdas; i++) {
            float a = Mth.clamp(lleno - i, 0, 1);
            if (a <= 0.05f)
                break;
            float ola = 0.72f + 0.14f * Mth.sin(reloj * 0.16f + pt * 0.16f - i * 0.5f) + 0.14f * Celulas.azar(i, 3);
            int k = Celulas.mezcla(poca && reloj / 6 % 2 == 0 ? 0xFF5A4A : Celulas.entre(0x7C8894, c.color, 0.45f + 0.55f * i / celdas), ola), cx = x + 2 + i * 4;
            g.fill(cx, y + 2, cx + 3, y + 6, k);
            g.fill(cx, y + 2, cx + 3, y + 3, 0x40FFFFFF);
        }
        if (c.pulso > 0)
            g.fill(x + 1, y + 1, x + 1 + Math.round(180 * Math.min(1, hay / max)), y + 7, (int) (70 * c.pulso) << 24 | c.color);
        String t = Mth.floor(c.masa) + " / " + Mth.floor(max);
        Trazo.hexagono(g, x + 4, y - 6.5f, 4.2f, 0xFF101418);
        Trazo.hexagono(g, x + 4, y - 6.5f, 3.2f, color);
        g.drawString(f, t, x + 11, y - 10, poca ? 0xFFFF7A6A : 0xFFFFFFFF, true);
        // el núcleo: cuando se acaba la masa, lo que queda
        int golpes = Mth.ceil(p.getMaxHealth() / 2), sano = Mth.ceil(p.getHealth());
        float nx = x + 178 - (golpes - 1) * 9;
        for (int i = 0; i < golpes; i++) {
            float hx = nx + i * 9, q = Mth.clamp((sano - i * 2) / 2f, 0, 1);
            Trazo.hexagono(g, hx, y - 6.5f, 4.6f, 0xFF101418);
            Trazo.hexagono(g, hx, y - 6.5f, 3.7f, 0xFF3A424A);
            if (q > 0)
                Trazo.hexagono(g, hx, y - 6.5f, 3.7f * (q < 1 ? 0.6f : 1), sano <= 2 && reloj / 4 % 2 == 0 ? 0xFFFFFFFF : 0xFFFF5A4A);
        }
        int arm = Mth.floor(p.getAttributeValue(Attributes.ARMOR));
        if (arm > 0) {
            String a = "" + arm;
            int ax = Math.round(nx) - 12 - f.width(a);
            Trazo.icono(g, "densidad", ax - 7, y - 6, 9, 0xFFC8D4DE);
            g.drawString(f, a, ax, y - 10, 0xFFC8D4DE, true);
        }
        // la masa guardada en el segundo núcleo, en una tira fina por debajo
        float tope = c.maxReserva();
        if (tope > 0) {
            boolean vale = c.reserva >= com.voltaje.enjambre.ser.Nucleo.HACE_FALTA;
            g.fill(x - 1, y + 9, x + 183, y + 12, 0xD0101418);
            g.fill(x, y + 9, x + Math.round(182 * Mth.clamp(c.reserva / tope, 0, 1)), y + 11, vale ? 0xFFFFD25C : 0xFF8A7440);
        }
        if (c.puedeEvolucionar()) {
            float late = 0.5f + 0.5f * Mth.sin((reloj + pt) * 0.2f);
            String s = EnjambreCliente.EVOLUCION.getTranslatedKeyMessage().getString().toUpperCase();
            int sx = x + 11 + f.width(t) + 8;
            g.fill(sx, y - 11, sx + f.width(s) + 5, y - 1, 0xC0101418);
            g.renderOutline(sx, y - 11, f.width(s) + 5, 10, (int) (110 + 145 * late) << 24 | c.color);
            g.drawString(f, s, sx + 3, y - 10, 0xFFFFFFFF, false);
        }
    }

    /** El ataque del botón derecho y cuánto se come de una vez, a la derecha de la barra. */
    private static void puesto(GuiGraphics g, Font f, LocalPlayer p, Cuerpo c, int w, int h) {
        int x = w / 2 + 98, y = h - 21;
        Ataque a = Ataque.TODOS[c.ataque];
        com.voltaje.enjambre.ser.Forma forma = c.forma(p.level());
        if (c.titan) {
            // el puñetazo, y lo que aguanta de titán con la masa que queda
            float falta = Mth.clamp(c.enfriaForma / 45f, 0, 1);
            caja(g, x, y, falta <= 0 ? 0xFF000000 | c.color : 0xFF55606C);
            Trazo.icono(g, "titan", x + 10, y + 10, 16, falta <= 0 ? 0xFFFFFFFF : 0xFF7C8894);
            if (falta > 0)
                g.fill(x + 1, y + 19 - Math.round(18 * falta), x + 19, y + 19, 0x90101418);
            g.drawString(f, com.voltaje.enjambre.ser.Habilidad.TITAN.texto(), x + 24, y + 6, c.masa < com.voltaje.enjambre.ser.Titan.MINIMA + 15 && reloj / 5 % 2 == 0 ? 0xFFFF5A4A : 0xFFFFFFFF, true);
            return;
        }
        if (c.liquido) {
            caja(g, x, y, 0xFF000000 | c.color);
            Trazo.icono(g, "liquido", x + 10, y + 10, 16, 0xFFFFFFFF);
            x += 23;
        } else if (forma != null) {
            // la criatura que es, en pequeño, y lo que le falta para repetir lo suyo
            float falta = Mth.clamp((float) c.enfriaForma / forma.boton.espera, 0, 1);
            boolean si = falta <= 0 && c.masa > forma.boton.masa;
            caja(g, x, y, si ? 0xFF000000 | c.color : 0xFF55606C);
            CriaturasScreen.pintar(g, p, forma, x + 10, y + 18, 15, 15, reloj * 2, true);
            if (falta > 0)
                g.fill(x + 1, y + 19 - Math.round(18 * falta), x + 19, y + 19, 0x90101418);
            g.drawString(f, forma.boton.texto(), x + 24, y + 6, si ? 0xFFFFFFFF : 0xFF7C8894, true);
            return;
        } else if (c.sabe(a.habilidad)) {
            float falta = Mth.clamp((float) c.enfria[c.ataque] / a.espera, 0, 1);
            boolean si = falta <= 0 && c.masa >= a.masa;
            caja(g, x, y, si ? 0xFF000000 | c.color : 0xFF55606C);
            Trazo.icono(g, a.habilidad.id, x + 10, y + 10, 16, si ? 0xFFFFFFFF : 0xFF7C8894);
            if (falta > 0)
                g.fill(x + 1, y + 19 - Math.round(18 * falta), x + 19, y + 19, 0x90101418);
            x += 23;
        }
        Devorar m = Devorar.de(c);
        if (m != Devorar.UNO || c.sabe(com.voltaje.enjambre.ser.Habilidad.AREA) || c.sabe(com.voltaje.enjambre.ser.Habilidad.VETA) || c.sabe(com.voltaje.enjambre.ser.Habilidad.ARBOL)) {
            caja(g, x, y, 0xFF77828C);
            Trazo.icono(g, "modo_" + m.id, x + 10, y + 10, 16, 0xFFE8F0F4);
        }
    }

    /** Sin cuerpo: todo oscuro alrededor, y lo que falta para volver a estar entero. */
    private static void roto(GuiGraphics g, Font f, Cuerpo c, int w, int h, float pt) {
        float k = 1 - Mth.clamp((c.nucleo - pt) / com.voltaje.enjambre.ser.Nucleo.DURA, 0, 1);
        int a = (int) (150 * (1 - 0.6f * k));
        for (int i = 0; i < 6; i++) {
            int m = i * 9;
            g.renderOutline(m, m, w - 2 * m, h - 2 * m, a / (i + 2) << 24 | 0xFF3020);
        }
        float cx = w / 2f, cy = h - 62;
        for (int i = 0; i < 24; i++) {
            float an = i * Mth.TWO_PI / 24;
            boolean si = i < k * 24;
            Trazo.sector(g, cx, cy, 13, si ? 18 : 16, an + 0.03f, an + Mth.TWO_PI / 24 - 0.03f, si ? 0xFF000000 | c.color : 0xA0303840, si ? 0xFF000000 | c.color : 0xA0303840);
        }
        Trazo.hexagono(g, cx, cy, 7 + Mth.sin((reloj + pt) * 0.4f), 0xFFFFFFFF);
        Trazo.hexagono(g, cx, cy, 5.5f, 0xFF000000 | c.color);
        g.drawCenteredString(f, Component.translatable("hud.voltaje_enjambre.rehaciendo"), w / 2, h - 38, 0xFFFFFFFF);
    }

    /** Chispazos por los bordes mientras dura el calambre. */
    private static void calambre(GuiGraphics g, int w, int h, float pt) {
        float t = reloj + pt;
        for (int i = 0; i < 5; i++)
            g.renderOutline(i * 5, i * 5, w - i * 10, h - i * 10, (int) ((70 + 40 * Mth.sin(t * 1.9f)) / (i + 1)) << 24 | 0x8CD0FF);
        for (int i = 0; i < 9; i++) {
            int n = reloj / 2 * 11 + i * 37, lado = i % 4;
            float q = Celulas.azar(n, 1), x = lado == 0 ? 0 : lado == 1 ? w : q * w, y = lado == 2 ? 0 : lado == 3 ? h : q * h, dx = lado == 0 ? 1 : lado == 1 ? -1 : 0, dy = lado == 2 ? 1 : lado == 3 ? -1 : 0;
            for (int k = 1; k <= 7; k++) {
                float largo = 7 + 9 * Celulas.azar(n + k, 2), s = (Celulas.azar(n + k, 3) - 0.5f) * 26, bx = x + dx * largo + (dx == 0 ? s : 0), by = y + dy * largo + (dy == 0 ? s : 0);
                Trazo.linea(g, x, y, bx, by, 2.6f - 0.3f * k, (210 - 24 * k) << 24 | 0x9CD8FF);
                Trazo.linea(g, x, y, bx, by, 1, (230 - 24 * k) << 24 | 0xFFFFFF);
                x = bx;
                y = by;
            }
        }
    }

    /** El ojo de los cazadores: se va abriendo y llenando según la atención que se llama. */
    private static void atencion(GuiGraphics g, Font f, Cuerpo c, int w, int h, float pt) {
        float k = Mth.clamp(c.atencion / 100, 0, 1);
        if (k < 0.12f)
            return;
        float x = w / 2f - 104, y = h - 37, t = reloj + pt, a = Mth.clamp((k - 0.12f) * 8, 0.1f, 1);
        boolean ya = k >= 0.8f;
        int al = (int) (255 * a) << 24, color = Celulas.entre(0xFFE04C, 0xFF4030, (k - 0.3f) * 1.6f) & 0xFFFFFF;
        Trazo.hexagono(g, x, y, 10, (int) (200 * a) << 24 | 0x101418);
        for (int i = 0; i < 12; i++) {
            float an = i * Mth.TWO_PI / 12 + 0.05f;
            int q = i < k * 12 ? al | (ya && reloj / 5 % 2 == 0 ? 0xFFFFFF : color) : al | 0x30383F;
            Trazo.sector(g, x, y, 10, 12, an, an + Mth.TWO_PI / 12 - 0.1f, q, q);
        }
        Trazo.icono(g, "ojo", x, y, 14 + (ya ? 1.5f * Mth.sin(t * 0.5f) : 0), al | color);
    }

    /** Cómo va la base andante: su masa, su energía y lo que se puede hacer desde la proa. */
    private static void andante(GuiGraphics g, Font f, com.voltaje.enjambre.nido.AndanteEntity b, int w, int h) {
        int ancho = 112;
        for (int i = 0; i < 3; i++)
            ancho = Math.max(ancho, f.width(Component.translatable("andante.voltaje_enjambre.tecla" + i)) + 13);
        int x = w - ancho - 6, y = h / 2 - 34, luz = 0xFF000000 | b.color();
        g.fill(x, y, x + ancho, y + 72, 0xB0101418);
        g.fill(x, y, x + 2, y + 72, luz);
        g.drawString(f, Component.translatable("andante.voltaje_enjambre.titulo", b.edificios().length), x + 7, y + 4, 0xFFFFFFFF, true);
        float[] v = { Mth.clamp(b.masa() / b.cabe(), 0, 1), Mth.clamp(b.fe() / 200_000f, 0, 1) };
        for (int i = 0; i < 2; i++) {
            int yy = y + 16 + i * 10, color = i == 0 ? luz : 0xFFFFD24A;
            g.fill(x + 7, yy, x + 68, yy + 6, 0xFF1C242C);
            g.fill(x + 7, yy, x + 7 + Math.round(61 * v[i]), yy + 6, v[i] < 0.12f && reloj / 6 % 2 == 0 ? 0xFFFF4030 : color);
            g.drawString(f, i == 0 ? Trazo.corto(Mth.floor(b.masa())) : Trazo.corto(b.fe()) + " FE", x + 72, yy - 1, 0xFFC8D4DE, true);
        }
        for (int i = 0; i < 3; i++)
            g.drawString(f, Component.translatable("andante.voltaje_enjambre.tecla" + i), x + 7, y + 39 + i * 10, 0xFF9AA8B4, true);
    }

    /** Hacia dónde queda la colmena rival y a cuánto. */
    private static void colmena(GuiGraphics g, Font f, LocalPlayer p, Cuerpo c, int w, int h, float pt) {
        if (p.level().dimension() != net.minecraft.world.level.Level.OVERWORLD)
            return;
        var o = p.getPosition(pt);
        double dx = c.colmena.getX() + 0.5 - o.x, dz = c.colmena.getZ() + 0.5 - o.z, lejos = Math.sqrt(dx * dx + dz * dz);
        if (lejos < 24)
            return;
        float a = (float) Mth.atan2(-dx, dz) - p.getViewYRot(pt) * Mth.DEG_TO_RAD;
        String s = Component.translatable("hud.voltaje_enjambre.colmena", (int) (lejos / 10) * 10).getString();
        int ancho = f.width(s) + 30, x = w - ancho - 6, y = h - 26;
        g.fill(x, y, x + ancho, y + 20, 0xB0101418);
        g.fill(x, y, x + 2, y + 20, 0xFFFF3A28);
        float cx = x + 13, cy = y + 10, sa = Mth.sin(a), ca = -Mth.cos(a);
        Trazo.hexagono(g, cx, cy, 8.5f, 0xFF2A1416);
        // una flecha: el palo y las dos alas
        Trazo.linea(g, cx - sa * 5, cy - ca * 5, cx + sa * 5, cy + ca * 5, 2, 0xFFFF6A50);
        for (int i = -1; i <= 1; i += 2) {
            float b = a + Mth.PI + i * 0.7f;
            Trazo.linea(g, cx + sa * 6, cy + ca * 6, cx + sa * 6 + Mth.sin(b) * 5, cy + ca * 6 - Mth.cos(b) * 5, 2, 0xFFFF6A50);
        }
        g.drawString(f, s, x + 25, y + 6, 0xFFFFC0B4, true);
    }

    private static void caja(GuiGraphics g, int x, int y, int borde) {
        g.fill(x - 1, y - 1, x + 21, y + 21, 0xD0101418);
        g.fill(x, y, x + 20, y + 20, borde);
        g.fill(x + 1, y + 1, x + 19, y + 19, 0xF0161C24);
    }

    /** El aro que se llena alrededor de la mira mientras absorbe. */
    private static void mira(GuiGraphics g, LocalPlayer p, Cuerpo c, int w, int h, float pt) {
        float x = w / 2f, y = h / 2f, t = reloj + pt;
        if (c.brazo <= 0 && c.brazoAntes <= 0)
            return;
        int a = (int) (255 * Mth.lerp(pt, c.brazoAntes, c.brazo));
        if (c.enchufado || c.comiendo) {
            for (int i = 0; i < 3; i++) {
                float an = t * (c.enchufado ? -0.22f : 0.16f) + i * Mth.TWO_PI / 3;
                Trazo.sector(g, x, y, 10, 12.5f, an, an + 1.2f, a << 24 | c.color, a / 3 << 24 | c.color);
            }
            return;
        }
        if (c.blanco == null && c.copiado < 0)
            return;
        float k = Mth.clamp((c.avance + pt) / c.total, 0, 1);
        int n = 18;
        for (int i = 0; i < n; i++) {
            float an = i * Mth.TWO_PI / n + 0.05f, q = Mth.clamp(k * n - i, 0, 1);
            Trazo.sector(g, x, y, 10, 12.5f, an, an + Mth.TWO_PI / n - 0.1f, a * 2 / 5 << 24 | 0x101418, a * 2 / 5 << 24 | 0x101418);
            if (q > 0)
                Trazo.sector(g, x, y, 10 - 0.8f * q, 12.5f, an, an + Mth.TWO_PI / n - 0.1f, a << 24 | c.color, a << 24 | c.color);
        }
        if (c.copiado >= 0) {
            Trazo.icono(g, "copia", x + 21, y, 12, a << 24 | 0xE8F0F4);
            return;
        }
        Devorar m = Absorber.modo(p, c);
        if (m != Devorar.UNO)
            Trazo.icono(g, "modo_" + m.id, x + 21, y, 12, a << 24 | 0xE8F0F4);
    }

    private static void gana(GuiGraphics g, Font f, int w, int h, float pt) {
        int fila = 0;
        for (Gana x : GANA) {
            float t = reloj - x.desde + pt, k = t / 28;
            int a = (int) (255 * Mth.clamp((1 - k) * 2.5f, 0.05f, 1)) << 24;
            float y = h / 2f + 16 + fila++ * 10 - 6 * k, px = w / 2f + 18;
            if (x.materia < 0) {
                String s = "+" + (x.cuanto < 10 ? String.format("%.1f", x.cuanto).replace('.', ',') : "" + Math.round(x.cuanto));
                Trazo.hexagono(g, px + 4, y + 4, 3.4f, a | 0xFFFFFF);
                g.drawString(f, s, Math.round(px + 11), Math.round(y), a | 0xFFFFFF, true);
            } else {
                Materia m = Materia.TODAS[x.materia];
                Trazo.hexagono(g, px + 4, y + 4, 3.4f, a | m.color);
                g.drawString(f, Component.literal("+" + Math.round(x.cuanto) + " ").append(m.texto()), Math.round(px + 11), Math.round(y), a | Celulas.entre(m.color, 0xFFFFFF, 0.35f) & 0xFFFFFF, true);
            }
        }
    }

    // ------------------------------------------------------------------ la voz

    /** Lo que dice el enjambre, letra a letra. */
    private static void voz(GuiGraphics g, Font f, int w, int arriba, float pt) {
        Frase x = VOZ.peekFirst();
        if (x == null)
            return;
        Cuerpo c = Cuerpo.si(Minecraft.getInstance().player);
        int luz = c == null ? Cuerpo.COLORES[0] : c.color;
        float t = vozEdad + pt;
        int letras = Math.min(x.que.length(), (int) (t * 1.7f));
        float a = Math.min(Mth.clamp(t / 5, 0, 1), Mth.clamp((x.dura - t) / 10, 0, 1));
        if (a < 0.05f)
            return;
        List<FormattedCharSequence> todo = f.split(Component.literal(x.que), Math.min(270, w - 60)), va = f.split(Component.literal(x.que.substring(0, letras)), Math.min(270, w - 60));
        int ancho = 0;
        for (FormattedCharSequence s : todo)
            ancho = Math.max(ancho, f.width(s));
        int px = (w - ancho) / 2, y = Math.max(18, arriba + 10), alto = todo.size() * 10 + 6, al = (int) (255 * a) << 24;
        g.fill(px - 8, y - 4, px + ancho + 8, y - 4 + alto, (int) (165 * a) << 24 | 0x0C1218);
        g.fill(px - 8, y - 4, px - 6, y - 4 + alto, al | luz);
        g.fill(px + ancho + 6, y - 4, px + ancho + 8, y - 4 + alto, al | luz);
        // las piezas que se mueven mientras habla
        for (int i = 0; i < 7; i++) {
            float an = (reloj + pt) * 0.06f + i * 0.9f, r = letras < x.que.length() ? 4.5f + 1.6f * Mth.sin((reloj + pt) * 0.7f + i * 2) : 4;
            Trazo.hexagono(g, px - 19 + Mth.cos(an) * r, y - 4 + alto / 2f + Mth.sin(an) * r, 1.7f, al | Celulas.entre(luz, 0xFFFFFF, i % 3 * 0.25f) & 0xFFFFFF);
        }
        for (int i = 0; i < va.size(); i++)
            g.drawString(f, va.get(i), px, y + i * 10, al | Celulas.entre(luz, 0xFFFFFF, 0.72f) & 0xFFFFFF, true);
    }

    // ------------------------------------------------------------------ dentro de la cápsula

    /** La ventanilla de la cápsula mientras cae: el fuego de fuera, la altura, el calor y la alarma. */
    public static void escotilla(GuiGraphics g, DeltaTracker d) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null || !(p.getVehicle() instanceof CapsulaEntity e) || !mc.options.getCameraType().isFirstPerson())
            return;
        float pt = d.getGameTimeDeltaPartialTick(false), t = e.edad + pt, k = Mth.clamp(t / CapsulaEntity.CAE, 0, 1), arde = Mth.clamp((t - 12) / 40, 0, 1), tiembla = k * k * 3.2f;
        int w = g.guiWidth(), h = g.guiHeight();
        Font f = mc.font;
        g.pose().pushPose();
        g.pose().translate(Mth.sin(t * 2.9f) * tiembla, Mth.cos(t * 3.7f) * tiembla, 0);
        float cx = w / 2f, cy = h * 0.46f, r = h * 0.37f, fuera = (float) Math.hypot(w, h);
        // el fuego que lame el cristal
        for (int i = 0; i < 40; i++) {
            float an = i * Mth.TWO_PI / 40, s = 0.5f + 0.5f * Mth.sin(t * (0.6f + 0.5f * Celulas.azar(i, 1)) + i * 2.3f), da = r * (0.22f + 0.5f * s * (0.4f + 0.6f * Celulas.azar(i, 2)));
            Trazo.sector(g, cx, cy, r - da, r, an, an + 0.17f, 0x00FF7020, (int) (190 * arde) << 24 | 0xFF8A30);
        }
        // la chapa alrededor de la ventanilla
        int caja = Celulas.entre(0x232A32, 0x7A3A20, arde * 0.35f) & 0xFFFFFF;
        Trazo.sector(g, cx, cy, r, fuera, 0, Mth.TWO_PI, 0xFF000000 | caja, 0xFF12161A);
        Trazo.sector(g, cx, cy, r, r + 3, 0, Mth.TWO_PI, 0xFF0A0E12, 0xFF0A0E12);
        Trazo.sector(g, cx, cy, r + 3, r + 15, 0, Mth.TWO_PI, 0xFF9AA4AC, 0xFF6A747E);
        Trazo.sector(g, cx, cy, r + 15, r + 18, 0, Mth.TWO_PI, 0xFF3A424A, 0xFF1A2026);
        for (int i = 0; i < 16; i++) {
            float an = i * Mth.TWO_PI / 16 + 0.2f, bx = cx + Mth.sin(an) * (r + 9), by = cy - Mth.cos(an) * (r + 9);
            Trazo.hexagono(g, bx, by, 3.4f, 0xFF3A424A);
            Trazo.hexagono(g, bx, by, 2.2f, 0xFFC4CCD2);
        }
        // las nanites que esperan, pegadas al cristal
        for (int i = 0; i < 70; i++) {
            float an = Celulas.azar(i, 5) * Mth.TWO_PI + Mth.sin(t * 0.03f + i) * 0.1f, q = r - 2 - 13 * Celulas.azar(i, 6) * (0.6f + 0.4f * Mth.sin(t * 0.1f + i * 1.7f));
            boolean brilla = i % 5 == 0;
            Trazo.hexagono(g, cx + Mth.sin(an) * q, cy - Mth.cos(an) * q, 1.6f + 1.6f * Celulas.azar(i, 7), brilla ? 0xE03CE8FF : 0xFF5A646E);
        }
        boolean alarma = k > 0.45f && (int) (t / 6) % 2 == 0;
        if (alarma)
            g.fill(-20, -20, w + 20, h + 20, 0x30FF2010);
        // los números
        int py = h - 34, alto = Math.round((float) (CapsulaEntity.ALTO * (1 - Math.pow(k, 1.7))));
        g.fill(w / 2 - 130, py - 6, w / 2 + 130, py + 24, 0xFF9AA4AC);
        g.fill(w / 2 - 129, py - 5, w / 2 + 130, py + 24, 0xFF3A424A);
        g.fill(w / 2 - 128, py - 4, w / 2 + 128, py + 22, 0xFF0A1218);
        dato(g, f, "ALTURA", alto + " m", w / 2 - 120, py, 0xFF7CF0FF);
        dato(g, f, "CALOR", Math.round(40 + 1560 * arde) + " °C", w / 2 - 56, py, arde > 0.6f ? 0xFFFF8A4A : 0xFF7CF0FF);
        dato(g, f, "CASCO", Math.round(100 - 88 * k) + " %", w / 2 + 12, py, k > 0.6f ? 0xFFFF5A4A : 0xFF7CF0FF);
        String s = k < 0.25f ? "ENTRADA" : k < 0.6f ? "SIN FRENOS" : "¡IMPACTO!";
        g.drawString(f, s, w / 2 + 120 - f.width(s), py + 5, alarma ? 0xFFFF5A4A : 0xFFFFC04A, false);
        g.pose().popPose();
        // y al llegar, todo blanco
        if (k > 0.94f)
            g.fill(0, 0, w, h, (int) (255 * (k - 0.94f) / 0.06f) << 24 | 0xFFF0E0);
    }

    private static void dato(GuiGraphics g, Font f, String nombre, String valor, int x, int y, int color) {
        g.drawString(f, nombre, x, y, 0xFF7C8894, false);
        g.drawString(f, valor, x, y + 10, color, false);
    }
}
