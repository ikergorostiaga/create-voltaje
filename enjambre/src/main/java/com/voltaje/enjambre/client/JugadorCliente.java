package com.voltaje.enjambre.client;

import com.voltaje.enjambre.VoltajeEnjambre;
import com.voltaje.enjambre.llegada.CapsulaEntity;
import com.voltaje.enjambre.ser.Cuerpo;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import com.voltaje.enjambre.ser.Forma;
import com.mojang.blaze3d.vertex.PoseStack;

/** Un jugador alien: se esconde su cuerpo de siempre (la capa dibuja el de nanites) y se cambia de postura. */
@EventBusSubscriber(modid = VoltajeEnjambre.MOD_ID, value = Dist.CLIENT)
public final class JugadorCliente {

    private static boolean dentro = false;

    private static float rueda = 0;

    private JugadorCliente() {
    }

    /** El charco, en el suelo o pegado a la pared por la que sube. */
    static void charco(net.minecraft.world.entity.LivingEntity p, Cuerpo c, PoseStack ms, net.minecraft.client.renderer.MultiBufferSource b, int luz, float pt, float k) {
        ms.pushPose();
        if (!p.onGround())
            for (net.minecraft.core.Direction d : net.minecraft.core.Direction.Plane.HORIZONTAL)
                if (p.level().getBlockCollisions(p, p.getBoundingBox().expandTowards(d.getStepX() * 0.12, 0, d.getStepZ() * 0.12)).iterator().hasNext()) {
                    ms.translate(d.getStepX() * 0.34, 0.25, d.getStepZ() * 0.34);
                    // de pie sobre la pared: lo de arriba pasa a mirar hacia fuera
                    ms.mulPose(new org.joml.Quaternionf().rotationTo(0, 1, 0, -d.getStepX(), 0, -d.getStepZ()));
                    break;
                }
        CuerpoDibujo.Vista v = CuerpoDibujo.Vista.de(c, p, pt);
        CuerpoDibujo.charco(ms, b, luz, v, k, 1, net.minecraft.util.Mth.rotLerp(pt, p.yBodyRotO, p.yBodyRot) * net.minecraft.util.Mth.DEG_TO_RAD, (float) (p.getX() - p.xo), (float) (p.getZ() - p.zo));
        ms.popPose();
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void antes(RenderLivingEvent.Pre<?, ?> event) {
        dentro = false;
        if (!(event.getEntity() instanceof AbstractClientPlayer p) || !(event.getRenderer().getModel() instanceof PlayerModel<?> m))
            return;
        if (p.getVehicle() instanceof CapsulaEntity) {
            event.setCanceled(true);
            return;
        }
        Cuerpo c = Cuerpo.alien(p);
        if (c == null || p.isSpectator())
            return;
        float pt = event.getPartialTick(), k = net.minecraft.util.Mth.lerp(pt, c.charcoAntes, c.charco);
        PoseStack ms = event.getPoseStack();
        var b = event.getMultiBufferSource();
        int luz = event.getPackedLight();
        if (c.nucleo > 0) {
            double dx = p.getX() - p.xo, dz = p.getZ() - p.zo;
            rueda += (float) Math.sqrt(dx * dx + dz * dz) * 0.9f;
            CuerpoDibujo.nucleo(ms, b, luz, CuerpoDibujo.Vista.de(c, p, pt), rueda, p.getYRot() * net.minecraft.util.Mth.DEG_TO_RAD);
            event.setCanceled(true);
            return;
        }
        if (k > 0.02f) {
            charco(p, c, ms, b, luz, pt, k);
            if (k >= 0.98f) {
                event.setCanceled(true);
                return;
            }
        }
        Forma f = c.forma(p.level());
        if (f != null && Disfraz.dibujar(p, c, f, ms, b, luz, pt)) {
            event.setCanceled(true);
            return;
        }
        // mientras se derrite, el cuerpo se aplasta
        ms.pushPose();
        if (k > 0.02f)
            ms.scale(1 + 0.35f * k, 1 - 0.97f * k, 1 + 0.35f * k);
        m.setAllVisible(false);
        dentro = true;
        // con las manos ocupadas se queda la postura de siempre; si no, la suya
        if (m.rightArmPose == HumanoidModel.ArmPose.EMPTY && m.leftArmPose == HumanoidModel.ArmPose.EMPTY || c.golpe > 0) {
            m.rightArmPose = m.leftArmPose = Posturas.CUERPO.getValue();
            Posturas.pendiente = true;
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void despues(RenderLivingEvent.Post<?, ?> event) {
        if (!dentro)
            return;
        dentro = false;
        event.getPoseStack().popPose();
        if (event.getRenderer().getModel() instanceof PlayerModel<?> m)
            m.setAllVisible(true);
    }
}
