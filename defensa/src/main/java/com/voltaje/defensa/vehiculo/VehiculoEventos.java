package com.voltaje.defensa.vehiculo;

import com.voltaje.defensa.VoltajeDefensa;

import net.minecraft.tags.DamageTypeTags;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/** Los golpes al que va dentro de un mecha o un tanque se los lleva el blindaje. */
@EventBusSubscriber(modid = VoltajeDefensa.MOD_ID)
public class VehiculoEventos {

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void alRecibirDano(LivingIncomingDamageEvent event) {
        if (event.getEntity().level().isClientSide || !(event.getEntity().getVehicle() instanceof VehiculoBlindado v) || v.averiado()
                || event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY) || event.getSource().is(DamageTypeTags.IS_DROWNING))
            return;
        event.setCanceled(true);
        v.danar(event.getAmount());
    }
}
