package com.voltaje.jurasico.ponder;

import java.util.ArrayList;
import java.util.List;

import com.tterrag.registrate.util.entry.ItemProviderEntry;
import com.tterrag.registrate.util.entry.RegistryEntry;
import com.voltaje.jurasico.JurasicoBlocks;
import com.voltaje.jurasico.JurasicoItems;
import com.voltaje.jurasico.VoltajeJurasico;

import net.createmod.ponder.api.registration.PonderPlugin;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/** Las escenas de ayuda de Jurásico (mantén la W sobre un objeto). Estructuras en assets/voltaje_jurasico/ponder/*.nbt */
public class JurasicoPonderPlugin implements PonderPlugin {

    @Override
    public String getModId() {
        return VoltajeJurasico.MOD_ID;
    }

    @Override
    public void registerScenes(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        PonderSceneRegistrationHelper<ItemProviderEntry<?, ?>> h = helper.withKeyFunction(RegistryEntry::getId);
        h.forComponents(JurasicoBlocks.LIMPIADORA, JurasicoBlocks.SECUENCIADOR, JurasicoBlocks.INCUBADORA, JurasicoItems.FOSIL, JurasicoItems.FOSIL_MARINO, JurasicoItems.AMBAR, JurasicoItems.ADN, JurasicoItems.HUEVO)
                .addStoryBoard("laboratorio_dinos", JurasicoPonderScenes::laboratorio);
        h.forComponents(JurasicoBlocks.POSTE, JurasicoBlocks.PUERTA, JurasicoBlocks.COMEDERO)
                .addStoryBoard("recinto", JurasicoPonderScenes::recinto);
        List<ItemProviderEntry<?, ?>> l = new ArrayList<>(JurasicoItems.GENERADORES.values());
        l.addAll(List.of(JurasicoItems.RIFLE, JurasicoItems.DARDO, JurasicoItems.SILLA, JurasicoItems.VENENO));
        h.forComponents(l)
                .addStoryBoard("domar_dinos", JurasicoPonderScenes::domar);
    }
}
