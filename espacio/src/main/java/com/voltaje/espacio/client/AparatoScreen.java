package com.voltaje.espacio.client;

import com.voltaje.espacio.AparatoBlockEntity;
import com.voltaje.espacio.EspacioItems;
import com.voltaje.espacio.gravedad.GeneradorGravedadBlockEntity;
import com.voltaje.espacio.helio.GeneradorHelioBlockEntity;
import com.voltaje.espacio.oxigeno.GeneradorOxigenoBlockEntity;
import com.voltaje.espacio.oxigeno.Sala;
import com.voltaje.espacio.red.Red;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

/** La pantalla de las máquinas del espacio: su batería, lo que gastan o hacen, y los botones de cada una. */
public class AparatoScreen extends Screen {

    private static final int W = 210;
    private static final int FONDO = 0xF0141A22, ACERO = 0xFFC9D2DA, SOMBRA = 0xFF55606C, CIAN = 0xFF59D8FF, GRIS = 0xFF9AA8B4, OSCURO = 0xFF0A0E14;

    private final BlockPos pos;
    private int mx, my;
    private boolean clic;
    /** La del oxígeno es más alta. */
    private int h = 132;

    private AparatoScreen(BlockPos pos, Component titulo) {
        super(titulo);
        this.pos = pos;
    }

