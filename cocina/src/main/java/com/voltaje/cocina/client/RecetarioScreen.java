package com.voltaje.cocina.client;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.voltaje.cocina.CocinaBlocks;
import com.voltaje.cocina.CocinaItems;
import com.voltaje.cocina.carta.Corte;
import com.voltaje.cocina.carta.Ing;
import com.voltaje.cocina.carta.Plato;
import com.voltaje.cocina.carta.Puesto;
import com.voltaje.cocina.carta.Receta;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;

/** El recetario: a la izquierda todos los platos, y a la derecha cómo se hace el elegido, qué efecto da y el botón de fijarlo. */
public class RecetarioScreen extends PantallaCocina {

    private static int elegido = 0;
    private static final int LADO = 74;

    RecetarioScreen() {
        super(Component.literal("Recetario"));
    }

    @Override
    protected int alto() {
        return 206;
    }

    @Override
    protected String estado() {
        return Plato.TODOS.length + " platos";
    }

    @Override
    protected int colorEstado() {
        return LINEA;
    }

    static ItemStack puesto(Puesto p) {
        return switch (p) {
            case ENCIMERA -> CocinaBlocks.ENCIMERA.asStack();
            case SARTEN -> CocinaItems.SARTEN.asStack();
            case OLLA -> CocinaItems.OLLA.asStack();
            case FREIDORA -> CocinaBlocks.FREIDORA.asStack();
            case HORNO -> CocinaBlocks.HORNO.asStack();
        };
    }

    /** De dónde sale un ingrediente que no se coge tal cual, o null. */
    @Nullable
    static String origen(Ing i) {
        Corte c = Corte.para(i.id());
        if (c != null)
            return "Corta " + c.entra().muestra().getHoverName().getString().toLowerCase(java.util.Locale.ROOT);
        Receta r = Receta.de(i.id());
        if (r != null && r.plato() == null)
            return r.puesto().nombre + ": " + r.lleva().get(0).muestra().getHoverName().getString().toLowerCase(java.util.Locale.ROOT);
        return switch (i.id()) {
            case "arroz" -> "Del huerto (sale al segar hierba)";
            case "tentaculo" -> "Lo sueltan los calamares";
            default -> null;
        };
    }

    @Override
    protected void dibujar(GuiGraphics g, int x, int y) {
        ItemStack encima = ItemStack.EMPTY;
        for (int i = 0; i < Plato.TODOS.length; i++) {
            int cx = x + 6 + i % 3 * 22, cy = y + 23 + i / 3 * 22;
            boolean si = elegido == i, fijo = RecetaFija.plato() == Plato.num(i), sobre = mx >= cx && mx < cx + 20 && my >= cy && my < cy + 20;
            g.fill(cx, cy, cx + 20, cy + 20, si ? LINEA : fijo ? VERDE : sobre ? ACERO : SOMBRA);
            g.fill(cx + 1, cy + 1, cx + 19, cy + 19, si ? 0xFF3A2A1E : OSCURO);
            g.renderItem(Plato.num(i).hecho(3), cx + 2, cy + 2);
            if (sobre && tocado() && !si) {
                elegido = i;
                pulsar();
            }
        }
        g.fill(x + LADO, y + 20, x + LADO + 1, y + alto() - 4, SOMBRA);
        Plato p = Plato.num(elegido);
        int px = x + LADO + 6, an = W - LADO - 12, py = y + 23;
        g.pose().pushPose();
        g.pose().translate(px, py, 0);
        g.pose().scale(2, 2, 1);
        g.renderItem(p.hecho(3), 0, 0);
        g.pose().popPose();
        List<FormattedCharSequence> t = font.split(Component.literal(p.nombre), an - 38);
        for (int i = 0; i < Math.min(2, t.size()); i++)
            g.drawString(font, t.get(i), px + 38, py + 1 + i * 10, 0xFFFFFFFF, false);
        g.drawString(font, p.precio + " esmeraldas", px + 38, py + 22, VERDE, false);
        py += 37;
        List<FormattedCharSequence> h = font.split(Component.literal(p.hace), an);
        for (int i = 0; i < Math.min(3, h.size()); i++)
            g.drawString(font, h.get(i), px, py + i * 9, 0xFFFFD28A, false);
        py += 30;
        ItemStack donde = puesto(p.puesto);
        g.renderItem(donde, px, py);
        g.drawString(font, "En: " + p.puesto.nombre.toLowerCase(java.util.Locale.ROOT), px + 20, py + 4, GRIS, false);
        if (mx >= px && mx < px + 16 && my >= py && my < py + 16)
            encima = donde;
        py += 18;
        for (Ing i : p.lleva) {
            ItemStack s = i.muestra();
            g.renderItem(s, px, py - 1);
            String o = origen(i);
            g.drawString(font, font.plainSubstrByWidth(s.getHoverName().getString(), an - 20), px + 20, o == null ? py + 3 : py - 1, 0xFFFFFFFF, false);
            if (o != null)
                g.drawString(font, font.plainSubstrByWidth(o, an - 20), px + 20, py + 8, 0xFF7C8894, false);
            if (mx >= px && mx < px + 16 && my >= py - 1 && my < py + 15)
                encima = s;
            py += 18;
        }
        boolean fija = RecetaFija.plato() == p;
        if (boton(g, x + 6, y + alto() - 21, 64, fija ? "Soltar" : "Fijar", fija, VERDE)) {
            pulsar();
            RecetaFija.fijar(fija ? null : p);
        }
        if (!encima.isEmpty())
            g.renderTooltip(font, encima, mx, my);
    }
}
