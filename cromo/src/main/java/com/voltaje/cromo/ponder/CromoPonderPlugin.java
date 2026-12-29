package com.voltaje.cromo.ponder;

import com.voltaje.cromo.VoltajeCromo;

import net.createmod.ponder.api.registration.PonderPlugin;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/** Las escenas de ayuda de Cromo (mantén la W sobre un objeto). Estructuras en assets/voltaje_cromo/ponder/*.nbt */
public class CromoPonderPlugin implements PonderPlugin {

    @Override
    public String getModId() {
        return VoltajeCromo.MOD_ID;
    }

    @Override
    public void registerScenes(PonderSceneRegistrationHelper<ResourceLocation> helper) {
    }
}
