package com.voltaje.enjambre.client;

import java.util.ArrayList;
import java.util.List;

import com.voltaje.enjambre.ser.Ataque;
import com.voltaje.enjambre.ser.Cuerpo;
import com.voltaje.enjambre.ser.Devorar;
import com.voltaje.enjambre.ser.Habilidad;
import com.voltaje.enjambre.ser.Ordenes;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;

/** La rueda que sale al mantener la tecla: se apunta a algo y se suelta. */
public class RuedaScreen extends Screen {

    /** Un trozo de la rueda: lo que es, si ya lo sabe, si está puesto y lo que pide al elegirlo. */
    private record Trozo(String icono, Component nombre, Component que, int color, boolean sabe, boolean puesto, int orden, int dato) {
    }

    /** En vez de pedirle algo al servidor, abre la pantalla de las criaturas. */
    private static final int CRIATURAS = -1, CRIAS = -2;

    private final List<Trozo> trozos = new ArrayList<>();
    private int ticks = 0, sobre = -1, antes = -2;

    public RuedaScreen() {
        super(Component.translatable("rueda.voltaje_enjambre.titulo"));
    }

    @Override
    protected void init() {
        trozos.clear();
        Cuerpo c = Cuerpo.alien(minecraft.player);
        if (c == null)
            return;
        for (Ataque a : Ataque.TODOS)
            trozos.add(new Trozo(a.habilidad.id, a.texto(), c.sabe(a.habilidad) ? Component.translatable("rueda.voltaje_enjambre.ataque", (int) a.masa) : sin(), 0xFF6A4C, c.sabe(a.habilidad), c.ataque == a.ordinal(), Ordenes.ELEGIR_ATAQUE, a.ordinal()));
        if (c.sabe(Habilidad.VISION))
            trozos.add(new Trozo("vision", Habilidad.VISION.texto(), Component.translatable(c.vista ? "rueda.voltaje_enjambre.quitar" : "rueda.voltaje_enjambre.poner"), 0xFFE04C, true, c.vista, Ordenes.VISTA, 0));
        if (c.sabe(Habilidad.LIQUIDO))
            trozos.add(new Trozo("liquido", Habilidad.LIQUIDO.texto(), Component.translatable(c.liquido ? "rueda.voltaje_enjambre.seco" : "rueda.voltaje_enjambre.liquido"), 0x5C9CFF, true, c.liquido, Ordenes.LIQUIDO, 0));
        if (c.sabe(Habilidad.COPIA))
            trozos.add(new Trozo("copia", Component.translatable(c.criatura.isEmpty() ? "rueda.voltaje_enjambre.criaturas" : "rueda.voltaje_enjambre.volver"), Component.translatable(c.criatura.isEmpty() ? "rueda.voltaje_enjambre.criaturas.que" : "rueda.voltaje_enjambre.volver.que"), 0xB0E05C, true,
                    !c.criatura.isEmpty(), c.criatura.isEmpty() ? CRIATURAS : Ordenes.CRIATURA, -1));
        if (c.sabe(Habilidad.CRIAS))
            trozos.add(new Trozo("crias", Habilidad.CRIAS.texto(), Component.translatable("rueda.voltaje_enjambre.crias"), 0x8CC8FF, true, false, CRIAS, 0));
        if (c.sabe(Habilidad.TITAN))
            trozos.add(new Trozo("titan", Habilidad.TITAN.texto(), Component.translatable(c.titan ? "rueda.voltaje_enjambre.encoger" : "rueda.voltaje_enjambre.titan", (int) com.voltaje.enjambre.ser.Titan.HACE_FALTA), 0xFF8A3C, true, c.titan, Ordenes.TITAN, 0));
        for (Devorar d : Devorar.TODOS)
            trozos.add(new Trozo("modo_" + d.id, d.texto(), d.sabido(c) ? Component.translatable("devorar.voltaje_enjambre." + d.id + ".que") : sin(), 0x3CE8C8, d.sabido(c), Devorar.de(c) == d, Ordenes.MODO, d.ordinal()));
    }

    private static Component sin() {
        return Component.translatable("rueda.voltaje_enjambre.sin");
    }

