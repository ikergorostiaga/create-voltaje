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
    /** El cohete marciano, de abajo arriba, y los propulsores que lleva a los lados. */
    public static final PartialModel MARTE_MOTORES = parte("marte_motores");
    public static final PartialModel MARTE_DEPOSITO = parte("marte_deposito");
    public static final PartialModel MARTE_DEPOSITO_LOGO = parte("marte_deposito_logo");
    public static final PartialModel MARTE_BODEGA = parte("marte_bodega");
    public static final PartialModel MARTE_CABINA = parte("marte_cabina");
    public static final PartialModel MARTE_CRISTAL = parte("marte_cristal");
    public static final PartialModel MARTE_PUNTA = parte("marte_punta");
    public static final PartialModel MARTE_PATA = parte("marte_pata");
    public static final PartialModel MARTE_ALETA = parte("marte_aleta");
    public static final PartialModel MARTE_PROPULSOR_BASE = parte("marte_propulsor_base");
    public static final PartialModel MARTE_PROPULSOR = parte("marte_propulsor");
    public static final PartialModel MARTE_PROPULSOR_PUNTA = parte("marte_propulsor_punta");
    public static final PartialModel MARTE_ANCLAJE = parte("marte_anclaje");
    /** El cohete de carga, y lo que se mueve en su torre. */
    public static final PartialModel CARGA_MOTOR = parte("carga_motor");
    public static final PartialModel CARGA_BODEGA = parte("carga_bodega");
    public static final PartialModel CARGA_PILOTO = parte("carga_piloto");
    public static final PartialModel CARGA_PUNTA = parte("carga_punta");
    public static final PartialModel CARGA_ALETA = parte("carga_aleta");
    public static final PartialModel TORRE_BRAZO = parte("torre_brazo");
    public static final PartialModel TORRE_CAJA = parte("torre_caja");
    public static final PartialModel OXIGENO_HELICE = parte("generador_oxigeno_helice");
    public static final PartialModel GRAVEDAD_ARO = parte("generador_gravedad_aro");
    public static final PartialModel GRAVEDAD_NUCLEO = parte("generador_gravedad_nucleo");
    public static final PartialModel HELIO_ARO = parte("generador_helio_aro");
    public static final PartialModel METEORITO = parte("meteorito_volando");

    /** Las hojas de la compuerta (medio bloque de ancho cada pieza, con el centro de la puerta al este) y su marco. */
    public static final PartialModel ESCLUSA_CENTRO = parte("esclusa_centro");
    public static final PartialModel ESCLUSA_CENTRO_ABAJO = parte("esclusa_centro_abajo");
    public static final PartialModel ESCLUSA_CENTRO_VENTANA = parte("esclusa_centro_ventana");
    public static final PartialModel ESCLUSA_LISA = parte("esclusa_lisa");
    public static final PartialModel ESCLUSA_LISA_ABAJO = parte("esclusa_lisa_abajo");
    public static final PartialModel ESCLUSA_LADO = parte("esclusa_lado");
    public static final PartialModel ESCLUSA_DINTEL = parte("esclusa_dintel");
    public static final PartialModel ESCLUSA_UMBRAL = parte("esclusa_umbral");
    public static final PartialModel ESCLUSA_VERDE = parte("esclusa_verde");
    public static final PartialModel ESCLUSA_AMBAR = parte("esclusa_ambar");
    public static final PartialModel ESCLUSA_ROJA = parte("esclusa_roja");
    /** El rover: el centro del modelo es (8, -8, 8), en el suelo, y mira hacia +z. */
    public static final PartialModel ROVER = parte("rover");
    public static final PartialModel ROVER_CRISTAL = parte("rover_cristal");
    public static final PartialModel ROVER_RUEDA = parte("rover_rueda");
    public static final PartialModel ROVER_BRAZO = parte("rover_brazo");
    public static final PartialModel ROVER_ANTENA = parte("rover_antena");
    /** El capullo de la reina, de tres bloques de alto: el centro del modelo es (8, -16, 8), en el suelo. */
    public static final PartialModel CAPULLO = parte("capullo");
    public static final PartialModel CAPULLO_VENAS = parte("capullo_venas");

    /** El batiscafo sin la bola de cristal: el centro del modelo es (8, -8, 8), en el suelo, y mira hacia +z. */
    public static final PartialModel BATISCAFO = parte("batiscafo");
    public static final PartialModel BATISCAFO_HELICE = parte("batiscafo_helice");
    public static final PartialModel ARPON = parte("arpon");
    public static final PartialModel HIDROTERMAL_TURBINA = parte("generador_hidrotermal_turbina");

    /** La nave minera, como el batiscafo: (8, -8, 8) es el suelo. Los motores, los láseres y el dron giran por (8, 8, 8). */
    public static final PartialModel NAVE_MINERA = parte("nave_minera");
    public static final PartialModel NAVE_MINERA_CRISTAL = parte("nave_minera_cristal");
    public static final PartialModel NAVE_MINERA_MOTOR = parte("nave_minera_motor");
    public static final PartialModel NAVE_MINERA_LASER = parte("nave_minera_laser");
    public static final PartialModel TERRA_BASE = parte("terraformador_base");
    public static final PartialModel TERRA_CUERPO = parte("terraformador_cuerpo");
    public static final PartialModel TERRA_CRISTAL = parte("terraformador_cristal");
    public static final PartialModel TERRA_ARBOL = parte("terraformador_arbol");
    public static final PartialModel TERRA_ANILLO = parte("terraformador_anillo");
    public static final PartialModel TERRA_COPA = parte("terraformador_copa");
    public static final PartialModel TERRA_HELICE = parte("terraformador_helice");
    /** El portal estelar: el aro y el anillo que gira van a trozos de 20 grados. */
    public static final PartialModel PORTAL_BASE = parte("portal_base");
    public static final PartialModel PORTAL_PIE = parte("portal_pie");
    public static final PartialModel PORTAL_ARO = parte("portal_aro");
    public static final PartialModel PORTAL_CIERRE = parte("portal_cierre");
    public static final PartialModel PORTAL_CIERRE_LUZ = parte("portal_cierre_luz");
    public static final PartialModel[] PORTAL_ANILLO = { parte("portal_anillo_0"), parte("portal_anillo_1"), parte("portal_anillo_2") };
    public static final PartialModel DRON_MINERO = parte("dron_minero");
    public static final PartialModel DRON_MINERO_BROCA = parte("dron_minero_broca");

    /** Lo de Venus. La góndola y la cesta tienen el suelo en (8, -8, 8); los gajos de la lona, su boca. Lo que gira, por (8, 8, 8). */
    public static final PartialModel GONDOLA = parte("gondola");
    public static final PartialModel GONDOLA_CRISTAL = parte("gondola_cristal");
    public static final PartialModel GLOBO_CESTA = parte("globo_cesta");
    public static final PartialModel GLOBO_GAJO = parte("globo_gajo");
    public static final PartialModel GLOBO_GAJO_2 = parte("globo_gajo_2");
    public static final PartialModel CABRESTANTE_TORRE = parte("cabrestante_torre");
    public static final PartialModel CABRESTANTE_TAMBOR = parte("cabrestante_tambor");
    public static final PartialModel CABRESTANTE_POLEA = parte("cabrestante_polea");
    public static final PartialModel CORAZON_NUCLEO = parte("corazon_nucleo");
    public static final PartialModel CORAZON_ARO = parte("corazon_aro");
    public static final PartialModel CONDENSADOR_ASPA = parte("condensador_aspa");

    private static PartialModel parte(String nombre) {
        return PartialModel.of(VoltajeEspacio.rl("block/" + nombre));
    }

    /** Se llama desde la clase principal: los modelos sueltos tienen que existir antes de que carguen los modelos. */
    public static void init() {
    }
}
