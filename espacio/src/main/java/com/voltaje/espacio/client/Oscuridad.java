package com.voltaje.espacio.client;

import com.voltaje.espacio.VoltajeEspacio;
import com.voltaje.espacio.asteroides.Asteroides;
import com.voltaje.espacio.europa.Europa;
import com.voltaje.espacio.luna.Luna;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.material.FogType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ViewportEvent;

/**
 * Lo negro que se ve lo que está lejos. En los mundos sin aire el cielo es negro siempre, aunque la visión nocturna de Minecraft lo quiera
 * pintar de azul. Y el agua de Europa: azul debajo del hielo y casi negra en el fondo. Minecraft la aclara cuanto más rato llevas buceando; ahí abajo
 * no hay sol.
 */
@EventBusSubscriber(modid = VoltajeEspacio.MOD_ID, value = Dist.CLIENT)
public final class Oscuridad {

    private Oscuridad() {
    }

    @SubscribeEvent
    public static void color(ViewportEvent.ComputeFogColor event) {
        Minecraft mc = Minecraft.getInstance();
        FogType donde = event.getCamera().getFluidInCamera();
        if (donde == FogType.NONE && (Europa.es(mc.level) || Luna.es(mc.level) || Asteroides.es(mc.level)) && mc.player != null && mc.player.hasEffect(MobEffects.NIGHT_VISION)) {
            event.setRed(0.004f);
            event.setGreen(0.006f);
            event.setBlue(0.012f);
        }
        if (donde != FogType.WATER || !Europa.es(mc.level))
            return;
        float hondo = (float) Mth.clamp(Europa.hondura(mc.level, event.getCamera().getPosition().y) / 85, 0, 1), k = 1;
        // con el visor o en el batiscafo se ve más lejos
        if (mc.player != null && mc.player.hasEffect(MobEffects.NIGHT_VISION))
            k = 1.5f;
        event.setRed(Mth.lerp(hondo, 0.020f, 0.006f) * k);
        event.setGreen(Mth.lerp(hondo, 0.170f, 0.036f) * k);
        event.setBlue(Mth.lerp(hondo, 0.300f, 0.082f) * k);
    }
}
