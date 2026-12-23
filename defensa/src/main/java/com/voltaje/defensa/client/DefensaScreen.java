package com.voltaje.defensa.client;

import java.util.ArrayList;
import java.util.List;

import com.voltaje.defensa.VoltajeDefensa;
import com.voltaje.defensa.fabrica.FabricaBlockEntity;
import com.voltaje.defensa.gui.DefensaMenu;
import com.voltaje.defensa.gui.TipoDefensa;
import com.voltaje.defensa.torreta.TorretaBase;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/** La pantalla de las torretas y de la fábrica de munición. */
public class DefensaScreen extends AbstractContainerScreen<DefensaMenu> {

    private static final int BAR_X = 10, BAR_Y = 17, BAR_W = 12, BAR_H = 52;
    /** Dónde está en la imagen la flecha naranja del progreso. */
    private static final int FLECHA_U = 180, FLECHA_V = 0;
    /** Dónde empieza el panel de datos de las torretas. */
    private static final int PANEL_X = 62;

    private final ResourceLocation textura;
    private Button modo, encender;

    public DefensaScreen(DefensaMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        imageWidth = 176;
        imageHeight = 166;
        inventoryLabelY = imageHeight - 94;
        textura = ResourceLocation.fromNamespaceAndPath(VoltajeDefensa.MOD_ID, "textures/gui/" + menu.tipo.nombre + ".png");
    }

    @Override
    protected void init() {
        super.init();
        if (menu.tipo.esTorreta()) {
            modo = boton("", PANEL_X, 57, 62, TorretaBase.BOTON_MODO);
            encender = boton("", PANEL_X + 64, 57, 42, TorretaBase.BOTON_ENCENDER);
        } else {
            boton("<", 28, 17, 12, 0);
            boton(">", 62, 17, 12, 1);
        }
    }

