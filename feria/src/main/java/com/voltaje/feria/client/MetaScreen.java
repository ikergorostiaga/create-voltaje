package com.voltaje.feria.client;

import java.util.List;

import com.voltaje.feria.carrera.MetaBlockEntity;
import com.voltaje.feria.carrera.MetaBlockEntity.Estado;
import com.voltaje.feria.carrera.Trazada;
import com.voltaje.feria.red.Red;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

/** La torre de control: el mapa del circuito, grabar la vuelta, asfaltar, cómo es la carrera y los récords. */
public class MetaScreen extends PantallaFeria {

    private static final int APAGADO = 0xFF6C7884, ENERGIA = 0xFFE8503A;
    private final BlockPos pos;
    private EditBox nombre;

    MetaScreen(BlockPos pos) {
        super(Component.empty());
        this.pos = pos;
        PacketDistributor.sendToServer(new Red.Ajuste(pos, MetaBlockEntity.PEDIR, 0));
    }

    private MetaBlockEntity meta() {
        return minecraft.level != null && minecraft.level.getBlockEntity(pos) instanceof MetaBlockEntity m ? m : null;
    }

    @Override
    protected void init() {
        MetaBlockEntity m = meta();
        nombre = new EditBox(font, (width - W) / 2 + 8, (height - alto()) / 2 + 4, 118, 10, Component.literal("Nombre"));
        nombre.setBordered(false);
        nombre.setMaxLength(24);
        nombre.setValue(m == null ? "" : m.nombre());
        addRenderableWidget(nombre);
    }

    @Override
    public void removed() {
        MetaBlockEntity m = meta();
        if (m != null && !nombre.getValue().equals(m.nombre()))
            PacketDistributor.sendToServer(new Red.Nombre(pos, nombre.getValue()));
        super.removed();
    }

    @Override
    public void tick() {
        if (meta() == null || minecraft.player.distanceToSqr(pos.getCenter()) > 90)
            onClose();
    }

    @Override
    public boolean mouseClicked(double x, double y, int boton) {
        setFocused(null);
        nombre.setFocused(false);
        if (nombre.mouseClicked(x, y, boton)) {
            setFocused(nombre);
            nombre.setFocused(true);
        }
        return super.mouseClicked(x, y, boton);
    }

    @Override
    public boolean keyPressed(int tecla, int scan, int mods) {
        if (nombre.isFocused() && tecla != 256) {
            if (tecla == 257)
                nombre.setFocused(false);
            return nombre.keyPressed(tecla, scan, mods) || true;
        }
        return super.keyPressed(tecla, scan, mods);
    }

    @Override
    protected int alto() {
        return 214;
    }

    @Override
    protected String estado() {
        MetaBlockEntity m = meta();
        return m == null ? "" : m.asfaltando() >= 0 ? "Asfaltando: " + m.asfaltando() + " %" : m.estadoVisto();
    }

    @Override
    protected int colorEstado() {
        MetaBlockEntity m = meta();
        return m != null && m.hayCircuito() && m.fe() >= MetaBlockEntity.GASTO ? VERDE : NARANJA;
    }

    private void mandar(int campo, int valor) {
        pulsar();
        PacketDistributor.sendToServer(new Red.Ajuste(pos, campo, valor));
    }

    private void cuenta(GuiGraphics g, int x, int y, String que, int vale, int campo, int paso) {
        g.drawString(font, que, x, y + 4, GRIS, false);
        if (boton(g, x + 48, y, 16, "-", false, VERDE))
            mandar(campo, vale - paso);
        g.drawCenteredString(font, String.valueOf(vale), x + 76, y + 4, 0xFFFFFFFF);
        if (boton(g, x + 88, y, 16, "+", false, VERDE))
            mandar(campo, vale + paso);
    }

