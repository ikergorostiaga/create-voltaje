package com.voltaje.defensa.client;

import com.simibubi.create.foundation.block.connected.AllCTTypes;
import com.simibubi.create.foundation.block.connected.CTSpriteShifter;
import com.simibubi.create.foundation.block.connected.ConnectedTextureBehaviour;
import com.simibubi.create.foundation.block.connected.SimpleCTBehaviour;
import com.voltaje.defensa.VoltajeDefensa;

import net.minecraft.resources.ResourceLocation;

/** Los cristales blindados pegados se dibujan como una sola ventana, con el marco solo por fuera. */
public final class CristalUnido {

    private CristalUnido() {
    }

    public static ConnectedTextureBehaviour crear() {
        return new SimpleCTBehaviour(CTSpriteShifter.getCT(AllCTTypes.OMNIDIRECTIONAL, textura("cristal_blindado"), textura("cristal_blindado_unido")));
    }

    private static ResourceLocation textura(String nombre) {
        return ResourceLocation.fromNamespaceAndPath(VoltajeDefensa.MOD_ID, "block/" + nombre);
    }
}
