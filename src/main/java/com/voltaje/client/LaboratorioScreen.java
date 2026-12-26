package com.voltaje.client;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.voltaje.genetica.Adn;
import com.voltaje.genetica.Cuerpo;
import com.voltaje.genetica.Gen;
import com.voltaje.genetica.GeneticaRegistro;
import com.voltaje.genetica.LaboratorioBlockEntity;
import com.voltaje.genetica.LaboratorioMenu;
import com.voltaje.genetica.QuimeraEntity;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Inventory;

/** La pantalla del laboratorio: las dos muestras, cómo va a quedar la mezcla (dando vueltas) y lo que sabrá hacer. */
public class LaboratorioScreen extends AbstractContainerScreen<LaboratorioMenu> {

    private static final int MORADO = 0xFFB070F6, CIAN = 0xFF4FD8E8, GRIS = 0xFF9AA4AE, VERDE = 0xFF6FD85A, NARANJA = 0xFFF2A33C, OSCURO = 0xFF0B0F14, CLARO = 0xFFC4CCD4;
    private static final int PX = 178, PY = 20, PW = 146, PH = 100;

    private boolean clic = false;
    @Nullable
    private QuimeraEntity muestra;

    public LaboratorioScreen(LaboratorioMenu menu, Inventory inv, Component titulo) {
        super(menu, inv, titulo);
        imageWidth = 330;
        imageHeight = 233;
    }

    @Override
    protected void renderBg(GuiGraphics g, float pt, int mx, int my) {
        int x = leftPos, y = topPos, w = imageWidth, h = imageHeight;
        CampanaCliente.marco(g, x - 3, y - 3, w + 6, h + 6, 0xFF1C1828);
        g.fill(x, y, x + w, y + 15, 0xFF2B2440);
        g.fill(x, y + 15, x + w, y + 16, MORADO);
        for (var s : menu.slots) {
            g.fill(x + s.x - 1, y + s.y - 1, x + s.x + 17, y + s.y + 17, s.index == 0 ? CIAN : s.index == 1 ? MORADO : 0xFF46525E);
            g.fill(x + s.x, y + s.y, x + s.x + 16, y + s.y + 16, OSCURO);
        }
        g.fill(x + PX, y + PY, x + PX + PW, y + PY + PH, 0xFF46425E);
        g.fillGradient(x + PX + 1, y + PY + 1, x + PX + PW - 1, y + PY + PH - 1, 0xFF120C20, 0xFF2A1748);
        g.fill(x + PX, y + PY + PH + 4, x + w - 6, y + h - 6, OSCURO);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mx, int my) {
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        super.render(g, mx, my, pt);
        int x = leftPos, y = topPos;
        g.drawString(font, title, x + 6, y + 4, 0xFFFFFFFF, false);
        LaboratorioBlockEntity l = menu.laboratorio();
        if (l != null) {
            String e = l.estado();
            g.drawString(font, e, x + imageWidth - 6 - font.width(e), y + 4, l.creciendo() && !e.startsWith("Falta") ? CIAN : e.startsWith("Falta") ? NARANJA : VERDE, false);
            mandos(g, l, x, y, mx, my);
            EntityType<?> a = l.cuerpo(), b = l.gen();
            ensenar(g, a, b, l.montura(), x, y, pt);
            ficha(g, a, b, l.montura(), x + PX, y + PY + PH + 4, imageWidth - PX - 6, imageHeight - PY - PH - 10);
        }
        clic = false;
        renderTooltip(g, mx, my);
    }

    private void mandos(GuiGraphics g, LaboratorioBlockEntity l, int x, int y, int mx, int my) {
        g.drawString(font, "Muestras de ADN", x + 8, y + 20, GRIS, false);
        renglon(g, "Cuerpo", l.cuerpo(), "el tamaño y la forma", CIAN, x + 30, y + LaboratorioMenu.Y_A - 1);
        renglon(g, "Gen", l.gen(), "los colores y el poder", MORADO, x + 30, y + LaboratorioMenu.Y_B - 1);
        int pide = LaboratorioBlockEntity.comidaPara(l.montura());
        g.drawString(font, "Comida", x + 30, y + LaboratorioMenu.Y_COMIDA - 1, GRIS, false);
        String s = l.comida() + "/" + pide;
        g.drawString(font, s, x + 168 - font.width(s), y + LaboratorioMenu.Y_COMIDA - 1, l.comida() >= pide ? VERDE : NARANJA, false);
        barra(g, x + 30, y + LaboratorioMenu.Y_COMIDA + 10, 138, l.comida() / (float) pide, 0xFFE8A050);
        // mascota o montura, y el botón
        boton(g, x + 8, y + 113, 50, "Mascota", !l.montura() ? CIAN : GRIS, !l.creciendo(), LaboratorioBlockEntity.MASCOTA, mx, my);
        boton(g, x + 60, y + 113, 52, "Montura", l.montura() ? CIAN : GRIS, !l.creciendo(), LaboratorioBlockEntity.MONTURA, mx, my);
        boton(g, x + 114, y + 113, 56, "¡Mezclar!", VERDE, l.cuerpo() != null && l.falta().isEmpty() && !l.creciendo() && !l.abierto(), LaboratorioBlockEntity.CREAR, mx, my);
        barra(g, x + 9, y + 131, 78, l.creciendo() ? l.hecho() : l.abierto() ? 1 : 0, MORADO);
        barra(g, x + 91, y + 131, 78, l.getEnergiaGui() / (float) Math.max(1, l.getCapacidadGui()), 0xFFFF6A3C);
        g.drawString(font, "Crecido", x + 9, y + 140, GRIS, false);
        g.drawString(font, String.format("%,d FE", l.getEnergiaGui()).replace(',', '.'), x + 91, y + 140, GRIS, false);
    }

