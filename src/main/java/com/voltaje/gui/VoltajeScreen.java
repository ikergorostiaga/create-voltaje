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

        // Flecha de progreso
        TipoGui t = menu.tipo;
        if (t.flechaX >= 0 && menu.getProgresoMax() > 0) {
            int w = menu.getProgreso() * 22 / menu.getProgresoMax();
            if (w > 0)
                g.fill(leftPos + t.flechaX, topPos + t.flechaY + 6, leftPos + t.flechaX + w, topPos + t.flechaY + 11,
                        0xFFFFA530);
        }

        // Llama del combustible (se va haciendo pequeña al gastarse)
        if (t.llamaX >= 0 && menu.getProgresoMax() > 0 && menu.getProgreso() > 0) {
            int fh = Math.max(1, menu.getProgreso() * 14 / menu.getProgresoMax());
            int x = leftPos + t.llamaX, y = topPos + t.llamaY + 14 - fh;
            g.fill(x + 2, y, x + 12, topPos + t.llamaY + 14, 0xFFFF8A1E);
            g.fill(x + 5, y + Math.min(fh - 1, 3), x + 9, topPos + t.llamaY + 14, 0xFFFFE070);
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        renderTooltip(g, mouseX, mouseY);
        int x = mouseX - leftPos, y = mouseY - topPos;
        if (menu.tipo.tieneEnergia() && x >= BAR_X && x < BAR_X + BAR_W && y >= BAR_Y && y < BAR_Y + BAR_H + 2)
            g.renderTooltip(font, Component.literal(menu.getEnergia() + " / " + menu.getCapacidad() + " FE"), mouseX, mouseY);
    }
}
