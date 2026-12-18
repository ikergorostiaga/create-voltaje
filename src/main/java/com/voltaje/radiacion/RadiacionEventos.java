package com.voltaje.radiacion;

import com.voltaje.Voltaje;
import com.voltaje.VoltajeConfig;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Cada dos segundos mira cuánta radiación le llega a cada jugador y, si es mucha, le hace daño. */
@EventBusSubscriber(modid = Voltaje.MOD_ID)
public class RadiacionEventos {

    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post event) {
        Player p = event.getEntity();
        if (p.level().isClientSide || p.tickCount % 40 != 0 || p.isCreative() || p.isSpectator())
            return;
        if (!VoltajeConfig.get(VoltajeConfig.RADIACION_ACTIVA))
            return;
        float r = Radiacion.recibida(p);
        if (r >= Radiacion.ALTA)
            p.addEffect(new MobEffectInstance(MobEffects.WITHER, 60, 1));
        else if (r >= Radiacion.MEDIA)
            p.addEffect(new MobEffectInstance(MobEffects.POISON, 60, 0));
        else if (r >= Radiacion.BAJA)
            p.addEffect(new MobEffectInstance(MobEffects.HUNGER, 60, 0));
    }
}
