package com.voltaje.defensa.client;

import java.util.List;

import com.voltaje.defensa.DefensaItems;
import com.voltaje.defensa.nucleo.Noche;
import com.voltaje.defensa.nucleo.NucleoBlockEntity;
import com.voltaje.defensa.nucleo.Oleadas;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** La pantalla del núcleo: su vida, qué viene en la próxima oleada y los botones para activarlas o empezar ya. */
public class NucleoScreen extends PantallaBloque<NucleoBlockEntity> {

    private static final int W = 208, H = 186;
    private static final int BARRA_X = 58, BARRA_W = 138;

    private Button automatica, empezar, dificultad;

    private NucleoScreen(NucleoBlockEntity be) {
        super(be, NucleoBlockEntity.class, "nucleo_base", W, H);
    }

    public static void abrir(NucleoBlockEntity be) {
        Minecraft.getInstance().setScreen(new NucleoScreen(be));
    }

    @Override
    protected void init() {
        super.init();
        automatica = addRenderableWidget(Button.builder(Component.empty(), b -> orden(pos, NucleoBlockEntity.BOTON_AUTOMATICA))
                .bounds(x0 + 10, y0 + 138, 92, 18).build());
        dificultad = addRenderableWidget(Button.builder(Component.empty(), b -> orden(pos, NucleoBlockEntity.BOTON_DIFICULTAD))
                .bounds(x0 + 106, y0 + 138, 92, 18).build());
        addRenderableWidget(Button.builder(Component.literal("Tienda"), b -> {
            NucleoBlockEntity n = be();
            if (n != null)
                TiendaScreen.abrir(n);
        }).bounds(x0 + 10, y0 + 160, 92, 18).build());
        empezar = addRenderableWidget(Button.builder(Component.literal("Empezar ya"), b -> orden(pos, NucleoBlockEntity.BOTON_EMPEZAR))
                .bounds(x0 + 106, y0 + 160, 92, 18).build());
    }

    private static ItemStack icono(Oleadas.Enemigo e) {
        return new ItemStack(switch (e) {
            case ZOMBI -> Items.ZOMBIE_HEAD;
            case ESQUELETO -> Items.SKELETON_SKULL;
            case ARANA -> Items.SPIDER_EYE;
            case ZAPADOR -> Items.CREEPER_HEAD;
            case PHANTOM -> Items.PHANTOM_MEMBRANE;
            case BRUJA -> Items.SPLASH_POTION;
            case VINDICADOR -> Items.IRON_AXE;
            case TALADRADOR -> DefensaItems.HUEVO_TALADRADOR.get();
            case ESCUDERO -> DefensaItems.HUEVO_ESCUDERO.get();
            case MEDICO -> DefensaItems.HUEVO_MEDICO.get();
            case SABOTEADOR -> DefensaItems.HUEVO_SABOTEADOR.get();
            case PARACAIDISTA -> DefensaItems.HUEVO_ASALTO.get();
            case MARCIANO -> DefensaItems.HUEVO_MARCIANO.get();
            case CAZA_OVNI -> DefensaItems.HUEVO_OVNI.get();
            case ABDUCTOR -> DefensaItems.ALEACION.get();
            case PIRATA_SABLE -> DefensaItems.HUEVO_PIRATA.get();
            case PIRATA_TRABUCO -> DefensaItems.TRABUCO.get();
            case BALANDRA -> DefensaItems.HUEVO_BALANDRA.get();
        });
    }

