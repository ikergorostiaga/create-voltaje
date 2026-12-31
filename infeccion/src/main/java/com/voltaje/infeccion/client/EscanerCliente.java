package com.voltaje.infeccion.client;

import com.mojang.math.Axis;
import com.voltaje.infeccion.InfeccionItems;
import com.voltaje.infeccion.red.Red;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.GlobalPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

/** Lo que dice el escáner mientras lo llevas en la mano: hacia dónde está el corazón, a cuánto, y lo enfermo que está quien tienes delante. */
public final class EscanerCliente {

    private static final String[] ETAPAS = { "Curándose", "Brote", "Mancha", "Colonia", "Nido", "Colmena" };
    private static Red.Lectura lee = null;
    private static int cuando = 0;

    private EscanerCliente() {
    }

    public static void saber(Red.Lectura m) {
        lee = m;
        if (Minecraft.getInstance().player != null)
            cuando = Minecraft.getInstance().player.tickCount;
    }

    static void dibujar(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null || mc.options.hideGui || !p.isHolding(InfeccionItems.ESCANER.get()))
            return;
        boolean va = lee != null && Math.abs(p.tickCount - cuando) < 30;
        float pt = delta.getGameTimeDeltaPartialTick(false), t = p.tickCount + pt;
        int w = 124, h = va && lee.quien() >= 0 ? 92 : 68, x = g.guiWidth() - w - 6, y = g.guiHeight() / 2 - h / 2;
        g.fill(x - 1, y - 1, x + w + 1, y + h + 1, 0xFF9AA4AC);
        g.fill(x, y, x + w, y + h, 0xE00C1410);
        g.fill(x, y, x + w, y + 12, 0xFF2B4210);
        g.fill(x, y + 12, x + w, y + 13, 0xFF8CC52E);
        g.drawString(mc.font, "Escáner biológico", x + 5, y + 2, 0xFFDCFC8A, false);
        if (!va) {
            g.drawString(mc.font, "Buscando...", x + 6, y + 22, 0xFF9AA8B4, false);
            return;
        }
        int cx = x + 24, cy = y + 40;
        radar(g, cx, cy, 20, t);
        int tx = x + 50;
        GlobalPos lab = laboratorio(p);
        if (lee.etapa() <= 0 && lab != null) {
            double dx = lab.pos().getX() + 0.5 - Mth.lerp(pt, p.xo, p.getX()), dz = lab.pos().getZ() + 0.5 - Mth.lerp(pt, p.zo, p.getZ()), lejos = Math.sqrt(dx * dx + dz * dz);
            if (lejos > 12)
                flecha(g, cx, cy, (float) Math.toDegrees(Math.atan2(-dx, dz)) - p.getViewYRot(pt), 0xFF6FD0E0);
            g.drawString(mc.font, "Laboratorio", tx, y + 17, 0xFF6FD0E0, false);
            g.drawString(mc.font, "X-13", tx, y + 28, 0xFF6FD0E0, false);
            g.drawString(mc.font, lejos > 12 ? "A " + Math.round(lejos) + " m" : "¡Aquí abajo!", tx, y + 39, 0xFFFFFFFF, false);
        } else if (lee.etapa() <= 0) {
            g.drawString(mc.font, "Zona limpia", tx, y + 20, 0xFF6FE08A, false);
            g.drawString(mc.font, "Sin corazones", tx, y + 32, 0xFF9AA8B4, false);
            g.drawString(mc.font, "por aquí", tx, y + 42, 0xFF9AA8B4, false);
        } else {
            double dx = lee.corazon().getX() + 0.5 - Mth.lerp(pt, p.xo, p.getX()), dz = lee.corazon().getZ() + 0.5 - Mth.lerp(pt, p.zo, p.getZ()), dy = lee.corazon().getY() - p.getY();
            float rumbo = (float) Math.toDegrees(Math.atan2(-dx, dz)) - p.getViewYRot(pt);
            flecha(g, cx, cy, rumbo, 0xFFFF5A4A);
            g.drawString(mc.font, ETAPAS[Mth.clamp(lee.etapa(), 0, 5)] + " (" + lee.etapa() + "/5)", tx, y + 17, 0xFFFF7A5A, false);
            g.drawString(mc.font, "A " + Math.round(Math.sqrt(dx * dx + dz * dz)) + " m", tx, y + 28, 0xFFFFFFFF, false);
            g.drawString(mc.font, Math.abs(dy) < 4 ? "A tu altura" : (dy < 0 ? "Baja " : "Sube ") + Math.round(Math.abs(dy)) + " m", tx, y + 39, 0xFFB4E64A, false);
            g.drawString(mc.font, lee.bloques() + " bloques", tx, y + 50, 0xFF9AA8B4, false);
            if (lee.etapa() < 5) {
                g.fill(tx, y + 61, tx + 68, y + 64, 0xFF1A2A10);
                g.fill(tx, y + 61, tx + 68 * lee.avance() / 100, y + 64, 0xFFFF7A5A);
            }
        }
        if (lee.quien() >= 0) {
            Entity e = mc.level.getEntity(lee.quien());
            g.fill(x + 4, y + 68, x + w - 4, y + 69, 0xFF456A16);
            String s = e == null ? "?" : mc.font.plainSubstrByWidth(e.getDisplayName().getString(), w - 44);
            g.drawString(mc.font, s, x + 6, y + 72, 0xFFFFFFFF, false);
            String n = Math.round(lee.nivel()) + "%";
            int c = lee.nivel() < 1 ? 0xFF6FE08A : lee.nivel() < 50 ? 0xFFFFB84A : 0xFFFF5A4A;
            g.drawString(mc.font, n, x + w - 6 - mc.font.width(n), y + 72, c, false);
            g.fill(x + 6, y + 83, x + w - 6, y + 87, 0xFF1A2A10);
            g.fill(x + 6, y + 83, x + 6 + Math.round((w - 12) * lee.nivel() / 100), y + 87, c);
        }
    }

    /** El laboratorio que ha encontrado el escáner que lleva en la mano, si es de este mundo. */
    private static GlobalPos laboratorio(LocalPlayer p) {
        var s = p.getMainHandItem().is(InfeccionItems.ESCANER.get()) ? p.getMainHandItem() : p.getOffhandItem();
        GlobalPos g = s.get(com.voltaje.VoltajeComponents.OBJETIVO.get());
        return g != null && g.dimension().equals(p.level().dimension()) ? g : null;
    }

    private static void radar(GuiGraphics g, int cx, int cy, int r, float t) {
        for (int i = -r; i <= r; i++) {
            int a = (int) Math.sqrt(r * r - i * i);
            g.fill(cx - a, cy + i, cx + a, cy + i + 1, 0xFF0A1C08);
        }
        for (int k = 1; k <= 2; k++)
            for (int i = 0; i < 44 * k; i++) {
                double a = i * Math.PI * 2 / (44 * k);
                int px = cx + (int) Math.round(Math.cos(a) * r * k / 2.0), py = cy + (int) Math.round(Math.sin(a) * r * k / 2.0);
                g.fill(px, py, px + 1, py + 1, k == 2 ? 0xFF8CC52E : 0xFF2B4210);
            }
        for (int k = 0; k < 10; k++) {
            double a = t * 0.12 - k * 0.07;
            for (int i = 2; i < r; i++)
                g.fill(cx + (int) (Math.cos(a) * i), cy + (int) (Math.sin(a) * i), cx + (int) (Math.cos(a) * i) + 1, cy + (int) (Math.sin(a) * i) + 1, (90 - k * 9) << 24 | 0xB4E64A);
        }
    }

    private static void flecha(GuiGraphics g, int cx, int cy, float rumbo, int color) {
        g.pose().pushPose();
        g.pose().translate(cx + 0.5f, cy + 0.5f, 10);
        g.pose().mulPose(Axis.ZP.rotationDegrees(rumbo));
        for (int i = 0; i < 9; i++) {
            int a = i / 2;
            g.fill(-a - 1, -13 + i, a + 1, -12 + i, color);
        }
        g.fill(-2, -4, 2, 8, color);
        g.pose().popPose();
    }
}
