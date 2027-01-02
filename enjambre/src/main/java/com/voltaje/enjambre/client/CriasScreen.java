package com.voltaje.enjambre.client;

import java.util.Comparator;
import java.util.List;

import com.mojang.blaze3d.platform.Lighting;
import com.voltaje.enjambre.ser.CriaEntity;
import com.voltaje.enjambre.ser.Crias;
import com.voltaje.enjambre.ser.Cuerpo;
import com.voltaje.enjambre.ser.Habilidad;
import com.voltaje.enjambre.ser.Ordenes;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;

/** Tus crías: cuántas hay, lo que hace cada una y los botones para mandarlas a la vez o de una en una. */
public class CriasScreen extends PantallaEnjambre {

    private static final int FILA = 31;
    private static final int[] COLOR = { 0xFF8CC8FF, 0xFFFF7A5C, 0xFFFFD25C, 0xFF8CE89C };
    private int ticks = 0;

    public CriasScreen() {
        super(Component.translatable("crias.voltaje_enjambre.titulo"));
    }

    private static Component t(String que, Object... a) {
        return Component.translatable("crias.voltaje_enjambre." + que, a);
    }

    private List<CriaEntity> crias() {
        List<CriaEntity> l = Crias.de(minecraft.player);
        l.sort(Comparator.comparingInt(CriaEntity::getId));
        return l;
    }

    @Override
    protected int ancho() {
        return 372;
    }

    @Override
    protected int alto() {
        return 224;
    }

    @Override
    protected String estado() {
        Cuerpo c = Cuerpo.alien(minecraft.player);
        return c == null ? "" : crias().size() + " / " + Crias.tope(minecraft.player, c);
    }

    @Override
    protected int colorEstado() {
        Cuerpo c = Cuerpo.alien(minecraft.player);
        return 0xFF000000 | (c == null ? 0xFFFFFF : c.color);
    }

    @Override
    public void tick() {
        ticks++;
        Cuerpo c = Cuerpo.alien(minecraft.player);
        if (c == null || !c.sabe(Habilidad.CRIAS))
            onClose();
    }

    @Override
    protected void dibujar(GuiGraphics g, int x, int y) {
        Cuerpo c = Cuerpo.alien(minecraft.player);
        if (c == null)
            return;
        int luz = 0xFF000000 | c.color;
        List<CriaEntity> l = crias();
        if (pestana(g, x + 200, y + 2, Component.translatable("criaturas.voltaje_enjambre.evolucion").getString(), luz)) {
            pulsar();
            minecraft.setScreen(new EvolucionScreen());
            return;
        }
        // a la izquierda, una más y las órdenes para todas
        boolean cabe = l.size() < Crias.tope(minecraft.player, c), puede = cabe && (c.masa >= Crias.MASA + 5 || minecraft.player.hasInfiniteMaterials());
        g.fill(x + 6, y + 22, x + 112, y + 84, OSCURO);
        g.fillGradient(x + 7, y + 23, x + 111, y + 83, 0xFF16222C, 0xFF0A1016);
        pintar(g, null, c, x + 59, y + 72, 58, ticks, -1);
        if (boton(g, x + 6, y + 87, 106, t("hacer").getString(), puede, luz) && puede) {
            pulsar();
            EnjambreCliente.orden(Ordenes.CRIA_HACER, 0);
        }
        g.drawCenteredString(font, cabe ? t("cuesta", Crias.MASA) : t("llenas"), x + 59, y + 106, cabe ? puede ? GRIS : ROJO : NARANJA);
        g.drawString(font, t("todas"), x + 6, y + 121, 0xFFFFFFFF, false);
        for (int i = 0; i < 5; i++) {
            int px = x + 6 + i * 21 + (i == 4 ? 2 : 0), que = i < 4 ? i : Crias.ADENTRO;
            if (icono(g, px, y + 132, 20, i < 4 ? "cria_" + CriaEntity.TRABAJOS[i] : "cria_adentro", i < 4 ? COLOR[i] : 0xFFD8B4FF, false, i < 4 ? t(CriaEntity.TRABAJOS[i] + ".todas") : t("adentro.todas")) && !l.isEmpty()) {
                pulsar();
                EnjambreCliente.orden(Ordenes.CRIA_TODAS, que);
            }
        }
        int yy = y + 158;
        for (FormattedCharSequence s : font.split(t("ayuda"), 106)) {
            g.drawString(font, s, x + 6, yy, 0xFF8FA0AE, false);
            yy += 9;
        }
        g.fill(x + 117, y + 20, x + 118, y + alto() - 4, 0xFF2A343E);
        if (l.isEmpty()) {
            int q = y + 96;
            for (FormattedCharSequence s : font.split(t("ninguna"), 200)) {
                g.drawCenteredString(font, s, x + 245, q, 0xFFB8C4CE);
                q += 11;
            }
            return;
        }
        // y a la derecha, una por una
        for (int i = 0; i < Math.min(12, l.size()); i++)
            fila(g, l.get(i), c, x + 123 + i % 2 * 123, y + 22 + i / 2 * (FILA + 2));
    }

