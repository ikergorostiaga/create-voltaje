package com.voltaje.jurasico.client;

import com.voltaje.client.CampanaCliente;
import com.voltaje.jurasico.dino.Especie;
import com.voltaje.jurasico.item.HuevoItem;
import com.voltaje.jurasico.laboratorio.IncubadoraBlockEntity;
import com.voltaje.jurasico.laboratorio.LabMenu;
import com.voltaje.jurasico.laboratorio.LimpiadoraBlockEntity;
import com.voltaje.jurasico.laboratorio.MaquinaJurasica;
import com.voltaje.jurasico.laboratorio.SecuenciadorBlockEntity;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/** La pantalla de las tres máquinas: el fósil saliendo de la tierra, la hélice que se va completando y los tres huevos con su calor. */
public class LabScreen extends AbstractContainerScreen<LabMenu> {

    private static final int VERDE = 0xFF6CC24A, AMBAR = 0xFFF2A33C, GRIS = 0xFF9AA49A, OSCURO = 0xFF0B0F0B, HUECO = 0xFF4A5846;

    private boolean clic = false;

    public LabScreen(LabMenu menu, Inventory inv, Component titulo) {
        super(menu, inv, titulo);
        imageWidth = LabMenu.ANCHO;
        imageHeight = LabMenu.Y + 82;
    }

