package com.voltaje.client;

import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.voltaje.Voltaje;
import com.voltaje.VoltajeConfig;
import com.voltaje.item.ObjetoConEnergia;
import com.voltaje.item.VaritaItem;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

/** La vista previa de la varita de construcción: cajas azules donde se pondrían los bloques. */
@EventBusSubscriber(modid = Voltaje.MOD_ID, value = Dist.CLIENT)
public class VaritaCliente {

    @SubscribeEvent
    public static void dibujar(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS)
            return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || mc.player.isShiftKeyDown())
            return;
        ItemStack varita = mc.player.getItemInHand(InteractionHand.MAIN_HAND);
        if (!(varita.getItem() instanceof VaritaItem))
            return;
        if (!(mc.hitResult instanceof BlockHitResult golpe) || golpe.getType() != HitResult.Type.BLOCK)
            return;
        int max = VoltajeConfig.get(VoltajeConfig.VARITA_MAX);
        int fe = VoltajeConfig.get(VoltajeConfig.VARITA_FE);
        if (!mc.player.isCreative() && fe > 0)
            max = Math.min(max, ObjetoConEnergia.energia(varita) / fe);
        if (max <= 0)
            return;
        List<BlockPos> sitios = VaritaItem.posiciones(mc.level, golpe.getBlockPos(), golpe.getDirection(), VaritaItem.modo(varita), max);
        if (sitios.isEmpty())
            return;
        Vec3 cam = event.getCamera().getPosition();
        PoseStack ps = event.getPoseStack();
        ps.pushPose();
        ps.translate(-cam.x, -cam.y, -cam.z);
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        VertexConsumer vc = buffers.getBuffer(RenderType.lines());
        float pulso = 0.55f + 0.25f * (float) Math.sin(mc.level.getGameTime() * 0.25);
        for (BlockPos p : sitios)
            LevelRenderer.renderLineBox(ps, vc, new AABB(p).deflate(0.04), 0.35f, 0.8f, 1f, pulso);
        ps.popPose();
        buffers.endBatch(RenderType.lines());
    }
}
