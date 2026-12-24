package com.voltaje.espacio.client;

import com.voltaje.espacio.esclusa.CompuertaBlockEntity;
import com.voltaje.espacio.esclusa.CompuertaBlockEntity.Modo;
import com.voltaje.espacio.red.Red;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

/** Los ajustes de una compuerta: un dibujo de la esclusa vista desde arriba, cómo se abre y el botón de abrirla. */
public class EsclusaScreen extends PantallaEspacial {

    private final BlockPos pos;

    private EsclusaScreen(BlockPos pos) {
        super(Component.literal("Compuerta de esclusa"));
        this.pos = pos;
    }

    public static void abrir(BlockPos pos) {
        Minecraft.getInstance().setScreen(new EsclusaScreen(pos));
    }

    private CompuertaBlockEntity compuerta(BlockPos p) {
        return p != null && minecraft.level != null && minecraft.level.getBlockEntity(p) instanceof CompuertaBlockEntity c ? c : null;
    }

    @Override
    public void tick() {
        if (compuerta(pos) == null || minecraft.player.distanceToSqr(pos.getCenter()) > 100)
            onClose();
    }

    @Override
    protected int alto() {
        return 164;
    }

    @Override
    protected String estado() {
        CompuertaBlockEntity c = compuerta(pos);
        return c == null ? "" : c.ancho() == 0 ? "Mal puesta" : c.abriendose() ? "Abierta" : "Cerrada";
    }

    @Override
    protected int colorEstado() {
        CompuertaBlockEntity c = compuerta(pos);
        return c == null || c.ancho() == 0 ? ROJO : c.abriendose() ? VERDE : CIAN;
    }

    @Override
    protected void dibujar(GuiGraphics g, int x, int y) {
        CompuertaBlockEntity c = compuerta(pos);
        if (c == null)
            return;
        CompuertaBlockEntity otra = compuerta(c.pareja());
        plano(g, x + 8, y + 24, c, otra);
        String t = c.ancho() == 0 ? "Haz un rectángulo: 2 a 5 de alto" : c.modo() == Modo.INTERIOR ? "Puerta entre dos salas con aire" : otra == null ? "Pon otra compuerta enfrente" : "Esclusa: nunca se abren las dos";
        g.drawString(font, t, x + 8, y + 70, c.ancho() == 0 ? ROJO : otra == null && c.modo() != Modo.INTERIOR ? NARANJA : VERDE, false);
        int w = (W - 16 - 2) / 2, i = 0;
        for (Modo m : new Modo[] { Modo.AUTOMATICA, Modo.INTERIOR, Modo.BOTON, Modo.CERRADA }) {
            if (boton(g, x + 8 + i % 2 * (w + 2), y + 84 + i / 2 * 18, w, m.nombre, c.modo() == m, m == Modo.CERRADA ? ROJO : CIAN))
                mandar(0, m.ordinal());
            i++;
        }
        g.drawString(font, switch (c.modo()) {
            case AUTOMATICA -> "Se abre sola al acercarte";
            case BOTON -> "Clic derecho, botón o redstone";
            case CERRADA -> "No se abre de ninguna manera";
            case INTERIOR -> "Se abre sola y no espera a otra";
        }, x + 8, y + 123, GRIS, false);
        if (boton(g, x + 8, y + 140, W - 16, "Abrir esta compuerta", false, VERDE))
            mandar(1, 0);
    }

    /** Las dos puertas de lado, con sus hojas y su piloto, y la cámara en medio. */
    private void plano(GuiGraphics g, int x, int y, CompuertaBlockEntity c, CompuertaBlockEntity otra) {
        int w = W - 16, h = 40;
        g.fill(x, y, x + w, y + h, OSCURO);
        g.fill(x, y, x + w, y + 3, SOMBRA);
        g.fill(x, y + h - 3, x + w, y + h, SOMBRA);
        int a = otra == null ? x + w / 2 : x + 58, b = x + w - 58;
        if (otra != null) {
            g.fill(a, y + 3, b, y + h - 3, 0xFF1C2836);
            g.drawCenteredString(font, "Cámara", (a + b) / 2, y + 16, GRIS);
        }
        puerta(g, a, y, h, c);
        if (otra != null)
            puerta(g, b, y, h, otra);
        g.drawString(font, "Esta", a - 30, y + 16, 0xFFFFFFFF, false);
    }

    private void puerta(GuiGraphics g, int x, int y, int h, CompuertaBlockEntity c) {
        int medio = y + h / 2, hoja = h / 2 - 4, hueco = Math.round(c.abierta(1) * (hoja - 3));
        g.fill(x - 3, y + 3, x + 3, medio - hueco, ACERO);
        g.fill(x - 3, medio + hueco, x + 3, y + h - 3, ACERO);
        g.fill(x - 3, medio - hueco - 2, x + 3, medio - hueco, NARANJA);
        g.fill(x - 3, medio + hueco, x + 3, medio + hueco + 2, NARANJA);
        int luz = c.luz() == CompuertaBlockEntity.LIBRE ? VERDE : c.luz() == CompuertaBlockEntity.ESPERA ? NARANJA : ROJO;
        g.fill(x - 5, y - 1, x + 5, y + 3, luz);
    }

    private void mandar(int campo, int valor) {
        pulsar();
        PacketDistributor.sendToServer(new Red.Ajuste(pos, campo, valor));
    }
}
