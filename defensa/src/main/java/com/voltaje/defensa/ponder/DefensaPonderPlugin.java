package com.voltaje.defensa.ponder;

import com.tterrag.registrate.util.entry.ItemProviderEntry;
import com.tterrag.registrate.util.entry.RegistryEntry;
import com.voltaje.defensa.DefensaBlocks;
import com.voltaje.defensa.DefensaItems;
import com.voltaje.defensa.VoltajeDefensa;

import net.createmod.ponder.api.registration.PonderPlugin;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/** Las escenas de ayuda de Defensa (mantén la W sobre un bloque). Estructuras en assets/voltaje_defensa/ponder/*.nbt */
public class DefensaPonderPlugin implements PonderPlugin {

    @Override
    public String getModId() {
        return VoltajeDefensa.MOD_ID;
    }

    @Override
    public void registerScenes(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        PonderSceneRegistrationHelper<ItemProviderEntry<?, ?>> h = helper.withKeyFunction(RegistryEntry::getId);

        h.forComponents(DefensaBlocks.NUCLEO, DefensaItems.CHATARRA_ASEDIO)
                .addStoryBoard("nucleo_base", DefensaPonderScenes::nucleo);
        h.forComponents(DefensaBlocks.AMETRALLADORA, DefensaItems.BALAS, DefensaItems.MEJORA_DANO)
                .addStoryBoard("torreta_ametralladora", DefensaPonderScenes::ametralladora);
        h.forComponents(DefensaBlocks.LANZALLAMAS)
                .addStoryBoard("torreta_lanzallamas", DefensaPonderScenes::lanzallamas);
        h.forComponents(DefensaBlocks.MORTERO, DefensaItems.PROYECTIL_MORTERO)
                .addStoryBoard("torreta_mortero", DefensaPonderScenes::mortero);
        h.forComponents(DefensaBlocks.CRIOGENICA)
                .addStoryBoard("torreta_criogenica", DefensaPonderScenes::criogenica);
        h.forComponents(DefensaBlocks.ANTIAEREA, DefensaItems.MISIL)
                .addStoryBoard("torreta_antiaerea", DefensaPonderScenes::antiaerea);
        h.forComponents(DefensaBlocks.MURO, DefensaBlocks.PUERTA)
                .addStoryBoard("muro_blindado", DefensaPonderScenes::muro);
        h.forComponents(DefensaBlocks.ALAMBRADA)
                .addStoryBoard("alambrada_electrica", DefensaPonderScenes::alambrada);
        h.forComponents(DefensaBlocks.MINA_EXPLOSIVA, DefensaBlocks.MINA_ELECTRICA, DefensaBlocks.MINA_HUMO)
                .addStoryBoard("minas", DefensaPonderScenes::minas);
        h.forComponents(DefensaBlocks.RADAR_BASE)
                .addStoryBoard("radar_base", DefensaPonderScenes::radar);
        h.forComponents(DefensaBlocks.CENTRO_MANDO)
                .addStoryBoard("centro_mando", DefensaPonderScenes::mando);
        h.forComponents(DefensaBlocks.FABRICA)
                .addStoryBoard("fabrica_municion", DefensaPonderScenes::fabrica);
    }
}
