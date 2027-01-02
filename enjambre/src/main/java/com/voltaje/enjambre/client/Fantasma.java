package com.voltaje.enjambre.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.voltaje.enjambre.base.EdificioItem;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

import com.voltaje.enjambre.VoltajeEnjambre;

/** Con un edificio en la mano, se ve transparente donde va a crecer: del color del nido si se puede, y rojo si no. */
@EventBusSubscriber(modid = VoltajeEnjambre.MOD_ID, value = Dist.CLIENT)
public final class Fantasma {

    private Fantasma() {
    }

    /** Lo mismo que le manden, pero medio transparente y teñido. */
    private record Velo(VertexConsumer a, float r, float g, float b, int alfa) implements VertexConsumer {
        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            a.addVertex(x, y, z);
            return this;
        }

        @Override
        public VertexConsumer setColor(int rr, int gg, int bb, int aa) {
            a.setColor(Math.min(255, (int) (rr * r)), Math.min(255, (int) (gg * g)), Math.min(255, (int) (bb * b)), alfa);
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            a.setUv(u, v);
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            a.setUv1(u, v);
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            a.setUv2(u, v);
            return this;
        }

        @Override
        public VertexConsumer setNormal(float x, float y, float z) {
            a.setNormal(x, y, z);
            return this;
        }
    }

    @SubscribeEvent
    public static void dibujar(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_BLOCK_ENTITIES)
            return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || !(mc.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK)
            return;
        ItemStack s = mc.player.getMainHandItem().getItem() instanceof EdificioItem ? mc.player.getMainHandItem() : mc.player.getOffhandItem();
        if (!(s.getItem() instanceof EdificioItem i))
            return;
        BlockPlaceContext c = new BlockPlaceContext(mc.player, s == mc.player.getMainHandItem() ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND, s, hit);
        BlockPos q = c.getClickedPos();
        boolean si = c.canPlace() && EdificioItem.vale(mc.level, q);
        var ojo = event.getCamera().getPosition();
        PoseStack ms = event.getPoseStack();
        MultiBufferSource.BufferSource b = mc.renderBuffers().bufferSource();
        RenderType tipo = RenderType.entityTranslucent(Celulas.TEXTURA);
        float t = mc.level.getGameTime() % 24000 + event.getPartialTick().getGameTimeDeltaPartialTick(false);
        ms.pushPose();
        ms.translate(q.getX() + 0.5 - ojo.x, q.getY() - ojo.y, q.getZ() + 0.5 - ojo.z);
        Obras.Obra o = EdificioRenderer.obra(t, 1, si ? EdificioObjeto.color() : 0xFF4A3A);
        EdificioObjeto.tinte(i.que(), o);
        o.trabaja = 0.4f;
        EdificioRenderer.cuerpo(i.que(), new Velo(b.getBuffer(tipo), si ? 0.9f : 1.5f, si ? 1.3f : 0.55f, si ? 1.4f : 0.5f, 120), ms, LightTexture.FULL_BRIGHT, o);
        o.cuantas = 0;
        b.endBatch(tipo);
        ms.popPose();
    }
}
