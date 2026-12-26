package com.voltaje.client;

import java.util.ArrayList;
import java.util.List;

import com.voltaje.campana.CampanaPayload;
import com.voltaje.campana.Capitulo;
import com.voltaje.campana.Mision;
import com.voltaje.campana.Progreso;
import com.voltaje.campana.Tarea;

import net.createmod.catnip.gui.ScreenOpener;
import net.createmod.ponder.foundation.PonderIndex;
import net.createmod.ponder.foundation.ui.PonderUI;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

/**
 * El libro de misiones: a la izquierda los capítulos, en medio el mapa de misiones (unidas por pistas de circuito por las que
 * corre la corriente) y a la derecha lo que pide y lo que da la elegida.
 */
public class CampanaScreen extends Screen {

    private static final int CIAN = 0xFF4FD8E8, ORO = 0xFFFFD25A, NARANJA = 0xFFF2A33C, GRIS = 0xFF9AA4AE, VERDE = 0xFF6FD85A, OSCURO = 0xFF0B0F14;
    /** Píxeles que hay entre dos misiones a una casilla de distancia. */
    private static final int PASO_X = 46, PASO_Y = 38, CAPITULOS = 112;

    /** Se recuerda lo último que se miraba. */
    private static int capitulo = 0;
    private static String elegida = "";
    private static float zoom = 1;

    private float mapaX, mapaY;
    private boolean arrastra = false, centrado = false;
    private int x, y, w, h, mx, my, mw, mh, dx, dw;
    private final List<Zona> zonas = new ArrayList<>();
    private List<Component> letrero = null;
    private ItemStack letreroObjeto = ItemStack.EMPTY;
    private int bajada = 0, sobra = 0;

    /** Un sitio donde se puede pulsar. Se apuntan al dibujar. */
    private record Zona(int x, int y, int w, int h, Runnable hacer) {
        boolean dentro(double a, double b) {
            return a >= x && b >= y && a < x + w && b < y + h;
        }
    }

    public CampanaScreen() {
        super(Component.literal("Campaña"));
    }

    private static Progreso yo() {
        return CampanaCliente.progreso;
    }

    private Capitulo actual() {
        List<Capitulo> l = CampanaCliente.capitulos;
        return l.isEmpty() ? null : l.get(Mth.clamp(capitulo, 0, l.size() - 1));
    }

    @Override
    protected void init() {
        w = Math.min(width - 12, 560);
        h = Math.min(height - 12, 330);
        x = (width - w) / 2;
        y = (height - h) / 2;
        dw = Mth.clamp(w * 33 / 100, 130, 186);
        dx = x + w - dw - 4;
        mx = x + CAPITULOS + 4;
        my = y + 24;
        mw = dx - mx - 4;
        mh = h - 28;
        if (!centrado) {
            centrado = true;
            centrar();
        }
    }

    /** Pone en medio la misión elegida, o si no la primera que se puede hacer. */
    private void centrar() {
        Capitulo c = actual();
        if (c == null)
            return;
        Mision m = null;
        for (Mision n : c.misiones())
            if (n.id().equals(elegida))
                m = n;
        if (m == null)
            for (Mision n : c.misiones())
                if (!yo().hecha(n) && CampanaCliente.abierta(n)) {
                    m = n;
                    break;
                }
        if (m == null)
            m = c.misiones().get(0);
        mapaX = mw / 2f - m.x() * PASO_X * zoom;
        mapaY = mh / 2f - m.y() * PASO_Y * zoom;
        limitar();
    }

    /** Que no se pueda perder el mapa de vista. */
    private void limitar() {
        Capitulo c = actual();
        if (c == null)
            return;
        float ax = 1e9f, bx = -1e9f, ay = 1e9f, by = -1e9f;
        for (Mision m : c.misiones()) {
            ax = Math.min(ax, m.x() * PASO_X * zoom);
            bx = Math.max(bx, m.x() * PASO_X * zoom);
            ay = Math.min(ay, m.y() * PASO_Y * zoom);
            by = Math.max(by, m.y() * PASO_Y * zoom);
        }
        mapaX = limite(mapaX, ax, bx, mw);
        mapaY = limite(mapaY, ay, by, mh);
    }

