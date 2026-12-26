package com.voltaje.client;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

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
import com.voltaje.Voltaje;
import com.voltaje.VoltajeComponents;
import com.voltaje.obra.ConstructoraBlockEntity;
import com.voltaje.obra.Plano;
import com.voltaje.obra.PlanoItem;
import com.voltaje.obra.PlanoPayload;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.network.PacketDistributor;

/** Lo que se ve de las obras: la caja de lo que se va a copiar con el plano en la mano y el holograma de cada Base constructora. */
@EventBusSubscriber(modid = Voltaje.MOD_ID, value = Dist.CLIENT)
public final class ObraCliente {

    private static final Map<String, Plano> PLANOS = new HashMap<>();
    private static final Set<String> PEDIDOS = new HashSet<>();
    private static final Map<BlockPos, Holograma> HOLOGRAMAS = new HashMap<>();

    private ObraCliente() {
    }

    public static void recibir(String id, byte[] datos) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null)
            return;
        try {
            Plano p = Plano.leer(NbtIo.readCompressed(new ByteArrayInputStream(datos), NbtAccounter.create(64_000_000)), mc.level.registryAccess());
            if (p != null)
                PLANOS.put(id, p);
        } catch (IOException e) {
            com.mojang.logging.LogUtils.getLogger().warn("Plano ilegible", e);
        }
    }

    @Nullable
    static Plano plano(String id) {
        Plano p = PLANOS.get(id);
        if (p == null && !id.isEmpty() && PEDIDOS.add(id))
            PacketDistributor.sendToServer(new PlanoPayload.Pedir(id));
        return p;
    }

    @SubscribeEvent
    public static void alSalir(ClientPlayerNetworkEvent.LoggingOut event) {
        PLANOS.clear();
        PEDIDOS.clear();
        HOLOGRAMAS.values().forEach(Holograma::cerrar);
        HOLOGRAMAS.clear();
        ConstructoraBlockEntity.CLIENTE.clear();
    }

    @SubscribeEvent
    public static void alDibujar(RenderLevelStageEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null)
            return;
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_ENTITIES)
            lineas(event, mc);
        else if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS)
            hologramas(event, mc);
    }

    // ------------------------------------------------------------------ cajas

    private static void lineas(RenderLevelStageEvent event, Minecraft mc) {
        Vec3 cam = event.getCamera().getPosition();
        PoseStack ps = event.getPoseStack();
        ps.pushPose();
        ps.translate(-cam.x, -cam.y, -cam.z);
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        VertexConsumer vc = buffers.getBuffer(RenderType.lines());
        float late = 0.6f + 0.3f * Mth.sin(mc.level.getGameTime() * 0.2f);
        ItemStack s = mc.player.getMainHandItem().getItem() instanceof PlanoItem ? mc.player.getMainHandItem() : mc.player.getOffhandItem();
        if (s.getItem() instanceof PlanoItem && PlanoItem.ficha(s) == null) {
            GlobalPos a = s.get(VoltajeComponents.PUNTO.get()), b = s.get(VoltajeComponents.OBJETIVO.get());
            if (a != null && a.dimension().equals(mc.level.dimension())) {
                BlockPos hasta = b != null ? b.pos() : mc.hitResult instanceof BlockHitResult h && h.getType() == HitResult.Type.BLOCK ? h.getBlockPos() : a.pos();
                AABB caja = AABB.encapsulatingFullBlocks(a.pos(), hasta).inflate(0.02);
                if (b != null)
                    LevelRenderer.renderLineBox(ps, vc, caja, 1f, 0.82f, 0.35f, late + 0.1f);
                else
                    LevelRenderer.renderLineBox(ps, vc, caja, 0.35f, 0.8f, 1f, late);
                LevelRenderer.renderLineBox(ps, vc, new AABB(a.pos()).inflate(0.03), 1f, 1f, 1f, 0.9f);
                if (b != null)
                    LevelRenderer.renderLineBox(ps, vc, new AABB(b.pos()).inflate(0.03), 1f, 1f, 1f, 0.9f);
            }
        }
        // la caja de cada obra
        for (ConstructoraBlockEntity c : new ArrayList<>(ConstructoraBlockEntity.CLIENTE)) {
            if (!vale(c, mc) || !c.conHolograma())
                continue;
            Plano p = plano(c.planoId());
            if (p == null || c.hechos() >= c.total() && !c.marcha())
                continue;
            BlockPos e = c.esquina(p);
            AABB caja = new AABB(e.getX(), e.getY(), e.getZ(), e.getX() + p.ancho(c.giro()), e.getY() + p.tam.getY(), e.getZ() + p.largo(c.giro())).inflate(0.03);
            if (c.quita())
                LevelRenderer.renderLineBox(ps, vc, caja, 1f, 0.55f, 0.2f, late);
            else
                LevelRenderer.renderLineBox(ps, vc, caja, 0.35f, 0.85f, 1f, late);
        }
        ps.popPose();
        buffers.endBatch(RenderType.lines());
    }

    private static boolean vale(ConstructoraBlockEntity c, Minecraft mc) {
        return !c.isRemoved() && c.getLevel() == mc.level && !c.planoId().isEmpty() && c.getBlockPos().distSqr(mc.player.blockPosition()) < 160 * 160;
    }

    // ------------------------------------------------------------------ hologramas

    private static void hologramas(RenderLevelStageEvent event, Minecraft mc) {
        HOLOGRAMAS.entrySet().removeIf(h -> {
            if (h.getValue().de != null && !h.getValue().de.isRemoved() && h.getValue().de.getLevel() == mc.level)
                return false;
            h.getValue().cerrar();
            return true;
        });
        Vec3 cam = event.getCamera().getPosition();
        for (ConstructoraBlockEntity c : new ArrayList<>(ConstructoraBlockEntity.CLIENTE)) {
            if (!vale(c, mc) || !c.conHolograma() || c.quita())
                continue;
            Plano p = plano(c.planoId());
            if (p == null)
                continue;
            Holograma h = HOLOGRAMAS.computeIfAbsent(c.getBlockPos(), k -> new Holograma());
            h.de = c;
            BlockPos e = c.esquina(p);
            h.alDia(mc, c, p, e);
            if (h.malla == null)
                continue;
            float late = 0.78f + 0.14f * Mth.sin((mc.level.getGameTime() + event.getPartialTick().getGameTimeDeltaPartialTick(false)) * 0.12f);
            Matrix4f m = new Matrix4f(event.getModelViewMatrix()).translate((float) (e.getX() - cam.x), (float) (e.getY() - cam.y), (float) (e.getZ() - cam.z));
            RenderType.translucent().setupRenderState();
            RenderSystem.setShaderColor(1, 1, 1, late);
            h.malla.bind();
            h.malla.drawWithShader(m, event.getProjectionMatrix(), RenderSystem.getShader());
            VertexBuffer.unbind();
            RenderSystem.setShaderColor(1, 1, 1, 1);
            RenderType.translucent().clearRenderState();
        }
    }

    /** La malla de un holograma: solo lo que falta. Se rehace al cambiar algo, como mucho dos veces por segundo. */
    private static final class Holograma {
        private ConstructoraBlockEntity de;
        private VertexBuffer malla;
        private String clave = "";
        private long cuando = -100;

        void alDia(Minecraft mc, ConstructoraBlockEntity c, Plano p, BlockPos e) {
            String k = c.planoId() + c.giro() + e.toShortString() + c.cambios() + "/" + c.hechos();
            long t = mc.level.getGameTime();
            if (k.equals(clave) || t - cuando < 10 && t >= cuando)
                return;
            clave = k;
            cuando = t;
            hacer(mc, c, p, e);
        }

        private void hacer(Minecraft mc, ConstructoraBlockEntity c, Plano p, BlockPos e) {
            BlockRenderDispatcher br = mc.getBlockRenderer();
            Rotation g = c.giro();
            Vista vista = new Vista(mc.level, p, g, e);
            RandomSource azar = RandomSource.create();
            PoseStack ms = new PoseStack();
            try (ByteBufferBuilder memoria = new ByteBufferBuilder(1 << 18)) {
                BufferBuilder b = new BufferBuilder(memoria, VertexFormat.Mode.QUADS, DefaultVertexFormat.BLOCK);
                for (int i = 0; i < p.bloques.length; i++) {
                    if (p.bloques[i] == 0)
                        continue;
                    BlockPos local = p.girado(i, g), mundo = e.offset(local);
                    BlockState quiero = p.estado(i).rotate(g), hay = mc.level.getBlockState(mundo);
                    if (hay.is(quiero.getBlock()))
                        continue;
                    boolean estorba = !hay.canBeReplaced();
                    // un poco más pequeño si hay algo en su sitio, para que no parpadeen uno dentro de otro
                    float k = estorba ? 1.01f : 1;
                    VertexConsumer f = new Fantasma(b, estorba ? 1f : 0.5f, estorba ? 0.35f : 0.86f, estorba ? 0.3f : 1f, 0.55f);
                    ms.pushPose();
                    ms.translate(local.getX() + (1 - k) / 2, local.getY() + (1 - k) / 2, local.getZ() + (1 - k) / 2);
                    ms.scale(k, k, k);
                    // hay modelos de otros mods que no se dibujan fuera del mundo: esos no salen
                    try {
                        if (quiero.getRenderShape() == RenderShape.MODEL) {
                            var modelo = br.getBlockModel(quiero);
                            azar.setSeed(quiero.getSeed(mundo));
                            ModelData datos = modelo.getModelData(vista, local, quiero, ModelData.EMPTY);
                            for (RenderType rt : modelo.getRenderTypes(quiero, azar, datos))
                                br.getModelRenderer().tesselateBlock(vista, modelo, quiero, local, ms, f, true, azar, quiero.getSeed(mundo), OverlayTexture.NO_OVERLAY, datos, rt);
                        } else if (quiero.getRenderShape() == RenderShape.ENTITYBLOCK_ANIMATED)
                            // cofres, camas y demás, que no tienen modelo: una caja con su forma
                            caja(ms, f, br.getBlockModel(quiero).getParticleIcon(ModelData.EMPTY), quiero.getShape(vista, local).isEmpty() ? new AABB(BlockPos.ZERO) : quiero.getShape(vista, local).bounds());
                    } catch (RuntimeException raro) {
                        ;
                    }
                    ms.popPose();
                }
                MeshData m = b.build();
                if (m == null) {
                    cerrar();
                    return;
                }
                if (malla == null)
                    malla = new VertexBuffer(VertexBuffer.Usage.DYNAMIC);
                malla.bind();
                malla.upload(m);
                VertexBuffer.unbind();
            }
        }

        void cerrar() {
            if (malla != null)
                malla.close();
            malla = null;
        }
    }

    private static void caja(PoseStack ms, VertexConsumer v, TextureAtlasSprite s, AABB a) {
        float x0 = (float) a.minX, y0 = (float) a.minY, z0 = (float) a.minZ, x1 = (float) a.maxX, y1 = (float) a.maxY, z1 = (float) a.maxZ;
        float u0 = s.getU0(), u1 = s.getU1(), v0 = s.getV0(), v1 = s.getV1();
        float[][] caras = { { x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0 }, { x0, y0, z1, x0, y0, z0, x1, y0, z0, x1, y0, z1 }, { x1, y1, z0, x1, y0, z0, x0, y0, z0, x0, y1, z0 },
                { x0, y1, z1, x0, y0, z1, x1, y0, z1, x1, y1, z1 }, { x0, y1, z0, x0, y0, z0, x0, y0, z1, x0, y1, z1 }, { x1, y1, z1, x1, y0, z1, x1, y0, z0, x1, y1, z0 } };
        for (float[] c : caras)
            for (int i = 0; i < 4; i++)
                v.addVertex(ms.last(), c[i * 3], c[i * 3 + 1], c[i * 3 + 2]).setColor(255, 255, 255, 255).setUv(i == 0 || i == 1 ? u0 : u1, i == 0 || i == 3 ? v0 : v1)
                        .setLight(LightTexture.FULL_BRIGHT).setNormal(ms.last(), 0, 1, 0);
    }

    /** El plano como si fuera un trozo de mundo, para que los bloques no dibujen las caras que se tapan entre ellos. */
    private record Vista(Level level, Plano plano, Rotation giro, BlockPos esquina) implements BlockAndTintGetter {

        @Override
        public BlockState getBlockState(BlockPos p) {
            int ax = plano.ancho(giro), az = plano.largo(giro), sx = plano.tam.getX() - 1, sz = plano.tam.getZ() - 1;
            if (p.getX() < 0 || p.getZ() < 0 || p.getY() < 0 || p.getX() >= ax || p.getZ() >= az || p.getY() >= plano.tam.getY())
                return Blocks.AIR.defaultBlockState();
            // al revés que Plano.girado
            return (switch (giro) {
                case NONE -> plano.estado(p.getX(), p.getY(), p.getZ());
                case CLOCKWISE_90 -> plano.estado(p.getZ(), p.getY(), sz - p.getX());
                case CLOCKWISE_180 -> plano.estado(sx - p.getX(), p.getY(), sz - p.getZ());
                case COUNTERCLOCKWISE_90 -> plano.estado(sx - p.getZ(), p.getY(), p.getX());
            }).rotate(giro);
        }

        @Override
        public FluidState getFluidState(BlockPos p) {
            return getBlockState(p).getFluidState();
        }

        @Override
        public BlockEntity getBlockEntity(BlockPos p) {
            return null;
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
        public int getBrightness(LightLayer capa, BlockPos p) {
            return 15;
        }

        @Override
        public int getRawBrightness(BlockPos p, int menos) {
            return 15;
        }

        @Override
        public int getBlockTint(BlockPos p, ColorResolver r) {
            return level.getBlockTint(esquina.offset(p), r);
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

    /** Tiñe y vuelve transparente todo lo que pasa por él. */
    private record Fantasma(VertexConsumer dentro, float r, float g, float b, float a) implements VertexConsumer {

        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            dentro.addVertex(x, y, z);
            return this;
        }

        @Override
        public VertexConsumer setColor(int red, int green, int blue, int alpha) {
            dentro.setColor((int) (red * r), (int) (green * g), (int) (blue * b), (int) (alpha * a));
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            dentro.setUv(u, v);
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            dentro.setUv1(u, v);
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            dentro.setUv2(u, v);
            return this;
        }

        @Override
        public VertexConsumer setNormal(float x, float y, float z) {
            dentro.setNormal(x, y, z);
            return this;
        }
    }
}
