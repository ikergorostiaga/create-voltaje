package com.voltaje.espacio.client;

import java.util.List;

import com.voltaje.espacio.mundo.Astro;
import com.voltaje.espacio.portal.PortalEstelarBlockEntity;
import com.voltaje.espacio.portal.PortalEstelarBlockEntity.Destino;
import com.voltaje.espacio.portal.PortalEstelarBlockEntity.Fase;
import com.voltaje.espacio.red.Red;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

/** La pantalla del portal estelar: su nombre, la lista de los demás y el botón de abrir. */
class PortalScreen extends PantallaEspacial {

    private static final int FILAS = 5, ALTO_FILA = 18, Y_LISTA = 54;

    private final BlockPos pos;
    private EditBox nombre;
    private String antes;
    private int desde = 0;

    PortalScreen(BlockPos pos, PortalEstelarBlockEntity be) {
        super(Component.literal(be.nombre()));
        this.pos = pos;
        antes = be.suNombre();
    }

    private PortalEstelarBlockEntity portal() {
        return minecraft.level != null && minecraft.level.getBlockEntity(pos) instanceof PortalEstelarBlockEntity p ? p : null;
    }

    @Override
    protected int alto() {
        return 208;
    }

    @Override
    protected void init() {
        super.init();
        String n = nombre != null ? nombre.getValue() : antes;
        nombre = new EditBox(font, (width - W) / 2 + 12, (height - alto()) / 2 + 25, W - 24, 12, Component.literal("Nombre"));
        nombre.setBordered(false);
        nombre.setMaxLength(PortalEstelarBlockEntity.MAX_NOMBRE);
        nombre.setTextColor(0xFFFFFFFF);
        nombre.setValue(n);
        addRenderableWidget(nombre);
    }

    @Override
    public void tick() {
        if (portal() == null || minecraft.player.distanceToSqr(pos.getCenter()) > 100)
            onClose();
    }

    @Override
    protected String estado() {
        PortalEstelarBlockEntity p = portal();
        return p == null ? "" : p.que();
    }

    @Override
    protected int colorEstado() {
        PortalEstelarBlockEntity p = portal();
        return p == null || p.mal() ? NARANJA : p.fase() == Fase.CERRADO ? GRIS : VERDE;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float pt) {
        super.renderBackground(g, mx, my, pt);
        int x = (width - W) / 2, y = (height - alto()) / 2;
        g.fill(x + 8, y + 21, x + W - 8, y + 37, OSCURO);
        g.fill(x + 8, y + 36, x + W - 8, y + 37, CIAN);
    }

