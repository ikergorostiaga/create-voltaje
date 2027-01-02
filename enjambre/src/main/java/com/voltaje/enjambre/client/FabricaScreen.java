package com.voltaje.enjambre.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.voltaje.enjambre.base.FabricaBlockEntity;
import com.voltaje.enjambre.base.FabricaBlockEntity.Encargo;
import com.voltaje.enjambre.base.FabricaBlockEntity.Vista;
import com.voltaje.enjambre.base.Recetario;
import com.voltaje.enjambre.red.Red;
import com.voltaje.enjambre.ser.Cuerpo;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

/** La pantalla de la fábrica viva: se busca algo, se pide, y se ve por qué paso va o qué le falta. */
public class FabricaScreen extends PantallaEnjambre {

    private static final int COLS = 9, FILAS = 8;
    private static final int[] CUANTOS = { 1, 8, 16, 64, 256 };
    private static String busca = "";
    private static Item elegido;
    private static int cuantos = 0;

    private final BlockPos donde;
    private final List<Item> todo, salen = new ArrayList<>();
    private int ticks = 0, fila = 0, mirando = -1;

    public FabricaScreen(BlockPos donde) {
        super(net.minecraft.client.Minecraft.getInstance().level.getBlockState(donde).getBlock().getName());
        this.donde = donde;
        todo = Recetario.de(net.minecraft.client.Minecraft.getInstance().level).todo();
        filtrar();
    }

    private void filtrar() {
        salen.clear();
        fila = 0;
        String q = busca.toLowerCase(Locale.ROOT).trim();
        for (Item i : todo)
            if (q.isEmpty() || (q.startsWith("@") ? BuiltInRegistries.ITEM.getKey(i).getNamespace().contains(q.substring(1)) : new ItemStack(i).getHoverName().getString().toLowerCase(Locale.ROOT).contains(q)))
                salen.add(i);
    }

    private FabricaBlockEntity fabrica() {
        return minecraft.level != null && minecraft.level.getBlockEntity(donde) instanceof FabricaBlockEntity e ? e : null;
    }

    private static String t(String que, Object... a) {
        return Component.translatable("fabrica.voltaje_enjambre." + que, a).getString();
    }

    @Override
    protected int ancho() {
        return 384;
    }

    @Override
    protected int alto() {
        return 190;
    }

    @Override
    protected String estado() {
        FabricaBlockEntity e = fabrica();
        if (e == null)
            return "";
        Component p = e.pega();
        return (p != null ? p : Component.translatable("edificio.voltaje_enjambre." + (e.trabaja ? "trabajando" : "quieto"))).getString();
    }

    @Override
    protected int colorEstado() {
        FabricaBlockEntity e = fabrica();
        return e == null ? GRIS : e.pega() != null ? e.listo() ? ROJO : NARANJA : e.trabaja ? VERDE : GRIS;
    }

    @Override
    public void tick() {
        ticks++;
        if (fabrica() == null || Cuerpo.alien(minecraft.player) == null || minecraft.player.distanceToSqr(donde.getCenter()) > 10 * 10)
            onClose();
    }

    private void pedir(int que, int dato, Item i) {
        pulsar();
        PacketDistributor.sendToServer(new Red.PideBase(donde, que, dato, i == null ? ItemStack.EMPTY : new ItemStack(i)));
    }

    @Override
    public boolean charTyped(char c, int mods) {
        if (c >= ' ' && busca.length() < 24) {
            busca += c;
            filtrar();
        }
        return true;
    }

    @Override
    public boolean keyPressed(int tecla, int scan, int mods) {
        if (tecla == 256) {
            onClose();
            return true;
        }
        if (tecla == 259 && !busca.isEmpty()) {
            busca = hasControlDown() ? "" : busca.substring(0, busca.length() - 1);
            filtrar();
        }
        return true;
    }

    @Override
    public boolean mouseScrolled(double x, double y, double dx, double dy) {
        fila = Mth.clamp(fila - (int) Math.signum(dy), 0, Math.max(0, Math.ceilDiv(salen.size(), COLS) - FILAS));
        return true;
    }

