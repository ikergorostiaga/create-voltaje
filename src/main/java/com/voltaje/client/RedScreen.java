package com.voltaje.client;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import com.voltaje.Voltaje;
import com.voltaje.red.RedMenu;
import com.voltaje.red.RedPayload;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Pantalla de la terminal de la red: todo lo que hay en los inventarios conectados, con buscador, orden por cantidad
 * o por nombre, y una mesa de crafteo que coge los ingredientes de la red.
 * Clic izquierdo: coger un montón. Clic derecho: coger uno. Mayúsculas + clic: a tu inventario.
 * Con algo en el ratón, clic en la lista: guardarlo (clic derecho: guardar uno).
 */
public class RedScreen extends AbstractContainerScreen<RedMenu> {

    private static final ResourceLocation FONDO = ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "textures/gui/terminal_red.png");
    private static final int COLS = 9, FILAS = 5, GX = 8, GY = 18;
    /** Dónde está en la imagen la flecha naranja de la mesa de crafteo. */
    private static boolean porNombre = false;

    private EditBox buscador;
    private Button orden;
    private int scroll = 0;
    private int version = -1;
    private String busquedaAntes = "";
    private final List<RedMenu.Entrada> visibles = new ArrayList<>();

    public RedScreen(RedMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        imageWidth = 194;
        imageHeight = 256;
        inventoryLabelY = 10_000; // no se dibuja: no hay sitio
    }

    @Override
    protected void init() {
        super.init();
        buscador = new EditBox(font, leftPos + 99, topPos + 5, 72, 10, Component.literal("Buscar"));
        buscador.setBordered(false);
        buscador.setMaxLength(40);
        buscador.setTextColor(0xFFFFFF);
        buscador.setHint(Component.literal("Buscar..."));
        addRenderableWidget(buscador);
        orden = addRenderableWidget(Button.builder(Component.literal(porNombre ? "A" : "#"), b -> {
            porNombre = !porNombre;
            b.setMessage(Component.literal(porNombre ? "A" : "#"));
            version = -1;
        }).bounds(leftPos + 175, topPos + 3, 14, 12).build());
        orden.setTooltip(Tooltip.create(Component.literal("Ordenar por cantidad (#) o por nombre (A)")));
        Button vaciar = addRenderableWidget(Button.builder(Component.literal("x"),
                b -> PacketDistributor.sendToServer(new RedPayload(ItemStack.EMPTY, RedPayload.VACIAR_MESA)))
                .bounds(leftPos + 10, topPos + 114, 14, 14).build());
        vaciar.setTooltip(Tooltip.create(Component.literal("Devolver la mesa de crafteo a la red")));
    }

    private void actualizar() {
        String q = buscador == null ? "" : buscador.getValue().trim().toLowerCase(Locale.ROOT);
        if (version != menu.version || !q.equals(busquedaAntes)) {
            version = menu.version;
            busquedaAntes = q;
            visibles.clear();
            for (RedMenu.Entrada e : menu.lista)
                if (q.isEmpty() || e.tipo().getHoverName().getString().toLowerCase(Locale.ROOT).contains(q)
                        || (q.startsWith("@") && e.tipo().getItemHolder().getRegisteredName().contains(q.substring(1))))
                    visibles.add(e);
            if (porNombre)
                visibles.sort(Comparator.comparing(e -> e.tipo().getHoverName().getString().toLowerCase(Locale.ROOT)));
            else
                visibles.sort((x, y) -> Integer.compare(y.cantidad(), x.cantidad()));
        }
        int maxScroll = Math.max(0, (visibles.size() + COLS - 1) / COLS - FILAS);
        scroll = Mth.clamp(scroll, 0, maxScroll);
    }

    private static String corto(int n) {
        if (n < 1000)
            return String.valueOf(n);
        if (n < 1_000_000)
            return (n < 10_000 ? String.format(Locale.ROOT, "%.1f", n / 1000f) : String.valueOf(n / 1000)) + "k";
        return String.format(Locale.ROOT, "%.1f", n / 1_000_000f) + "M";
    }

    /** Qué hueco de la lista está debajo del ratón (-1 si ninguno). */
    private int huecoEn(double mx, double my) {
        int x = (int) (mx - leftPos - GX), y = (int) (my - topPos - GY);
        if (x < 0 || y < 0 || x >= COLS * 18 || y >= FILAS * 18)
            return -1;
        return (y / 18) * COLS + (x / 18);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        actualizar();
        super.render(g, mouseX, mouseY, partialTick);
        int h = huecoEn(mouseX, mouseY);
        int idx = h < 0 ? -1 : h + scroll * COLS;
        if (idx >= 0 && idx < visibles.size() && menu.getCarried().isEmpty()) {
            RedMenu.Entrada e = visibles.get(idx);
            List<Component> lineas = new ArrayList<>(getTooltipFromContainerItem(e.tipo()));
            lineas.add(Component.literal("En la red: " + e.cantidad()).withStyle(ChatFormatting.GRAY));
            g.renderComponentTooltip(font, lineas, mouseX, mouseY);
        } else {
            renderTooltip(g, mouseX, mouseY);
        }
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        g.blit(FONDO, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        for (int i = 0; i < COLS * FILAS; i++) {
            int idx = i + scroll * COLS;
            if (idx >= visibles.size())
                break;
            RedMenu.Entrada e = visibles.get(idx);
            int x = leftPos + GX + (i % COLS) * 18 + 1, y = topPos + GY + (i / COLS) * 18 + 1;
            g.renderItem(e.tipo(), x, y);
            String n = corto(e.cantidad());
            g.pose().pushPose();
            g.pose().translate(0, 0, 200);
            g.pose().scale(0.5f, 0.5f, 1f);
            g.drawString(font, n, (x + 16) * 2 - font.width(n), (y + 12) * 2, 0xFFFFFF, true);
            g.pose().popPose();
        }
        int hv = huecoEn(mouseX, mouseY);
        if (hv >= 0) {
            int x = leftPos + GX + (hv % COLS) * 18 + 1, y = topPos + GY + (hv / COLS) * 18 + 1;
            g.fill(x, y, x + 16, y + 16, 0x80FFFFFF);
        }
        // Barra de desplazamiento
        int filas = (visibles.size() + COLS - 1) / COLS;
        if (filas > FILAS) {
            int alto = FILAS * 18;
            int barra = Math.max(8, alto * FILAS / filas);
            int y = topPos + GY + (alto - barra) * scroll / Math.max(1, filas - FILAS);
            g.fill(leftPos + 175, y, leftPos + 187, y + barra, 0xFF373737);
            g.fill(leftPos + 175, y, leftPos + 186, y + barra - 1, 0xFFFFFFFF);
            g.fill(leftPos + 176, y + 1, leftPos + 186, y + barra - 1, 0xFFC6C6C6);
        }
        if (!menu.encendida)
            g.drawCenteredString(font, "Sin energía", leftPos + GX + COLS * 9, topPos + GY + FILAS * 9 - 4, 0xFF5555);
        else if (menu.lista.isEmpty())
            g.drawCenteredString(font, "Conecta cofres con tubos", leftPos + GX + COLS * 9, topPos + GY + FILAS * 9 - 4, 0xAAAAAA);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(font, title, titleLabelX, titleLabelY, 0x404040, false);
        String t = menu.lista.size() + " tipos";
        g.drawString(font, t, 186 - font.width(t), 156, 0x606060, false);
        if (menu.remoto)
            g.drawString(font, "Mando", 150, 118, 0x3A7BD5, false);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        int h = huecoEn(mx, my);
        if (h >= 0) {
            if (!menu.getCarried().isEmpty()) {
                int idx = h + scroll * COLS;
                // Con lo mismo en el ratón y mayúsculas: coger más en vez de guardar
                if (Screen.hasShiftDown() && idx < visibles.size()) {
                    enviar(visibles.get(idx).tipo().copyWithCount(1), button == 1 ? RedPayload.COGER_UNO : RedPayload.COGER);
                    return true;
                }
                enviar(ItemStack.EMPTY, button == 1 ? RedPayload.METER_UNO : RedPayload.METER);
                return true;
            }
            int idx = h + scroll * COLS;
            if (idx < visibles.size()) {
                ItemStack tipo = visibles.get(idx).tipo().copyWithCount(1);
                int modo = Screen.hasShiftDown() ? RedPayload.AL_INVENTARIO
                        : button == 1 ? RedPayload.COGER_UNO : RedPayload.COGER;
                enviar(tipo, modo);
            }
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    private void enviar(ItemStack tipo, int modo) {
        PacketDistributor.sendToServer(new RedPayload(tipo, modo));
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        scroll -= (int) Math.signum(sy);
        actualizar();
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (buscador.isFocused()) {
            if (key == 256) { // Esc
                onClose();
                return true;
            }
            buscador.keyPressed(key, scan, mods);
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }
}
