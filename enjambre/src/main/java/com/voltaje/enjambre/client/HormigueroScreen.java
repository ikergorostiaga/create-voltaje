package com.voltaje.enjambre.client;

import java.util.ArrayList;
import java.util.List;

import com.voltaje.enjambre.base.EdificioBlockEntity;
import com.voltaje.enjambre.base.HormigueroBlockEntity;
import com.voltaje.enjambre.base.HormigueroBlockEntity.Ruta;
import com.voltaje.enjambre.red.Red;
import com.voltaje.enjambre.ser.Cuerpo;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

/** La pantalla del hormiguero: las filas que hay, qué lleva cada una y cómo va. */
public class HormigueroScreen extends PantallaEnjambre {

    private static final int FILAS = 5, ALTO = 21;

    private final BlockPos donde;
    private int ticks = 0, elegida = 0, arriba = 0;

    public HormigueroScreen(BlockPos donde) {
        super(Component.translatable("block.voltaje_enjambre.hormiguero"));
        this.donde = donde;
    }

    private HormigueroBlockEntity casa() {
        return minecraft.level != null && minecraft.level.getBlockEntity(donde) instanceof HormigueroBlockEntity e ? e : null;
    }

    private static String t(String que, Object... a) {
        return Component.translatable("hormiguero.voltaje_enjambre." + que, a).getString();
    }

    @Override
    protected int ancho() {
        return 336;
    }

    @Override
    protected int alto() {
        return 204;
    }

    @Override
    protected String estado() {
        HormigueroBlockEntity e = casa();
        if (e == null)
            return "";
        Component p = e.pega();
        return (p != null ? p : e.informe()).getString();
    }

    @Override
    protected int colorEstado() {
        HormigueroBlockEntity e = casa();
        return e == null ? GRIS : e.pega() != null ? e.listo() ? ROJO : NARANJA : e.trabaja ? VERDE : GRIS;
    }

    @Override
    public void tick() {
        ticks++;
        if (casa() == null || Cuerpo.alien(minecraft.player) == null || !casa().alcance(minecraft.player))
            onClose();
    }

    private void pedir(int que, int dato, ItemStack cosa) {
        pulsar();
        PacketDistributor.sendToServer(new Red.PideBase(donde, que, dato, cosa));
    }

    @Override
    public boolean mouseScrolled(double x, double y, double dx, double dy) {
        HormigueroBlockEntity e = casa();
        arriba = Mth.clamp(arriba - (int) Math.signum(dy), 0, e == null ? 0 : Math.max(0, e.rutas.size() - FILAS));
        return true;
    }