    private Button boton(String texto, int x, int y, int ancho, int id) {
        return addRenderableWidget(Button.builder(Component.literal(texto), b -> {
            if (minecraft != null && minecraft.gameMode != null)
                minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id);
        }).bounds(leftPos + x, topPos + y, ancho, 13).build());
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        if (modo == null)
            return;
        modo.setMessage(Component.literal(menu.getExtra(0) == TorretaBase.EXTRANOS ? "+ Extraños" : "Monstruos"));
        encender.setMessage(Component.literal(menu.getExtra(1) == 1 ? "Apagar" : "Encender"));
    }

    private FabricaBlockEntity.Receta receta() {
        var r = FabricaBlockEntity.Receta.values();
        return r[Math.floorMod(menu.getExtra(0), r.length)];
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mx, int my) {
        super.renderLabels(g, mx, my);
        if (menu.tipo == TipoDefensa.FABRICA) {
            FabricaBlockEntity.Receta r = receta();
            ItemStack s = new ItemStack(r.sale.get(), r.cuantos);
            g.renderItem(s, 43, 16);
            g.renderItemDecorations(font, s, 43, 16);
            // lo que hace falta
            int x = 84;
            for (var m : r.materiales) {
                ItemStack i = new ItemStack(m.item().get(), m.cuantos());
                g.renderItem(i, x, 16);
                g.renderItemDecorations(font, i, x, 16, String.valueOf(m.cuantos()));
                x += 19;
            }
            return;
        }
        int estado = Math.floorMod(menu.getExtra(5), TorretaBase.ESTADOS.length);
        int color = estado == TorretaBase.VIGILANDO ? 0xFF6CFF8C : estado == TorretaBase.DISPARANDO ? 0xFFFF6A4A
                : estado == TorretaBase.SIN_ENERGIA || estado == TorretaBase.SIN_MUNICION ? 0xFFFFC040 : 0xFFFF5050;
        linea(g, TorretaBase.ESTADOS[estado], 20, color);
        linea(g, "Alcance " + menu.getExtra(2) + "  Daño " + texto(menu.getExtra(3)), 31, 0xFFB8C8D8);
        String municion = menu.getExtra(4) < 0 ? "Solo energía"
                : menu.tipo == TipoDefensa.LANZALLAMAS ? "Combustible " + menu.getTanque() / 10 + "%" : "Disparos " + menu.getExtra(4);
        linea(g, municion, 42, 0xFFB8C8D8);
    }

    /** Una línea del panel de datos; si no cabe, con la letra un poco más pequeña. */
    private void linea(GuiGraphics g, String texto, int y, int color) {
        float k = Math.min(1, 100f / font.width(texto));
        g.pose().pushPose();
        g.pose().translate(PANEL_X + 4, y + 4 * (1 - k), 0);
        g.pose().scale(k, k, 1);
        g.drawString(font, texto, 0, 0, color, false);
        g.pose().popPose();
    }

    /** 35 -> "3.5"; 40 -> "4" */
    private static String texto(int decimas) {
        return decimas % 10 == 0 ? String.valueOf(decimas / 10) : decimas / 10 + "." + decimas % 10;
    }

    @Override
    protected void renderBg(GuiGraphics g, float pt, int mx, int my) {
        g.blit(textura, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        int h = (int) ((long) menu.getEnergia() * BAR_H / Math.max(1, menu.getCapacidad()));
        if (h > 0) {
            int x = leftPos + BAR_X + 1, y = topPos + BAR_Y + 1 + BAR_H - h;
            g.fill(x, y, x + BAR_W - 2, topPos + BAR_Y + 1 + BAR_H, 0xFFD43A1E);
            g.fill(x, y, x + 3, topPos + BAR_Y + 1 + BAR_H, 0xFFFF7B4A);
        }
        int[] tq = menu.tipo.tanque();
        if (tq != null && menu.getTanque() > 0) {
            int th = menu.getTanque() * (tq[3] - 2) / 1000;
            int x = leftPos + tq[0] + 1, yb = topPos + tq[1] + tq[3] - 1;
            g.fill(x, yb - th, x + tq[2] - 2, yb, 0xFFC87A1E);
            g.fill(x, yb - th, x + 3, yb, 0xFFFFC060);
        }
        if (menu.tipo.flechaX >= 0 && menu.getProgresoMax() > 0) {
            int w = Math.min(22, (int) ((long) menu.getProgreso() * 22 / menu.getProgresoMax()));
            if (w > 0)
                g.blit(textura, leftPos + menu.tipo.flechaX, topPos + menu.tipo.flechaY, FLECHA_U, FLECHA_V, w, 17);
        }
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        super.render(g, mx, my, pt);
        renderTooltip(g, mx, my);
        int x = mx - leftPos, y = my - topPos;
        if (dentro(x, y, BAR_X, BAR_Y, BAR_W, BAR_H + 2))
            g.renderTooltip(font, Component.literal(menu.getEnergia() + " / " + menu.getCapacidad() + " FE"), mx, my);
        int[] tq = menu.tipo.tanque();
        if (tq != null && dentro(x, y, tq[0], tq[1], tq[2], tq[3]))
            g.renderTooltip(font, List.of(Component.literal("Combustible: " + menu.getTanque() * 8 + " / 8000 mB"),
                    Component.literal("Biocombustible o gasolina (quema más)")), java.util.Optional.empty(), mx, my);
        if (menu.tipo == TipoDefensa.FABRICA) {
            FabricaBlockEntity.Receta r = receta();
            if (dentro(x, y, 42, 15, 18, 18))
                g.renderTooltip(font, new ItemStack(r.sale.get()), mx, my);
            for (int i = 0; i < r.materiales.size(); i++)
                if (dentro(x, y, 83 + i * 19, 15, 18, 18))
                    g.renderTooltip(font, new ItemStack(r.materiales.get(i).item().get()), mx, my);
            return;
        }
        if (modo != null && modo.isHovered())
            g.renderTooltip(font, List.of(Component.literal(menu.getExtra(0) == TorretaBase.EXTRANOS
                    ? "Dispara a los monstruos y a los jugadores que no son de tu equipo" : "Dispara solo a los monstruos"),
                    Component.literal("Clic para cambiar")), java.util.Optional.empty(), mx, my);
        else if (dentro(x, y, PANEL_X, 17, 106, 36))
            g.renderTooltip(font, mejoras(), java.util.Optional.empty(), mx, my);
    }

    private List<Component> mejoras() {
        List<Component> l = new ArrayList<>();
        int m = menu.getExtra(6) & 0xFFFF;
        l.add(Component.literal("Mejoras puestas:"));
        l.add(Component.literal("  Velocidad (cadencia): " + (m & 15)));
        l.add(Component.literal("  Área (alcance): " + (m >> 4 & 15)));
        l.add(Component.literal("  Eficiencia: " + (m >> 8 & 15)));
        l.add(Component.literal("  Daño: " + menu.getExtra(7)));
        l.add(Component.literal("Clic derecho en la torreta con una mejora para ponerla"));
        return l;
    }

    private static boolean dentro(int x, int y, int x0, int y0, int w, int h) {
        return x >= x0 && x < x0 + w && y >= y0 && y < y0 + h;
    }
}
