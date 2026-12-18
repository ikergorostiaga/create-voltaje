package com.voltaje.client;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.math.Axis;
import com.voltaje.Voltaje;
import com.voltaje.minimapa.ModuloMinimapaItem;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.MapColor;

/**
 * El minimapa del casco eléctrico: 64x64 bloques alrededor del jugador, con los colores de los mapas de papel y algo
 * de sombra según la altura, el norte arriba, una flecha con hacia dónde miras y las coordenadas debajo.
 */
public class MinimapaHud {

    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "minimapa");
    private static final int N = 64;
    private static DynamicTexture textura;
    private static ResourceLocation tex;
    private static long ultimo = -100;
    private static int cx = Integer.MIN_VALUE, cz;

    public static void dibujar(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        ClientLevel level = mc.level;
        if (p == null || level == null || mc.options.hideGui || mc.getDebugOverlay().showDebugScreen()
                || !ModuloMinimapaItem.activo(p))
            return;
        if (textura == null) {
            textura = new DynamicTexture(N, N, true);
            tex = mc.getTextureManager().register("voltaje_minimapa", textura);
        }
        long t = level.getGameTime();
        BlockPos pos = p.blockPosition();
        if (t - ultimo >= 10 || t < ultimo || Math.abs(pos.getX() - cx) > 2 || Math.abs(pos.getZ() - cz) > 2) {
            ultimo = t;
            cx = pos.getX();
            cz = pos.getZ();
            pintar(level, cx, cz);
        }
        int w = g.guiWidth();
        int x0 = w - N - 6, y0 = 6;
        // Marco
        g.fill(x0 - 3, y0 - 3, x0 + N + 3, y0 + N + 3, 0xFF2D343D);
        g.fill(x0 - 2, y0 - 2, x0 + N + 2, y0 + N + 2, 0xFF7E8A95);
        g.fill(x0 - 1, y0 - 1, x0 + N + 1, y0 + N + 1, 0xFF121519);
        g.blit(tex, x0, y0, 0, 0, N, N, N, N);
        // Norte
        g.drawString(mc.font, "N", x0 + N / 2 - 2, y0 + 1, 0xFFFF5050, true);
        // Flecha del jugador (en el centro, girada hacia donde mira)
        int mx = x0 + N / 2, my = y0 + N / 2;
        g.pose().pushPose();
        g.pose().translate(mx, my, 0);
        g.pose().mulPose(Axis.ZP.rotationDegrees(p.getYRot() + 180));
        g.fill(-1, -4, 1, -2, 0xFF000000);
        g.fill(-2, -2, 2, 0, 0xFF000000);
        g.fill(-3, 0, 3, 2, 0xFF000000);
        g.fill(0, -3, 1, -1, 0xFFFFFFFF);
        g.fill(-1, -1, 2, 1, 0xFFFFFFFF);
        g.fill(-2, 1, 3, 2, 0xFFFFFFFF);
        g.pose().popPose();
        // Coordenadas
        String c = pos.getX() + " " + pos.getY() + " " + pos.getZ();
        g.drawString(mc.font, c, x0 + N / 2 - mc.font.width(c) / 2, y0 + N + 5, 0xFFE0E0E0, true);
    }

    private static void pintar(ClientLevel level, int cx, int cz) {
        NativeImage img = textura.getPixels();
        if (img == null)
            return;
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        int[] altoAnterior = new int[N];
        for (int j = -1; j < N; j++)
            for (int i = 0; i < N; i++) {
                int x = cx - N / 2 + i, z = cz - N / 2 + j;
                int y = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1;
                if (j < 0) {
                    altoAnterior[i] = y;
                    continue;
                }
                int argb;
                if (!level.hasChunkAt(m.set(x, y, z)) || y <= level.getMinBuildHeight()) {
                    argb = 0xFF101418;
                } else {
                    BlockState st = level.getBlockState(m);
                    int col;
                    if (st.getFluidState().is(FluidTags.WATER))
                        col = 0x3F76E4;
                    else {
                        MapColor mc = st.getMapColor(level, m);
                        col = mc == MapColor.NONE ? 0x707070 : mc.col;
                    }
                    float f = y > altoAnterior[i] ? 1.12f : y < altoAnterior[i] ? 0.82f : 1f;
                    int r = Math.min(255, (int) (((col >> 16) & 255) * f)), gr = Math.min(255, (int) (((col >> 8) & 255) * f)),
                            b = Math.min(255, (int) ((col & 255) * f));
                    argb = 0xFF000000 | (r << 16) | (gr << 8) | b;
                }
                altoAnterior[i] = y;
                // NativeImage guarda ABGR
                int abgr = (argb & 0xFF00FF00) | ((argb >> 16) & 0xFF) | ((argb & 0xFF) << 16);
                img.setPixelRGBA(i, j, abgr);
            }
        textura.upload();
    }
}
