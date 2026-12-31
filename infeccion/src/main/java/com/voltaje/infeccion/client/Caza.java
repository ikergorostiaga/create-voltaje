package com.voltaje.infeccion.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import com.mojang.math.Axis;
import com.voltaje.infeccion.VoltajeInfeccion;
import com.voltaje.infeccion.bicho.Cepa;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;

/** La caza de virus: por el ocular pasan virus y células sanas, y hay que dar a todos los virus antes de que se acabe el tiempo. */
class Caza {

    /** El radio de lo que se ve por el ocular, en píxeles de la pantalla. */
    static final int R = 62;
    private static final int GRACIA = 45, CASTIGO = 60;
    private static final ResourceLocation VIRUS = VoltajeInfeccion.rl("textures/gui/virus.png"), CELULA = VoltajeInfeccion.rl("textures/gui/celula.png");

    /** Algo que nada por la muestra. */
    private static class Cosa {
        final boolean virus;
        final float talla, gira;
        float x, y, xo, yo, vx, vy;
        /** Desde cuándo está cazado, o -1. */
        int cazado = -1;

        Cosa(boolean virus, float talla, float x, float y, float vx, float vy, float gira) {
            this.virus = virus;
            this.talla = talla;
            this.x = xo = x;
            this.y = yo = y;
            this.vx = vx;
            this.vy = vy;
            this.gira = gira;
        }
    }

    private final Minecraft mc;
    private final Random azar = new Random();
    private final List<Cosa> cosas = new ArrayList<>();
    private final int color, total;
    private final float prisa;
    private static final boolean PISTA = System.getenv("VOLTAJE_PISTA") != null;
    private int tiempo, edad = 0, fallo = 0, fin = 0, dicho = -1;

    Caza(Cepa cepa, Minecraft mc) {
        this.mc = mc;
        color = 0xFF000000 | cepa.color;
        // las cepas más raras son más rápidas, y vienen más
        int cuantos = 7 + cepa.ordinal();
        prisa = 0.75f + cepa.ordinal() * 0.13f;
        total = tiempo = 500 + cepa.ordinal() * 30;
        for (int i = 0; i < 9 + cuantos; i++) {
            boolean v = i >= 9;
            double a = azar.nextDouble() * Math.PI * 2, d = Math.sqrt(azar.nextDouble()) * (R - 16), h = azar.nextDouble() * Math.PI * 2, r = (v ? 0.9 + azar.nextDouble() * 0.7 : 0.2 + azar.nextDouble() * 0.25) * prisa;
            cosas.add(new Cosa(v, v ? 15 + azar.nextInt(4) : 20 + azar.nextInt(9), (float) (Math.cos(a) * d), (float) (Math.sin(a) * d), (float) (Math.cos(h) * r), (float) (Math.sin(h) * r), (azar.nextFloat() - 0.5f) * (v ? 9 : 2)));
        }
    }

    int tiempo() {
        return tiempo;
    }

    int total() {
        return total;
    }

    int quedan() {
        return (int) cosas.stream().filter(c -> c.virus && c.cazado < 0).count();
    }

    boolean ganada() {
        return quedan() == 0;
    }

    boolean acabada() {
        return ganada() ? fin > 14 && edad > GRACIA : tiempo <= 0;
    }

    void tick() {
        edad++;
        if (fallo > 0)
            fallo--;
        if (ganada())
            fin++;
        else
            tiempo--;
        float q = quedan() <= 3 ? 1.3f : 1;
        for (Cosa c : cosas) {
            c.xo = c.x;
            c.yo = c.y;
            if (c.cazado >= 0)
                continue;
            c.x += c.vx * q;
            c.y += c.vy * q;
            // los virus cambian de idea de vez en cuando
            if (c.virus && azar.nextInt(26) == 0) {
                float a = (azar.nextFloat() - 0.5f) * 2.4f, x = c.vx * Mth.cos(a) - c.vy * Mth.sin(a);
                c.vy = c.vx * Mth.sin(a) + c.vy * Mth.cos(a);
                c.vx = x;
            }
            float d = Mth.sqrt(c.x * c.x + c.y * c.y), tope = R - c.talla * 0.45f;
            if (d > tope) {
                // rebota en el borde
                float nx = c.x / d, ny = c.y / d, v = c.vx * nx + c.vy * ny;
                if (v > 0) {
                    c.vx -= 2 * v * nx;
                    c.vy -= 2 * v * ny;
                }
                c.x = nx * tope;
                c.y = ny * tope;
            }
        }
    }

    /** Un clic en ese sitio, contado desde el centro del ocular. */
    void clic(float x, float y) {
        if (x * x + y * y > R * R || ganada())
            return;
        Cosa cual = null;
        float mejor = 1e9f;
        // primero los virus: tapan a las células
        for (Cosa c : cosas) {
            float d = Mth.sqrt(Mth.square(c.x - x) + Mth.square(c.y - y));
            if (c.virus && c.cazado < 0 && d < c.talla * 0.62f && d < mejor) {
                cual = c;
                mejor = d;
            }
        }
        if (cual != null) {
            cual.cazado = edad;
            suena(SoundEvents.BUBBLE_COLUMN_BUBBLE_POP, 1.1f + 0.08f * (cosas.size() - 9 - quedan()));
            if (ganada())
                suena(SoundEvents.PLAYER_LEVELUP, 1.6f);
            return;
        }
        for (Cosa c : cosas)
            if (!c.virus && Mth.square(c.x - x) + Mth.square(c.y - y) < Mth.square(c.talla * 0.42f)) {
                tiempo = Math.max(0, tiempo - CASTIGO);
                fallo = 14;
                suena(SoundEvents.NOTE_BLOCK_BASS.value(), 0.6f);
                return;
            }
    }

