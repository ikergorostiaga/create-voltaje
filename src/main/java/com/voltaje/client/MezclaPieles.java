package com.voltaje.client;

import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import com.mojang.blaze3d.platform.NativeImage;
import com.voltaje.Voltaje;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * La piel de una quimera: el dibujo de un bicho pintado con los colores del otro. Se hace una vez por cada pareja: los tonos del
 * primero, del más oscuro al más claro, se cambian por los del segundo en el mismo orden, y se le nota algo de sus manchas.
 */
final class MezclaPieles {

    record Piel(ResourceLocation textura, int color) {
    }

    private static final Map<String, Piel> HECHAS = new HashMap<>();
    private static final int TONOS = 256;

    private MezclaPieles() {
    }

    static Piel de(ResourceLocation a, ResourceLocation b) {
        return HECHAS.computeIfAbsent(a + "|" + b, k -> hacer(a, b));
    }

    private static Piel hacer(ResourceLocation a, ResourceLocation b) {
        try (NativeImage ia = leer(a); NativeImage ib = leer(b)) {
            int[] tonos = tonos(ib);
            if (tonos == null)
                return new Piel(a, 0xFFFFFF);
            int c = claro(tonos[TONOS * 3 / 5]);
            if (a.equals(b))
                return new Piel(a, c);
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "quimera/" + Integer.toHexString((a + "|" + b).hashCode()) + "_" + HECHAS.size());
            Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(mezclar(ia, ib, tonos)));
            return new Piel(id, c);
        } catch (IOException | RuntimeException e) {
            com.mojang.logging.LogUtils.getLogger().warn("No se puede mezclar {} con {}: {}", a, b, e.toString());
            return new Piel(a, 0xFFFFFF);
        }
    }

    private static NativeImage leer(ResourceLocation id) throws IOException {
        try (InputStream in = Minecraft.getInstance().getResourceManager().open(id)) {
            return NativeImage.read(in);
        }
    }

    // los colores de NativeImage van al revés: alfa, azul, verde, rojo
    private static float luz(int c) {
        return (c & 255) * 0.3f + (c >> 8 & 255) * 0.59f + (c >> 16 & 255) * 0.11f;
    }

    private static boolean pintado(int c) {
        return (c >>> 24) > 24;
    }

    /** Los colores de esa piel, del más oscuro al más claro. */
    private static int[] tonos(NativeImage im) {
        Integer[] l = new Integer[im.getWidth() * im.getHeight()];
        int n = 0;
        for (int y = 0; y < im.getHeight(); y++)
            for (int x = 0; x < im.getWidth(); x++)
                if (pintado(im.getPixelRGBA(x, y)))
                    l[n++] = im.getPixelRGBA(x, y);
        if (n < 8)
            return null;
        Arrays.sort(l, 0, n, (p, q) -> Float.compare(luz(p), luz(q)));
        int[] r = new int[TONOS];
        int ancho = Math.max(1, n / 48);
        for (int i = 0; i < TONOS; i++) {
            int c = i * (n - 1) / (TONOS - 1), desde = Math.max(0, c - ancho / 2), hasta = Math.min(n, desde + ancho);
            long rr = 0, gg = 0, bb = 0;
            for (int j = desde; j < hasta; j++) {
                rr += l[j] & 255;
                gg += l[j] >> 8 & 255;
                bb += l[j] >> 16 & 255;
            }
            int k = Math.max(1, hasta - desde);
            r[i] = (int) (bb / k) << 16 | (int) (gg / k) << 8 | (int) (rr / k);
        }
        return r;
    }

    private static NativeImage mezclar(NativeImage a, NativeImage b, int[] tonos) {
        int w = a.getWidth(), h = a.getHeight(), n = 0;
        float[] punto = new float[w * h], orden = new float[w * h];
        float media = luz(tonos[TONOS / 2]);
        for (int y = 0; y < h; y++)
            for (int x = 0; x < w; x++) {
                int c = a.getPixelRGBA(x, y);
                if (!pintado(c))
                    continue;
                int d = b.getPixelRGBA(x % b.getWidth(), y % b.getHeight());
                float v = luz(c) + (pintado(d) ? (luz(d) - media) * 0.4f : 0);
                punto[y * w + x] = v;
                orden[n++] = v;
            }
        Arrays.sort(orden, 0, n);
        NativeImage r = new NativeImage(w, h, true);
        for (int y = 0; y < h; y++)
            for (int x = 0; x < w; x++) {
                int c = a.getPixelRGBA(x, y);
                if (!pintado(c)) {
                    r.setPixelRGBA(x, y, 0);
                    continue;
                }
                int i = Arrays.binarySearch(orden, 0, n, punto[y * w + x]);
                int t = tonos[Mth.clamp((int) ((i < 0 ? -i - 1 : i) * (long) (TONOS - 1) / Math.max(1, n - 1)), 0, TONOS - 1)];
                r.setPixelRGBA(x, y, c & 0xFF000000 | mezcla(t >> 16 & 255, c >> 16 & 255) << 16 | mezcla(t >> 8 & 255, c >> 8 & 255) << 8 | mezcla(t & 255, c & 255));
            }
        return r;
    }

    private static int mezcla(int suyo, int propio) {
        return (suyo * 85 + propio * 15) / 100;
    }

    /** Un color parecido pero que se vea bien, ya en el orden normal. */
    private static int claro(int c) {
        int r = c & 255, g = c >> 8 & 255, b = c >> 16 & 255, m = Math.max(1, Math.max(r, Math.max(g, b)));
        float k = m < 150 ? 150f / m : 1;
        return Math.min(255, (int) (r * k)) << 16 | Math.min(255, (int) (g * k)) << 8 | Math.min(255, (int) (b * k));
    }
}
