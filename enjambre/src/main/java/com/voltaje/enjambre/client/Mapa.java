package com.voltaje.enjambre.client;

import com.mojang.blaze3d.platform.NativeImage;
import com.voltaje.enjambre.EnjambreBlocks;
import com.voltaje.enjambre.VoltajeEnjambre;
import com.voltaje.enjambre.base.MuroBlock;
import com.voltaje.enjambre.base.PuertaBlock;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.MapColor;

/** El suelo de alrededor del nido visto desde arriba, pintado a trozos para que no se note. El manto sale del color del nido. */
final class Mapa {

    /** Cuántos bloques se ven a cada lado, y cuántas filas se pintan cada tick. */
    static final int R = 64, LADO = 2 * R + 1, FILAS = 10;
    private static final ResourceLocation DONDE = VoltajeEnjambre.rl("mapa_base");

    private final DynamicTexture dibujo = new DynamicTexture(LADO, LADO, true);
    private final int[] alturas = new int[LADO];
    private int fila = 0;
    /** La primera vez se pinta de golpe lo de cerca. */
    private boolean nuevo = true;

    Mapa() {
        Minecraft.getInstance().getTextureManager().register(DONDE, dibujo);
    }

    void cerrar() {
        Minecraft.getInstance().getTextureManager().release(DONDE);
    }

    ResourceLocation dibujo() {
        return DONDE;
    }

    void tick(Level l, BlockPos c, int radio, int color) {
        NativeImage im = dibujo.getPixels();
        if (im == null)
            return;
        boolean cueva = !l.canSeeSky(c.above(3));
        for (int i = 0; i < (nuevo ? LADO : FILAS); i++) {
            pintar(im, l, c, radio, color, cueva, fila);
            fila = (fila + 1) % LADO;
        }
        nuevo = false;
        dibujo.upload();
    }

    private void pintar(NativeImage im, Level l, BlockPos c, int radio, int color, boolean cueva, int fz) {
        BlockPos.MutableBlockPos q = new BlockPos.MutableBlockPos();
        for (int fx = 0; fx < LADO; fx++) {
            int x = fx - R, z = fz - R;
            if (x * x + z * z > (radio + 3) * (radio + 3)) {
                im.setPixelRGBA(fx, fz, 0);
                continue;
            }
            int wx = c.getX() + x, wz = c.getZ() + z;
            int y = cueva ? c.getY() + 4 : Math.min(l.getHeight(Heightmap.Types.WORLD_SURFACE, wx, wz), c.getY() + 40);
            BlockState st = l.getBlockState(q.set(wx, y, wz));
            int hasta = Math.max(l.getMinBuildHeight(), y - 48);
            while (y > hasta && st.getMapColor(l, q) == MapColor.NONE)
                st = l.getBlockState(q.setY(--y));
            MapColor m = st.getMapColor(l, q);
            int antes = alturas[fx];
            alturas[fx] = y;
            int s;
            if (st.is(EnjambreBlocks.MANTO.get()))
                s = al(Celulas.mezcla(color, 0.34f + 0.12f * ((wx * 31 + wz * 17) & 3) / 3f));
            else if (st.getBlock() instanceof MuroBlock || st.getBlock() instanceof PuertaBlock)
                s = al(Celulas.entre(color, 0xFFFFFF, 0.25f));
            else {
                // como los mapas de siempre: la ladera que mira al norte, más clara
                MapColor.Brightness b = y > antes ? MapColor.Brightness.HIGH : y < antes ? MapColor.Brightness.LOW : MapColor.Brightness.NORMAL;
                s = m.calculateRGBColor(b);
            }
            if (x * x + z * z > radio * radio)
                s = (s & 0xFFFFFF) | 0x40000000;
            im.setPixelRGBA(fx, fz, s);
        }
    }

    /** De rojo-verde-azul a como lo guarda la imagen, al revés. */
    private static int al(int c) {
        return 0xFF000000 | (c & 255) << 16 | c & 0xFF00 | c >> 16 & 255;
    }
}
