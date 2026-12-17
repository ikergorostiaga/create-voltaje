package com.voltaje.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.voltaje.Voltaje;
import com.voltaje.almacen.AlmacenBlockEntity;
import com.voltaje.almacen.AlmacenMenu;
import com.voltaje.almacen.AlmacenPayload;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Pantalla del almacén: rejilla con todo lo guardado, buscador arriba y la rueda del ratón para bajar.
 * Clic izquierdo: coger un montón. Clic derecho: coger uno. Mayúsculas + clic: a tu inventario.
 * Con algo en el ratón, clic en la rejilla: guardarlo.
 */
public class AlmacenScreen extends AbstractContainerScreen<AlmacenMenu> {

    private static final ResourceLocation FONDO = ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "textures/gui/almacen.png");
    private static final int COLS = 9, FILAS = 6, GX = 8, GY = 18;

    private EditBox buscador;
    private int scroll = 0;
    private final List<AlmacenBlockEntity.Hueco> visibles = new ArrayList<>();

    public AlmacenScreen(AlmacenMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        imageWidth = 194;
        imageHeight = 222;
        inventoryLabelY = imageHeight - 94;
    }

    @Override
    protected void init() {
        super.init();
        buscador = new EditBox(font, leftPos + 99, topPos + 5, 86, 10, Component.literal("Buscar"));
        buscador.setBordered(false);
        buscador.setMaxLength(40);
        buscador.setTextColor(0xFFFFFF);
        buscador.setHint(Component.literal("Buscar..."));
        addRenderableWidget(buscador);
    }

    private void actualizar() {
        visibles.clear();
        AlmacenBlockEntity a = menu.almacen();
        if (a == null)
            return;
        String q = buscador == null ? "" : buscador.getValue().trim().toLowerCase(Locale.ROOT);
        for (AlmacenBlockEntity.Hueco h : a.contenido())
            if (q.isEmpty() || h.tipo.getHoverName().getString().toLowerCase(Locale.ROOT).contains(q))
                visibles.add(h);
        visibles.sort((x, y) -> Integer.compare(y.cantidad, x.cantidad));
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

    /** Qué hueco de la rejilla está debajo del ratón (-1 si ninguno). */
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
            AlmacenBlockEntity.Hueco hu = visibles.get(idx);
            List<Component> lineas = new ArrayList<>(getTooltipFromContainerItem(hu.tipo));
            lineas.add(Component.literal("Guardados: " + hu.cantidad).withStyle(net.minecraft.ChatFormatting.GRAY));
            g.renderComponentTooltip(font, lineas, mouseX, mouseY);
        } else {
            renderTooltip(g, mouseX, mouseY);
        }
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        g.blit(FONDO, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        AlmacenBlockEntity a = menu.almacen();
        for (int i = 0; i < COLS * FILAS; i++) {
            int idx = i + scroll * COLS;
            if (idx >= visibles.size())
                break;
            AlmacenBlockEntity.Hueco h = visibles.get(idx);
            int x = leftPos + GX + (i % COLS) * 18 + 1, y = topPos + GY + (i / COLS) * 18 + 1;
            g.renderItem(h.tipo, x, y);
            String n = corto(h.cantidad);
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
        if (a != null && !a.encendido())
            g.drawCenteredString(font, "Sin energía", leftPos + GX + COLS * 9, topPos + GY + FILAS * 9 - 4, 0xFF5555);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(font, title, titleLabelX, titleLabelY, 0x404040, false);
        g.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, 0x404040, false);
        AlmacenBlockEntity a = menu.almacen();
        if (a != null) {
            String t = a.contenido().size() + "/" + AlmacenBlockEntity.tipos();
            g.drawString(font, t, 168 - font.width(t), inventoryLabelY, 0x606060, false);
        }
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        int h = huecoEn(mx, my);
        if (h >= 0) {
            if (!menu.getCarried().isEmpty()) {
                enviar(ItemStack.EMPTY, AlmacenPayload.METER);
                return true;
            }
            int idx = h + scroll * COLS;
            if (idx < visibles.size()) {
                ItemStack tipo = visibles.get(idx).tipo.copyWithCount(1);
                int modo = Screen.hasShiftDown() ? AlmacenPayload.AL_INVENTARIO
                        : button == 1 ? AlmacenPayload.COGER_UNO : AlmacenPayload.COGER;
                enviar(tipo, modo);
            }
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    private void enviar(ItemStack tipo, int modo) {
        PacketDistributor.sendToServer(new AlmacenPayload(menu.pos, tipo, modo));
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
