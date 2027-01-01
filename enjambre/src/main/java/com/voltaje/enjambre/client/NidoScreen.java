package com.voltaje.enjambre.client;

import java.util.List;

import com.mojang.blaze3d.platform.Lighting;
import com.voltaje.enjambre.nido.NidoBlockEntity;
import com.voltaje.enjambre.red.Red;
import com.voltaje.enjambre.ser.Cuerpo;
import com.voltaje.enjambre.ser.Habilidad.Coste;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.joml.Quaternionf;

/** La pantalla del nido: cómo está de crecido, la masa y la energía, lo que refina y lo que pide para crecer. */
public class NidoScreen extends PantallaEnjambre {

    private final BlockPos donde;
    private int ticks = 0;

    public NidoScreen(BlockPos donde) {
        super(Component.translatable("nido.voltaje_enjambre.titulo"));
        this.donde = donde;
    }

    private NidoBlockEntity nido() {
        return minecraft.level != null && minecraft.level.getBlockEntity(donde) instanceof NidoBlockEntity n ? n : null;
    }

    private static String t(String que, Object... a) {
        return Component.translatable("nido.voltaje_enjambre." + que, a).getString();
    }

    @Override
    protected int ancho() {
        return 372;
    }

    @Override
    protected int alto() {
        return 196;
    }

    @Override
    protected String estado() {
        NidoBlockEntity n = nido();
        return n == null ? "" : n.es(minecraft.player) ? t("nivel", n.nivel) : t("ajeno", n.nombre);
    }

    @Override
    protected int colorEstado() {
        NidoBlockEntity n = nido();
        return n == null ? GRIS : n.es(minecraft.player) ? 0xFF000000 | n.color : NARANJA;
    }

    @Override
    public void tick() {
        ticks++;
        NidoBlockEntity n = nido();
        if (n == null || Cuerpo.alien(minecraft.player) == null || minecraft.player.distanceToSqr(donde.getCenter()) > 10 * 10)
            onClose();
    }

    private void pedir(int que) {
        pulsar();
        PacketDistributor.sendToServer(new Red.PideNido(donde, que));
    }

    /** Un botón que, si no se puede pulsar, se ve apagado. */
    private void pide(GuiGraphics g, int x, int y, int w, String texto, boolean puede, int que, int color) {
        boolean si = boton(g, x, y, w, texto, puede, color);
        if (!puede)
            g.fill(x, y, x + w, y + 16, 0x90141A22);
        if (si && puede)
            pedir(que);
    }

    @Override
    protected void dibujar(GuiGraphics g, int x, int y) {
        NidoBlockEntity n = nido();
        Cuerpo c = Cuerpo.alien(minecraft.player);
        if (n == null || c == null)
            return;
        boolean mio = n.es(minecraft.player);
        int luz = 0xFF000000 | n.color;
        dibujo(g, n, x + 6, y + 22, 92, 168);

        // lo que guarda
        int px = x + 106, w = 126;
        barra(g, px, y + 22, w, t("masa"), Mth.floor(n.masa) + " / " + n.cabe(), n.masa / n.cabe(), luz);
        barra(g, px, y + 42, w, t("energia"), Trazo.corto(n.fe()) + " FE", (float) n.fe() / n.feMax(), 0xFFFFD24A);
        pide(g, px, y + 63, 61, t("dar"), mio && c.masa > 11 && n.masa < n.cabe(), NidoBlockEntity.DAR, luz);
        pide(g, px + 65, y + 63, 61, t("coger"), mio && n.masa >= 1 && c.masa < c.max() - 0.5f, NidoBlockEntity.COGER, luz);

        // lo que refina
        g.fill(px, y + 84, px + w, y + 85, 0xFF2A343E);
        g.drawString(font, t("refina", String.format("%.1f", n.saca()).replace('.', ',').replace(",0", "")), px, y + 89, GRIS, false);
        for (int i = 0; i < NidoBlockEntity.HUECOS; i++) {
            caja(g, px + i * 21, y + 100, n.entra.getStackInSlot(i));
            caja(g, px + i * 21, y + 136, n.sale.getStackInSlot(i));
        }
        float q = n.trabaja() ? Mth.clamp((float) n.avance / n.tarda(), 0, 1) : 0;
        for (int i = 0; i < 21; i++) {
            float ola = 0.7f + 0.3f * Mth.sin(ticks * 0.3f - i * 0.6f);
            Trazo.hexagono(g, px + 3 + i * 6, y + 128.5f, 2.9f, i < q * 21 ? Celulas.mezcla(n.color, ola) : 0xFF26303A);
        }
        pide(g, px, y + 161, 61, t("meter"), mio && lleva(), NidoBlockEntity.METER, luz);
        pide(g, px + 65, y + 161, 61, t("sacar"), mio && hay(n), NidoBlockEntity.SACAR, luz);
        if (!n.trabaja() && !n.dentro().isEmpty() && n.fe() < NidoBlockEntity.FE_REFINAR)
            g.drawString(font, t("sin_energia"), px, y + 181, ROJO, false);
        else if (n.trabaja())
            g.drawString(font, t("refinando"), px, y + 181, VERDE, false);

        // lo que hace falta para crecer
        int cx = x + 242, cw = 124;
        g.fill(cx - 5, y + 20, cx - 4, y + alto() - 4, 0xFF2A343E);
        for (int i = 1; i <= NidoBlockEntity.NIVELES; i++) {
            float hx = cx + 12 + (i - 1) * 50, hy = y + 34;
            if (i < NidoBlockEntity.NIVELES)
                Trazo.linea(g, hx, hy, hx + 50, hy, 2, n.nivel > i ? luz : 0xFF333E48);
            Trazo.hexagono(g, hx, hy, 12, n.nivel >= i ? luz : 0xFF333E48);
            Trazo.hexagono(g, hx, hy, 10, n.nivel >= i ? 0xFF1C3038 : 0xFF141A22);
            if (n.nivel == i)
                Trazo.marcoHexagono(g, hx, hy, 13 + Mth.sin(ticks * 0.15f), 1, 0xFFFFFFFF);
            g.drawCenteredString(font, "" + i, (int) hx, (int) hy - 4, n.nivel >= i ? 0xFFFFFFFF : 0xFF5A646E);
        }
        int yy = y + 52;
        boolean arriba = n.nivel >= NidoBlockEntity.NIVELES;
        g.drawString(font, t(arriba ? "completo" : "siguiente"), cx, yy, arriba ? 0xFFFFE08A : 0xFFFFFFFF, false);
        yy += 11;
        for (FormattedCharSequence s : font.split(Component.translatable("nido.voltaje_enjambre.gana" + (arriba ? 3 : n.nivel)), cw)) {
            g.drawString(font, s, cx, yy, 0xFFB8C4CE, false);
            yy += 9;
        }
        if (arriba) {
            boolean sabe = c.colmena != null;
            pide(g, cx, y + 170, cw, t(sabe ? "otra" : "buscar"), mio, NidoBlockEntity.BUSCAR, 0xFFFF5A48);
            if (sabe) {
                g.drawString(font, t("colmena"), cx, y + 146, 0xFFFF8A78, false);
                g.drawString(font, "X " + c.colmena.getX() + "   Z " + c.colmena.getZ(), cx, y + 156, 0xFFFFFFFF, false);
            }
            return;
        }
        yy = y + 113;
        int pide = NidoBlockEntity.MASA_CRECER[n.nivel - 1];
        Trazo.hexagono(g, cx + 5, yy + 5, 4.5f, luz);
        coste(g, cx, yy, cw, t("masa_nido"), Mth.floor(n.masa), pide);
        for (Coste k : NidoBlockEntity.CRECER.get(n.nivel - 1)) {
            yy += 13;
            Trazo.objeto(g, Trazo.de(k.materia()), cx, yy, 11);
            coste(g, cx, yy, cw, k.materia().texto().getString(), c.tiene(k.materia()), k.cuanto());
        }
        pide(g, cx, y + 170, cw, t("crecer"), mio && (n.alcanza(c) || minecraft.player.hasInfiniteMaterials()), NidoBlockEntity.SUBIR, luz);
    }