    /** Si cabe entero, en medio; si no, que siempre quede algo a la vista. */
    private static float limite(float v, float a, float b, int hueco) {
        if (b - a <= hueco - 44)
            return hueco / 2f - (a + b) / 2;
        return Mth.clamp(v, hueco - 26 - b, 26 - a);
    }

    // ------------------------------------------------------------------ dibujar

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float pt) {
        renderTransparentBackground(g);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float pt) {
        super.render(g, mouseX, mouseY, pt);
        zonas.clear();
        letrero = null;
        letreroObjeto = ItemStack.EMPTY;
        CampanaCliente.marco(g, x - 2, y - 2, w + 4, h + 4, 0xFF1A2029);
        Capitulo c = actual();
        if (c == null) {
            g.drawCenteredString(font, "Todavía no hay misiones", width / 2, height / 2, GRIS);
            return;
        }
        cabecera(g, mouseX, mouseY);
        lista(g, mouseX, mouseY);
        mapa(g, c, mouseX, mouseY);
        detalle(g, c, mouseX, mouseY);
        if (!letreroObjeto.isEmpty())
            g.renderTooltip(font, letreroObjeto, mouseX, mouseY);
        else if (letrero != null)
            g.renderComponentTooltip(font, letrero, mouseX, mouseY);
    }

    private void cabecera(GuiGraphics g, int mouseX, int mouseY) {
        int hechas = 0, total = 0, premios = 0;
        for (Capitulo c : CampanaCliente.capitulos)
            for (Mision m : c.misiones()) {
                total++;
                if (yo().hecha(m)) {
                    hechas++;
                    if (!yo().cobrada(m))
                        premios++;
                }
            }
        g.fill(x + 2, y + 2, x + w - 2, y + 20, 0xFF252D38);
        g.fill(x + 2, y + 19, x + w - 2, y + 20, NARANJA);
        rayo(g, x + 8, y + 5, ORO);
        g.drawString(font, "CAMPAÑA", x + 20, y + 7, 0xFFFFFFFF, false);
        int bx = x + 76, bw = Math.max(40, w - 76 - 118);
        barra(g, bx, y + 8, bw, 6, total == 0 ? 0 : hechas / (float) total, CIAN);
        String s = hechas + "/" + total;
        // con su fondo, que encima de la barra llena no se leía
        int sx = bx + bw / 2 - font.width(s) / 2;
        g.fill(sx - 5, y + 5, sx + font.width(s) + 4, y + 17, 0xFF252D38);
        g.drawString(font, s, sx, y + 7, 0xFFFFFFFF, false);
        if (premios > 0)
            boton(g, x + w - 108, y + 4, 104, 13, "Recoger todo (" + premios + ")", ORO, mouseX, mouseY, () -> {
                CampanaCliente.pulsar(CampanaPayload.Que.COBRAR_TODO, "", 0);
                sonido(1.2f);
            });
    }

    /** El rayo del título. */
    private static void rayo(GuiGraphics g, int x, int y, int color) {
        int[][] f = { { 4, 0, 7, 1 }, { 3, 1, 6, 3 }, { 2, 3, 5, 5 }, { 1, 5, 7, 6 }, { 3, 6, 6, 8 }, { 2, 8, 5, 10 }, { 2, 10, 3, 11 } };
        for (int[] r : f)
            g.fill(x + r[0], y + r[1], x + r[2], y + r[3], color);
    }

    private void lista(GuiGraphics g, int mouseX, int mouseY) {
        int lx = x + 3, ly = y + 24, n = CampanaCliente.capitulos.size();
        g.fill(lx, ly, lx + CAPITULOS - 3, y + h - 4, OSCURO);
        int alto = Mth.clamp((h - 30) / Math.max(1, n), 22, 32);
        for (int i = 0; i < n; i++) {
            Capitulo c = CampanaCliente.capitulos.get(i);
            int cy = ly + 2 + i * alto;
            if (cy + alto > y + h - 2)
                break;
            boolean este = c == actual(), encima = mouseX >= lx && mouseX < lx + CAPITULOS - 3 && mouseY >= cy && mouseY < cy + alto - 2;
            g.fill(lx + 2, cy, lx + CAPITULOS - 5, cy + alto - 2, este ? 0xFF243442 : encima ? 0xFF1C2630 : 0xFF141A22);
            g.fill(lx + 2, cy, lx + 4, cy + alto - 2, este ? c.color() : oscurecer(c.color(), 0.45f));
            int hechas = 0, premios = 0;
            for (Mision m : c.misiones())
                if (yo().hecha(m)) {
                    hechas++;
                    if (!yo().cobrada(m))
                        premios++;
                }
            g.renderItem(c.icono(), lx + 7, cy + (alto - 18) / 2);
            g.drawString(font, CampanaCliente.corta(font, c.titulo(), CAPITULOS - 34), lx + 26, cy + alto / 2 - 9, este ? 0xFFFFFFFF : 0xFFC4CCD4, false);
            barra(g, lx + 26, cy + alto / 2 + 2, CAPITULOS - 36, 4, hechas / (float) c.misiones().size(), hechas == c.misiones().size() ? VERDE : c.color());
            if (premios > 0) {
                float late = 0.6f + 0.4f * Mth.sin(Util.getMillis() / 200f);
                g.fill(lx + CAPITULOS - 13, cy + 2, lx + CAPITULOS - 7, cy + 8, oscurecer(ORO, late));
            }
            int cual = i;
            zonas.add(new Zona(lx, cy, CAPITULOS - 3, alto - 2, () -> {
                if (capitulo != cual) {
                    capitulo = cual;
                    elegida = "";
                    bajada = 0;
                    centrar();
                    sonido(1);
                }
            }));
        }
    }

    private void mapa(GuiGraphics g, Capitulo c, int mouseX, int mouseY) {
        g.fill(mx - 1, my - 1, mx + mw + 1, my + mh + 1, 0xFF07090D);
        g.enableScissor(mx, my, mx + mw, my + mh);
        // papel de plano: cuadrícula fina que se mueve con el mapa
        g.fill(mx, my, mx + mw, my + mh, 0xFF0D1722);
        int lado = Math.max(6, Math.round(12 * zoom));
        for (int i = Math.floorMod(Math.round(mapaX), lado); i < mw; i += lado)
            g.fill(mx + i, my, mx + i + 1, my + mh, 0xFF122031);
        for (int i = Math.floorMod(Math.round(mapaY), lado); i < mh; i += lado)
            g.fill(mx, my + i, mx + mw, my + i + 1, 0xFF122031);
        g.fillGradient(mx, my, mx + mw, my + 30, 0x500B0F14, 0x000B0F14);

        g.pose().pushPose();
        g.pose().translate(mx + mapaX, my + mapaY, 0);
        g.pose().scale(zoom, zoom, 1);
        for (Mision m : c.misiones())
            for (String r : m.requiere())
                for (Mision a : c.misiones())
                    if (a.id().equals(r))
                        pista(g, a, m, c.color());
        boolean dentro = mouseX >= mx && mouseX < mx + mw && mouseY >= my && mouseY < my + mh;
        double rx = (mouseX - mx - mapaX) / zoom, ry = (mouseY - my - mapaY) / zoom;
        for (Mision m : c.misiones()) {
            int cx = Math.round(m.x() * PASO_X), cy = Math.round(m.y() * PASO_Y), r = m.grande() ? 16 : 12;
            boolean encima = dentro && Math.abs(rx - cx) <= r && Math.abs(ry - cy) <= r;
            nodo(g, m, cx, cy, r, encima, c.color());
            int sx = Math.round(mx + mapaX + (cx - r) * zoom), sy = Math.round(my + mapaY + (cy - r) * zoom), l = Math.round(2 * r * zoom);
            if (sx + l > mx && sy + l > my && sx < mx + mw && sy < my + mh)
                zonas.add(new Zona(Math.max(mx, sx), Math.max(my, sy), Math.min(sx + l, mx + mw) - Math.max(mx, sx), Math.min(sy + l, my + mh) - Math.max(my, sy), () -> {
                    if (!elegida.equals(m.id())) {
                        elegida = m.id();
                        bajada = 0;
                        sonido(1.1f);
                    }
                }));
            if (encima) {
                List<Component> t = new ArrayList<>();
                t.add(Component.literal(m.titulo()).withColor(0xFFFFFF));
                if (yo().hecha(m))
                    t.add(Component.literal(yo().cobrada(m) ? "Hecha" : "¡Hecha! Recoge el premio").withColor(yo().cobrada(m) ? 0x6FD85A : 0xFFD25A));
                else if (!CampanaCliente.abierta(m))
                    for (String q : m.requiere()) {
                        Mision a = CampanaCliente.mision(q);
                        if (a != null && !yo().hecha(a))
                            t.add(Component.literal("Antes: " + a.titulo()).withColor(0xE0705A));
                    }
                letrero = t;
            }
        }
        g.pose().popPose();
        g.disableScissor();
        // brillo de cristal en el borde
        g.fill(mx - 1, my - 1, mx + mw + 1, my, 0xFF2A3A4A);
    }

    /** La pista de circuito que une dos misiones, con la corriente corriendo si la primera ya está hecha. */
    private void pista(GuiGraphics g, Mision a, Mision b, int color) {
        int ax = Math.round(a.x() * PASO_X), ay = Math.round(a.y() * PASO_Y), bx = Math.round(b.x() * PASO_X), by = Math.round(b.y() * PASO_Y);
        boolean viva = yo().hecha(a), entera = viva && yo().hecha(b);
        int base = entera ? oscurecer(VERDE, 0.75f) : viva ? oscurecer(color, 0.8f) : 0xFF33404E;
        // de lado hasta la mitad, arriba o abajo, y de lado otra vez; en vertical si están una encima de otra
        int[][] tramos = ax == bx ? new int[][] { { ax, ay, bx, by } } : ay == by ? new int[][] { { ax, ay, bx, by } }
                : new int[][] { { ax, ay, (ax + bx) / 2, ay }, { (ax + bx) / 2, ay, (ax + bx) / 2, by }, { (ax + bx) / 2, by, bx, by } };
        int largo = 0;
        for (int[] t : tramos) {
            int x0 = Math.min(t[0], t[2]), x1 = Math.max(t[0], t[2]), y0 = Math.min(t[1], t[3]), y1 = Math.max(t[1], t[3]);
            g.fill(x0 - 2, y0 - 2, x1 + 2, y1 + 2, 0xFF07090D);
            largo += x1 - x0 + y1 - y0;
        }
        for (int[] t : tramos)
            g.fill(Math.min(t[0], t[2]) - 1, Math.min(t[1], t[3]) - 1, Math.max(t[0], t[2]) + 1, Math.max(t[1], t[3]) + 1, base);
        if (!viva)
            return;
        // las chispas
        int luz = entera ? 0xFFC8FFB8 : 0xFFFFFFFF;
        for (int k = 0; k < largo; k += 40) {
            int d = (int) ((Util.getMillis() / 28 + k) % Math.max(1, largo));
            for (int[] t : tramos) {
                int l = Math.abs(t[2] - t[0]) + Math.abs(t[3] - t[1]);
                if (d < l) {
                    int px = t[0] + Integer.signum(t[2] - t[0]) * d, py = t[1] + Integer.signum(t[3] - t[1]) * d;
                    boolean lado = t[1] == t[3];
                    g.fill(px - (lado ? 3 : 1), py - (lado ? 1 : 3), px + (lado ? 3 : 1), py + (lado ? 1 : 3), luz);
                    break;
                }
                d -= l;
            }
        }
    }

    private void nodo(GuiGraphics g, Mision m, int cx, int cy, int r, boolean encima, int color) {
        boolean hecha = yo().hecha(m), cobrada = yo().cobrada(m), abierta = CampanaCliente.abierta(m), esta = m.id().equals(elegida);
        float late = 0.5f + 0.5f * Mth.sin(Util.getMillis() / 260f);
        int borde = cobrada ? VERDE : hecha ? ORO : abierta ? color : 0xFF46525E;
        // halo de las que piden atención
        if (hecha && !cobrada || abierta && !hecha)
            for (int i = 1; i <= 3; i++)
                octogono(g, cx, cy, r + i + 1, conAlfa(borde, (int) ((hecha ? 90 : 45) * late / i)));
        if (esta)
            octogono(g, cx, cy, r + 2, 0xFFFFFFFF);
        octogono(g, cx, cy, r + 1, 0xFF07090D);
        octogono(g, cx, cy, r, borde);
        octogono(g, cx, cy, r - 2, 0xFF07090D);
        octogono(g, cx, cy, r - 3, encima ? 0xFF33424F : hecha ? 0xFF1E3226 : abierta ? 0xFF202C38 : 0xFF151B22);
        g.fill(cx - r + 5, cy - r + 4, cx + r - 5, cy - r + 5, 0x30FFFFFF);
        // tornillos
        for (int[] s : new int[][] { { -1, -1 }, { 1, -1 }, { -1, 1 }, { 1, 1 } })
            g.fill(cx + s[0] * (r - 5) - 1, cy + s[1] * (r - 5) - 1, cx + s[0] * (r - 5), cy + s[1] * (r - 5), 0x60FFFFFF);
        g.pose().pushPose();
        float k = m.grande() ? 1.3f : 1;
        g.pose().translate(cx, cy, 0);
        g.pose().scale(k, k, 1);
        g.renderItem(m.icono(), -8, -8);
        g.pose().popPose();
        g.pose().pushPose();
        g.pose().translate(0, 0, 180);
        if (!abierta && !hecha) {
            octogono(g, cx, cy, r - 3, 0xA0101418);
            candado(g, cx, cy);
        } else if (cobrada)
            visto(g, cx + r - 8, cy + r - 8, VERDE);
        else if (hecha) {
            g.fill(cx + r - 7, cy - r + 1, cx + r - 1, cy - r + 9, 0xFF07090D);
            g.fill(cx + r - 5, cy - r + 2, cx + r - 3, cy - r + 6, ORO);
            g.fill(cx + r - 5, cy - r + 7, cx + r - 3, cy - r + 8, ORO);
        }
        g.pose().popPose();
    }

    private static void octogono(GuiGraphics g, int cx, int cy, int r, int color) {
        int c = Math.max(2, r / 3);
        for (int i = 0; i < c; i++) {
            g.fill(cx - r + c - i, cy - r + i, cx + r - c + i, cy - r + i + 1, color);
            g.fill(cx - r + c - i, cy + r - i - 1, cx + r - c + i, cy + r - i, color);
        }
        g.fill(cx - r, cy - r + c, cx + r, cy + r - c, color);
    }

    private static void candado(GuiGraphics g, int cx, int cy) {
        g.fill(cx - 3, cy - 5, cx + 3, cy - 4, 0xFFB8C2CC);
        g.fill(cx - 4, cy - 4, cx - 2, cy, 0xFFB8C2CC);
        g.fill(cx + 2, cy - 4, cx + 4, cy, 0xFFB8C2CC);
        g.fill(cx - 5, cy - 1, cx + 5, cy + 5, 0xFF8C98A6);
        g.fill(cx - 5, cy + 4, cx + 5, cy + 5, 0xFF5A6470);
        g.fill(cx - 1, cy + 1, cx + 1, cy + 3, 0xFF14181E);
    }

    private static void visto(GuiGraphics g, int x, int y, int color) {
        g.fill(x - 1, y - 1, x + 8, y + 7, 0xFF07090D);
        int[][] p = { { 0, 3 }, { 1, 4 }, { 2, 5 }, { 3, 4 }, { 4, 3 }, { 5, 2 }, { 6, 1 } };
        for (int[] q : p)
            g.fill(x + q[0], y + q[1] - 1, x + q[0] + 1, y + q[1] + 1, color);
    }

    // ------------------------------------------------------------------ la misión elegida

    private void detalle(GuiGraphics g, Capitulo c, int mouseX, int mouseY) {
        int arriba = y + 24, abajo = y + h - 4;
        g.fill(dx, arriba, dx + dw, abajo, OSCURO);
        g.fill(dx, arriba, dx + dw, arriba + 1, c.color());
        Mision m = null;
        for (Mision n : c.misiones())
            if (n.id().equals(elegida))
                m = n;
        int a = dx + 6, ancho = dw - 12, yy = arriba + 6;
        if (m == null) {
            g.renderItem(c.icono(), a, yy);
            g.drawString(font, CampanaCliente.corta(font, c.titulo(), ancho - 20), a + 20, yy + 4, c.color(), false);
            yy += 22;
            for (FormattedCharSequence l : font.split(FormattedText.of(c.texto()), ancho)) {
                g.drawString(font, l, a, yy, 0xFFC4CCD4, false);
                yy += 10;
            }
            yy += 6;
            g.drawString(font, "Pulsa una misión del mapa.", a, yy, GRIS, false);
            return;
        }
        boolean hecha = yo().hecha(m), cobrada = yo().cobrada(m), abierta = CampanaCliente.abierta(m);
        // los botones van siempre abajo; lo demás se puede bajar con la rueda si no cabe
        int pie = abajo - 18;
        boolean ponder = abierta && !m.icono().isEmpty() && PonderIndex.getSceneAccess().doScenesExistForId(BuiltInRegistries.ITEM.getKey(m.icono().getItem()));
        if (ponder)
            pie -= 15;
        g.enableScissor(dx, arriba + 1, dx + dw, pie - 2);
        yy -= bajada;
        int inicio = yy;
        g.fill(a, yy, a + 20, yy + 20, 0xFF1A222C);
        g.renderItem(m.icono(), a + 2, yy + 2);
        List<FormattedCharSequence> titulo = font.split(FormattedText.of(m.titulo()), ancho - 24);
        int ty = yy + (titulo.size() > 1 ? 1 : 6);
        for (FormattedCharSequence l : titulo) {
            g.drawString(font, l, a + 24, ty, hecha ? VERDE : c.color(), false);
            ty += 10;
        }
        yy = Math.max(yy + 24, ty + 3);
        for (FormattedCharSequence l : font.split(FormattedText.of(m.texto()), ancho)) {
            g.drawString(font, l, a, yy, 0xFFC4CCD4, false);
            yy += 10;
        }
        yy += 4;
        for (int i = 0; i < m.tareas().size(); i++)
            yy = tarea(g, m, i, a, yy, ancho, abierta && !hecha, mouseX, mouseY, pie - 2);
        if (!m.premios().isEmpty() || m.xp() > 0) {
            yy += 2;
            g.fill(a, yy, a + ancho, yy + 1, 0xFF2A333E);
            yy += 4;
            g.drawString(font, "Premio", a, yy + 4, ORO, false);
            int px = a + 42;
            for (ItemStack s : m.premios()) {
                if (px + 18 > a + ancho) {
                    px = a + 42;
                    yy += 18;
                }
                g.fill(px, yy, px + 17, yy + 17, 0xFF1A222C);
                g.renderItem(s, px, yy);
                g.renderItemDecorations(font, s, px, yy);
                if (encima(mouseX, mouseY, px, yy, 17, 17, pie - 2))
                    letreroObjeto = s;
                px += 19;
            }
            if (m.xp() > 0) {
                String t = "+" + m.xp() + " exp.";
                if (px + font.width(t) > a + ancho) {
                    px = a + 42;
                    yy += 18;
                }
                g.drawString(font, t, px + 2, yy + 4, 0xFF9FE84F, false);
            }
            yy += 20;
        }
        g.disableScissor();
        sobra = Math.max(0, yy - inicio + 6 - (pie - 2 - arriba - 1));
        bajada = Math.min(bajada, sobra);
        if (sobra > 0) {
            int hueco = pie - 4 - arriba, alto = Math.max(10, hueco * hueco / (hueco + sobra));
            int py = arriba + 2 + (hueco - alto) * bajada / sobra;
            g.fill(dx + dw - 3, py, dx + dw - 1, py + alto, 0xFF46525E);
        }
        String id = m.id();
        ItemStack icono = m.icono();
        if (ponder)
            boton(g, a, pie, ancho, 13, "Ver cómo funciona", CIAN, mouseX, mouseY, () -> ScreenOpener.transitionTo(PonderUI.of(icono)));
        int by = abajo - 16;
        if (cobrada) {
            visto(g, a + 1, by + 4, VERDE);
            g.drawString(font, "Hecha y cobrada", a + 13, by + 3, VERDE, false);
        } else if (hecha)
            boton(g, a, by, ancho, 13, "Recoger el premio", ORO, mouseX, mouseY, () -> {
                CampanaCliente.pulsar(CampanaPayload.Que.COBRAR, id, 0);
                sonido(1.3f);
            });
        else if (abierta)
            boton(g, a, by, ancho, 13, yo().fijada().equals(id) ? "Dejar de seguir" : "Seguir en pantalla", GRIS, mouseX, mouseY,
                    () -> CampanaCliente.pulsar(CampanaPayload.Que.FIJAR, id, 0));
        else {
            candado(g, a + 6, by + 6);
            g.drawString(font, CampanaCliente.corta(font, "Haz antes las anteriores", ancho - 16), a + 16, by + 3, GRIS, false);
        }
    }

    private int tarea(GuiGraphics g, Mision m, int i, int a, int yy, int ancho, boolean activa, int mouseX, int mouseY, int tope) {
        Tarea t = m.tareas().get(i);
        int lleva = yo().lleva(m, i);
        boolean ya = lleva >= t.cantidad();
        ItemStack s = new ItemStack(t.item());
        boolean conObjeto = !s.isEmpty();
        int tx = a + (conObjeto ? 20 : 12), tw = ancho - (tx - a) - 2;
        List<FormattedCharSequence> l = font.split(FormattedText.of(t.nombre()), tw);
        boolean pulsable = !ya && activa && (t.tipo() == Tarea.Tipo.ENTREGAR || t.tipo() == Tarea.Tipo.LEER);
        int alto = Math.max(conObjeto ? 18 : 12, l.size() * 10 + (t.cantidad() > 1 ? 8 : 0) + (pulsable ? 16 : 0) + 3);
        g.fill(a, yy, a + ancho, yy + alto, ya ? 0xFF14241B : 0xFF151D26);
        g.fill(a, yy, a + 1, yy + alto, ya ? VERDE : 0xFF46525E);
        if (conObjeto) {
            g.renderItem(s, a + 2, yy + 1);
            if (encima(mouseX, mouseY, a + 2, yy + 1, 16, 16, tope)) {
                letreroObjeto = s;
                if (CampanaCliente.receta != null) {
                    g.fill(a + 2, yy + 1, a + 18, yy + 17, 0x40FFFFFF);
                    zonas.add(new Zona(a + 2, yy + 1, 16, 16, () -> CampanaCliente.receta.accept(s)));
                }
            }
        } else if (ya)
            visto(g, a + 3, yy + 3, VERDE);
        else
            g.fill(a + 4, yy + 4, a + 8, yy + 8, 0xFF46525E);
        int ly = yy + (conObjeto && alto == 18 ? 5 : 2);
        for (FormattedCharSequence f : l) {
            g.drawString(font, f, tx, ly, ya ? 0xFF8FC49A : 0xFFE4E9EE, false);
            ly += 10;
        }
        if (t.cantidad() > 1) {
            String n = lleva + "/" + t.cantidad();
            barra(g, tx, ly + 1, tw - font.width(n) - 4, 4, lleva / (float) t.cantidad(), ya ? VERDE : CIAN);
            g.drawString(font, n, a + ancho - 2 - font.width(n), ly - 1, ya ? VERDE : CIAN, false);
            ly += 8;
        }
        if (pulsable && ly + 13 < tope)
            boton(g, tx, ly + 1, tw, 12, t.tipo() == Tarea.Tipo.LEER ? "Entendido" : "Entregar", NARANJA, mouseX, mouseY,
                    () -> CampanaCliente.pulsar(t.tipo() == Tarea.Tipo.LEER ? CampanaPayload.Que.LEER : CampanaPayload.Que.ENTREGAR, m.id(), i));
        return yy + alto + 2;
    }

    private boolean encima(int mouseX, int mouseY, int bx, int by, int bw, int bh, int tope) {
        return mouseX >= bx && mouseX < bx + bw && mouseY >= by && mouseY < by + bh && mouseY < tope && mouseY > y + 24;
    }

    private void boton(GuiGraphics g, int bx, int by, int bw, int bh, String texto, int color, int mouseX, int mouseY, Runnable hacer) {
        boolean encima = mouseX >= bx && mouseX < bx + bw && mouseY >= by && mouseY < by + bh;
        g.fill(bx, by, bx + bw, by + bh, 0xFF07090D);
        g.fill(bx + 1, by + 1, bx + bw - 1, by + bh - 1, oscurecer(color, encima ? 0.95f : 0.6f));
        g.fill(bx + 2, by + 2, bx + bw - 1, by + bh - 1, oscurecer(color, encima ? 0.5f : 0.28f));
        String s = CampanaCliente.corta(font, texto, bw - 6);
        g.drawString(font, s, bx + (bw - font.width(s)) / 2, by + (bh - 7) / 2, encima ? 0xFFFFFFFF : color, false);
        zonas.add(new Zona(bx, by, bw, bh, hacer));
    }

    private static void barra(GuiGraphics g, int bx, int by, int bw, int bh, float cuanto, int color) {
        g.fill(bx - 1, by - 1, bx + bw + 1, by + bh + 1, 0xFF07090D);
        g.fill(bx, by, bx + bw, by + bh, 0xFF1E2833);
        int l = Math.round(bw * Mth.clamp(cuanto, 0, 1));
        if (l > 0) {
            g.fill(bx, by, bx + l, by + bh, color);
            g.fill(bx, by, bx + l, by + 1, 0x60FFFFFF);
            g.fill(bx, by + bh - 1, bx + l, by + bh, 0x40000000);
        }
    }

    private static int oscurecer(int c, float k) {
        return 0xFF000000 | (int) ((c >> 16 & 255) * k) << 16 | (int) ((c >> 8 & 255) * k) << 8 | (int) ((c & 255) * k);
    }

    private static int conAlfa(int c, int a) {
        return Mth.clamp(a, 0, 255) << 24 | c & 0xFFFFFF;
    }

    private void sonido(float tono) {
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK.value(), tono, 0.3f));
    }

    // ------------------------------------------------------------------ ratón y teclado

    @Override
    public boolean mouseClicked(double a, double b, int que) {
        if (que == 0)
            // lo último que se ha dibujado está encima
            for (int i = zonas.size() - 1; i >= 0; i--)
                if (zonas.get(i).dentro(a, b)) {
                    zonas.get(i).hacer().run();
                    return true;
                }
        arrastra = a >= mx && a < mx + mw && b >= my && b < my + mh;
        return arrastra || super.mouseClicked(a, b, que);
    }

    @Override
    public boolean mouseReleased(double a, double b, int que) {
        arrastra = false;
        return super.mouseReleased(a, b, que);
    }

    @Override
    public boolean mouseDragged(double a, double b, int que, double da, double db) {
        if (!arrastra)
            return super.mouseDragged(a, b, que, da, db);
        mapaX += (float) da;
        mapaY += (float) db;
        limitar();
        return true;
    }

    @Override
    public boolean mouseScrolled(double a, double b, double lado, double rueda) {
        if (a >= dx && a < dx + dw) {
            bajada = Mth.clamp(bajada - (int) Math.signum(rueda) * 14, 0, sobra);
            return true;
        }
        if (a >= mx && a < mx + mw && b >= my && b < my + mh) {
            float antes = zoom;
            zoom = Mth.clamp(zoom + (float) Math.signum(rueda) * 0.25f, 0.5f, 1.5f);
            // que se quede quieto lo que hay debajo del ratón
            mapaX = (float) (a - mx - (a - mx - mapaX) * zoom / antes);
            mapaY = (float) (b - my - (b - my - mapaY) * zoom / antes);
            limitar();
            return true;
        }
        return super.mouseScrolled(a, b, lado, rueda);
    }

    @Override
    public boolean keyPressed(int tecla, int codigo, int modos) {
        if (CampanaCliente.TECLA.matches(tecla, codigo) || minecraft.options.keyInventory.matches(tecla, codigo)) {
            onClose();
            return true;
        }
        return super.keyPressed(tecla, codigo, modos);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
