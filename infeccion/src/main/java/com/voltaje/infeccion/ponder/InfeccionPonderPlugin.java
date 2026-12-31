package com.voltaje.infeccion.ponder;

import com.tterrag.registrate.util.entry.ItemProviderEntry;
import com.tterrag.registrate.util.entry.RegistryEntry;
import com.voltaje.infeccion.InfeccionBlocks;
import com.voltaje.infeccion.InfeccionItems;
import com.voltaje.infeccion.VoltajeInfeccion;

import net.createmod.ponder.api.registration.PonderPlugin;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/** Las escenas de ayuda de Infección (mantén la W sobre un objeto). Estructuras en assets/voltaje_infeccion/ponder/*.nbt */
public class InfeccionPonderPlugin implements PonderPlugin {

    @Override
    public String getModId() {
        return VoltajeInfeccion.MOD_ID;
    }

    @Override
    public void registerScenes(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        PonderSceneRegistrationHelper<ItemProviderEntry<?, ?>> h = helper.withKeyFunction(RegistryEntry::getId);
        h.forComponents(InfeccionBlocks.BIOMASA, InfeccionBlocks.MADERA, InfeccionBlocks.MEMBRANA, InfeccionBlocks.VENAS, InfeccionBlocks.PUSTULA, InfeccionBlocks.SACO, InfeccionBlocks.TENTACULO, InfeccionItems.VIAL,
                InfeccionItems.ESCANER, InfeccionItems.MASCARA, InfeccionItems.BOLA_ESPORAS, InfeccionItems.TEJIDO)
                .addStoryBoard("infeccion", InfeccionPonderScenes::infeccion);
        h.forComponents(InfeccionBlocks.MICROSCOPIO, InfeccionBlocks.CENTRIFUGADORA, InfeccionBlocks.BIORREACTOR, InfeccionItems.HISOPO, InfeccionItems.MUESTRA, InfeccionItems.ANTICUERPOS, InfeccionItems.FORMULA,
                InfeccionItems.ANTIVIRAL, InfeccionItems.CURA, InfeccionItems.VACUNA)
                .addStoryBoard("hacer_cura", InfeccionPonderScenes::cura);
        h.forComponents(InfeccionBlocks.DIFUSOR, InfeccionBlocks.ARCO, InfeccionItems.PULVERIZADOR, InfeccionItems.GRANADA, InfeccionItems.CURA)
                .addStoryBoard("limpiar_zona", InfeccionPonderScenes::limpiar);
        h.forComponents(InfeccionItems.CONCENTRADA, InfeccionItems.MASA, InfeccionItems.CORAZON_CERO, InfeccionItems.BRAZO, InfeccionBlocks.CONSOLA)
                .addStoryBoard("matar_corazon", InfeccionPonderScenes::corazon);
    }
}
