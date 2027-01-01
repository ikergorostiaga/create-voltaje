package com.voltaje.espacio.client;

import com.voltaje.espacio.EspacioItems;
import com.voltaje.espacio.europa.Europa;
import com.voltaje.espacio.europa.Presion;
import com.voltaje.espacio.mundo.Astro;
import com.voltaje.espacio.oxigeno.Oxigeno;
import com.voltaje.espacio.propulsores.Propulsores;
import com.voltaje.espacio.venus.Venus;
import com.voltaje.item.ObjetoConEnergia;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

/** El aire que queda en el traje, arriba a la izquierda. Sale donde no hay aire, y en la Tierra solo si se está gastando. */
final class OxigenoHud {

    private OxigenoHud() {
    }

    static void dibujar(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null || mc.options.hideGui || p.isSpectator())
            return;
        boolean luna = Astro.sinAire(p.level()), hace = Oxigeno.loNecesita(p);
        int aire = Oxigeno.aireDe(p);
        if (!luna && !(hace && aire >= 0 && Oxigeno.trajeEntero(p)))
            return;
        boolean entero = Oxigeno.trajeEntero(p);
        String texto;
        int color;
        if (!hace) {
            texto = "Hay aire";
            color = 0xFF5FE08A;
        } else if (!entero) {
            texto = "¡Sin traje!";
            color = 0xFFFF5A4A;
        } else {
            texto = Oxigeno.airePropio(p) ? "Aire propio" : Oxigeno.reloj(aire);
            color = aire > 120 ? 0xFF59D8FF : aire > 60 ? 0xFFFFB84A : 0xFFFF5A4A;
        }
        // parpadea cuando corre prisa
        if (hace && (!entero || aire <= 60) && p.tickCount / 8 % 2 == 0)
            color = 0xFFFFFFFF;
        int x = 6, y = 6, w = 86;
        g.fill(x - 1, y - 1, x + w + 1, y + 25, 0xFF8C98A6);
        g.fill(x, y, x + w, y + 24, 0xE0101820);
        ItemStack s = p.getItemBySlot(EquipmentSlot.CHEST);
        g.renderItem(aire >= 0 && !s.isEmpty() ? s : new ItemStack(EspacioItems.PECHERA.get()), x + 3, y + 4);
        g.drawString(mc.font, texto, x + 23, y + 4, color, false);
        g.fill(x + 23, y + 15, x + w - 5, y + 19, 0xFF26343E);
        if (aire > 0)
            g.fill(x + 23, y + 15, x + 23 + (w - 28) * aire / Oxigeno.TRAJE, y + 19, aire > 120 ? 0xFF59D8FF : 0xFFFF5A4A);
        int abajo = Propulsores.tiene(s) ? 34 : 25;
        if (Europa.es(p.level()) && Presion.hondura(p) > 0)
            presion(g, mc, p, x, y + abajo + 1, w);
        if (Venus.es(p.level()))
            VenusCliente.calor(g, mc, p, x, y + abajo + 1, w);
        if (!Propulsores.tiene(s))
            return;
        // la batería de los propulsores, debajo
        int e = ObjetoConEnergia.energia(s);
        g.fill(x - 1, y + 25, x + w + 1, y + 34, 0xFF8C98A6);
        g.fill(x, y + 25, x + w, y + 33, 0xE0101820);
        g.fill(x + 4, y + 27, x + w - 5, y + 31, 0xFF26343E);
        g.fill(x + 4, y + 27, x + 4 + Math.round((w - 9f) * e / Propulsores.CAPACIDAD), y + 31, e > Propulsores.CAPACIDAD / 10 ? 0xFFFFC83C : 0xFFFF5A4A);
    }

    /** En el mar de Europa: lo hondo que está y hasta dónde aguanta lo que lleva puesto. */
    private static void presion(GuiGraphics g, Minecraft mc, LocalPlayer p, int x, int y, int w) {
        int h = (int) Presion.hondura(p), hasta = Presion.aguanta(p);
        boolean todo = hasta >= Presion.TODO, mal = h > hasta, cerca = h > hasta - 8;
        int color = mal ? p.tickCount / 6 % 2 == 0 ? 0xFFFFFFFF : 0xFFFF5A4A : cerca ? 0xFFFFB84A : 0xFF9CE8FF;
        g.fill(x - 1, y - 1, x + w + 1, y + 21, 0xFF8C98A6);
        g.fill(x, y, x + w, y + 20, 0xE0101820);
        g.drawString(mc.font, "Presión", x + 5, y + 3, 0xFFB8C8D0, false);
        String s = h + " m";
        g.drawString(mc.font, s, x + w - 5 - mc.font.width(s), y + 3, color, false);
        g.fill(x + 5, y + 13, x + w - 5, y + 17, 0xFF26343E);
        g.fill(x + 5, y + 13, x + 5 + Math.round((w - 10) * Math.min(1, h / (todo ? (float) Europa.HIELO : hasta))), y + 17, color);
    }
}
