package com.voltaje.feria.client;

import java.util.List;

import com.voltaje.feria.AparatoBlockEntity;
import com.voltaje.feria.FeriaItems;
import com.voltaje.feria.FeriaRegistro;
import com.voltaje.feria.choque.ChoqueBlockEntity;
import com.voltaje.feria.gente.TaquillaBlockEntity;
import com.voltaje.feria.noria.NoriaBlockEntity;
import com.voltaje.feria.puesto.AlgodonBlockEntity;
import com.voltaje.feria.red.Red;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.network.PacketDistributor;

/** La pantalla de la noria, de los coches de choque, de la taquilla y del puesto de algodón. */
public class AparatoScreen extends PantallaFeria {

    private static final int APAGADO = 0xFF6C7884, ENERGIA = 0xFFE8503A;
    private static final String[] TALLAS = { "Pequeña", "Mediana", "Gigante" }, DEPRISA = { "Lenta", "Normal", "Rápida" };

    private final BlockPos pos;

    AparatoScreen(BlockPos pos, String titulo) {
        super(Component.literal(titulo));
        this.pos = pos;
    }

    private AparatoBlockEntity aparato() {
        return minecraft.level != null && minecraft.level.getBlockEntity(pos) instanceof AparatoBlockEntity a ? a : null;
    }

    @Override
    public void tick() {
        if (aparato() == null || minecraft.player.distanceToSqr(pos.getCenter()) > 80)
            onClose();
    }

    @Override
    protected int alto() {
        return switch (aparato()) {
            case NoriaBlockEntity n -> 180;
            case ChoqueBlockEntity c -> 152;
            case TaquillaBlockEntity t -> 200;
            case AlgodonBlockEntity a -> 124;
            case null, default -> 60;
        };
    }

    @Override
    protected String estado() {
        AparatoBlockEntity a = aparato();
        return switch (a) {
            case null -> "";
            case NoriaBlockEntity n -> !n.cabe() ? "No cabe" : n.enMarcha() ? "Dando vueltas" : n.quiero() ? "Sin energía" : "Parada";
            case ChoqueBlockEntity c -> c.queda() > 0 ? "Ronda: " + c.queda() / 20 + " s" : c.losetas() < ChoqueBlockEntity.MINIMO ? "Sin pista" : c.fe() < 4000 ? "Sin energía" : "Lista";
            case TaquillaBlockEntity t -> t.enMarcha() ? "Abierta" : t.quiero() ? "Sin energía" : "Cerrada";
            case AlgodonBlockEntity g -> g.enMarcha() ? "Haciendo" : g.hechos >= AlgodonBlockEntity.HECHOS ? "Lleno" : g.azucar <= 0 ? "Sin azúcar" : "Sin energía";
            default -> a.enMarcha() ? "En marcha" : "Parado";
        };
    }

    @Override
    protected int colorEstado() {
        AparatoBlockEntity a = aparato();
        return a != null && (a.enMarcha() || estado().equals("Lista") || estado().equals("Lleno")) ? VERDE : NARANJA;
    }

    private void mandar(int campo, int valor) {
        pulsar();
        PacketDistributor.sendToServer(new Red.Ajuste(pos, campo, valor));
    }

    @Override
    protected void dibujar(GuiGraphics g, int x, int y) {
        AparatoBlockEntity a = aparato();
        if (a == null)
            return;
        barra(g, x + 8, y + 22, W - 16, "Energía", num(a.fe()) + " FE", a.fe() / (float) a.capacidad(), ENERGIA);
        switch (a) {
            case NoriaBlockEntity n -> noria(g, x, y, n);
            case ChoqueBlockEntity c -> choque(g, x, y, c);
            case TaquillaBlockEntity t -> taquilla(g, x, y, t);
            case AlgodonBlockEntity al -> algodon(g, x, y, al);
            default -> {
            }
        }
    }

