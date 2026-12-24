package com.voltaje.espacio.client;

import com.voltaje.espacio.carga.CoheteCargaEntity;
import com.voltaje.espacio.carga.TorreCargaBlockEntity;
import com.voltaje.espacio.carga.TorreCargaBlockEntity.Salida;
import com.voltaje.espacio.carga.TorreCargaMenu;
import com.voltaje.espacio.red.Red;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.network.PacketDistributor;

/** La pantalla de la torre de carga: su nombre, a qué torre manda, cuándo sale el cohete, y los dos montones de cosas. */
public class TorreCargaScreen extends AbstractContainerScreen<TorreCargaMenu> {

    private static final int FONDO = 0xF0141A22, ACERO = 0xFFC9D2DA, SOMBRA = 0xFF55606C, CIAN = 0xFF59D8FF, GRIS = 0xFF9AA8B4, OSCURO = 0xFF0A0E14, VERDE = 0xFF6FE08A,
            NARANJA = 0xFFFFB84A, ROJO = 0xFFFF5A4A;

    private EditBox nombre;
    private String antes = "";
    private boolean clic;

    public TorreCargaScreen(TorreCargaMenu menu, Inventory inv, Component titulo) {
        super(menu, inv, titulo);
        imageWidth = 354;
        imageHeight = 228;
    }

    @Override
    protected void init() {
        super.init();
        TorreCargaBlockEntity t = menu.torre();
        String n = nombre != null ? nombre.getValue() : t == null ? "" : t.torre();
        if (nombre == null)
            antes = n;
        nombre = new EditBox(font, leftPos + 12, topPos + 24, 148, 12, Component.literal("Nombre"));
        nombre.setBordered(false);
        nombre.setMaxLength(TorreCargaBlockEntity.MAX_NOMBRE);
        nombre.setTextColor(0xFFFFFFFF);
        nombre.setValue(n);
        addRenderableWidget(nombre);
    }

