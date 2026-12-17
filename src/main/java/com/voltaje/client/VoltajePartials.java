package com.voltaje.client;

import com.voltaje.Voltaje;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.minecraft.resources.ResourceLocation;

/** Modelos sueltos que se dibujan a mano (como las aspas del molino). */
public class VoltajePartials {

    public static final PartialModel ASPAS = PartialModel.of(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "block/molino_aspas"));

    /** Se llama al arrancar el juego para que los modelos se carguen a tiempo. */
    public static void init() {
    }
}
