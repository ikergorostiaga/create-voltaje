package com.voltaje.cromo.client;

import com.voltaje.cromo.VoltajeCromo;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;

/** Modelos sueltos que se dibujan a mano: los brazos del sillón, el misil y la moto. */
public class CromoPartials {

    public static final PartialModel TORRETA = parte("sillon_torreta"), BRAZO_A = parte("sillon_brazo_a"), BRAZO_B = parte("sillon_brazo_b"),
            PINZA = parte("sillon_pinza"), LASER = parte("sillon_laser"), LAMPARA = parte("sillon_lampara"), LAMPARA_LUZ = parte("sillon_lampara_luz"), MICROMISIL = parte("micromisil"),
            MOTO = parte("moto"), MOTO_PINTADA = parte("moto_pintada"), MOTO_NEON = parte("moto_neon"), MOTO_RUEDA = parte("moto_rueda"), MOTO_RUEDA_NEON = parte("moto_rueda_neon"), MOTO_HORQUILLA = parte("moto_horquilla"),
            MOTO_HORQUILLA_PINTADA = parte("moto_horquilla_pintada"), MOTO_HORQUILLA_NEON = parte("moto_horquilla_neon");

    private CromoPartials() {
    }

    private static PartialModel parte(String nombre) {
        return PartialModel.of(VoltajeCromo.rl("block/" + nombre));
    }

    /** Se llama al arrancar el juego: Flywheel tiene que conocerlos antes de cargar los modelos. */
    public static void init() {
    }
}
