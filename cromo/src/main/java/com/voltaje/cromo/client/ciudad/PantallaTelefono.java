package com.voltaje.cromo.client.ciudad;


import com.mojang.blaze3d.vertex.PoseStack;
import com.voltaje.cromo.ciudad.Ciudad;
import com.voltaje.cromo.ciudad.CiudadItems;
import com.voltaje.cromo.ciudad.Encargo;
import com.voltaje.cromo.ciudad.Ficha;
import com.voltaje.cromo.ciudad.Viaje;
import com.voltaje.cromo.client.CromoTeclas;
import com.voltaje.cromo.red.OrdenPayload;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;

/** El teléfono: tres aplicaciones. El taxi, los encargos, y quién eres para cada banda y para la policía. */
public class PantallaTelefono extends Screen {

    private static final int W = 176, H = 226, CIAN = 0xFF38E8FF, ROSA = 0xFFFF4FC3, AMBAR = 0xFFFFC24A, CLARO = 0xFFE8F0F8, GRIS = 0xFF7F8CA0, NARANJA = 0xFFFF8A3D;
    private static final String[] APPS = { "Taxi", "Encargos", "Perfil" };
    private static final int[] COLOR_APP = { AMBAR, ROSA, CIAN };
    private static int app = 0;

    /** Si se ha abierto hablando con el de una banda, solo se ven sus encargos. */
    private final int banda;
    private int x0, y0, ticks = 0, elegido = -1;

    private PantallaTelefono(int banda) {
        super(Component.literal("Teléfono"));
        this.banda = banda;
        if (banda >= 0)
            app = 1;
    }

    public static void abrir(int banda) {
        Minecraft.getInstance().setScreen(new PantallaTelefono(banda));
        CromoTeclas.orden(OrdenPayload.FICHA, 0, 0);
    }

    private static boolean aqui() {
        return Minecraft.getInstance().level != null && Ciudad.es(Minecraft.getInstance().level);
    }

    @Override
    protected void init() {
        x0 = (width - W) / 2;
        y0 = (height - H) / 2;
    }

    @Override
    public void tick() {
        ticks++;
        if (ticks % 100 == 0)
            CromoTeclas.orden(OrdenPayload.FICHA, 0, 0);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    // ------------------------------------------------------------------ dibujar

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float pt) {
        super.renderBackground(g, mx, my, pt);
        // sube desde abajo, como si lo sacara del bolsillo
        int y = y0;
        // el canto de metal, el neón y el cristal
        g.fill(x0 - 5, y - 9, x0 + W + 5, y + H + 9, 0xFF0B0D14);
        g.fill(x0 - 4, y - 10, x0 + W + 4, y + H + 10, 0xFF0B0D14);
        g.fill(x0 - 4, y - 9, x0 + W + 4, y + H + 9, 0xFF2A303E);
        g.fill(x0 - 3, y - 8, x0 + W + 3, y + H + 8, 0xFF141824);
        int c = COLOR_APP[app];
        g.fill(x0 - 1, y - 1, x0 + W + 1, y + H + 1, c & 0x60FFFFFF);
        g.fillGradient(x0, y, x0 + W, y + H, 0xFF0D0B1A, 0xFF1A0E28);
        g.fill(x0 + W / 2 - 14, y - 6, x0 + W / 2 + 14, y - 4, 0xFF3A4254);
        // unas líneas que bajan por el cristal
        int l = (ticks * 2) % (H + 40);
        for (int i = 0; i < 24; i++)
            if (l - i >= 0 && l - i < H)
                g.fill(x0, y + l - i, x0 + W, y + l - i + 1, (24 - i) / 3 << 24 | 0xFFFFFF);
        // la hora y la cobertura
        long h = minecraft.level == null ? 0 : minecraft.level.getDayTime();
        String hora = String.format("%02d:%02d", (h / 1000 + 6) % 24, h % 1000 * 60 / 1000);
        g.drawString(font, hora, x0 + 6, y + 5, CLARO, false);
        for (int i = 0; i < 4; i++)
            g.fill(x0 + W - 22 + i * 4, y + 12 - i * 2, x0 + W - 19 + i * 4, y + 13, aqui() || i < 2 ? CLARO : GRIS);
        String dinero = CiudadItems.cuenta(minecraft.player) + " cr";
        g.drawString(font, dinero, x0 + W - 28 - font.width(dinero), y + 5, AMBAR, false);
    }