    @Override
    protected void renderBg(GuiGraphics g, float pt, int mx, int my) {
        int x = leftPos, y = topPos, w = imageWidth, h = imageHeight;
        CampanaCliente.marco(g, x - 3, y - 3, w + 6, h + 6, 0xFF1A211A);
        g.fill(x, y, x + w, y + 15, 0xFF24401F);
        g.fill(x, y + 15, x + w, y + 16, 0xFFCD3325);
        g.fill(x + 6, y + 20, x + w - 6, y + LabMenu.Y - 8, HUECO);
        g.fillGradient(x + 7, y + 21, x + w - 7, y + LabMenu.Y - 9, 0xFF10170F, 0xFF1D2A1A);
        for (var s : menu.slots) {
            boolean suyo = s.index < menu.slots.size() - 36;
            g.fill(x + s.x - 1, y + s.y - 1, x + s.x + 17, y + s.y + 17, suyo ? 0xFF7A8C70 : HUECO);
            g.fill(x + s.x, y + s.y, x + s.x + 16, y + s.y + 16, OSCURO);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mx, int my) {
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        super.render(g, mx, my, pt);
        int x = leftPos, y = topPos;
        g.drawString(font, title, x + 6, y + 4, 0xFFFFFFFF, false);
        MaquinaJurasica m = menu.maquina();
        if (m != null) {
            String e = m.estado();
            g.drawString(font, e, x + imageWidth - 6 - font.width(e), y + 4, e.startsWith("Falta") || e.startsWith("No hay") ? AMBAR : 0xFF9BE87C, false);
            float t = minecraft.player.tickCount + pt;
            switch (m) {
                case LimpiadoraBlockEntity l -> limpiar(g, l, x, y, t);
                case SecuenciadorBlockEntity s -> secuenciar(g, s, x, y, t, mx, my);
                case IncubadoraBlockEntity i -> incubar(g, i, x, y, t);
                default -> {
                }
            }
            // la energía, de arriba abajo, a la derecha del inventario
            int ex = x + imageWidth - 16, ey = y + LabMenu.Y, eh = 74, l = Math.round(eh * Mth.clamp(m.getEnergiaGui() / (float) Math.max(1, m.getCapacidadGui()), 0, 1));
            g.fill(ex - 1, ey - 1, ex + 9, ey + eh + 1, HUECO);
            g.fill(ex, ey, ex + 8, ey + eh, 0xFF07090D);
            g.fillGradient(ex, ey + eh - l, ex + 8, ey + eh, 0xFFFFB45A, 0xFFE0401E);
            if (mx >= ex && mx < ex + 8 && my >= ey && my < ey + eh)
                g.renderTooltip(font, Component.literal(String.format("%,d / %,d FE", m.getEnergiaGui(), m.getCapacidadGui()).replace(',', '.')), mx, my);
        }
        clic = false;
        renderTooltip(g, mx, my);
    }

    private void centrado(GuiGraphics g, String s, int x, int y, int color) {
        g.drawString(font, s, x - font.width(s) / 2, y, color, false);
    }

    private static void barra(GuiGraphics g, int x, int y, int w, float tanto, int color) {
        g.fill(x - 1, y - 1, x + w + 1, y + 6, HUECO);
        DinoCliente.barra(g, x, y, w, tanto, color);
    }

    private void grande(GuiGraphics g, ItemStack s, float cx, float cy, float k, float giro) {
        g.pose().pushPose();
        g.pose().translate(cx, cy, 0);
        g.pose().mulPose(com.mojang.math.Axis.ZP.rotationDegrees(giro));
        g.pose().scale(k, k, 1);
        g.renderItem(s, -8, -8);
        g.pose().popPose();
    }

    // ---------------------------------------------------------------- la limpiadora

    private void limpiar(GuiGraphics g, LimpiadoraBlockEntity l, int x, int y, float t) {
        int x0 = x + 44, x1 = x + 152, y0 = y + 30, y1 = y + 100;
        g.fill(x0 - 1, y0 - 1, x1 + 1, y1 + 1, HUECO);
        g.fillGradient(x0, y0, x1, y1, 0xFF6B5136, 0xFF4E3A26);
        ItemStack s = l.visto(0);
        float h = l.hecho();
        g.enableScissor(x0, y0, x1, y1);
        if (!s.isEmpty())
            grande(g, s, (x0 + x1) / 2f, (y0 + y1) / 2f, 3.6f, 0);
        g.pose().pushPose();
        g.pose().translate(0, 0, 200);
        // la tierra que queda encima: se va quitando a trozos, de izquierda a derecha
        int lado = 6;
        for (int i = 0; i < (x1 - x0) / lado; i++)
            for (int j = 0; j <= (y1 - y0) / lado; j++) {
                int r = (i * 7349 + j * 9151 ^ i * j * 131) & 255;
                if (s.isEmpty() || i / 18f + (r & 63) / 260f > h * 1.25f)
                    g.fill(x0 + i * lado, y0 + j * lado, x0 + i * lado + lado, y0 + j * lado + lado, r > 170 ? 0xFF7D6142 : r > 80 ? 0xFF6E5438 : 0xFF5E4730);
            }
        if (h > 0) {
            // el cepillo
            int cx = x0 + Math.round((x1 - x0) * Math.min(1, h * 1.02f)), cy = Math.round((y0 + y1) / 2f + 26 * Mth.sin(t * 0.6f));
            g.fill(cx - 3, cy - 14, cx + 3, cy - 2, 0xFFCD3325);
            g.fill(cx - 5, cy - 2, cx + 5, cy + 1, 0xFF9CA9AE);
            g.fill(cx - 5, cy + 1, cx + 5, cy + 7, 0xFFE6CA78);
        }
        g.pose().popPose();
        g.disableScissor();
        barra(g, x0, y + 107, x1 - x0, h, VERDE);
        g.drawString(font, "Fósil", x + 10, y + 50, GRIS, false);
        g.drawString(font, "Sale", x + 166, y + 41, GRIS, false);
    }

    // ---------------------------------------------------------------- el secuenciador

    private void secuenciar(GuiGraphics g, SecuenciadorBlockEntity s, int x, int y, float t, int mx, int my) {
        g.drawString(font, "ADN", x + 34, y + 38, GRIS, false);
        g.drawString(font, "Relleno", x + 34, y + 66, GRIS, false);
        g.drawString(font, "Huevo", x + 34, y + 94, GRIS, false);
        int x0 = x + 78, x1 = x + 194, cy = y + 66;
        g.fill(x0 - 1, y + 34, x1 + 1, y + 98, HUECO);
        g.fill(x0, y + 35, x1, y + 97, 0xFF060C07);
        Especie e = s.especie();
        int suyo = 0xFF000000 | (e == null ? 0x5A6A5A : SecuenciadorRenderer.claro(e.color)), n = (x1 - x0 - 6) / 4;
        for (int i = 0; i < n; i++) {
            float a = i * 0.36f + t * 0.06f, de = (i + 0.5f) * 100 / n;
            boolean real = e != null && de <= s.genoma(), puesto = e != null && !real && de <= s.genoma() + s.relleno();
            int c = real ? suyo : puesto ? VERDE : 0xFF2A342A, px = x0 + 4 + i * 4, y0 = cy + Math.round(22 * Mth.sin(a)), y1 = cy - Math.round(22 * Mth.sin(a));
            g.fill(px, Math.min(y0, y1), px + 1, Math.max(y0, y1), real || puesto ? c & 0x70FFFFFF : 0x60303A30);
            g.fill(px - 1, y0 - 2, px + 2, y0 + 1, c);
            g.fill(px - 1, y1 - 2, px + 2, y1 + 1, real ? 0xFFF2A33C : c);
        }
        if (e != null) {
            centrado(g, e.nombre().getString() + " " + Math.min(100, s.genoma() + s.relleno()) + " %", (x0 + x1) / 2, y + 24, 0xFFFFFFFF);
            boolean sobre = mx >= x + 198 && mx < x + 226 && my >= y + 98 && my < y + 112;
            g.fill(x + 196, y + 98, x + 228, y + 112, sobre ? 0xFFE8573F : HUECO);
            g.fill(x + 197, y + 99, x + 227, y + 111, sobre ? 0xFF5A1C14 : 0xFF241A16);
            centrado(g, "Tirar", x + 212, y + 101, sobre ? 0xFFFFFFFF : 0xFFE8A090);
            if (sobre && clic) {
                clic = false;
                minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1));
                minecraft.gameMode.handleInventoryButtonClick(menu.containerId, MaquinaJurasica.VACIAR);
            }
        } else
            centrado(g, "Sin muestra", (x0 + x1) / 2, y + 24, GRIS);
        barra(g, x0, y + 105, x1 - x0, s.hecho(), VERDE);
        for (int i = 0; i < 3; i++)
            if (s.visto(i).isEmpty() && mx >= x + 14 && mx < x + 30 && my >= y + 34 + i * 28 && my < y + 50 + i * 28)
                g.renderTooltip(font, Component.literal(new String[] { "Muestras de la Limpiadora, todas de la misma especie", "Muestras de animales (jeringuilla): tapan hasta un 40 %", "Un huevo de gallina, de tortuga o de olfateador" }[i]), mx, my);
    }

    // ---------------------------------------------------------------- la incubadora

    private void incubar(GuiGraphics g, IncubadoraBlockEntity in, int x, int y, float t) {
        for (int i = 0; i < IncubadoraBlockEntity.NIDOS; i++) {
            int cx = x + 52 + i * 64;
            ItemStack s = in.visto(i);
            Especie e = HuevoItem.especie(s);
            // la luz de la lámpara
            int luz = (int) (in.calor() * 0.9f) << 24 | 0xFF9A3C;
            g.fillGradient(cx - 20, y + 23, cx + 20, y + 58, luz, 0x00FF9A3C);
            float h = in.hecho(i), late = h > 0.75f ? Math.max(0, Mth.sin(t * 0.09f + i * 2)) * Mth.sin(t * 1.7f) * (h - 0.75f) * 40 : 0;
            if (e != null)
                grande(g, s, cx, y + 41, 2, late);
            barra(g, cx - 22, y + 84, 44, h, VERDE);
            centrado(g, e == null ? "Vacío" : CampanaCliente.corta(font, e.nombre().getString(), 62), cx, y + 93, e == null ? GRIS : 0xFFFFFFFF);
            if (e != null) {
                int quedan = Math.round(IncubadoraBlockEntity.TARDA * (1 - h) / 20);
                centrado(g, quedan / 60 + ":" + String.format("%02d", quedan % 60), cx, y + 104, GRIS);
            }
        }
        // el termómetro
        int tx = x + 13, ty = y + 28, th = 74, l = Math.round(th * in.calor() / 100f);
        g.fill(tx - 1, ty - 1, tx + 7, ty + th + 1, HUECO);
        g.fill(tx, ty, tx + 6, ty + th, 0xFF07090D);
        g.fillGradient(tx, ty + th - l, tx + 6, ty + th, 0xFFFFC04A, 0xFFE03A1E);
        g.fill(tx - 3, ty + th * 4 / 10, tx + 9, ty + th * 4 / 10 + 1, 0xFFFFFFFF);
        g.drawString(font, 15 + in.calor() * 23 / 100 + "º", tx - 2, ty + th + 4, in.calor() < 60 ? 0xFF7AB8E8 : AMBAR, false);
    }

    @Override
    public boolean mouseClicked(double x, double y, int b) {
        clic = b == 0;
        return super.mouseClicked(x, y, b);
    }
}
