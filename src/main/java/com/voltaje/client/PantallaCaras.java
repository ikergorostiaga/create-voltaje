package com.voltaje.client;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import com.voltaje.Direcciones;
import com.voltaje.caras.CambiarCaraPayload;
import com.voltaje.caras.ConCaras;
import com.voltaje.caras.RolCara;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Pantalla para elegir por qué cara entra y sale cada cosa.
 * Enseña el bloque "desplegado" como un dado, visto desde donde está el jugador:
 * la cara del centro es la que te mira a ti. Al elegir la salida el bloque gira.
 */
public class PantallaCaras extends Screen {

    private static final int W = 220, H = 196;
    private static final int GX = 9, GY = 20, CW = 48, CH = 32, PX = 51, PY = 35;

    private record Celda(String nombre, Direction dir, int col, int fila) {
    }

    private final BlockPos pos;
    private final List<Celda> celdas = new ArrayList<>();
    private int left, top;

    /** Abre la pantalla (solo en el juego, nunca en el servidor). */
    public static void abrir(BlockPos pos) {
        Minecraft.getInstance().setScreen(new PantallaCaras(pos));
    }

    /** Desde la pantalla de la batería: primero se cierra la otra. */
    public static void abrirDesdeMenu(BlockPos pos) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null)
            mc.player.closeContainer();
        mc.setScreen(new PantallaCaras(pos));
    }

    private PantallaCaras(BlockPos pos) {
        super(Component.literal("Caras"));
        this.pos = pos;
        Player p = Minecraft.getInstance().player;
        Direction mira = p != null ? p.getDirection() : Direction.NORTH;
        celdas.add(new Celda("Arriba", Direction.UP, 1, 0));
        celdas.add(new Celda("Izquierda", mira.getCounterClockWise(), 0, 1));
        celdas.add(new Celda("Delante", mira.getOpposite(), 1, 1));
        celdas.add(new Celda("Derecha", mira.getClockWise(), 2, 1));
        celdas.add(new Celda("Detrás", mira, 3, 1));
        celdas.add(new Celda("Abajo", Direction.DOWN, 1, 2));
    }

    @Override
    protected void init() {
        left = (width - W) / 2;
        top = (height - H) / 2;
        addRenderableWidget(Button.builder(Component.literal("Hecho"), b -> onClose())
                .bounds(left + GX + 3 * PX, top + GY + 2 * PY + 7, CW, 18).build());
    }

    private BlockState estado() {
        return minecraft != null && minecraft.level != null ? minecraft.level.getBlockState(pos) : null;
    }

    @Override
    public void tick() {
        BlockState st = estado();
        Player p = minecraft != null ? minecraft.player : null;
        if (st == null || !(st.getBlock() instanceof ConCaras) || p == null
                || p.distanceToSqr(Vec3.atCenterOf(pos)) > 64)
            onClose();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(g, mouseX, mouseY, partialTick);
        // Panel gris como el de las demás pantallas
        g.fill(left, top, left + W, top + H, 0xFF000000);
        g.fill(left + 1, top + 1, left + W - 1, top + H - 1, 0xFFC6C6C6);
        g.fill(left + 1, top + 1, left + W - 2, top + 3, 0xFFFFFFFF);
        g.fill(left + 1, top + 1, left + 3, top + H - 2, 0xFFFFFFFF);
        g.fill(left + 3, top + H - 3, left + W - 1, top + H - 1, 0xFF555555);
        g.fill(left + W - 3, top + 3, left + W - 1, top + H - 1, 0xFF555555);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        BlockState st = estado();
        if (st == null || !(st.getBlock() instanceof ConCaras bloque))
            return;

        g.drawString(font, Component.literal("Caras: ").append(st.getBlock().getName()), left + 8, top + 7, 0xFF404040, false);

        // El bloque, arriba a la izquierda, para saber qué estás tocando
        g.pose().pushPose();
        g.pose().translate(left + GX + 12, top + GY + 4, 0);
        g.pose().scale(1.5f, 1.5f, 1f);
        g.renderItem(new ItemStack(st.getBlock()), 0, 0);
        g.pose().popPose();

        Celda encima = null;
        Set<RolCara> usados = new LinkedHashSet<>();
        for (Celda c : celdas) {
            int x = left + GX + c.col() * PX, y = top + GY + c.fila() * PY;
            RolCara rol = bloque.rol(minecraft.level, pos, st, c.dir());
            usados.add(rol);
            boolean hover = mouseX >= x && mouseX < x + CW && mouseY >= y && mouseY < y + CH;
            if (hover)
                encima = c;
            g.fill(x, y, x + CW, y + CH, 0xFF373737);
            g.fill(x + 1, y + 1, x + CW - 1, y + CH - 1, rol.color);
            g.fill(x + 1, y + 1, x + CW - 1, y + 2, mezclar(rol.color, 0xFFFFFFFF));
            g.fill(x + 1, y + CH - 2, x + CW - 1, y + CH - 1, mezclar(rol.color, 0xFF000000));
            if (hover)
                g.renderOutline(x - 1, y - 1, CW + 2, CH + 2, 0xFFFFFFFF);

            g.pose().pushPose();
            g.pose().translate(x + CW / 2f, y + 4, 0);
            g.pose().scale(0.75f, 0.75f, 1f);
            g.drawString(font, c.nombre(), -font.width(c.nombre()) / 2, 0, 0xFF1E1E1E, false);
            g.pose().popPose();

            String t = bloque.texto(rol);
            g.drawString(font, t, x + CW / 2 - font.width(t) / 2, y + 17, 0xFFFFFFFF, true);
        }

        // Leyenda de colores
        int ly = top + GY + 2;
        for (RolCara rol : usados) {
            int lx = left + GX + 2 * PX + 6;
            g.fill(lx, ly, lx + 7, ly + 7, 0xFF373737);
            g.fill(lx + 1, ly + 1, lx + 6, ly + 6, rol.color);
            g.drawString(font, bloque.texto(rol), lx + 11, ly, 0xFF404040, false);
            ly += 10;
        }

        // Explicación y ayuda
        int ty = top + GY + 3 * PY + 4;
        for (FormattedCharSequence line : font.split(Component.literal(bloque.explicacion()), W - 16)) {
            g.drawString(font, line, left + 8, ty, 0xFF404040, false);
            ty += 10;
        }
        String ayuda = bloque.caraPorCara()
                ? "Haz clic en una cara para cambiar lo que hace (clic derecho: al revés)."
                : bloque.entradaUnica()
                ? "Clic izquierdo: poner la salida. Clic derecho: poner la entrada."
                : "Haz clic en una cara para poner ahí la salida.";
        ty += 2;
        for (FormattedCharSequence line : font.split(Component.literal(ayuda), W - 16)) {
            g.drawString(font, line, left + 8, ty, 0xFF6B6B6B, false);
            ty += 10;
        }

        if (encima != null) {
            RolCara rol = bloque.rol(minecraft.level, pos, st, encima.dir());
            g.renderComponentTooltip(font, List.of(
                    Component.literal(encima.nombre() + " (" + Direcciones.nombre(encima.dir()) + ")"),
                    Component.literal(bloque.texto(rol)).withColor(rol.color & 0xFFFFFF)), mouseX, mouseY);
        }
    }

    private static int mezclar(int a, int b) {
        int r = (((a >> 16) & 0xFF) + ((b >> 16) & 0xFF)) / 2;
        int gr = (((a >> 8) & 0xFF) + ((b >> 8) & 0xFF)) / 2;
        int bl = ((a & 0xFF) + (b & 0xFF)) / 2;
        return 0xFF000000 | (r << 16) | (gr << 8) | bl;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (super.mouseClicked(mouseX, mouseY, button))
            return true;
        if (button != 0 && button != 1)
            return false;
        for (Celda c : celdas) {
            int x = left + GX + c.col() * PX, y = top + GY + c.fila() * PY;
            if (mouseX >= x && mouseX < x + CW && mouseY >= y && mouseY < y + CH) {
                PacketDistributor.sendToServer(new CambiarCaraPayload(pos, c.dir(), button == 1));
                if (minecraft != null)
                    minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0f));
                return true;
            }
        }
        return false;
    }
}
