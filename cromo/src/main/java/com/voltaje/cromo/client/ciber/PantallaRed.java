package com.voltaje.cromo.client.ciber;

import java.util.List;

import com.voltaje.cromo.ciber.Ciber;
import com.voltaje.cromo.ciber.OrdenCiberPayload;
import com.voltaje.cromo.ciber.Programa;
import com.voltaje.cromo.ciber.ProgramaItem;
import com.voltaje.cromo.cuerpo.Implante;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

/** La pantalla del sillón de inmersión y de la cubierta: a qué servidor se entra, los programas, y en qué se gastan los datos. */
public class PantallaRed extends Screen {

    private static final int W = 330, H = 206, CIAN = 0xFF38E8FF, AMBAR = 0xFFFFC24A, ROSA = 0xFFFF4FD8, ROJO = 0xFFFF2A4A, BLANCO = 0xFFE8F6FF, GRIS = 0xFF6F8496;
    private static final int[] TONO = { 0xFF38C8FF, 0xFFFFB82E, 0xFFFF3A55, 0xFFB04CFF };
    private static final String[] QUE = { "Poca vigilancia. Bueno para empezar", "Centinelas y nodos falsos", "Rastreadores por todas partes", "Nadie ha salido de aquí. Todavía" };

    private CompoundTag t;
    private int x0, y0, ticks = 0, elegido;

    public PantallaRed(CompoundTag t) {
        super(Component.literal("Red"));
        leer(t);
        elegido = t.getInt("Desbloqueado");
    }

    void leer(CompoundTag t) {
        this.t = t;
    }

    @Override
    protected void init() {
        x0 = (width - W) / 2;
        y0 = (height - H) / 2;
    }