    @Override
    protected void dibujar(GuiGraphics g, int x, int y) {
        FabricaBlockEntity e = fabrica();
        if (e == null)
            return;
        int luz = 0xFF000000 | e.color;
        List<Component> cartel = new ArrayList<>();
        ItemStack encima = ItemStack.EMPTY;

        // lo que sabe hacer
        int gx = x + 6, gw = COLS * 18;
        buscador(g, gx, y + 21, gw + 6, busca, t("buscar"), ticks);
        if (otro && sobre(gx, y + 21, gw + 6, 14)) {
            busca = "";
            filtrar();
        }
        for (int i = 0; i < COLS * FILAS; i++) {
            int k = i + fila * COLS, cx = gx + i % COLS * 18, cy = y + 39 + i / COLS * 18;
            ItemStack s = k < salen.size() ? new ItemStack(salen.get(k)) : ItemStack.EMPTY;
            celda(g, cx, cy, s, 1, !s.isEmpty() && s.is(elegido == null ? net.minecraft.world.item.Items.AIR : elegido), luz);
            if (!s.isEmpty() && sobre(cx, cy, 18, 18)) {
                encima = s;
                if (clic) {
                    pulsar();
                    elegido = s.getItem();
                }
            }
        }
        int filas = Math.max(FILAS, Math.ceilDiv(salen.size(), COLS)), bh = FILAS * 18, h = Math.max(10, bh * FILAS / filas);
        g.fill(gx + gw + 2, y + 39, gx + gw + 6, y + 39 + bh, OSCURO);
        int by = y + 39 + (filas == FILAS ? 0 : (bh - h) * fila / (filas - FILAS));
        g.fill(gx + gw + 3, by, gx + gw + 5, by + h, ACERO);

        // lo elegido
        int px = x + 184, w = 194;
        g.fill(px - 4, y + 20, px - 3, y + alto() - 4, 0xFF2A343E);
        if (elegido != null) {
            ItemStack s = new ItemStack(elegido);
            Trazo.objeto(g, s, px, y + 21, 22);
            String n = font.plainSubstrByWidth(s.getHoverName().getString(), w - 28);
            g.drawString(font, n, px + 27, y + 22, 0xFFFFFFFF, false);
            g.drawString(font, t("cuantos"), px + 27, y + 33, GRIS, false);
        } else
            parrafo(g, Component.translatable("fabrica.voltaje_enjambre.elige"), px, y + 22, w, GRIS);
        for (int i = 0; i < CUANTOS.length; i++)
            if (boton(g, px + i * 39, y + 46, 38, "" + CUANTOS[i], cuantos == i, luz)) {
                pulsar();
                cuantos = i;
            }
        boolean puede = elegido != null;
        if (boton(g, px, y + 65, 96, t("hacer", CUANTOS[cuantos]), puede, VERDE) && puede)
            pedir(FabricaBlockEntity.HACER, CUANTOS[cuantos], elegido);
        if (boton(g, px + 98, y + 65, 96, t("mantener", CUANTOS[cuantos]), puede, luz) && puede)
            pedir(FabricaBlockEntity.MANTENER, CUANTOS[cuantos], elegido);
        if (sobre(px + 98, y + 65, 96, 16))
            cartel.add(Component.translatable("fabrica.voltaje_enjambre.mantener_que"));

        // los encargos
        int ly = y + 86;
        g.drawString(font, t("encargos", e.encargos.size(), FabricaBlockEntity.MAXIMO), px, ly, GRIS, false);
        ly += 10;
        if (mirando >= e.encargos.size())
            mirando = -1;
        int ver = mirando;
        for (int i = 0; i < e.encargos.size(); i++) {
            Encargo q = e.encargos.get(i);
            if (ver < 0 && (q.estado == FabricaBlockEntity.HACIENDO || e.encargos.size() == 1))
                ver = i;
            int cy = ly + i / 2 * 15, cx = px + i % 2 * 98;
            boolean s = sobre(cx, cy, 96, 14);
            int color = q.estado == FabricaBlockEntity.HACIENDO ? VERDE : q.estado == FabricaBlockEntity.FALTA ? ROJO : q.estado == FabricaBlockEntity.CUMPLIDO ? luz : GRIS;
            g.fill(cx, cy, cx + 96, cy + 14, s || mirando == i ? 0xFF2F3D4A : 0xFF1C2530);
            g.fill(cx, cy, cx + 2, cy + 14, color);
            ItemStack o = new ItemStack(q.que);
            Trazo.objeto(g, o, cx + 4, cy + 1, 12);
            String n = (q.mantiene ? "= " : q.hechos + "/") + q.cuantos;
            g.drawString(font, n, cx + 19, cy + 3, color, false);
            boolean fuera = sobre(cx + 84, cy, 12, 14);
            g.drawString(font, "x", cx + 87, cy + 2, fuera ? ROJO : 0xFF6A7682, false);
            if (s && !fuera)
                cartel.add(o.getHoverName());
            if (clic && fuera)
                pedir(FabricaBlockEntity.QUITAR, i, null);
            else if (clic && s) {
                pulsar();
                mirando = mirando == i ? -1 : i;
                elegido = q.que;
            }
        }

        // los pasos, o lo que falta
        int py = y + 144;
        g.fill(px, py - 3, px + w, py - 2, 0xFF2A343E);
        Encargo q = ver >= 0 ? e.encargos.get(ver) : null;
        if (q == null)
            parrafo(g, Component.translatable("fabrica.voltaje_enjambre." + (e.encargos.isEmpty() ? "nada_largo" : "toca")), px, py, w, 0xFF7C8A96);
        else if (q.estado == FabricaBlockEntity.FALTA) {
            g.drawString(font, t("falta"), px, py, ROJO, false);
            for (int i = 0; i < Math.min(20, q.falta.size()); i++) {
                int cx = px + i % 10 * 19, cy = py + 10 + i / 10 * 16;
                ItemStack s = q.falta.get(i);
                celda(g, cx, cy, s, s.getCount(), true, 0xFF7A2A26);
                if (sobre(cx, cy, 18, 18))
                    encima = s;
            }
        } else if (q.estado == FabricaBlockEntity.HACIENDO && !e.pasos.isEmpty()) {
            Vista v = e.pasos.get(Math.min(e.paso, e.pasos.size() - 1));
            g.drawString(font, t("paso", Math.min(e.paso + 1, e.pasos.size()), e.pasos.size()) + ": " + v.modo().texto().getString(), px, py, 0xFFD8E2EA, false);
            int desde = Mth.clamp(e.paso - 4, 0, Math.max(0, e.pasos.size() - 10));
            for (int i = desde; i < Math.min(desde + 10, e.pasos.size()); i++) {
                Vista p = e.pasos.get(i);
                int cx = px + (i - desde) * 19, cy = py + 11;
                celda(g, cx, cy, p.sale(), p.sale().getCount() * p.veces(), i == e.paso, VERDE);
                if (i < e.paso)
                    g.fill(cx + 1, cy + 1, cx + 17, cy + 17, 0x9014301C);
                if (sobre(cx, cy, 18, 18)) {
                    encima = p.sale();
                    cartel.add(p.modo().texto());
                }
            }
            float a = Mth.clamp((float) e.avance / e.tarda, 0, 1);
            g.fill(px, py + 32, px + 190, py + 35, OSCURO);
            g.fill(px, py + 32, px + Math.round(190 * a), py + 35, VERDE);
        } else
            g.drawString(font, t(q.estado == FabricaBlockEntity.CUMPLIDO ? "cumplido" : "toca"), px, py, GRIS, false);
        if (!encima.isEmpty())
            cartel.add(0, encima.getHoverName());
        if (!cartel.isEmpty())
            g.renderComponentTooltip(font, cartel, mx, my);
    }
}
