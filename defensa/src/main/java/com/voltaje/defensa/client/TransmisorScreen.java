package com.voltaje.defensa.client;

import com.voltaje.defensa.mando.MandoPayload;
import com.voltaje.defensa.ovni.TransmisorBlockEntity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

/** La pantalla del transmisor: la señal en un osciloscopio, cómo está y el botón de llamar a los ovnis. */
public class TransmisorScreen extends PantallaBloque<TransmisorBlockEntity> {

    private static final int W = 176, H = 164;
    /** La pantalla de la señal y la barra de energía, dentro de la imagen. */
    private static final int SX = 11, SY = 21, SW = 154, SH = 58, BX = 11, BY = 88, BW = 154, BH = 9;

    private Button llamar;

    private TransmisorScreen(TransmisorBlockEntity be) {
        super(be, TransmisorBlockEntity.class, "transmisor", W, H);
    }

    public static void abrir(TransmisorBlockEntity be) {
        Minecraft.getInstance().setScreen(new TransmisorScreen(be));
    }

    @Override
    protected void init() {
        super.init();
        llamar = addRenderableWidget(Button.builder(Component.literal("Llamar a los ovnis"), b -> orden(pos, MandoPayload.ENCENDER))
                .bounds(x0 + 28, y0 + H - 27, 120, 18).build());
    }

    @Override
    public void tick() {
        super.tick();
        TransmisorBlockEntity t = be();
        llamar.active = t != null && t.getEstado() == TransmisorBlockEntity.LISTO && t.getEnvia() <= 0;
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        super.render(g, mx, my, pt);
        TransmisorBlockEntity t = be();
        if (t == null)
            return;
        g.drawCenteredString(font, title, x0 + W / 2, y0 + 7, 0xFFE0E8F0);
        int fe = t.getEnergyStorage().getEnergyStored(), envia = t.getEnvia();
        senal(g, t.tiempo(pt), fe > 0, envia > 0);

        int lleno = Math.round(BW * Math.min(1, fe / (float) TransmisorBlockEntity.CAPACIDAD));
        for (int x = 0; x < lleno; x++)
            g.fill(x0 + BX + x, y0 + BY, x0 + BX + x + 1, y0 + BY + BH, x % 6 == 5 ? 0xFF7A1A10 : 0xFFE0412A);
        // la marca de lo que cuesta cada llamada
        int coste = BX + BW * TransmisorBlockEntity.COSTE / TransmisorBlockEntity.CAPACIDAD;
        g.fill(x0 + coste, y0 + BY - 2, x0 + coste + 1, y0 + BY + BH + 2, 0xFFFFE070);

        String s = envia > 0 ? "Transmitiendo... " + (envia + 19) / 20 : TransmisorBlockEntity.ESTADOS[t.getEstado()];
        boolean bien = envia > 0 || t.getEstado() == TransmisorBlockEntity.LISTO;
        g.drawCenteredString(font, s, x0 + W / 2, y0 + 104, bien ? 0xFF6CFF8C : 0xFFFFB040);
        g.drawCenteredString(font, t.getEstado() == TransmisorBlockEntity.SIN_NUCLEO ? "Ponlo a menos de " + TransmisorBlockEntity.RADIO + " bloques de uno"
                : "Núcleo a " + t.getDistancia() + " bloques, oleada " + t.getOleada(), x0 + W / 2, y0 + 118, 0xFF9FB0C0);
        if (dentro(mx, my, BX, BY - 2, BW, BH + 4))
            g.renderTooltip(font, Component.literal(fe + " / " + TransmisorBlockEntity.CAPACIDAD + " FE. Cada llamada gasta " + TransmisorBlockEntity.COSTE), mx, my);
        else if (dentro(mx, my, 28, H - 27, 120, 18))
            g.renderTooltip(font, Component.literal("La próxima oleada empieza ya, y vienen con la nave nodriza"), mx, my);
    }

    /** Ruido de fondo; al transmitir, una onda limpia que recorre la pantalla. */
    private void senal(GuiGraphics g, float t, boolean on, boolean envia) {
        if (!on)
            return;
        int cy = y0 + SY + SH / 2, antes = cy;
        for (int x = 0; x < SW; x++) {
            double y;
            if (envia)
                y = Math.sin(x * 0.16 - t * 0.55) * (SH / 2.0 - 7) * (0.55 + 0.45 * Math.sin(x * 0.041 + t * 0.09));
            else
                y = Math.sin(x * 0.35 + t * 0.2) * 2.2 + Math.sin(x * 1.7 - t * 0.31) * 1.6 + (Math.abs(x - (t * 1.4) % (SW + 40)) < 5 ? Math.sin(x * 2.2) * 9 : 0);
            int py = cy + (int) Math.round(Mth.clamp(y, -SH / 2.0 + 3, SH / 2.0 - 3));
            if (x > 0) {
                int a = Math.min(antes, py), b = Math.max(antes, py);
                g.fill(x0 + SX + x, a - 1, x0 + SX + x + 1, b + 2, 0x3050FF80);
                g.fill(x0 + SX + x, a, x0 + SX + x + 1, b + 1, envia ? 0xFF7CFF9C : 0xFF35A858);
            }
            antes = py;
        }
    }
}