    @Override
    protected void dibujar(GuiGraphics g, int x, int y) {
        PortalEstelarBlockEntity p = portal();
        if (p == null)
            return;
        List<Destino> l = p.destinos();
        Destino va = p.elegido();
        boolean libre = p.fase() == Fase.CERRADO;
        g.drawString(font, "Adónde", x + 8, y + 42, GRIS, false);
        g.fill(x + 8, y + Y_LISTA, x + W - 8, y + Y_LISTA + FILAS * ALTO_FILA, OSCURO);
        desde = Math.clamp(desde, 0, Math.max(0, l.size() - FILAS));
        if (l.isEmpty()) {
            g.drawCenteredString(font, "No hay más portales", x + W / 2, y + Y_LISTA + 30, NARANJA);
            g.drawCenteredString(font, "Pon otro donde quieras llegar", x + W / 2, y + Y_LISTA + 44, GRIS);
        }
        for (int i = 0; i < FILAS && desde + i < l.size(); i++) {
            Destino d = l.get(desde + i);
            int fy = y + Y_LISTA + i * ALTO_FILA, fin = x + W - 8 - (l.size() > FILAS ? 5 : 0);
            boolean este = d.equals(va), sobre = mx >= x + 8 && mx < fin && my >= fy && my < fy + ALTO_FILA;
            if (este || sobre)
                g.fill(x + 8, fy, fin, fy + ALTO_FILA, este ? 0xFF2A3A48 : 0xFF1A222C);
            if (este)
                g.fill(x + 8, fy, x + 10, fy + ALTO_FILA, CIAN);
            // una bolita del color de ese mundo
            int c = 0xFF000000 | d.color();
            g.fill(x + 15, fy + 6, x + 23, fy + 12, c);
            g.fill(x + 16, fy + 5, x + 22, fy + 13, c);
            g.fill(x + 16, fy + 6, x + 19, fy + 8, 0x80FFFFFF);
            String donde = font.plainSubstrByWidth(d.donde(), 76);
            g.drawString(font, font.plainSubstrByWidth(d.nombre(), fin - x - 36 - font.width(donde)), x + 28, fy + 5, este ? CIAN : 0xFFFFFFFF, false);
            g.drawString(font, donde, fin - 4 - font.width(donde), fy + 5, GRIS, false);
            if (sobre && libre && tocado()) {
                pulsar();
                mandar(0, desde + i);
            }
        }
        if (l.size() > FILAS) {
            int h = FILAS * ALTO_FILA, barra = Math.max(10, h * FILAS / l.size()), by = y + Y_LISTA + (h - barra) * desde / (l.size() - FILAS);
            g.fill(x + W - 12, by, x + W - 9, by + barra, ACERO);
        }
        int abajo = y + Y_LISTA + FILAS * ALTO_FILA;
        Astro a = va == null ? null : va.astro();
        String aviso = a != null && !a.aire ? "Allí no hay aire: ponte el traje" : va != null && a == null && va.color() == 0xFF5A2A ? "Allí quema: ten cuidado" : "Al abrirse sale una ola: no te pongas delante";
        g.drawString(font, font.plainSubstrByWidth(aviso, W - 16), x + 8, abajo + 5, a != null && !a.aire ? NARANJA : GRIS, false);
        barra(g, x + 8, abajo + 18, W - 16, "Energía", num(p.fe()) + " / " + num(p.capacidad()) + " FE", p.fe() / (float) p.capacidad(), p.fe() >= PortalEstelarBlockEntity.ABRIR ? CIAN : ROJO);
        // la raya de lo que cuesta abrirlo
        int raya = x + 9 + (W - 18) * (PortalEstelarBlockEntity.ABRIR / 1000) / (p.capacidad() / 1000);
        g.fill(raya, abajo + 27, raya + 1, abajo + 35, 0xFFFFFFFF);
        if (boton(g, x + 8, abajo + 41, 92, libre ? "Abrir" : "Cerrar", false, libre ? VERDE : ROJO)) {
            pulsar();
            mandar(1, 0);
        }
        if (boton(g, x + 104, abajo + 41, W - 112, p.solo() ? "Se cierra solo" : "Hasta cerrarlo", p.solo(), CIAN)) {
            pulsar();
            mandar(2, p.solo() ? 0 : 1);
        }
        if (my >= abajo + 18 && my < abajo + 36 && mx >= x + 8 && mx < x + W - 8)
            g.renderComponentTooltip(font, List.of(Component.literal("Abrirlo: " + num(PortalEstelarBlockEntity.ABRIR) + " FE"), Component.literal("Abierto: " + num(PortalEstelarBlockEntity.MANTENER) + " FE por tick"),
                    Component.literal("Lo paga todo el que llama")), mx, my);
        else if (my >= abajo + 41 && my < abajo + 57 && mx >= x + 104 && mx < x + W - 8)
            g.renderTooltip(font, Component.literal(p.solo() ? "Se cierra a los " + PortalEstelarBlockEntity.SOLO / 20 + " segundos" : "Abierto hasta que lo cierres o se quede sin energía"), mx, my);
    }

    private void mandar(int campo, int valor) {
        PacketDistributor.sendToServer(new Red.Ajuste(pos, campo, valor));
    }

    @Override
    public boolean mouseClicked(double x, double y, int boton) {
        if (nombre.mouseClicked(x, y, boton)) {
            nombre.setFocused(true);
            setFocused(nombre);
            return true;
        }
        nombre.setFocused(false);
        return super.mouseClicked(x, y, boton);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double dx, double dy) {
        desde -= (int) Math.signum(dy);
        return true;
    }

    /** Escribiendo el nombre, la tecla del inventario es una letra más. */
    @Override
    public boolean keyPressed(int tecla, int scan, int mods) {
        if (nombre.isFocused() && tecla != 256) {
            if (tecla == 257 || tecla == 335)
                nombre.setFocused(false);
            else
                nombre.keyPressed(tecla, scan, mods);
            return true;
        }
        return super.keyPressed(tecla, scan, mods);
    }

    @Override
    public void removed() {
        super.removed();
        if (nombre != null && !nombre.getValue().equals(antes))
            PacketDistributor.sendToServer(new Red.Nombre(pos, nombre.getValue()));
    }
}