    @Override
    protected void dibujar(GuiGraphics g, int x, int y) {
        HormigueroBlockEntity e = casa();
        if (e == null)
            return;
        int luz = 0xFF000000 | e.color;
        List<Component> cartel = new ArrayList<>();

        // el hormiguero, y cómo marcar otra fila
        int vx = x + 6, vw = 92;
        vitrina(g, vx, y + 22, vw, 96, ticks, e.color);
        float pt = minecraft.getTimer().getGameTimeDeltaPartialTick(false), t = ticks + pt;
        maqueta(g, vx, y + 22, vw, 96, 27, 26, t * 0.012f, ms -> {
            Obras.Obra o = EdificioRenderer.obra(t, Mth.clamp(e.crecido / (float) EdificioBlockEntity.CRECER, 0, 1), e.color);
            o.trabaja = e.ritmo;
            EdificioRenderer.cuerpo(e.que(), g.bufferSource().getBuffer(Celulas.tipo()), ms, LightTexture.FULL_BRIGHT, o);
            EdificioRenderer.luces(ms, g.bufferSource(), o);
        });
        boolean cabe = e.listo() && e.rutas.size() < e.maximo();
        if (boton(g, vx, y + 122, vw, t("nueva"), cabe, luz) && cabe) {
            pedir(HormigueroBlockEntity.FEROMONA, 0, ItemStack.EMPTY);
            onClose();
            return;
        }
        if (boton(g, vx, y + 141, vw, Component.translatable("edificio.voltaje_enjambre." + (e.parado ? "seguir" : "parar")).getString(), e.parado, NARANJA))
            pedir(EdificioBlockEntity.PARAR, 0, ItemStack.EMPTY);
        parrafo(g, Component.translatable("hormiguero.voltaje_enjambre.nota"), vx, y + 161, vw, 0xFF7C8A96);

        // las filas
        int px = x + 104, w = 226;
        elegida = Mth.clamp(elegida, 0, Math.max(0, e.rutas.size() - 1));
        arriba = Mth.clamp(arriba, 0, Math.max(0, e.rutas.size() - FILAS));
        if (e.rutas.isEmpty())
            parrafo(g, Component.translatable("hormiguero.voltaje_enjambre.vacio"), px + 8, y + 50, w - 16, GRIS);
        for (int i = arriba; i < Math.min(e.rutas.size(), arriba + FILAS); i++) {
            Ruta r = e.rutas.get(i);
            int fy = y + 22 + (i - arriba) * ALTO;
            boolean puesta = i == elegida, s = sobre(px, fy, w, ALTO - 2);
            boolean bien = r.activa && r.estado == HormigueroBlockEntity.ANDA;
            int tono = !r.activa ? GRIS : bien ? VERDE : r.estado == HormigueroBlockEntity.VACIO ? 0xFF7C8A96 : ROJO;
            g.fill(px, fy, px + w, fy + ALTO - 2, puesta ? luz : s ? ACERO : 0xFF2A343E);
            g.fill(px + 1, fy + 1, px + w - 1, fy + ALTO - 3, puesta ? 0xFF1E2C38 : OSCURO);
            g.fill(px + 1, fy + 1, px + 3, fy + ALTO - 3, tono);
            g.renderItem(r.muestraDe, px + 6, fy + 1);
            // las hormigas, andando de un icono a otro
            for (int k = 0; k < 7; k++) {
                float q = (k / 7f + (bien ? ticks * 0.012f : 0)) % 1, hx = px + 26 + q * 42;
                Trazo.hexagono(g, hx, fy + 10 + Mth.sin(q * 9) * 1.5f, 1.7f, bien ? k % 3 == 0 ? 0xFFFFFFFF : luz : 0xFF3A4652);
            }
            g.renderItem(r.muestraA, px + 72, fy + 1);
            celda(g, px + 93, fy + 1, r.filtro, 1, false, luz);
            if (r.filtro.isEmpty())
                g.drawCenteredString(font, "*", px + 102, fy + 6, GRIS);
            String ritmo = bien ? t("minuto", e.porMinuto(r)) : t(!r.activa ? "parada" : "estado" + r.estado);
            Trazo.texto(g, font, ritmo, px + 115, fy + 6, Math.min(1, 62f / font.width(ritmo)), tono, false);
            // los botones: darle la vuelta, pararla y borrarla
            String[] b = { "<>", r.activa ? "II" : ">", "x" };
            int[] que = { HormigueroBlockEntity.VUELTA, HormigueroBlockEntity.ACTIVA, HormigueroBlockEntity.QUITAR };
            String[] dice = { "girar", r.activa ? "parar" : "seguir", "quitar" };
            boolean toca = false;
            for (int k = 0; k < 3; k++) {
                int bx = px + 180 + k * 15;
                boolean m = sobre(bx, fy + 3, 13, 13);
                g.fill(bx, fy + 3, bx + 13, fy + 16, m ? k == 2 ? ROJO : ACERO : SOMBRA);
                g.fill(bx + 1, fy + 4, bx + 12, fy + 15, 0xFF222C38);
                g.drawCenteredString(font, b[k], bx + 7, fy + 6, m ? 0xFFFFFFFF : GRIS);
                if (!m)
                    continue;
                toca = true;
                cartel.add(Component.literal(t(dice[k])));
                if (clic)
                    pedir(que[k], i, ItemStack.EMPTY);
            }
            if (toca || !s)
                continue;
            if (sobre(px + 93, fy + 1, 18, 18)) {
                cartel.add(r.filtro.isEmpty() ? Component.literal(t("todo")) : r.filtro.getHoverName());
                cartel.add(Component.literal(t("quitar_filtro")).withStyle(ChatFormatting.GRAY));
                if (otro)
                    pedir(HormigueroBlockEntity.FILTRO, i, ItemStack.EMPTY);
            } else if (mx < px + 24)
                cartel.add(Component.literal(t("de", r.muestraDe.getHoverName().getString(), r.de.getX(), r.de.getY(), r.de.getZ())));
            else if (mx >= px + 70 && mx < px + 92)
                cartel.add(Component.literal(t("a", r.muestraA.getHoverName().getString(), r.a.getX(), r.a.getY(), r.a.getZ())));
            if (clic && !puesta) {
                pulsar();
                elegida = i;
            }
        }
        if (e.rutas.size() > FILAS) {
            int h = FILAS * ALTO - 2, k = h * FILAS / e.rutas.size(), by = y + 22 + (h - k) * arriba / (e.rutas.size() - FILAS);
            g.fill(px + w + 1, by, px + w + 3, by + k, ACERO);
        }

        // qué lleva la elegida: se escoge de lo que se tiene encima
        int iy = y + 130;
        g.drawString(font, t(e.rutas.isEmpty() ? "que_llevan" : "elige", elegida + 1), px, iy, e.rutas.isEmpty() ? GRIS : 0xFFFFFFFF, false);
        var inv = minecraft.player.getInventory().items;
        for (int i = 0; i < 36; i++) {
            int cx = px + 32 + i % 9 * 18, cy = i < 9 ? iy + 56 : iy + 11 + (i / 9 - 1) * 15;
            ItemStack s = inv.get(i);
            boolean m = sobre(cx, cy, 17, 14), esta = !e.rutas.isEmpty() && !s.isEmpty() && ItemStack.isSameItem(s, e.rutas.get(elegida).filtro);
            g.fill(cx, cy, cx + 17, cy + 14, esta ? luz : m ? ACERO : i < 9 ? 0xFF3A4652 : 0xFF2A343E);
            g.fill(cx + 1, cy + 1, cx + 16, cy + 13, OSCURO);
            if (s.isEmpty())
                continue;
            Trazo.objeto(g, s, cx + 2, cy + 1, 12);
            if (m) {
                cartel.add(s.getHoverName());
                if (clic && !e.rutas.isEmpty())
                    pedir(HormigueroBlockEntity.FILTRO, elegida, s.copyWithCount(1));
            }
        }
        if (!cartel.isEmpty())
            g.renderComponentTooltip(font, cartel, mx, my);
    }
}
