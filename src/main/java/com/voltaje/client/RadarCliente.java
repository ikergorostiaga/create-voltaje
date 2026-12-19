package com.voltaje.client;

import java.util.ArrayList;
import java.util.List;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.voltaje.Voltaje;
import com.voltaje.item.RadarItem;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

/** Las marcas del radar de minerales: cajas de colores que se ven a través de la piedra durante 10 segundos. */
@EventBusSubscriber(modid = Voltaje.MOD_ID, value = Dist.CLIENT)
public class RadarCliente {

    private record Marca(BlockPos pos, float r, float g, float b) {}

    private static final List<Marca> MARCAS = new ArrayList<>();
    private static long hasta = 0;
    private static final int DURACION = 200;

    /** Líneas que se dibujan por encima de todo (sin mirar la profundidad). */
    private static final RenderType LINEAS = RenderType.create("voltaje_radar", DefaultVertexFormat.POSITION_COLOR_NORMAL,
            VertexFormat.Mode.LINES, 256, false, false,
            RenderType.CompositeState.builder()
                    .setShaderState(RenderStateShard.RENDERTYPE_LINES_SHADER)
                    .setLineState(new RenderStateShard.LineStateShard(java.util.OptionalDouble.of(2.5)))
                    .setLayeringState(RenderStateShard.VIEW_OFFSET_Z_LAYERING)
                    .setTransparencyState(RenderStateShard.TRANSLUCENT_TRANSPARENCY)
                    .setOutputState(RenderStateShard.ITEM_ENTITY_TARGET)
                    .setWriteMaskState(RenderStateShard.COLOR_WRITE)
                    .setCullState(RenderStateShard.NO_CULL)
                    .setDepthTestState(RenderStateShard.NO_DEPTH_TEST)
                    .createCompositeState(false));

    /** Marca esos bloques (el localizador de la terminal) durante un rato. */
    public static void marcar(List<BlockPos> sitios, int color, int ticks) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null)
            return;
        MARCAS.clear();
        for (BlockPos p : sitios)
            MARCAS.add(new Marca(p, (color >> 16 & 255) / 255f, (color >> 8 & 255) / 255f, (color & 255) / 255f));
        hasta = mc.level.getGameTime() + ticks;
    }

    public static void escanear(Level level, BlockPos centro, int r) {
        MARCAS.clear();
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int x = -r; x <= r; x++)
            for (int y = -r; y <= r; y++)
                for (int z = -r; z <= r; z++) {
                    p.set(centro.getX() + x, centro.getY() + y, centro.getZ() + z);
                    BlockState st = level.getBlockState(p);
                    if (!RadarItem.esMena(st))
                        continue;
                    int c = color(BuiltInRegistries.BLOCK.getKey(st.getBlock()).getPath());
                    MARCAS.add(new Marca(p.immutable(), (c >> 16 & 255) / 255f, (c >> 8 & 255) / 255f, (c & 255) / 255f));
                    if (MARCAS.size() >= 2000)
                        break;
                }
        hasta = level.getGameTime() + DURACION;
    }

    private static int color(String id) {
        if (id.contains("diamond")) return 0x5CF2FF;
        if (id.contains("emerald")) return 0x3CF27A;
        if (id.contains("gold")) return 0xFFD23C;
        if (id.contains("iron")) return 0xE8B894;
        if (id.contains("copper")) return 0xFF8A3C;
        if (id.contains("coal")) return 0x606060;
        if (id.contains("redstone")) return 0xFF3030;
        if (id.contains("lapis")) return 0x3C5CFF;
        if (id.contains("quartz")) return 0xF4F0E8;
        if (id.contains("litio")) return 0xB4FF6A;
        if (id.contains("zinc")) return 0xA8C8C0;
        if (id.contains("debris")) return 0x9A5A3C;
        return 0xFFFFFF;
    }

    @SubscribeEvent
    public static void dibujar(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS)
            return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || MARCAS.isEmpty())
            return;
        long quedan = hasta - mc.level.getGameTime();
        if (quedan <= 0) {
            MARCAS.clear();
            return;
        }
        float alfa = Math.min(1f, quedan / 40f);
        Vec3 cam = event.getCamera().getPosition();
        PoseStack ps = event.getPoseStack();
        ps.pushPose();
        ps.translate(-cam.x, -cam.y, -cam.z);
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        VertexConsumer vc = buffers.getBuffer(LINEAS);
        for (Marca m : MARCAS)
            LevelRenderer.renderLineBox(ps, vc, new AABB(m.pos()).inflate(0.002), m.r(), m.g(), m.b(), alfa);
        ps.popPose();
        buffers.endBatch(LINEAS);
    }
}
