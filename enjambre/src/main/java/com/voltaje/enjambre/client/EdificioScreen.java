package com.voltaje.enjambre.client;

import com.voltaje.enjambre.base.EdificioBlockEntity;
import com.voltaje.enjambre.base.ExtractorBlockEntity;
import com.voltaje.enjambre.base.ManantialBlockEntity;
import com.voltaje.enjambre.base.ManantialBlockEntity.Liquido;
import com.voltaje.enjambre.base.Mineral;
import com.voltaje.enjambre.red.Red;
import com.voltaje.enjambre.ser.Cuerpo;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.network.PacketDistributor;

/** La pantalla del extractor y la del manantial: qué sacar y cómo va. */
public class EdificioScreen extends PantallaEnjambre {

    private final BlockPos donde;
    private int ticks = 0;

    public EdificioScreen(BlockPos donde) {
        super(net.minecraft.client.Minecraft.getInstance().level.getBlockState(donde).getBlock().getName());
        this.donde = donde;
    }

    private EdificioBlockEntity edificio() {
        return minecraft.level != null && minecraft.level.getBlockEntity(donde) instanceof EdificioBlockEntity e ? e : null;
    }

    @Override
    protected int ancho() {
        return 290;
    }

    @Override
    protected int alto() {
        return 178;
    }

    @Override
    protected String estado() {
        EdificioBlockEntity e = edificio();
        if (e == null)
            return "";
        Component p = e.pega();
        return (p != null ? p : Component.translatable("edificio.voltaje_enjambre." + (e.trabaja ? "trabajando" : "quieto"))).getString();
    }

    @Override
    protected int colorEstado() {
        EdificioBlockEntity e = edificio();
        return e == null ? GRIS : e.pega() != null ? e.listo() ? ROJO : NARANJA : e.trabaja ? VERDE : GRIS;
    }

    @Override
    public void tick() {
        ticks++;
        if (edificio() == null || Cuerpo.alien(minecraft.player) == null || minecraft.player.distanceToSqr(donde.getCenter()) > 10 * 10)
            onClose();
    }

    private void pedir(int que, int dato) {
        pulsar();
        PacketDistributor.sendToServer(new Red.PideBase(donde, que, dato, ItemStack.EMPTY));
    }

