package com.voltaje.enjambre.ponder;

import com.tterrag.registrate.util.entry.ItemProviderEntry;
import com.tterrag.registrate.util.entry.RegistryEntry;
import com.voltaje.enjambre.EnjambreBlocks;
import com.voltaje.enjambre.EnjambreItems;
import com.voltaje.enjambre.VoltajeEnjambre;

import net.createmod.ponder.api.registration.PonderPlugin;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/** Las escenas de ayuda de Enjambre (mantén la W sobre un objeto). Estructuras en assets/voltaje_enjambre/ponder/*.nbt */
public class EnjambrePonderPlugin implements PonderPlugin {

    @Override
    public String getModId() {
        return VoltajeEnjambre.MOD_ID;
    }

    @Override
    public void registerScenes(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        PonderSceneRegistrationHelper<ItemProviderEntry<?, ?>> h = helper.withKeyFunction(RegistryEntry::getId);
        h.forComponents(EnjambreItems.SEMILLA, EnjambreBlocks.CAPSULA).addStoryBoard("despertar", EnjambrePonderScenes::despertar);
        h.forComponents(EnjambreItems.SEMILLA, EnjambreItems.NANITES, EnjambreBlocks.ALEACION).addStoryBoard("absorber", EnjambrePonderScenes::absorber);
        h.forComponents(EnjambreItems.SEMILLA, EnjambreItems.NANITES, EnjambreBlocks.ALEACION).addStoryBoard("ataques", EnjambrePonderScenes::ataques);
        h.forComponents(EnjambreItems.SEMILLA, EnjambreItems.NANITES, EnjambreBlocks.ALEACION).addStoryBoard("formas", EnjambrePonderScenes::formas);
        h.forComponents(EnjambreItems.SEMILLA, EnjambreItems.NANITES, EnjambreBlocks.ALEACION).addStoryBoard("nube", EnjambrePonderScenes::nube);
        h.forComponents(EnjambreItems.SEMILLA, EnjambreItems.NANITES, EnjambreBlocks.NIDO).addStoryBoard("crias", EnjambrePonderScenes::crias);
        h.forComponents(EnjambreItems.SEMILLA, EnjambreBlocks.NIDO, EnjambreItems.NUCLEO_REINA).addStoryBoard("nido", EnjambrePonderScenes::nido);
        h.forComponents(EnjambreBlocks.NIDO, EnjambreBlocks.MANTO, EnjambreItems.NANITES, EnjambreBlocks.EXTRACTOR, EnjambreBlocks.MANANTIAL, EnjambreBlocks.FABRICA).addStoryBoard("base", EnjambrePonderScenes::base);
        h.forComponents(EnjambreBlocks.FABRICA, EnjambreBlocks.NIDO).addStoryBoard("fabrica", EnjambrePonderScenes::fabrica);
        h.forComponents(EnjambreBlocks.HORMIGUERO, EnjambreItems.FEROMONA, EnjambreBlocks.ESTOMAGO, EnjambreBlocks.NIDO).addStoryBoard("hormigas", EnjambrePonderScenes::hormigas);
        h.forComponents(EnjambreBlocks.MURO, EnjambreBlocks.PUERTA, EnjambreBlocks.TENTACULO, EnjambreBlocks.ESCUPIDOR, EnjambreBlocks.NIDO).addStoryBoard("defensas", EnjambrePonderScenes::defensas);
        h.forComponents(EnjambreItems.SEMILLA, EnjambreItems.MODULO).addStoryBoard("cazadores", EnjambrePonderScenes::cazadores);
        h.forComponents(EnjambreItems.SEMILLA, EnjambreItems.NUCLEO_REINA, EnjambreBlocks.CORAZON, EnjambreBlocks.COSTRA, EnjambreBlocks.VENA).addStoryBoard("reina", EnjambrePonderScenes::reina);
        h.forComponents(EnjambreBlocks.TRONO, EnjambreBlocks.NIDO, EnjambreItems.NUCLEO_REINA).addStoryBoard("trono", EnjambrePonderScenes::trono);
        h.forComponents(EnjambreBlocks.MEMBRANA, EnjambreBlocks.MURO, EnjambreBlocks.NIDO).addStoryBoard("gigante", EnjambrePonderScenes::gigante);
        h.forComponents(EnjambreBlocks.BROTE, EnjambreBlocks.CORAZON, EnjambreBlocks.NIDO).addStoryBoard("guerra", EnjambrePonderScenes::guerra);
        h.forComponents(EnjambreBlocks.NIDO).addStoryBoard("andante", EnjambrePonderScenes::andante);
    }
}