    @Override
    public void tick() {
        ticks++;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private void orden(int accion, int a, String quien) {
        PacketDistributor.sendToServer(new OrdenCiberPayload(accion, a, t.contains("Sillon") ? t.getLong("Sillon") : OrdenCiberPayload.PORTATIL, quien, List.of()));
    }

    private static boolean en(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && my >= y && mx < x + w && my < y + h;
    }

    private ListTag partidas() {
        return t.getList("Partidas", Tag.TAG_COMPOUND);
    }

    private int coste(int nivel) {
        return t.getInt("Coste") * (nivel + 1);
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float pt) {
        super.renderBackground(g, mx, my, pt);
        g.fill(x0 - 3, y0 - 3, x0 + W + 3, y0 + H + 3, 0xFF10141E);
        g.fill(x0 - 2, y0 - 2, x0 + W + 2, y0 + H + 2, 0xFF39424F);
        g.fill(x0 - 1, y0 - 1, x0 + W + 1, y0 + H + 1, 0xFF0A0E16);
        g.fillGradient(x0, y0, x0 + W, y0 + H, 0xFF070D18, 0xFF120A20);
        // la cuadrícula en perspectiva, muy tenue
        for (int i = 0; i < 9; i++) {
            int y = y0 + H - 4 - i * i * 2;
            g.fill(x0, y, x0 + W, y + 1, (40 - i * 4) << 24 | 0x38E8FF);
        }
        int l = ticks * 2 % H;
        g.fill(x0, y0 + l, x0 + W, y0 + l + 1, 0x14FFFFFF);
        g.fill(x0, y0, x0 + W, y0 + 20, 0x5038E8FF);
        g.fill(x0, y0 + 19, x0 + W, y0 + 20, CIAN);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        super.render(g, mx, my, pt);
        g.drawString(font, t.getBoolean("Portatil") ? "CUBIERTA PORTÁTIL" : "SILLÓN DE INMERSIÓN", x0 + 8, y0 + 6, BLANCO, false);
        String d = t.getInt("Datos") + " datos";
        g.drawString(font, d, x0 + W - 8 - font.width(d), y0 + 6, AMBAR, false);
        // los servidores
        int abierto = t.getInt("Desbloqueado");
        for (int i = 0; i < 4; i++) {
            int x = x0 + 8, y = y0 + 27 + i * 30;
            boolean si = i <= abierto, sel = i == elegido, encima = si && en(mx, my, x, y, 158, 27);
            g.fill(x, y, x + 158, y + 27, sel ? TONO[i] & 0x50FFFFFF : encima ? 0x34FFFFFF : 0x1CFFFFFF);
            g.fill(x, y, x + 3, y + 27, si ? TONO[i] : 0xFF3A4452);
            if (sel)
                g.renderOutline(x, y, 158, 27, TONO[i]);
            g.drawString(font, si ? Ciber.SERVIDORES[i] : "???", x + 8, y + 4, si ? BLANCO : GRIS, false);
            texto(g, si ? QUE[i] : "Abre antes el anterior", x + 8, y + 16, 146, si ? 0xFF9FC4D4 : GRIS);
            for (int k = 0; k <= i; k++)
                g.fill(x + 150 - k * 6, y + 5, x + 154 - k * 6, y + 9, si ? TONO[i] : 0xFF3A4452);
        }
        // los programas
        int[] n = t.getIntArray("Niveles");
        for (Programa p : Programa.values()) {
            int i = p.ordinal(), x = x0 + 174, y = y0 + 27 + i * 30, nivel = i < n.length ? n[i] : 0, cuesta = Programa.precio(nivel);
            g.fill(x, y, x + 148, y + 27, 0x1CFFFFFF);
            g.renderItem(ProgramaItem.de(p, nivel), x + 4, y + 5);
            texto(g, ProgramaItem.de(p, nivel).getHoverName().getString(), x + 25, y + 4, 76, BLANCO);
            texto(g, p.efecto(nivel), x + 25, y + 16, 76, 0xFF9FC4D4);
            for (int k = 0; k < 4; k++)
                g.fill(x + 104 + k * 6, y + 4, x + 108 + k * 6, y + 8, k <= nivel ? CIAN : 0xFF2C3A48);
            if (cuesta > 0) {
                boolean llega = t.getInt("Datos") >= cuesta, encima = en(mx, my, x + 102, y + 11, 43, 13);
                g.fill(x + 102, y + 11, x + 145, y + 24, llega ? encima ? 0xFFB88420 : 0xFF7A5814 : 0xFF232B36);
                g.drawCenteredString(font, "" + cuesta, x + 124, y + 14, llega ? 0xFFFFFFFF : GRIS);
                if (encima)
                    setTooltipForNextRenderPass(Component.literal("Mejorar por " + cuesta + " datos: " + p.efecto(nivel + 1)));
            } else
                g.drawCenteredString(font, "MÁX", x + 124, y + 14, CIAN);
        }
        // abajo: la energía, el disco y el botón de entrar
        int y = y0 + 150, fe = t.getInt("Energia"), max = Math.max(1, t.getInt("Capacidad")), falta = coste(elegido);
        g.fill(x0 + 8, y + 1, x0 + 166, y + 9, 0xFF141C28);
        g.fill(x0 + 9, y + 2, x0 + 9 + Math.round(156f * fe / max), y + 8, fe >= falta ? 0xFFE8A020 : ROJO);
        int raya = x0 + 9 + Math.round(156f * Math.min(1, falta / (float) max));
        g.fill(raya, y, raya + 1, y + 10, BLANCO);
        g.drawString(font, Implante.miles(fe) + " FE, cuesta " + Implante.miles(falta), x0 + 8, y + 13, fe >= falta ? 0xFFC8D8E4 : ROJO, false);
        boolean disco = t.getInt("Datos") >= OrdenCiberPayload.PRECIO_DISCO, encima = en(mx, my, x0 + 174, y, 148, 18);
        g.fill(x0 + 174, y, x0 + 322, y + 18, disco ? encima ? 0xFF8A2C74 : 0xFF5A1C4C : 0xFF232B36);
        g.drawCenteredString(font, "Grabar disco: " + OrdenCiberPayload.PRECIO_DISCO, x0 + 248, y + 5, disco ? 0xFFFFFFFF : GRIS);
        boolean puede = fe >= falta;
        encima = puede && en(mx, my, x0 + 174, y + 24, 148, 24);
        float late = 0.75f + 0.25f * net.minecraft.util.Mth.sin((ticks + pt) * 0.15f);
        g.fill(x0 + 174, y + 24, x0 + 322, y + 48, puede ? encima ? 0xFF22A8C8 : 0xFF000000 | (int) (0x18 * late) << 16 | (int) (0x80 * late) << 8 | (int) (0xA8 * late) : 0xFF232B36);
        g.renderOutline(x0 + 174, y + 24, 148, 24, puede ? CIAN : GRIS);
        g.drawCenteredString(font, puede ? "CONECTARSE" : "FALTA ENERGÍA", x0 + 248, y + 32, puede ? 0xFFFFFFFF : GRIS);
        // las partidas de los amigos
        ListTag l = partidas();
        if (l.isEmpty())
            texto(g, "Protege tu cuerpo: si le dan, vuelves de golpe", x0 + 8, y + 32, 158, GRIS);
        else {
            CompoundTag q = l.getCompound(ticks / 80 % l.size());
            boolean e2 = en(mx, my, x0 + 8, y + 26, 158, 20);
            g.fill(x0 + 8, y + 26, x0 + 166, y + 46, e2 ? 0xFF7A2A68 : 0xFF3C1636);
            g.renderOutline(x0 + 8, y + 26, 158, 20, ROSA);
            texto(g, "Unirse a " + q.getString("Nombre") + " (" + Ciber.SERVIDORES[Math.clamp(q.getInt("Nivel"), 0, 3)] + ")", x0 + 13, y + 32, 148, BLANCO);
        }
    }

    /** Un texto que, si no cabe, se encoge. */
    private void texto(GuiGraphics g, String s, int x, int y, int w, int color) {
        float k = Math.min(1, w / (float) Math.max(1, font.width(s)));
        g.pose().pushPose();
        g.pose().translate(x, y + (1 - k) * 4, 0);
        g.pose().scale(k, k, 1);
        g.drawString(font, s, 0, 0, color, false);
        g.pose().popPose();
    }

    @Override
    public boolean mouseClicked(double mx, double my, int boton) {
        if (boton != 0)
            return super.mouseClicked(mx, my, boton);
        for (int i = 0; i <= t.getInt("Desbloqueado"); i++)
            if (en(mx, my, x0 + 8, y0 + 27 + i * 30, 158, 27)) {
                elegido = i;
                clic(1 + i * 0.1f);
                return true;
            }
        for (int i = 0; i < Programa.values().length; i++)
            if (en(mx, my, x0 + 276, y0 + 38 + i * 30, 43, 13)) {
                clic(1.2f);
                orden(OrdenCiberPayload.MEJORAR, i, "");
                return true;
            }
        int y = y0 + 150;
        if (en(mx, my, x0 + 174, y, 148, 18)) {
            clic(1);
            orden(OrdenCiberPayload.DISCO, 0, "");
            return true;
        }
        if (en(mx, my, x0 + 174, y + 24, 148, 24) && t.getInt("Energia") >= coste(elegido)) {
            clic(0.8f);
            orden(OrdenCiberPayload.CONECTAR, elegido, "");
            onClose();
            return true;
        }
        ListTag l = partidas();
        if (!l.isEmpty() && en(mx, my, x0 + 8, y + 26, 158, 20)) {
            clic(0.9f);
            orden(OrdenCiberPayload.UNIRSE, 0, l.getCompound(ticks / 80 % l.size()).getUUID("Dueno").toString());
            onClose();
            return true;
        }
        return super.mouseClicked(mx, my, boton);
    }

    private static void clic(float tono) {
        CiberCliente.sonar(com.voltaje.cromo.CromoRegistro.SON_CODIGO_TECLA, tono);
    }
}
