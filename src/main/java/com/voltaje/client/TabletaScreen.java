package com.voltaje.client;

import java.util.List;

import com.voltaje.tableta.Linea;
import com.voltaje.tableta.TabletaDatosPayload;
import com.voltaje.tableta.TabletaMenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Pantalla de la tableta: una lista de las máquinas vigiladas con su energía y si trabajan. Clic en una terminal de la
 * red la abre; clic derecho quita la línea.
 */
public class TabletaScreen extends AbstractContainerScreen<TabletaMenu> {

    private static final int FILA = 24, FILAS = 7, X0 = 12, Y0 = 26;
    private static final int MARCO = 0xFF2A2E35, MARCO_CLARO = 0xFF4A505A, PANTALLA = 0xFF0C1820, BORDE_PANTALLA = 0xFF1E3A48;
    private int scroll = 0;

    public TabletaScreen(TabletaMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        imageWidth = 236;
        imageHeight = 216;
        inventoryLabelY = 10_000;
    }

    private static String fe(long n) {
        if (n >= 1_000_000_000L)
            return String.format(java.util.Locale.ROOT, "%.1fG", n / 1e9);
        if (n >= 1_000_000)
            return String.format(java.util.Locale.ROOT, "%.1fM", n / 1e6);
        if (n >= 10_000)
            return (n / 1000) + "k";
        return String.valueOf(n);
    }

    private static int colorEstado(int e) {
        return switch (e) {
            case Linea.TRABAJANDO -> 0xFF55FF77;
            case Linea.ESPERANDO -> 0xFFE0C050;
            case Linea.APAGADA -> 0xFFB0B0B0;
            case Linea.SIN_ENERGIA, Linea.NO_ESTA -> 0xFFFF5555;
            case Linea.SIN_CARGAR -> 0xFF8080A0;
            default -> 0xFF60C8FF;
        };
    }

    private static String textoEstado(int e) {
        return switch (e) {
            case Linea.TRABAJANDO -> "Trabajando";
            case Linea.ESPERANDO -> "Parada";
            case Linea.APAGADA -> "Apagada (redstone)";
            case Linea.SIN_ENERGIA -> "Sin energía";
            case Linea.NO_ESTA -> "Ya no está";
            case Linea.SIN_CARGAR -> "Lejos: sin cargar";
            default -> "";
        };
    }