    private void coste(GuiGraphics g, int x, int y, int w, String que, int hay, int pide) {
        String s = Trazo.corto(hay) + "/" + pide;
        g.drawString(font, que, x + 14, y + 2, hay >= pide ? 0xFFE0E8EE : 0xFF9AA8B4, false);
        g.drawString(font, s, x + w - font.width(s), y + 2, hay >= pide ? VERDE : ROJO, false);
    }

    private void caja(GuiGraphics g, int x, int y, ItemStack s) {
        hueco(g, x, y, s);
    }

    private boolean lleva() {
        for (ItemStack s : minecraft.player.getInventory().items)
            if (NidoBlockEntity.refina(s))
                return true;
        return false;
    }

    private static boolean hay(NidoBlockEntity n) {
        for (int i = 0; i < NidoBlockEntity.HUECOS; i++)
            if (!n.sale.getStackInSlot(i).isEmpty())
                return true;
        return false;
    }

    /** El nido de verdad, en pequeño y dando vueltas. */
    private void dibujo(GuiGraphics g, NidoBlockEntity n, int x, int y, int w, int h) {
        g.fill(x, y, x + w, y + h, OSCURO);
        g.fillGradient(x + 1, y + 1, x + w - 1, y + h - 1, 0xFF16222C, 0xFF0A1016);
        for (int i = 0; i < 24; i++) {
            float t = ticks * (0.1f + 0.3f * Celulas.azar(i, 1)) + 200 * Celulas.azar(i, 2);
            Trazo.hexagono(g, x + 4 + (w - 8) * Celulas.azar(i, 3), y + h - 4 - t % (h - 8), 0.8f + 1.3f * Celulas.azar(i, 4), 0x60000000 | n.color);
        }
        g.flush();
        var r = minecraft.getBlockEntityRenderDispatcher().getRenderer(n);
        if (r == null)
            return;
        float talla = n.nivel == 1 ? 27 : n.nivel == 2 ? 19 : 18, pt = minecraft.getTimer().getGameTimeDeltaPartialTick(false);
        g.enableScissor(x + 1, y + 1, x + w - 1, y + h - 1);
        g.pose().pushPose();
        g.pose().translate(x + w / 2f, y + h - (n.nivel == 3 ? 34 : 50), 120);
        g.pose().scale(talla, talla, -talla);
        g.pose().mulPose(new Quaternionf().rotateZ(Mth.PI).rotateX(-0.38f).rotateY((ticks + pt) * 0.012f));
        g.pose().translate(-0.5, 0, -0.5);
        Lighting.setupForEntityInInventory();
        r.render(n, pt, g.pose(), g.bufferSource(), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        g.flush();
        g.pose().popPose();
        g.disableScissor();
        Lighting.setupFor3DItems();
        List<FormattedCharSequence> l = font.split(Component.translatable("nido.voltaje_enjambre.radio", n.radio()), w - 8);
        for (int i = 0; i < l.size(); i++)
            g.drawCenteredString(font, l.get(i), x + w / 2, y + h - 3 - (l.size() - i) * 9, 0xFF8FA0AE);
    }
}