    /** El edificio de verdad, dando vueltas. */
    private void modelo(GuiGraphics g, EdificioBlockEntity e, int x, int y, int w, int h) {
        vitrina(g, x, y, w, h, ticks, e.color);
        var r = minecraft.getBlockEntityRenderDispatcher().getRenderer(e);
        float pt = minecraft.getTimer().getGameTimeDeltaPartialTick(false);
        long[] c = e.camino;
        e.camino = new long[0];
        if (r != null)
            maqueta(g, x, y, w, h, e instanceof ManantialBlockEntity ? 34 : 25, 30, (ticks + pt) * 0.012f, ms -> {
                ms.translate(-0.5, 0, -0.5);
                r.render(e, pt, ms, g.bufferSource(), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
            });
        e.camino = c;
    }

    @Override
    protected void dibujar(GuiGraphics g, int x, int y) {
        EdificioBlockEntity e = edificio();
        if (e == null)
            return;
        modelo(g, e, x + 6, y + 22, 92, alto() - 28);
        if (e instanceof ExtractorBlockEntity m)
            extractor(g, m, x + 106, y + 22, 178);
        else if (e instanceof ManantialBlockEntity m)
            manantial(g, m, x + 106, y + 22, 178);
    }

    private static String t(String que, Object... a) {
        return Component.translatable(que.replace(":", ".voltaje_enjambre."), a).getString();
    }

    private void dato(GuiGraphics g, int x, int y, int w, String que, String cuanto) {
        g.drawString(font, que, x, y, GRIS, false);
        g.drawString(font, cuanto, x + w - font.width(cuanto), y, 0xFFFFFFFF, false);
    }

    private static String seg(int ticks) {
        return String.format("%.1f s", ticks / 20f).replace('.', ',');
    }

    private void extractor(GuiGraphics g, ExtractorBlockEntity e, int x, int y, int w) {
        int luz = 0xFF000000 | e.color;
        g.drawString(font, t("extractor:elige"), x, y, 0xFFFFFFFF, false);
        Mineral encima = null;
        int i = 0;
        for (Mineral m : Mineral.TODOS) {
            if (m.bloque() == Blocks.AIR)
                continue;
            int cx = x + i % 8 * 22, cy = y + 12 + i / 8 * 22;
            boolean puesto = e.mineral == m, s = sobre(cx, cy, 20, 20);
            g.fill(cx, cy, cx + 20, cy + 20, puesto ? luz : s ? ACERO : SOMBRA);
            g.fill(cx + 1, cy + 1, cx + 19, cy + 19, puesto ? 0xFF2A3A48 : OSCURO);
            g.renderItem(m.pila(), cx + 2, cy + 2);
            if (m == Mineral.TODO)
                Trazo.texto(g, font, "*", cx + 14, cy + 2, 1, 0xFFFFFFFF, true);
            g.fill(cx + 1, cy + 18, cx + 19, cy + 19, 0xFF000000 | m.color);
            if (s) {
                encima = m;
                if (clic && !puesto)
                    pedir(ExtractorBlockEntity.MINERAL, m.ordinal());
            }
            i++;
        }
        int yy = y + 62;
        g.fill(x, yy - 3, x + w, yy - 2, 0xFF2A343E);
        g.drawString(font, e.mineral.texto(), x, yy + 1, Celulas.entre(e.mineral.color, 0xFFFFFF, 0.35f), false);
        String como = e.como().getString();
        g.drawString(font, como, x + w - font.width(como), yy + 1, e.honda ? NARANJA : 0xFFD8E2EA, false);
        float q = e.trabaja ? Mth.clamp((e.avance + ticks % 20) / (float) Math.max(1, e.tarda()), 0, 1) : 0;
        for (int k = 0; k < 29; k++) {
            float ola = 0.7f + 0.3f * Mth.sin(ticks * 0.3f - k * 0.6f);
            Trazo.hexagono(g, x + 4 + k * 6.05f, yy + 18, 3, k < q * 29 ? Celulas.mezcla(e.ahora.color, ola) : 0xFF26303A);
        }
        dato(g, x, yy + 28, w, t("extractor:cada"), seg(e.tarda()));
        dato(g, x, yy + 39, w, t("edificio:gasta"), num(e.fe()) + " FE");
        int lado = 2 * e.radio() + 1;
        dato(g, x, yy + 50, w, t("extractor:alcance"), lado + " x " + lado + " chunks");
        parrafo(g, Component.translatable("extractor.voltaje_enjambre." + (e.honda ? "nota_honda" : "nota")), x, yy + 62, w, 0xFF7C8A96);
        if (encima != null)
            g.renderTooltip(font, encima.texto(), mx, my);
    }

    private void manantial(GuiGraphics g, ManantialBlockEntity e, int x, int y, int w) {
        int luz = 0xFF000000 | e.color;
        g.drawString(font, t("manantial:elige"), x, y, 0xFFFFFFFF, false);
        for (Liquido q : Liquido.TODOS) {
            int cx = x + q.ordinal() * 60, cy = y + 12;
            boolean puesto = e.liquido == q, puede = e.nivel >= q.nivel, s = sobre(cx, cy, 58, 30);
            g.fill(cx, cy, cx + 58, cy + 30, puesto ? luz : s && puede ? ACERO : SOMBRA);
            g.fill(cx + 1, cy + 1, cx + 57, cy + 29, puesto ? 0xFF2A3A48 : OSCURO);
            if (q.fluido().getBucket() != net.minecraft.world.item.Items.AIR)
                g.renderItem(new ItemStack(q.fluido().getBucket()), cx + 21, cy + 2);
            else {
                // no tiene cubo: una gota de él
                g.fill(cx + 20, cy + 2, cx + 38, cy + 18, 0xFF6A7682);
                var ver = net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions.of(q.fluido());
                g.blit(cx + 21, cy + 3, 0, 16, 14, minecraft.getTextureAtlas(net.minecraft.world.inventory.InventoryMenu.BLOCK_ATLAS).apply(ver.getStillTexture()));
            }
            String n = puede ? q.texto().getString() : t("edificio:pide_nivel", q.nivel);
            Trazo.texto(g, font, n, cx + 29 - font.width(n) * 0.4f, cy + 20, 0.8f, puede ? 0xFFFFFFFF : ROJO, false);
            if (!puede)
                g.fill(cx, cy, cx + 58, cy + 30, 0x80141A22);
            if (s && puede && clic && !puesto)
                pedir(ManantialBlockEntity.LIQUIDO, q.ordinal());
        }
        // el tanque
        int ty = y + 50, tw = 46, th = 90;
        g.fill(x, ty, x + tw, ty + th, SOMBRA);
        g.fill(x + 1, ty + 1, x + tw - 1, ty + th - 1, OSCURO);
        float lleno = Mth.clamp(e.lleno, 0, 1) * (th - 4);
        for (int i = 0; i < tw - 4; i++) {
            float h = lleno + (lleno > 2 ? 1.2f * Mth.sin(ticks * 0.14f + i * 0.35f) : 0);
            int alto = Math.round(Mth.clamp(h, 0, th - 4));
            g.fillGradient(x + 2 + i, ty + th - 2 - alto, x + 3 + i, ty + th - 2, 0xFF000000 | Celulas.entre(e.liquido.color, 0xFFFFFF, 0.25f), 0xFF000000 | Celulas.mezcla(e.liquido.color, 0.55f));
        }
        for (int i = 1; i < 8; i++)
            g.fill(x + tw - 10, ty + i * th / 8, x + tw - 2, ty + i * th / 8 + 1, 0x90FFFFFF);
        int dx = x + tw + 8, dw = w - tw - 8;
        dato(g, dx, ty + 2, dw, t("manantial:dentro"), String.format("%.1f", e.tanque.getFluidAmount() / 1000f).replace('.', ',') + " / " + ManantialBlockEntity.CABE / 1000);
        dato(g, dx, ty + 14, dw, t("manantial:saca"), String.format("%.1f", e.cuanto() * 20f / ManantialBlockEntity.CADA / 1000).replace('.', ','));
        dato(g, dx, ty + 26, dw, t("edificio:gasta"), num(e.liquido.fe * 20 / ManantialBlockEntity.CADA) + " FE/s");
        parrafo(g, Component.translatable("manantial.voltaje_enjambre.nota"), dx, ty + 42, dw, 0xFF7C8A96);
    }
}
