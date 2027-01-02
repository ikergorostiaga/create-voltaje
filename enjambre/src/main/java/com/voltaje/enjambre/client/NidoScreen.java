package com.voltaje.enjambre.client;

import java.util.List;

import com.mojang.blaze3d.platform.Lighting;
import com.voltaje.enjambre.base.HormigueroBlockEntity;
import com.voltaje.enjambre.base.EdificioBlockEntity;
import com.voltaje.enjambre.base.Edificio;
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

    private static final int COLS = 12, FILAS = 5;
    private static int hoja = 0;

    private final BlockPos donde;
    private int ticks = 0, elegido = 0, fila = 0;
    private String busca = "";
    private Red.Base base;
    private Mapa mapa;
    /** El edificio que se está mirando en el mapa, desde qué fila se ve la lista y cuántos bloques caben a cada lado. */
    private long mirado = 0;
    private int lista = 0;
    private float zoom = 0;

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
        if (hoja > 0 && ticks % 10 == 1)
            pedir(NidoBlockEntity.VER, 0, ItemStack.EMPTY, false);
        NidoBlockEntity n = nido();
        if (n != null && hoja == 3) {
            if (mapa == null)
                mapa = new Mapa();
            mapa.tick(minecraft.level, donde, n.colonia.lejos(), n.color);
        }
        if (n == null || Cuerpo.alien(minecraft.player) == null || minecraft.player.distanceToSqr(donde.getCenter()) > 10 * 10)
            onClose();
    }

    private void pedir(int que) {
        pulsar();
        PacketDistributor.sendToServer(new Red.PideNido(donde, que));
    }

    /** Ha llegado lo que hay en la despensa. */
    void base(Red.Base b) {
        if (b.donde().equals(donde))
            base = b;
    }

    private void pedir(int que, int dato, ItemStack cosa, boolean suena) {
        if (suena)
            pulsar();
        PacketDistributor.sendToServer(new Red.PideBase(donde, que, dato, cosa));
    }

    @Override
    public boolean charTyped(char c, int mods) {
        if (hoja == 2 && c >= ' ' && busca.length() < 22) {
            busca += c;
            fila = 0;
        }
        return true;
    }

    @Override
    public boolean keyPressed(int tecla, int scan, int mods) {
        if (hoja != 2 || tecla == 256)
            return super.keyPressed(tecla, scan, mods);
        if (tecla == 259 && !busca.isEmpty())
            busca = busca.substring(0, busca.length() - 1);
        return true;
    }

    @Override
    public void removed() {
        super.removed();
        if (mapa != null)
            mapa.cerrar();
        mapa = null;
    }

    @Override
    public boolean mouseScrolled(double x, double y, double dx, double dy) {
        if (hoja == 3) {
            if (x < (width - ancho()) / 2f + 180)
                zoom = Mth.clamp(zoom - (float) Math.signum(dy) * 4, 8, Mapa.R);
            else
                lista = Math.max(0, lista - (int) Math.signum(dy));
            return true;
        }
        fila = Math.max(0, fila - (int) Math.signum(dy));
        return true;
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
        int luz = 0xFF000000 | n.color, sx = x + 14 + font.width(title);
        String[] hojas = { "hoja_nido", "hoja_edificios", "hoja_despensa", "hoja_mapa" };
        for (int i = 0; i < hojas.length; i++) {
            int cual = i;
            sx = solapa(g, sx, y + 2, t(hojas[i]), hoja == i, luz, () -> {
                hoja = cual;
                ticks = 0;
            });
        }
        if (hoja == 1) {
            edificios(g, n, c, x, y, mio, luz);
            return;
        }
        if (hoja == 2) {
            despensa(g, n, x, y, mio, luz);
            return;
        }
        if (hoja == 3) {
            mapa(g, n, x, y, mio, luz);
            return;
        }
        // desde el tercer nivel, debajo del dibujo va lo de la otra colmena
        boolean nota = n.nivel >= NidoBlockEntity.NOTA;
        dibujo(g, n, x + 6, y + 22, 92, nota ? 122 : 168);
        if (n.nivel >= com.voltaje.enjambre.nido.AndanteEntity.NIVEL) {
            pide(g, x + 10, y + 124, 84, t("andar"), mio && n.masa >= com.voltaje.enjambre.nido.AndanteEntity.MASA, NidoBlockEntity.LEVANTAR, luz);
            if (sobre(x + 10, y + 124, 84, 16))
                setTooltipForNextRenderPass(font.split(Component.translatable("nido.voltaje_enjambre.andar_ayuda"), 200));
        }
        if (nota) {
            boolean sabe = c.colmena != null;
            var gue = n.guerra;
            String aviso = gue.ataca ? t("guerra_quedan", gue.quedan) : sabe ? t("guerra_falta", String.format("%d:%02d", Math.max(0, gue.falta) / 1_200, Math.max(0, gue.falta) / 20 % 60)) : "";
            g.drawString(font, aviso.isEmpty() ? t("colmena") : aviso, x + 8, y + 149, gue.ataca && ticks / 5 % 2 == 0 ? 0xFFFFFFFF : 0xFFFF8A78, false);
            if (!aviso.isEmpty() && sobre(x + 6, y + 146, 92, 24))
                setTooltipForNextRenderPass(font.split(Component.translatable("nido.voltaje_enjambre.guerra_ayuda", gue.van, gue.brotes.size()), 190));
            g.drawString(font, sabe ? "X " + c.colmena.getX() + "  Z " + c.colmena.getZ() : t("colmena_no"), x + 8, y + 160, sabe ? 0xFFFFFFFF : GRIS, false);
            pide(g, x + 6, y + 173, 92, t(sabe ? "otra" : "buscar"), mio, NidoBlockEntity.BUSCAR, 0xFFFF5A48);
        }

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
            float paso = (cw - 24) / (NidoBlockEntity.NIVELES - 1f), hx = cx + 12 + (i - 1) * paso, hy = y + 34;
            if (i < NidoBlockEntity.NIVELES)
                Trazo.linea(g, hx, hy, hx + paso, hy, 2, n.nivel > i ? luz : 0xFF333E48);
            Trazo.hexagono(g, hx, hy, 10.5f, n.nivel >= i ? luz : 0xFF333E48);
            Trazo.hexagono(g, hx, hy, 9, n.nivel >= i ? 0xFF1C3038 : 0xFF141A22);
            if (n.nivel == i)
                Trazo.marcoHexagono(g, hx, hy, 11.2f + 0.8f * Mth.sin(ticks * 0.15f), 1, 0xFFFFFFFF);
            g.drawCenteredString(font, "" + i, (int) hx, (int) hy - 4, n.nivel >= i ? 0xFFFFFFFF : 0xFF5A646E);
        }
        int yy = y + 52;
        boolean arriba = n.nivel >= NidoBlockEntity.NIVELES;
        g.drawString(font, t(arriba ? "completo" : "siguiente"), cx, yy, arriba ? 0xFFFFE08A : 0xFFFFFFFF, false);
        yy += 11;
        for (FormattedCharSequence s : font.split(Component.translatable("nido.voltaje_enjambre.gana" + (arriba ? NidoBlockEntity.NIVELES : n.nivel)), cw)) {
            g.drawString(font, s, cx, yy, 0xFFB8C4CE, false);
            yy += 9;
        }
        if (arriba)
            return;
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

    // ------------------------------------------------------------------ los edificios

    private int radio = 20;

    private void edificios(GuiGraphics g, NidoBlockEntity n, Cuerpo c, int x, int y, boolean mio, int luz) {
        int px = x + 6;
        for (int i = 0; i < Edificio.TODOS.length; i++) {
            Edificio e = Edificio.TODOS[i];
            int cx = px + i % 4 * 31, cy = y + 23 + i / 4 * 34;
            boolean puesto = i == elegido, s = sobre(cx, cy, 30, 33), sabe = n.nivel >= e.nivel;
            g.fill(cx, cy, cx + 30, cy + 33, puesto ? luz : s ? ACERO : SOMBRA);
            g.fillGradient(cx + 1, cy + 1, cx + 29, cy + 32, puesto ? 0xFF2A3A48 : 0xFF18222C, OSCURO);
            if (e.obra())
                maqueta(g, cx + 1, cy + 1, 28, 24, 9, 5, 0.5f, ms -> EdificioRenderer.cuerpo(e, g.bufferSource().getBuffer(Celulas.tipo()), ms, LightTexture.FULL_BRIGHT, EdificioRenderer.obra(30, 1, n.color)));
            else
                Trazo.objeto(g, e.pila().copyWithCount(1), cx + 3, cy + 1, 24);
            String k = t("nivel_corto", e.nivel);
            Trazo.texto(g, font, k, cx + 15 - font.width(k) * 0.3f, cy + 26, 0.6f, sabe ? 0xFFB8C4CE : ROJO, false);
            int hay = hay(i);
            String cuantos = n.hecha(e) ? "✓" : "x" + hay;
            if (hay > 0 || n.hecha(e))
                Trazo.texto(g, font, cuantos, cx + 28 - font.width(cuantos) * 0.7f, cy + 2, 0.7f, VERDE, true);
            if (s && clic) {
                pulsar();
                elegido = i;
            }
        }
        if (base != null) {
            int by = y + alto() - 34;
            g.drawString(font, t("baldosas", base.que().getInt("Baldosas")), px, by, GRIS, false);
            g.drawString(font, t("lejos", base.que().getInt("Lejos")), px, by + 10, GRIS, false);
            g.drawString(font, t("levantados", base.que().getIntArray("Edificios").length), px, by + 20, GRIS, false);
        }
        Edificio e = Edificio.TODOS[elegido];
        int mx0 = x + 130, mw = 106;
        vitrina(g, mx0, y + 24, mw, 166, ticks, n.color);
        float pt = minecraft.getTimer().getGameTimeDeltaPartialTick(false), t = ticks + pt;
        // crece una y otra vez, para que se vea cómo sale
        float k = Mth.clamp((t % 300) / (Edificio.TODOS[elegido].obra() ? 140f : 70f), 0, 1);
        maqueta(g, mx0, y + 24, mw, 166, 92 / EdificioObjeto.alto(e), 42, t * 0.012f, ms -> {
            Obras.Obra o = EdificioRenderer.obra(t, k, n.color);
            EdificioObjeto.tinte(e, o);
            o.trabaja = Mth.clamp((t % 300 - 90) / 30f, 0, 1);
            o.paso = (int) (t / 300) % 6;
            // cada uno enseña lo que sabe hacer
            o.avance = e == Edificio.PUERTA ? Mth.clamp(1.5f - Math.abs(t % 300 - 190) / 40f, 0, 1) : 0;
            o.golpe = e == Edificio.ESTOMAGO ? Math.max(0, Mth.sin(t * 0.12f)) * o.trabaja : t % 300 > 130 ? (t % 300 - 130) % 60 / 30f : 0;
            o.golpe = o.golpe > 1 ? 0 : o.golpe;
            o.gira = 0.8f;
            o.ax = 1.3f;
            o.ay = 0.4f;
            o.az = 1.3f;
            EdificioRenderer.cuerpo(e, g.bufferSource().getBuffer(Celulas.tipo()), ms, LightTexture.FULL_BRIGHT, o);
            EdificioRenderer.luces(ms, g.bufferSource(), o);
        });
        int cx = x + 244, cw = 122, yy = y + 24;
        g.drawString(font, e.texto(), cx, yy, 0xFFFFFFFF, false);
        yy = parrafo(g, e.cuenta(), cx, yy + 12, cw, 0xFFB8C4CE);
        yy = Math.max(yy + 4, y + 96);
        Trazo.hexagono(g, cx + 5, yy + 5, 4.5f, luz);
        coste(g, cx, yy, cw, t("masa_nido"), Mth.floor(n.masa), e.masa);
        for (Coste q : e.cuesta) {
            yy += 13;
            Trazo.objeto(g, Trazo.de(q.materia()), cx, yy, 11);
            coste(g, cx, yy, cw, q.materia().texto().getString(), c.tiene(q.materia()), q.cuanto());
        }
        boolean gratis = minecraft.player.hasInfiniteMaterials(), nucleo = !e.nucleo() || NidoBlockEntity.lleva(minecraft.player);
        if (e.nucleo()) {
            yy += 13;
            Trazo.objeto(g, com.voltaje.enjambre.EnjambreItems.NUCLEO_REINA.asStack(), cx, yy, 11);
            coste(g, cx, yy, cw, com.voltaje.enjambre.EnjambreItems.NUCLEO_REINA.get().getDescription().getString(), nucleo ? 1 : 0, 1);
        }
        boolean puede = mio && (n.alcanza(c, e) && nucleo || gratis), ocupado = e.obra() && n.plano != 0, hecha = n.hecha(e);
        if (e.obra())
            puede = mio && !ocupado && n.nivel >= e.nivel && (hecha || puede);
        if (e == Edificio.MURALLA && !hecha && !ocupado) {
            // a qué distancia se levanta
            int tope = Math.min(com.voltaje.enjambre.nido.Plano.MAX, n.colonia.lejos());
            radio = Mth.clamp(radio, com.voltaje.enjambre.nido.Plano.MIN, tope);
            String r = t("radio_muralla", radio);
            g.drawCenteredString(font, r, mx0 + mw / 2, y + 176, 0xFFE0E8EE);
            if (boton(g, mx0 + 4, y + 172, 16, "−", radio > com.voltaje.enjambre.nido.Plano.MIN, luz))
                radio -= 2;
            if (boton(g, mx0 + mw - 20, y + 172, 16, "+", radio < tope, luz))
                radio += 2;
        }
        if (ocupado) {
            // por dónde va la obra
            float va = n.piezas == 0 ? 0 : Mth.clamp((float) n.hecho / n.piezas, 0, 1);
            String que = t(n.obraSinMasa ? "obra_seca" : n.retira ? "obra_recoge" : "obra_va", Mth.floor((n.retira ? 1 - va : va) * 100));
            g.fill(mx0 + 1, y + 170, mx0 + mw - 1, y + 189, 0xD00A1016);
            g.drawCenteredString(font, que, mx0 + mw / 2, y + 173, n.obraSinMasa ? ROJO : 0xFFE0E8EE);
            g.fill(mx0 + 6, y + 184, mx0 + mw - 6, y + 187, 0xFF26303A);
            g.fill(mx0 + 6, y + 184, mx0 + 6 + (int) ((mw - 12) * va), y + 187, luz);
        }
        String texto = ocupado ? t("obra_ocupado") : hecha ? t("recoger") : n.nivel < e.nivel && !puede ? t("pide_nivel", e.nivel) : t("levantar");
        if (boton(g, cx, y + 173, cw, texto, puede, hecha ? NARANJA : luz) && puede)
            pedir(NidoBlockEntity.COMPRAR, elegido + (e == Edificio.MURALLA ? radio * 100 : 0), ItemStack.EMPTY, true);
        if (!puede)
            g.fill(cx, y + 173, cx + cw, y + 189, 0x90141A22);
    }

    /** Cuántos hay ya levantados de esos. */
    private int hay(int cual) {
        int n = 0;
        if (base != null && Edificio.TODOS[cual] == Edificio.MURO)
            return base.que().getInt("Muros");
        if (base != null)
            for (int i : base.que().getIntArray("Edificios"))
                if (i == cual)
                    n++;
        return n;
    }

    // ------------------------------------------------------------------ la despensa

    private void despensa(GuiGraphics g, NidoBlockEntity n, int x, int y, boolean mio, int luz) {
        int gx = x + 6, gw = COLS * 18, px = x + 236, w = 130;
        buscador(g, gx, y + 21, gw + 6, busca, t("busca_cosa"), ticks);
        java.util.List<Integer> salen = new java.util.ArrayList<>();
        int total = 0;
        if (base != null)
            for (int i = 0; i < base.cosas().size(); i++) {
                total += base.cuantas().get(i);
                if (casa(base.cosas().get(i), llano(busca)))
                    salen.add(i);
            }
        salen.sort((a, b) -> base.cuantas().get(b) - base.cuantas().get(a));
        fila = Math.min(fila, Math.max(0, Math.ceilDiv(salen.size(), COLS) - FILAS));
        ItemStack encima = ItemStack.EMPTY;
        int cuantos = 0;
        for (int i = 0; i < COLS * FILAS; i++) {
            int k = i + fila * COLS, cx = gx + i % COLS * 18, cy = y + 38 + i / COLS * 18;
            ItemStack s = k < salen.size() ? base.cosas().get(salen.get(k)) : ItemStack.EMPTY;
            celda(g, cx, cy, s, s.isEmpty() ? 0 : base.cuantas().get(salen.get(k)), false, luz);
            if (s.isEmpty() || !sobre(cx, cy, 18, 18))
                continue;
            encima = s;
            cuantos = base.cuantas().get(salen.get(k));
            if (mio && (clic || otro))
                pedir(NidoBlockEntity.TOMAR, otro ? 1 : s.getMaxStackSize(), s, true);
        }
        int filas = Math.max(FILAS, Math.ceilDiv(salen.size(), COLS)), bh = FILAS * 18, h = Math.max(8, bh * FILAS / filas);
        g.fill(gx + gw + 2, y + 38, gx + gw + 6, y + 38 + bh, OSCURO);
        int by = y + 38 + (filas == FILAS ? 0 : (bh - h) * fila / (filas - FILAS));
        g.fill(gx + gw + 3, by, gx + gw + 5, by + h, ACERO);
        // lo que lleva encima
        var inv = minecraft.player.getInventory().items;
        int ix = gx + 27, iy = y + 132;
        for (int i = 0; i < 36; i++) {
            int cx = ix + i % 9 * 18, cy = i < 9 ? iy + 45 : iy + (i / 9 - 1) * 15;
            ItemStack s = inv.get(i);
            boolean e = sobre(cx, cy, 17, 14);
            g.fill(cx, cy, cx + 17, cy + 14, e ? ACERO : i < 9 ? 0xFF3A4652 : 0xFF2A343E);
            g.fill(cx + 1, cy + 1, cx + 16, cy + 13, OSCURO);
            if (s.isEmpty())
                continue;
            Trazo.objeto(g, s, cx + 2, cy + 1, 12);
            if (s.getCount() > 1) {
                g.pose().pushPose();
                g.pose().translate(0, 0, 200);
                Trazo.texto(g, font, "" + s.getCount(), cx + 16 - font.width("" + s.getCount()) * 0.55f, cy + 8, 0.55f, 0xFFFFFFFF, true);
                g.pose().popPose();
            }
            if (e) {
                encima = s;
                cuantos = 0;
                if (mio && clic)
                    pedir(NidoBlockEntity.GUARDAR, i, ItemStack.EMPTY, true);
            }
        }
        // cuánto cabe y lo que hace sola
        int cabe = base == null ? 1 : base.que().getInt("Cabe");
        barra(g, px, y + 22, w, t("guardado"), Trazo.corto(total) + " / " + Trazo.corto(cabe), (float) total / cabe, luz);
        if (boton(g, px, y + 44, w, t("guardar_todo"), mio, luz) && mio)
            pedir(NidoBlockEntity.GUARDAR, -1, ItemStack.EMPTY, true);
        String[] a = { "ajuste_refina", "ajuste_guarda", "ajuste_abierto", "ajuste_crece", "ajuste_puas" };
        for (int i = 0; i < a.length; i++)
            if (interruptor(g, px, y + 68 + i * 14, w, t(a[i]), n.ajuste(1 << i), luz) && mio)
                pedir(NidoBlockEntity.AJUSTE, 1 << i, ItemStack.EMPTY, true);
        parrafo(g, Component.translatable("nido.voltaje_enjambre.nota_despensa"), px, y + 144, w, 0xFF7C8A96);
        if (!encima.isEmpty()) {
            java.util.List<Component> l = new java.util.ArrayList<>();
            l.add(encima.getHoverName());
            if (cuantos > 0)
                l.add(Component.literal(num(cuantos)).withStyle(net.minecraft.ChatFormatting.GRAY));
            g.renderComponentTooltip(font, l, mx, my);
        }
    }

    // ------------------------------------------------------------------ el mapa de la base

    private void mapa(GuiGraphics g, NidoBlockEntity n, int x, int y, boolean mio, int luz) {
        int lado = 168, gx = x + 6, gy = y + 22, lejos = n.colonia.lejos();
        float pt = minecraft.getTimer().getGameTimeDeltaPartialTick(false);
        if (zoom == 0)
            zoom = Math.min(lejos + 3, 26);
        zoom = Math.min(zoom, lejos + 3);
        g.fill(gx, gy, gx + lado, gy + lado, SOMBRA);
        g.fill(gx + 1, gy + 1, gx + lado - 1, gy + lado - 1, OSCURO);
        float k = (lado - 2) / (2 * zoom + 1), cx = gx + lado / 2f, cy = gy + lado / 2f;
        g.enableScissor(gx + 1, gy + 1, gx + lado - 1, gy + lado - 1);
        if (mapa != null) {
            g.pose().pushPose();
            g.pose().translate(cx, cy, 0);
            g.pose().scale(k, k, 1);
            g.pose().translate(-Mapa.R - 0.5f, -Mapa.R - 0.5f, 0);
            g.blit(mapa.dibujo(), 0, 0, 0, 0, Mapa.LADO, Mapa.LADO, Mapa.LADO, Mapa.LADO);
            g.pose().popPose();
        }
        long[] sitios = base == null ? new long[0] : base.que().getLongArray("Sitios");
        int[] cuales = base == null ? new int[0] : base.que().getIntArray("Edificios");
        // las venas y las filas de hormigas
        for (long s : sitios)
            if (minecraft.level.getBlockEntity(BlockPos.of(s)) instanceof EdificioBlockEntity e) {
                camino(g, e.camino, cx, cy, k, 0xB0000000 | n.color, 0);
                if (e instanceof HormigueroBlockEntity h)
                    for (HormigueroBlockEntity.Ruta r : h.rutas)
                        camino(g, r.camino, cx, cy, k, r.activa && r.estado == HormigueroBlockEntity.ANDA ? 0xFFFFE08A : 0xFF8A7A5A, 1);
            }
        // los bichos, los nuestros y los que no
        for (var v : minecraft.level.entitiesForRendering()) {
            float ex = cx + (float) (Mth.lerp(pt, v.xo, v.getX()) - donde.getX() - 0.5) * k, ey = cy + (float) (Mth.lerp(pt, v.zo, v.getZ()) - donde.getZ() - 0.5) * k;
            if (ex < gx || ex > gx + lado || ey < gy || ey > gy + lado || !v.isAlive())
                continue;
            if (v instanceof com.voltaje.enjambre.ser.CriaEntity && !(v instanceof net.minecraft.world.entity.monster.Enemy))
                Trazo.hexagono(g, ex, ey, 1.8f, luz);
            else if (v instanceof net.minecraft.world.entity.monster.Enemy)
                Trazo.hexagono(g, ex, ey, 2.2f + 0.4f * Mth.sin(ticks * 0.4f), ROJO);
            else if (v instanceof net.minecraft.world.entity.player.Player) {
                float a = -v.getYRot() * Mth.DEG_TO_RAD, sx = Mth.sin(a), sz = Mth.cos(a);
                Trazo.linea(g, ex - sx * 2, ey - sz * 2, ex + sx * 5, ey + sz * 5, 2, 0xFFFFFFFF);
                Trazo.hexagono(g, ex, ey, 2.6f, 0xFFFFFFFF);
            }
        }
        // los brotes de la otra colmena: los que quedan fuera, en el borde
        for (BlockPos q : n.guerra.brotes) {
            float bx = (q.getX() - donde.getX()) * k, by = (q.getZ() - donde.getZ()) * k, tope = lado / 2f - 7, fuera = Math.max(Math.abs(bx), Math.abs(by)) / tope;
            if (fuera > 1) {
                bx /= fuera;
                by /= fuera;
            }
            float l = 1 + 0.15f * Mth.sin(ticks * 0.2f);
            Trazo.hexagono(g, cx + bx, cy + by, 5.5f * l, ROJO);
            Trazo.hexagono(g, cx + bx, cy + by, 4f * l, OSCURO);
            Trazo.hexagono(g, cx + bx, cy + by, 2.2f * l, ROJO);
            if (sobre((int) (cx + bx) - 6, (int) (cy + by) - 6, 13, 13))
                setTooltipForNextRenderPass(font.split(Component.translatable("nido.voltaje_enjambre.brote", q.getX(), q.getZ()), 190));
        }
        Trazo.hexagono(g, cx, cy, 6, luz);
        Trazo.hexagono(g, cx, cy, 4.2f, OSCURO);
        Trazo.hexagono(g, cx, cy, 2.4f, luz);
        for (int i = 0; i < Math.min(sitios.length, cuales.length); i++) {
            BlockPos q = BlockPos.of(sitios[i]);
            float ix = cx + (q.getX() - donde.getX()) * k, iy = cy + (q.getZ() - donde.getZ()) * k;
            if (ix < gx - 8 || ix > gx + lado + 8 || iy < gy - 8 || iy > gy + lado + 8)
                continue;
            boolean este = sitios[i] == mirado, s = sobre((int) ix - 7, (int) iy - 7, 15, 15) && sobre(gx, gy, lado, lado);
            Trazo.hexagono(g, ix, iy, este ? 10 : 8.5f, tono(sitios[i]));
            Trazo.hexagono(g, ix, iy, este ? 8.5f : 7.2f, s ? 0xFF2F4250 : 0xFF141C26);
            Trazo.objeto(g, Edificio.TODOS[cuales[i]].pila().copyWithCount(1), ix - 6, iy - 6, 12);
            if (s && clic) {
                pulsar();
                mirado = sitios[i];
            }
        }
        g.disableScissor();

        // la lista
        int px = x + 180, w = 186, filas = 7;
        g.drawString(font, t("mapa_hay", sitios.length, base == null ? 0 : base.que().getInt("Muros")), px, y + 23, GRIS, false);
        lista = Mth.clamp(lista, 0, Math.max(0, sitios.length - filas));
        int cual = -1;
        for (int i = 0; i < sitios.length; i++)
            if (sitios[i] == mirado)
                cual = i;
        for (int i = lista; i < Math.min(sitios.length, lista + filas); i++) {
            int fy = y + 34 + (i - lista) * 14;
            boolean s = sobre(px, fy, w, 13), este = i == cual;
            g.fill(px, fy, px + w, fy + 13, este ? 0xFF2A3A48 : s ? 0xFF222E3A : 0xFF10161E);
            g.fill(px, fy, px + 2, fy + 13, tono(sitios[i]));
            Edificio e = Edificio.TODOS[cuales[i]];
            Trazo.objeto(g, e.pila().copyWithCount(1), px + 4, fy + 1, 11);
            String que = minecraft.level.getBlockEntity(BlockPos.of(sitios[i])) instanceof EdificioBlockEntity b ? (b.pega() != null ? b.pega() : b.informe()).getString() : t("mapa_lejos"), nombre = e.texto().getString();
            g.drawString(font, nombre, px + 18, fy + 3, este || s ? 0xFFFFFFFF : 0xFFD0DAE2, false);
            int libre = w - 26 - font.width(nombre);
            if (font.width(que) * 0.75f > libre)
                que = font.plainSubstrByWidth(que, (int) (libre / 0.75f) - font.width("…")).strip() + "…";
            Trazo.texto(g, font, que, px + w - 3 - Math.min(libre, font.width(que) * 0.75f), fy + 4, 0.75f, tono(sitios[i]), false);
            if (s && clic) {
                pulsar();
                mirado = sitios[i];
            }
        }
        g.fill(px, y + 134, px + w, y + 135, 0xFF2A343E);
        if (cual < 0) {
            parrafo(g, Component.translatable("nido.voltaje_enjambre.mapa_nota"), px, y + 140, w, 0xFF7C8A96);
            return;
        }
        // el elegido: qué hace y qué se le puede mandar
        Edificio e = Edificio.TODOS[cuales[cual]];
        BlockPos q = BlockPos.of(mirado);
        Trazo.objeto(g, e.pila().copyWithCount(1), px, y + 138, 30);
        g.drawString(font, e.texto(), px + 36, y + 140, 0xFFFFFFFF, false);
        String sitio = q.getX() + ", " + q.getY() + ", " + q.getZ();
        Trazo.texto(g, font, sitio, px + w - font.width(sitio) * 0.75f, y + 141, 0.75f, 0xFF7C8A96, false);
        if (!(minecraft.level.getBlockEntity(q) instanceof EdificioBlockEntity b)) {
            parrafo(g, Component.translatable("nido.voltaje_enjambre.mapa_lejos"), px + 36, y + 152, w - 36, GRIS);
            return;
        }
        parrafo(g, b.pega() != null ? b.pega() : b.informe(), px + 36, y + 152, w - 36, tono(mirado));
        if (boton(g, px, y + 174, 91, t("mapa_abrir"), mio, luz) && mio) {
            pulsar();
            PantallasEnjambre.nido(q);
            return;
        }
        if (boton(g, px + 95, y + 174, 91, Component.translatable("edificio.voltaje_enjambre." + (b.parado ? "seguir" : "parar")).getString(), b.parado, NARANJA) && mio) {
            pulsar();
            PacketDistributor.sendToServer(new Red.PideBase(q, EdificioBlockEntity.PARAR, 0, ItemStack.EMPTY));
        }
    }

    /** El color de cómo le va a un edificio: verde si trabaja, gris si espera, naranja si está parado o creciendo y rojo si le pasa algo. */
    private int tono(long s) {
        if (!(minecraft.level.getBlockEntity(BlockPos.of(s)) instanceof EdificioBlockEntity e))
            return 0xFF5A6672;
        return e.parado || !e.listo() ? NARANJA : e.pega() != null ? ROJO : e.trabaja ? VERDE : GRIS;
    }

    /** Un camino en el mapa. Las filas de hormigas van a puntos, y los puntos andan. */
    private void camino(GuiGraphics g, long[] por, float cx, float cy, float k, int color, int puntos) {
        float ax = 0, ay = 0;
        for (int i = 0; i < por.length; i++) {
            BlockPos q = BlockPos.of(por[i]);
            float px = cx + (q.getX() - donde.getX()) * k, py = cy + (q.getZ() - donde.getZ()) * k;
            if (puntos == 1) {
                if ((i * 3 - ticks) % 9 == 0 || (i * 3 - ticks) % 9 == -3)
                    Trazo.hexagono(g, px, py, 1.6f, color);
            } else if (i > 0)
                Trazo.linea(g, ax, ay, px, py, 1.4f, color);
            ax = px;
            ay = py;
        }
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
        // con el botón de echar a andar debajo, todo un poco más arriba
        int pie = h < 150 && n.nivel >= com.voltaje.enjambre.nido.AndanteEntity.NIVEL ? 19 : 0;
        float talla = (pie > 0 ? 0.84f : 1) * (n.nivel == 1 ? 27 : n.nivel == 2 ? 19 : n.nivel == 3 ? 18 : n.nivel == 4 ? 13.5f : 11) * (h < 150 ? 0.86f : 1), pt = minecraft.getTimer().getGameTimeDeltaPartialTick(false);
        g.enableScissor(x + 1, y + 1, x + w - 1, y + h - 1);
        g.pose().pushPose();
        g.pose().translate(x + w / 2f, y + h - pie - (n.nivel >= 3 ? 30 : 50), 120);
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
            g.drawCenteredString(font, l.get(i), x + w / 2, y + h - pie - 3 - (l.size() - i) * 9, 0xFF8FA0AE);
    }
}