    @Override
    protected void renderBg(GuiGraphics g, float pt, int mx, int my) {
        int x = leftPos, y = topPos, w = imageWidth, h = imageHeight;
        g.fill(x - 4, y - 4, x + w + 4, y + h + 4, 0xFF20262D);
        g.fill(x - 3, y - 3, x + w + 3, y + h + 3, ACERO);
        g.fill(x - 1, y - 1, x + w + 3, y + h + 3, SOMBRA);
        g.fill(x - 1, y - 1, x + w + 1, y + h + 1, OSCURO);
        g.fill(x, y, x + w, y + h, FONDO);
        g.fill(x, y, x + w, y + 16, 0xFF222C38);
        g.fill(x, y + 16, x + w, y + 17, CIAN);
        // el nombre
        g.fill(x + 8, y + 20, x + 164, y + 36, OSCURO);
        g.fill(x + 8, y + 35, x + 164, y + 36, CIAN);
        for (var s : menu.slots) {
            g.fill(x + s.x - 1, y + s.y - 1, x + s.x + 17, y + s.y + 17, SOMBRA);
            g.fill(x + s.x, y + s.y, x + s.x + 16, y + s.y + 16, s.index < 27 ? 0xFF0F1C18 : s.index < 54 ? 0xFF1C170F : OSCURO);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mx, int my) {
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        super.render(g, mx, my, pt);
        TorreCargaBlockEntity t = menu.torre();
        int x = leftPos, y = topPos;
        g.drawString(font, title, x + 8, y + 4, 0xFFFFFFFF, false);
        if (t != null) {
            String e = font.plainSubstrByWidth(t.estado(), 240);
            boolean mal = t.estado().startsWith("Le falta") || t.estado().startsWith("Hay otro") || t.estado().startsWith("Sin") || t.estado().startsWith("Ponla") || t.estado().startsWith("Encima")
                    || t.estado().startsWith("Elige") || t.estado().startsWith("Llegadas");
            g.drawString(font, e, x + imageWidth - 8 - font.width(e), y + 4, mal ? NARANJA : VERDE, false);
            mandos(g, t, x, y, mx, my);
        }
        g.drawString(font, "Para enviar", x + TorreCargaMenu.X_ENTRADA, y + TorreCargaMenu.Y_HUECOS - 11, VERDE, false);
        g.drawString(font, "Ha llegado", x + TorreCargaMenu.X_LLEGADAS, y + TorreCargaMenu.Y_HUECOS - 11, NARANJA, false);
        clic = false;
        renderTooltip(g, mx, my);
    }

    private void mandos(GuiGraphics g, TorreCargaBlockEntity t, int x, int y, int mx, int my) {
        // el destino, con una flecha a cada lado
        g.drawString(font, "Destino", x + 172, y + 24, GRIS, false);
        g.fill(x + 230, y + 20, x + 328, y + 36, OSCURO);
        String d = !t.destinoNombre().isEmpty() ? t.destinoNombre() : t.destinos() > 0 ? "Elige destino" : "Falta otra torre";
        d = font.plainSubstrByWidth(d, 94);
        g.drawString(font, d, x + 279 - font.width(d) / 2, y + 24, t.destinoNombre().isEmpty() ? NARANJA : 0xFFFFFFFF, false);
        if (boton(g, mx, my, x + 213, y + 20, 15, "<", false, CIAN))
            mandar(2, -1);
        if (boton(g, mx, my, x + 330, y + 20, 15, ">", false, CIAN))
            mandar(2, 1);
        // cuándo sale
        for (Salida s : Salida.values())
            if (boton(g, mx, my, x + 8 + s.ordinal() * 58, y + 40, 56, s.nombre, t.salida() == s, CIAN))
                mandar(0, s.ordinal());
        if (boton(g, mx, my, x + 246, y + 40, 99, "Lanzar ahora", false, VERDE))
            mandar(1, 0);
        // el cohete
        boolean hay = t.gasolina() >= 0;
        barra(g, x + 8, y + 60, 108, "Gasolina", hay ? num(t.gasolina()) + " mB" : "-", hay ? t.gasolina() / (float) CoheteCargaEntity.CAPACIDAD : 0, 0xFFE6A030);
        barra(g, x + 123, y + 60, 108, "Carga", hay ? t.llenos() + " / 27" : "-", t.llenos() / 27f, VERDE);
        barra(g, x + 238, y + 60, 107, "Energía", num(t.fe()) + " FE", t.fe() / (float) t.capacidad(), ROJO);
        for (Salida s : Salida.values())
            if (mx >= x + 8 + s.ordinal() * 58 && mx < x + 64 + s.ordinal() * 58 && my >= y + 40 && my < y + 56)
                g.renderTooltip(font, Component.literal(s.ayuda), mx, my);
    }

    private static String num(int n) {
        return String.format("%,d", n).replace(',', '.');
    }

    private void barra(GuiGraphics g, int x, int y, int w, String que, String valor, float tanto, int color) {
        g.drawString(font, que, x, y, GRIS, false);
        g.drawString(font, valor, x + w - font.width(valor), y, 0xFFFFFFFF, false);
        g.fill(x, y + 10, x + w, y + 15, OSCURO);
        int lleno = Math.round((w - 2) * Math.clamp(tanto, 0, 1));
        g.fill(x + 1, y + 11, x + 1 + lleno, y + 14, color);
    }

    private boolean boton(GuiGraphics g, int mx, int my, int x, int y, int w, String texto, boolean puesto, int color) {
        boolean sobre = mx >= x && mx < x + w && my >= y && my < y + 16;
        g.fill(x, y, x + w, y + 16, puesto ? color : sobre ? ACERO : SOMBRA);
        g.fill(x + 1, y + 1, x + w - 1, y + 15, puesto ? 0xFF2A3A48 : sobre ? 0xFF34424F : 0xFF222C38);
        g.drawString(font, texto, x + (w - font.width(texto)) / 2, y + 4, puesto ? color : 0xFFFFFFFF, false);
        return sobre && clic;
    }

    private void mandar(int campo, int valor) {
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1));
        PacketDistributor.sendToServer(new Red.Ajuste(menu.pos, campo, valor));
    }

    @Override
    public boolean mouseClicked(double x, double y, int boton) {
        clic = boton == 0 && y < topPos + 58;
        if (!nombre.isMouseOver(x, y))
            nombre.setFocused(false);
        return super.mouseClicked(x, y, boton);
    }

    /** Escribiendo el nombre, la tecla del inventario es una letra más. */
    @Override
    public boolean keyPressed(int tecla, int scan, int mods) {
        if (nombre.isFocused() && tecla != 256) {
            if (tecla == 257 || tecla == 335)
                nombre.setFocused(false);
            else
                nombre.keyPressed(tecla, scan, mods);
            return true;
        }
        return super.keyPressed(tecla, scan, mods);
    }

    @Override
    public void removed() {
        super.removed();
        if (nombre != null && !nombre.getValue().equals(antes))
            PacketDistributor.sendToServer(new Red.Nombre(menu.pos, nombre.getValue()));
    }
}
