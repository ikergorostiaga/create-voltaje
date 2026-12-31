package com.voltaje.cromo.client;

import com.voltaje.cromo.VoltajeCromo;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;

/** Modelos sueltos que se dibujan a mano: los brazos del sillón, el misil y la moto. */
public class CromoPartials {

    public static final PartialModel TORRETA = parte("sillon_torreta"), BRAZO_A = parte("sillon_brazo_a"), BRAZO_B = parte("sillon_brazo_b"),
            PINZA = parte("sillon_pinza"), LASER = parte("sillon_laser"), LAMPARA = parte("sillon_lampara"), LAMPARA_LUZ = parte("sillon_lampara_luz"), MICROMISIL = parte("micromisil"),
            MOTO = parte("moto"), MOTO_PINTADA = parte("moto_pintada"), MOTO_NEON = parte("moto_neon"), MOTO_RUEDA = parte("moto_rueda"), MOTO_RUEDA_NEON = parte("moto_rueda_neon"), MOTO_HORQUILLA = parte("moto_horquilla"),
            MOTO_HORQUILLA_PINTADA = parte("moto_horquilla_pintada"), MOTO_HORQUILLA_NEON = parte("moto_horquilla_neon");

    /** Los tres aerocoches: la parte que no se pinta, la pintada, los neones y los cristales. Y lo que llevan encima el taxi y la policía. */
    public static final PartialModel[] COCHE = partes("coche_%s"), COCHE_PINTADO = partes("coche_%s_pintado"), COCHE_NEON = partes("coche_%s_neon"), COCHE_CRISTAL = partes("coche_%s_cristal");
    public static final PartialModel COCHE_TAXI = parte("coche_taxi"), COCHE_POLICIA = parte("coche_policia"), COCHE_CONDUCTOR = parte("coche_conductor");

    private static PartialModel[] partes(String forma) {
        String[] cuales = { "deportivo", "berlina", "furgon" };
        PartialModel[] l = new PartialModel[cuales.length];
        for (int i = 0; i < l.length; i++)
            l[i] = parte(String.format(forma, cuales[i]));
        return l;
    }

    private CromoPartials() {
    }

    private static PartialModel parte(String nombre) {
        return PartialModel.of(VoltajeCromo.rl("block/" + nombre));
    }

    /** Se llama al arrancar el juego: Flywheel tiene que conocerlos antes de cargar los modelos. */
    public static void init() {
    }
}