    private boolean dentro(int mx, int my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private void caja(GuiGraphics g, int x, int y, int w, int h, int color, boolean encima) {
        g.fill(x, y, x + w, y + h, encima ? color & 0x48FFFFFF : 0x30A0B0D0);
        g.fill(x, y, x + 2, y + h, color);
        if (encima)
            g.renderOutline(x, y, w, h, color);
    }

    /** Un texto que, si no cabe, se encoge. */
    private void cabe(GuiGraphics g, String s, int x, int y, int w, int color) {
        float k = Math.min(1, w / (float) Math.max(1, font.width(s)));
        PoseStack ms = g.pose();
        ms.pushPose();
        ms.translate(x, y + (1 - k) * 4, 0);
        ms.scale(k, k, 1);
        g.drawString(font, s, 0, 0, color, false);
        ms.popPose();
    }

    private int parrafo(GuiGraphics g, String s, int x, int y, int w, int color) {
        for (FormattedCharSequence l : font.split(Component.literal(s), w)) {
            g.drawString(font, l, x, y, color, false);
            y += 10;
        }
        return y;
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        super.render(g, mx, my, pt);
        int y = y0 + 20;
        PoseStack ms = g.pose();
        ms.pushPose();
        ms.translate(x0 + 8, y, 0);
        ms.scale(1.5f, 1.5f, 1);
        g.drawString(font, banda < 0 || app != 1 ? APPS[app] : banda == 0 ? "Los Neones" : "Los Oxidados", 0, 0, banda >= 0 && app == 1 ? banda == 0 ? ROSA : NARANJA : COLOR_APP[app], false);
        ms.popPose();
        switch (app) {
            case 0 -> taxi(g, mx, my, y + 18);
            case 1 -> encargos(g, mx, my, y + 18);
            default -> perfil(g, mx, my, y + 18);
        }
        for (int i = 0; i < 3; i++) {
            int x = x0 + 6 + i * 56, yb = y0 + H - 22;
            boolean si = app == i, encima = dentro(mx, my, x, yb, 52, 18);
            g.fill(x, yb, x + 52, yb + 18, si ? COLOR_APP[i] & 0x60FFFFFF : encima ? 0x40FFFFFF : 0x20FFFFFF);
            g.fill(x, yb + 17, x + 52, yb + 18, si ? COLOR_APP[i] : 0x40FFFFFF);
            g.drawCenteredString(font, APPS[i], x + 26, yb + 5, si ? 0xFFFFFFFF : 0xFFA8B4C4);
        }
    }

    /** Los sitios a los que se puede ir desde aquí. */
    private int[] sitios() {
        if (!aqui())
            return new int[] { Viaje.CIUDAD };
        int[] l = new int[CiudadCliente.ficha.encargo == null ? 10 : 11];
        for (int i = 0; i < l.length; i++)
            l[i] = i == 10 ? Viaje.ENCARGO : i + 1;
        return l;
    }

    private void taxi(GuiGraphics g, int mx, int my, int y) {
        int[] l = sitios();
        if (!aqui()) {
            y = parrafo(g, "Un taxi volador baja a por ti y te lleva a la ciudad que nunca duerme. Tienes que estar a cielo abierto.", x0 + 8, y, W - 16, 0xFFB8C6D4) + 6;
            fila(g, mx, my, y, 24, Viaje.SITIOS[0], l[0]);
            y += 34;
            y = parrafo(g, "Allí se paga con créditos. En los cajeros te cambian esmeraldas.", x0 + 8, y, W - 16, GRIS) + 4;
            parrafo(g, "Vigila lo que haces: robar y pegar a la gente trae a la policía.", x0 + 8, y, W - 16, GRIS);
            return;
        }
        for (int s : l) {
            fila(g, mx, my, y, 13, Viaje.SITIOS[s], s);
            y += 14;
        }
    }

    private void fila(GuiGraphics g, int mx, int my, int y, int h, String texto, int sitio) {
        boolean encima = dentro(mx, my, x0 + 6, y, W - 12, h);
        caja(g, x0 + 6, y, W - 12, h, sitio == Viaje.CASA ? 0xFF6BE38C : sitio == Viaje.ENCARGO ? ROSA : AMBAR, encima);
        int p = Viaje.precio(CiudadCliente.ficha, sitio);
        String precio = p == 0 ? "gratis" : p + " cr";
        g.drawString(font, precio, x0 + W - 10 - font.width(precio), y + (h - 8) / 2, p == 0 ? 0xFF6BE38C : AMBAR, false);
        cabe(g, texto, x0 + 12, y + (h - 8) / 2, W - 30 - font.width(precio), CLARO);
    }

    private void encargos(GuiGraphics g, int mx, int my, int y) {
        Ficha f = CiudadCliente.ficha;
        if (f.encargo != null) {
            Encargo e = f.encargo;
            int c = 0xFF000000 | e.tipo.color;
            caja(g, x0 + 6, y, W - 12, 96, c, false);
            g.drawString(font, e.tipo.nombre, x0 + 13, y + 6, c, false);
            int yy = parrafo(g, e.tipo.texto, x0 + 13, y + 19, W - 28, 0xFFB8C6D4) + 4;
            yy = parrafo(g, "Ahora: " + e.ahora + (aqui() ? " (" + CiudadCliente.metros(e.destino) + " m)" : ""), x0 + 13, yy, W - 28, CLARO);
            g.drawString(font, "Paga: " + e.paga + " cr", x0 + 13, y + 82, AMBAR, false);
            boton(g, mx, my, x0 + W / 2 - 40, y + 104, 80, "Dejarlo", 0xFFFF5A5A);
            return;
        }
        if (!aqui()) {
            parrafo(g, "Los encargos salen en la ciudad. Coge el taxi y vuelve a mirar.", x0 + 8, y, W - 16, 0xFFB8C6D4);
            return;
        }
        if (f.ofertas.length == 0) {
            g.drawString(font, "Buscando...", x0 + 8, y, GRIS, false);
            return;
        }
        int libres = 0;
        for (int i = 0; i < f.ofertas.length; i++) {
            Encargo e = f.ofertas[i];
            if (banda >= 0 && e.banda != banda || (f.cogidas >> i & 1) != 0)
                continue;
            libres++;
            boolean encima = dentro(mx, my, x0 + 6, y, W - 12, 27);
            int c = 0xFF000000 | e.tipo.color;
            caja(g, x0 + 6, y, W - 12, 27, c, encima);
            String paga = e.paga + " cr";
            cabe(g, e.tipo.nombre, x0 + 13, y + 4, W - 34 - font.width(paga), c);
            g.drawString(font, paga, x0 + W - 10 - font.width(paga), y + 4, AMBAR, false);
            cabe(g, "Para " + (e.banda == 0 ? "los Neones" : "los Oxidados") + "  +" + e.fama + " fama", x0 + 13, y + 15, W - 26, e.banda == 0 ? 0xFFFF9BDD : 0xFFFFB48A);
            if (encima)
                elegido = i;
            y += 30;
        }
        if (libres == 0)
            parrafo(g, "Ya los has cogido todos. Salen otros cada diez minutos.", x0 + 8, y, W - 16, 0xFFB8C6D4);
        else if (elegido >= 0 && elegido < f.ofertas.length && dentro(mx, my, x0 + 6, y0 + 38, W - 12, y - y0 - 38))
            g.renderTooltip(font, font.split(Component.literal(f.ofertas[elegido].tipo.texto), 170), mx, my);
    }

    private void perfil(GuiGraphics g, int mx, int my, int y) {
        Ficha f = CiudadCliente.ficha;
        for (int b = 0; b < 2; b++) {
            int c = b == 0 ? ROSA : NARANJA, r = f.rango(b);
            caja(g, x0 + 6, y, W - 12, 42, c, false);
            g.drawString(font, b == 0 ? "Los Neones" : "Los Oxidados", x0 + 13, y + 5, c, false);
            String s = f.fama[b] < -14 ? "Enemigo" : Ficha.NOMBRES[r];
            g.drawString(font, s, x0 + W - 12 - font.width(s), y + 5, f.fama[b] < -14 ? 0xFFFF5A5A : CLARO, false);
            int de = Ficha.RANGOS[r], a = r + 1 < Ficha.RANGOS.length ? Ficha.RANGOS[r + 1] : de;
            float p = a == de ? 1 : Mth.clamp((f.fama[b] - de) / (float) (a - de), 0, 1);
            g.fill(x0 + 13, y + 19, x0 + W - 13, y + 24, 0xFF0A0A14);
            g.fill(x0 + 13, y + 19, x0 + 13 + Math.round((W - 26) * p), y + 24, c);
            cabe(g, a == de ? "Fama: " + f.fama[b] : "Fama: " + f.fama[b] + " de " + a + " para «" + Ficha.NOMBRES[r + 1] + "»", x0 + 13, y + 29, W - 28, 0xFFB8C6D4);
            y += 47;
        }
        caja(g, x0 + 6, y, W - 12, 34, f.buscado > 0 ? 0xFFFF5A5A : 0xFF6BE38C, false);
        if (f.buscado > 0) {
            g.drawString(font, "★".repeat(f.buscado) + "  Te buscan", x0 + 13, y + 5, 0xFFFFD84A, false);
            boton(g, mx, my, x0 + 13, y + 16, W - 26, "Pagar la multa: " + CiudadCliente.multa() + " cr", 0xFFFFD84A);
        } else {
            g.drawString(font, "Sin cuentas con la policía", x0 + 13, y + 6, 0xFF6BE38C, false);
            g.drawString(font, "Encargos hechos: " + f.hechos, x0 + 13, y + 19, 0xFFB8C6D4, false);
        }
    }

    private void boton(GuiGraphics g, int mx, int my, int x, int y, int w, String s, int c) {
        boolean encima = dentro(mx, my, x, y, w, 15);
        g.fill(x, y, x + w, y + 15, encima ? c & 0x60FFFFFF : c & 0x28FFFFFF);
        g.renderOutline(x, y, w, 15, c);
        g.drawCenteredString(font, s, x + w / 2, y + 4, encima ? 0xFFFFFFFF : CLARO);
    }

    // ------------------------------------------------------------------ pulsar

    private void clic() {
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK.value(), 1.6f, 0.4f));
    }

    @Override
    public boolean mouseClicked(double dx, double dy, int boton) {
        int mx = (int) dx, my = (int) dy, y = y0 + 38;
        Ficha f = CiudadCliente.ficha;
        for (int i = 0; i < 3; i++)
            if (dentro(mx, my, x0 + 6 + i * 56, y0 + H - 22, 52, 18)) {
                app = i;
                clic();
                return true;
            }
        if (app == 0) {
            int[] l = sitios();
            if (!aqui()) {
                y += 10 * font.split(Component.literal("Un taxi volador baja a por ti y te lleva a la ciudad que nunca duerme. Tienes que estar a cielo abierto."), W - 16).size() + 6;
                if (dentro(mx, my, x0 + 6, y, W - 12, 24))
                    return pedir(l[0]);
            } else
                for (int s : l) {
                    if (dentro(mx, my, x0 + 6, y, W - 12, 13))
                        return pedir(s);
                    y += 14;
                }
        } else if (app == 1 && f.encargo != null) {
            if (dentro(mx, my, x0 + W / 2 - 40, y + 104, 80, 15)) {
                clic();
                CromoTeclas.orden(OrdenPayload.DEJAR, 0, 0);
                return true;
            }
        } else if (app == 1 && aqui()) {
            for (int i = 0; i < f.ofertas.length; i++) {
                if (banda >= 0 && f.ofertas[i].banda != banda || (f.cogidas >> i & 1) != 0)
                    continue;
                if (dentro(mx, my, x0 + 6, y, W - 12, 27)) {
                    clic();
                    CromoTeclas.orden(OrdenPayload.ENCARGO, i, 0);
                    onClose();
                    return true;
                }
                y += 30;
            }
        } else if (app == 2 && f.buscado > 0 && dentro(mx, my, x0 + 13, y + 94 + 16, W - 26, 15)) {
            clic();
            CromoTeclas.orden(OrdenPayload.MULTA, 0, 0);
            onClose();
            return true;
        }
        return super.mouseClicked(dx, dy, boton);
    }

    private boolean pedir(int sitio) {
        clic();
        CromoTeclas.orden(OrdenPayload.TAXI, sitio, 0);
        onClose();
        return true;
    }
}
