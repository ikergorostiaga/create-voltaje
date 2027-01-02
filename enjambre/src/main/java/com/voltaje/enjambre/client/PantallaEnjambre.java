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
    protected boolean clic, otro;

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
        clic = otro = false;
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

    /** Una solapa de la propia pantalla: la que se está viendo, encendida. */
    protected int solapa(GuiGraphics g, int x, int y, String texto, boolean puesta, int color, Runnable alPulsar) {
        int w = font.width(texto) + 10;
        boolean sobre = mx >= x && mx < x + w && my >= y && my < y + 14;
        g.fill(x, y, x + w, y + 14, puesta ? 0xFF2F4250 : sobre ? 0xFF2A3642 : 0xFF1A222C);
        g.fill(x, y, x + w, y + 1, puesta ? color : SOMBRA);
        g.drawString(font, texto, x + 5, y + 3, puesta ? 0xFFFFFFFF : sobre ? 0xFFD8E2EA : GRIS, false);
        if (sobre && clic && !puesta) {
            pulsar();
            alPulsar.run();
        }
        return x + w + 2;
    }

    protected boolean sobre(int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    /** Un texto partido en líneas. Devuelve dónde acaba. */
    protected int parrafo(GuiGraphics g, Component c, int x, int y, int w, int color) {
        for (var s : font.split(c, w)) {
            g.drawString(font, s, x, y, color, false);
            y += 9;
        }
        return y;
    }

    /** Un interruptor con su nombre al lado. Dice si lo acaban de pulsar. */
    protected boolean interruptor(GuiGraphics g, int x, int y, int w, String texto, boolean puesto, int color) {
        boolean s = sobre(x, y, w, 11);
        g.fill(x, y + 1, x + 18, y + 10, SOMBRA);
        g.fill(x + 1, y + 2, x + 17, y + 9, puesto ? Celulas.mezcla(color, 0.45f) : OSCURO);
        int q = puesto ? x + 10 : x + 2;
        g.fill(q, y + 3, q + 6, y + 8, puesto ? 0xFFFFFFFF : ACERO);
        g.drawString(font, texto, x + 22, y + 2, s ? 0xFFFFFFFF : puesto ? 0xFFD8E2EA : GRIS, false);
        return s && clic;
    }

    /** En minúsculas y sin acentos, para que "piston" encuentre el pistón. */
    protected static String llano(String s) {
        return java.text.Normalizer.normalize(s, java.text.Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase(java.util.Locale.ROOT).trim();
    }

    /** ¿Casa esa cosa con lo que se ha escrito? Vale el nombre, el nombre en inglés de dentro y, con una @, el mod. */
    protected static boolean casa(ItemStack s, String q) {
        if (q.isEmpty())
            return true;
        var id = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(s.getItem());
        return q.startsWith("@") ? id.getNamespace().contains(q.substring(1)) : llano(s.getHoverName().getString()).contains(q) || id.getPath().replace('_', ' ').contains(q);
    }

    /** La caja de buscar. */
    protected void buscador(GuiGraphics g, int x, int y, int w, String texto, String vacio, int ticks) {
        g.fill(x, y, x + w, y + 14, SOMBRA);
        g.fill(x + 1, y + 1, x + w - 1, y + 13, OSCURO);
        g.fill(x + 5, y + 4, x + 9, y + 5, GRIS);
        g.fill(x + 5, y + 7, x + 9, y + 8, GRIS);
        g.fill(x + 4, y + 4, x + 5, y + 8, GRIS);
        g.fill(x + 9, y + 4, x + 10, y + 8, GRIS);
        g.fill(x + 10, y + 8, x + 12, y + 10, GRIS);
        g.drawString(font, texto.isEmpty() ? vacio : texto + (ticks / 8 % 2 == 0 ? "_" : ""), x + 15, y + 3, texto.isEmpty() ? 0xFF5A6672 : 0xFFFFFFFF, false);
    }

    /** Un objeto con su número en pequeño, en una casilla de 18. */
    protected void celda(GuiGraphics g, int x, int y, net.minecraft.world.item.ItemStack s, int cuantos, boolean puesta, int color) {
        boolean e = sobre(x, y, 18, 18);
        g.fill(x, y, x + 18, y + 18, puesta ? color : 0xFF2A343E);
        g.fill(x + 1, y + 1, x + 17, y + 17, e ? 0xFF26323E : OSCURO);
        if (s.isEmpty())
            return;
        g.renderItem(s, x + 1, y + 1);
        if (cuantos > 1) {
            String n = Trazo.corto(cuantos);
            g.pose().pushPose();
            g.pose().translate(0, 0, 200);
            Trazo.texto(g, font, n, x + 17 - font.width(n) * 0.6f, y + 12, 0.6f, 0xFFFFFFFF, true);
            g.pose().popPose();
        }
    }

    /** El fondo oscuro de una maqueta, con nanites subiendo. */
    protected void vitrina(GuiGraphics g, int x, int y, int w, int h, int ticks, int color) {
        g.fill(x, y, x + w, y + h, OSCURO);
        g.fillGradient(x + 1, y + 1, x + w - 1, y + h - 1, 0xFF16222C, 0xFF0A1016);
        for (int i = 0; i < 24; i++) {
            float t = ticks * (0.1f + 0.3f * Celulas.azar(i, 1)) + 200 * Celulas.azar(i, 2);
            Trazo.hexagono(g, x + 4 + (w - 8) * Celulas.azar(i, 3), y + h - 4 - t % (h - 8), 0.8f + 1.3f * Celulas.azar(i, 4), 0x60000000 | color & 0xFFFFFF);
        }
        g.flush();
    }

    /** Dibuja algo en tres dimensiones dentro de una vitrina, dando vueltas. */
    protected void maqueta(GuiGraphics g, int x, int y, int w, int h, float talla, int abajo, float giro, java.util.function.Consumer<com.mojang.blaze3d.vertex.PoseStack> que) {
        g.enableScissor(x + 1, y + 1, x + w - 1, y + h - 1);
        g.pose().pushPose();
        g.pose().translate(x + w / 2f, y + h - abajo, 120);
        g.pose().scale(talla, talla, -talla);
        g.pose().mulPose(new org.joml.Quaternionf().rotateZ(net.minecraft.util.Mth.PI).rotateX(-0.38f).rotateY(giro));
        com.mojang.blaze3d.platform.Lighting.setupForEntityInInventory();
        que.accept(g.pose());
        g.flush();
        g.pose().popPose();
        g.disableScissor();
        com.mojang.blaze3d.platform.Lighting.setupFor3DItems();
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
        otro = boton == 1;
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