    private void noria(GuiGraphics g, int x, int y, NoriaBlockEntity n) {
        g.drawString(font, "Tamaño", x + 8, y + 46, GRIS, false);
        g.drawString(font, "Velocidad", x + 8, y + 64, GRIS, false);
        for (int i = 0; i < 3; i++) {
            if (boton(g, x + 60 + i * 48, y + 42, 46, TALLAS[i], n.talla == i, VERDE) && n.talla != i)
                mandar(NoriaBlockEntity.TALLA, i);
            if (boton(g, x + 60 + i * 48, y + 60, 46, DEPRISA[i], n.velocidad == i, VERDE))
                mandar(NoriaBlockEntity.VELOCIDAD, i);
        }
        g.drawString(font, "Luces", x + 8, y + 82, GRIS, false);
        for (int i = 0; i < 5; i++)
            if (boton(g, x + 8 + i % 3 * 66 + i / 3 * 33, y + 92 + i / 3 * 18, 62, NoriaBlockEntity.LUCES[i], n.luces == i, LINEA))
                mandar(NoriaBlockEntity.LUZ, i);
        g.drawString(font, "Color", x + 8, y + 134, GRIS, false);
        for (int i = 0; i < 16; i++) {
            int cx = x + 40 + i * 10, cy = y + 132;
            boolean sobre = mx >= cx && mx < cx + 10 && my >= cy && my < cy + 12;
            g.fill(cx, cy, cx + 10, cy + 12, i == n.color ? 0xFFFFFFFF : sobre ? ACERO : OSCURO);
            g.fill(cx + 1, cy + 1, cx + 9, cy + 11, 0xFF000000 | FeriaPartials.tinte(i));
            if (sobre && tocado())
                mandar(NoriaBlockEntity.COLOR, i);
        }
        if (!n.cabe())
            g.drawString(font, "Hay bloques donde va la rueda", x + 8, y + 152, ROJO, false);
        else
            g.drawString(font, "Alto: " + (n.radio() * 2 + 4) + " · Cabinas: " + n.cuantas(), x + 8, y + 164, APAGADO, false);
        if (boton(g, x + W - 78, y + 160, 70, n.quiero() ? "Parar" : "Arrancar", n.quiero(), n.quiero() ? NARANJA : VERDE))
            mandar(NoriaBlockEntity.MARCHA, n.quiero() ? 0 : 1);
    }

    private void choque(GuiGraphics g, int x, int y, ChoqueBlockEntity c) {
        boolean hay = c.losetas() >= ChoqueBlockEntity.MINIMO;
        g.drawString(font, "Pista: " + c.losetas() + " bloques", x + 8, y + 46, hay ? 0xFFFFFFFF : ROJO, false);
        String s = c.cuantos() + (c.cuantos() == 1 ? " coche" : " coches");
        g.drawString(font, s, x + W - 8 - font.width(s), y + 46, c.cuantos() > 0 ? 0xFFFFFFFF : ROJO, false);
        g.drawString(font, "Duración", x + 8, y + 64, GRIS, false);
        if (boton(g, x + 110, y + 60, 18, "-", false, VERDE))
            mandar(ChoqueBlockEntity.DURA, c.dura - 15);
        g.drawCenteredString(font, c.dura + " s", x + 154, y + 64, 0xFFFFFFFF);
        if (boton(g, x + 184, y + 60, 18, "+", false, VERDE))
            mandar(ChoqueBlockEntity.DURA, c.dura + 15);
        if (boton(g, x + 8, y + 80, 95, "Pilotos: " + (c.pilotos ? "sí" : "no"), c.pilotos, VERDE))
            mandar(ChoqueBlockEntity.PILOTOS, c.pilotos ? 0 : 1);
        if (boton(g, x + 107, y + 80, 95, "Sola: " + (c.solo ? "sí" : "no"), c.solo, VERDE))
            mandar(ChoqueBlockEntity.SOLO, c.solo ? 0 : 1);
        String que = !hay ? "Pon Pista de choque al lado: 25 bloques o más" : c.cuantos() == 0 ? "Pon coches de choque encima de la pista" : c.queda() > 0 ? "Embiste de frente para sumar puntos" : c.gana().isEmpty() ? "Pilotos llena los coches vacíos. Sola empieza cuando se sienta alguien"
                : "Última ronda: " + c.gana();
        List<FormattedCharSequence> l = font.split(Component.literal(que), W - 16);
        for (int i = 0; i < Math.min(2, l.size()); i++)
            g.drawString(font, l.get(i), x + 8, y + 102 + i * 10, GRIS, false);
        if (boton(g, x + 8, y + 129, W - 16, c.queda() > 0 ? "Acabar la ronda" : "Empezar la ronda", hay && c.cuantos() > 0, c.queda() > 0 ? NARANJA : VERDE))
            mandar(ChoqueBlockEntity.RONDA, c.queda() > 0 ? 0 : 1);
    }

