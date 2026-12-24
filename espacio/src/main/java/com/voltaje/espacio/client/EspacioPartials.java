package com.voltaje.espacio.client;

import com.voltaje.espacio.VoltajeEspacio;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;

/** Modelos sueltos que se dibujan a mano: las partes del cohete, lo que gira en las máquinas y el meteorito. */
public class EspacioPartials {

    /** De abajo arriba. Cada parte tiene su base en y = 0. */
    public static final PartialModel COHETE_MOTORES = parte("cohete_motores");
    public static final PartialModel COHETE_ALETA = parte("cohete_aleta");
    public static final PartialModel COHETE_DEPOSITO = parte("cohete_deposito");
    public static final PartialModel COHETE_CABINA = parte("cohete_cabina");
    public static final PartialModel COHETE_CRISTAL = parte("cohete_cristal");
    public static final PartialModel COHETE_PUNTA = parte("cohete_punta");
    public static final PartialModel COHETE_PATA = parte("cohete_pata");
    public static final PartialModel OXIGENO_HELICE = parte("generador_oxigeno_helice");
    public static final PartialModel GRAVEDAD_ARO = parte("generador_gravedad_aro");
    public static final PartialModel GRAVEDAD_NUCLEO = parte("generador_gravedad_nucleo");
    public static final PartialModel HELIO_ARO = parte("generador_helio_aro");
    public static final PartialModel METEORITO = parte("meteorito_volando");

    private static PartialModel parte(String nombre) {
        return PartialModel.of(VoltajeEspacio.rl("block/" + nombre));
    }

    /** Se llama desde la clase principal: los modelos sueltos tienen que existir antes de que carguen los modelos. */
    public static void init() {
    }
}