    private void fila(GuiGraphics g, CriaEntity e, Cuerpo c, int x, int y) {
        int w = 120, hace = e.trabajo();
        g.fill(x, y, x + w, y + FILA, 0xFF2A343E);
        g.fillGradient(x + 1, y + 1, x + w - 1, y + FILA - 1, 0xFF1A2430, 0xFF0E141A);
        g.fill(x, y, x + 2, y + FILA, COLOR[hace]);
        pintar(g, e, c, x + 18, y + 27, 26, ticks + e.getId() * 9, hace);
        g.drawString(font, t(CriaEntity.TRABAJOS[hace]), x + 36, y + 3, COLOR[hace], false);
        String lejos = Mth.floor(e.distanceTo(minecraft.player)) + " m";
        g.drawString(font, lejos, x + w - 4 - font.width(lejos), y + 3, GRIS, false);
        float v = Mth.clamp(e.getHealth() / e.getMaxHealth(), 0, 1);
        g.fill(x + 36, y + 12, x + w - 4, y + 14, OSCURO);
        g.fill(x + 36, y + 12, x + 36 + Math.round((w - 40) * v), y + 14, v > 0.5f ? VERDE : v > 0.25f ? NARANJA : ROJO);
        for (int i = 0; i < 5; i++)
            if (icono(g, x + 36 + i * 16 + (i == 4 ? 2 : 0), y + 16, 14, i < 4 ? "cria_" + CriaEntity.TRABAJOS[i] : "cria_adentro", i < 4 ? COLOR[i] : 0xFFD8B4FF, i == hace, i < 4 ? t(CriaEntity.TRABAJOS[i] + ".que") : t("adentro.que"))) {
                pulsar();
                EnjambreCliente.orden(Ordenes.CRIA_UNA, e.getId() * 8 + (i < 4 ? i : Crias.ADENTRO));
            }
        if (!e.lleva().isEmpty())
            Trazo.objeto(g, e.lleva(), x + 3, y + 2, 10);
    }

    private boolean icono(GuiGraphics g, int x, int y, int lado, String que, int color, boolean puesto, Component ayuda) {
        boolean sobre = mx >= x && mx < x + lado && my >= y && my < y + lado;
        g.fill(x, y, x + lado, y + lado, puesto ? color : sobre ? 0xFFFFFFFF : SOMBRA);
        g.fill(x + 1, y + 1, x + lado - 1, y + lado - 1, puesto ? Celulas.entre(0x101418, color, 0.35f) : sobre ? 0xFF34424F : 0xFF141C24);
        Trazo.icono(g, que, x + lado / 2f, y + lado / 2f, lado - 3, puesto || sobre ? 0xFFFFFFFF : color);
        if (sobre)
            setTooltipForNextRenderPass(font.split(ayuda, 180));
        return sobre && clic;
    }

    /** La cría en pequeño. Sin cría, una de muestra. */
    private void pintar(GuiGraphics g, CriaEntity e, Cuerpo c, int x, int y, float talla, float t, int trabajo) {
        g.flush();
        g.pose().pushPose();
        g.pose().translate(x, y, 90);
        g.pose().scale(talla, talla, -talla);
        g.pose().mulPose(new Quaternionf().rotateZ(Mth.PI).rotateX(-0.42f).rotateY(t * 0.025f));
        Lighting.setupForEntityInInventory();
        // mirando hacia fuera, como en el mundo
        g.pose().mulPose(new Quaternionf().rotateY(Mth.PI));
        int hace = trabajo < 0 ? ticks / 60 % 4 : trabajo;
        float suelta = e == null ? 0 : e.nubosa;
        if (suelta < 0.95f) {
            g.pose().pushPose();
            g.pose().scale(1 - suelta, 1 - suelta, 1 - suelta);
            Corte.hija(g.bufferSource().getBuffer(Celulas.tipo()), g.pose(), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, t, t * 0.02f, 1, c.color, CriaRenderer.casta(hace), 1);
            g.pose().popPose();
        }
        if (suelta > 0.05f)
            CriaRenderer.cuerpo(g.pose(), g.bufferSource(), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, c.color, t, 0, suelta, hace, true, false, e.getId());
        g.flush();
        g.pose().popPose();
        Lighting.setupFor3DItems();
    }

    @Override
    public boolean keyPressed(int tecla, int scan, int mods) {
        if (EnjambreCliente.EVOLUCION.matches(tecla, scan)) {
            onClose();
            return true;
        }
        return super.keyPressed(tecla, scan, mods);
    }
}
