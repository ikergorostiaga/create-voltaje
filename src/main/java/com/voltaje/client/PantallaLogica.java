package com.voltaje.client;

import com.voltaje.logica.LogicaBlockEntity;
import com.voltaje.logica.LogicaBlockEntity.Medida;
import com.voltaje.logica.LogicaBlockEntity.Regla;
import com.voltaje.logica.LogicaPayload;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * La pantalla del controlador lógico: cuatro reglas del tipo "si Energía < 20 %, da 15 de redstone".
 * Cada botón manda el cambio al servidor; lo que se ve sale del bloque, que el servidor mantiene al día.
 */
public class PantallaLogica extends Screen {

    private static final int W = 256, H = 196;
    private static final int FILA0 = 62, ALTO_FILA = 24;

    private final BlockPos pos;
    private int left, top;

    public static void abrir(BlockPos pos) {
        Minecraft.getInstance().setScreen(new PantallaLogica(pos));
    }

    private PantallaLogica(BlockPos pos) {
        super(Component.literal("Controlador lógico"));
        this.pos = pos;
    }

    private LogicaBlockEntity be() {
        return minecraft != null && minecraft.level != null && minecraft.level.getBlockEntity(pos) instanceof LogicaBlockEntity b ? b : null;
    }

    private void mandar(int regla, int campo, int valor) {
        PacketDistributor.sendToServer(new LogicaPayload(pos, regla, campo, valor));
    }

    @Override
    protected void init() {
        left = (width - W) / 2;
        top = (height - H) / 2;
        for (int i = 0; i < LogicaBlockEntity.REGLAS; i++) {
            final int r = i;
            int y = top + FILA0 + i * ALTO_FILA;
            // Encender / apagar la regla
            addRenderableWidget(Button.builder(Component.literal(""), b -> {
                LogicaBlockEntity be = be();
                if (be != null)
                    mandar(r, 0, be.reglas[r].activa ? 0 : 1);
            }).bounds(left + 8, y, 20, 18).build());
            // Qué se mide
            addRenderableWidget(Button.builder(Component.literal(""), b -> {
                LogicaBlockEntity be = be();
                if (be != null)
                    mandar(r, 1, be.reglas[r].medida + (hasShiftDown() ? -1 : 1));
            }).bounds(left + 32, y, 62, 18).build());
            // Menor o mayor
            addRenderableWidget(Button.builder(Component.literal(""), b -> {
                LogicaBlockEntity be = be();
                if (be != null)
                    mandar(r, 2, be.reglas[r].mayor ? 0 : 1);
            }).bounds(left + 98, y, 18, 18).build());
            // Valor: - y +
            addRenderableWidget(Button.builder(Component.literal("-"), b -> sumar(r, 3, -1)).bounds(left + 120, y, 14, 18).build());
            addRenderableWidget(Button.builder(Component.literal("+"), b -> sumar(r, 3, 1)).bounds(left + 168, y, 14, 18).build());
            // Fuerza de la señal: - y +
            addRenderableWidget(Button.builder(Component.literal("-"), b -> sumar(r, 4, -1)).bounds(left + 200, y, 14, 18).build());
            addRenderableWidget(Button.builder(Component.literal("+"), b -> sumar(r, 4, 1)).bounds(left + 234, y, 14, 18).build());
        }
        addRenderableWidget(Button.builder(Component.literal("Hecho"), b -> onClose())
                .bounds(left + W / 2 - 30, top + H - 26, 60, 18).build());
    }

    /** Con mayúsculas va de 10 en 10. */
    private void sumar(int r, int campo, int signo) {
        LogicaBlockEntity be = be();
        if (be == null)
            return;
        Regla regla = be.reglas[r];
        int paso = hasShiftDown() ? 10 : (campo == 3 && regla.que() != Medida.REDSTONE ? 5 : 1);
        int actual = campo == 3 ? regla.valor : regla.fuerza;
        mandar(r, campo, actual + signo * paso);
    }

