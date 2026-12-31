package com.voltaje.planeta.centro;

import com.voltaje.planeta.VoltajePlaneta;

import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/** Dentro de la Tuneladora no entran ni la lava ni las piedras, y los golpes llegan a la mitad. */
@EventBusSubscriber(modid = VoltajePlaneta.MOD_ID)
public final class CabinaEventos {

    private CabinaEventos() {
    }

    @SubscribeEvent
    public static void alHerir(LivingIncomingDamageEvent event) {
        DamageSource s = event.getSource();
        if (!(event.getEntity().getVehicle() instanceof TuneladoraEntity) || s.is(DamageTypeTags.BYPASSES_INVULNERABILITY))
            return;
        if (s.is(DamageTypeTags.IS_FIRE) || s.is(DamageTypeTags.IS_FALL) || s.is(DamageTypeTags.IS_DROWNING) || s.is(DamageTypes.IN_WALL) || s.is(DamageTypes.CRAMMING) || s.is(DamageTypeTags.DAMAGES_HELMET))
            event.setCanceled(true);
        else
            event.setAmount(event.getAmount() * 0.5f);
    }
}
