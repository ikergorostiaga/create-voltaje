package com.voltaje.heroe.client;

import java.util.List;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.heroe.HeroeItems;
import com.voltaje.heroe.base.PlataformaBlockEntity;
import com.voltaje.heroe.red.Red;
import com.voltaje.heroe.traje.Modelo;
import com.voltaje.heroe.traje.Modulo;
import com.voltaje.heroe.traje.TrajeItem;
import com.voltaje.item.ObjetoConEnergia;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

/** La pantalla de la plataforma: el traje en 3D, los cuatro huecos, los colores, los módulos y el botón de ponérselo. */
public class PlataformaScreen extends PantallaHeroe {

    private static final int[] PALETA = { 0xB81E24, 0xE0702A, 0xE8B030, 0x5AA83A, 0x1E7A6A, 0x2A62C8, 0x5A3AB0, 0xC84A98, 0xE8ECF0, 0x8A949C, 0x3A424A, 0x15181C };
    private static final int[] LUCES = { 0x9AE8FF, 0x4A9AFF, 0x6AFFD8, 0x7CFF4A, 0xFFE27A, 0xFFB04A, 0xFF5A2A, 0xFF4A7A, 0xE05AFF, 0xA88AFF, 0xFFFFFF, 0xFF2020 };
    private static final String[] PARTES = { "Principal", "Secundario", "Luz" };

    private final BlockPos pos;
    private float giro = 25;
    private boolean gira = true;

    PlataformaScreen(BlockPos pos) {
        super(Component.literal("Plataforma de montaje"));
        this.pos = pos;
    }

    private PlataformaBlockEntity maquina() {
        return minecraft.level != null && minecraft.level.getBlockEntity(pos) instanceof PlataformaBlockEntity p ? p : null;
    }

    @Override
    public void tick() {
        if (maquina() == null || minecraft.player.distanceToSqr(pos.getCenter()) > 80)
            onClose();
    }

    @Override
    protected int ancho() {
        return 286;
    }

    @Override
    protected int alto() {
        return 206;
    }

    @Override
    protected String estado() {
        PlataformaBlockEntity p = maquina();
        return p == null ? "" : p.suelda ? "Arreglando" : p.enMarcha() ? "Cargando" : p.fe() <= 0 ? "Sin energía" : "Lista";
    }

    @Override
    protected int colorEstado() {
        PlataformaBlockEntity p = maquina();
        return p != null && p.fe() > 0 ? VERDE : NARANJA;
    }

    private void mandar(int campo, int valor) {
        pulsar();
        PacketDistributor.sendToServer(new Red.Ajuste(pos, campo, valor));
    }

