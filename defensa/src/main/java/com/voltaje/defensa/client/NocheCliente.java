package com.voltaje.defensa.client;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.voltaje.defensa.VoltajeDefensa;
import com.voltaje.defensa.nucleo.Noche;
import com.voltaje.defensa.nucleo.NucleoBlockEntity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.world.level.material.FogType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

/** Cómo se ven las noches especiales: la niebla que se cierra, la luna roja y el cielo verde de los ovnis. Entran y se van poco a poco. */
@EventBusSubscriber(modid = VoltajeDefensa.MOD_ID, value = Dist.CLIENT)
public class NocheCliente {

    private static float niebla = 0, nieblaAntes = 0, roja = 0, rojaAntes = 0, verde = 0, verdeAntes = 0;

    @SubscribeEvent
    public static void cadaTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        nieblaAntes = niebla;
        rojaAntes = roja;
        verdeAntes = verde;
        if (mc.level == null || mc.player == null) {
            niebla = roja = verde = 0;
            return;
        }
        Noche n = NucleoBlockEntity.nocheEn(mc.level, mc.player.blockPosition());
        niebla = Mth.clamp(niebla + (n == Noche.NIEBLA ? 0.01f : -0.01f), 0, 1);
        roja = Mth.clamp(roja + (n == Noche.LUNA_ROJA ? 0.01f : -0.01f), 0, 1);
        verde = Mth.clamp(verde + (n == Noche.OVNIS ? 0.01f : -0.01f), 0, 1);
    }

    @SubscribeEvent
    public static void fondo(ViewportEvent.RenderFog event) {
        float f = Mth.lerp((float) event.getPartialTick(), nieblaAntes, niebla);
        if (f <= 0 || event.getType() != FogType.NONE)
            return;
        f = 1 - (1 - f) * (1 - f);
        event.setNearPlaneDistance(Mth.lerp(f, event.getNearPlaneDistance(), 1));
        event.setFarPlaneDistance(Mth.lerp(f, event.getFarPlaneDistance(), 26));
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void color(ViewportEvent.ComputeFogColor event) {
        float pt = (float) event.getPartialTick(), f = Mth.lerp(pt, nieblaAntes, niebla) * 0.85f, r = Mth.lerp(pt, rojaAntes, roja) * 0.7f, v = Mth.lerp(pt, verdeAntes, verde) * 0.6f;
        if (f <= 0 && r <= 0 && v <= 0)
            return;
        // la niebla, gris azulada; con luna roja, el horizonte se tiñe, y con ovnis se pone verde
        float luz = 0.10f + 0.5f * Mth.clamp((event.getRed() + event.getGreen() + event.getBlue()) / 3, 0, 1);
        event.setRed(Mth.lerp(v, Mth.lerp(r, Mth.lerp(f, event.getRed(), luz * 0.95f), 0.32f), 0.03f));
        event.setGreen(Mth.lerp(v, Mth.lerp(r, Mth.lerp(f, event.getGreen(), luz), 0.03f), 0.24f));
        event.setBlue(Mth.lerp(v, Mth.lerp(r, Mth.lerp(f, event.getBlue(), luz * 1.12f), 0.03f), 0.11f));
    }

    /** Un resplandor rojo encima de la luna de siempre. */
    @SubscribeEvent
    public static void luna(RenderLevelStageEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_SKY || mc.level == null)
            return;
        float pt = event.getPartialTick().getGameTimeDeltaPartialTick(false), r = Mth.lerp(pt, rojaAntes, roja);
        if (r <= 0)
            return;
        PoseStack ms = new PoseStack();
        ms.mulPose(event.getModelViewMatrix());
        ms.mulPose(Axis.YP.rotationDegrees(-90));
        ms.mulPose(Axis.XP.rotationDegrees(mc.level.getTimeOfDay(pt) * 360));
        Matrix4f m = ms.last().pose();
        MultiBufferSource.BufferSource buffer = mc.renderBuffers().bufferSource();
        VertexConsumer vc = buffer.getBuffer(Luz.BRILLO);
        disco(vc, m, 95, 0.55f * r, 0.05f * r, 0.03f * r);
        disco(vc, m, 45, 0.9f * r, 0.12f * r, 0.06f * r);
        disco(vc, m, 26, 1f * r, 0.25f * r, 0.12f * r);
        buffer.endBatch(Luz.BRILLO);
    }

    private static void disco(VertexConsumer vc, Matrix4f m, float t, float r, float g, float b) {
        vc.addVertex(m, -t, -100, t).setUv(0, 0).setColor(r, g, b, 1f);
        vc.addVertex(m, t, -100, t).setUv(1, 0).setColor(r, g, b, 1f);
        vc.addVertex(m, t, -100, -t).setUv(1, 1).setColor(r, g, b, 1f);
        vc.addVertex(m, -t, -100, -t).setUv(0, 1).setColor(r, g, b, 1f);
    }
}