    private void renglon(GuiGraphics g, String que, @Nullable EntityType<?> t, String da, int color, int x, int y) {
        g.drawString(font, que + ": ", x, y, color, false);
        int w = font.width(que + ": ");
        g.drawString(font, t == null ? "-" : CampanaCliente.corta(font, t.getDescription().getString(), 138 - w), x + w, y, 0xFFFFFFFF, false);
        g.drawString(font, t == null ? da : "Gen " + Gen.de(t).nombre, x, y + 10, t == null ? 0xFF6A7480 : 0xFF000000 | Gen.de(t).color, false);
    }

    /** Cómo va a quedar, dando vueltas. */
    private void ensenar(GuiGraphics g, @Nullable EntityType<?> a, @Nullable EntityType<?> b, boolean montura, int x, int y, float pt) {
        if (a == null || b == null) {
            String s = "Pon dos muestras";
            g.drawString(font, s, x + PX + (PW - font.width(s)) / 2, y + PY + PH / 2 - 4, GRIS, false);
            return;
        }
        if (muestra == null)
            muestra = GeneticaRegistro.QUIMERA.get().create(minecraft.level);
        if (muestra == null)
            return;
        if (muestra.tipoCuerpo() != a || muestra.tipoGen() != b || muestra.montura() != montura)
            muestra.mezclar(a, b, montura);
        float t = minecraft.player.tickCount + pt;
        muestra.tickCount = minecraft.player.tickCount;
        muestra.yBodyRot = muestra.yBodyRotO = muestra.yHeadRot = muestra.yHeadRotO = t * 1.6f % 360;
        muestra.alas = muestra.alasAntes = 0.5f + 0.5f * Mth.sin(t * 0.03f);
        float k = Math.min(62 / Math.max(0.5f, muestra.getBbHeight()), 60 / Math.max(0.5f, muestra.getBbWidth() * 1.3f));
        g.enableScissor(x + PX + 1, y + PY + 1, x + PX + PW - 1, y + PY + PH - 1);
        InventoryScreen.renderEntityInInventory(g, x + PX + PW / 2f, y + PY + PH - 14, k, new Vector3f(0, 0, 0), new Quaternionf().rotateZ(Mth.PI).rotateX(-0.2f), null, muestra);
        g.disableScissor();
        String n = Adn.nombre(a, b);
        g.drawString(font, n, x + PX + (PW - font.width(n)) / 2, y + PY + 5, 0xFFFFFFFF, true);
    }

    private void ficha(GuiGraphics g, @Nullable EntityType<?> a, @Nullable EntityType<?> b, boolean montura, int x, int y, int w, int h) {
        List<net.minecraft.util.FormattedCharSequence> l = new ArrayList<>();
        if (a == null || b == null) {
            l.addAll(font.split(Component.literal("La primera muestra pone el cuerpo. La segunda, los colores y un poder que se usa montado, con clic izquierdo.").withColor(0x9AA4AE), w - 10));
        } else {
            Cuerpo c = Cuerpo.de(a);
            Gen ga = Gen.de(a), gb = Gen.de(b);
            float k = (montura ? 1.3f : 1) * (ga == Gen.FUERZA || gb == Gen.FUERZA ? 2 : 1);
            l.addAll(font.split(Component.literal("Vida " + Math.round(c.vida() * k) + "   Daño " + Math.round(c.dano() * k)).withColor(0xFFFFFF), w - 10));
            l.addAll(font.split(Component.literal(gb.pasivo).withColor(gb.color), w - 10));
            if (ga != gb)
                l.addAll(font.split(Component.literal(ga.pasivo).withColor(ga.color), w - 10));
            l.addAll(font.split(Component.literal(gb.poder + ": ").withColor(0x4FD8E8).append(Component.literal(gb.detalle).withColor(0xC4CCD4)), w - 10));
        }
        for (int i = 0; i < l.size() && 5 + i * 10 < h - 8; i++)
            g.drawString(font, l.get(i), x + 5, y + 5 + i * 10, CLARO, false);
    }

    private static void barra(GuiGraphics g, int x, int y, int w, float tanto, int color) {
        g.fill(x - 1, y - 1, x + w + 1, y + 6, 0xFF2A333E);
        g.fill(x, y, x + w, y + 5, 0xFF07090D);
        int l = Math.round(w * Mth.clamp(tanto, 0, 1));
        g.fill(x, y, x + l, y + 5, color);
        g.fill(x, y, x + l, y + 1, 0x60FFFFFF);
    }

    private void boton(GuiGraphics g, int x, int y, int w, String texto, int color, boolean vale, int id, int mx, int my) {
        boolean sobre = mx >= x && mx < x + w && my >= y && my < y + 14;
        int c = vale || color == CIAN ? color : 0xFF55606B;
        g.fill(x, y, x + w, y + 14, 0xFF07090D);
        g.fill(x + 1, y + 1, x + w - 1, y + 13, sobre && vale || color == CIAN ? c : 0xFF46525E);
        g.fill(x + 2, y + 2, x + w - 1, y + 13, sobre && vale ? 0xFF3A3352 : 0xFF241F36);
        g.drawString(font, texto, x + (w - font.width(texto)) / 2, y + 3, sobre && vale ? 0xFFFFFFFF : c, false);
        if (sobre && clic && vale) {
            clic = false;
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1));
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id);
        }
    }

    @Override
    public boolean mouseClicked(double x, double y, int b) {
        clic = b == 0;
        return super.mouseClicked(x, y, b);
    }
}
