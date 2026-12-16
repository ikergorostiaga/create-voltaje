package com.voltaje;

import com.simibubi.create.foundation.data.CreateRegistrate;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

/**
 * Clase principal del mod. NeoForge la crea al arrancar el juego.
 */
@Mod(Voltaje.MOD_ID)
public class Voltaje {

    public static final String MOD_ID = "voltaje";

    /** Registrate es la herramienta que usa Create para registrar bloques de forma cómoda. */
    public static final CreateRegistrate REGISTRATE = CreateRegistrate.create(MOD_ID)
            .defaultCreativeTab((ResourceKey<CreativeModeTab>) null);

    public Voltaje(IEventBus modEventBus, ModContainer modContainer) {
        REGISTRATE.registerEventListeners(modEventBus);

        VoltajeBlocks.register();
        VoltajeBlockEntityTypes.register();

        modEventBus.addListener(this::registerCapabilities);
        modEventBus.addListener(this::addToCreativeTabs);
    }

    /** Dice a otros mods que el dínamo tiene una batería de FE que pueden leer. */
    private void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(
                Capabilities.EnergyStorage.BLOCK,
                VoltajeBlockEntityTypes.DINAMO.get(),
                (be, side) -> be.getEnergyStorage());
    }

    /** Pone el dínamo en la pestaña "Bloques funcionales" del modo creativo. */
    private void addToCreativeTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
            event.accept(VoltajeBlocks.DINAMO.get());
        }
    }
}