    private void taquilla(GuiGraphics g, int x, int y, TaquillaBlockEntity t) {
        // las estrellas, con la última a medias si toca
        float e = t.estrellas();
        for (int i = 0; i < 5; i++) {
            g.drawString(font, "☆", x + 8 + i * 11, y + 45, 0xFF6C5A30, false);
            int an = Math.round(9 * Math.clamp(e - i, 0f, 1f));
            if (an > 0) {
                g.enableScissor(x + 8 + i * 11, y + 43, x + 8 + i * 11 + an, y + 55);
                g.drawString(font, "★", x + 8 + i * 11, y + 45, 0xFFFFD24A, false);
                g.disableScissor();
            }
        }
        String d = t.dentro() + (t.dentro() == 1 ? " visitante" : " visitantes");
        g.drawString(font, d, x + W - 8 - font.width(d), y + 45, 0xFFFFFFFF, false);
        g.drawString(font, "Entrada", x + 8, y + 64, GRIS, false);
        if (boton(g, x + 58, y + 60, 16, "-", false, VERDE))
            mandar(TaquillaBlockEntity.PRECIO, t.precio - 1);
        g.renderItem(Items.EMERALD.getDefaultInstance(), x + 78, y + 60);
        g.drawString(font, String.valueOf(t.precio), x + 97, y + 64, t.precio > t.justo() + 1 ? ROJO : 0xFFFFFFFF, false);
        if (boton(g, x + 114, y + 60, 16, "+", false, VERDE))
            mandar(TaquillaBlockEntity.PRECIO, t.precio + 1);
        g.drawString(font, t.precio > t.justo() + 1 ? "¡Cara!" : t.precio < t.justo() ? "Barata" : "Bien", x + 138, y + 64, t.precio > t.justo() + 1 ? ROJO : VERDE, false);
        // lo que hay en el parque
        List<String> l = t.lista();
        g.drawString(font, l.isEmpty() ? "No hay atracciones a menos de 80 bloques" : "Atracciones:", x + 8, y + 81, l.isEmpty() ? NARANJA : GRIS, false);
        for (int i = 0; i < Math.min(6, l.size()); i++) {
            boolean va = l.get(i).startsWith("+");
            int lx = x + 8 + i % 2 * 100, ly = y + 92 + i / 2 * 10;
            g.fill(lx, ly + 2, lx + 4, ly + 6, va ? VERDE : ROJO);
            g.drawString(font, font.plainSubstrByWidth(l.get(i).substring(1).replace(" de azúcar", "").replace("Martillo de fuerza", "Martillo"), 92), lx + 7, ly, va ? 0xFFFFFFFF : APAGADO, false);
        }
        g.drawString(font, "Dicen:", x + 8, y + 126, GRIS, false);
        List<String> q = t.dicen();
        if (q.isEmpty())
            g.drawString(font, "todavía nada", x + 44, y + 126, APAGADO, false);
        for (int i = 0; i < Math.min(4, q.size()); i++)
            g.drawString(font, font.plainSubstrByWidth(q.get(i), W - 20), x + 12, y + 136 + i * 10, i == 0 ? 0xFFFFFFFF : APAGADO, false);
        if (boton(g, x + 8, y + 179, 110, "Coger " + t.caja() + (t.caja() == 1 ? " esmeralda" : " esmeraldas"), t.caja() > 0, VERDE) && t.caja() > 0)
            mandar(TaquillaBlockEntity.RECOGER, 0);
        if (boton(g, x + 122, y + 179, 80, t.quiero() ? "Cerrar" : "Abrir", !t.quiero(), VERDE))
            mandar(TaquillaBlockEntity.ABRIR, t.quiero() ? 0 : 1);
    }

    private void algodon(GuiGraphics g, int x, int y, AlgodonBlockEntity a) {
        barra(g, x + 8, y + 42, W - 16, "Haciendo una nube", a.enMarcha() ? a.avance * 100 / AlgodonBlockEntity.TARDA + " %" : "", a.avance / (float) AlgodonBlockEntity.TARDA, 0xFF000000 | AlgodonBlockEntity.COLORES[a.sabor]);
        g.drawString(font, "Sabor", x + 8, y + 68, GRIS, false);
        for (int i = 0; i < 4; i++)
            if (boton(g, x + 40 + i * 41, y + 64, 39, AlgodonBlockEntity.SABORES[i], a.sabor == i, AlgodonBlockEntity.COLORES[i]))
                mandar(AlgodonBlockEntity.SABOR, i);
        hueco(g, x + 8, y + 90, a.azucar > 0 ? new ItemStack(Items.SUGAR, a.azucar) : ItemStack.EMPTY);
        if (boton(g, x + 32, y + 92, 66, "Echar azúcar", false, VERDE))
            mandar(AlgodonBlockEntity.METER, 0);
        ItemStack s = ItemStack.EMPTY;
        if (a.hechos > 0) {
            s = new ItemStack(FeriaItems.ALGODON.get(), a.hechos);
            s.set(FeriaRegistro.COLOR.get(), a.sabor);
        }
        hueco(g, x + 112, y + 90, s);
        if (boton(g, x + 136, y + 92, 66, "Coger uno", a.hechos > 0, VERDE) && a.hechos > 0)
            mandar(AlgodonBlockEntity.COGER, 0);
        g.drawString(font, "Los visitantes las compran", x + 8, y + 113, APAGADO, false);
    }
}
