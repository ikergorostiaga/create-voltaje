package com.voltaje.jurasico.client;

import java.util.List;

import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.voltaje.client.CampanaCliente;
import com.voltaje.jurasico.dino.DinoEntity;
import com.voltaje.jurasico.red.OrdenDinoPayload;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.network.PacketDistributor;

/** La ficha de un dinosaurio: cómo está, lo que sabe hacer y qué quieres que haga. */
public class PantallaDino extends Screen {

    private static final int W = 268, H = 168, GRIS = 0xFF9AA4AE, VERDE = 0xFF7CE05A, NARANJA = 0xFFF2A33C, OSCURO = 0xFF0B0F0A;
    private static final String[] ORDENES = { "Libre", "Sígueme", "Quieto" };

    private final DinoEntity d;
    private boolean clic = false;

    private PantallaDino(DinoEntity d) {
        super(d.getDisplayName());
        this.d = d;
    }

    public static void abrir(DinoEntity d) {
        Minecraft.getInstance().setScreen(new PantallaDino(d));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void tick() {
        if (!d.isAlive() || minecraft.player.distanceTo(d) > 16)
            onClose();
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float pt) {
        super.renderBackground(g, mx, my, pt);
        int x = (width - W) / 2, y = (height - H) / 2;
        CampanaCliente.marco(g, x - 3, y - 3, W + 6, H + 6, 0xFF1A2016);
        g.fill(x, y, x + W, y + 15, 0xFF000000 | d.especie().color >> 1 & 0x7F7F7F);
        g.fill(x, y + 15, x + W, y + 16, 0xFF000000 | d.especie().color);
        g.fill(x + 6, y + 22, x + 118, y + 128, 0xFF46523A);
        g.fillGradient(x + 7, y + 23, x + 117, y + 127, 0xFF182214, 0xFF33452A);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        super.render(g, mx, my, pt);
        int x = (width - W) / 2, y = (height - H) / 2;
        g.drawString(font, title, x + 6, y + 4, 0xFFFFFFFF, true);
        String e = d.especie().nombre().getString();
        if (d.hasCustomName())
            g.drawString(font, e, x + W - 6 - font.width(e), y + 4, 0xFFD8E0D0, false);
        dibujarlo(g, x, y, pt);

        int cx = x + 126, w = W - 132, cy = y + 23;
        cy = renglon(g, "Vida", Math.round(d.getHealth()) + "/" + Math.round(d.getMaxHealth()), d.getHealth() / d.getMaxHealth(), 0xFFE84A4A, cx, cy, w);
        cy = renglon(g, "Comida", d.famelico() ? "¡Muerto de hambre!" : d.hambriento() ? "Con hambre" : d.saciado() + " %", d.saciado() / 100f, d.hambriento() ? 0xFFFF7A20 : 0xFFD8A048, cx, cy, w);
        cy = renglon(g, "Crecido", d.adulto() ? "Adulto" : d.crecido() + " %", d.crecido() / 100f, VERDE, cx, cy, w);
        g.drawString(font, "Come " + d.especie().dieta.nombre, cx, cy + 1, GRIS, false);
        cy += 13;
        List<FormattedCharSequence> l = new java.util.ArrayList<>(font.split(Component.literal(d.especie().poder + ": ").withColor(0x7CE05A)
                .append(Component.literal(d.especie().detalle).withColor(0xC4CCD4)), w));
        l.addAll(font.split(Component.literal(!d.adulto() ? "De adulto se puede montar" : d.ensillado() ? "Clic derecho para montar" : "Ponle una silla para montar").withColor(0x9AA4AE), w));
        for (FormattedCharSequence s : l) {
            g.drawString(font, s, cx, cy, 0xFFFFFFFF, false);
            cy += 10;
        }

        if (d.suelto() || d.famelico()) {
            g.drawString(font, d.suelto() ? "Se ha escapado: duérmelo o dale de comer" : "No obedece hasta que coma", x + 6, y + 142, NARANJA, false);
        } else
            for (int i = 0; i < 3; i++)
                boton(g, x + 6 + i * 87, y + 136, 82, ORDENES[i], i, mx, my);
        g.drawString(font, d.orden() == DinoEntity.LIBRE ? "Libre: vive por donde está y come solo" : d.orden() == DinoEntity.SEGUIR ? "Te sigue y pelea contigo" : "No se mueve de ahí", x + 6, y + 157, GRIS, false);
        clic = false;
    }

    private void dibujarlo(GuiGraphics g, int x, int y, float pt) {
        float bo = d.yBodyRot, boa = d.yBodyRotO, h = d.yHeadRot, ha = d.yHeadRotO, xr = d.getXRot(), xra = d.xRotO;
        d.yBodyRot = d.yBodyRotO = d.yHeadRot = d.yHeadRotO = (minecraft.player.tickCount + pt) * 1.2f % 360;
        d.setXRot(0);
        d.xRotO = 0;
        float k = Math.min(64 / Math.max(0.4f, d.getBbHeight()), 34 / Math.max(0.4f, d.getBbWidth()));
        g.enableScissor(x + 7, y + 23, x + 117, y + 127);
        InventoryScreen.renderEntityInInventory(g, x + 62, y + 108, k, new Vector3f(0, 0, 0), new Quaternionf().rotateZ(Mth.PI).rotateX(-0.2f), null, d);
        g.disableScissor();
        d.yBodyRot = bo;
        d.yBodyRotO = boa;
        d.yHeadRot = h;
        d.yHeadRotO = ha;
        d.setXRot(xr);
        d.xRotO = xra;
    }

    private int renglon(GuiGraphics g, String que, String cuanto, float parte, int color, int x, int y, int w) {
        g.drawString(font, que, x, y, GRIS, false);
        g.drawString(font, cuanto, x + w - font.width(cuanto), y, 0xFFFFFFFF, false);
        DinoCliente.barra(g, x, y + 10, w, parte, color);
        return y + 19;
    }

    private void boton(GuiGraphics g, int x, int y, int w, String texto, int id, int mx, int my) {
        boolean sobre = mx >= x && mx < x + w && my >= y && my < y + 16, puesto = d.orden() == id;
        g.fill(x, y, x + w, y + 16, OSCURO);
        g.fill(x + 1, y + 1, x + w - 1, y + 15, puesto ? VERDE : sobre ? 0xFF6A7A5C : 0xFF46523A);
        g.fill(x + 2, y + 2, x + w - 2, y + 14, puesto ? 0xFF2E4424 : 0xFF20281A);
        g.drawString(font, texto, x + (w - font.width(texto)) / 2, y + 4, puesto ? 0xFFFFFFFF : sobre ? 0xFFE0E8D8 : 0xFFB0BAA6, false);
        if (sobre && clic && !puesto) {
            clic = false;
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1));
            PacketDistributor.sendToServer(new OrdenDinoPayload(d.getId(), id));
        }
    }

    @Override
    public boolean mouseClicked(double x, double y, int b) {
        clic = b == 0;
        return super.mouseClicked(x, y, b);
    }
}
