package com.voltaje;

import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.tterrag.registrate.util.entry.RegistryEntry;
import com.voltaje.display.EnergiaDisplaySource;
import com.voltaje.display.FlujoDisplaySource;

/** Fuentes para el Display Link de Create (pantallas, letreros, tubos nixie...). */
public class VoltajeDisplay {

    public static final RegistryEntry<DisplaySource, EnergiaDisplaySource> ENERGIA =
            Voltaje.REGISTRATE.displaySource("energia", EnergiaDisplaySource::new).register();

    public static final RegistryEntry<DisplaySource, FlujoDisplaySource> FLUJO =
            Voltaje.REGISTRATE.displaySource("flujo", FlujoDisplaySource::new).register();

    /** Une cada máquina con lo que puede mostrar. Se llama cuando ya está todo registrado. */
    public static void enlazar() {
        DisplaySource.BY_BLOCK_ENTITY.add(VoltajeBlockEntityTypes.BATERIA.get(), ENERGIA.get());
        DisplaySource.BY_BLOCK_ENTITY.add(VoltajeBlockEntityTypes.GENERADOR.get(), ENERGIA.get());
        DisplaySource.BY_BLOCK_ENTITY.add(VoltajeBlockEntityTypes.GEOTERMICO.get(), ENERGIA.get());
        DisplaySource.BY_BLOCK_ENTITY.add(VoltajeBlockEntityTypes.PARARRAYOS.get(), ENERGIA.get());
        DisplaySource.BY_BLOCK_ENTITY.add(VoltajeBlockEntityTypes.DINAMO.get(), ENERGIA.get());
        DisplaySource.BY_BLOCK_ENTITY.add(VoltajeBlockEntityTypes.MOTOR_ELECTRICO.get(), ENERGIA.get());
        DisplaySource.BY_BLOCK_ENTITY.add(VoltajeBlockEntityTypes.MOTOR_POTENTE.get(), ENERGIA.get());
        DisplaySource.BY_BLOCK_ENTITY.add(VoltajeBlockEntityTypes.MEDIDOR.get(), FLUJO.get());
    }

    public static void register() {
    }
}
