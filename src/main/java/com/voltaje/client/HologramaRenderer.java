package com.voltaje.client;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.voltaje.holograma.HologramaBlockEntity;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.Tags;

/**
 * El holograma de la mesa: un mapa 3D hecho de cubitos que brillan. Se calcula cada 3 segundos con lo que el jugador
 * tiene cargado y se guarda en la mesa; en cada imagen solo se vuelve a dibujar.
 */
public class HologramaRenderer implements BlockEntityRenderer<HologramaBlockEntity> {

    private static final RenderType HOLO = RenderType.create("voltaje_holograma", DefaultVertexFormat.POSITION_COLOR,
            VertexFormat.Mode.QUADS, 262144, false, false,
            RenderType.CompositeState.builder()
                    .setShaderState(RenderStateShard.RENDERTYPE_LIGHTNING_SHADER)
                    .setTransparencyState(RenderStateShard.LIGHTNING_TRANSPARENCY)
                    .setWriteMaskState(RenderStateShard.COLOR_WRITE)
                    .setCullState(RenderStateShard.NO_CULL)
                    .setOutputState(RenderStateShard.TRANSLUCENT_TARGET)
                    .createCompositeState(false));

    /** Terreno: bloques a cada lado y tamaño de cada uno. Subsuelo: lo mismo y la profundidad. */
    private static final int R_TERRENO = 20, R_SUBSUELO = 12, PROFUNDIDAD = 32, ALTO_MAX = 40, MAX_CARAS = 24000;
    // Del tamaño de la mesa con un poco de vuelo (1,5 bloques), para que no tape lo de alrededor
    private static final float S_TERRENO = 1.5f / (2 * R_TERRENO + 1), S_SUBSUELO = 1.5f / (2 * R_SUBSUELO + 1);
    private static final float BASE = 0.9f;

    /** Las caras ya calculadas: 4 esquinas (x, y, z) y un color por cara. */
    private static final class Geometria {
        float[] v = new float[12 * 1024];
        int[] c = new int[1024];
        int n = 0;
        float alto;

        void cara(float ax, float ay, float az, float bx, float by, float bz, float cx, float cy, float cz, float dx, float dy, float dz,
                int argb) {
            if (n >= MAX_CARAS)
                return;
            if (n == c.length) {
                v = java.util.Arrays.copyOf(v, v.length * 2);
                c = java.util.Arrays.copyOf(c, c.length * 2);
            }
            int i = n * 12;
            v[i] = ax; v[i + 1] = ay; v[i + 2] = az;
            v[i + 3] = bx; v[i + 4] = by; v[i + 5] = bz;
            v[i + 6] = cx; v[i + 7] = cy; v[i + 8] = cz;
            v[i + 9] = dx; v[i + 10] = dy; v[i + 11] = dz;
            c[n++] = argb;
        }

        /** Un cubo de (x0,y0,z0) a (x1,y1,z1), solo las caras que se piden (bits: 1 abajo, 2 arriba, 4 norte, 8 sur, 16 oeste, 32 este). */
        void cubo(float x0, float y0, float z0, float x1, float y1, float z1, int caras, int argb, int argbLado) {
            if ((caras & 2) != 0) cara(x0, y1, z0, x1, y1, z0, x1, y1, z1, x0, y1, z1, argb);
            if ((caras & 1) != 0) cara(x0, y0, z0, x0, y0, z1, x1, y0, z1, x1, y0, z0, argbLado);
            if ((caras & 4) != 0) cara(x0, y0, z0, x1, y0, z0, x1, y1, z0, x0, y1, z0, argbLado);
            if ((caras & 8) != 0) cara(x0, y0, z1, x0, y1, z1, x1, y1, z1, x1, y0, z1, argbLado);
            if ((caras & 16) != 0) cara(x0, y0, z0, x0, y1, z0, x0, y1, z1, x0, y0, z1, argbLado);
            if ((caras & 32) != 0) cara(x1, y0, z0, x1, y0, z1, x1, y1, z1, x1, y1, z0, argbLado);
        }
    }

    public HologramaRenderer(BlockEntityRendererProvider.Context context) {
    }

