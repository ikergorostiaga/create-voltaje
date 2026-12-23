package com.voltaje.client;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.common.Tags;

/**
 * Una maqueta de un trozo del mundo hecha con los bloques de verdad: su modelo, su textura y su color. Se va haciendo
 * poco a poco (unas cuantas columnas en cada imagen, para que el juego no pegue tirones) y se guarda en la tarjeta
 * gráfica, así que dibujarla después no cuesta casi nada. Mide 1,5 bloques de lado y su centro es el (0, 0, 0).
 */
final class Maqueta implements AutoCloseable {

    /** Lo que mide de lado, para que no tape lo de alrededor. */
    static final float LADO = 1.5f;

    /** Un mineral del subsuelo: dónde está dentro de la maqueta y de qué color se pinta. */
    record Mineral(float x, float y, float z, int color) {
    }

    /** Cuántos hay de cada mineral, para la leyenda. */
    static final class Cuenta {
        final BlockState bloque;
        final int color;
        int cuantos;

        Cuenta(BlockState bloque, int color) {
            this.bloque = bloque;
            this.color = color;
        }
    }

    private final Level level;
    private final BlockPos centro;
    private final boolean subsuelo;
    final int radio;
    private final int n;
    /** El tamaño de un bloque en la maqueta. */
    final float escala;
    /** La altura del bloque de más arriba de cada columna. */
    private final int[] superficie;
    /** De qué altura a qué altura se enseña. */
    private final int piso, techo;

    private final Vista vista;
    private final RandomSource azar = RandomSource.create();
    private final BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(), q = new BlockPos.MutableBlockPos();
    private final PoseStack ms = new PoseStack();
    private ByteBufferBuilder memoria, memoriaAgua;
    private BufferBuilder solido, agua;
    private int columna = 0;
    private int masAlto;

    @Nullable
    private VertexBuffer vboSolido, vboAgua;
    final List<Mineral> minerales = new ArrayList<>();
    final Map<Integer, Cuenta> leyenda = new LinkedHashMap<>();

    Maqueta(Level level, BlockPos centro, boolean subsuelo, int radio) {
        this.level = level;
        this.centro = centro.immutable();
        this.subsuelo = subsuelo;
        this.radio = radio;
        n = 2 * radio + 1;
        escala = LADO / n;
        superficie = new int[n * n];
        int min = Integer.MAX_VALUE;
        for (int i = 0; i < n; i++)
            for (int j = 0; j < n; j++) {
                int y = arriba(centro.getX() + i - radio, centro.getZ() + j - radio);
                superficie[i * n + j] = y;
                min = Math.min(min, y);
            }
        if (subsuelo) {
            techo = centro.getY() - 1;
            // más bajo que ancho, para que quepa en la vista de quien está al lado
            piso = Math.max(level.getMinBuildHeight(), techo - radio * 6 / 5 - 6);
        } else {
            // si la mesa está en un sótano, se enseña igualmente lo de arriba
            int medio = superficie[radio * n + radio];
            int ref = medio - centro.getY() > 24 ? medio : centro.getY();
            piso = Math.max(min - 1, ref - radio);
            techo = ref + Math.max(16, radio);
        }
        masAlto = piso;
        vista = new Vista();
        memoria = new ByteBufferBuilder(1 << 20);
        memoriaAgua = new ByteBufferBuilder(1 << 16);
        solido = new BufferBuilder(memoria, VertexFormat.Mode.QUADS, DefaultVertexFormat.BLOCK);
        agua = new BufferBuilder(memoriaAgua, VertexFormat.Mode.QUADS, DefaultVertexFormat.BLOCK);
    }

    /** La altura del bloque de más arriba. En Ponder no hay mapa de alturas y se busca a mano. */
    private int arriba(int x, int z) {
        if (level instanceof ClientLevel)
            return level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1;
        for (int y = centro.getY() + 12; y > centro.getY() - 2; y--)
            if (!level.getBlockState(q.set(x, y, z)).isAir())
                return y;
        return centro.getY() - 1;
    }

    // ------------------------------------------------------------------ hacerla

    boolean lista() {
        return columna >= n * n;
    }

