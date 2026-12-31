package com.voltaje.cocina.ponder;

import com.tterrag.registrate.util.entry.ItemProviderEntry;
import com.tterrag.registrate.util.entry.RegistryEntry;
import com.voltaje.cocina.CocinaBlocks;
import com.voltaje.cocina.CocinaItems;
import com.voltaje.cocina.VoltajeCocina;

import net.createmod.ponder.api.registration.PonderPlugin;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/** Las escenas de ayuda de Cocina (mantén la W sobre un objeto). Estructuras en assets/voltaje_cocina/ponder/*.nbt */
public class CocinaPonderPlugin implements PonderPlugin {

    @Override
    public String getModId() {
        return VoltajeCocina.MOD_ID;
    }

    @Override
    public void registerScenes(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        PonderSceneRegistrationHelper<ItemProviderEntry<?, ?>> h = helper.withKeyFunction(RegistryEntry::getId);
        h.forComponents(CocinaBlocks.ENCIMERA, CocinaItems.CUCHILLO, CocinaItems.PLATO, CocinaItems.RECETARIO).addStoryBoard("encimera", CocinaPonderScenes::encimera);
        h.forComponents(CocinaBlocks.COCINA, CocinaBlocks.FREIDORA, CocinaBlocks.HORNO, CocinaItems.SARTEN, CocinaItems.OLLA, CocinaItems.RECETARIO).addStoryBoard("fuego", CocinaPonderScenes::fuego);
        h.forComponents(CocinaBlocks.CAJA, CocinaBlocks.MESA, CocinaBlocks.SILLA, CocinaBlocks.PANTALLA).addStoryBoard("restaurante", CocinaPonderScenes::restaurante);
        h.forComponents(CocinaBlocks.PASE, CocinaBlocks.CHEF, CocinaItems.CAMARERO).addStoryBoard("robots", CocinaPonderScenes::robots);
    }
}
