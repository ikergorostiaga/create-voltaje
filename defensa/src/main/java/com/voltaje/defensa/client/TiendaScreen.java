package com.voltaje.defensa.client;

import com.voltaje.defensa.DefensaItems;
import com.voltaje.defensa.nucleo.NucleoBlockEntity;
import com.voltaje.defensa.nucleo.Oferta;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** La tienda del núcleo: se paga con la chatarra de asedio que se lleve en el inventario. */
public class TiendaScreen extends PantallaBloque<NucleoBlockEntity> {

    static final int W = 208, H = 186;
    private static final int COLUMNAS = 4, X0 = 10, Y0 = 36, ANCHO = 47, ALTO = 32;

    private TiendaScreen(NucleoBlockEntity be) {
        super(be, NucleoBlockEntity.class, "tienda_nucleo", W, H);
    }

    static void abrir(NucleoBlockEntity be) {
        Minecraft.getInstance().setScreen(new TiendaScreen(be));
    }

    @Override
    protected void init() {
        super.init();
        addRenderableWidget(Button.builder(Component.literal("Volver"), b -> volver()).bounds(x0 + W - 56, y0 + H - 18, 46, 14).build());
    }

    private void volver() {
        NucleoBlockEntity n = be();
        if (n != null)
            NucleoScreen.abrir(n);
    }

    private int tengo() {
        return minecraft == null || minecraft.player == null ? 0 : minecraft.player.getInventory().countItem(DefensaItems.CHATARRA_ASEDIO.get());
    }

    private boolean libre() {
        return minecraft != null && minecraft.player != null && minecraft.player.isCreative();
    }

    private int encima(double mx, double my) {
        for (int i = 0; i < Oferta.values().length; i++)
            if (dentro(mx, my, X0 + i % COLUMNAS * ANCHO, Y0 + i / COLUMNAS * ALTO, ANCHO - 2, ALTO - 2))
                return i;
        return -1;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int boton) {
        int i = encima(mx, my);
        if (i < 0)
            return super.mouseClicked(mx, my, boton);
        if (tengo() >= Oferta.values()[i].precio || libre()) {
            orden(pos, NucleoBlockEntity.BOTON_COMPRAR + i);
            Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1));
        }
        return true;
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        super.render(g, mx, my, pt);
        Item moneda = DefensaItems.CHATARRA_ASEDIO.get();
        g.drawString(font, "Tienda del núcleo", x0 + 10, y0 + 7, 0xFFE0E8F0, false);
        String s = "Tienes " + tengo();
        g.drawString(font, s, x0 + W - 28 - font.width(s), y0 + 23, 0xFFB8C8D8, false);
        g.renderItem(new ItemStack(moneda), x0 + W - 26, y0 + 18);
        g.drawString(font, "Clic para comprar", x0 + 12, y0 + 23, 0xFF8090A0, false);
        int sobre = encima(mx, my);
        for (int i = 0; i < Oferta.values().length; i++) {
            Oferta o = Oferta.values()[i];
            int x = x0 + X0 + i % COLUMNAS * ANCHO, y = y0 + Y0 + i / COLUMNAS * ALTO;
            boolean puede = tengo() >= o.precio || libre();
            g.fill(x, y, x + ANCHO - 2, y + ALTO - 2, o.exclusivo ? 0xFF6A5220 : 0xFF2A3A46);
            g.fill(x + 1, y + 1, x + ANCHO - 3, y + ALTO - 3, i == sobre && puede ? 0xFF24505E : o.exclusivo ? 0xFF261E10 : 0xFF121B22);
            ItemStack st = new ItemStack(o.objeto(), o.cuantos);
            g.renderItem(st, x + 3, y + 3);
            g.renderItemDecorations(font, st, x + 3, y + 3);
            g.pose().pushPose();
            g.pose().translate(x + 24, y + 5, 0);
            g.pose().scale(0.75f, 0.75f, 1);
            g.renderItem(new ItemStack(moneda), 0, 0);
            g.pose().popPose();
            g.drawString(font, String.valueOf(o.precio), x + 37 - font.width(String.valueOf(o.precio)) / 2, y + 19, puede ? 0xFF6CFF8C : 0xFFFF6A5A, false);
            if (o.exclusivo)
                g.drawString(font, "★", x + 3, y + 20, 0xFFFFC040, false);
        }
        g.drawString(font, "★ Solo se consigue aquí", x0 + 12, y0 + H - 14, 0xFFC8A048, false);
        if (sobre >= 0)
            g.renderTooltip(font, new ItemStack(Oferta.values()[sobre].objeto()), mx, my);
    }
}
