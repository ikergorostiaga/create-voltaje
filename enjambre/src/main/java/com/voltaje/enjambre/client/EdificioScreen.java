package com.voltaje.enjambre.client;

import com.voltaje.enjambre.ser.Alimento;
import com.voltaje.enjambre.base.DefensaBlockEntity;
import com.voltaje.enjambre.base.EstomagoBlockEntity;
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
        if (edificio() == null || Cuerpo.alien(minecraft.player) == null || !edificio().alcance(minecraft.player))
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
            maqueta(g, x, y, w, h, 82 / EdificioObjeto.alto(e.que()), 42, (ticks + pt) * 0.012f, ms -> {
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
        if (boton(g, x + 12, y + alto() - 25, 80, t(e.parado ? "edificio:seguir" : "edificio:parar"), e.parado, NARANJA))
            pedir(EdificioBlockEntity.PARAR, 0);
        if (e instanceof ExtractorBlockEntity m)
            extractor(g, m, x + 106, y + 22, 178);
        else if (e instanceof ManantialBlockEntity m)
            manantial(g, m, x + 106, y + 22, 178);
        else if (e instanceof EstomagoBlockEntity m)
            estomago(g, m, x + 106, y + 22, 178);
        else if (e instanceof DefensaBlockEntity m)
            defensa(g, m, x + 106, y + 22, 178);
        else if (e instanceof com.voltaje.enjambre.base.TronoBlockEntity m)
            trono(g, m, x + 106, y + 22, 178);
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

    private void estomago(GuiGraphics g, EstomagoBlockEntity e, int x, int y, int w) {
        int luz = 0xFF000000 | e.color;
        ItemStack s = e.ahora();
        g.drawString(font, t("estomago:dentro"), x, y, 0xFFFFFFFF, false);
        for (int i = 0; i < EstomagoBlockEntity.HUECOS; i++)
            celda(g, x + i * 19, y + 12, e.entra.getStackInSlot(i), e.entra.getStackInSlot(i).getCount(), !s.isEmpty() && e.entra.getStackInSlot(i) == s, luz);
        float q = s.isEmpty() ? 0 : Mth.clamp((float) e.avance / e.tarda(), 0, 1);
        for (int k = 0; k < 29; k++) {
            float ola = 0.7f + 0.3f * Mth.sin(ticks * 0.3f - k * 0.6f);
            Trazo.hexagono(g, x + 4 + k * 6.05f, y + 39, 3, k < q * 29 ? Celulas.mezcla(0xA8FF60, ola) : 0xFF26303A);
        }
        int yy = y + 49;
        g.drawString(font, s.isEmpty() ? t("estomago:vacio") : t("estomago:come", s.getHoverName()), x, yy, s.isEmpty() ? GRIS : 0xFFD8FFB0, false);
        Alimento.Da d = s.isEmpty() ? null : Alimento.de(s);
        int n = Math.min(e.bocado(), Math.max(1, s.getCount()));
        if (!s.isEmpty()) {
            dato(g, x, yy + 12, w, t("estomago:masa"), "+" + String.format("%.1f", (d == null ? 0.1f : Math.max(0.1f, d.masa() * 0.7f)) * n).replace('.', ','));
            dato(g, x, yy + 23, w, t("estomago:energia"), "+" + num(EstomagoBlockEntity.fe(s) * n) + " FE");
            if (d != null && d.materia() != null)
                dato(g, x, yy + 34, w, d.materia().texto().getString(), "+" + d.cuanta() * n);
        } else
            parrafo(g, Component.translatable("estomago.voltaje_enjambre.nota"), x, yy + 12, w, 0xFF7C8A96);
        g.fill(x, yy + 50, x + w, yy + 51, 0xFF2A343E);
        if (interruptor(g, x, yy + 56, w, t("estomago:traga"), e.ajuste(EstomagoBlockEntity.TRAGA), luz))
            pedir(EstomagoBlockEntity.AJUSTE, EstomagoBlockEntity.TRAGA);
        if (interruptor(g, x, yy + 70, w, t("estomago:muerde"), e.ajuste(EstomagoBlockEntity.MUERDE), luz))
            pedir(EstomagoBlockEntity.AJUSTE, EstomagoBlockEntity.MUERDE);
    }

    /** La corte: cuántas crías de cada oficio quiere que ponga y cuántas hay. */
    private void trono(GuiGraphics g, com.voltaje.enjambre.base.TronoBlockEntity e, int x, int y, int w) {
        int luz = 0xFF000000 | e.color, tope = e.maximo();
        g.drawString(font, t("trono:corte"), x, y, 0xFFFFFFFF, false);
        String van = t("trono:van", e.total(), tope);
        g.drawString(font, van, x + w - font.width(van), y, GRIS, false);
        for (int i = 0; i < e.quiere.length; i++) {
            int fy = y + 12 + i * 34, casta = i;
            boolean pone = e.pone == i, s = sobre(x, fy, w, 32);
            g.fill(x, fy, x + w, fy + 32, pone ? luz : s ? ACERO : SOMBRA);
            g.fillGradient(x + 1, fy + 1, x + w - 1, fy + 31, 0xFF18222C, OSCURO);
            float pt = minecraft.getTimer().getGameTimeDeltaPartialTick(false), tt = ticks + pt;
            maqueta(g, x + 2, fy + 2, 34, 28, 21, 8, 0.7f + tt * 0.012f, ms -> Corte.hija(g.bufferSource().getBuffer(Celulas.tipo()), ms, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, tt, tt * 0.06f, s ? 1 : 0, e.color, casta, s ? 1 : 0));
            g.drawString(font, t("trono:casta" + i), x + 40, fy + 4, 0xFFFFFFFF, false);
            String l = t("trono:hace" + i);
            Trazo.texto(g, font, l, x + 40, fy + 14, 0.75f, GRIS, false);
            // las que hay y las que se le piden
            for (int k = 0; k < Math.max(e.quiere[i], e.hay[i]) && k < 13; k++)
                Trazo.hexagono(g, x + 43 + k * 7, fy + 26, 2.8f, k < e.hay[i] ? luz : k == e.hay[i] && pone ? Celulas.mezcla(e.color, 0.4f + 0.3f * Mth.sin(ticks * 0.3f)) : 0xFF33404C);
            String n = "" + e.quiere[i];
            g.drawCenteredString(font, n, x + w - 24, fy + 18, 0xFFFFFFFF);
            if (chico(g, x + w - 44, fy + 15, "−", e.quiere[i] > 0, luz))
                pedir(com.voltaje.enjambre.base.TronoBlockEntity.QUIERE, i * 2);
            if (chico(g, x + w - 17, fy + 15, "+", e.pedidas() < tope, luz))
                pedir(com.voltaje.enjambre.base.TronoBlockEntity.QUIERE, i * 2 + 1);
        }
        int yy = y + 117;
        float q = e.pone < 0 ? 0 : Mth.clamp((float) e.avance / e.tarda(), 0, 1);
        for (int k = 0; k < 29; k++) {
            float ola = 0.7f + 0.3f * Mth.sin(ticks * 0.3f - k * 0.6f);
            Trazo.hexagono(g, x + 4 + k * 6.05f, yy, 3, k < q * 29 ? Celulas.mezcla(e.color, ola) : 0xFF26303A);
        }
        g.drawString(font, e.informe(), x, yy + 7, e.pone < 0 ? GRIS : 0xFFD8E2EA, false);
        parrafo(g, Component.translatable("trono.voltaje_enjambre.nota"), x, yy + 18, w, 0xFF7C8A96);
    }

    /** Un botón de un solo signo. */
    private boolean chico(GuiGraphics g, int x, int y, String que, boolean puede, int luz) {
        boolean s = sobre(x, y, 14, 14);
        g.fill(x, y, x + 14, y + 14, puede && s ? luz : puede ? ACERO : SOMBRA);
        g.fill(x + 1, y + 1, x + 13, y + 13, OSCURO);
        g.drawCenteredString(font, que, x + 7, y + 3, puede ? 0xFFFFFFFF : 0xFF4A5662);
        return s && puede && clic;
    }

    private void defensa(GuiGraphics g, DefensaBlockEntity e, int x, int y, int w) {
        // un radar: los enemigos que tiene a tiro
        int r = 50, cx = x + w / 2, cy = y + r + 2, luz = 0xFF000000 | e.color;
        Trazo.hexagono(g, cx, cy, r, 0xFF0C1218);
        Trazo.marcoHexagono(g, cx, cy, r, 1.5f, Celulas.mezcla(e.color, 0.7f));
        Trazo.marcoHexagono(g, cx, cy, r * 0.6f, 1, 0x50000000 | e.color);
        float a = ticks * 0.08f;
        Trazo.linea(g, cx, cy, cx + Mth.sin(a) * r * 0.9f, cy - Mth.cos(a) * r * 0.9f, 1, 0x90000000 | e.color);
        int cuantos = 0;
        for (var v : minecraft.level.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class, new net.minecraft.world.phys.AABB(donde).inflate(e.alcance()), v -> v instanceof net.minecraft.world.entity.monster.Enemy && v.isAlive())) {
            float dx = (float) (v.getX() - donde.getX() - 0.5) / e.alcance(), dz = (float) (v.getZ() - donde.getZ() - 0.5) / e.alcance();
            if (dx * dx + dz * dz > 1)
                continue;
            cuantos++;
            boolean este = v.getId() == e.blanco;
            Trazo.hexagono(g, cx + dx * r * 0.85f, cy + dz * r * 0.85f, este ? 4 + Mth.sin(ticks * 0.4f) : 2.5f, este ? ROJO : NARANJA);
        }
        Trazo.hexagono(g, cx, cy, 4, luz);
        int yy = y + 2 * r + 8;
        g.drawCenteredString(font, t(cuantos == 0 ? "defensa:nadie" : "defensa:hay", cuantos), cx, yy, cuantos == 0 ? GRIS : ROJO);
        dato(g, x, yy + 13, w, t("defensa:alcance"), t("defensa:bloques", e.alcance()));
        dato(g, x, yy + 23, w, t("defensa:dano"), String.format("%.0f", e.dano()));
        dato(g, x, yy + 33, w, t("defensa:cuesta"), String.format("%.1f", e.masaPorGolpe()).replace('.', ',').replace(",0", "") + " + 400 FE");
    }
}