    public static void abrir(BlockPos pos) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null && mc.level.getBlockEntity(pos) instanceof AparatoBlockEntity a)
            mc.setScreen(new AparatoScreen(pos, Component.literal(a.nombre())));
    }

    private AparatoBlockEntity aparato() {
        return minecraft.level != null && minecraft.level.getBlockEntity(pos) instanceof AparatoBlockEntity a ? a : null;
    }

    @Override
    public void tick() {
        AparatoBlockEntity a = aparato();
        if (a == null || minecraft.player.distanceToSqr(pos.getCenter()) > 80)
            onClose();
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float pt) {
        super.renderBackground(g, mx, my, pt);
        h = aparato() instanceof GeneradorOxigenoBlockEntity ? 158 : 132;
        int x = (width - W) / 2, y = (height - h) / 2;
        // marco blanco de nave y panel oscuro
        g.fill(x - 4, y - 4, x + W + 4, y + h + 4, 0xFF20262D);
        g.fill(x - 3, y - 3, x + W + 3, y + h + 3, ACERO);
        g.fill(x - 1, y - 1, x + W + 3, y + h + 3, SOMBRA);
        g.fill(x - 1, y - 1, x + W + 1, y + h + 1, OSCURO);
        g.fill(x, y, x + W, y + h, FONDO);
        g.fill(x, y, x + W, y + 16, 0xFF222C38);
        g.fill(x, y + 16, x + W, y + 17, CIAN);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        super.render(g, mx, my, pt);
        this.mx = mx;
        this.my = my;
        AparatoBlockEntity a = aparato();
        if (a == null)
            return;
        int x = (width - W) / 2, y = (height - h) / 2;
        g.drawString(font, title, x + 8, y + 4, 0xFFFFFFFF, false);
        String e = a.enMarcha() ? "En marcha" : a.parada() ? "Parado (redstone)" : "Parado";
        g.drawString(font, e, x + W - 8 - font.width(e), y + 4, a.enMarcha() ? 0xFF6FE08A : 0xFFFFB84A, false);
        barra(g, x + 8, y + 24, W - 16, "Energía", num(a.fe()) + " FE", a.fe() / (float) a.capacidad(), 0xFFE8503A);
        switch (a) {
            case GeneradorOxigenoBlockEntity o -> oxigeno(g, x, y, o);
            case GeneradorGravedadBlockEntity v -> gravedad(g, x, y, v);
            case GeneradorHelioBlockEntity h -> helio(g, x, y, h);
            default -> {
            }
        }
        clic = false;
    }

    private void oxigeno(GuiGraphics g, int x, int y, GeneradorOxigenoBlockEntity o) {
        barra(g, x + 8, y + 44, W - 16, "Agua", num(o.agua()) + " / " + num(GeneradorOxigenoBlockEntity.TANQUE) + " mB", o.agua() / (float) GeneradorOxigenoBlockEntity.TANQUE, 0xFF3C8CE8);
        ItemStack hielo = o.hielo();
        hueco(g, x + 8, y + 66, hielo);
        g.drawString(font, "Hielo en espera", x + 32, y + 66, GRIS, false);
        g.drawString(font, "Clic derecho con hielo o cubos", x + 32, y + 76, 0xFF6C7884, false);
        g.fill(x + 8, y + 91, x + W - 8, y + 92, 0xFF2C3846);
        String gasta = "Gasta " + o.gasto() + " FE/t";
        if (o.cerrada()) {
            int faltan = o.hacenFalta() - o.activos(), lleno = Math.min(o.volumen(), o.activos() * Sala.POR_GENERADOR);
            barra(g, x + 8, y + 97, W - 16, "Aire de la habitación", num(lleno) + " / " + num(o.volumen()) + " bloques", o.volumen() == 0 ? 0 : lleno / (float) o.volumen(),
                    faltan > 0 ? 0xFFFFB84A : 0xFF5FE08A);
            if (o.escape() > 0)
                g.drawString(font, "¡Se escapa el aire! Quedan " + o.escape() + " s", x + 8, y + 118, 0xFFFF5A4A, false);
            else {
                g.drawString(font, "Generadores: " + o.activos() + " de " + o.hacenFalta(), x + 8, y + 118, faltan > 0 ? 0xFFFFB84A : 0xFF6FE08A, false);
                g.drawString(font, gasta, x + W - 8 - font.width(gasta), y + 118, GRIS, false);
            }
        } else {
            radio(g, x + 8, y + 97, o.radio(), 1);
            g.drawString(font, gasta, x + 116, y + 101, GRIS, false);
            g.drawString(font, o.fuera() ? "Al aire libre: solo hace una burbuja" : o.fuga() == null ? "Sin cerrar, o demasiado grande" : "Se escapa por X " + o.fuga().getX() + "  Y " + o.fuga().getY() + "  Z " + o.fuga().getZ(),
                    x + 8, y + 118, o.fuera() ? GRIS : 0xFFFFB84A, false);
        }
        if (boton(g, x + 8, y + 134, W - 16, (o.cerrada() ? "Dónde acaba el aire: " : "Burbuja: ") + (o.visible() ? "se ve" : "no se ve"), false, CIAN))
            mandar(0, o.visible() ? 0 : 1);
    }

    private void gravedad(GuiGraphics g, int x, int y, GeneradorGravedadBlockEntity v) {
        g.drawString(font, "Gravedad", x + 8, y + 46, GRIS, false);
        var modos = GeneradorGravedadBlockEntity.Modo.values();
        int w = (W - 16 - 6) / 4;
        for (int i = 0; i < modos.length; i++)
            if (boton(g, x + 8 + i * (w + 2), y + 57, w, modos[i].nombre, v.modo() == modos[i], 0xFF000000 | modos[i].color))
                mandar(0, i);
        radio(g, x + 8, y + 84, v.radio(), 1);
        g.drawString(font, "Gasta " + v.gasto() + " FE/t", x + 116, y + 88, GRIS, false);
        String t = switch (v.modo()) {
            case NORMAL -> "Como en la Tierra";
            case LUNAR -> "Saltos de seis bloques";
            case CERO -> "Flotas: salta y agáchate para moverte";
            case PESADA -> "Cuesta saltar, y las caídas duelen más";
        };
        g.drawString(font, t, x + 8, y + 112, 0xFF000000 | v.modo().color, false);
    }

    private void helio(GuiGraphics g, int x, int y, GeneradorHelioBlockEntity h) {
        barra(g, x + 8, y + 44, W - 16, "Cristal de ahora", h.queda() + "%", h.queda() / 100f, 0xFF5AE0E8);
        hueco(g, x + 8, y + 66, new ItemStack(EspacioItems.HELIO3.get(), h.cristales()));
        g.drawString(font, "Cristales de helio-3", x + 32, y + 66, GRIS, false);
        g.drawString(font, "Clic derecho con ellos, o una tolva", x + 32, y + 76, 0xFF6C7884, false);
        g.drawString(font, h.enMarcha() ? "Genera " + num(GeneradorHelioBlockEntity.FE) + " FE/t" : "Sin cristales, o la batería está llena", x + 8, y + 94, h.enMarcha() ? 0xFF6FE08A : 0xFFFFB84A, false);
        g.drawString(font, "Cada cristal: " + num(GeneradorHelioBlockEntity.FE * GeneradorHelioBlockEntity.DURA) + " FE", x + 8, y + 108, GRIS, false);
    }

    // ------------------------------------------------------------------ piezas

    private static String num(int n) {
        return String.format("%,d", n).replace(',', '.');
    }

    private void barra(GuiGraphics g, int x, int y, int w, String nombre, String valor, float tanto, int color) {
        g.drawString(font, nombre, x, y, GRIS, false);
        g.drawString(font, valor, x + w - font.width(valor), y, 0xFFFFFFFF, false);
        g.fill(x, y + 10, x + w, y + 16, OSCURO);
        int lleno = Math.round((w - 2) * Math.clamp(tanto, 0, 1));
        g.fill(x + 1, y + 11, x + 1 + lleno, y + 15, color);
        g.fill(x + 1, y + 11, x + 1 + lleno, y + 12, 0x50FFFFFF);
    }

    private void hueco(GuiGraphics g, int x, int y, ItemStack s) {
        g.fill(x, y, x + 20, y + 20, SOMBRA);
        g.fill(x + 1, y + 1, x + 19, y + 19, OSCURO);
        if (!s.isEmpty()) {
            g.renderItem(s, x + 2, y + 2);
            g.renderItemDecorations(font, s, x + 2, y + 2);
            if (mx >= x && mx < x + 20 && my >= y && my < y + 20)
                g.renderTooltip(font, s, mx, my);
        }
    }

    /** Los botones de menos y más con el radio en medio. */
    private void radio(GuiGraphics g, int x, int y, int radio, int campo) {
        if (boton(g, x, y, 16, "-", false, CIAN))
            mandar(campo, radio - 1);
        g.fill(x + 18, y, x + 82, y + 16, OSCURO);
        String s = "Radio: " + radio;
        g.drawString(font, s, x + 50 - font.width(s) / 2, y + 4, 0xFFFFFFFF, false);
        if (boton(g, x + 84, y, 16, "+", false, CIAN))
            mandar(campo, radio + 1);
    }

    /** Dibuja un botón y dice si lo acaban de pulsar. */
    private boolean boton(GuiGraphics g, int x, int y, int w, String texto, boolean puesto, int color) {
        boolean sobre = mx >= x && mx < x + w && my >= y && my < y + 16;
        g.fill(x, y, x + w, y + 16, puesto ? color : sobre ? ACERO : SOMBRA);
        g.fill(x + 1, y + 1, x + w - 1, y + 15, puesto ? 0xFF2A3A48 : sobre ? 0xFF34424F : 0xFF222C38);
        g.drawString(font, texto, x + (w - font.width(texto)) / 2, y + 4, puesto ? color : 0xFFFFFFFF, false);
        return sobre && clic;
    }

    private void mandar(int campo, int valor) {
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1));
        PacketDistributor.sendToServer(new Red.Ajuste(pos, campo, valor));
    }

    @Override
    public boolean mouseClicked(double x, double y, int boton) {
        clic = boton == 0;
        return true;
    }

    @Override
    public boolean keyPressed(int tecla, int scan, int mods) {
        if (minecraft.options.keyInventory.matches(tecla, scan)) {
            onClose();
            return true;
        }
        return super.keyPressed(tecla, scan, mods);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