    @Override
    public void tick() {
        Player p = minecraft != null ? minecraft.player : null;
        if (be() == null || p == null || p.distanceToSqr(Vec3.atCenterOf(pos)) > 64)
            onClose();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(g, mouseX, mouseY, partialTick);
        g.fill(left, top, left + W, top + H, 0xFF000000);
        g.fill(left + 1, top + 1, left + W - 1, top + H - 1, 0xFFC6C6C6);
        g.fill(left + 1, top + 1, left + W - 2, top + 3, 0xFFFFFFFF);
        g.fill(left + 1, top + 1, left + 3, top + H - 2, 0xFFFFFFFF);
        g.fill(left + 3, top + H - 3, left + W - 1, top + H - 1, 0xFF555555);
        g.fill(left + W - 3, top + 3, left + W - 1, top + H - 1, 0xFF555555);
        // Panel oscuro con las lecturas, como una pantallita
        g.fill(left + 7, top + 18, left + W - 7, top + 54, 0xFF373737);
        g.fill(left + 8, top + 19, left + W - 8, top + 53, 0xFF10201A);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        LogicaBlockEntity be = be();
        if (be != null)
            actualizarBotones(be);
        super.render(g, mouseX, mouseY, partialTick);
        if (be == null)
            return;
        g.drawString(font, title, left + 8, top + 7, 0xFF404040, false);
        String salida = "Salida: " + be.getSalida();
        g.drawString(font, salida, left + W - 8 - font.width(salida), top + 7, be.getSalida() > 0 ? 0xFFC81E1E : 0xFF404040, false);

        // Lecturas del bloque de detrás
        String mira = be.getMirando().isEmpty() ? "Detrás no hay ningún bloque" : "Mirando: " + be.getMirando();
        g.drawString(font, mira, left + 12, top + 22, 0xFF7CFFB0, false);
        int x = left + 12, y = top + 34;
        for (Medida m : Medida.values()) {
            String t = m.nombre + " " + LogicaBlockEntity.texto(m, be.medidas[m.ordinal()]);
            g.drawString(font, t, x, y, be.medidas[m.ordinal()] < 0 ? 0xFF4E6A5C : 0xFF7CFFB0, false);
            x += font.width(t) + 10;
            if (x > left + W - 60) {
                x = left + 12;
                y += 10;
            }
        }

        // Cabeceras y textos de las reglas
        for (int i = 0; i < LogicaBlockEntity.REGLAS; i++) {
            Regla r = be.reglas[i];
            int fy = top + FILA0 + i * ALTO_FILA;
            String valor = r.que() == Medida.DIA ? (r.valor >= 50 ? "día" : "noche") : r.valor + r.que().unidad;
            int color = r.activa ? 0xFF1E1E1E : 0xFF8A8A8A;
            g.drawString(font, valor, left + 151 - font.width(valor) / 2, fy + 5, color, false);
            g.drawString(font, "→", left + 186, fy + 5, color, false);
            String f = String.valueOf(r.fuerza);
            g.drawString(font, f, left + 224 - font.width(f) / 2, fy + 5, r.activa ? 0xFFC81E1E : 0xFF8A8A8A, false);
            boolean cumple = r.cumple(be.medidas);
            if (cumple) {
                g.fill(left + 4, fy + 2, left + 6, fy + 16, 0xFFFF3030);
            }
        }
        g.drawString(font, "Agachado (Shift): pasos de 10", left + 8, top + H - 40, 0xFF6B6B6B, false);

        if (mouseY >= top + FILA0 && mouseY < top + FILA0 + 4 * ALTO_FILA && mouseX >= left + 98 && mouseX < left + 116)
            g.renderTooltip(font, Component.literal("< menor que, > mayor que"), mouseX, mouseY);
    }

    /** Pone el texto a los botones según cómo está cada regla ahora mismo. */
    private void actualizarBotones(LogicaBlockEntity be) {
        int i = 0;
        for (var w : renderables) {
            if (!(w instanceof Button b))
                continue;
            int regla = i / 7, cual = i % 7;
            i++;
            if (regla >= LogicaBlockEntity.REGLAS)
                break;
            Regla r = be.reglas[regla];
            switch (cual) {
                case 0 -> b.setMessage(Component.literal(r.activa ? "✔" : "✘"));
                case 1 -> b.setMessage(Component.literal(r.que().nombre));
                case 2 -> b.setMessage(Component.literal(r.mayor ? ">" : "<"));
                default -> {
                }
            }
            if (cual != 0)
                b.active = r.activa;
        }
    }
}
