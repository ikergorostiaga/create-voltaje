package com.voltaje.sonido;

import java.util.function.Supplier;

import com.voltaje.Voltaje;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Los sonidos propios del mod (v0.15). Los .ogg están en assets/voltaje/sounds y se hacen con
 * herramientas/sonidos/sonidos.py; la lista con sus subtítulos está en assets/voltaje/sounds.json.
 */
public class VoltajeSonidos {

    public static final DeferredRegister<SoundEvent> SONIDOS = DeferredRegister.create(Registries.SOUND_EVENT, Voltaje.MOD_ID);

    public static final DeferredHolder<SoundEvent, SoundEvent> MOTOR = reg("motor_zumbido");
    public static final DeferredHolder<SoundEvent, SoundEvent> BATERIA = reg("bateria_zumbido");
    public static final DeferredHolder<SoundEvent, SoundEvent> CHISPAZO = reg("tesla_chispazo");
    public static final DeferredHolder<SoundEvent, SoundEvent> REACTOR = reg("reactor_rugido");
    public static final DeferredHolder<SoundEvent, SoundEvent> REFINERIA = reg("refineria");
    public static final DeferredHolder<SoundEvent, SoundEvent> GEIGER = reg("geiger");
    public static final DeferredHolder<SoundEvent, SoundEvent> COHETE = reg("cohete");
    public static final DeferredHolder<SoundEvent, SoundEvent> CUENTA_ATRAS = reg("cuenta_atras");
    public static final DeferredHolder<SoundEvent, SoundEvent> RAILGUN_CARGA = reg("railgun_carga");
    public static final DeferredHolder<SoundEvent, SoundEvent> RAILGUN_DISPARO = reg("railgun_disparo");
    public static final DeferredHolder<SoundEvent, SoundEvent> COCHE = reg("coche");
    public static final DeferredHolder<SoundEvent, SoundEvent> AVIONETA = reg("avioneta");
    public static final DeferredHolder<SoundEvent, SoundEvent> ALARMA = reg("alarma");
    public static final DeferredHolder<SoundEvent, SoundEvent> SUPERORDENADOR = reg("superordenador");
    public static final DeferredHolder<SoundEvent, SoundEvent> IMPRESORA = reg("impresora");
    public static final DeferredHolder<SoundEvent, SoundEvent> VARITA = reg("varita");

    // v0.20
    public static final DeferredHolder<SoundEvent, SoundEvent> TUBO_SALIDA = reg("tubo_salida");
    public static final DeferredHolder<SoundEvent, SoundEvent> TUBO_LLEGADA = reg("tubo_llegada");
    public static final DeferredHolder<SoundEvent, SoundEvent> TUBO_VIENTO = reg("tubo_viento");

    // v0.23
    public static final DeferredHolder<SoundEvent, SoundEvent> ARGOS = reg("argos");
    public static final DeferredHolder<SoundEvent, SoundEvent> ARGOS_PASO = reg("argos_paso");
    public static final DeferredHolder<SoundEvent, SoundEvent> ARGOS_RAYO = reg("argos_rayo");
    public static final DeferredHolder<SoundEvent, SoundEvent> RODADOR = reg("rodador");

    private static DeferredHolder<SoundEvent, SoundEvent> reg(String nombre) {
        return SONIDOS.register(nombre,
                () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, nombre)));
    }

    /**
     * Para las máquinas que suenan mientras trabajan: hace sonar el sonido una vez cada {@code cada} ticks
     * (cada bloque en un momento distinto, para que no suenen todos a la vez). Solo en el servidor.
     */
    public static void cada(Level level, BlockPos pos, Supplier<SoundEvent> sonido, int cada, float volumen, float tono) {
        if (level == null || level.isClientSide)
            return;
        if (level.getGameTime() % cada == Math.floorMod(pos.asLong(), cada))
            level.playSound(null, pos, sonido.get(), SoundSource.BLOCKS, volumen, tono);
    }

    public static void una(Level level, BlockPos pos, Supplier<SoundEvent> sonido, float volumen, float tono) {
        if (level != null && !level.isClientSide)
            level.playSound(null, pos, sonido.get(), SoundSource.BLOCKS, volumen, tono);
    }
}
