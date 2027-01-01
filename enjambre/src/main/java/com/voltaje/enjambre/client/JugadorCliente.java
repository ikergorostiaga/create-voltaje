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

/** Un jugador alien: se esconde su cuerpo de siempre (la capa dibuja el de nanites) y se cambia de postura. */
@EventBusSubscriber(modid = VoltajeEnjambre.MOD_ID, value = Dist.CLIENT)
public final class JugadorCliente {

    private static boolean dentro = false;

    private JugadorCliente() {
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
        if (event.getRenderer().getModel() instanceof PlayerModel<?> m)
            m.setAllVisible(true);
    }
}