    @Override
    protected void dibujar(GuiGraphics g, int x, int y) {
        MetaBlockEntity m = meta();
        if (m == null)
            return;
        barra(g, x + 8, y + 21, W - 16, "Energía", num(m.fe()) + " FE", m.fe() / (float) m.capacidad(), ENERGIA);
        Trazada t = CarreraCliente.trazada(pos);
        CarreraCliente.mapa(g, x + 8, y + 41, 84, t, null, 0);
        if (t == null) {
            g.drawCenteredString(font, "Todavía no", x + 50, y + 74, APAGADO);
            g.drawCenteredString(font, "hay circuito", x + 50, y + 84, APAGADO);
        } else {
            String s = Math.round(m.largo()) + " bloques";
            g.drawString(font, s, x + 12, y + 114, GRIS, false);
        }
        int cx = x + 98;
        cuenta(g, cx, y + 41, "Vueltas", m.vueltas, MetaBlockEntity.LAPS, 1);
        cuenta(g, cx, y + 58, "Rivales", m.rivales, MetaBlockEntity.CUANTOS, 1);
        cuenta(g, cx, y + 75, "Ancho", m.ancho, MetaBlockEntity.ANCHO, 2);
        for (int i = 0; i < 3; i++)
            if (boton(g, cx + i * 35, y + 92, 34, MetaBlockEntity.DIFICULTADES[i], m.dificultad == i, i == 0 ? VERDE : i == 1 ? NARANJA : ROJO))
                mandar(MetaBlockEntity.NIVEL, i);
        if (boton(g, cx, y + 109, 104, "Carreras solas: " + (m.sola ? "sí" : "no"), m.sola, VERDE))
            mandar(MetaBlockEntity.SOLA, m.sola ? 0 : 1);
        boolean graba = m.fase() == Estado.ESPERA || m.fase() == Estado.GRABANDO, corre = m.fase() == Estado.PARRILLA || m.fase() == Estado.CARRERA;
        if (boton(g, x + 8, y + 129, 95, graba ? "Dejar de grabar" : m.hayCircuito() ? "Grabar otro" : "Grabar circuito", graba || !m.hayCircuito(), graba ? NARANJA : VERDE))
            mandar(MetaBlockEntity.GRABAR, 0);
        if (boton(g, x + 107, y + 129, 95, m.asfaltando() >= 0 ? "Parar la obra" : "Asfaltar la pista", m.asfaltando() >= 0, NARANJA))
            mandar(MetaBlockEntity.ASFALTAR, 0);
        if (boton(g, x + 8, y + 147, W - 16, corre ? "Suspender la carrera" : "¡Empezar una carrera!", corre || m.hayCircuito(), corre ? ROJO : LINEA)) {
            mandar(MetaBlockEntity.CARRERA, 0);
            if (!corre && m.hayCircuito())
                onClose();
        }
        String que = !m.falta().isEmpty() ? m.falta() : graba ? "Cruza la meta en un vehículo y da una vuelta entera" : !m.hayCircuito() ? "Con Grabar, el circuito es la vuelta que tú des" : null;
        if (que != null) {
            var l = font.split(Component.literal(que), W - 16);
            for (int i = 0; i < Math.min(2, l.size()); i++)
                g.drawString(font, l.get(i), x + 8, y + 168 + i * 10, !m.falta().isEmpty() ? ROJO : GRIS, false);
            return;
        }
        List<MetaBlockEntity.Marca> r = m.marcas();
        g.drawString(font, "Récords", x + 8, y + 167, LINEA, false);
        if (r.isEmpty())
            g.drawString(font, "Nadie ha dado una vuelta todavía", x + 8, y + 178, APAGADO, false);
        for (int i = 0; i < Math.min(3, r.size()); i++) {
            g.drawString(font, (i + 1) + "  " + font.plainSubstrByWidth(r.get(i).nombre(), 80), x + 8, y + 178 + i * 11, i == 0 ? 0xFFFFD24A : i == 1 ? 0xFFD8E0E8 : 0xFFE09858, false);
            g.drawString(font, MetaBlockEntity.tiempo(r.get(i).ticks()), x + 104, y + 178 + i * 11, 0xFFFFFFFF, false);
            String v = font.plainSubstrByWidth(r.get(i).vehiculo(), 50);
            g.drawString(font, v, x + W - 8 - font.width(v), y + 178 + i * 11, APAGADO, false);
        }
    }
}
