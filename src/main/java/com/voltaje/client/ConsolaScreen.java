package com.voltaje.client;

import com.voltaje.central.ConsolaCentralBlockEntity;
import com.voltaje.central.ConsolaPayload;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.network.PacketDistributor;

/** La pantalla de fósforo verde de la consola: el diario de turno, que se va escribiendo solo, y el botón rojo. */
public class ConsolaScreen extends Screen {

    private static final int W = 300, H = 184, LISTA = 76;
    private static final int VERDE = 0xFF6BFF8A, FLOJO = 0xFF2E8F48, FONDO = 0xFF04120A, ROJO = 0xFFFF4B32, AMBAR = 0xFFFFB637;
    private static final String[][] DIARIO = {
            { "Día 1", "Arranca el reactor 3: 40.000 FE por tick, el mayor del mundo. El director ha traído a ARGOS, un robot guardián de cuatro patas. «Lo ve todo», dice. A mí me da mala espina." },
            { "Día 212", "Grietas en el circuito de refrigeración. He llamado a mantenimiento seis veces. Nadie contesta. Los bidones se amontonan en los pasillos: no los golpeéis." },
            { "Día 240", "ARGOS se calienta con cada cosa que hace. A cien grados se cae redondo y se le abre el núcleo. Hemos puesto válvulas de refrigerante en las paredes de su sala: un chorro de frío y se para al momento." },
            { "Día 251", "Fuga. La alarma sonó de noche. Los del último turno no han vuelto a casa: siguen aquí abajo. Los oigo por los pasillos. Brillan." },
            { "Último día", "He apagado a ARGOS y me llevo la tarjeta roja al laboratorio. Si alguien lee esto: el botón arranca el reactor, y con él a ARGOS. No lo pulséis. Por favor." } };

    private final BlockPos pos;
    private int estado, elegido = 0, letras = 0, pulsado = -1;

    public ConsolaScreen(BlockPos pos, int estado) {
        super(Component.literal("Consola del reactor 3"));
        this.pos = pos;
        this.estado = estado;
    }

    public static void abrir(BlockPos pos, int estado) {
        Minecraft.getInstance().setScreen(new ConsolaScreen(pos, estado));
    }

    private int x0() {
        return (width - W) / 2;
    }

    private int y0() {
        return (height - H) / 2;
    }

