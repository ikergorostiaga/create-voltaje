package com.voltaje.gui;

import com.voltaje.Voltaje;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

/** Lo que se dibuja en la pantalla: el fondo, la barra de energía y la flecha de progreso. */
public class VoltajeScreen extends AbstractContainerScreen<VoltajeMenu> {

    private static final int BAR_X = 10, BAR_Y = 17, BAR_W = 12, BAR_H = 52;
    /** Dónde están en la imagen la flecha naranja y la llama encendida (herramientas/texturas/gui_progreso.py). */
    private static final int FLECHA_U = 180, FLECHA_V = 0, LLAMA_U = 180, LLAMA_V = 20;
    private final ResourceLocation texture;

    public VoltajeScreen(VoltajeMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
        this.inventoryLabelY = imageHeight - 94;
        this.texture = ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "textures/gui/" + menu.tipo.nombre + ".png");
    }

    @Override
    protected void init() {
        super.init();
        // La batería tiene un botón para elegir por qué cara sale la energía
        if (menu.tipo == TipoGui.BATERIA || menu.tipo == TipoGui.TUBO_FILTRO)
            addRenderableWidget(net.minecraft.client.gui.components.Button.builder(Component.literal("Caras"),
                    b -> com.voltaje.client.PantallaCaras.abrirDesdeMenu(menu.pos))
                    .bounds(leftPos + imageWidth - 50, topPos + 4, 44, 14).build());
        // La mesa de encantar: elegir encantamiento y nivel, y encantar
        if (menu.tipo == TipoGui.ENCANTADORA) {
            boton("<", 58, 18, 12, 0);
            boton(">", 158, 18, 12, 1);
            boton("-", 58, 34, 12, 2);
            boton("+", 158, 34, 12, 3);
            boton("Encantar", 82, 52, 64, 4);
        }
        // La impresora 3D: elegir qué pieza imprime
        if (menu.tipo == TipoGui.IMPRESORA) {
            boton("<", 30, 17, 12, 0);
            boton(">", 66, 17, 12, 1);
        }
    }

    private void boton(String texto, int x, int y, int ancho, int id) {
        addRenderableWidget(net.minecraft.client.gui.components.Button.builder(Component.literal(texto),
                b -> {
                    if (minecraft != null && minecraft.gameMode != null)
                        minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id);
                })
                .bounds(leftPos + x, topPos + y, ancho, 13).build());
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        super.renderLabels(g, mouseX, mouseY);
        if (menu.tipo == TipoGui.IMPRESORA) {
            var p = com.voltaje.impresora.ImpresoraBlockEntity.pieza(menu.getExtra(0));
            net.minecraft.world.item.ItemStack s = p.resultado();
            g.renderItem(s, 46, 16);
            g.renderItemDecorations(font, s, 46, 16);
            g.drawString(font, Component.literal(p.plastico() + " plástico"), 82, 21, 0xFF404040, false);
            return;
        }
        if (menu.tipo != TipoGui.ENCANTADORA || minecraft == null || minecraft.level == null)
            return;
        net.minecraft.world.item.ItemStack stack = menu.getSlot(0).getItem();
        var ops = com.voltaje.encantadora.EncantadoraBlockEntity.opciones(stack, minecraft.level.registryAccess());
        int centro = 58 + (170 - 58) / 2;
        if (ops.isEmpty()) {
            g.drawCenteredString(font, Component.literal(stack.isEmpty() ? "Pon un objeto" : "Nada que poner"), centro, 21, 0xFFAAAAAA);
            return;
        }
        var h = ops.get(Math.floorMod(menu.getExtra(0), ops.size()));
        int nivel = Math.max(1, Math.min(menu.getExtra(1), h.value().getMaxLevel()));
        Component nombre = h.value().description();
        if (font.width(nombre) > 84)
            nombre = Component.literal(font.plainSubstrByWidth(nombre.getString(), 80) + ".");
        g.drawCenteredString(font, nombre, centro, 21, 0xFFC890FF);
        g.drawCenteredString(font, Component.literal("Nivel ").append(Component.translatable("enchantment.level." + nivel)), centro, 37, 0xFFFFFFFF);
        int fe = com.voltaje.encantadora.EncantadoraBlockEntity.coste(nivel);
        g.drawCenteredString(font, Component.literal(String.format("%,d FE · %d lapis", fe, nivel).replace(',', '.')), centro + 6, 68,
                menu.getEnergia() >= fe ? 0xFF55FF55 : 0xFFFF5555);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        g.blit(texture, leftPos, topPos, 0, 0, imageWidth, imageHeight);

        // Barra de energía (de abajo arriba)
        int cap = Math.max(1, menu.getCapacidad());
        int h = (int) ((long) menu.getEnergia() * BAR_H / cap);
        if (h > 0) {
            int x = leftPos + BAR_X + 1, y = topPos + BAR_Y + 1 + BAR_H - h;
            g.fill(x, y, x + BAR_W - 2, topPos + BAR_Y + 1 + BAR_H, 0xFFD43A1E);
            g.fill(x, y, x + 3, topPos + BAR_Y + 1 + BAR_H, 0xFFFF7B4A);
        }

        TipoGui t = menu.tipo;

        // Depósito de líquido (de abajo arriba)
        int[] tq = t.tanque();
        if (tq != null && menu.getTanque() > 0) {
            int th = menu.getTanque() * (tq[3] - 2) / 1000;
            int x = leftPos + tq[0] + 1, yb = topPos + tq[1] + tq[3] - 1;
            g.fill(x, yb - th, x + tq[2] - 2, yb, 0xFFB8C23A);
            g.fill(x, yb - th, x + 3, yb, 0xFFE4EE6A);
        }
        // Flecha de progreso: se va enseñando la flecha naranja (guardada en la propia imagen, en x=180)
        // de izquierda a derecha, con la misma forma que la flecha gris del fondo
        if (t.flechaX >= 0 && menu.getProgresoMax() > 0) {
            int largo = t.largoFlecha();
            int w = Math.min(largo, (int) ((long) menu.getProgreso() * largo / menu.getProgresoMax()));
            if (w > 0)
                g.blit(texture, leftPos + t.flechaX, topPos + t.flechaY, FLECHA_U, FLECHA_V, w, 17);
        }

        // Llama del combustible (se va haciendo pequeña al gastarse, de arriba abajo)
        if (t.llamaX >= 0 && menu.getProgresoMax() > 0 && menu.getProgreso() > 0) {
            int fh = Math.max(1, Math.min(14, (int) ((long) menu.getProgreso() * 14 / menu.getProgresoMax())));
            g.blit(texture, leftPos + t.llamaX, topPos + t.llamaY + 14 - fh, LLAMA_U, LLAMA_V + 14 - fh, 14, fh);
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        renderTooltip(g, mouseX, mouseY);
        int x = mouseX - leftPos, y = mouseY - topPos;
        if (menu.tipo.tieneEnergia() && x >= BAR_X && x < BAR_X + BAR_W && y >= BAR_Y && y < BAR_Y + BAR_H + 2)
            g.renderTooltip(font, Component.literal(menu.getEnergia() + " / " + menu.getCapacidad() + " FE"), mouseX, mouseY);
        if (menu.tipo == TipoGui.IMPRESORA && x >= 45 && x < 63 && y >= 15 && y < 33) {
            net.minecraft.world.item.ItemStack s = com.voltaje.impresora.ImpresoraBlockEntity.pieza(menu.getExtra(0)).resultado();
            if (!s.isEmpty())
                g.renderTooltip(font, s, mouseX, mouseY);
        }
        int[] tq = menu.tipo.tanque();
        if (tq != null && x >= tq[0] && x < tq[0] + tq[2] && y >= tq[1] && y < tq[1] + tq[3])
            g.renderTooltip(font, Component.literal("Biocombustible: " + Math.max(0, menu.getTanque()) * 8 + " / 8000 mB"), mouseX, mouseY);
    }
}
