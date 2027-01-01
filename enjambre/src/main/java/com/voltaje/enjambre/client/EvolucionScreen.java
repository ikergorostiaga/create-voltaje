package com.voltaje.enjambre.client;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.voltaje.enjambre.ser.Cuerpo;
import com.voltaje.enjambre.ser.Habilidad;
import com.voltaje.enjambre.ser.Materia;
import com.voltaje.enjambre.ser.Ordenes;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;

/** El árbol de evolución: a la izquierda el cuerpo, en medio lo que se puede aprender y a la derecha lo que cuesta y las materias. */
public class EvolucionScreen extends PantallaEnjambre {

    private static final int ARBOL = 100, PASO = 43, FILA = 38, LADO = 22;
    private static final String[] FILAS = { "cuerpo", "garra", "comer", "ataque", "moverse" };

    @Nullable
    private static Habilidad elegida = Habilidad.DENSIDAD;
    private int ticks = 0, brinca = 0;
    private int[] antes;

    public EvolucionScreen() {
        super(Component.translatable("evolucion.voltaje_enjambre.titulo"));
    }

    @Nullable
    private Cuerpo cuerpo() {
        return Cuerpo.alien(minecraft.player);
    }

    @Override
    protected int ancho() {
        return 408;
    }

    @Override
    protected int alto() {
        return 214;
    }

    @Override
    protected String estado() {
        Cuerpo c = cuerpo();
        if (c == null)
            return "";
        int n = 0, t = 0;
        for (Habilidad h : Habilidad.TODAS) {
            n += c.nivel(h);
            t += h.niveles();
        }
        return Component.translatable("evolucion.voltaje_enjambre.llevas", n, t).getString();
    }

    @Override
    protected int colorEstado() {
        Cuerpo c = cuerpo();
        return 0xFF000000 | (c == null ? 0xFFFFFF : c.color);
    }

    @Override
    public void tick() {
        ticks++;
        brinca = Math.max(0, brinca - 1);
        Cuerpo c = cuerpo();
        if (c == null) {
            onClose();
            return;
        }
        // cuando el servidor dice que sí, la casilla da un fogonazo
        if (antes != null)
            for (int i = 0; i < antes.length; i++)
                if (c.niveles[i] > antes[i])
                    brinca = 14;
        antes = c.niveles.clone();
    }

    @Override
    protected void dibujar(GuiGraphics g, int x, int y) {
        Cuerpo c = cuerpo();
        if (c == null)
            return;
        yo(g, c, x, y);
        g.fill(x + ARBOL - 6, y + 20, x + ARBOL - 5, y + alto() - 4, 0xFF2A343E);
        g.fill(x + 270, y + 20, x + 271, y + alto() - 4, 0xFF2A343E);
        arbol(g, c, x + ARBOL, y + 20);
        ficha(g, c, x + 277, y + 21);
        materias(g, c, x + 277, y + 156);
    }

    // ------------------------------------------------------------------ el cuerpo

    private void yo(GuiGraphics g, Cuerpo c, int x, int y) {
        g.fill(x + 5, y + 21, x + 91, y + 139, OSCURO);
        g.fillGradient(x + 6, y + 22, x + 90, y + 138, 0xFF16222C, 0xFF0A1016);
        for (int i = 0; i < 26; i++) {
            float t = ticks * (0.1f + 0.3f * Celulas.azar(i, 1)) + 200 * Celulas.azar(i, 2);
            Trazo.hexagono(g, x + 9 + 78 * Celulas.azar(i, 3), y + 136 - t % 112, 0.8f + 1.3f * Celulas.azar(i, 4), 0x60000000 | c.color);
        }
        InventoryScreen.renderEntityInInventoryFollowsMouse(g, x + 6, y + 22, x + 90, y + 138, 46, 0.0625f, mx, my, minecraft.player);
        String m = Mth.floor(c.masa) + " / " + Mth.floor(c.max());
        g.drawString(font, Component.translatable("evolucion.voltaje_enjambre.masa"), x + 6, y + 143, GRIS, false);
        g.drawString(font, m, x + 90 - font.width(m), y + 143, 0xFFFFFFFF, false);
        g.fill(x + 6, y + 153, x + 90, y + 158, OSCURO);
        g.fill(x + 7, y + 154, x + 7 + Math.round(82 * Mth.clamp(c.masa / c.max(), 0, 1)), y + 157, 0xFF000000 | c.color);
        g.drawString(font, Component.translatable("evolucion.voltaje_enjambre.luz"), x + 6, y + 163, GRIS, false);
        for (int i = 0; i < Cuerpo.COLORES.length; i++)
            if (muestra(g, x + 6 + i * 10 + i / 2, y + 173, Cuerpo.COLORES[i], c.color == Cuerpo.COLORES[i]))
                EnjambreCliente.orden(Ordenes.COLOR, i);
        g.drawString(font, Component.translatable("evolucion.voltaje_enjambre.metal"), x + 6, y + 187, GRIS, false);
        for (int i = 0; i < Cuerpo.TONOS.length; i++)
            if (muestra(g, x + 6 + i * 12, y + 197, Celulas.entre(0x8A949C, Cuerpo.TONOS[i], 0.6f) & 0xFFFFFF, c.tono == i))
                EnjambreCliente.orden(Ordenes.TONO, i);
    }

