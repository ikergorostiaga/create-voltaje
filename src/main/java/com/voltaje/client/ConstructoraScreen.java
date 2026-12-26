package com.voltaje.client;

import java.util.List;

import com.voltaje.obra.ConstructoraBlockEntity;
import com.voltaje.obra.ConstructoraBlockEntity.Material;
import com.voltaje.obra.ConstructoraMenu;
import com.voltaje.obra.PlanoItem;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;

/** La pantalla de la Base constructora: el plano, dónde se construye, el botón de empezar y la lista de materiales. */
public class ConstructoraScreen extends AbstractContainerScreen<ConstructoraMenu> {

    private static final int CIAN = 0xFF4FD8E8, ORO = 0xFFFFD25A, NARANJA = 0xFFF2A33C, GRIS = 0xFF9AA4AE, VERDE = 0xFF6FD85A, ROJO = 0xFFFF6A5A, OSCURO = 0xFF0B0F14;
    private static final int LISTA = 182;

    private boolean clic = false;
    private int bajada = 0;
    private List<Component> letrero = null;

    public ConstructoraScreen(ConstructoraMenu menu, Inventory inv, Component titulo) {
        super(menu, inv, titulo);
        imageWidth = 316;
        imageHeight = 225;
    }

    @Override
    protected void renderBg(GuiGraphics g, float pt, int mx, int my) {
        int x = leftPos, y = topPos, w = imageWidth, h = imageHeight;
        CampanaCliente.marco(g, x - 3, y - 3, w + 6, h + 6, 0xFF1A2029);
        g.fill(x, y, x + w, y + 15, 0xFF252D38);
        g.fill(x, y + 15, x + w, y + 16, NARANJA);
        for (var s : menu.slots) {
            g.fill(x + s.x - 1, y + s.y - 1, x + s.x + 17, y + s.y + 17, 0xFF46525E);
            g.fill(x + s.x, y + s.y, x + s.x + 16, y + s.y + 16, s.index == 0 ? 0xFF12283A : s.index <= ConstructoraBlockEntity.MATERIALES ? 0xFF1C2018 : OSCURO);
        }
        g.fill(x + LISTA, y + 20, x + w - 5, y + h - 5, OSCURO);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mx, int my) {
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        letrero = null;
        super.render(g, mx, my, pt);
        int x = leftPos, y = topPos;
        ConstructoraBlockEntity c = menu.base();
        g.drawString(font, title, x + 6, y + 4, 0xFFFFFFFF, false);
        if (c != null) {
            String e = CampanaCliente.corta(font, c.estado(), 190);
            boolean mal = c.estado().startsWith("Falta") || c.estado().startsWith("Sin") || c.estado().startsWith("Hay") || c.estado().startsWith("El plano");
            g.drawString(font, e, x + imageWidth - 6 - font.width(e), y + 4, mal ? NARANJA : c.marcha() ? CIAN : VERDE, false);
            mandos(g, c, x, y, mx, my);
            materiales(g, c, x + LISTA, y + 20, imageWidth - LISTA - 5, imageHeight - 25, mx, my);
        }
        clic = false;
        if (letrero != null)
            g.renderComponentTooltip(font, letrero, mx, my);
        else
            renderTooltip(g, mx, my);
    }

