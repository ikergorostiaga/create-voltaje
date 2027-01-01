package com.voltaje.heroe.ponder;

import com.tterrag.registrate.util.entry.ItemProviderEntry;
import com.tterrag.registrate.util.entry.RegistryEntry;
import com.voltaje.heroe.HeroeBlocks;
import com.voltaje.heroe.HeroeItems;
import com.voltaje.heroe.VoltajeHeroe;
import com.voltaje.heroe.traje.Modelo;
import com.voltaje.heroe.traje.Modulo;

import net.createmod.ponder.api.registration.PonderPlugin;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/** Las escenas de ayuda de Héroe (mantén la W sobre un objeto). Estructuras en assets/voltaje_heroe/ponder/*.nbt */
public class HeroePonderPlugin implements PonderPlugin {

    @Override
    public String getModId() {
        return VoltajeHeroe.MOD_ID;
    }

    @Override
    public void registerScenes(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        PonderSceneRegistrationHelper<ItemProviderEntry<?, ?>> h = helper.withKeyFunction(RegistryEntry::getId);
        var t = HeroeItems.TRAJES;
        var m = HeroeItems.MODULOS;
        h.forComponents(HeroeBlocks.PLATAFORMA, HeroeBlocks.VITRINA, HeroeItems.BRAZALETE, t.get(Modelo.CHATARRA), t.get(Modelo.CLASICO), t.get(Modelo.SOMBRA), t.get(Modelo.COLOSO)).addStoryBoard("plataforma", HeroePonderScenes::plataforma);
        h.forComponents(t.get(Modelo.CHATARRA), t.get(Modelo.CLASICO), t.get(Modelo.SOMBRA), t.get(Modelo.COLOSO)).addStoryBoard("traje", HeroePonderScenes::traje);
        h.forComponents(m.get(Modulo.MISILES), m.get(Modulo.UNIRRAYO), m.get(Modulo.ESCUDO), m.get(Modulo.TURBO), m.get(Modulo.CENTINELA), m.get(Modulo.REPARACION), HeroeBlocks.PLATAFORMA).addStoryBoard("modulos", HeroePonderScenes::modulos);
        h.forComponents(HeroeBlocks.CENTRAL, HeroeBlocks.ESTATUA, HeroeItems.NUCLEO_INESTABLE).addStoryBoard("emergencias", HeroePonderScenes::emergencias);
    }
}