    private boolean muestra(GuiGraphics g, int x, int y, int color, boolean puesta) {
        boolean sobre = mx >= x && mx < x + 9 && my >= y && my < y + 9;
        g.fill(x, y, x + 9, y + 9, puesta ? 0xFFFFFFFF : sobre ? ACERO : 0xFF2A343E);
        g.fill(x + 1, y + 1, x + 8, y + 8, 0xFF000000 | color);
        if (sobre && tocado())
            pulsar();
        return sobre && tocado();
    }

    // ------------------------------------------------------------------ el árbol

    private static float cx(int x, Habilidad h) {
        return x + LADO / 2f + 4 + h.x * PASO;
    }

    private static float cy(int y, Habilidad h) {
        return y + 20 + h.y * FILA;
    }

    private void arbol(GuiGraphics g, Cuerpo c, int x, int y) {
        for (int i = 0; i < FILAS.length; i++)
            Trazo.texto(g, font, Component.translatable("evolucion.voltaje_enjambre." + FILAS[i]).getString(), x + 1, y + 1 + i * FILA, 0.75f, 0xFF6C7A86, false);
        // primero las ramas, por detrás
        for (Habilidad h : Habilidad.TODAS) {
            Habilidad p = h.padre();
            if (p == null)
                continue;
            boolean si = c.abierta(h);
            rama(g, cx(x, p), cy(y, p), cx(x, h), cy(y, h), p.y == h.y && Math.abs(p.x - h.x) > 1, si ? 0xFF000000 | Celulas.entre(c.color, 0x101418, c.sabe(h) ? 0.1f : 0.5f) & 0xFFFFFF | 0xFF000000 : 0xFF333E48, si);
        }
        for (Habilidad h : Habilidad.TODAS) {
            float hx = cx(x, h), hy = cy(y, h);
            int n = c.nivel(h);
            boolean sobre = Math.abs(mx - hx) < 12 && Math.abs(my - hy) < 12, abierta = c.abierta(h), llega = abierta && c.alcanza(h), toda = n >= h.niveles();
            if (sobre && tocado()) {
                elegida = h;
                pulsar();
            }
            float r = 13 + (sobre ? 1 : 0);
            if (h == elegida)
                Trazo.hexagono(g, hx, hy, r + 2.5f, 0xFFFFFFFF);
            else if (llega)
                Trazo.hexagono(g, hx, hy, r + 1.8f + 1.2f * Mth.sin(ticks * 0.2f), 0x90000000 | c.color);
            int borde = n > 0 ? 0xFF000000 | Celulas.entre(0x55606C, c.color, 0.35f + 0.65f * n / h.niveles()) & 0xFFFFFF : abierta ? 0xFF77828C : 0xFF333E48;
            Trazo.hexagono(g, hx, hy, r, borde);
            Trazo.hexagono(g, hx, hy, r - 1.8f, n > 0 ? 0xFF1C3038 : 0xFF141A22);
            if (h == elegida && brinca > 0)
                Trazo.hexagono(g, hx, hy, r + 10 * (1 - brinca / 14f), (int) (200 * brinca / 14f) << 24 | 0xFFFFFF);
            Trazo.icono(g, h.id, hx, hy - 0.5f, 16, n > 0 ? 0xFFFFFFFF : abierta ? 0xFFA8B4BE : 0xFF46525C);
            // los niveles, en piezas debajo
            for (int i = 0; i < h.niveles(); i++)
                Trazo.hexagono(g, hx + (i - (h.niveles() - 1) / 2f) * 5.4f, hy + 16.5f, 2.2f, i < n ? toda ? 0xFFFFE08A : 0xFF000000 | c.color : 0xFF333E48);
            if (sobre)
                setTooltipForNextRenderPass(h.texto());
        }
    }

    private void rama(GuiGraphics g, float x0, float y0, float x1, float y1, boolean salta, int color, boolean viva) {
        float ax = x0, ay = y0;
        int n = salta ? 14 : 8;
        for (int i = 1; i <= n; i++) {
            float k = (float) i / n, px = Mth.lerp(k, x0, x1), py = Mth.lerp(k, y0, y1) - (salta ? Mth.sin(k * Mth.PI) * 17 : 0);
            Trazo.linea(g, ax, ay, px, py, 1.6f, color);
            ax = px;
            ay = py;
        }
        if (viva)
            for (int i = 0; i < 2; i++) {
                float k = (ticks * 0.018f + i * 0.5f) % 1;
                Trazo.hexagono(g, Mth.lerp(k, x0, x1), Mth.lerp(k, y0, y1) - (salta ? Mth.sin(k * Mth.PI) * 17 : 0), 1.7f, color);
            }
    }

