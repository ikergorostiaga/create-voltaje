package com.voltaje.enjambre.client;

import java.util.EnumMap;
import java.util.Map;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.voltaje.enjambre.EnjambreItems;
import com.voltaje.enjambre.VoltajeEnjambre;
import com.voltaje.enjambre.ser.Materia;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.joml.Matrix4f;

/** Lo que pintan las pantallas y lo de encima del juego: rayas, hexágonos, trozos de rueda y los dibujos de cada cosa. */
final class Trazo {

    private static final Map<Materia, ItemStack> MATERIAS = new EnumMap<>(Materia.class);

    private Trazo() {
    }

    /** Un cuadrado cualquiera, dé igual el orden de las esquinas. */
    private static void cuatro(GuiGraphics g, float ax, float ay, float bx, float by, float cx, float cy, float dx, float dy, int color, int color2) {
        VertexConsumer vc = g.bufferSource().getBuffer(RenderType.gui());
        Matrix4f m = g.pose().last().pose();
        boolean vuelta = (bx - ax) * (cy - ay) - (by - ay) * (cx - ax) > 0;
        if (vuelta) {
            vc.addVertex(m, dx, dy, 0).setColor(color2);
            vc.addVertex(m, cx, cy, 0).setColor(color2);
            vc.addVertex(m, bx, by, 0).setColor(color);
            vc.addVertex(m, ax, ay, 0).setColor(color);
        } else {
            vc.addVertex(m, ax, ay, 0).setColor(color);
            vc.addVertex(m, bx, by, 0).setColor(color);
            vc.addVertex(m, cx, cy, 0).setColor(color2);
            vc.addVertex(m, dx, dy, 0).setColor(color2);
        }
    }

    static void linea(GuiGraphics g, float x0, float y0, float x1, float y1, float ancho, int c) {
        float dx = x1 - x0, dy = y1 - y0, l = Mth.sqrt(dx * dx + dy * dy);
        if (l < 0.01f)
            return;
        float nx = -dy / l * ancho / 2, ny = dx / l * ancho / 2;
        cuatro(g, x0 - nx, y0 - ny, x0 + nx, y0 + ny, x1 + nx, y1 + ny, x1 - nx, y1 - ny, c, c);
    }

    /** Un trozo de rueda, de un ángulo a otro (0 es arriba, y va como las agujas del reloj). */
    static void sector(GuiGraphics g, float cx, float cy, float r0, float r1, float a0, float a1, int dentro, int fuera) {
        int n = Math.max(1, Mth.ceil(Math.abs(a1 - a0) / 0.12f));
        for (int i = 0; i < n; i++) {
            float a = Mth.lerp((float) i / n, a0, a1), b = Mth.lerp((i + 1f) / n, a0, a1), sa = Mth.sin(a), ca = -Mth.cos(a), sb = Mth.sin(b), cb = -Mth.cos(b);
            cuatro(g, cx + sa * r0, cy + ca * r0, cx + sb * r0, cy + cb * r0, cx + sb * r1, cy + cb * r1, cx + sa * r1, cy + ca * r1, dentro, fuera);
        }
    }

    /** Un hexágono con la punta arriba: dos mitades. */
    static void hexagono(GuiGraphics g, float cx, float cy, float r, int color) {
        float w = r * 0.866f, h = r / 2;
        cuatro(g, cx, cy - r, cx + w, cy - h, cx + w, cy + h, cx, cy + r, color, color);
        cuatro(g, cx, cy + r, cx - w, cy + h, cx - w, cy - h, cx, cy - r, color, color);
    }

    static void marcoHexagono(GuiGraphics g, float cx, float cy, float r, float ancho, int color) {
        for (int i = 0; i < 6; i++) {
            float a = i * Mth.PI / 3, b = a + Mth.PI / 3;
            linea(g, cx + Mth.sin(a) * r, cy - Mth.cos(a) * r, cx + Mth.sin(b) * r, cy - Mth.cos(b) * r, ancho, color);
        }
    }

    /** El dibujo de una habilidad, un ataque o un modo, del color que toque. */
    static void icono(GuiGraphics g, String id, float cx, float cy, float lado, int color) {
        icono(g, VoltajeEnjambre.rl("textures/gui/icono/" + id + ".png"), cx, cy, lado, color);
    }

    private static void icono(GuiGraphics g, ResourceLocation que, float cx, float cy, float lado, int color) {
        g.flush();
        RenderSystem.enableBlend();
        float a = (color >>> 24) / 255f;
        g.setColor((color >> 16 & 255) / 255f, (color >> 8 & 255) / 255f, (color & 255) / 255f, a == 0 ? 1 : a);
        g.pose().pushPose();
        g.pose().translate(cx - lado / 2, cy - lado / 2, 0);
        g.pose().scale(lado / 16, lado / 16, 1);
        g.blit(que, 0, 0, 0, 0, 16, 16, 16, 16);
        g.pose().popPose();
        g.setColor(1, 1, 1, 1);
    }

    /** El objeto que mejor dice qué es cada materia. */
    static ItemStack de(Materia m) {
        if (MATERIAS.isEmpty()) {
            MATERIAS.put(Materia.ALEACION, EnjambreItems.NANITES.asStack());
            MATERIAS.put(Materia.PIEDRA, new ItemStack(Items.COBBLESTONE));
            MATERIAS.put(Materia.ORGANICO, new ItemStack(Items.OAK_LOG));
            MATERIAS.put(Materia.HIERRO, new ItemStack(Items.IRON_INGOT));
            MATERIAS.put(Materia.COBRE, new ItemStack(Items.COPPER_INGOT));
            MATERIAS.put(Materia.CARBON, new ItemStack(Items.COAL));
            MATERIAS.put(Materia.REDSTONE, new ItemStack(Items.REDSTONE));
            MATERIAS.put(Materia.ORO, new ItemStack(Items.GOLD_INGOT));
            MATERIAS.put(Materia.CRISTAL, new ItemStack(Items.AMETHYST_SHARD));
            MATERIAS.put(Materia.SLIME, new ItemStack(Items.SLIME_BALL));
            MATERIAS.put(Materia.ACERO, new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("voltaje", "lingote_acero"))));
            MATERIAS.put(Materia.DIAMANTE, new ItemStack(Items.DIAMOND));
            MATERIAS.put(Materia.OBSIDIANA, new ItemStack(Items.OBSIDIAN));
            MATERIAS.put(Materia.FUEGO, new ItemStack(Items.BLAZE_POWDER));
            MATERIAS.put(Materia.ENDER, new ItemStack(Items.ENDER_PEARL));
            MATERIAS.put(Materia.NETHERITA, new ItemStack(Items.NETHERITE_SCRAP));
        }
        return MATERIAS.get(m);
    }

    /** Un objeto al tamaño que haga falta. */
    static void objeto(GuiGraphics g, ItemStack s, float x, float y, float lado) {
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(lado / 16, lado / 16, lado / 16);
        g.renderItem(s, 0, 0);
        g.pose().popPose();
    }

    static void texto(GuiGraphics g, net.minecraft.client.gui.Font f, String s, float x, float y, float talla, int color, boolean sombra) {
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(talla, talla, 1);
        g.drawString(f, s, 0, 0, color, sombra);
        g.pose().popPose();
    }

    static String corto(int n) {
        return n < 1000 ? "" + n : n < 10_000 ? String.format("%.1fk", n / 1000f).replace('.', ',') : n / 1000 + "k";
    }
}
