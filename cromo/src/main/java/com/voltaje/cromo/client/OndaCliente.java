package com.voltaje.cromo.client;

import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.voltaje.cromo.VoltajeCromo;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

/** Anillos de luz que se abren por el suelo. */
@EventBusSubscriber(modid = VoltajeCromo.MOD_ID, value = Dist.CLIENT)
public final class OndaCliente {

    private record Onda(Vec3 donde, float radio, int dura, int desde, float r, float g, float b) {
    }

    private static final List<Onda> ONDAS = new ArrayList<>();
    private static int reloj = 0;

    private OndaCliente() {
    }

    static void nueva(Vec3 donde, float radio, int dura, float r, float g, float b) {
        ONDAS.add(new Onda(donde, radio, dura, reloj, r, g, b));
    }

    @SubscribeEvent
    public static void alTick(ClientTickEvent.Post event) {
        if (Minecraft.getInstance().isPaused())
            return;
        reloj++;
        ONDAS.removeIf(o -> reloj - o.desde > o.dura || Minecraft.getInstance().level == null);
    }

    @SubscribeEvent
    public static void dibujar(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS || ONDAS.isEmpty())
            return;
        Vec3 cam = event.getCamera().getPosition();
        PoseStack ms = event.getPoseStack();
        MultiBufferSource.BufferSource buffers = Minecraft.getInstance().renderBuffers().bufferSource();
        VertexConsumer vc = buffers.getBuffer(LuzCromo.ONDA);
        float pt = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        for (Onda o : ONDAS) {
            float t = (reloj - o.desde + pt) / o.dura, k = 1 - (1 - t) * (1 - t), a = 1 - t, r = o.radio * k;
            if (t >= 1)
                continue;
            ms.pushPose();
            ms.translate(o.donde.x - cam.x, o.donde.y - cam.y + 0.06, o.donde.z - cam.z);
            Matrix4f m = ms.last().pose();
            for (int i = 0; i < 4; i++) {
                float u = i == 0 || i == 1 ? 0 : 1, v = i == 0 || i == 3 ? 0 : 1;
                vc.addVertex(m, (u * 2 - 1) * r, 0, (v * 2 - 1) * r).setUv(u, v).setColor(o.r * a, o.g * a, o.b * a, 1f);
            }
            ms.popPose();
        }
        buffers.endBatch(LuzCromo.ONDA);
    }
}
