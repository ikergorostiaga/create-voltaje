package com.voltaje.defensa.client;

import com.voltaje.defensa.radar.RadarBaseBlockEntity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

/** La pantalla del radar: el norte arriba, un punto por enemigo y el barrido que los va encendiendo. */
public class RadarBaseScreen extends PantallaBloque<RadarBaseBlockEntity> {

    private static final int W = 176, H = 220;
    /** Centro y radio de la esfera dentro de la imagen. */
    private static final int CX = 88, CY = 98, R = 74;
    private static final int[] COLORES = { 0xFFD040, 0xFF4A30, 0x50D8FF, 0xE070FF };
    private static final String[] NOMBRES = { "Monstruo", "De la oleada", "Volador", "Jefe" };

    private RadarBaseScreen(RadarBaseBlockEntity be) {
        super(be, RadarBaseBlockEntity.class, "radar_base", W, H);
    }

    public static void abrir(RadarBaseBlockEntity be) {
        Minecraft.getInstance().setScreen(new RadarBaseScreen(be));
    }

    private static int en(int bloques) {
        return Math.round(bloques * (R - 3) / (float) RadarBaseBlockEntity.RADIO);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        super.render(g, mx, my, pt);
        RadarBaseBlockEntity r = be();
        if (r == null || minecraft == null || minecraft.level == null || minecraft.player == null)
            return;
        g.drawCenteredString(font, title, x0 + W / 2, y0 + 7, 0xFFE0E8F0);
        int cx = x0 + CX, cy = y0 + CY;
        if (!r.encendido()) {
            g.drawCenteredString(font, "Sin energía", cx, cy - 4, 0xFFFF5050);
            return;
        }
        // el barrido: una raya con cola, una vuelta cada 3 segundos
        double giro = (minecraft.level.getGameTime() % 60 + pt) / 60 * Math.PI * 2;
        for (int cola = 14; cola >= 0; cola--) {
            double a = giro - cola * 0.035;
            int alfa = cola == 0 ? 0xD0 : 0x60 * (14 - cola) / 14;
            for (int d = 2; d < R - 1; d += cola == 0 ? 1 : 2) {
                int px = cx + (int) Math.round(Math.sin(a) * d), py = cy - (int) Math.round(Math.cos(a) * d);
                g.fill(px, py, px + 1, py + 1, alfa << 24 | 0x50FF80);
            }
        }
        if (r.hayNucleo()) {
            int px = cx + en(r.nucleoX()), py = cy + en(r.nucleoZ());
            g.fill(px - 2, py - 2, px + 3, py + 3, 0xFF0A3A48);
            g.fill(px - 1, py - 1, px + 2, py + 2, 0xFF50F0FF);
        }
        int[] cuenta = new int[4];
        Component encima = null;
        for (RadarBaseBlockEntity.Punto p : r.getPuntos()) {
            cuenta[p.tipo()]++;
            int px = cx + en(p.x()), py = cy + en(p.z());
            // brilla cuando pasa el barrido y se va apagando
            double a = Math.atan2(p.x(), -p.z());
            double hace = Math.floorMod((int) ((giro - a) / (Math.PI * 2) * 1000), 1000) / 1000.0;
            int alfa = (int) (255 - 150 * hace);
            int t = p.tipo() == RadarBaseBlockEntity.JEFE ? 2 : 1;
            g.fill(px - t, py - t, px + t + 1, py + t + 1, alfa << 24 | COLORES[p.tipo()]);
            if (Math.abs(mx - px) <= t + 1 && Math.abs(my - py) <= t + 1)
                encima = Component.literal(NOMBRES[p.tipo()] + " a " + (int) Math.hypot(p.x(), p.z()) + " bloques");
        }
        // tú
        int jx = cx + en(minecraft.player.getBlockX() - pos.getX()), jy = cy + en(minecraft.player.getBlockZ() - pos.getZ());
        g.fill(jx, jy - 1, jx + 1, jy + 2, 0xFFFFFFFF);
        g.fill(jx - 1, jy, jx + 2, jy + 1, 0xFFFFFFFF);

        // leyenda y núcleo
        int x = x0 + 12, y = y0 + 182;
        for (int i = 0; i < 4; i++) {
            g.fill(x, y + 2, x + 4, y + 6, 0xFF000000 | COLORES[i]);
            g.drawString(font, String.valueOf(cuenta[i]), x + 7, y, 0xFFD8E0E8, false);
            if (mx >= x && mx < x + 34 && my >= y && my < y + 9)
                encima = Component.literal(NOMBRES[i] + ": " + cuenta[i]);
            x += 40;
        }
        String s;
        int color;
        if (!r.hayNucleo()) {
            s = "Sin núcleo cerca";
            color = 0xFF8090A0;
        } else if (r.nucleoEnCurso()) {
            s = "Oleada " + r.nucleoOleada() + ": quedan " + r.nucleoQuedan() + " (núcleo " + r.nucleoVida() + "%)";
            color = 0xFFFF6A4A;
        } else if (r.nucleoFaltan() >= 0) {
            s = "Oleada " + r.nucleoOleada() + " en " + tiempo(r.nucleoFaltan());
            color = 0xFFFFC040;
        } else {
            s = "Oleadas desactivadas";
            color = 0xFF6CFF8C;
        }
        g.drawCenteredString(font, s, x0 + W / 2, y0 + 200, color);
        if (encima != null)
            g.renderTooltip(font, encima, mx, my);
    }
}