    @Override
    public void tick() {
        ticks++;
        if (Cuerpo.alien(minecraft.player) == null)
            onClose();
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float pt) {
        g.fill(0, 0, width, height, 0x50000000);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        super.render(g, mx, my, pt);
        int n = trozos.size();
        if (n == 0)
            return;
        float cx = width / 2f, cy = height / 2f - 14, abre = Mth.clamp((ticks + pt) / 4, 0, 1), k = 1 - (1 - abre) * (1 - abre), paso = Mth.TWO_PI / n, dx = mx - cx, dy = my - cy, lejos = Mth.sqrt(dx * dx + dy * dy);
        float a = (float) Mth.atan2(dx, -dy);
        // el primer ataque empieza arriba, y los modos siguen dando la vuelta
        float empieza = -paso / 2;
        sobre = lejos < 30 ? -1 : Math.floorMod(Mth.floor((a - empieza) / paso), n);
        if (sobre != antes && antes != -2)
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK.value(), 1.9f, 0.1f));
        antes = sobre;
        Cuerpo c = Cuerpo.de(minecraft.player);
        for (int i = 0; i < n; i++) {
            Trozo t = trozos.get(i);
            boolean si = i == sobre;
            float a0 = empieza + i * paso + 0.02f, a1 = a0 + paso - 0.04f, r0 = 36 * k, r1 = (si ? 90 : 84) * k;
            int base = t.sabe ? si ? 0xE82A3A48 : 0xD81A222C : si ? 0xC81A2026 : 0xB0101418;
            Trazo.sector(g, cx, cy, r0, r1, a0, a1, base, base);
            Trazo.sector(g, cx, cy, r1, r1 + 2.5f, a0, a1, 0xFF000000 | (t.sabe ? t.color : 0x3A424A), 0xFF000000 | (t.sabe ? t.color : 0x3A424A));
            if (t.puesto)
                Trazo.sector(g, cx, cy, r0, r0 + 4, a0, a1, 0xFF000000 | c.color, 0xFF000000 | c.color);
            float m = (a0 + a1) / 2, r = (r0 + r1) / 2 + 2;
            Trazo.icono(g, t.icono, cx + Mth.sin(m) * r, cy - Mth.cos(m) * r, (si ? 28 : 22) * k, t.sabe ? 0xFFFFFFFF : 0xFF4A545E);
        }
        Trazo.hexagono(g, cx, cy, 30 * k, sobre < 0 ? 0xF02A3A48 : 0xE01A222C);
        Trazo.marcoHexagono(g, cx, cy, 30 * k, 1.5f, 0xFF000000 | c.color);
        g.flush();
        if (sobre < 0) {
            g.drawCenteredString(font, Component.translatable("rueda.voltaje_enjambre.evolucion"), (int) cx, (int) cy - 4, 0xFFFFFFFF);
            return;
        }
        Trozo t = trozos.get(sobre);
        Trazo.icono(g, t.icono, cx, cy, 30, t.sabe ? 0xFF000000 | t.color : 0xFF5A646E);
        g.drawCenteredString(font, t.nombre, (int) cx, (int) cy + 96, t.sabe ? 0xFFFFFFFF : 0xFF9AA8B4);
        int y = (int) cy + 107;
        for (FormattedCharSequence s : font.split(t.que, Math.min(420, width - 20))) {
            g.drawCenteredString(font, s, (int) cx, y, 0xFFB8C4CE);
            y += 10;
        }
    }

    private void elige() {
        if (sobre < 0 || sobre >= trozos.size()) {
            minecraft.setScreen(new EvolucionScreen());
            return;
        }
        Trozo t = trozos.get(sobre);
        if (t.orden == CRIATURAS) {
            minecraft.setScreen(new CriaturasScreen());
            return;
        }
        if (t.orden == CRIAS) {
            minecraft.setScreen(new CriasScreen());
            return;
        }
        if (t.sabe)
            EnjambreCliente.orden(t.orden, t.dato);
        onClose();
    }

    @Override
    public boolean keyReleased(int tecla, int scan, int mods) {
        if (EnjambreCliente.EVOLUCION.matches(tecla, scan)) {
            // si se suelta sin haber movido el ratón, no se cambia nada
            if (sobre < 0 && ticks < 12)
                onClose();
            else
                elige();
            return true;
        }
        return super.keyReleased(tecla, scan, mods);
    }

    @Override
    public boolean mouseClicked(double x, double y, int boton) {
        elige();
        return true;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
