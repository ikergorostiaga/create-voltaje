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
    public static final PartialModel FRANCOTIRADORA = parte("torreta_francotiradora_cabeza");
    public static final PartialModel SONICA = parte("torreta_sonica_cabeza");
    public static final PartialModel REPARADORA = parte("torreta_reparadora_cabeza");
    public static final PartialModel TRIPULADA_ASIENTO = parte("torreta_tripulada_asiento");
    public static final PartialModel TRIPULADA_CANONES = parte("torreta_tripulada_canones");
    public static final PartialModel CANON_HORQUILLA = parte("canon_pesado_horquilla");
    public static final PartialModel CANON_CUERPO = parte("canon_pesado_cuerpo");
    public static final PartialModel CANON_TUBO = parte("canon_pesado_tubo");
    public static final PartialModel OBUS = parte("obus_volando");
    public static final PartialModel PINCHOS = parte("pinchos_electricos_puntas");
    public static final PartialModel DRON = parte("dron_centinela");
    public static final PartialModel DRON_HELICE = parte("dron_centinela_helice");
    public static final PartialModel BOMBA = parte("bomba_dirigible");
    public static final PartialModel CRISTAL = parte("nucleo_cristal");
    public static final PartialModel CRISTAL_ROJO = parte("nucleo_cristal_rojo");
    public static final PartialModel ANILLO = parte("nucleo_anillo");
    public static final PartialModel ANTENA = parte("radar_antena");
    public static final PartialModel PROYECTIL = parte("proyectil_mortero_volando");
    public static final PartialModel MISIL = parte("misil_volando");
    public static final PartialModel MECHA_CUERPO = parte("mecha_cuerpo");
    public static final PartialModel MECHA_MUSLO = parte("mecha_muslo");
    public static final PartialModel MECHA_PIERNA = parte("mecha_pierna");
    public static final PartialModel MECHA_AMETRALLADORA = parte("mecha_ametralladora");
    public static final PartialModel MECHA_CANONES = parte("mecha_canones");
    public static final PartialModel MECHA_COHETES = parte("mecha_cohetes");
    public static final PartialModel TANQUE_CASCO = parte("tanque_casco");
    public static final PartialModel TANQUE_TORRE = parte("tanque_torre");
    public static final PartialModel TANQUE_CANON = parte("tanque_canon");
    public static final PartialModel TANQUE_BOCA = parte("tanque_boca");
    public static final PartialModel TANQUE_RUEDA = parte("tanque_rueda");
    public static final PartialModel TANQUE_RUEDA_CHICA = parte("tanque_rueda_chica");
    public static final PartialModel TANQUE_ESLABON = parte("tanque_eslabon");
    public static final PartialModel HELICOPTERO_CABINA = parte("helicoptero_cabina");
    public static final PartialModel HELICOPTERO_CRISTAL = parte("helicoptero_cristal");
    public static final PartialModel HELICOPTERO_TECHO = parte("helicoptero_techo");
    public static final PartialModel HELICOPTERO_COLA = parte("helicoptero_cola");
    public static final PartialModel HELICOPTERO_ROTOR = parte("helicoptero_rotor");
    public static final PartialModel HELICOPTERO_PALA = parte("helicoptero_pala");
    public static final PartialModel HELICOPTERO_ROTOR_COLA = parte("helicoptero_rotor_cola");
    public static final PartialModel HELICOPTERO_AMETRALLADORA = parte("helicoptero_ametralladora");
    public static final PartialModel SUBMARINO_PROA = parte("submarino_proa");
    public static final PartialModel SUBMARINO_CRISTAL = parte("submarino_cristal");
    public static final PartialModel SUBMARINO_POPA = parte("submarino_popa");
    public static final PartialModel SUBMARINO_TORRE = parte("submarino_torre");
    public static final PartialModel SUBMARINO_HELICE = parte("submarino_helice");
    public static final PartialModel SUBMARINO_ARO = parte("submarino_aro");
    public static final PartialModel SUBMARINO_PATAS = parte("submarino_patas");
    public static final PartialModel TORPEDO = parte("torpedo_volando");
    public static final PartialModel BOTON_PANICO = parte("boton_panico_seta");
    public static final PartialModel SUELO_FALSO = parte("suelo_falso_hoja");
    public static final PartialModel PRENSA_PLACA = parte("prensa_placa");
    public static final PartialModel PRENSA_VASTAGO = parte("prensa_vastago");
    public static final PartialModel CAPSULA = parte("capsula_rodando");
    public static final PartialModel CAMARA = parte("camara_cabeza");
    public static final PartialModel GRANADA_EXPLOSIVA = parte("granada_explosiva_volando");
    public static final PartialModel GRANADA_CONGELANTE = parte("granada_congelante_volando");
    public static final PartialModel GRANADA_ELECTRICA = parte("granada_electrica_volando");
    public static final PartialModel GRANADA_GRAVEDAD = parte("granada_gravedad_volando");
    public static final PartialModel SOLDADO_CUERPO = parte("soldado_cuerpo");
    public static final PartialModel SOLDADO_CABEZA = parte("soldado_cabeza");
    public static final PartialModel SOLDADO_PIERNA = parte("soldado_pierna");
    public static final PartialModel SOLDADO_BRAZOS = parte("soldado_brazos");
    public static final PartialModel MEDICO_CUERPO = parte("medico_cuerpo");
    public static final PartialModel MEDICO_CABEZA = parte("medico_cabeza");
    public static final PartialModel MEDICO_PIERNA = parte("medico_pierna");
    public static final PartialModel MEDICO_BRAZOS = parte("medico_brazos");
    public static final PartialModel SABOTEADOR_CUERPO = parte("saboteador_cuerpo");
    public static final PartialModel SABOTEADOR_CABEZA = parte("saboteador_cabeza");
    public static final PartialModel SABOTEADOR_PIERNA = parte("saboteador_pierna");
    public static final PartialModel SABOTEADOR_BRAZOS = parte("saboteador_brazos");
    public static final PartialModel ASALTO_CUERPO = parte("asalto_cuerpo");
    public static final PartialModel ASALTO_CABEZA = parte("asalto_cabeza");
    public static final PartialModel ASALTO_PIERNA = parte("asalto_pierna");
    public static final PartialModel ASALTO_BRAZOS = parte("asalto_brazos");
    public static final PartialModel COMANDANTE_CUERPO = parte("comandante_cuerpo");
    public static final PartialModel COMANDANTE_CABEZA = parte("comandante_cabeza");
    public static final PartialModel COMANDANTE_PIERNA = parte("comandante_pierna");
    public static final PartialModel COMANDANTE_BRAZOS = parte("comandante_brazos");
    public static final PartialModel PARACAIDAS = parte("paracaidas");
    public static final PartialModel TITAN_MUSLO = parte("titan_muslo");
    public static final PartialModel TITAN_ESPINILLA = parte("titan_espinilla");
    public static final PartialModel TITAN_RODILLA = parte("titan_rodilla");
    public static final PartialModel TITAN_RODILLA_ROTA = parte("titan_rodilla_rota");
    public static final PartialModel TITAN_CINTURA = parte("titan_cintura");
    public static final PartialModel TITAN_TORSO = parte("titan_torso");
    public static final PartialModel TITAN_REACTOR = parte("titan_reactor");
    public static final PartialModel TITAN_COMPUERTA_I = parte("titan_compuerta_i");
    public static final PartialModel TITAN_COMPUERTA_D = parte("titan_compuerta_d");
    public static final PartialModel TITAN_CABEZA = parte("titan_cabeza");
    public static final PartialModel TITAN_HOMBRERA = parte("titan_hombrera");
    public static final PartialModel TITAN_BRAZO = parte("titan_brazo");
    public static final PartialModel TITAN_PUNO = parte("titan_puno");
    public static final PartialModel TORRETA_ENEMIGA_CABEZA = parte("torreta_enemiga_cabeza");
    public static final PartialModel TORRETA_ENEMIGA_CABEZA_TUYA = parte("torreta_enemiga_cabeza_tuya");
    public static final PartialModel GUSANO_CABEZA = parte("gusano_cabeza");
    public static final PartialModel GUSANO_MANDIBULA = parte("gusano_mandibula");
    public static final PartialModel GUSANO_BROCA = parte("gusano_broca");
    public static final PartialModel GUSANO_ANILLO = parte("gusano_anillo");
    public static final PartialModel GUSANO_COLA = parte("gusano_cola");
    public static final PartialModel METEORITO = parte("meteorito");
    public static final PartialModel SILO_HOJA = parte("silo_hoja");
    public static final PartialModel MISIL_EXPLOSIVO = parte("misil_explosivo_silo");
    public static final PartialModel MISIL_INCENDIARIO = parte("misil_incendiario_silo");
    public static final PartialModel MISIL_NUCLEAR = parte("misil_nuclear_silo");
    public static final PartialModel TREN_CABEZA = parte("torreta_tren_cabeza");
    public static final PartialModel MARCIANO_CUERPO = parte("marciano_cuerpo");
    public static final PartialModel MARCIANO_CABEZA = parte("marciano_cabeza");
    public static final PartialModel MARCIANO_PIERNA = parte("marciano_pierna");
    public static final PartialModel MARCIANO_BRAZOS = parte("marciano_brazos");
    public static final PartialModel PLATILLO_CABINA = parte("platillo_cabina");
    public static final PartialModel PLATILLO_CANON = parte("platillo_canon");
    public static final PartialModel TRANSMISOR_PLATO = parte("transmisor_plato");

    public static final PartialModel BARCO_CASETA = parte("barco_caseta");
    public static final PartialModel BARCO_PUENTE = parte("barco_puente");
    public static final PartialModel BARCO_POPA_CASETA = parte("barco_popa_caseta");
    public static final PartialModel BARCO_CHIMENEA = parte("barco_chimenea");
    public static final PartialModel BARCO_MASTIL = parte("barco_mastil");
    public static final PartialModel BARCO_MASTIL_ALTO = parte("barco_mastil_alto");
    public static final PartialModel BARCO_RADAR = parte("barco_radar");
    public static final PartialModel BARCO_BARBETA = parte("barco_barbeta");
    public static final PartialModel BARCO_TORRE = parte("barco_torre");
    public static final PartialModel BARCO_TUBO = parte("barco_tubo");
    public static final PartialModel BARCO_POPA = parte("barco_popa");
    public static final PartialModel BARCO_POPA_TUBOS = parte("barco_popa_tubos");
    public static final PartialModel BARCO_TINA = parte("barco_tina");
    public static final PartialModel BARCO_AA = parte("barco_aa");
    public static final PartialModel BARCO_AA_TUBOS = parte("barco_aa_tubos");
    public static final PartialModel BARCO_ANCLA = parte("barco_ancla");
    public static final PartialModel BARCO_PROA = parte("barco_proa");
    public static final PartialModel BARCO_BOTE = parte("barco_bote");

    private static PartialModel parte(String nombre) {
        return PartialModel.of(ResourceLocation.fromNamespaceAndPath(VoltajeDefensa.MOD_ID, "block/" + nombre));
    }

    /** Se llama al arrancar el juego para que los modelos se carguen a tiempo. */
    public static void init() {
    }
}
