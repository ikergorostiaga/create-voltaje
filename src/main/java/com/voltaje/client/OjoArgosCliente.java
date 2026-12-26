package com.voltaje.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.voltaje.Voltaje;
import com.voltaje.central.OjoArgosItem;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

/** El láser del Ojo de Argos, el de cada jugador que lo esté usando. */
@EventBusSubscriber(modid = Voltaje.MOD_ID, value = Dist.CLIENT)
public final class OjoArgosCliente {

    private OjoArgosCliente() {
    }

    @SubscribeEvent
    public static void dibujar(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS)
            return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null)
            return;
        float pt = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        Vec3 cam = event.getCamera().getPosition();
        MultiBufferSource.BufferSource buffer = mc.renderBuffers().bufferSource();
        boolean alguno = false;
        for (Player p : mc.level.players()) {
            if (!p.isUsingItem() || !(p.getUseItem().getItem() instanceof OjoArgosItem) || p.distanceToSqr(cam) > 96 * 96)
                continue;
            float lleva = p.getTicksUsingItem() + pt, carga = Mth.clamp(lleva / OjoArgosItem.CALIENTA, 0, 1);
            boolean derecha = p.getUsedItemHand() == InteractionHand.MAIN_HAND == (p.getMainArm() == HumanoidArm.RIGHT), yo = p == mc.player && mc.options.getCameraType().isFirstPerson();
            Vec3 mira = p.getViewVector(pt), lado = mira.cross(new Vec3(0, 1, 0));
            lado = lado.lengthSqr() < 1e-4 ? new Vec3(1, 0, 0) : lado.normalize();
            Vec3 a = p.getEyePosition(pt).add(mira.scale(yo ? 0.75 : 0.9)).add(lado.scale((derecha ? 1 : -1) * (yo ? 0.24 : 0.32))).add(0, yo ? -0.2 : -0.32, 0);
            Vec3 b = OjoArgosItem.fin(p, pt);
            PoseStack ms = event.getPoseStack();
            ms.pushPose();
            ms.translate(-cam.x, -cam.y, -cam.z);
            var m = ms.last().pose();
            float late = 1 + 0.15f * Mth.sin(lleva * 2.1f);
            if (carga >= 1) {
                var vc = buffer.getBuffer(RenderType.lightning());
                Efectos.rayo(vc, m, a, b, 0.085f * late, 1f, 0.22f, 0.05f, 0.24f);
                Efectos.rayo(vc, m, a, b, 0.045f * late, 1f, 0.45f, 0.1f, 0.5f);
                Efectos.rayo(vc, m, a, b, 0.018f, 1f, 0.92f, 0.8f, 0.95f);
            }
            var br = buffer.getBuffer(Brillo.TIPO);
            Brillo.cruz(br, m, a, 0.16f * carga * late, 1f, 0.4f, 0.12f, 0.8f);
            if (carga >= 1) {
                Brillo.cruz(br, m, b, 0.7f * late, 1f, 0.35f, 0.1f, 0.9f);
                Brillo.cruz(br, m, b, 0.26f * late, 1f, 0.9f, 0.7f, 1f);
            }
            ms.popPose();
            alguno = true;
        }
        if (alguno) {
            buffer.endBatch(RenderType.lightning());
            buffer.endBatch(Brillo.TIPO);
        }
    }
}