    // ------------------------------------------------------------------ lo que hace y lo que cuesta

    private void ficha(GuiGraphics g, Cuerpo c, int x, int y) {
        Habilidad h = elegida;
        int w = 125;
        if (h == null)
            return;
        int n = c.nivel(h);
        boolean toda = n >= h.niveles(), abierta = c.abierta(h), gratis = minecraft.player.hasInfiniteMaterials();
        g.drawString(font, h.texto(), x, y, 0xFFFFFFFF, false);
        String lv = n + "/" + h.niveles();
        g.drawString(font, lv, x + w - font.width(lv), y, toda ? 0xFFFFE08A : 0xFF000000 | c.color, false);
        int yy = y + 12;
        for (FormattedCharSequence s : font.split(h.explica(toda ? n : n + 1), w)) {
            g.drawString(font, s, x, yy, 0xFFB8C4CE, false);
            yy += 9;
        }
        if (toda) {
            g.drawString(font, Component.translatable("evolucion.voltaje_enjambre.completa"), x, y + 112, 0xFFFFE08A, false);
            return;
        }
        List<Habilidad.Coste> k = h.coste(n);
        int cy = y + 70;
        for (Habilidad.Coste q : k) {
            int hay = c.tiene(q.materia());
            boolean si = hay >= q.cuanto();
            Trazo.objeto(g, Trazo.de(q.materia()), x, cy, 11);
            g.drawString(font, q.materia().texto(), x + 14, cy + 2, si ? 0xFFE0E8EE : 0xFF9AA8B4, false);
            String t = Trazo.corto(hay) + "/" + q.cuanto();
            g.drawString(font, t, x + w - font.width(t), cy + 2, si ? VERDE : ROJO, false);
            cy += 13;
        }
        boolean puede = abierta && (c.alcanza(h) || gratis);
        Component t = !abierta ? Component.translatable("evolucion.voltaje_enjambre.antes", h.padre().texto(), h.nivelPadre) : Component.translatable(n == 0 ? "evolucion.voltaje_enjambre.aprender" : "evolucion.voltaje_enjambre.mejorar");
        if (!abierta) {
            int ly = y + 110;
            for (FormattedCharSequence s : font.split(t, w)) {
                g.drawString(font, s, x, ly, NARANJA, false);
                ly += 9;
            }
        } else if (boton(g, x, y + 112, w, t.getString(), puede, 0xFF000000 | c.color) && puede) {
            pulsar();
            EnjambreCliente.orden(Ordenes.EVOLUCIONAR, h.ordinal());
        }
    }

    private void materias(GuiGraphics g, Cuerpo c, int x, int y) {
        g.fill(x, y - 3, x + 125, y - 2, 0xFF2A343E);
        for (Materia m : Materia.TODAS) {
            int i = m.ordinal(), px = x + i % 8 * 16, py = y + i / 8 * 27;
            boolean sobre = mx >= px && mx < px + 15 && my >= py && my < py + 25, si = c.conoce(m);
            g.fill(px, py, px + 14, py + 14, sobre ? ACERO : si ? 0xFF000000 | Celulas.entre(0x2A343E, m.color, 0.55f) & 0xFFFFFF : 0xFF222A32);
            g.fill(px + 1, py + 1, px + 13, py + 13, OSCURO);
            if (si)
                Trazo.objeto(g, Trazo.de(m), px + 1, py + 1, 12);
            else
                g.drawString(font, "?", px + 5, py + 3, 0xFF46525C, false);
            String t = si ? Trazo.corto(c.tiene(m)) : "-";
            Trazo.texto(g, font, t, px + 7 - font.width(t) * 0.35f, py + 16, 0.7f, si ? 0xFFE0E8EE : 0xFF46525C, false);
            if (sobre)
                setTooltipForNextRenderPass(List.of(m.texto().withStyle(net.minecraft.ChatFormatting.AQUA).getVisualOrderText(),
                        Component.translatable("materia.voltaje_enjambre." + m.id + ".de").withStyle(net.minecraft.ChatFormatting.GRAY).getVisualOrderText()));
        }
    }

    @Override
    public boolean keyPressed(int tecla, int scan, int mods) {
        if (EnjambreCliente.EVOLUCION.matches(tecla, scan)) {
            onClose();
            return true;
        }
        return super.keyPressed(tecla, scan, mods);
    }
}
