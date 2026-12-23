package com.voltaje.defensa.client;

import com.voltaje.defensa.VoltajeDefensa;
import com.voltaje.defensa.torreta.AsientoTorretaEntity;
import com.voltaje.defensa.torreta.DisparoPayload;

import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** Sentado en la torreta tripulada, los clics disparan (y no rompen ni usan nada). */
@EventBusSubscriber(modid = VoltajeDefensa.MOD_ID, value = Dist.CLIENT)
public class TripuladaCliente {

    /** Hay que soltar el botón con el que se ha sentado antes de poder disparar. */
    private static boolean listo = false;

    private static boolean sentado() {
        Minecraft mc = Minecraft.getInstance();
        return mc.player != null && mc.player.getVehicle() instanceof AsientoTorretaEntity;
    }

    @SubscribeEvent
    public static void alHacerClic(InputEvent.InteractionKeyMappingTriggered event) {
        if (sentado() && (event.isAttack() || event.isUseItem())) {
            event.setSwingHand(false);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        if (!sentado()) {
            listo = false;
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        boolean apretado = mc.screen == null && (mc.options.keyAttack.isDown() || mc.options.keyUse.isDown());
        if (!apretado)
            listo = true;
        else if (listo)
            PacketDistributor.sendToServer(DisparoPayload.UNICO);
    }
}
