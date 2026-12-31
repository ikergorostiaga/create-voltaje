package com.voltaje.feria.ponder;

import com.tterrag.registrate.util.entry.ItemProviderEntry;
import com.tterrag.registrate.util.entry.RegistryEntry;
import com.voltaje.feria.FeriaBlocks;
import com.voltaje.feria.FeriaItems;
import com.voltaje.feria.VoltajeFeria;

import net.createmod.ponder.api.registration.PonderPlugin;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/** Las escenas de ayuda de Feria (mantén la W sobre un objeto). Estructuras en assets/voltaje_feria/ponder/*.nbt */
public class FeriaPonderPlugin implements PonderPlugin {

    @Override
    public String getModId() {
        return VoltajeFeria.MOD_ID;
    }

    @Override
    public void registerScenes(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        PonderSceneRegistrationHelper<ItemProviderEntry<?, ?>> h = helper.withKeyFunction(RegistryEntry::getId);
        h.forComponents(FeriaBlocks.ESTACION, FeriaItems.TRAMO).addStoryBoard("montana", FeriaPonderScenes::montana);
        h.forComponents(FeriaBlocks.NORIA).addStoryBoard("noria", FeriaPonderScenes::noria);
        h.forComponents(FeriaBlocks.CHOQUE, FeriaBlocks.PISTA, FeriaItems.AUTO).addStoryBoard("choque", FeriaPonderScenes::choque);
        h.forComponents(FeriaBlocks.TAQUILLA, FeriaBlocks.ALGODON, FeriaBlocks.MARTILLO, FeriaBlocks.POSTE, FeriaItems.ALGODON, FeriaItems.GLOBO).addStoryBoard("parque", FeriaPonderScenes::parque);
        h.forComponents(FeriaBlocks.META, FeriaBlocks.ASFALTO, FeriaBlocks.PIANO, FeriaBlocks.LINEA_META, FeriaBlocks.PARRILLA, FeriaItems.BOLIDO).addStoryBoard("circuito", FeriaPonderScenes::circuito).addStoryBoard("carrera", FeriaPonderScenes::carrera);
        h.forComponents(FeriaBlocks.TALLER).addStoryBoard("taller", FeriaPonderScenes::taller);
    }
}
