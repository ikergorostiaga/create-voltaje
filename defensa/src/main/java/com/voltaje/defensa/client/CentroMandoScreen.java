package com.voltaje.defensa.client;

import java.util.List;

import com.voltaje.defensa.mando.CentroMandoBlockEntity;
import com.voltaje.defensa.mando.CentroMandoBlockEntity.Ficha;
import com.voltaje.defensa.mando.MandoPayload;
import com.voltaje.defensa.torreta.TorretaBase;
import com.voltaje.defensa.torreta.TorretaDefensaBlock;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/** La lista de torretas del centro de mando: cómo está cada una, y botones para encenderla, apagarla o cambiar a quién dispara. */
public class CentroMandoScreen extends PantallaBloque<CentroMandoBlockEntity> {

    private static final int W = 248, H = 200;
    private static final int LISTA_X = 9, LISTA_Y = 38, FILA = 22, FILAS = 7, LISTA_W = 230;
    /** Los dos botones de cada fila. */
    private static final int MODO_X = 146, MODO_W = 50, ON_X = 198, ON_W = 38;

    private int primera = 0;

    private CentroMandoScreen(CentroMandoBlockEntity be) {
        super(be, CentroMandoBlockEntity.class, "centro_mando", W, H);
    }

    public static void abrir(CentroMandoBlockEntity be) {
        Minecraft.getInstance().setScreen(new CentroMandoScreen(be));
    }

    @Override
    protected void init() {
        super.init();
        addRenderableWidget(Button.builder(Component.literal("Encender todas"), b -> orden(pos, MandoPayload.ENCENDER))
                .bounds(x0 + 62, y0 + 20, 88, 14).build());
        addRenderableWidget(Button.builder(Component.literal("Apagar todas"), b -> orden(pos, MandoPayload.APAGAR))
                .bounds(x0 + 152, y0 + 20, 86, 14).build());
    }

    private int tope(List<Ficha> l) {
        return Math.max(0, l.size() - FILAS);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double dx, double dy) {
        CentroMandoBlockEntity c = be();
        if (c == null)
            return false;
        primera = Math.max(0, Math.min(tope(c.getFichas()), primera - (int) Math.signum(dy)));
        return true;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int boton) {
        CentroMandoBlockEntity c = be();
        if (c != null && boton == 0) {
            List<Ficha> l = c.getFichas();
            for (int i = 0; i < FILAS && primera + i < l.size(); i++) {
                Ficha f = l.get(primera + i);
                int y = LISTA_Y + i * FILA + 4;
                if (dentro(mx, my, MODO_X, y, MODO_W, 13))
                    return pulsar(f.pos(), MandoPayload.MODO);
                if (dentro(mx, my, ON_X, y, ON_W, 13))
                    return pulsar(f.pos(), f.encendida() ? MandoPayload.APAGAR : MandoPayload.ENCENDER);
            }
        }
        return super.mouseClicked(mx, my, boton);
    }

    /** El nombre del modo, más corto para que quepa en el botón. */
    private static String corto(String modo) {
        return switch (modo) {
            case "Monstruos" -> "Monstr.";
            case "+ Extraños" -> "+Extraños";
            case "Solo muros" -> "Muros";
            case "Solo curar" -> "Curar";
            default -> modo;
        };
    }

