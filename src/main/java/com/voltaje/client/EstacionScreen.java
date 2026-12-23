package com.voltaje.client;

import com.voltaje.viaje.EstacionPayload;
import com.voltaje.viaje.EstacionTuboBlockEntity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.network.PacketDistributor;

/** La lista de destinos de una estación de tubos. Arriba se le cambia el nombre. */
public class EstacionScreen extends Screen {

    private static final int W = 216, H = 178, FILAS = 6, ALTO = 20, Y0 = 48;
    private static final int FONDO = 0xF0161B22, ACERO = 0xFF8C98A6, SOMBRA = 0xFF3A424C, CIAN = 0xFF4FD8E8, GRIS = 0xFF9AA4AE;

    private final EstacionPayload datos;
    private EditBox nombre;
    private int primera = 0;

    public EstacionScreen(EstacionPayload datos) {
        super(Component.literal("Estación de tubos"));
        this.datos = datos;
    }

    public static void abrir(EstacionPayload datos) {
        Minecraft.getInstance().setScreen(new EstacionScreen(datos));
    }

    private int x0() {
        return (width - W) / 2;
    }

    private int y0() {
        return (height - H) / 2;
    }

    @Override
    protected void init() {
        String antes = nombre != null ? nombre.getValue() : datos.nombre();
        nombre = new EditBox(font, x0() + 30, y0() + 12, W - 60, 12, Component.literal("Nombre"));
        nombre.setBordered(false);
        nombre.setMaxLength(EstacionTuboBlockEntity.MAX_NOMBRE);
        nombre.setTextColor(0xFFFFFFFF);
        nombre.setValue(antes);
        addRenderableWidget(nombre);
    }

    /** La fila que hay debajo del ratón, o -1. */
    private int fila(double mx, double my) {
        int f = Mth.floor((my - y0() - Y0) / ALTO);
        return mx >= x0() + 10 && mx < x0() + W - 10 && f >= 0 && f < FILAS && f + primera < datos.destinos().size() ? f + primera : -1;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float pt) {
        super.renderBackground(g, mx, my, pt);
        int x = x0(), y = y0();
        // marco de acero y panel oscuro
        g.fill(x - 3, y - 3, x + W + 3, y + H + 3, 0xFF20262D);
        g.fill(x - 2, y - 2, x + W + 2, y + H + 2, ACERO);
        g.fill(x, y, x + W + 2, y + H + 2, SOMBRA);
        g.fill(x, y, x + W, y + H, FONDO);
        for (int[] e : new int[][] { { 2, 2 }, { W - 5, 2 }, { 2, H - 5 }, { W - 5, H - 5 } })
            g.fill(x + e[0], y + e[1], x + e[0] + 3, y + e[1] + 3, ACERO);
        g.fill(x + 10, y + 7, x + W - 10, y + 27, 0xFF0B0F14);
        g.fill(x + 10, y + 26, x + W - 10, y + 27, CIAN);
        // la compuerta redonda, junto al nombre
        g.fill(x + 15, y + 12, x + 23, y + 22, CIAN);
        g.fill(x + 14, y + 13, x + 24, y + 21, CIAN);
        g.fill(x + 16, y + 14, x + 22, y + 20, 0xFF0B0F14);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        super.render(g, mx, my, pt);
        int x = x0(), y = y0(), sobre = fila(mx, my);
        g.drawString(font, "¿A dónde vamos?", x + 12, y + 34, GRIS, false);
        String fe = String.format("%,d FE", datos.energia()).replace(',', '.');
        g.drawString(font, fe, x + W - 12 - font.width(fe), y + 34, datos.energia() >= EstacionTuboBlockEntity.MINIMO ? CIAN : 0xFFFF6A5A, false);
        if (datos.destinos().isEmpty()) {
            g.drawWordWrap(font, Component.literal("Desde aquí no se llega a ninguna estación. Une esta con otra usando tubos para viajar."), x + 14, y + Y0 + 8, W - 28, GRIS);
            return;
        }
        for (int i = 0; i < FILAS && i + primera < datos.destinos().size(); i++) {
            EstacionPayload.Linea d = datos.destinos().get(i + primera);
            int fy = y + Y0 + i * ALTO;
            boolean puede = datos.energia() >= EstacionTuboBlockEntity.coste(d.bloques()) || minecraft.player.isCreative();
            g.fill(x + 10, fy, x + W - 10, fy + ALTO - 2, i + primera == sobre ? 0xFF24505C : 0xFF222A33);
            g.fill(x + 10, fy, x + 12, fy + ALTO - 2, puede ? CIAN : 0xFFFF6A5A);
            g.drawString(font, d.nombre(), x + 18, fy + 5, 0xFFFFFFFF, false);
            String t = d.bloques() + " bloques";
            g.drawString(font, t, x + W - 16 - font.width(t), fy + 5, GRIS, false);
        }
        if (datos.destinos().size() > FILAS) {
            int alto = FILAS * ALTO - 2, barra = alto * FILAS / datos.destinos().size(), sitio = (alto - barra) * primera / (datos.destinos().size() - FILAS);
            g.fill(x + W - 7, y + Y0, x + W - 4, y + Y0 + alto, 0xFF0B0F14);
            g.fill(x + W - 7, y + Y0 + sitio, x + W - 4, y + Y0 + sitio + barra, ACERO);
        }
        if (sobre >= 0)
            g.renderTooltip(font, Component.literal("Gasta " + EstacionTuboBlockEntity.coste(datos.destinos().get(sobre).bloques()) + " FE"), mx, my);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int boton) {
        int f = fila(mx, my);
        if (f >= 0) {
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1));
            enviar(datos.destinos().get(f).pos());
            super.onClose();
            return true;
        }
        return super.mouseClicked(mx, my, boton);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double dx, double dy) {
        primera = Mth.clamp(primera - (int) Math.signum(dy), 0, Math.max(0, datos.destinos().size() - FILAS));
        return true;
    }

    private void enviar(net.minecraft.core.BlockPos destino) {
        PacketDistributor.sendToServer(new EstacionPayload.Accion(datos.pos(), nombre.getValue(), destino));
    }

    @Override
    public void onClose() {
        if (!nombre.getValue().equals(datos.nombre()))
            enviar(datos.pos());
        super.onClose();
    }

    @Override
    public boolean keyPressed(int tecla, int scan, int mods) {
        if (tecla == 257 || tecla == 335) { // Enter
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
