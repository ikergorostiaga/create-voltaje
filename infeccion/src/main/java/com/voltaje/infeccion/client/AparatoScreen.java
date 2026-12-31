package com.voltaje.infeccion.client;

import com.voltaje.infeccion.AparatoBlockEntity;
import com.voltaje.infeccion.bicho.Cepa;
import com.voltaje.infeccion.cura.ArcoBlockEntity;
import com.voltaje.infeccion.cura.BiorreactorBlockEntity;
import com.voltaje.infeccion.cura.CentrifugadoraBlockEntity;
import com.voltaje.infeccion.cura.ConCesta;
import com.voltaje.infeccion.cura.DifusorBlockEntity;
import com.voltaje.infeccion.cura.Mezcla;
import com.voltaje.infeccion.cura.MicroscopioBlockEntity;
import com.voltaje.infeccion.cura.MuestraItem;
import com.voltaje.infeccion.red.Red;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

/** La pantalla de las máquinas de la cura. La del microscopio lleva dentro la caza de virus. */
public class AparatoScreen extends PantallaInfeccion {

    private static final int CIAN = 0xFF46D8F0, APAGADO = 0xFF6C7884, ENERGIA = 0xFFE8503A;

    private final BlockPos pos;
    private int ticks = 0;
    /** La partida de cazar virus, o null si no se está jugando. */
    private Caza caza = null;

    private AparatoScreen(BlockPos pos, Component titulo) {
        super(titulo);
        this.pos = pos;
    }

