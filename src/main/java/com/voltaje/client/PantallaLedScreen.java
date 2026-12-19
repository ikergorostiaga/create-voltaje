package com.voltaje.client;

import com.voltaje.pantalla.PantallaLedBlockEntity;
import com.voltaje.pantalla.PantallaLedPayload;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.DyeColor;
import net.neoforged.neoforge.network.PacketDistributor;

/** Para escribir lo que sale en la pantalla LED: el texto, uno de los 16 colores y si se desliza. */
public class PantallaLedScreen extends Screen {

    private static final int W = 220, H = 128;
    private final BlockPos pos;
    private EditBox caja;
    private int color;
    private int velocidad;

    public PantallaLedScreen(BlockPos pos, PantallaLedBlockEntity be) {
        super(Component.literal("Pantalla LED"));
        this.pos = pos;
        this.color = be.getColor();
        this.velocidad = be.getVelocidad();
        this.inicial = be.getTexto();
    }

    private final String inicial;

    public static void abrir(BlockPos pos) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null && mc.level.getBlockEntity(pos) instanceof PantallaLedBlockEntity be)
            mc.setScreen(new PantallaLedScreen(pos, be));
    }

    @Override
    protected void init() {
        int x0 = (width - W) / 2, y0 = (height - H) / 2;
        String antes = caja != null ? caja.getValue() : inicial;
        caja = new EditBox(font, x0 + 10, y0 + 24, W - 20, 18, Component.literal("Texto"));
        caja.setMaxLength(PantallaLedBlockEntity.MAX_TEXTO);
        caja.setValue(antes);
        caja.setTextColor(0xFF000000 | color);
        addRenderableWidget(caja);
        setInitialFocus(caja);
        addRenderableWidget(Button.builder(textoVel(), b -> {
            velocidad = (velocidad + 1) % 4;
            b.setMessage(textoVel());
        }).bounds(x0 + 10, y0 + 98, 110, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Listo"), b -> guardar())
                .bounds(x0 + W - 90, y0 + 98, 80, 20).build());
    }

    private Component textoVel() {
        return Component.literal("Movimiento: " + PantallaLedBlockEntity.VELOCIDADES[velocidad]);
    }

    private void guardar() {
        PacketDistributor.sendToServer(new PantallaLedPayload(pos, caja.getValue(), color, velocidad));
        onClose();
    }

    private int muestraX(int i) {
        return (width - W) / 2 + 10 + (i % 8) * 25;
    }

    private int muestraY(int i) {
        return (height - H) / 2 + 52 + (i / 8) * 20;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        DyeColor[] colores = DyeColor.values();
        for (int i = 0; i < colores.length; i++) {
            int x = muestraX(i), y = muestraY(i);
            if (mx >= x && mx < x + 22 && my >= y && my < y + 16) {
                color = colores[i].getTextColor();
                caja.setTextColor(0xFF000000 | color);
                return true;
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (key == 257 || key == 335) { // Enter
            guardar();
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        super.render(g, mx, my, pt);
        int x0 = (width - W) / 2, y0 = (height - H) / 2;
        g.drawCenteredString(font, title, width / 2, y0 + 8, 0xFFFFFF);
        DyeColor[] colores = DyeColor.values();
        for (int i = 0; i < colores.length; i++) {
            int x = muestraX(i), y = muestraY(i);
            int c = 0xFF000000 | colores[i].getTextColor();
            boolean elegido = colores[i].getTextColor() == color;
            g.fill(x - 1, y - 1, x + 23, y + 17, elegido ? 0xFFFFFFFF : 0xFF202020);
            g.fill(x + 1, y + 1, x + 21, y + 15, c);
        }
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float pt) {
        super.renderBackground(g, mx, my, pt);
        int x0 = (width - W) / 2, y0 = (height - H) / 2;
        g.fill(x0, y0, x0 + W, y0 + H, 0xE0101418);
        g.fill(x0, y0, x0 + W, y0 + 1, 0xFF5A6472);
        g.fill(x0, y0 + H - 1, x0 + W, y0 + H, 0xFF5A6472);
        g.fill(x0, y0, x0 + 1, y0 + H, 0xFF5A6472);
        g.fill(x0 + W - 1, y0, x0 + W, y0 + H, 0xFF5A6472);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
