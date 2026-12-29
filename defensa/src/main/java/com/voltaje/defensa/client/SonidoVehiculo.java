package com.voltaje.defensa.client;

import java.util.Map;
import java.util.WeakHashMap;

import com.voltaje.defensa.DefensaRegistro;
import com.voltaje.defensa.VoltajeDefensa;
import com.voltaje.defensa.mar.BarcoGuerraEntity;
import com.voltaje.defensa.ovni.PlatilloEntity;
import com.voltaje.defensa.vehiculo.HelicopteroEntity;
import com.voltaje.defensa.vehiculo.SubmarinoEntity;
import com.voltaje.defensa.vehiculo.VehiculoBlindado;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** El ruido seguido de los motores: sube y baja con la potencia del rotor o con la velocidad de la hélice. */
public class SonidoVehiculo extends AbstractTickableSoundInstance {

    private final VehiculoBlindado v;

    private SonidoVehiculo(VehiculoBlindado v) {
        super((v instanceof HelicopteroEntity ? DefensaRegistro.SON_HELICOPTERO : v instanceof PlatilloEntity ? DefensaRegistro.SON_PLATILLO : v instanceof BarcoGuerraEntity ? DefensaRegistro.SON_BARCO : DefensaRegistro.SON_SUBMARINO).get(), SoundSource.PLAYERS, SoundInstance.createUnseededRandom());
        this.v = v;
        looping = true;
        delay = 0;
        volume = 0.01f;
        x = v.getX();
        y = v.getY();
        z = v.getZ();
    }

    /** De 0 a 1: cuánto suena su motor ahora mismo. */
    private static float fuerza(VehiculoBlindado v) {
        if (v instanceof HelicopteroEntity h)
            return h.potencia;
        if (v instanceof PlatilloEntity p)
            return p.isVehicle() && p.getEnergia() > 0 ? 0.55f + 0.45f * Math.min(1, (Math.abs(p.inclinaX) + Math.abs(p.inclinaZ)) / 18) : 0;
        if (v instanceof BarcoGuerraEntity b)
            return b.isVehicle() && b.getEnergia() > 0 && !b.averiado() ? Math.min(1, 0.4f + b.estela.rapidez * 1.3f) : Math.min(1, b.estela.rapidez * 1.5f);
        if (v instanceof SubmarinoEntity s)
            return s.isVehicle() && s.getEnergia() > 0 && s.isInWater() ? Math.min(1, 0.35f + Math.abs(s.helice - s.heliceAntes) / 60) : 0;
        return 0;
    }

    @Override
    public boolean canStartSilent() {
        return true;
    }

    @Override
    public void tick() {
        float f = v.isRemoved() ? 0 : fuerza(v);
        if (f <= 0.02f) {
            stop();
            return;
        }
        x = v.getX();
        y = v.getY();
        z = v.getZ();
        boolean heli = v instanceof HelicopteroEntity;
        volume += ((heli ? 2.6f : v instanceof PlatilloEntity ? 0.9f : v instanceof BarcoGuerraEntity ? 1.8f : 0.7f) * f - volume) * 0.2f;
        pitch = heli ? Mth.lerp(f, 0.45f, 1f) : 0.7f + 0.5f * f;
    }

    @EventBusSubscriber(modid = VoltajeDefensa.MOD_ID, value = Dist.CLIENT)
    public static class Escucha {

        private static final Map<Entity, SonidoVehiculo> SONANDO = new WeakHashMap<>();

        @SubscribeEvent
        public static void tick(ClientTickEvent.Post event) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.level == null || mc.isPaused() || mc.level.getGameTime() % 5 != 0)
                return;
            for (Entity e : mc.level.entitiesForRendering())
                if (e instanceof VehiculoBlindado v && fuerza(v) > 0.05f) {
                    SonidoVehiculo s = SONANDO.get(v);
                    if (s == null || s.isStopped() || !mc.getSoundManager().isActive(s)) {
                        s = new SonidoVehiculo(v);
                        SONANDO.put(v, s);
                        mc.getSoundManager().play(s);
                    }
                }
        }
    }
}
