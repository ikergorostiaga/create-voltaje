package com.voltaje.ponder;

import com.tterrag.registrate.util.entry.ItemProviderEntry;
import com.tterrag.registrate.util.entry.RegistryEntry;
import com.voltaje.Voltaje;
import com.voltaje.VoltajeBlocks;
import com.voltaje.VoltajeItems;

import net.createmod.ponder.api.registration.PonderPlugin;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/**
 * Registra las escenas de ayuda (Ponder): mantén la W sobre un bloque de Voltaje para verlas.
 * Las estructuras de cada escena están en assets/voltaje/ponder/*.nbt
 * y los textos en los archivos de idioma (voltaje.ponder.*).
 */
public class VoltajePonderPlugin implements PonderPlugin {

    @Override
    public String getModId() {
        return Voltaje.MOD_ID;
    }

    @Override
    public void registerScenes(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        PonderSceneRegistrationHelper<ItemProviderEntry<?, ?>> h = helper.withKeyFunction(RegistryEntry::getId);

        h.forComponents(VoltajeBlocks.DINAMO, VoltajeBlocks.CABLE)
                .addStoryBoard("dinamo", VoltajePonderScenes::dinamo);
        h.forComponents(VoltajeBlocks.MOTOR_ELECTRICO)
                .addStoryBoard("motor_electrico", VoltajePonderScenes::motor);
        h.forComponents(VoltajeBlocks.CALENTADOR)
                .addStoryBoard("calentador", VoltajePonderScenes::calentador);
        h.forComponents(VoltajeBlocks.BATERIA, VoltajeBlocks.MEDIDOR)
                .addStoryBoard("red", VoltajePonderScenes::bateriaYMedidor);
        h.forComponents(VoltajeBlocks.HORNO)
                .addStoryBoard("red", VoltajePonderScenes::horno);
        h.forComponents(VoltajeBlocks.TESLA)
                .addStoryBoard("bobina_tesla", VoltajePonderScenes::tesla);
        h.forComponents(VoltajeBlocks.PANEL_SOLAR, VoltajeBlocks.LAMPARA)
                .addStoryBoard("panel_solar", VoltajePonderScenes::panelSolar);
        h.forComponents(VoltajeBlocks.GENERADOR)
                .addStoryBoard("generador_combustion", VoltajePonderScenes::generador);
        h.forComponents(VoltajeBlocks.ELECTROIMAN)
                .addStoryBoard("electroiman", VoltajePonderScenes::electroiman);
        h.forComponents(VoltajeBlocks.TRITURADORA)
                .addStoryBoard("trituradora", VoltajePonderScenes::trituradora);
        h.forComponents(VoltajeBlocks.ANTENA)
                .addStoryBoard("antena", VoltajePonderScenes::antena);
        h.forComponents(VoltajeBlocks.CARGADOR)
                .addStoryBoard("cargador", VoltajePonderScenes::cargador);
        h.forComponents(VoltajeBlocks.CABLE, VoltajeBlocks.CABLE_ORO, VoltajeBlocks.CABLE_SUPER)
                .addStoryBoard("cables_niveles", VoltajePonderScenes::cables);
        h.forComponents(VoltajeBlocks.MOTOR_POTENTE)
                .addStoryBoard("motor_potente", VoltajePonderScenes::motorPotente);
        h.forComponents(VoltajeBlocks.BOMBA)
                .addStoryBoard("bomba_electrica", VoltajePonderScenes::bomba);
        h.forComponents(VoltajeBlocks.PARARRAYOS)
                .addStoryBoard("pararrayos_electrico", VoltajePonderScenes::pararrayos);
        h.forComponents(VoltajeBlocks.GEOTERMICO)
                .addStoryBoard("generador_geotermico", VoltajePonderScenes::geotermico);
        h.forComponents(VoltajeBlocks.VALLA)
                .addStoryBoard("valla_electrica", VoltajePonderScenes::valla);
        h.forComponents(VoltajeBlocks.COSECHADORA)
                .addStoryBoard("cosechadora", VoltajePonderScenes::cosechadora);
        h.forComponents(VoltajeBlocks.ACELERADOR)
                .addStoryBoard("acelerador_cultivos", VoltajePonderScenes::acelerador);
        h.forComponents(VoltajeBlocks.CRIADORA)
                .addStoryBoard("criadora", VoltajePonderScenes::criadora);
        h.forComponents(VoltajeBlocks.ESQUILADORA)
                .addStoryBoard("esquiladora", VoltajePonderScenes::esquiladora);
        h.forComponents(VoltajeBlocks.TALADORA)
                .addStoryBoard("taladora", VoltajePonderScenes::taladora);
        h.forComponents(VoltajeBlocks.TUBO_COBRE, VoltajeBlocks.TUBO_ORO, VoltajeBlocks.TUBO_SUPER, VoltajeBlocks.TUBO_FILTRO)
                .addStoryBoard("tubos_objetos", VoltajePonderScenes::tubos);
        h.forComponents(VoltajeBlocks.ANTENA_OBJETOS)
                .addStoryBoard("antena_objetos", VoltajePonderScenes::antenaObjetos);
        h.forComponents(VoltajeBlocks.EXCAVADORA)
                .addStoryBoard("excavadora", VoltajePonderScenes::excavadora);
        h.forComponents(VoltajeBlocks.MOLINO)
                .addStoryBoard("molino_viento", VoltajePonderScenes::molino);
        h.forComponents(VoltajeBlocks.CARGADOR_CHUNKS)
                .addStoryBoard("cargador_chunks", VoltajePonderScenes::cargadorChunks);
        h.forComponents(VoltajeBlocks.ENRIQUECEDORA)
                .addStoryBoard("enriquecedora", VoltajePonderScenes::enriquecedora);
        h.forComponents(VoltajeBlocks.CARGADOR_INALAMBRICO)
                .addStoryBoard("cargador_inalambrico", VoltajePonderScenes::cargadorInalambrico);
        h.forComponents(VoltajeBlocks.AUTOCRAFTEO)
                .addStoryBoard("autocrafteo", VoltajePonderScenes::autocrafteo);
        h.forComponents(VoltajeBlocks.ALMACEN)
                .addStoryBoard("almacen", VoltajePonderScenes::almacen);
        h.forComponents(VoltajeBlocks.MATADERO)
                .addStoryBoard("matadero", VoltajePonderScenes::matadero);
        h.forComponents(VoltajeBlocks.ELECTROLIZADOR, VoltajeBlocks.GENERADOR_HIDROGENO)
                .addStoryBoard("hidrogeno", VoltajePonderScenes::hidrogeno);
        h.forComponents(VoltajeBlocks.TELETRANSPORTADOR)
                .addStoryBoard("teletransportador", VoltajePonderScenes::teletransportador);
        h.forComponents(VoltajeBlocks.BATERIA_LITIO)
                .addStoryBoard("red", VoltajePonderScenes::bateriaYMedidor);
        // v0.11
        h.forComponents(VoltajeBlocks.RAIL_ASCENSOR, VoltajeBlocks.MOTOR_ASCENSOR, VoltajeBlocks.SENSOR_PISO, VoltajeBlocks.BOTONERA)
                .addStoryBoard("ascensor", VoltajePonderScenes::ascensor);
        h.forComponents(VoltajeBlocks.REACTOR_CONTROLADOR, VoltajeBlocks.REACTOR_CARCASA, VoltajeBlocks.REACTOR_CRISTAL)
                .addStoryBoard("reactor", VoltajePonderScenes::reactor);
        h.forComponents(VoltajeBlocks.INVERNADERO)
                .addStoryBoard("invernadero", VoltajePonderScenes::invernadero);
        h.forComponents(VoltajeBlocks.RECICLADOR)
                .addStoryBoard("reciclador", VoltajePonderScenes::reciclador);
        h.forComponents(VoltajeBlocks.ESCUDO)
                .addStoryBoard("escudo", VoltajePonderScenes::escudo);
        h.forComponents(VoltajeBlocks.TERMINAL)
                .addStoryBoard("terminal", VoltajePonderScenes::terminal);
        h.forComponents(VoltajeItems.MEJORA_VELOCIDAD, VoltajeItems.MEJORA_AREA, VoltajeItems.MEJORA_EFICIENCIA)
                .addStoryBoard("mejoras", VoltajePonderScenes::mejoras);
        // v0.12
        h.forComponents(VoltajeBlocks.HORNO_ARCO, VoltajeItems.LINGOTE_ACERO, VoltajeBlocks.BLOQUE_ACERO)
                .addStoryBoard("horno_arco", VoltajePonderScenes::hornoArco);
        h.forComponents(VoltajeBlocks.RELE, VoltajeBlocks.DISYUNTOR)
                .addStoryBoard("interruptores", VoltajePonderScenes::interruptores);
        h.forComponents(VoltajeBlocks.TORRETA)
                .addStoryBoard("torreta", VoltajePonderScenes::torreta);
        h.forComponents(VoltajeBlocks.CONGELADOR)
                .addStoryBoard("congelador", VoltajePonderScenes::congelador);
        h.forComponents(VoltajeBlocks.REPLICADOR)
                .addStoryBoard("replicador", VoltajePonderScenes::replicador);
        h.forComponents(VoltajeBlocks.PLATAFORMA_DRONES, VoltajeItems.DRON)
                .addStoryBoard("drones", VoltajePonderScenes::drones);
        h.forComponents(VoltajeBlocks.NEON.values().toArray(new ItemProviderEntry<?, ?>[0]))
                .addStoryBoard("neon", VoltajePonderScenes::neon);
        // v0.13
        h.forComponents(VoltajeBlocks.TORRE, VoltajeBlocks.CELOSIA, VoltajeItems.BOBINA_ALTA_TENSION)
                .addStoryBoard("torre", VoltajePonderScenes::torre);
        h.forComponents(VoltajeBlocks.TURBINA)
                .addStoryBoard("turbina", VoltajePonderScenes::turbina);
        h.forComponents(VoltajeBlocks.ENCANTADORA)
                .addStoryBoard("encantadora", VoltajePonderScenes::encantadora);
        h.forComponents(VoltajeBlocks.CLONADORA, VoltajeItems.JAULA)
                .addStoryBoard("clonadora", VoltajePonderScenes::clonadora);
        h.forComponents(VoltajeBlocks.CLIMA)
                .addStoryBoard("clima", VoltajePonderScenes::clima);
        h.forComponents(VoltajeBlocks.SENSOR, VoltajeBlocks.SIRENA, VoltajeBlocks.PUERTA)
                .addStoryBoard("alarma", VoltajePonderScenes::alarma);
        h.forComponents(VoltajeBlocks.PANEL_AVANZADO, VoltajeBlocks.PANEL_GIGANTE)
                .addStoryBoard("solar_gigante", VoltajePonderScenes::solarGigante);
        h.forComponents(VoltajeBlocks.FERMENTADOR, VoltajeBlocks.GENERADOR_BIO)
                .addStoryBoard("biocombustible", VoltajePonderScenes::biocombustible);
        // v0.14
        h.forComponents(VoltajeBlocks.BATERIA_GIGANTE, VoltajeBlocks.BATERIA_GIGANTE_CARCASA, VoltajeBlocks.BATERIA_GIGANTE_CRISTAL,
                VoltajeBlocks.BATERIA_GIGANTE_PUERTO, VoltajeBlocks.CELDA_BATERIA, VoltajeBlocks.CELDA_ANTIMATERIA)
                .addStoryBoard("bateria_gigante", VoltajePonderScenes::bateriaGigante);
        h.forComponents(VoltajeBlocks.RECEPTOR_SOLAR, VoltajeBlocks.HELIOSTATO)
                .addStoryBoard("torre_solar", VoltajePonderScenes::torreSolar);
        h.forComponents(VoltajeBlocks.GONDOLA, VoltajeBlocks.MASTIL_AERO)
                .addStoryBoard("aerogenerador", VoltajePonderScenes::aerogenerador);
        h.forComponents(VoltajeBlocks.PRESA, VoltajeBlocks.MURO_PRESA, VoltajeBlocks.COMPUERTA_PRESA)
                .addStoryBoard("presa", VoltajePonderScenes::presa);
        h.forComponents(VoltajeBlocks.FUNDICION, VoltajeBlocks.CARCASA_FUNDICION, VoltajeBlocks.MESA_COLADA)
                .addStoryBoard("fundicion", VoltajePonderScenes::fundicion);
        h.forComponents(VoltajeBlocks.INYECTOR, VoltajeBlocks.IMAN_ACELERADOR)
                .addStoryBoard("acelerador", VoltajePonderScenes::aceleradorParticulas);
        h.forComponents(VoltajeBlocks.TESLA_GIGANTE, VoltajeBlocks.ESPIRA_TESLA, VoltajeBlocks.TOROIDE_TESLA)
                .addStoryBoard("tesla_gigante", VoltajePonderScenes::teslaGigante);
        h.forComponents(VoltajeBlocks.CUPULA, VoltajeBlocks.AMPLIFICADOR_CUPULA)
                .addStoryBoard("cupula", VoltajePonderScenes::cupula);
        h.forComponents(VoltajeBlocks.BOMBA_PETROLEO, VoltajeBlocks.DESTILACION, VoltajeBlocks.SECCION_DESTILACION,
                VoltajeBlocks.GENERADOR_GASOLINA)
                .addStoryBoard("petroleo", VoltajePonderScenes::petroleo);
        h.forComponents(VoltajeBlocks.PROYECTOR)
                .addStoryBoard("proyector", VoltajePonderScenes::proyector);
        // v0.15
        h.forComponents(VoltajeBlocks.REACTOR_FISION, VoltajeBlocks.CARCASA_FISION, VoltajeBlocks.CRISTAL_FISION,
                VoltajeBlocks.BARRA_COMBUSTIBLE, VoltajeBlocks.BARRA_CONTROL)
                .addStoryBoard("reactor_fision", VoltajePonderScenes::reactorFision);
        h.forComponents(VoltajeBlocks.MINERAL_URANIO, VoltajeBlocks.BLOQUE_RESIDUOS)
                .addStoryBoard("radiacion", VoltajePonderScenes::radiacion);
        h.forComponents(VoltajeItems.CONTADOR_GEIGER, VoltajeItems.TRAJE_CASCO, VoltajeItems.TRAJE_PECHO,
                VoltajeItems.TRAJE_PANTALONES, VoltajeItems.TRAJE_BOTAS, VoltajeItems.LINGOTE_URANIO)
                .addStoryBoard("radiacion", VoltajePonderScenes::radiacion);
        h.forComponents(VoltajeBlocks.PLATAFORMA, VoltajeBlocks.SUELO_PLATAFORMA, VoltajeBlocks.ANTENA_SATELITE)
                .addStoryBoard("plataforma_lanzamiento", VoltajePonderScenes::plataformaLanzamiento);
        h.forComponents(VoltajeItems.COHETE, VoltajeItems.SATELITE)
                .addStoryBoard("plataforma_lanzamiento", VoltajePonderScenes::plataformaLanzamiento);
        h.forComponents(VoltajeBlocks.POSTE_CARGA)
                .addStoryBoard("coche", VoltajePonderScenes::coche);
        h.forComponents(VoltajeItems.COCHE)
                .addStoryBoard("coche", VoltajePonderScenes::coche);
        h.forComponents(VoltajeBlocks.IMPRESORA)
                .addStoryBoard("impresora_3d", VoltajePonderScenes::impresora);
        h.forComponents(VoltajeBlocks.SUPERORDENADOR)
                .addStoryBoard("superordenador", VoltajePonderScenes::superordenador);
        h.forComponents(VoltajeBlocks.CONTROLADOR_LOGICO)
                .addStoryBoard("controlador_logico", VoltajePonderScenes::controladorLogico);
        // v0.16
        h.forComponents(VoltajeBlocks.TERMINAL_RED)
                .addStoryBoard("terminal_red", VoltajePonderScenes::terminalRed);
        h.forComponents(VoltajeItems.MANDO_RED)
                .addStoryBoard("terminal_red", VoltajePonderScenes::terminalRed);
        h.forComponents(VoltajeBlocks.REPARADOR)
                .addStoryBoard("reparador", VoltajePonderScenes::reparador);
        h.forComponents(VoltajeBlocks.BANCO_XP)
                .addStoryBoard("banco_experiencia", VoltajePonderScenes::bancoXp);
        h.forComponents(VoltajeBlocks.ASPIRADORA)
                .addStoryBoard("aspiradora", VoltajePonderScenes::aspiradora);
        h.forComponents(VoltajeBlocks.GENERADOR_BLOQUES)
                .addStoryBoard("generador_bloques", VoltajePonderScenes::generadorBloques);
        h.forComponents(VoltajeBlocks.INHIBIDOR)
                .addStoryBoard("inhibidor_explosiones", VoltajePonderScenes::inhibidor);
        h.forComponents(VoltajeBlocks.ALQUIMISTA)
                .addStoryBoard("alquimista", VoltajePonderScenes::alquimista);
        // v0.17
        h.forComponents(VoltajeBlocks.PESCADOR)
                .addStoryBoard("pescador", VoltajePonderScenes::pescador);
        h.forComponents(VoltajeBlocks.DESENCANTADOR)
                .addStoryBoard("desencantador", VoltajePonderScenes::desencantador);
        h.forComponents(VoltajeBlocks.COMERCIANTE)
                .addStoryBoard("comerciante", VoltajePonderScenes::comerciante);
        h.forComponents(VoltajeBlocks.TERMINAL_RED)
                .addStoryBoard("terminal_red", VoltajePonderScenes::autocrafteoRed);
        h.forComponents(VoltajeBlocks.IMPORTADOR_RED, VoltajeBlocks.EXPORTADOR_RED)
                .addStoryBoard("puertos_red", VoltajePonderScenes::puertosRed);
        h.forComponents(VoltajeBlocks.CAJA_FUERTE, VoltajeBlocks.PUERTA_CODIGO)
                .addStoryBoard("seguridad", VoltajePonderScenes::seguridad);
        h.forComponents(VoltajeBlocks.MESA_HOLOGRAFICA)
                .addStoryBoard("mesa_holografica", VoltajePonderScenes::mesaHolografica);
        h.forComponents(VoltajeBlocks.ILUMINADOR)
                .addStoryBoard("iluminador", VoltajePonderScenes::iluminador);
        // v0.18
        h.forComponents(VoltajeBlocks.YUNQUE_ELECTRICO)
                .addStoryBoard("yunque_electrico", VoltajePonderScenes::yunqueElectrico);
        h.forComponents(VoltajeBlocks.APICULTOR)
                .addStoryBoard("apicultor", VoltajePonderScenes::apicultor);
        h.forComponents(VoltajeBlocks.HORMIGONERA)
                .addStoryBoard("hormigonera", VoltajePonderScenes::hormigonera);
        h.forComponents(VoltajeBlocks.COMPACTADOR)
                .addStoryBoard("compactador", VoltajePonderScenes::compactador);
        h.forComponents(VoltajeBlocks.CULTIVADOR_AMATISTA)
                .addStoryBoard("cultivador_amatista", VoltajePonderScenes::cultivadorAmatista);
        h.forComponents(VoltajeBlocks.CRISTAL_INTELIGENTE)
                .addStoryBoard("cristal_inteligente", VoltajePonderScenes::cristalInteligente);
        // v0.19
        h.forComponents(VoltajeBlocks.VENTILADOR_ELECTRICO)
                .addStoryBoard("ventilador_electrico", VoltajePonderScenes::ventiladorElectrico);
        h.forComponents(VoltajeBlocks.PRENSA_ELECTRICA)
                .addStoryBoard("prensa_electrica", VoltajePonderScenes::prensaElectrica);
        h.forComponents(VoltajeBlocks.MEZCLADORA_ELECTRICA)
                .addStoryBoard("mezcladora_electrica", VoltajePonderScenes::mezcladoraElectrica);
        h.forComponents(VoltajeBlocks.ROMPEDOR)
                .addStoryBoard("rompedor_bloques", VoltajePonderScenes::rompedorBloques);
        h.forComponents(VoltajeBlocks.COLOCADOR)
                .addStoryBoard("colocador_bloques", VoltajePonderScenes::colocadorBloques);
        h.forComponents(VoltajeBlocks.PAPELERA_ELECTRICA)
                .addStoryBoard("papelera_electrica", VoltajePonderScenes::papeleraElectrica);
        h.forComponents(VoltajeBlocks.TRAMPOLIN)
                .addStoryBoard("trampolin", VoltajePonderScenes::trampolin);
        h.forComponents(VoltajeBlocks.PISTA)
                .addStoryBoard("pista_aceleracion", VoltajePonderScenes::pistaAceleracion);
        h.forComponents(VoltajeBlocks.PANTALLA_LED)
                .addStoryBoard("pantalla_led", VoltajePonderScenes::pantallaLed);
        h.forComponents(VoltajeBlocks.FOCO)
                .addStoryBoard("foco", VoltajePonderScenes::foco);
        // v0.20
        h.forComponents(VoltajeBlocks.TUBO_VIAJE, VoltajeBlocks.ESTACION_TUBO)
                .addStoryBoard("tubo_viaje", VoltajePonderScenes::tuboViaje);
        h.forComponents(VoltajeBlocks.NEVERA)
                .addStoryBoard("nevera", VoltajePonderScenes::nevera);
        h.forComponents(VoltajeBlocks.TELE)
                .addStoryBoard("tele", VoltajePonderScenes::tele);
        h.forComponents(VoltajeBlocks.EQUIPO_SONIDO, VoltajeBlocks.ALTAVOZ)
                .addStoryBoard("equipo_sonido", VoltajePonderScenes::equipoSonido);
        // v0.21
        h.forComponents(VoltajeItems.AVIONETA)
                .addStoryBoard("avioneta", VoltajePonderScenes::avioneta);
        h.forComponents(VoltajeBlocks.RECREATIVA)
                .addStoryBoard("maquina_recreativa", VoltajePonderScenes::recreativa);
        // v0.22
        h.forComponents(VoltajeBlocks.BASE_CONSTRUCTORA, VoltajeItems.PLANO_CONSTRUCCION)
                .addStoryBoard("base_constructora", VoltajePonderScenes::constructora);
        // v0.23
        h.forComponents(VoltajeBlocks.LABORATORIO_GENETICO, VoltajeItems.JERINGUILLA, VoltajeItems.MUESTRA_ADN, VoltajeItems.SILBATO)
                .addStoryBoard("laboratorio_genetico", VoltajePonderScenes::laboratorio);
        h.forComponents(VoltajeBlocks.BARRERA_LASER, VoltajeBlocks.LUZ_EMERGENCIA)
                .addStoryBoard("barrera_laser", VoltajePonderScenes::barreraLaser);
        h.forComponents(VoltajeBlocks.CONSOLA_CENTRAL, VoltajeBlocks.VALVULA_REFRIGERANTE, VoltajeItems.NUCLEO_ARGOS, VoltajeItems.OJO_ARGOS)
                .addStoryBoard("argos", VoltajePonderScenes::argos);
    }
}
