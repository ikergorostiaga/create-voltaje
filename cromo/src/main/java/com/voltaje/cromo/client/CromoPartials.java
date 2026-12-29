package com.voltaje.cromo.client;

import com.voltaje.cromo.VoltajeCromo;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;

/** Modelos sueltos que se dibujan a mano: los brazos del sillón. */
public class CromoPartials {

    public static final PartialModel TORRETA = parte("sillon_torreta"), BRAZO_A = parte("sillon_brazo_a"), BRAZO_B = parte("sillon_brazo_b"),
            PINZA = parte("sillon_pinza"), LASER = parte("sillon_laser"), LAMPARA = parte("sillon_lampara"), LAMPARA_LUZ = parte("sillon_lampara_luz"), MICROMISIL = parte("micromisil");

    private CromoPartials() {
    }

    private static PartialModel parte(String nombre) {
        return PartialModel.of(VoltajeCromo.rl("block/" + nombre));
    }

    /** Se llama al arrancar el juego: Flywheel tiene que conocerlos antes de cargar los modelos. */
    public static void init() {
    }
}
