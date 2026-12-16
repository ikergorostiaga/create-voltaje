package com.voltaje.ponder;

import com.tterrag.registrate.util.entry.ItemProviderEntry;
import com.tterrag.registrate.util.entry.RegistryEntry;
import com.voltaje.Voltaje;
import com.voltaje.VoltajeBlocks;

import net.createmod.ponder.api.registration.PonderPlugin;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/**
 * Registra las escenas de ayuda (Ponder): mantén la W sobre un bloque de Voltaje para verlas.
 * Las estructuras de cada escena están en assets/voltaje/ponder/*.nbt
 * y los textos en los archivos de idioma (voltaje.ponder.*).
 */
public class VoltajePonderPlugin implements PonderPlugin {

    @Override
    public String getModId() {
        return Voltaje.MOD_ID;
    }

    @Override
    public void registerScenes(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        PonderSceneRegistrationHelper<ItemProviderEntry<?, ?>> h = helper.withKeyFunction(RegistryEntry::getId);

        h.forComponents(VoltajeBlocks.DINAMO, VoltajeBlocks.CABLE)
                .addStoryBoard("dinamo", VoltajePonderScenes::dinamo);
        h.forComponents(VoltajeBlocks.MOTOR_ELECTRICO)
                .addStoryBoard("motor_electrico", VoltajePonderScenes::motor);
        h.forComponents(VoltajeBlocks.CALENTADOR)
                .addStoryBoard("calentador", VoltajePonderScenes::calentador);
        h.forComponents(VoltajeBlocks.BATERIA, VoltajeBlocks.MEDIDOR)
                .addStoryBoard("red", VoltajePonderScenes::bateriaYMedidor);
        h.forComponents(VoltajeBlocks.HORNO)
                .addStoryBoard("red", VoltajePonderScenes::horno);
        h.forComponents(VoltajeBlocks.TESLA)
                .addStoryBoard("bobina_tesla", VoltajePonderScenes::tesla);
    }
}
