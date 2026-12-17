package com.voltaje.client;

import com.voltaje.terminal.TerminalBlockEntity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

/** Pantalla del terminal de energía: un monitor con la carga de las baterías y una gráfica. */
public class TerminalPantalla extends Screen {

    private static final int W = 236, H = 172;
    private final BlockPos pos;
    private int left, top;

    public static void abrir(BlockPos pos) {
        Minecraft.getInstance().setScreen(new TerminalPantalla(pos));
    }

    private TerminalPantalla(BlockPos pos) {
        super(Component.literal("Terminal de energía"));
        this.pos = pos;
    }

    @Override
    protected void init() {
        left = (width - W) / 2;
        top = (height - H) / 2;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || !(mc.level.getBlockEntity(pos) instanceof TerminalBlockEntity)
                || mc.player == null || mc.player.distanceToSqr(pos.getCenter()) > 64)
            onClose();
    }

    private static String fe(long v) {
        if (Math.abs(v) >= 1_000_000_000L)
            return String.format("%.2f GFE", v / 1e9);
        if (Math.abs(v) >= 1_000_000L)
            return String.format("%.2f MFE", v / 1e6);
        if (Math.abs(v) >= 10_000L)
            return String.format("%.1f kFE", v / 1e3);
        return v + " FE";
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(g, mouseX, mouseY, partialTick);
        // Carcasa de acero con tornillos
        g.fill(left, top, left + W, top + H, 0xFF1A1C20);
        g.fill(left + 1, top + 1, left + W - 1, top + H - 1, 0xFF6B7078);
        g.fill(left + 1, top + 1, left + W - 1, top + 2, 0xFF9AA0A8);
        g.fill(left + 1, top + H - 2, left + W - 1, top + H - 1, 0xFF3C4046);
        for (int[] t : new int[][] { { 4, 4 }, { W - 7, 4 }, { 4, H - 7 }, { W - 7, H - 7 } }) {
            g.fill(left + t[0], top + t[1], left + t[0] + 3, top + t[1] + 3, 0xFF2E3136);
            g.fill(left + t[0], top + t[1], left + t[0] + 2, top + t[1] + 2, 0xFFB4BAC2);
        }
        // Pantalla
        g.fill(left + 9, top + 9, left + W - 9, top + H - 9, 0xFF0B0F0C);
        g.fill(left + 10, top + 10, left + W - 10, top + H - 10, 0xFF0F1A14);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || !(mc.level.getBlockEntity(pos) instanceof TerminalBlockEntity t))
            return;
        int x = left + 16, y = top + 16;
        int verde = 0xFF5CFF8A, gris = 0xFF7FA58C, rojo = 0xFFFF6A50, cian = 0xFF6AE0FF;
        g.drawString(font, "TERMINAL DE ENERGÍA", x, y, verde, false);
        if (t.cables == 0 && t.baterias == 0) {
            g.drawString(font, "Sin red: ponle un cable al lado", x, y + 20, gris, false);
            return;
        }
        // Barra de carga
        int bw = W - 32, by = y + 13;
        g.fill(x, by, x + bw, by + 12, 0xFF243A2C);
        g.fill(x + 1, by + 1, x + bw - 1, by + 11, 0xFF08120C);
        double frac = t.creativa ? 1 : t.capacidad > 0 ? (double) t.almacenado / t.capacidad : 0;
        int w = (int) ((bw - 2) * Math.min(1, frac));
        if (w > 0) {
            g.fill(x + 1, by + 1, x + 1 + w, by + 11, t.creativa ? 0xFFB070FF : 0xFF2FD866);
            g.fill(x + 1, by + 1, x + 1 + w, by + 3, t.creativa ? 0xFFD4A8FF : 0xFF8BFFB0);
        }
        String pct = t.creativa ? "∞" : Math.round(frac * 100) + "%";
        g.drawString(font, pct, x + bw / 2 - font.width(pct) / 2, by + 2, 0xFFFFFFFF, true);

        int ly = by + 18;
        g.drawString(font, "Energía: " + (t.creativa ? "infinita" : fe(t.almacenado) + " / " + fe(t.capacidad)), x, ly, verde, false);
        g.drawString(font, "Baterías: " + t.baterias + "   Aparatos: " + t.aparatos + "   Cables: " + t.cables, x, ly + 11, gris, false);
        g.drawString(font, "Entra: +" + t.entra + " FE/t", x, ly + 22, verde, false);
        g.drawString(font, "Sale: -" + t.sale + " FE/t", x + 110, ly + 22, rojo, false);
        String tiempo = t.tiempo();
        if (!tiempo.isEmpty())
            g.drawString(font, tiempo, x, ly + 33, cian, false);

        // Gráfica del neto de los últimos 40 segundos
        int gx = x, gy = ly + 46, gw = bw, gh = 44;
        g.fill(gx, gy, gx + gw, gy + gh, 0xFF0A140E);
        g.renderOutline(gx, gy, gw, gh, 0xFF243A2C);
        int medio = gy + gh / 2;
        g.fill(gx + 1, medio, gx + gw - 1, medio + 1, 0xFF243A2C);
        int max = 1;
        for (int v : t.historia)
            max = Math.max(max, Math.abs(v));
        int paso = (gw - 2) / TerminalBlockEntity.HISTORIA;
        for (int i = 0; i < TerminalBlockEntity.HISTORIA; i++) {
            int v = t.historia[i];
            int h = (int) ((long) Math.abs(v) * (gh / 2 - 2) / max);
            int bx = gx + 1 + i * paso;
            if (v > 0)
                g.fill(bx, medio - h, bx + paso - 1, medio, 0xFF2FD866);
            else if (v < 0)
                g.fill(bx, medio + 1, bx + paso - 1, medio + 1 + h, 0xFFE0503A);
        }
        g.drawString(font, "últimos 40 s", gx + gw - font.width("últimos 40 s") - 3, gy + 3, 0xFF4F7A5E, false);
    }
}
