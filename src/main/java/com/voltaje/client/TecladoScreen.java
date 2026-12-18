package com.voltaje.client;

import com.voltaje.seguridad.CodigoPayload;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.neoforged.neoforge.network.PacketDistributor;

/** El teclado de la caja fuerte y la puerta con código: 10 cifras, borrar y aceptar (también con el teclado). */
public class TecladoScreen extends Screen {

    private static final int W = 120, H = 168;
    private final BlockPos pos;
    private final int modo;
    private String codigo = "";

    public TecladoScreen(BlockPos pos, int modo) {
        super(Component.literal(modo == CodigoPayload.NUEVO ? "Nuevo código" : "Código"));
        this.pos = pos;
        this.modo = modo;
    }

    public static void abrir(BlockPos pos, int modo) {
        Minecraft.getInstance().setScreen(new TecladoScreen(pos, modo));
    }

    @Override
    protected void init() {
        int x0 = (width - W) / 2, y0 = (height - H) / 2;
        String[] teclas = { "1", "2", "3", "4", "5", "6", "7", "8", "9", "C", "0", "OK" };
        for (int i = 0; i < teclas.length; i++) {
            String t = teclas[i];
            int c = i % 3, r = i / 3;
            addRenderableWidget(Button.builder(Component.literal(t), b -> pulsar(t))
                    .bounds(x0 + 14 + c * 32, y0 + 52 + r * 26, 28, 22).build());
        }
    }

    private void pulsar(String t) {
        switch (t) {
            case "C" -> codigo = "";
            case "OK" -> aceptar();
            default -> {
                if (codigo.length() < 8)
                    codigo += t;
            }
        }
    }

    private void aceptar() {
        PacketDistributor.sendToServer(new CodigoPayload(pos, codigo, modo));
        onClose();
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (key == 257 || key == 335) { // Enter
            aceptar();
            return true;
        }
        if (key == 259 && !codigo.isEmpty()) { // Borrar
            codigo = codigo.substring(0, codigo.length() - 1);
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }

    @Override
    public boolean charTyped(char c, int mods) {
        if (c >= '0' && c <= '9') {
            if (codigo.length() < 8) {
                codigo += c;
                if (minecraft != null)
                    minecraft.getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.6f));
            }
            return true;
        }
        return super.charTyped(c, mods);
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float pt) {
        super.renderBackground(g, mx, my, pt);
        int x0 = (width - W) / 2, y0 = (height - H) / 2;
        g.fill(x0, y0, x0 + W, y0 + H, 0xFF2A2E35);
        g.fill(x0 + 1, y0 + 1, x0 + W - 1, y0 + 2, 0xFF5A606A);
        g.fill(x0 + 10, y0 + 20, x0 + W - 10, y0 + 44, 0xFF1E3A48);
        g.fill(x0 + 11, y0 + 21, x0 + W - 11, y0 + 43, 0xFF0B1A12);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        super.render(g, mx, my, pt);
        int x0 = (width - W) / 2, y0 = (height - H) / 2;
        g.drawCenteredString(font, title, x0 + W / 2, y0 + 7, modo == CodigoPayload.NUEVO ? 0xFFFFC060 : 0xFFD8E0E8);
        String ver = modo == CodigoPayload.NUEVO ? codigo : "*".repeat(codigo.length());
        if (ver.isEmpty())
            ver = modo == CodigoPayload.NUEVO ? "(vacío = sin código)" : "_";
        int color = codigo.isEmpty() ? 0xFF3F7F4F : 0xFF6CFF8C;
        g.drawCenteredString(font, ver, x0 + W / 2, y0 + 28, color);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
