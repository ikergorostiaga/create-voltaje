package com.voltaje;

import com.simibubi.create.foundation.data.CreateRegistrate;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import com.voltaje.cable.CableEnergyHandler;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Clase principal del mod. NeoForge la crea al arrancar el juego.
 */
@Mod(Voltaje.MOD_ID)
public class Voltaje {

    public static final String MOD_ID = "voltaje";

    /** Registrate es la herramienta que usa Create para registrar bloques de forma cómoda. */
    public static final CreateRegistrate REGISTRATE = CreateRegistrate.create(MOD_ID)
            .defaultCreativeTab((ResourceKey<CreativeModeTab>) null);

    /** Pestaña propia del modo creativo con todos los bloques del mod. */
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = CREATIVE_TABS.register("voltaje",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.voltaje"))
                    .icon(() -> VoltajeBlocks.DINAMO.asStack())
                    .displayItems((params, output) -> {
                        output.accept(VoltajeBlocks.DINAMO.get());
                        output.accept(VoltajeBlocks.MOTOR_ELECTRICO.get());
                        output.accept(VoltajeBlocks.CABLE.get());
                        output.accept(VoltajeBlocks.CALENTADOR.get());
                        output.accept(VoltajeBlocks.BATERIA.get());
                        output.accept(VoltajeBlocks.MEDIDOR.get());
                        output.accept(VoltajeBlocks.HORNO.get());
                        output.accept(VoltajeBlocks.TESLA.get());
                    })
                    .build());

    public Voltaje(IEventBus modEventBus, ModContainer modContainer) {
        REGISTRATE.registerEventListeners(modEventBus);

        VoltajeBlocks.register();
        VoltajeBlockEntityTypes.register();
        CREATIVE_TABS.register(modEventBus);

        modContainer.registerConfig(ModConfig.Type.COMMON, VoltajeConfig.SPEC);
        modEventBus.addListener(this::registerCapabilities);
    }

    /** Dice a otros mods que el dínamo y el motor tienen una batería de FE. */
    private void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(
                Capabilities.EnergyStorage.BLOCK,
                VoltajeBlockEntityTypes.DINAMO.get(),
                (be, side) -> be.getEnergyStorage());
        event.registerBlockEntity(
                Capabilities.EnergyStorage.BLOCK,
                VoltajeBlockEntityTypes.MOTOR_ELECTRICO.get(),
                (be, side) -> be.getEnergyStorage());
        event.registerBlockEntity(
                Capabilities.EnergyStorage.BLOCK,
                VoltajeBlockEntityTypes.CALENTADOR.get(),
                (be, side) -> be.getEnergyStorage());
        event.registerBlockEntity(
                Capabilities.EnergyStorage.BLOCK,
                VoltajeBlockEntityTypes.BATERIA.get(),
                (be, side) -> be.getEnergyStorage(side));
        event.registerBlockEntity(
                Capabilities.EnergyStorage.BLOCK,
                VoltajeBlockEntityTypes.MEDIDOR.get(),
                (be, side) -> be.getEnergyStorage(side));
        event.registerBlockEntity(
                Capabilities.EnergyStorage.BLOCK,
                VoltajeBlockEntityTypes.HORNO.get(),
                (be, side) -> be.getEnergyStorage());
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                VoltajeBlockEntityTypes.HORNO.get(),
                (be, side) -> be.getItemHandler(side));
        event.registerBlockEntity(
                Capabilities.EnergyStorage.BLOCK,
                VoltajeBlockEntityTypes.TESLA.get(),
                (be, side) -> be.getEnergyStorage());
        // Los cables no tienen "block entity": la energía se reparte al momento.
        event.registerBlock(
                Capabilities.EnergyStorage.BLOCK,
                (level, pos, state, be, side) -> new CableEnergyHandler(level, pos, side),
                VoltajeBlocks.CABLE.get());
    }
}