    /** Sigue haciéndola durante ese tiempo. Devuelve si ha terminado. */
    boolean seguir(long nanos) {
        long fin = System.nanoTime() + nanos;
        while (columna < n * n) {
            hacerColumna(columna / n, columna % n);
            columna++;
            if (System.nanoTime() > fin)
                break;
        }
        if (!lista())
            return false;
        vboSolido = subir(solido);
        vboAgua = subir(agua);
        soltarMemoria();
        return true;
    }

    private static VertexBuffer subir(BufferBuilder b) {
        MeshData datos = b.build();
        if (datos == null)
            return null;
        VertexBuffer v = new VertexBuffer(VertexBuffer.Usage.STATIC);
        v.bind();
        v.upload(datos);
        VertexBuffer.unbind();
        return v;
    }

    private int superficie(int i, int j) {
        return superficie[i * n + j];
    }

    private void hacerColumna(int i, int j) {
        int x = centro.getX() + i - radio, z = centro.getZ() + j - radio;
        int desde, hasta;
        if (subsuelo) {
            desde = piso;
            hasta = techo;
        } else {
            hasta = Math.min(techo, superficie(i, j));
            if (i == 0 || j == 0 || i == n - 1 || j == n - 1) {
                // por el borde se ve el corte del terreno
                desde = piso;
            } else {
                // hasta el suelo de lo que tiene cerca: así salen los troncos y las paredes debajo de copas y tejados
                desde = hasta;
                for (int a = Math.max(0, i - 3); a <= Math.min(n - 1, i + 3); a++)
                    for (int b = Math.max(0, j - 3); b <= Math.min(n - 1, j + 3); b++)
                        desde = Math.min(desde, superficie(a, b));
                desde = Math.max(piso, desde);
            }
        }
        for (int y = desde; y <= hasta; y++) {
            p.set(x, y, z);
            BlockState st = vista.getBlockState(p);
            if (st.isAir() || !asoma(st))
                continue;
            if (subsuelo && y >= superficie(i, j))
                continue;
            if (subsuelo && st.is(Tags.Blocks.ORES)) {
                mineral(st);
                continue;
            }
            // de lejos, la hierba y las flores solo estorban
            if (radio > 20 && st.canBeReplaced() && st.getFluidState().isEmpty())
                continue;
            bloque(st);
            masAlto = Math.max(masAlto, y);
        }
    }

    /** Si se le ve alguna cara (o es un mineral, que sale siempre). */
    private boolean asoma(BlockState st) {
        if (subsuelo && st.is(Tags.Blocks.ORES))
            return true;
        for (Direction d : Direction.values()) {
            q.setWithOffset(p, d);
            if (!vista.getBlockState(q).isSolidRender(vista, q))
                return true;
        }
        return false;
    }

    private float ex(double x) {
        return (float) (x - centro.getX() - 0.5) * escala;
    }

    private float ez(double z) {
        return (float) (z - centro.getZ() - 0.5) * escala;
    }

    private float ey(double y) {
        return (float) (y - piso) * escala;
    }

    private void mineral(BlockState st) {
        int color = colorMineral(st);
        minerales.add(new Mineral(ex(p.getX() + 0.5), ey(p.getY() + 0.5), ez(p.getZ() + 0.5), color));
        leyenda.computeIfAbsent(color, c -> new Cuenta(st, c)).cuantos++;
    }

    private void bloque(BlockState st) {
        BlockRenderDispatcher dibujante = Minecraft.getInstance().getBlockRenderer();
        FluidState f = st.getFluidState();
        if (!f.isEmpty())
            dibujante.renderLiquid(p, vista, new Encajado(f.is(net.minecraft.tags.FluidTags.LAVA) ? solido : agua), st, f);
        if (st.getRenderShape() == RenderShape.INVISIBLE)
            return;
        if (st.getRenderShape() != RenderShape.MODEL) {
            // cofres, camas, carteles... se dibujan aparte en el juego: aquí basta con una caja de su textura
            caja(st, dibujante.getBlockModelShaper().getParticleIcon(st));
            return;
        }
        BlockEntity be = level.getBlockEntity(p);
        ModelData datos = be == null ? ModelData.EMPTY : be.getModelData();
        BakedModel modelo = dibujante.getBlockModel(st);
        datos = modelo.getModelData(vista, p, st, datos);
        ms.pushPose();
        ms.translate(ex(p.getX()), ey(p.getY()), ez(p.getZ()));
        ms.scale(escala, escala, escala);
        azar.setSeed(st.getSeed(p));
        for (RenderType rt : modelo.getRenderTypes(st, azar, datos))
            dibujante.renderBatched(st, p, vista, ms, rt == RenderType.translucent() ? agua : solido, true, azar, datos, rt);
        ms.popPose();
    }