    private static int argb(int rgb, float a) {
        return ((int) (Math.max(0, Math.min(1, a)) * 255) << 24) | (rgb & 0xFFFFFF);
    }

    private static int oscuro(int rgb, float f) {
        int r = (int) (((rgb >> 16) & 255) * f), g = (int) (((rgb >> 8) & 255) * f), b = (int) ((rgb & 255) * f);
        return (r << 16) | (g << 8) | b;
    }

    private static Geometria terreno(Level level, BlockPos centro) {
        Geometria g = new Geometria();
        int n = 2 * R_TERRENO + 1;
        int[][] alto = new int[n][n];
        int[][] color = new int[n][n];
        int min = Integer.MAX_VALUE;
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int i = 0; i < n; i++)
            for (int j = 0; j < n; j++) {
                int x = centro.getX() + i - R_TERRENO, z = centro.getZ() + j - R_TERRENO;
                int y = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1;
                alto[i][j] = y;
                p.set(x, y, z);
                BlockState st = level.getBlockState(p);
                MapColor mc = st.getMapColor(level, p);
                int col = mc == MapColor.NONE ? 0x707070 : mc.col;
                if (!st.getFluidState().isEmpty() && st.getFluidState().is(net.minecraft.tags.FluidTags.WATER))
                    col = 0x3F76E4;
                color[i][j] = col;
                min = Math.min(min, y);
            }
        for (int i = 0; i < n; i++)
            for (int j = 0; j < n; j++)
                alto[i][j] = Math.max(0, Math.min(ALTO_MAX, alto[i][j] - min));
        float s = S_TERRENO;
        float maxAlto = 0;
        for (int i = 0; i < n; i++)
            for (int j = 0; j < n; j++) {
                float x0 = (i - R_TERRENO - 0.5f) * s, z0 = (j - R_TERRENO - 0.5f) * s;
                float x1 = x0 + s, z1 = z0 + s;
                int h = alto[i][j];
                float y1 = (h + 1) * s;
                maxAlto = Math.max(maxAlto, y1);
                int col = color[i][j];
                g.cara(x0, y1, z0, x1, y1, z0, x1, y1, z1, x0, y1, z1, argb(col, 0.55f));
                // Lados: solo lo que asoma por encima del vecino
                int[][] vec = { { 0, -1 }, { 0, 1 }, { -1, 0 }, { 1, 0 } };
                for (int k = 0; k < 4; k++) {
                    int ni = i + vec[k][0], nj = j + vec[k][1];
                    int hn = ni < 0 || nj < 0 || ni >= n || nj >= n ? -1 : alto[ni][nj];
                    if (hn >= h)
                        continue;
                    float yb = (hn + 1) * s;
                    int lado = argb(oscuro(col, 0.6f), 0.5f);
                    switch (k) {
                        case 0 -> g.cara(x0, yb, z0, x1, yb, z0, x1, y1, z0, x0, y1, z0, lado);
                        case 1 -> g.cara(x0, yb, z1, x0, y1, z1, x1, y1, z1, x1, yb, z1, lado);
                        case 2 -> g.cara(x0, yb, z0, x0, y1, z0, x0, y1, z1, x0, yb, z1, lado);
                        default -> g.cara(x1, yb, z0, x1, yb, z1, x1, y1, z1, x1, y1, z0, lado);
                    }
                }
            }
        // La propia mesa: un punto blanco en el centro
        int hc = alto[R_TERRENO][R_TERRENO];
        float c = s * 0.8f;
        g.cubo(-c / 2, (hc + 1) * s, -c / 2, c / 2, (hc + 1) * s + c * 2, c / 2, 63, argb(0xFFFFFF, 0.9f), argb(0xFFFFFF, 0.9f));
        g.alto = maxAlto;
        return g;
    }

    private static int colorMineral(BlockState st) {
        String n = BuiltInRegistries.BLOCK.getKey(st.getBlock()).getPath();
        if (n.contains("diamond")) return 0x5DECF5;
        if (n.contains("emerald")) return 0x17DD62;
        if (n.contains("gold")) return 0xFCEE4B;
        if (n.contains("iron")) return 0xD8AF93;
        if (n.contains("copper")) return 0xE77C56;
        if (n.contains("redstone")) return 0xFF2020;
        if (n.contains("lapis")) return 0x3060FF;
        if (n.contains("coal")) return 0x9A9A9A;
        if (n.contains("quartz")) return 0xF0E8E0;
        if (n.contains("uranio")) return 0x8CFF3A;
        if (n.contains("litio")) return 0xFF8CE8;
        if (n.contains("debris")) return 0xA0522D;
        if (n.contains("zinc")) return 0xB8D8C8;
        return 0xFF60FF;
    }

    private static Geometria subsuelo(Level level, BlockPos centro) {
        Geometria g = new Geometria();
        int n = 2 * R_SUBSUELO + 1, d = PROFUNDIDAD;
        // 0 roca, 1 hueco (cueva), 2 lava, 3 agua, 4 mineral
        byte[][][] tipo = new byte[n][d][n];
        int[][][] col = new int[n][d][n];
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        int arriba = centro.getY() - 1;
        for (int i = 0; i < n; i++)
            for (int j = 0; j < n; j++) {
                int x = centro.getX() + i - R_SUBSUELO, z = centro.getZ() + j - R_SUBSUELO;
                int sup = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1;
                for (int k = 0; k < d; k++) {
                    int y = arriba - k;
                    if (y < level.getMinBuildHeight())
                        continue;
                    p.set(x, y, z);
                    BlockState st = level.getBlockState(p);
                    if (st.is(Tags.Blocks.ORES)) {
                        tipo[i][k][j] = 4;
                        col[i][k][j] = colorMineral(st);
                    } else if (st.is(Blocks.LAVA))
                        tipo[i][k][j] = 2;
                    else if (st.getFluidState().is(net.minecraft.tags.FluidTags.WATER) && y < sup - 2)
                        tipo[i][k][j] = 3;
                    else if (st.isAir() && y < sup - 1)
                        tipo[i][k][j] = 1;
                }
            }
        float s = S_SUBSUELO;
        float off = (R_SUBSUELO + 0.5f) * s;
        // Primero los minerales (que no se queden sin sitio)
        for (int i = 0; i < n; i++)
            for (int k = 0; k < d; k++)
                for (int j = 0; j < n; j++) {
                    if (tipo[i][k][j] != 4)
                        continue;
                    float x0 = i * s - off, z0 = j * s - off, y0 = (d - 1 - k) * s;
                    float m = s * 0.12f;
                    g.cubo(x0 + m, y0 + m, z0 + m, x0 + s - m, y0 + s - m, z0 + s - m, 63, argb(col[i][k][j], 0.95f),
                            argb(oscuro(col[i][k][j], 0.75f), 0.95f));
                }
        // Las paredes de las cuevas, la lava y el agua: solo las caras que tocan roca
        for (int i = 0; i < n; i++)
            for (int k = 0; k < d; k++)
                for (int j = 0; j < n; j++) {
                    int t = tipo[i][k][j];
                    if (t == 0 || t == 4)
                        continue;
                    int caras = 0;
                    if (k + 1 < d && esRoca(tipo[i][k + 1][j])) caras |= 1;
                    if (k - 1 >= 0 && esRoca(tipo[i][k - 1][j])) caras |= 2;
                    if (j - 1 >= 0 && esRoca(tipo[i][k][j - 1])) caras |= 4;
                    if (j + 1 < n && esRoca(tipo[i][k][j + 1])) caras |= 8;
                    if (i - 1 >= 0 && esRoca(tipo[i - 1][k][j])) caras |= 16;
                    if (i + 1 < n && esRoca(tipo[i + 1][k][j])) caras |= 32;
                    if (caras == 0)
                        continue;
                    int c = t == 2 ? argb(0xFF7A20, 0.55f) : t == 3 ? argb(0x3F76E4, 0.35f) : argb(0x2AA8E0, 0.22f);
                    float x0 = i * s - off, z0 = j * s - off, y0 = (d - 1 - k) * s;
                    g.cubo(x0, y0, z0, x0 + s, y0 + s, z0 + s, caras, c, c);
                }
        // El contorno del bloque de tierra que se enseña
        float w = off, h = d * s;
        int borde = argb(0x60C8FF, 0.12f);
        g.cubo(-w, 0, -w, w, h, w, 1 | 4 | 8 | 16 | 32, borde, borde);
        float c = s * 0.8f;
        g.cubo(-c / 2, h, -c / 2, c / 2, h + c * 2, c / 2, 63, argb(0xFFFFFF, 0.9f), argb(0xFFFFFF, 0.9f));
        g.alto = h;
        return g;
    }

    private static boolean esRoca(byte t) {
        return t == 0 || t == 4;
    }

    @Override
    public void render(HologramaBlockEntity be, float pt, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
        Level level = be.getLevel();
        if (level == null || !be.encendida())
            return;
        long t = level.getGameTime();
        if (!(be.cache instanceof Geometria) || be.cacheModo != be.modo() || t - be.cacheTick > 60 || t < be.cacheTick) {
            try {
                be.cache = be.modo() == 1 ? subsuelo(level, be.getBlockPos()) : terreno(level, be.getBlockPos());
            } catch (RuntimeException e) {
                // Mundos raros (escenas de Ponder, esquemas...) sin mapa de alturas: no se dibuja nada
                be.cache = null;
            }
            be.cacheModo = be.modo();
            be.cacheTick = t;
        }
        if (!(be.cache instanceof Geometria))
            return;
        Geometria g = (Geometria) be.cache;
        float parpadeo = 0.88f + 0.12f * (float) Math.sin((t + pt) * 0.35);

        ms.pushPose();
        ms.translate(0.5, BASE, 0.5);
        Matrix4f m = ms.last().pose();
        VertexConsumer vc = buffer.getBuffer(HOLO);
        float[] v = g.v;
        for (int q = 0; q < g.n; q++) {
            int c = g.c[q];
            float a = ((c >>> 24) & 255) / 255f * parpadeo, r = ((c >> 16) & 255) / 255f, gr = ((c >> 8) & 255) / 255f, b = (c & 255) / 255f;
            int i = q * 12;
            vc.addVertex(m, v[i], v[i + 1], v[i + 2]).setColor(r, gr, b, a);
            vc.addVertex(m, v[i + 3], v[i + 4], v[i + 5]).setColor(r, gr, b, a);
            vc.addVertex(m, v[i + 6], v[i + 7], v[i + 8]).setColor(r, gr, b, a);
            vc.addVertex(m, v[i + 9], v[i + 10], v[i + 11]).setColor(r, gr, b, a);
        }
        // Una línea de escaneo que sube y baja
        float ancho = be.modo() == 1 ? (R_SUBSUELO + 0.5f) * S_SUBSUELO : (R_TERRENO + 0.5f) * S_TERRENO;
        float fase = (float) (((t + pt) % 80) / 80.0);
        float ys = g.alto * (fase < 0.5f ? fase * 2 : 2 - fase * 2);
        vc.addVertex(m, -ancho, ys, -ancho).setColor(0.4f, 0.85f, 1f, 0.12f);
        vc.addVertex(m, ancho, ys, -ancho).setColor(0.4f, 0.85f, 1f, 0.12f);
        vc.addVertex(m, ancho, ys, ancho).setColor(0.4f, 0.85f, 1f, 0.12f);
        vc.addVertex(m, -ancho, ys, ancho).setColor(0.4f, 0.85f, 1f, 0.12f);
        ms.popPose();

        // Los rayos del proyector, de la mesa a las esquinas del holograma
        VertexConsumer rayos = buffer.getBuffer(RenderType.lightning());
        Matrix4f m2 = ms.last().pose();
        Vec3 origen = new Vec3(0.5, 0.8, 0.5);
        for (int sx = -1; sx <= 1; sx += 2)
            for (int sz = -1; sz <= 1; sz += 2)
                Efectos.rayo(rayos, m2, origen, new Vec3(0.5 + sx * ancho, BASE, 0.5 + sz * ancho), 0.006f, 0.4f, 0.85f, 1f, 0.35f);
    }

    @Override
    public boolean shouldRenderOffScreen(HologramaBlockEntity be) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 96;
    }

    @Override
    public AABB getRenderBoundingBox(HologramaBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(2, 0, 2).expandTowards(0, 4, 0);
    }
}