    public static void abrir(BlockPos pos) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null && mc.level.getBlockEntity(pos) instanceof AparatoBlockEntity a)
            mc.setScreen(new AparatoScreen(pos, Component.literal(a.nombre())));
    }

    /** Si es la pantalla de esa máquina. */
    boolean es(BlockPos p) {
        return pos.equals(p);
    }

    private AparatoBlockEntity aparato() {
        return minecraft.level != null && minecraft.level.getBlockEntity(pos) instanceof AparatoBlockEntity a ? a : null;
    }

    @Override
    public void tick() {
        ticks++;
        if (aparato() == null || minecraft.player.distanceToSqr(pos.getCenter()) > 80) {
            onClose();
            return;
        }
        if (caza == null)
            return;
        caza.tick();
        if (caza.acabada()) {
            // el microscopio no se fía de quien termina en un abrir y cerrar de ojos
            if (caza.ganada())
                mandarCallando(MicroscopioBlockEntity.CAZADO, 0);
            else
                mandarCallando(MicroscopioBlockEntity.ESCAPA, 0);
            caza = null;
        }
    }

    @Override
    public void onClose() {
        if (caza != null)
            mandarCallando(MicroscopioBlockEntity.ESCAPA, 0);
        super.onClose();
    }

    @Override
    protected int alto() {
        return switch (aparato()) {
            case MicroscopioBlockEntity m -> 200;
            case CentrifugadoraBlockEntity c -> 126;
            case BiorreactorBlockEntity b -> 196;
            case DifusorBlockEntity d -> 150;
            case null, default -> 98;
        };
    }

    @Override
    protected String estado() {
        AparatoBlockEntity a = aparato();
        return switch (a) {
            case null -> "";
            case MicroscopioBlockEntity m -> caza != null ? "¡A por ellos!" : m.enMarcha() ? "Encendido" : "Sin energía";
            case CentrifugadoraBlockEntity c -> c.enMarcha() ? "Girando" : c.cesta.ver(0).isEmpty() ? "Sin muestras" : c.fe() < CentrifugadoraBlockEntity.GASTO ? "Sin energía" : "Lleno";
            case BiorreactorBlockEntity b -> b.enMarcha() ? "Cultivando" : "Parado";
            case DifusorBlockEntity d -> d.enMarcha() ? "Echando cura" : d.segundos() <= 0 ? "Sin cura" : "Sin energía";
            default -> a.enMarcha() ? "Rociando" : a.fe() < ArcoBlockEntity.GASTO * 4 ? "Sin energía" : "Listo";
        };
    }

    @Override
    protected int colorEstado() {
        AparatoBlockEntity a = aparato();
        return a != null && (a.enMarcha() || a instanceof ArcoBlockEntity && a.fe() >= ArcoBlockEntity.GASTO * 4) ? VERDE : NARANJA;
    }

    @Override
    protected void dibujar(GuiGraphics g, int x, int y) {
        AparatoBlockEntity a = aparato();
        if (a == null)
            return;
        barra(g, x + 8, y + 22, W - 16, "Energía", num(a.fe()) + " FE", a.fe() / (float) a.capacidad(), ENERGIA);
        switch (a) {
            case MicroscopioBlockEntity m -> microscopio(g, x, y, m);
            case CentrifugadoraBlockEntity c -> centrifugadora(g, x, y, c);
            case BiorreactorBlockEntity b -> biorreactor(g, x, y, b);
            case DifusorBlockEntity d -> difusor(g, x, y, d);
            default -> {
                g.drawString(font, "Pasa por debajo y te quita la", x + 8, y + 46, GRIS, false);
                g.drawString(font, "infección que acabas de coger.", x + 8, y + 56, GRIS, false);
                g.drawString(font, "Por encima del " + ArcoBlockEntity.HASTA + " % hace falta", x + 8, y + 70, APAGADO, false);
                g.drawString(font, "la cura. Gasta " + ArcoBlockEntity.GASTO + " FE/t.", x + 8, y + 80, APAGADO, false);
            }
        }
    }

    private void cargar(GuiGraphics g, int x, int y, ConCesta c) {
        int w = (W - 20) / 2;
        if (boton(g, x + 8, y, w, "Meter", false, LINEA))
            mandar(ConCesta.METER, 0);
        if (boton(g, x + 12 + w, y, w, hasShiftDown() ? "Sacar todo" : "Sacar", false, LINEA))
            mandar(hasShiftDown() ? ConCesta.SACAR_TODO : ConCesta.SACAR, 0);
    }

    // ------------------------------------------------------------------ el microscopio

    private void microscopio(GuiGraphics g, int x, int y, MicroscopioBlockEntity m) {
        int cx = x + 8 + Caza.R + 2, cy = y + 44 + Caza.R + 2, tx = x + 146;
        ItemStack s = m.muestra();
        boolean clic = tocado();
        Caza.fondo(g, cx, cy, ticks, s.isEmpty() && caza == null);
        if (caza != null) {
            caza.dibujar(g, cx, cy, minecraft.getTimer().getGameTimeDeltaPartialTick(false));
            if (clic)
                caza.clic(mx - cx, my - cy);
        } else if (s.isEmpty()) {
            centro(g, "Pon una muestra", cx, cy - 8, GRIS);
            centro(g, "de virus", cx, cy + 3, GRIS);
        } else {
            Caza.virus(g, cx, cy - 12, 40 + 2 * Mth.sin(ticks * 0.15f), (ticks + minecraft.getTimer().getGameTimeDeltaPartialTick(false)) * 1.5f, 0xFF000000 | MuestraItem.cepa(s).color);
            centro(g, MuestraItem.cepa(s).nombre, cx, cy + 18, 0xFF000000 | MuestraItem.cepa(s).color);
            centro(g, m.tiene(MuestraItem.cepa(s)) ? "ya la tienes aislada" : "sin aislar", cx, cy + 29, m.tiene(MuestraItem.cepa(s)) ? VERDE : NARANJA);
        }
        Caza.anillo(g, cx, cy);
        // a la derecha: el tiempo y los que quedan, o las cepas que ya están
        if (caza != null) {
            g.drawString(font, "Quedan", tx, y + 46, GRIS, false);
            g.drawString(font, caza.quedan() + " virus", tx, y + 56, 0xFFFFFFFF, false);
            g.drawString(font, "Tiempo", tx, y + 74, GRIS, false);
            g.drawString(font, String.format("%.1f s", caza.tiempo() / 20f).replace('.', ','), tx, y + 84, caza.tiempo() < 120 ? ROJO : 0xFFFFFFFF, false);
            g.fill(tx, y + 95, tx + 56, y + 99, OSCURO);
            g.fill(tx, y + 95, tx + 56 * caza.tiempo() / caza.total(), y + 99, caza.tiempo() < 120 ? ROJO : LINEA);
            g.drawString(font, "Clic en los", tx, y + 112, APAGADO, false);
            g.drawString(font, "virus. Si das", tx, y + 122, APAGADO, false);
            g.drawString(font, "a una célula", tx, y + 132, APAGADO, false);
            g.drawString(font, "pierdes 3 s", tx, y + 142, APAGADO, false);
            if (boton(g, tx, y + 156, 56, "Dejarlo", false, ROJO)) {
                pulsar();
                mandarCallando(MicroscopioBlockEntity.ESCAPA, 0);
                caza = null;
            }
        } else {
            hueco(g, tx, y + 44, s);
            g.drawString(font, s.isEmpty() ? "vacío" : "×" + s.getCount(), tx + 24, y + 50, s.isEmpty() ? APAGADO : 0xFFFFFFFF, false);
            g.drawString(font, "Cepas", tx, y + 70, GRIS, false);
            String[] corto = { "Humana", "Animal", "Trepadora", "Esporas" };
            for (int i = 0; i < Cepa.NECESARIAS; i++) {
                Cepa c = Cepa.values()[i];
                boolean ya = m.tiene(c);
                int fy = y + 81 + i * 12;
                g.fill(tx, fy, tx + 7, fy + 7, ya ? 0xFF000000 | c.color : SOMBRA);
                g.fill(tx + 1, fy + 1, tx + 6, fy + 6, ya ? 0xFF000000 | c.color : OSCURO);
                g.drawString(font, corto[i], tx + 10, fy, ya ? 0xFFFFFFFF : APAGADO, false);
            }
            boolean puede = !s.isEmpty() && m.fe() >= MicroscopioBlockEntity.GASTO;
            if (boton(g, tx, y + 134, 56, "Mirar", puede, LINEA) && puede) {
                mandar(MicroscopioBlockEntity.MIRAR, 0);
                caza = new Caza(MuestraItem.cepa(s), minecraft);
            }
            hueco(g, tx, y + 153, m.cesta.ver(1));
            g.drawString(font, "Fórmula", tx + 23, y + 159, m.completo() ? CIAN : APAGADO, false);
        }
        int w = (W - 24) / 3;
        if (boton(g, x + 8, y + 178, w - 6, "Meter", false, LINEA) && caza == null)
            mandar(ConCesta.METER, 0);
        if (boton(g, x + 6 + w, y + 178, w - 6, "Sacar", false, LINEA) && caza == null)
            mandar(hasShiftDown() ? ConCesta.SACAR_TODO : m.cesta.ver(1).isEmpty() ? ConCesta.SACAR_TODO : ConCesta.SACAR, 0);
        if (boton(g, x + 4 + 2 * w, y + 178, w + 12, "Imprimir", m.completo(), CIAN) && caza == null) {
            if (m.completo())
                mandar(MicroscopioBlockEntity.IMPRIMIR, 0);
            else
                pulsar();
        }
    }

    private void centro(GuiGraphics g, String s, int x, int y, int color) {
        g.drawString(font, s, x - font.width(s) / 2, y, color, false);
    }

    // ------------------------------------------------------------------ la centrifugadora

    private void centrifugadora(GuiGraphics g, int x, int y, CentrifugadoraBlockEntity c) {
        hueco(g, x + 24, y + 54, c.cesta.ver(0));
        hueco(g, x + W - 44, y + 54, c.cesta.ver(1));
        // el tambor visto desde arriba, y alrededor el avance
        int cx = x + W / 2, cy = y + 64;
        float a = c.avance(), giro = Mth.lerp(minecraft.getTimer().getGameTimeDeltaPartialTick(false), c.giroAntes, c.giro) * Mth.DEG_TO_RAD;
        for (int i = 0; i < 60; i++) {
            double t = -Math.PI / 2 + i * Math.PI * 2 / 60;
            int px = cx + (int) Math.round(Math.cos(t) * 20), py = cy + (int) Math.round(Math.sin(t) * 20);
            g.fill(px - 1, py - 1, px + 1, py + 1, i < a * 60 ? LINEA : 0xFF2A3440);
        }
        for (int i = -15; i <= 15; i++) {
            int q = (int) Math.sqrt(225 - i * i);
            g.fill(cx - q, cy + i, cx + q, cy + i + 1, 0xFF2A3440);
        }
        for (int i = 0; i < 8; i++) {
            double t = giro + i * Math.PI / 4;
            int px = cx + (int) Math.round(Math.cos(t) * 11), py = cy + (int) Math.round(Math.sin(t) * 11);
            g.fill(px - 2, py - 2, px + 2, py + 2, i % 2 == 0 ? CIAN : 0xFFD8486A);
        }
        g.fill(cx - 2, cy - 2, cx + 2, cy + 2, 0xFFDEE2E3);
        centro(g, "Muestra", x + 34, y + 78, GRIS);
        centro(g, "Anticuerpos", x + W - 34, y + 78, GRIS);
        centro(g, "1 muestra da 2 anticuerpos", x + W / 2, y + 91, APAGADO);
        cargar(g, x, y + 104, c);
    }

    // ------------------------------------------------------------------ el biorreactor

    private void biorreactor(GuiGraphics g, int x, int y, BiorreactorBlockEntity b) {
        int w = (W - 16 - 12) / 4;
        for (Mezcla m : Mezcla.values()) {
            int bx = x + 8 + m.ordinal() * (w + 4);
            boolean puesta = b.mezcla() == m, sobre = mx >= bx && mx < bx + w && my >= y + 43 && my < y + 65;
            g.fill(bx, y + 43, bx + w, y + 65, puesta ? m.color : sobre ? ACERO : SOMBRA);
            g.fill(bx + 1, y + 44, bx + w - 1, y + 64, puesta ? 0xFF2A3A48 : 0xFF222C38);
            g.renderItem(m.sale(), bx + w / 2 - 8, y + 46);
            if (sobre && tocado())
                mandar(BiorreactorBlockEntity.ELEGIR, m.ordinal());
        }
        Mezcla m = b.mezcla();
        g.drawString(font, m.nombre, x + 8, y + 70, m.color, false);
        // el tanque, con su líquido y sus burbujas
        int tx = x + W - 48, ty = y + 72, tw = 36, th = 82, lleno = Math.round((th - 4) * b.nivel), c = 0xFF000000 | (int) (b.rojo * 255) << 16 | (int) (b.verde * 255) << 8 | (int) (b.azul * 255);
        g.fill(tx - 2, ty - 3, tx + tw + 2, ty, ACERO);
        g.fill(tx - 2, ty + th, tx + tw + 2, ty + th + 4, ACERO);
        g.fill(tx, ty, tx + tw, ty + th, 0xFF5C7480);
        g.fill(tx + 1, ty, tx + tw - 1, ty + th, OSCURO);
        g.fillGradient(tx + 2, ty + th - lleno, tx + tw - 2, ty + th, c, 0xFF000000 | (c >> 1 & 0x7F7F7F));
        for (int i = 0; i < 9 && b.enMarcha(); i++) {
            float k = ((ticks + minecraft.getTimer().getGameTimeDeltaPartialTick(false)) * (0.012f + i % 3 * 0.005f) + i * 0.37f) % 1;
            int px = tx + 5 + i * 7 % (tw - 10), py = ty + th - 3 - (int) (k * (lleno - 4)), q = 1 + i % 3 / 2;
            g.fill(px, py, px + q, py + q, 0xB0FFFFFF);
        }
        g.fill(tx + 4, ty + 4, tx + 6, ty + th - 6, 0x30FFFFFF);
        // lo que pide
        int fy = y + 82;
        for (Mezcla.Parte p : m.partes) {
            int hay = b.hay(p);
            hueco(g, x + 8, fy, p.pila().copyWithCount(1));
            g.drawString(font, font.plainSubstrByWidth(p.pila().getHoverName().getString(), 88), x + 32, fy + 1, 0xFFFFFFFF, false);
            g.drawString(font, hay + " / " + p.cuantos(), x + 32, fy + 11, hay >= p.cuantos() ? VERDE : NARANJA, false);
            fy += 22;
        }
        if (m.formula)
            g.drawString(font, b.formula() ? "Con la fórmula puesta" : "Le falta la fórmula", x + 8, y + 149, b.formula() ? CIAN : NARANJA, false);
        else
            g.drawString(font, "No necesita fórmula", x + 8, y + 149, APAGADO, false);
        if (b.enMarcha()) {
            g.fill(x + 8, y + 161, x + W - 58, y + 167, OSCURO);
            g.fill(x + 9, y + 162, x + 9 + Math.round((W - 68) * b.avance()), y + 166, m.color);
        } else {
            String f = b.falta();
            g.drawString(font, font.plainSubstrByWidth(f == null ? "Preparado" : f, 150), x + 8, y + 161, f == null ? VERDE : NARANJA, false);
        }
        hueco(g, x + W - 40, y + 158, b.cesta.ver(BiorreactorBlockEntity.SALE));
        cargar(g, x, y + 176, b);
    }

    // ------------------------------------------------------------------ el difusor

    private void difusor(GuiGraphics g, int x, int y, DifusorBlockEntity d) {
        int de = DifusorBlockEntity.MENOR, a = DifusorBlockEntity.MAYOR;
        g.drawString(font, "Hasta dónde llega la niebla", x + 8, y + 44, GRIS, false);
        if (boton(g, x + 8, y + 55, 16, "-", false, LINEA))
            mandar(DifusorBlockEntity.RADIO, d.radio() - (hasShiftDown() ? 8 : 1));
        g.fill(x + 26, y + 55, x + W - 26, y + 71, OSCURO);
        g.fill(x + 27, y + 56, x + 29 + (W - 56) * (d.radio() - de) / (a - de), y + 70, 0xFF2C7E94);
        centro(g, d.radio() + " bloques", x + W / 2, y + 59, 0xFFFFFFFF);
        if (tocado() && mx >= x + 27 && mx < x + W - 27 && my >= y + 55 && my < y + 71)
            mandar(DifusorBlockEntity.RADIO, de + Math.round((mx - x - 27) * (a - de) / (float) (W - 56)));
        if (boton(g, x + W - 24, y + 55, 16, "+", false, LINEA))
            mandar(DifusorBlockEntity.RADIO, d.radio() + (hasShiftDown() ? 8 : 1));
        hueco(g, x + 8, y + 80, d.cesta.ver(0));
        int s = d.segundos();
        g.drawString(font, s <= 0 ? "No le queda cura" : "Le queda cura para " + s / 60 + ":" + (s % 60 < 10 ? "0" : "") + s % 60, x + 34, y + 81, s <= 0 ? NARANJA : CIAN, false);
        g.drawString(font, "Gasta " + d.gasto() + " FE/t", x + 34, y + 92, GRIS, false);
        g.drawString(font, "Cura el terreno, a los enfermos y a los", x + 8, y + 105, APAGADO, false);
        g.drawString(font, "infectados que pillen dentro.", x + 8, y + 115, APAGADO, false);
        cargar(g, x, y + 128, d);
    }

    private void mandar(int campo, int valor) {
        pulsar();
        mandarCallando(campo, valor);
    }

    private void mandarCallando(int campo, int valor) {
        PacketDistributor.sendToServer(new Red.Ajuste(pos, campo, valor));
    }
}
