package com.voltaje.feria.client;

import java.util.List;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.feria.carrera.BolidoEntity;
import com.voltaje.feria.carrera.TallerBlockEntity;
import com.voltaje.feria.montana.Ficha;
import com.voltaje.feria.red.Red;
import com.voltaje.vehiculo.Mejorable;
import com.voltaje.vehiculo.Mejorable.Mejora;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

/** El taller: el vehículo dando vueltas, y las cuatro mejoras con lo que cuesta el siguiente nivel de cada una. */
public class TallerScreen extends PantallaFeria {

    private static final int APAGADO = 0xFF6C7884;
    private static final int[] COLORES = { 0xFFFF6A5A, 0xFF58B8FF, 0xFFFFC24A, 0xFF6FE08A };
    private final BlockPos pos;
    private float gira = 30;

    TallerScreen(BlockPos pos) {
        super(Component.literal("Taller de carreras"));
        this.pos = pos;
    }

    private TallerBlockEntity taller() {
        return minecraft.level != null && minecraft.level.getBlockEntity(pos) instanceof TallerBlockEntity t ? t : null;
    }

    @Override
    public void tick() {
        if (taller() == null || minecraft.player.distanceToSqr(pos.getCenter()) > 90)
            onClose();
        gira += 1.2f;
    }

    @Override
    protected int alto() {
        return 208;
    }

    @Override
    protected String estado() {
        TallerBlockEntity t = taller();
        return t == null ? "" : t.pone() >= 0 ? "Instalando" : t.vehiculo() != null ? num(t.fe()) + " FE" : "Sin vehículo";
    }

    @Override
    protected int colorEstado() {
        TallerBlockEntity t = taller();
        return t != null && t.vehiculo() != null && t.fe() >= TallerBlockEntity.GASTO * TallerBlockEntity.TARDA ? VERDE : NARANJA;
    }

    private void mandar(int campo, int valor) {
        pulsar();
        PacketDistributor.sendToServer(new Red.Ajuste(pos, campo, valor));
    }

