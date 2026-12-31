package com.voltaje.planeta.ponder;

import com.tterrag.registrate.util.entry.ItemProviderEntry;
import com.tterrag.registrate.util.entry.RegistryEntry;
import com.voltaje.planeta.PlanetaBlocks;
import com.voltaje.planeta.PlanetaItems;
import com.voltaje.planeta.VoltajePlaneta;

import net.createmod.ponder.api.registration.PonderPlugin;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/** Las escenas de ayuda de Planeta (mantén la W sobre un objeto). Estructuras en assets/voltaje_planeta/ponder/*.nbt */
public class PlanetaPonderPlugin implements PonderPlugin {

    @Override
    public String getModId() {
        return VoltajePlaneta.MOD_ID;
    }

    @Override
    public void registerScenes(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        PonderSceneRegistrationHelper<ItemProviderEntry<?, ?>> h = helper.withKeyFunction(RegistryEntry::getId);
        h.forComponents(PlanetaBlocks.ESTACION, PlanetaBlocks.SISMOGRAFO)
                .addStoryBoard("alertas", PlanetaPonderScenes::alertas);
        h.forComponents(PlanetaItems.SONDA, PlanetaItems.DATOS, PlanetaItems.TORNADO)
                .addStoryBoard("cazatornados", PlanetaPonderScenes::cazatornados);
        h.forComponents(PlanetaBlocks.ESTABILIZADOR, PlanetaBlocks.HORMIGON, PlanetaBlocks.ESCALERAS, PlanetaBlocks.LOSA)
                .addStoryBoard("refugio", PlanetaPonderScenes::refugio);
        h.forComponents(PlanetaBlocks.GENERADOR, PlanetaItems.CRISTAL, PlanetaBlocks.CUMULO)
                .addStoryBoard("generador_desastres", PlanetaPonderScenes::generador);
        h.forComponents(PlanetaItems.TUNELADORA, PlanetaItems.BROCA, PlanetaItems.CARBONADO)
                .addStoryBoard("tuneladora", CentroPonderScenes::tuneladora);
        h.forComponents(PlanetaItems.TUNELADORA, PlanetaBlocks.ROCA, PlanetaBlocks.MUSGO)
                .addStoryBoard("centro_tierra", CentroPonderScenes::centro);
        h.forComponents(PlanetaBlocks.CAPULLO, PlanetaItems.AGUIJON, PlanetaItems.GUANTE)
                .addStoryBoard("escorpion", CentroPonderScenes::escorpion);
    }
}