    private void mandos(GuiGraphics g, ConstructoraBlockEntity c, int x, int y, int mx, int my) {
        PlanoItem.Ficha f = PlanoItem.ficha(menu.getSlot(0).getItem());
        if (f == null) {
            g.drawString(font, "Mete aquí un plano", x + 30, y + 22, GRIS, false);
            g.drawString(font, "de construcción escrito", x + 30, y + 32, GRIS, false);
        } else {
            g.drawString(font, CampanaCliente.corta(font, menu.getSlot(0).getItem().getHoverName().getString(), 146), x + 30, y + 21, CIAN, false);
            g.drawString(font, f.x() + "x" + f.y() + "x" + f.z() + ", " + f.bloques() + " bloques", x + 30, y + 31, 0xFFC4CCD4, false);
        }
        boolean hay = f != null;
        boton(g, x + 7, y + 43, 78, c.marcha() ? "Parar" : "Empezar", c.marcha() ? ROJO : VERDE, hay, ConstructoraBlockEntity.EMPEZAR, false, mx, my,
                "Los drones empiezan (o paran) la obra", "En creativo no gastan materiales");
        boton(g, x + 88, y + 43, 82, c.quita() ? "Desmontar" : "Construir", c.quita() ? NARANJA : CIAN, hay, ConstructoraBlockEntity.MODO, false, mx, my,
                "Construir: ponen el edificio del plano", "Desmontar: quitan el que ya está puesto y guardan los bloques");
        casilla(g, x + 7, y + 58, "Quitar lo que estorbe", c.limpia(), ConstructoraBlockEntity.LIMPIAR, mx, my, "Pican los bloques normales que haya en medio", "Nunca tocan cofres ni máquinas");
        casilla(g, x + 118, y + 58, "Ver", c.conHolograma(), ConstructoraBlockEntity.HOLOGRAMA, mx, my, "Enseñar el holograma del edificio");
        String[] n = { "Del", "Atr", "Izq", "Der", "Sub", "Baj" };
        int[] que = { ConstructoraBlockEntity.ADELANTE, ConstructoraBlockEntity.ATRAS, ConstructoraBlockEntity.IZQUIERDA, ConstructoraBlockEntity.DERECHA, ConstructoraBlockEntity.ARRIBA,
                ConstructoraBlockEntity.ABAJO };
        for (int i = 0; i < 6; i++)
            boton(g, x + 7 + i * 22, y + 70, 21, n[i], GRIS, hay, que[i], true, mx, my, "Mover el edificio (ahora: " + c.sitio() + ")", "Con mayúsculas, de 5 en 5");
        boton(g, x + 139, y + 70, 31, "Girar", GRIS, hay, ConstructoraBlockEntity.GIRAR, false, mx, my, "Un cuarto de vuelta");
        g.drawString(font, "Materiales", x + 8, y + ConstructoraMenu.Y_MATERIALES - 11, GRIS, false);
        g.drawString(font, "Inventario", x + 8, y + ConstructoraMenu.Y_MIO - 10, GRIS, false);
        if (mx >= x + 8 && mx < x + 70 && my >= y + ConstructoraMenu.Y_MATERIALES - 12 && my < y + ConstructoraMenu.Y_MATERIALES - 2)
            letrero = textos("También usan los cofres de alrededor (8 bloques)", "y la red de almacenamiento si hay una terminal cerca");
    }

    private static List<Component> textos(String... t) {
        return java.util.Arrays.stream(t).map(s -> (Component) Component.literal(s)).toList();
    }

    private void materiales(GuiGraphics g, ConstructoraBlockEntity c, int x, int y, int w, int h, int mx, int my) {
        // abajo, lo hecho y la energía
        int by = y + h - 36;
        float tanto = c.total() == 0 ? 0 : c.hechos() / (float) c.total();
        g.drawString(font, c.quita() ? "Quedan" : "Hecho", x + 5, by, GRIS, false);
        String s = c.total() == 0 ? "-" : (c.quita() ? c.total() - c.hechos() : c.hechos()) + "/" + c.total();
        g.drawString(font, s, x + w - 5 - font.width(s), by, 0xFFFFFFFF, false);
        barra(g, x + 5, by + 10, w - 10, tanto, c.quita() ? NARANJA : VERDE);
        g.drawString(font, "Energía", x + 5, by + 18, GRIS, false);
        s = String.format("%,d FE", c.getEnergiaGui()).replace(',', '.');
        g.drawString(font, s, x + w - 5 - font.width(s), by + 18, 0xFFFFFFFF, false);
        barra(g, x + 5, by + 28, w - 10, c.getEnergiaGui() / (float) Math.max(1, c.getCapacidadGui()), 0xFFFF6A3C);
        int alto = by - 6 - (y + 14), caben = alto / 18;
        List<Material> l = c.materiales();
        g.drawString(font, "Hace falta", x + 5, y + 4, CIAN, false);
        g.fill(x + 1, by - 5, x + w - 1, by - 4, 0xFF2A333E);
        if (c.planoId().isEmpty() || c.quita() || l.isEmpty()) {
            String t = c.planoId().isEmpty() ? "Sin plano" : c.quita() ? "Nada: se desmonta" : "Nada más";
            g.drawString(font, t, x + 5, y + 18, GRIS, false);
            return;
        }
        if (c.gratis() && c.marcha())
            g.drawString(font, "gratis", x + w - 5 - font.width("gratis"), y + 4, ORO, false);
        bajada = Mth.clamp(bajada, 0, Math.max(0, l.size() - caben));
        for (int i = 0; i < caben && i + bajada < l.size(); i++) {
            Material m = l.get(i + bajada);
            int fy = y + 15 + i * 18;
            boolean ok = m.hay() >= m.faltan();
            g.fill(x + 3, fy, x + w - 6, fy + 17, ok ? 0xFF14241B : 0xFF2A1A18);
            g.renderItem(m.stack(), x + 4, fy);
            String n = Math.min(m.hay(), 99999) + "/" + m.faltan();
            g.drawString(font, CampanaCliente.corta(font, m.stack().getHoverName().getString(), w - 34), x + 23, fy, ok ? 0xFFC4CCD4 : 0xFFFFC0B4, false);
            g.drawString(font, n, x + 23, fy + 9, ok ? VERDE : ROJO, false);
            if (mx >= x + 3 && mx < x + w - 6 && my >= fy && my < fy + 17)
                letrero = List.of(m.stack().getHoverName(), Component.literal("Faltan por poner: " + m.faltan()).withColor(0x9AA4AE),
                        Component.literal("Tienes a mano: " + m.hay()).withColor(ok ? 0x6FD85A : 0xFF6A5A));
        }
        if (l.size() > caben) {
            int t = caben * 18, a = Math.max(8, t * caben / l.size());
            int py = y + 15 + (t - a) * bajada / (l.size() - caben);
            g.fill(x + w - 4, py, x + w - 2, py + a, 0xFF46525E);
        }
    }