    private boolean dentro(int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    protected void dibujar(GuiGraphics g, int x, int y) {
        PlataformaBlockEntity p = maquina();
        if (p == null)
            return;
        ItemStack s = p.traje();
        Modelo m = TrajeItem.modelo(s);
        // el escaparate
        g.fill(x + 8, y + 24, x + 92, y + 162, SOMBRA);
        g.fillGradient(x + 9, y + 25, x + 91, y + 161, 0xFF0A121C, 0xFF1C3448);
        for (int i = 0; i < 5; i++)
            g.fill(x + 24 - i * 3, y + 146 + i * 3, x + 76 + i * 3, y + 147 + i * 3, 0x304AC8FF);
        if (m != null) {
            g.enableScissor(x + 9, y + 25, x + 91, y + 161);
            figura(g, x + 50, y + 151, m == Modelo.COLOSO ? 60 : 62, s);
            g.disableScissor();
        } else
            g.drawCenteredString(font, "Vacío", x + 50, y + 88, GRIS);
        if (clic && dentro(x + 9, y + 25, 82, 136))
            gira = !gira;
        // los cuatro huecos
        for (int i = 0; i < PlataformaBlockEntity.HUECOS; i++) {
            int hx = x + 8 + i * 21;
            if (i == p.elegido)
                g.fill(hx - 1, y + 166, hx + 21, y + 188, LINEA);
            hueco(g, hx, y + 167, p.trajes.get(i));
            if (clic && dentro(hx, y + 167, 20, 20) && i != p.elegido)
                mandar(PlataformaBlockEntity.ELEGIR, i);
        }
        g.drawString(font, "Acero: " + p.acero, x + 8, y + 193, p.acero > 0 ? GRIS : NARANJA, false);
        int dx = x + 102, dw = 176;
        if (m == null) {
            int yy = y + 30;
            for (String l : List.of("Haz clic en la plataforma con un", "traje en la mano para guardarlo.", "", "Aquí se carga, se arregla (con", "lingotes de acero), se pinta y se", "le ponen módulos.")) {
                g.drawString(font, l, dx, yy, GRIS, false);
                yy += 11;
            }
            barra(g, dx, y + 168, dw, "Batería", num(p.fe()) + " FE", (float) p.fe() / p.capacidad(), ROJO);
            return;
        }
        g.drawString(font, m.nombre, dx, y + 23, 0xFFFFFFFF, false);
        int ch = TrajeItem.chapa(s), en = ObjetoConEnergia.energia(s);
        barra(g, dx, y + 35, 84, "Chapa", String.valueOf(ch), (float) ch / m.chapa, ch < m.chapa / 3 ? ROJO : VERDE);
        barra(g, dx + 92, y + 35, 84, "Energía", Math.round(100f * en / m.capacidad) + "%", (float) en / m.capacidad, LINEA);
        // los colores
        for (int f = 0; f < 3; f++) {
            int yy = y + 58 + f * 13, hay = TrajeItem.color(s, f);
            g.drawString(font, PARTES[f], dx, yy + 1, GRIS, false);
            for (int i = 0; i < 12; i++) {
                int c = f == 2 ? LUCES[i] : PALETA[i], cx = dx + 56 + i * 10;
                if (c == hay)
                    g.fill(cx - 1, yy - 1, cx + 10, yy + 10, 0xFFFFFFFF);
                g.fill(cx, yy, cx + 9, yy + 9, 0xFF000000 | c);
                if (clic && dentro(cx, yy, 9, 9))
                    mandar(PlataformaBlockEntity.COLOR, f << 24 | c);
            }
        }
        // los módulos
        g.drawString(font, "Módulos  " + TrajeItem.cuantos(s) + " / " + m.modulos, dx, y + 100, GRIS, false);
        Modulo sobre = null;
        for (Modulo q : Modulo.TODOS) {
            int cx = dx + q.ordinal() * 30, cy = y + 111;
            boolean tiene = TrajeItem.tiene(s, q);
            g.fill(cx, cy, cx + 26, cy + 24, tiene ? LINEA : SOMBRA);
            g.fill(cx + 1, cy + 1, cx + 25, cy + 23, tiene ? 0xFF1E4258 : OSCURO);
            g.renderItem(new ItemStack(HeroeItems.MODULOS.get(q).get()), cx + 5, cy + 4);
            if (!tiene)
                g.fill(cx + 1, cy + 1, cx + 25, cy + 23, 0x90101820);
            if (dentro(cx, cy, 26, 24)) {
                sobre = q;
                if (clic)
                    mandar(tiene ? PlataformaBlockEntity.QUITAR : PlataformaBlockEntity.MODULO, q.ordinal());
            }
        }
        if (boton(g, dx, y + 142, 104, "Ponérmelo", true, VERDE)) {
            mandar(PlataformaBlockEntity.PONER, 0);
            onClose();
            return;
        }
        if (boton(g, dx + 110, y + 142, 66, "Sacarlo", false, GRIS))
            mandar(PlataformaBlockEntity.SACAR, 0);
        barra(g, dx, y + 168, dw, "Batería", num(p.fe()) + " FE", (float) p.fe() / p.capacidad(), ROJO);
        if (sobre != null)
            g.renderTooltip(font, font.split(Component.literal(sobre.nombre + "\n").append(Component.literal(sobre.cuenta + ".").withStyle(net.minecraft.ChatFormatting.GRAY))
                    .append(Component.literal(TrajeItem.tiene(s, sobre) ? "\nClic para quitarlo" : "\nClic para ponerlo").withStyle(net.minecraft.ChatFormatting.DARK_AQUA)), 180), mx, my);
        else
            g.drawString(font, "Clic en el traje para pararlo", dx, y + 193, 0xFF5A6874, false);
    }

    private void figura(GuiGraphics g, int x, int y, float t, ItemStack s) {
        float dt = minecraft.getTimer().getRealtimeDeltaTicks();
        if (gira)
            giro += dt * 2;
        PoseStack ms = g.pose();
        ms.pushPose();
        ms.translate(x, y, 120);
        ms.scale(t, t, -t);
        ms.mulPose(Axis.ZP.rotationDegrees(180));
        ms.mulPose(Axis.XP.rotationDegrees(-8));
        ms.mulPose(Axis.YP.rotationDegrees(180 + giro));
        Lighting.setupForEntityInInventory();
        Poses.Postura p = new Poses.Postura();
        p.edad = minecraft.player.tickCount;
        p.montando = 0.4f;
        Maniqui.dibujar(ms, g.bufferSource(), LightTexture.FULL_BRIGHT, Maniqui.vista(s, p.edad), p);
        g.flush();
        Lighting.setupFor3DItems();
        ms.popPose();
    }

    @Override
    public boolean mouseDragged(double x, double y, int b, double dx, double dy) {
        gira = false;
        giro += (float) Mth.clamp(dx, -40, 40);
        return true;
    }
}