    @Override
    protected void renderBg(GuiGraphics g, float pt, int mx, int my) {
        int x = leftPos, y = topPos;
        // Marco de la tableta y pantalla
        g.fill(x, y, x + imageWidth, y + imageHeight, MARCO);
        g.fill(x + 1, y + 1, x + imageWidth - 1, y + 2, MARCO_CLARO);
        g.fill(x + 6, y + 18, x + imageWidth - 6, y + imageHeight - 18, BORDE_PANTALLA);
        g.fill(x + 7, y + 19, x + imageWidth - 7, y + imageHeight - 19, PANTALLA);
        // Botón de abajo
        g.fill(x + imageWidth / 2 - 8, y + imageHeight - 12, x + imageWidth / 2 + 8, y + imageHeight - 7, MARCO_CLARO);
        // Cámara
        g.fill(x + imageWidth / 2 - 1, y + 7, x + imageWidth / 2 + 2, y + 10, 0xFF101418);

        List<Linea> l = menu.lineas;
        scroll = Mth.clamp(scroll, 0, Math.max(0, l.size() - FILAS));
        for (int i = 0; i < FILAS && i + scroll < l.size(); i++) {
            Linea ln = l.get(i + scroll);
            int fy = y + Y0 + i * FILA;
            int fx = x + X0;
            boolean encima = mx >= fx && mx < x + imageWidth - 12 && my >= fy && my < fy + FILA - 2;
            g.fill(fx, fy, x + imageWidth - 12, fy + FILA - 2, encima ? 0xFF1C3340 : 0xFF12242E);
            g.fill(fx, fy, fx + 2, fy + FILA - 2, colorEstado(ln.estado()));
            if (!ln.icono().isEmpty())
                g.renderItem(ln.icono(), fx + 5, fy + 3);
            Component nombre = ln.nombre();
            String n = font.plainSubstrByWidth(nombre.getString(), 110);
            g.drawString(font, n, fx + 25, fy + 2, 0xFFE8F4FF, false);
            String sub = ln.extra().startsWith(Linea.TERMINAL) ? ln.extra().substring(Linea.TERMINAL.length())
                    : ln.pos().getX() + ", " + ln.pos().getY() + ", " + ln.pos().getZ()
                            + (ln.dimension().equals("overworld") ? "" : " (" + ln.dimension() + ")");
            g.drawString(font, font.plainSubstrByWidth(sub, 110), fx + 25, fy + 12, 0xFF7FA6B8, false);
            // Energía y estado a la derecha
            int bx = x + imageWidth - 80, bw = 62;
            if (ln.capacidad() > 0) {
                g.fill(bx, fy + 3, bx + bw, fy + 9, 0xFF203038);
                int w = (int) Math.min(bw, ln.energia() * bw / Math.max(1, ln.capacidad()));
                g.fill(bx, fy + 3, bx + w, fy + 9, 0xFFE0522A);
                g.fill(bx, fy + 3, bx + Math.min(w, 2), fy + 9, 0xFFFF9A6A);
                String t = fe(ln.energia()) + " FE";
                g.drawString(font, t, bx + bw - font.width(t), fy + 12, 0xFFB8C8D0, false);
            }
            String est = textoEstado(ln.estado());
            if (!est.isEmpty() && ln.capacidad() <= 0)
                g.drawString(font, est, x + imageWidth - 16 - font.width(est), fy + 7, colorEstado(ln.estado()), false);
            else if (!est.isEmpty())
                g.drawString(font, est.length() > 9 ? est.substring(0, 9) : est, bx, fy + 12, colorEstado(ln.estado()), false);
        }
        if (l.isEmpty())
            g.drawCenteredString(font, "Agachado + clic derecho en una máquina", x + imageWidth / 2, y + 90, 0xFF7FA6B8);
        if (l.isEmpty())
            g.drawCenteredString(font, "para añadirla a la tableta", x + imageWidth / 2, y + 102, 0xFF7FA6B8);
        // Barra de desplazamiento
        if (l.size() > FILAS) {
            int alto = FILAS * FILA - 2;
            int barra = Math.max(10, alto * FILAS / l.size());
            int by = y + Y0 + (alto - barra) * scroll / Math.max(1, l.size() - FILAS);
            g.fill(x + imageWidth - 10, by, x + imageWidth - 8, by + barra, 0xFF60C8FF);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mx, int my) {
        g.drawString(font, title, 8, 6, 0xFFD8E0E8, false);
        String n = menu.lineas.size() + " vigiladas";
        g.drawString(font, n, imageWidth - 8 - font.width(n), 6, 0xFF8A96A0, false);
        g.drawCenteredString(font, "Clic: abrir terminal · Clic derecho: quitar", imageWidth / 2, imageHeight - 30, 0xFF4F6E7C);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        super.render(g, mx, my, pt);
        int i = fila(mx, my);
        if (i >= 0 && i < menu.lineas.size()) {
            Linea ln = menu.lineas.get(i);
            List<Component> t = new java.util.ArrayList<>();
            t.add(ln.nombre());
            t.add(Component.literal(ln.pos().getX() + ", " + ln.pos().getY() + ", " + ln.pos().getZ() + " · " + ln.dimension()));
            if (ln.capacidad() > 0)
                t.add(Component.literal(ln.energia() + " / " + ln.capacidad() + " FE"));
            if (!textoEstado(ln.estado()).isEmpty())
                t.add(Component.literal(textoEstado(ln.estado())));
            if (ln.esTerminal())
                t.add(Component.literal("Clic: abrir la terminal").withStyle(net.minecraft.ChatFormatting.AQUA));
            g.renderComponentTooltip(font, t, mx, my);
        }
    }

    private int fila(double mx, double my) {
        int x = (int) mx - leftPos - X0, y = (int) my - topPos - Y0;
        if (x < 0 || x >= imageWidth - 24 || y < 0 || y >= FILAS * FILA)
            return -1;
        return y / FILA + scroll;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        int i = fila(mx, my);
        if (i >= 0 && i < menu.lineas.size()) {
            if (button == 1)
                PacketDistributor.sendToServer(new TabletaDatosPayload.Accion(i, TabletaMenu.QUITAR));
            else if (menu.lineas.get(i).esTerminal())
                PacketDistributor.sendToServer(new TabletaDatosPayload.Accion(i, TabletaMenu.ABRIR));
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        scroll -= (int) Math.signum(sy);
        return true;
    }
}