    private void suena(SoundEvent s, float tono) {
        mc.getSoundManager().play(SimpleSoundInstance.forUI(s, tono));
    }

    // ------------------------------------------------------------------ dibujo

    void dibujar(GuiGraphics g, int cx, int cy, float pt) {
        // para las fotos automáticas: dónde estará el siguiente virus dentro de un momento
        if (PISTA && edad % 5 == 0 && edad != dicho) {
            dicho = edad;
            cosas.stream().filter(c -> c.virus && c.cazado < 0).findFirst().ifPresent(c -> com.mojang.logging.LogUtils.getLogger().info("PISTA {} {}", Math.round(cx + c.x + c.vx * 3), Math.round(cy + c.y + c.vy * 3)));
        }
        for (Cosa c : cosas) {
            float x = Mth.lerp(pt, c.xo, c.x), y = Mth.lerp(pt, c.yo, c.y), t = edad + pt;
            if (!c.virus)
                sprite(g, CELULA, cx + x, cy + y, c.talla * (1 + 0.04f * Mth.sin(t * 0.1f + c.gira * 5)), t * c.gira, 0xFFFFFFFF, 1);
            else if (c.cazado < 0)
                sprite(g, VIRUS, cx + x, cy + y, c.talla * (1 + 0.06f * Mth.sin(t * 0.3f + c.gira)), t * c.gira, color, 1);
            else if (edad - c.cazado < 10) {
                // revienta: se hincha y se deshace
                float k = (edad - c.cazado + pt) / 10;
                sprite(g, VIRUS, cx + x, cy + y, c.talla * (1 + k * 1.2f), t * c.gira, color, Math.max(0, 1 - k));
                for (int i = 0; i < 8; i++) {
                    int px = cx + (int) (x + Math.cos(i * 0.785) * (5 + k * 14)), py = cy + (int) (y + Math.sin(i * 0.785) * (5 + k * 14));
                    g.fill(px, py, px + 2, py + 2, (int) (255 * Math.max(0, 1 - k)) << 24 | 0xFFFFFF);
                }
            }
        }
        if (fallo > 0)
            disco(g, cx, cy, R, fallo * 9 << 24 | 0xFF2A1A);
        if (ganada()) {
            disco(g, cx, cy, R, Math.min(120, fin * 10) << 24 | 0x2AE08A);
            String s = "¡Cepa aislada!";
            g.drawString(mc.font, s, cx - mc.font.width(s) / 2, cy - 4, 0xFFFFFFFF, true);
        }
    }

    static void virus(GuiGraphics g, float x, float y, float talla, float giro, int color) {
        sprite(g, VIRUS, x, y, talla, giro, color, 1);
    }

    private static void sprite(GuiGraphics g, ResourceLocation que, float x, float y, float talla, float giro, int color, float a) {
        com.mojang.blaze3d.systems.RenderSystem.enableBlend();
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().mulPose(Axis.ZP.rotationDegrees(giro));
        g.pose().scale(talla / 24, talla / 24, 1);
        g.setColor((color >> 16 & 255) / 255f, (color >> 8 & 255) / 255f, (color & 255) / 255f, a);
        g.blit(que, -12, -12, 0, 0, 24, 24, 24, 24);
        g.setColor(1, 1, 1, 1);
        g.pose().popPose();
        com.mojang.blaze3d.systems.RenderSystem.disableBlend();
    }

    private static void disco(GuiGraphics g, int cx, int cy, int r, int color) {
        for (int i = -r; i <= r; i++) {
            int a = (int) Math.sqrt(r * r - i * i);
            g.fill(cx - a, cy + i, cx + a, cy + i + 1, color);
        }
    }

    /** El fondo del ocular: el líquido rosado de la muestra, o a oscuras si no hay ninguna. */
    static void fondo(GuiGraphics g, int cx, int cy, int t, boolean vacio) {
        for (int i = -R; i <= R; i++) {
            int a = (int) Math.sqrt(R * R - i * i), k = (int) (10 * Mth.sin(i * 0.09f + t * 0.03f));
            g.fill(cx - a, cy + i, cx + a, cy + i + 1, vacio ? 0xFF0C1218 : 0xFF000000 | 74 + k << 16 | 34 + k / 2 << 8 | 44 + k / 2);
            if (!vacio && a > 10)
                // más claro en el centro, por la lámpara
                g.fill(cx - a * 2 / 3, cy + i, cx + a * 2 / 3, cy + i + 1, 0x12FFE0D0);
        }
    }

    /** El borde metálico, con las rayas de medir. */
    static void anillo(GuiGraphics g, int cx, int cy) {
        for (int i = 0; i < 360; i++) {
            double a = Math.toRadians(i);
            int x = cx + (int) Math.round(Math.cos(a) * (R + 1)), y = cy + (int) Math.round(Math.sin(a) * (R + 1));
            g.fill(x - 1, y - 1, x + 1, y + 1, i > 135 && i < 315 ? ACERO_CLARO : ACERO_OSCURO);
            if (i % 30 == 0)
                for (int k = 2; k < 6; k++) {
                    int px = cx + (int) Math.round(Math.cos(a) * (R - k)), py = cy + (int) Math.round(Math.sin(a) * (R - k));
                    g.fill(px, py, px + 1, py + 1, 0x90FFFFFF);
                }
        }
    }

    private static final int ACERO_CLARO = 0xFFB4BEC6, ACERO_OSCURO = 0xFF55606C;
}