    private void barra(GuiGraphics g, int y, long valor, long max, int color, int claro) {
        int w = (int) (valor * BARRA_W / Math.max(1, max));
        g.fill(x0 + BARRA_X, y0 + y, x0 + BARRA_X + w, y0 + y + 9, color);
        g.fill(x0 + BARRA_X, y0 + y, x0 + BARRA_X + w, y0 + y + 3, claro);
        String t = valor + " / " + max;
        g.drawString(font, t, x0 + BARRA_X + (BARRA_W - font.width(t)) / 2, y0 + y + 1, 0xFFFFFFFF);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        NucleoBlockEntity n = be();
        if (n == null) {
            super.render(g, mx, my, pt);
            return;
        }
        automatica.setMessage(Component.literal(n.esAutomatica() ? "De noche: SÍ" : "De noche: NO"));
        empezar.active = !n.enCurso();
        dificultad.active = !n.enCurso();
        dificultad.setMessage(Component.literal("Nivel: " + n.getDificultad().nombre));
        super.render(g, mx, my, pt);

        g.drawString(font, title, x0 + 10, y0 + 7, 0xFFE0E8F0, false);
        if (!n.getNombreDueno().isEmpty())
            g.drawString(font, n.getNombreDueno(), x0 + W - 10 - font.width(n.getNombreDueno()), y0 + 7, 0xFF8090A0, false);

        g.drawString(font, "Vida", x0 + 12, y0 + 24, 0xFFB8C8D8, false);
        g.drawString(font, "Energía", x0 + 12, y0 + 38, 0xFFB8C8D8, false);
        boolean mal = n.getVida() < n.vidaMax() / 4;
        barra(g, 23, n.getVida(), n.vidaMax(), mal ? 0xFFB02818 : 0xFF1F9FB8, mal ? 0xFFFF6040 : 0xFF60E0F0);
        barra(g, 37, n.getEnergyStorage().getEnergyStored(), NucleoBlockEntity.CAPACIDAD, 0xFFD43A1E, 0xFFFF7B4A);

        // estado
        int ol = n.getOleada();
        String a, b;
        int color;
        if (n.enCurso()) {
            a = "¡Oleada " + ol + " en marcha!";
            b = "Quedan " + n.getQuedan() + " de " + n.getTotal();
            color = 0xFFFF6A4A;
        } else if (n.esAutomatica()) {
            a = "Oleada " + ol + " al anochecer";
            b = "Faltan " + tiempo(n.faltan());
            color = 0xFFFFC040;
        } else {
            a = "Todo tranquilo";
            b = "Próxima: la oleada " + ol;
            color = 0xFF6CFF8C;
        }
        g.drawString(font, a, x0 + 16, y0 + 58, color, false);
        g.drawString(font, b, x0 + 16, y0 + 70, 0xFFB8C8D8, false);
        if (n.getSuperadas() > 0) {
            String s = "Récord: " + n.getSuperadas();
            g.drawString(font, s, x0 + W - 16 - font.width(s), y0 + 58, 0xFF8FA8C0, false);
        }

        Noche noche = n.getNoche();
        if (noche != Noche.NORMAL)
            g.drawString(font, noche.corto, x0 + W - 16 - font.width(noche.corto), y0 + 70, noche.color, false);

        // qué viene
        int total = n.enCurso() ? n.getTotal() : Oleadas.total(ol, n.getDificultad(), noche), jefes = n.jefes();
        g.drawString(font, "Vienen " + total + ":", x0 + 12, y0 + 92, 0xFFB8C8D8, false);
        List<Oleadas.Enemigo> tipos = Oleadas.tipos(ol, noche);
        Component encima = null;
        // cuantos más tipos hay, más juntos van
        int x = 12, salto = Math.min(22, 184 / Math.max(1, tipos.size() + Integer.bitCount(jefes)));
        for (Oleadas.Enemigo e : tipos) {
            g.renderItem(icono(e), x0 + x, y0 + 106);
            if (dentro(mx, my, x - 1, 105, 18, 18))
                encima = Component.literal(e.nombre);
            x += salto;
        }
        if ((jefes & Oleadas.COLOSO) != 0) {
            g.renderItem(DefensaItems.HUEVO_COLOSO.asStack(), x0 + x, y0 + 106);
            if (dentro(mx, my, x - 1, 105, 18, 18))
                encima = Component.literal("El Coloso de asedio (jefe)");
            x += salto;
        }
        if ((jefes & Oleadas.DIRIGIBLE) != 0) {
            g.renderItem(DefensaItems.HUEVO_DIRIGIBLE.asStack(), x0 + x, y0 + 106);
            if (dentro(mx, my, x - 1, 105, 18, 18))
                encima = Component.literal("El Dirigible de guerra (jefe volador)");
            x += salto;
        }
        if ((jefes & Oleadas.GUSANO) != 0) {
            g.renderItem(DefensaItems.HUEVO_GUSANO.asStack(), x0 + x, y0 + 106);
            if (dentro(mx, my, x - 1, 105, 18, 18))
                encima = Component.literal("El Gusano de acero (jefe que sale del suelo)");
            x += salto;
        }
        if ((jefes & Oleadas.TITAN) != 0) {
            g.renderItem(DefensaItems.HUEVO_TITAN.asStack(), x0 + x, y0 + 106);
            if (dentro(mx, my, x - 1, 105, 18, 18))
                encima = Component.literal("El Titán (el jefe final: rómpele las rodillas y dale en el pecho)");
            x += salto;
        }
        if ((jefes & Oleadas.NODRIZA) != 0) {
            g.renderItem(DefensaItems.HUEVO_NODRIZA.asStack(), x0 + x, y0 + 106);
            if (dentro(mx, my, x - 1, 105, 18, 18))
                encima = Component.literal("La nave nodriza (rómpele los cuatro generadores y luego dale en el cañón)");
        }
        if ((jefes & Oleadas.GALEON) != 0) {
            g.renderItem(DefensaItems.HUEVO_GALEON.asStack(), x0 + x, y0 + 106);
            if (dentro(mx, my, x - 1, 105, 18, 18))
                encima = Component.literal("El galeón pirata (jefe del mar: seis cañones por banda y su capitán a bordo)");
        }
        if (noche != Noche.NORMAL && dentro(mx, my, W - 18 - font.width(noche.corto), 68, font.width(noche.corto) + 6, 12))
            encima = Component.literal(noche.nombre + ": " + noche.que.substring(0, 1).toLowerCase(java.util.Locale.ROOT) + noche.que.substring(1));
        if (jefes == 0) {
            int jefe = (ol / Oleadas.CADA_JEFE + 1) * Oleadas.CADA_JEFE;
            String s = "Jefe en la " + jefe;
            g.drawString(font, s, x0 + W - 12 - font.width(s), y0 + 92, 0xFFC890FF, false);
        }
        if (automatica.isHovered())
            encima = Component.literal("Con SÍ, cada noche vendrá una oleada (si hay alguien cerca)");
        if (dificultad.isHovered())
            encima = Component.literal("Más nivel: más enemigos, con más vida, y más botín");
        if (encima != null)
            g.renderTooltip(font, encima, mx, my);
    }
}
