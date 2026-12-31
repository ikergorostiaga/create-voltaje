package com.voltaje.cocina.client;

import java.util.List;
import java.util.Locale;

import org.jetbrains.annotations.Nullable;

import com.voltaje.cocina.carta.Ing;
import com.voltaje.cocina.carta.Plato;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/** La receta que se ha fijado en el recetario: se queda a la derecha de la pantalla, y va marcando lo que ya llevas encima. */
public final class RecetaFija {

    @Nullable
    private static Plato plato;

    private RecetaFija() {
    }

    @Nullable
    static Plato plato() {
        return plato;
    }

    static void fijar(@Nullable Plato p) {
        plato = p;
    }

    private static boolean lleva(Inventory inv, Ing i) {
        for (ItemStack s : inv.items)
            if (i.vale(s))
                return true;
        return i.vale(inv.offhand.get(0));
    }

    public static void panel(GuiGraphics g, DeltaTracker reloj) {
        Minecraft mc = Minecraft.getInstance();
        if (plato == null || mc.player == null || mc.options.hideGui || mc.screen instanceof PantallaCocina || mc.getDebugOverlay().showDebugScreen())
            return;
        List<Ing> l = plato.lleva;
        int an = Math.clamp(mc.font.width(plato.nombre) + 26, 116, 160), al = 34 + l.size() * 18, x = g.guiWidth() - an - 4, y = Math.max(4, g.guiHeight() / 2 - al / 2);
        g.fill(x, y, x + an, y + al, 0xB0141A22);
        g.fill(x, y, x + an, y + 1, 0xFFFF9A4A);
        g.renderItem(plato.hecho(3), x + 3, y + 3);
        g.drawString(mc.font, mc.font.plainSubstrByWidth(plato.nombre, an - 24), x + 21, y + 7, 0xFFFFFFFF, false);
        int py = y + 22;
        for (Ing i : l) {
            boolean si = lleva(mc.player.getInventory(), i);
            ItemStack s = i.muestra();
            String o = si ? null : RecetarioScreen.origen(i);
            g.renderItem(s, x + 3, py - 1);
            g.drawString(mc.font, mc.font.plainSubstrByWidth(s.getHoverName().getString(), an - 24), x + 21, o == null ? py + 3 : py - 1, si ? 0xFF6FE08A : 0xFFFFFFFF, false);
            if (o != null)
                g.drawString(mc.font, mc.font.plainSubstrByWidth(o, an - 24), x + 21, py + 8, 0xFF8C98A4, false);
            py += 18;
        }
        boolean hay = lleva(mc.player.getInventory(), new Ing("plato"));
        String fin = plato.puesto.nombre + (hay ? " y al plato" : " (coge un plato)");
        g.drawString(mc.font, mc.font.plainSubstrByWidth(fin.substring(0, 1).toUpperCase(Locale.ROOT) + fin.substring(1), an - 8), x + 4, py + 1, hay ? 0xFFFFD28A : 0xFFFFB84A, false);
    }
}