    private void caja(BlockState st, TextureAtlasSprite t) {
        VoxelShape forma = st.getShape(level, p);
        AABB b = forma.isEmpty() ? new AABB(0, 0, 0, 1, 1, 1) : forma.bounds();
        float x0 = ex(p.getX() + b.minX), x1 = ex(p.getX() + b.maxX), y0 = ey(p.getY() + b.minY), y1 = ey(p.getY() + b.maxY),
                z0 = ez(p.getZ() + b.minZ), z1 = ez(p.getZ() + b.maxZ);
        cara(t, 1f, 0, 1, 0, x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0);
        cara(t, 0.5f, 0, -1, 0, x0, y0, z1, x0, y0, z0, x1, y0, z0, x1, y0, z1);
        cara(t, 0.8f, 0, 0, -1, x1, y1, z0, x1, y0, z0, x0, y0, z0, x0, y1, z0);
        cara(t, 0.8f, 0, 0, 1, x0, y1, z1, x0, y0, z1, x1, y0, z1, x1, y1, z1);
        cara(t, 0.6f, -1, 0, 0, x0, y1, z0, x0, y0, z0, x0, y0, z1, x0, y1, z1);
        cara(t, 0.6f, 1, 0, 0, x1, y1, z1, x1, y0, z1, x1, y0, z0, x1, y1, z0);
    }

    private void cara(TextureAtlasSprite t, float luz, int nx, int ny, int nz, float... v) {
        float[] us = { t.getU0(), t.getU0(), t.getU1(), t.getU1() }, vs = { t.getV0(), t.getV1(), t.getV1(), t.getV0() };
        for (int k = 0; k < 4; k++)
            solido.addVertex(v[k * 3], v[k * 3 + 1], v[k * 3 + 2]).setColor(luz, luz, luz, 1f).setUv(us[k], vs[k]).setLight(0xF000F0)
                    .setNormal(nx, ny, nz);
    }

    static int colorMineral(BlockState st) {
        String s = BuiltInRegistries.BLOCK.getKey(st.getBlock()).getPath();
        if (s.contains("diamond")) return 0x5DECF5;
        if (s.contains("emerald")) return 0x17DD62;
        if (s.contains("gold")) return 0xFCEE4B;
        if (s.contains("iron")) return 0xD8AF93;
        if (s.contains("copper")) return 0xE77C56;
        if (s.contains("redstone")) return 0xFF2020;
        if (s.contains("lapis")) return 0x3060FF;
        if (s.contains("coal")) return 0x4A4A4A;
        if (s.contains("quartz")) return 0xF0E8E0;
        if (s.contains("uranio")) return 0x8CFF3A;
        if (s.contains("litio")) return 0xFF8CE8;
        if (s.contains("debris")) return 0xA0522D;
        if (s.contains("zinc")) return 0xB8D8C8;
        return 0xFF60FF;
    }

    // ------------------------------------------------------------------ dibujarla

    /** Lo alto que llega. */
    float alto() {
        return subsuelo ? ey(techo + 1) : Math.max(ey(masAlto + 1), escala);
    }

    /** Dónde cae en la maqueta un sitio del mundo, o null si está fuera (o tapado por el suelo). */
    @Nullable
    float[] sitio(double x, double y, double z) {
        int i = (int) Math.floor(x) - centro.getX() + radio, j = (int) Math.floor(z) - centro.getZ() + radio;
        if (i < 0 || j < 0 || i >= n || j >= n || y < piso - 0.5 || y > techo + 1)
            return null;
        if (!subsuelo && y < superficie(i, j) - 6)
            return null;
        return new float[] { ex(x), ey(y), ez(z) };
    }