    private static void barra(GuiGraphics g, int x, int y, int w, float tanto, int color) {
        g.fill(x - 1, y - 1, x + w + 1, y + 6, 0xFF2A333E);
        g.fill(x, y, x + w, y + 5, 0xFF07090D);
        int l = Math.round(w * Mth.clamp(tanto, 0, 1));
        g.fill(x, y, x + l, y + 5, color);
        g.fill(x, y, x + l, y + 1, 0x60FFFFFF);
    }

    private void boton(GuiGraphics g, int x, int y, int w, String texto, int color, boolean vale, int id, boolean mover, int mx, int my, String... ayuda) {
        boolean sobre = mx >= x && mx < x + w && my >= y && my < y + 13;
        int c = vale ? color : 0xFF55606B;
        g.fill(x, y, x + w, y + 13, 0xFF07090D);
        g.fill(x + 1, y + 1, x + w - 1, y + 12, sobre && vale ? c : 0xFF46525E);
        g.fill(x + 2, y + 2, x + w - 1, y + 12, sobre && vale ? 0xFF33424F : 0xFF222C38);
        g.drawString(font, texto, x + (w - font.width(texto)) / 2, y + 3, sobre && vale ? 0xFFFFFFFF : c, false);
        if (sobre)
            letrero = textos(ayuda);
        if (sobre && clic && vale)
            pulsar(mover && hasShiftDown() ? id + ConstructoraBlockEntity.CINCO : id);
    }

    private void casilla(GuiGraphics g, int x, int y, String texto, boolean puesta, int id, int mx, int my, String... ayuda) {
        boolean sobre = mx >= x && mx < x + 12 + font.width(texto) && my >= y && my < y + 10;
        g.fill(x, y, x + 9, y + 9, sobre ? 0xFFC9D2DA : 0xFF46525E);
        g.fill(x + 1, y + 1, x + 8, y + 8, OSCURO);
        if (puesta)
            g.fill(x + 2, y + 2, x + 7, y + 7, CIAN);
        g.drawString(font, texto, x + 12, y + 1, sobre ? 0xFFFFFFFF : GRIS, false);
        if (sobre) {
            letrero = textos(ayuda);
            if (clic)
                pulsar(id);
        }
    }

    private void pulsar(int id) {
        clic = false;
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1));
        minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id);
    }

    @Override
    public boolean mouseClicked(double x, double y, int b) {
        clic = b == 0;
        return super.mouseClicked(x, y, b);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double lado, double rueda) {
        if (x >= leftPos + LISTA && x < leftPos + imageWidth && y >= topPos && y < topPos + imageHeight) {
            bajada -= (int) Math.signum(rueda);
            return true;
        }
        return super.mouseScrolled(x, y, lado, rueda);
    }
}
