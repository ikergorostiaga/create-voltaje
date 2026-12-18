package com.voltaje.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.voltaje.Voltaje;
import com.voltaje.mochila.AbrirMochilaPayload;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** La tecla para abrir la mochila (B por defecto; se cambia en Opciones > Controles). */
@EventBusSubscriber(modid = Voltaje.MOD_ID, value = Dist.CLIENT)
public class MochilaTecla {

    public static final KeyMapping TECLA = new KeyMapping("key.voltaje.mochila", InputConstants.KEY_B, "key.categories.voltaje");

    @SubscribeEvent
    public static void alTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        while (TECLA.consumeClick())
            if (mc.player != null && mc.screen == null)
                PacketDistributor.sendToServer(new AbrirMochilaPayload());
    }
}
