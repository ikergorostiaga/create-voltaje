package com.voltaje.cocina.client;

import java.util.List;

import com.voltaje.cocina.carta.Plato;
import com.voltaje.cocina.red.Red;
import com.voltaje.cocina.sala.CajaBlockEntity;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.network.PacketDistributor;

/** La pantalla de la caja: las estrellas, la carta, los precios, lo que dice la gente y el dinero. */
public class CajaScreen extends PantallaCocina {

    private static final int APAGADO = 0xFF6C7884, ENERGIA = 0xFFE8503A;
    private static final String[] PRECIOS = { "Baratos", "Normales", "Caros" };

    private final BlockPos pos;

    CajaScreen(BlockPos pos) {
        super(Component.literal("Restaurante"));
        this.pos = pos;
    }

    private CajaBlockEntity caja() {
        return minecraft.level != null && minecraft.level.getBlockEntity(pos) instanceof CajaBlockEntity c ? c : null;
    }

    @Override
    public void tick() {
        if (caja() == null || minecraft.player.distanceToSqr(pos.getCenter()) > 80)
            onClose();
    }

    @Override
    protected int alto() {
        return 236;
    }

    @Override
    protected String estado() {
        CajaBlockEntity c = caja();
        return c == null ? "" : c.enMarcha() ? c.horaPunta() ? "Abierto · ¡Hora punta!" : "Abierto" : c.quiero() ? "Sin energía" : "Cerrado";
    }

    @Override
    protected int colorEstado() {
        CajaBlockEntity c = caja();
        return c != null && c.enMarcha() ? VERDE : NARANJA;
    }

    private void mandar(int campo, int valor) {
        pulsar();
        PacketDistributor.sendToServer(new Red.Ajuste(pos, campo, valor));
    }

    /** Las estrellas, con la última a medias si toca. */
    private void estrellas(GuiGraphics g, int x, int y, float e, int cuantas) {
        for (int i = 0; i < cuantas; i++) {
            g.drawString(font, "☆", x + i * 11, y, 0xFF6C5A30, false);
            int an = Math.round(9 * Math.clamp(e - i, 0f, 1f));
            if (an > 0) {
                g.enableScissor(x + i * 11, y - 2, x + i * 11 + an, y + 10);
                g.drawString(font, "★", x + i * 11, y, 0xFFFFD24A, false);
                g.disableScissor();
            }
        }
    }

    @Override
    protected void dibujar(GuiGraphics g, int x, int y) {
        CajaBlockEntity c = caja();
        if (c == null)
            return;
        barra(g, x + 8, y + 22, W - 16, "Energía", num(c.fe()) + " FE", c.fe() / (float) c.capacidad(), ENERGIA);
        estrellas(g, x + 8, y + 45, c.estrellas(), 5);
        String s = c.sitios() == 0 ? "Pon sillas junto a una mesa" : c.mesas() + (c.mesas() == 1 ? " mesa · " : " mesas · ") + c.sitios() + (c.sitios() == 1 ? " silla" : " sillas");
        g.drawString(font, s, x + W - 8 - font.width(s), y + 45, c.sitios() == 0 ? ROJO : 0xFFFFFFFF, false);
        // la carta
        int n = c.platos().size();
        g.drawString(font, "La carta: " + n + (n == 1 ? " plato" : " platos"), x + 8, y + 60, n == 0 ? ROJO : GRIS, false);
        g.drawString(font, "clic: ponerlo o quitarlo", x + W - 8 - font.width("clic: ponerlo o quitarlo"), y + 60, APAGADO, false);
        ItemStack encima = ItemStack.EMPTY;
        for (int i = 0; i < Plato.TODOS.length; i++) {
            Plato p = Plato.num(i);
            int cx = x + 8 + i % 9 * 21 + (i >= 9 ? 10 : 0), cy = y + 71 + i / 9 * 21;
            boolean si = c.enCarta(p), sobre = mx >= cx && mx < cx + 20 && my >= cy && my < cy + 20;
            g.fill(cx, cy, cx + 20, cy + 20, si ? VERDE : sobre ? ACERO : SOMBRA);
            g.fill(cx + 1, cy + 1, cx + 19, cy + 19, si ? 0xFF1E3A2A : OSCURO);
            ItemStack is = p.hecho(3);
            g.renderItem(is, cx + 2, cy + 2);
            if (!si)
                g.fill(cx + 1, cy + 1, cx + 19, cy + 19, 200, 0xA00A0E14);
            if (sobre) {
                encima = is;
                if (tocado())
                    mandar(CajaBlockEntity.CARTA, i);
            }
        }
        g.drawString(font, "Precios", x + 8, y + 121, GRIS, false);
        for (int i = 0; i < 3; i++)
            if (boton(g, x + 52 + i * 51, y + 117, 49, PRECIOS[i], c.precios == i, i == 2 ? NARANJA : VERDE))
                mandar(CajaBlockEntity.PRECIOS, i);
        // el crítico
        g.drawString(font, "Crítico", x + 8, y + 139, GRIS, false);
        estrellas(g, x + 52, y + 139, c.criticos(), 3);
        String q = c.criticos() >= 3 ? "Te ha dado las tres" : c.queCritico() == 0 ? "Está al caer" : "Viene dentro de " + c.queCritico() + " clientes";
        g.drawString(font, q, x + 90, y + 139, c.criticos() >= 3 ? 0xFFFFD24A : 0xFFFFFFFF, false);
        // lo que dicen
        g.drawString(font, "Dicen:", x + 8, y + 154, GRIS, false);
        List<String> d = c.dicen();
        if (d.isEmpty())
            g.drawString(font, "todavía nada", x + 44, y + 154, APAGADO, false);
        for (int i = 0; i < Math.min(4, d.size()); i++)
            g.drawString(font, font.plainSubstrByWidth(d.get(i), W - 20), x + 12, y + 165 + i * 10, i == 0 ? 0xFFFFFFFF : APAGADO, false);
        if (boton(g, x + 8, y + 212, 110, "", c.caja() > 0, VERDE) && c.caja() > 0)
            mandar(CajaBlockEntity.RECOGER, 0);
        g.renderItem(new ItemStack(Items.EMERALD), x + 14, y + 212);
        g.drawString(font, "Coger " + c.caja(), x + 34, y + 216, c.caja() > 0 ? VERDE : 0xFFFFFFFF, false);
        if (boton(g, x + 122, y + 212, 80, c.quiero() ? "Cerrar" : "Abrir", !c.quiero(), VERDE))
            mandar(CajaBlockEntity.ABRIR, c.quiero() ? 0 : 1);
        if (!encima.isEmpty())
            g.renderTooltip(font, encima, mx, my);
    }
}