    void dibujar(PoseStack ms) {
        pintar(vboSolido, RenderType.cutoutMipped(), ms);
    }

    /** El agua y los cristales, después de todo lo demás para que se vea a través. */
    void dibujarAgua(PoseStack ms) {
        pintar(vboAgua, RenderType.translucent(), ms);
    }

    private static void pintar(@Nullable VertexBuffer v, RenderType rt, PoseStack ms) {
        if (v == null)
            return;
        rt.setupRenderState();
        Matrix4f m = new Matrix4f(RenderSystem.getModelViewMatrix()).mul(ms.last().pose());
        v.bind();
        v.drawWithShader(m, RenderSystem.getProjectionMatrix(), RenderSystem.getShader());
        VertexBuffer.unbind();
        rt.clearRenderState();
    }

    private void soltarMemoria() {
        if (memoria != null)
            memoria.close();
        if (memoriaAgua != null)
            memoriaAgua.close();
        memoria = memoriaAgua = null;
        solido = agua = null;
    }

    @Override
    public void close() {
        soltarMemoria();
        if (vboSolido != null)
            vboSolido.close();
        if (vboAgua != null)
            vboAgua.close();
        vboSolido = vboAgua = null;
    }

    // ------------------------------------------------------------------

    /**
     * El mundo como lo ve la maqueta: a plena luz y cortado por los bordes. En el terreno, fuera no hay nada (y se ve el
     * corte); en el subsuelo, fuera todo es roca (y solo se ven las cuevas por dentro).
     */
    private final class Vista implements BlockAndTintGetter {

        @Override
        public BlockState getBlockState(BlockPos b) {
            int i = b.getX() - centro.getX() + radio, j = b.getZ() - centro.getZ() + radio, y = b.getY();
            boolean lado = i < 0 || j < 0 || i >= n || j >= n;
            if (subsuelo)
                return lado || y < piso || y > techo || y >= superficie(i, j) ? Blocks.STONE.defaultBlockState() : level.getBlockState(b);
            if (y < piso)
                return Blocks.STONE.defaultBlockState();
            return lado || y > techo ? Blocks.AIR.defaultBlockState() : level.getBlockState(b);
        }

        @Override
        public FluidState getFluidState(BlockPos b) {
            FluidState f = getBlockState(b).getFluidState();
            return f == null ? Fluids.EMPTY.defaultFluidState() : f;
        }

        @Override
        @Nullable
        public BlockEntity getBlockEntity(BlockPos b) {
            return level.getBlockEntity(b);
        }

        @Override
        public float getShade(Direction d, boolean sombra) {
            return level.getShade(d, sombra);
        }

        @Override
        public LevelLightEngine getLightEngine() {
            return level.getLightEngine();
        }

        @Override
        public int getBrightness(LightLayer capa, BlockPos b) {
            return 15;
        }

        @Override
        public int getRawBrightness(BlockPos b, int menos) {
            return 15;
        }

        @Override
        public int getBlockTint(BlockPos b, ColorResolver color) {
            return level.getBlockTint(b, color);
        }

        @Override
        public int getHeight() {
            return level.getHeight();
        }

        @Override
        public int getMinBuildHeight() {
            return level.getMinBuildHeight();
        }
    }

    /** El agua se dibuja sin PoseStack, en coordenadas de su trozo de 16x16x16: esto la lleva a su sitio y a su tamaño. */
    private final class Encajado implements VertexConsumer {

        private final VertexConsumer vc;
        private final int ox = p.getX() - (p.getX() & 15), oy = p.getY() - (p.getY() & 15), oz = p.getZ() - (p.getZ() & 15);

        Encajado(VertexConsumer vc) {
            this.vc = vc;
        }

        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            vc.addVertex(ex(ox + (double) x), ey(oy + (double) y), ez(oz + (double) z));
            return this;
        }

        @Override
        public VertexConsumer setColor(int r, int g, int b, int a) {
            vc.setColor(r, g, b, a);
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            vc.setUv(u, v);
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            vc.setUv1(u, v);
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            vc.setUv2(u, v);
            return this;
        }

        @Override
        public VertexConsumer setNormal(float x, float y, float z) {
            vc.setNormal(x, y, z);
            return this;
        }
    }
}