    @Override
    public void tick() {
        String t = DIARIO[elegido][1];
        if (letras < t.length()) {
            letras = Math.min(t.length(), letras + 3);
            if (letras % 6 == 0)
                minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK.value(), 1.9f, 0.05f));
        }
        if (pulsado >= 0 && ++pulsado > 26)
            onClose();
    }

    private boolean enBoton(double mx, double my) {
        return mx >= x0() + W - 128 && mx < x0() + W - 12 && my >= y0() + H - 34 && my < y0() + H - 12;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float pt) {
        super.renderBackground(g, mx, my, pt);
        int x = x0(), y = y0();
        // la caja de chapa y el cristal
        g.fill(x - 9, y - 9, x + W + 9, y + H + 9, 0xFF15181C);
        g.fill(x - 8, y - 8, x + W + 8, y + H + 8, 0xFF5B626B);
        g.fill(x - 7, y - 7, x + W + 8, y + H + 8, 0xFF2B3036);
        g.fill(x - 7, y - 7, x + W + 7, y + H + 7, 0xFF434950);
        for (int s = 0; s < 4; s++) {
            int cx = s % 2 == 0 ? x - 6 : x + W + 3, cy = s < 2 ? y - 6 : y + H + 3;
            g.fill(cx, cy, cx + 3, cy + 3, 0xFFADB5BC);
            g.fill(cx + 1, cy + 1, cx + 3, cy + 3, 0xFF2B3036);
        }
        g.fill(x - 2, y - 2, x + W + 2, y + H + 2, 0xFF0A0D0F);
        g.fill(x, y, x + W, y + H, FONDO);
        g.fillGradient(x, y, x + W, y + H / 2, 0x2230FF60, 0x00000000);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        super.render(g, mx, my, pt);
        int x = x0(), y = y0();
        long t = minecraft.level == null ? 0 : minecraft.level.getGameTime();
        g.drawString(font, "CENTRAL NUCLEAR · REACTOR 3", x + 10, y + 9, VERDE, false);
        String e = switch (estado) {
            case ConsolaCentralBlockEntity.ESPERA -> "EN ESPERA";
            case ConsolaCentralBlockEntity.EN_MARCHA -> "¡ARGOS EN MARCHA!";
            case ConsolaCentralBlockEntity.VENCIDO -> "ESTABLE";
            default -> "SIN SEÑAL";
        };
        int ce = estado == ConsolaCentralBlockEntity.EN_MARCHA ? t / 6 % 2 == 0 ? ROJO : 0xFF7A1D10 : estado == ConsolaCentralBlockEntity.ESPERA ? AMBAR : VERDE;
        g.drawString(font, e, x + W - 10 - font.width(e), y + 9, ce, false);
        g.fill(x + 8, y + 21, x + W - 8, y + 22, FLOJO);
        g.drawString(font, "DIARIO", x + 10, y + 27, FLOJO, false);
        for (int i = 0; i < DIARIO.length; i++) {
            int fy = y + 39 + i * 15;
            boolean sobre = mx >= x + 8 && mx < x + LISTA && my >= fy - 2 && my < fy + 12;
            if (i == elegido)
                g.fill(x + 8, fy - 2, x + LISTA, fy + 11, 0xFF11502A);
            else if (sobre)
                g.fill(x + 8, fy - 2, x + LISTA, fy + 11, 0xFF0B2C17);
            g.drawString(font, DIARIO[i][0], x + 12, fy + 1, i == elegido ? 0xFFD6FFE0 : VERDE, false);
        }
        g.fill(x + LISTA + 6, y + 27, x + LISTA + 7, y + H - 42, FLOJO);
        String texto = DIARIO[elegido][1].substring(0, letras) + (t / 8 % 2 == 0 ? "_" : " ");
        int fy = y + 28;
        for (FormattedCharSequence l : font.split(Component.literal(texto), W - LISTA - 24)) {
            g.drawString(font, l, x + LISTA + 14, fy, VERDE, false);
            fy += 11;
        }
        g.fill(x + 8, y + H - 41, x + W - 8, y + H - 40, FLOJO);
        // el botón rojo
        boolean listo = estado == ConsolaCentralBlockEntity.ESPERA && pulsado < 0;
        int bx = x + W - 128, by = y + H - 34, baja = pulsado >= 0 ? 2 : 0;
        g.fill(bx - 1, by - 1, bx + 117, by + 23, 0xFF000000);
        g.fill(bx, by, bx + 116, by + 22, listo ? 0xFF5E0D06 : 0xFF2A2F33);
        g.fill(bx + 1, by + baja, bx + 115, by + 19 + baja, listo ? enBoton(mx, my) ? 0xFFF2422C : 0xFFC62A18 : 0xFF4B5258);
        g.fill(bx + 1, by + baja, bx + 115, by + 1 + baja, listo ? 0xFFFF8E78 : 0xFF737B82);
        g.drawCenteredString(font, estado == ConsolaCentralBlockEntity.VENCIDO ? "REACTOR APAGADO" : "ARRANCAR REACTOR", bx + 58, by + 6 + baja, listo ? 0xFFFFFFFF : 0xFF9AA2A9);
        g.drawString(font, listo ? "Prepárate antes" : estado == ConsolaCentralBlockEntity.VENCIDO ? "Con su núcleo, otra vez" : estado == ConsolaCentralBlockEntity.NADIE ? "Falta ARGOS: usa su núcleo" : "", x + 10, y + H - 27, listo ? AMBAR : FLOJO, false);
        // las líneas de la pantalla y una franja que baja
        for (int l = 0; l < H; l += 2)
            g.fill(x, y + l, x + W, y + l + 1, 0x24000000);
        int f = (int) (t * 2 % (H + 40)) - 20;
        g.fillGradient(x, y + Mth.clamp(f, 0, H), x + W, y + Mth.clamp(f + 20, 0, H), 0x0030FF60, 0x1430FF60);
        if (pulsado >= 0 && pulsado / 3 % 2 == 0)
            g.fill(x, y, x + W, y + H, 0x50FF2010);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int b) {
        int x = x0(), y = y0();
        for (int i = 0; i < DIARIO.length; i++) {
            int fy = y + 39 + i * 15;
            if (mx >= x + 8 && mx < x + LISTA && my >= fy - 2 && my < fy + 12) {
                if (i != elegido) {
                    elegido = i;
                    letras = 0;
                } else
                    letras = DIARIO[i][1].length();
                return true;
            }
        }
        if (enBoton(mx, my) && estado == ConsolaCentralBlockEntity.ESPERA && pulsado < 0) {
            pulsado = 0;
            estado = ConsolaCentralBlockEntity.EN_MARCHA;
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK.value(), 0.6f, 1f));
            PacketDistributor.sendToServer(new ConsolaPayload(pos));
            return true;
        }
        return super.mouseClicked(mx, my, b);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