    @Override
    protected void dibujar(GuiGraphics g, int x, int y) {
        TallerBlockEntity t = taller();
        if (t == null)
            return;
        Entity e = t.vehiculo();
        g.fill(x + 8, y + 22, x + 122, y + 86, OSCURO);
        g.fillGradient(x + 9, y + 23, x + 121, y + 85, 0xFF1A2430, 0xFF0C1118);
        if (!(e instanceof Mejorable m)) {
            g.drawCenteredString(font, "?", x + 65, y + 50, APAGADO);
            var l = font.split(Component.literal("Aparca delante el coche eléctrico, la moto de neón, el rover lunar o un bólido, y aquí podrás mejorarlo"), W - 16);
            for (int i = 0; i < l.size(); i++)
                g.drawString(font, l.get(i), x + 8, y + 96 + i * 11, GRIS, false);
            return;
        }
        vehiculo(g, x + 65, y + 66, e);
        g.drawString(font, font.plainSubstrByWidth(e.getDisplayName().getString(), 76), x + 128, y + 24, 0xFFFFFFFF, false);
        g.drawString(font, "Corre a", x + 128, y + 37, GRIS, false);
        g.drawString(font, Ficha.kmh(m.velocidadMaxima()) + " km/h", x + 128, y + 47, 0xFFFFFFFF, false);
        if (e instanceof BolidoEntity b) {
            for (int i = 0; i < 16; i++) {
                int cx = x + 128 + i % 8 * 9, cy = y + 60 + i / 8 * 9;
                boolean sobre = mx >= cx && mx < cx + 9 && my >= cy && my < cy + 9;
                g.fill(cx, cy, cx + 9, cy + 9, i == b.color() ? 0xFFFFFFFF : sobre ? ACERO : OSCURO);
                g.fill(cx + 1, cy + 1, cx + 8, cy + 8, 0xFF000000 | FeriaPartials.tinte(i));
                if (sobre && tocado())
                    mandar(TallerBlockEntity.PINTAR, i);
            }
            if (boton(g, x + 9, y + 69, 14, "-", false, VERDE))
                mandar(TallerBlockEntity.DORSAL, b.dorsal() - 1);
            if (boton(g, x + 107, y + 69, 14, "+", false, VERDE))
                mandar(TallerBlockEntity.DORSAL, b.dorsal() + 1);
        }
        if (t.pone() >= 0) {
            g.fill(x + 8, y + 87, x + W - 8, y + 90, OSCURO);
            g.fill(x + 8, y + 87, x + 8 + (W - 16) * Math.min(t.avance, TallerBlockEntity.TARDA) / TallerBlockEntity.TARDA, y + 90, LINEA);
        }
        ItemStack encima = ItemStack.EMPTY;
        for (int i = 0; i < 4; i++) {
            Mejora q = Mejora.values()[i];
            int fy = y + 94 + i * 28, n = m.nivel(q);
            g.fill(x + 8, fy, x + W - 8, fy + 26, 0xFF1A222C);
            g.fill(x + 8, fy, x + 10, fy + 26, COLORES[i]);
            g.drawString(font, q.nombre, x + 14, fy + 4, 0xFFFFFFFF, false);
            for (int k = 0; k < Mejorable.MAXIMO; k++) {
                g.fill(x + 14 + k * 12, fy + 15, x + 24 + k * 12, fy + 21, OSCURO);
                g.fill(x + 15 + k * 12, fy + 16, x + 23 + k * 12, fy + 20, k < n ? COLORES[i] : 0xFF2C3844);
            }
            if (n >= Mejorable.MAXIMO) {
                g.drawString(font, "Al máximo", x + W - 14 - font.width("Al máximo"), fy + 9, COLORES[i], false);
                continue;
            }
            List<ItemStack> cuesta = TallerBlockEntity.precio(q, n + 1);
            boolean puede = true;
            for (int k = 0; k < cuesta.size(); k++) {
                ItemStack s = cuesta.get(k);
                int sx = x + 62 + k * 28;
                boolean hay = minecraft.player.hasInfiniteMaterials() || TallerBlockEntity.tiene(minecraft.player, s) >= s.getCount();
                puede &= hay;
                g.renderItem(s, sx, fy + 5);
                g.pose().pushPose();
                g.pose().translate(0, 0, 200);
                g.drawString(font, String.valueOf(s.getCount()), sx + 17, fy + 13, hay ? 0xFFFFFFFF : ROJO, true);
                g.pose().popPose();
                if (mx >= sx && mx < sx + 18 && my >= fy + 4 && my < fy + 22)
                    encima = s;
            }
            if (boton(g, x + W - 56, fy + 5, 44, "Poner", puede && t.pone() < 0, COLORES[i]) && t.pone() < 0)
                mandar(TallerBlockEntity.INSTALAR, i);
            if (mx >= x + 10 && mx < x + 60 && my >= fy && my < fy + 26)
                g.renderTooltip(font, Component.literal(q.texto), mx, my);
        }
        if (!encima.isEmpty())
            g.renderTooltip(font, encima, mx, my);
    }

    /** El vehículo de verdad, dando vueltas en su recuadro. */
    private void vehiculo(GuiGraphics g, int x, int y, Entity e) {
        g.enableScissor(x - 56, y - 43, x + 56, y + 19);
        PoseStack ms = g.pose();
        ms.pushPose();
        ms.translate(x, y, 120);
        float k = 68 / Math.max(2.4f, e.getBbWidth() * 1.9f);
        ms.scale(k, -k, k);
        ms.mulPose(Axis.XP.rotationDegrees(18));
        ms.mulPose(Axis.YP.rotationDegrees(gira + minecraft.getTimer().getGameTimeDeltaPartialTick(false) * 1.2f));
        Lighting.setupForEntityInInventory();
        var despacho = minecraft.getEntityRenderDispatcher();
        despacho.setRenderShadow(false);
        g.flush();
        var b = minecraft.renderBuffers().bufferSource();
        despacho.render(e, 0, 0, 0, 0, 1, ms, b, LightTexture.FULL_BRIGHT);
        b.endBatch();
        despacho.setRenderShadow(true);
        ms.popPose();
        Lighting.setupFor3DItems();
        g.disableScissor();
    }
}