    private boolean pulsar(BlockPos torreta, int accion) {
        orden(torreta, accion);
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1f));
        return true;
    }

    private void boton(GuiGraphics g, String t, int x, int y, int w, int color, boolean encima) {
        g.fill(x0 + x, y0 + y, x0 + x + w, y0 + y + 13, encima ? 0xFF8090A0 : 0xFF14181E);
        g.fill(x0 + x + 1, y0 + y + 1, x0 + x + w - 1, y0 + y + 12, 0xFF363D47);
        g.fill(x0 + x + 1, y0 + y + 1, x0 + x + w - 1, y0 + y + 2, 0xFF5A6470);
        g.drawString(font, t, x0 + x + (w - font.width(t)) / 2, y0 + y + 3, color, false);
    }

    /** "12 N" o "30 SE": a cuántos bloques está y hacia dónde. */
    private String donde(BlockPos p) {
        int dx = p.getX() - pos.getX(), dz = p.getZ() - pos.getZ();
        String[] n = { "E", "SE", "S", "SO", "O", "NO", "N", "NE" };
        return (int) Math.sqrt(p.distSqr(pos)) + " " + n[Math.floorMod((int) Math.round(Math.atan2(dz, dx) / (Math.PI / 4)), 8)];
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        super.render(g, mx, my, pt);
        CentroMandoBlockEntity c = be();
        if (c == null || minecraft == null || minecraft.level == null)
            return;
        g.drawString(font, title, x0 + 10, y0 + 7, 0xFFE0E8F0, false);
        List<Ficha> l = c.getFichas();
        String s = l.size() == 1 ? "1 torreta" : l.size() + " torretas";
        g.drawString(font, s, x0 + W - 10 - font.width(s), y0 + 7, 0xFF8FA8C0, false);
        g.drawString(font, "Todas:", x0 + 12, y0 + 23, 0xFFB8C8D8, false);
        if (l.isEmpty()) {
            g.drawCenteredString(font, c.encendido() ? "No hay torretas a menos de " + CentroMandoBlockEntity.RADIO + " bloques" : "Sin energía",
                    x0 + W / 2, y0 + 110, c.encendido() ? 0xFF8090A0 : 0xFFFF5050);
            return;
        }
        primera = Math.min(primera, tope(l));
        Component encima = null;
        for (int i = 0; i < FILAS && primera + i < l.size(); i++) {
            Ficha f = l.get(primera + i);
            int y = LISTA_Y + i * FILA;
            g.fill(x0 + LISTA_X + 1, y0 + y + 1, x0 + LISTA_X + LISTA_W - 1, y0 + y + FILA - 1, i % 2 == 0 ? 0x18FFFFFF : 0x08FFFFFF);
            BlockState st = minecraft.level.getBlockState(f.pos());
            g.renderItem(new ItemStack(st.getBlock()), x0 + LISTA_X + 3, y0 + y + 3);
            g.drawString(font, TorretaBase.ESTADOS[f.estado()], x0 + LISTA_X + 23, y0 + y + 3, TorretaBase.color(f.estado()), false);
            String datos = donde(f.pos()) + "  " + f.energia() + "%" + (f.municion() >= 0 ? "  x" + f.municion() : "");
            g.drawString(font, datos, x0 + LISTA_X + 23, y0 + y + 12, 0xFF8FA8C0, false);
            boolean bm = dentro(mx, my, MODO_X, y + 4, MODO_W, 13), bo = dentro(mx, my, ON_X, y + 4, ON_W, 13);
            String[] modos = st.getBlock() instanceof TorretaDefensaBlock<?> t ? t.getGui().modos() : new String[0];
            bm &= modos.length > 0;
            if (modos.length > 0)
                boton(g, corto(modos[Math.floorMod(f.modo(), modos.length)]), MODO_X, y + 4, MODO_W, 0xFFD8E0E8, bm);
            boton(g, f.encendida() ? "Sí" : "No", ON_X, y + 4, ON_W, f.encendida() ? 0xFF6CFF8C : 0xFFFF6A6A, bo);
            if (bm)
                encima = Component.literal("Qué busca. Clic para cambiar");
            else if (bo)
                encima = Component.literal(f.encendida() ? "Encendida. Clic para apagarla" : "Apagada. Clic para encenderla");
            else if (dentro(mx, my, LISTA_X, y, MODO_X - LISTA_X, FILA))
                encima = st.getBlock().getName().append(Component.literal(" (" + f.pos().toShortString() + ")"));
        }
        // barra de desplazamiento
        if (tope(l) > 0) {
            int h = FILAS * FILA, t = Math.max(12, h * FILAS / l.size());
            int y = LISTA_Y + (h - t) * primera / tope(l);
            g.fill(x0 + W - 8, y0 + y, x0 + W - 5, y0 + y + t, 0xFF8FA8C0);
        }
        if (encima != null)
            g.renderTooltip(font, encima, mx, my);
    }
}
