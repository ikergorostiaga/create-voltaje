package com.voltaje.enjambre.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;

/** Lo común a las pantallas de Enjambre: el marco de acero con el panel oscuro y la raya de luz, el título, las barras y los botones. */
abstract class PantallaEnjambre extends Screen {

    protected static final int W = 210;
    protected static final int FONDO = 0xF0141A22, ACERO = 0xFF9AA4AC, SOMBRA = 0xFF55606C, LINEA = 0xFF3CE8C8, GRIS = 0xFF9AA8B4, OSCURO = 0xFF0A0E14,
            VERDE = 0xFF6FE08A, NARANJA = 0xFFFFB84A, ROJO = 0xFFFF5A4A;

    protected int mx, my;
    protected boolean clic;

    protected PantallaEnjambre(Component titulo) {
        super(titulo);
    }

    protected int ancho() {
        return W;
    }

    protected int alto() {
        return 132;
    }

    /** Lo que pone arriba a la derecha, y su color. */
    protected abstract String estado();

    protected abstract int colorEstado();

    /** Lo de dentro, con la esquina de arriba a la izquierda en (x, y). */
    protected abstract void dibujar(GuiGraphics g, int x, int y);

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float pt) {
        super.renderBackground(g, mx, my, pt);
        int W = ancho(), h = alto(), x = (width - W) / 2, y = (height - h) / 2;
        g.fill(x - 4, y - 4, x + W + 4, y + h + 4, 0xFF20262D);
        g.fill(x - 3, y - 3, x + W + 3, y + h + 3, ACERO);
        g.fill(x - 1, y - 1, x + W + 3, y + h + 3, SOMBRA);
        g.fill(x - 1, y - 1, x + W + 1, y + h + 1, OSCURO);
        g.fill(x, y, x + W, y + h, FONDO);
        g.fill(x, y, x + W, y + 16, 0xFF222C38);
        g.fill(x, y + 16, x + W, y + 17, LINEA);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        super.render(g, mx, my, pt);
        this.mx = mx;
        this.my = my;
        int W = ancho(), x = (width - W) / 2, y = (height - alto()) / 2;
        g.drawString(font, title, x + 8, y + 4, 0xFFFFFFFF, false);
        String e = estado();
        g.drawString(font, e, x + W - 8 - font.width(e), y + 4, colorEstado(), false);
        dibujar(g, x, y);
        clic = false;
    }

    // ------------------------------------------------------------------ piezas

    protected static String num(int n) {
        return String.format("%,d", n).replace(',', '.');
    }

    protected void barra(GuiGraphics g, int x, int y, int w, String nombre, String valor, float tanto, int color) {
        g.drawString(font, nombre, x, y, GRIS, false);
        g.drawString(font, valor, x + w - font.width(valor), y, 0xFFFFFFFF, false);
        g.fill(x, y + 10, x + w, y + 16, OSCURO);
        int lleno = Math.round((w - 2) * Math.clamp(tanto, 0, 1));
        g.fill(x + 1, y + 11, x + 1 + lleno, y + 15, color);
        g.fill(x + 1, y + 11, x + 1 + lleno, y + 12, 0x50FFFFFF);
    }

    protected void hueco(GuiGraphics g, int x, int y, ItemStack s) {
        g.fill(x, y, x + 20, y + 20, SOMBRA);
        g.fill(x + 1, y + 1, x + 19, y + 19, OSCURO);
        if (!s.isEmpty()) {
            g.renderItem(s, x + 2, y + 2);
            g.renderItemDecorations(font, s, x + 2, y + 2);
            if (mx >= x && mx < x + 20 && my >= y && my < y + 20)
                g.renderTooltip(font, s, mx, my);
        }
    }

    /** Dibuja un botón y dice si lo acaban de pulsar. */
    protected boolean boton(GuiGraphics g, int x, int y, int w, String texto, boolean puesto, int color) {
        boolean sobre = mx >= x && mx < x + w && my >= y && my < y + 16;
        g.fill(x, y, x + w, y + 16, puesto ? color : sobre ? ACERO : SOMBRA);
        g.fill(x + 1, y + 1, x + w - 1, y + 15, puesto ? 0xFF2A3A48 : sobre ? 0xFF34424F : 0xFF222C38);
        g.drawString(font, texto, x + (w - font.width(texto)) / 2, y + 4, puesto ? color : 0xFFFFFFFF, false);
        return sobre && clic;
    }

    /** Un botón pequeño para la tira de arriba, que lleva a otra pantalla. */
    protected boolean pestana(GuiGraphics g, int x, int y, String texto, int color) {
        int w = font.width(texto) + 14;
        boolean sobre = mx >= x && mx < x + w && my >= y && my < y + 13;
        g.fill(x, y, x + w, y + 13, sobre ? color : SOMBRA);
        g.fill(x + 1, y + 1, x + w - 1, y + 12, sobre ? 0xFF34424F : 0xFF1A222C);
        g.drawString(font, texto, x + 5, y + 3, sobre ? 0xFFFFFFFF : color, false);
        for (int i = 0; i < 3; i++)
            g.fill(x + w - 7 + i, y + 4 + i, x + w - 6 + i, y + 9 - i, sobre ? 0xFFFFFFFF : color);
        return sobre && clic;
    }

    /** Si acaban de hacer clic, esté donde esté el ratón. */
    protected boolean tocado() {
        return clic;
    }

    /** El ruido de un botón. */
    protected void pulsar() {
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1));
    }

    @Override
    public boolean mouseClicked(double x, double y, int boton) {
        clic = boton == 0;
        return true;
    }

    @Override
    public boolean keyPressed(int tecla, int scan, int mods) {
        if (minecraft.options.keyInventory.matches(tecla, scan)) {
            onClose();
            return true;
        }
        return super.keyPressed(tecla, scan, mods);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
