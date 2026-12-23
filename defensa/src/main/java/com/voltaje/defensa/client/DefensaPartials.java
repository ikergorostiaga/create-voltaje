package com.voltaje.defensa.client;

import com.voltaje.defensa.VoltajeDefensa;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.minecraft.resources.ResourceLocation;

/** Modelos sueltos que se dibujan a mano: las cabezas de las torretas, la antena del radar, los proyectiles... */
public class DefensaPartials {

    public static final PartialModel HORQUILLA = parte("torreta_horquilla");
    public static final PartialModel AMETRALLADORA = parte("torreta_ametralladora_cabeza");
    public static final PartialModel AMETRALLADORA_CANONES = parte("torreta_ametralladora_canones");
    public static final PartialModel LANZALLAMAS = parte("torreta_lanzallamas_cabeza");
    public static final PartialModel MORTERO = parte("torreta_mortero_cabeza");
    public static final PartialModel CRIOGENICA = parte("torreta_criogenica_cabeza");
    public static final PartialModel ANTIAEREA = parte("torreta_antiaerea_cabeza");
    public static final PartialModel CRISTAL = parte("nucleo_cristal");
    public static final PartialModel CRISTAL_ROJO = parte("nucleo_cristal_rojo");
    public static final PartialModel ANILLO = parte("nucleo_anillo");
    public static final PartialModel ANTENA = parte("radar_antena");
    public static final PartialModel PROYECTIL = parte("proyectil_mortero_volando");
    public static final PartialModel MISIL = parte("misil_volando");

    private static PartialModel parte(String nombre) {
        return PartialModel.of(ResourceLocation.fromNamespaceAndPath(VoltajeDefensa.MOD_ID, "block/" + nombre));
    }

    /** Se llama al arrancar el juego para que los modelos se carguen a tiempo. */
    public static void init() {
    }
}
