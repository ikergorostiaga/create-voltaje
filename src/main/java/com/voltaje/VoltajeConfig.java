package com.voltaje;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Archivo de configuración: config/voltaje-common.toml (se crea la primera vez que abres el juego).
 * Cambia los números ahí y reinicia el juego/mundo para aplicarlos.
 */
public class VoltajeConfig {

    public static final ModConfigSpec SPEC;

    public static final ModConfigSpec.IntValue DINAMO_FE_PER_RPM;
    public static final ModConfigSpec.DoubleValue DINAMO_STRESS_PER_RPM;
    public static final ModConfigSpec.IntValue DINAMO_CAPACITY;

    public static final ModConfigSpec.IntValue MOTOR_FE_PER_RPM;
    public static final ModConfigSpec.DoubleValue MOTOR_STRESS_PER_RPM;
    public static final ModConfigSpec.IntValue MOTOR_CAPACITY;

    public static final ModConfigSpec.IntValue CABLE_MAX_TRANSFER;

    public static final ModConfigSpec.IntValue CALENTADOR_COST_HEATED;
    public static final ModConfigSpec.IntValue CALENTADOR_COST_SUPERHEATED;

    public static final ModConfigSpec.IntValue BATERIA_CAPACITY;
    public static final ModConfigSpec.IntValue BATERIA_MAX_TRANSFER;

    public static final ModConfigSpec.IntValue MEDIDOR_REDSTONE_MAX;

    public static final ModConfigSpec.IntValue HORNO_FE_PER_TICK;
    public static final ModConfigSpec.IntValue HORNO_TICKS_PER_ITEM;

    public static final ModConfigSpec.IntValue TESLA_FE_PER_ZAP;
    public static final ModConfigSpec.DoubleValue TESLA_DAMAGE;
    public static final ModConfigSpec.IntValue TESLA_RANGE;
    public static final ModConfigSpec.IntValue TESLA_CHARGE_PER_TICK;

    public static final ModConfigSpec.IntValue SOLAR_FE_PER_TICK;
    public static final ModConfigSpec.IntValue LAMPARA_FE_PER_TICK;
    public static final ModConfigSpec.IntValue IMAN_FE_PER_TICK;
    public static final ModConfigSpec.IntValue IMAN_RANGE;
    public static final ModConfigSpec.IntValue TRITURADORA_FE_PER_TICK;
    public static final ModConfigSpec.IntValue TRITURADORA_TICKS_PER_ITEM;
    public static final ModConfigSpec.IntValue BATERIA_PORTATIL_CAPACITY;
    public static final ModConfigSpec.IntValue BATERIA_PORTATIL_TRANSFER;
    public static final ModConfigSpec.IntValue TALADRO_CAPACITY;
    public static final ModConfigSpec.IntValue TALADRO_FE_PER_BLOCK;
    public static final ModConfigSpec.DoubleValue TALADRO_SPEED;

    public static final ModConfigSpec.IntValue GENERADOR_FE_PER_TICK;
    public static final ModConfigSpec.IntValue CABLE_ORO_MAX_TRANSFER;
    public static final ModConfigSpec.IntValue CABLE_SUPER_MAX_TRANSFER;
    public static final ModConfigSpec.IntValue ANTENA_MAX_TRANSFER;
    public static final ModConfigSpec.IntValue ANTENA_RANGE;
    public static final ModConfigSpec.IntValue CARGADOR_FE_PER_TICK;

    public static final ModConfigSpec.IntValue BOMBA_VELOCIDAD;
    public static final ModConfigSpec.IntValue BOMBA_FE_PER_TICK;
    public static final ModConfigSpec.IntValue MOTOR_POTENTE_FE_PER_RPM;
    public static final ModConfigSpec.DoubleValue MOTOR_POTENTE_STRESS_PER_RPM;
    public static final ModConfigSpec.IntValue MOTOR_POTENTE_CAPACITY;
    public static final ModConfigSpec.IntValue PARARRAYOS_FE_PER_RAYO;
    public static final ModConfigSpec.IntValue PARARRAYOS_CAPACITY;
    public static final ModConfigSpec.IntValue PARARRAYOS_SALIDA;
    public static final ModConfigSpec.IntValue PARARRAYOS_TICKS_ENTRE_RAYOS;
    public static final ModConfigSpec.IntValue GEOTERMICO_FE_POR_LAVA;
    public static final ModConfigSpec.IntValue JETPACK_CAPACITY;
    public static final ModConfigSpec.IntValue JETPACK_FE_PER_TICK;
    public static final ModConfigSpec.IntValue MOTOSIERRA_CAPACITY;
    public static final ModConfigSpec.IntValue MOTOSIERRA_FE_PER_BLOCK;
    public static final ModConfigSpec.IntValue MOTOSIERRA_MAX_TRONCOS;
    public static final ModConfigSpec.IntValue GRANJA_RADIO;
    public static final ModConfigSpec.IntValue COSECHADORA_FE_POR_COSECHA;
    public static final ModConfigSpec.IntValue ACELERADOR_FE_PER_TICK;
    public static final ModConfigSpec.IntValue ACELERADOR_TICKS_EXTRA;
    public static final ModConfigSpec.IntValue CRIADORA_FE_POR_COMIDA;
    public static final ModConfigSpec.IntValue CRIADORA_MAX_ANIMALES;
    public static final ModConfigSpec.IntValue ESQUILADORA_FE_POR_USO;
    public static final ModConfigSpec.IntValue TALADORA_FE_POR_BLOQUE;
    public static final ModConfigSpec.IntValue TALADORA_MAX_BLOQUES;
    public static final ModConfigSpec.IntValue TUBO_COBRE_OBJETOS;
    public static final ModConfigSpec.IntValue TUBO_COBRE_TICKS;
    public static final ModConfigSpec.IntValue TUBO_ORO_OBJETOS;
    public static final ModConfigSpec.IntValue TUBO_ORO_TICKS;
    public static final ModConfigSpec.IntValue TUBO_SUPER_OBJETOS;
    public static final ModConfigSpec.IntValue TUBO_SUPER_TICKS;
    public static final ModConfigSpec.IntValue ANTENA_OBJETOS_FE_POR_OBJETO;
    public static final ModConfigSpec.IntValue ANTENA_OBJETOS_ALCANCE;
    public static final ModConfigSpec.IntValue EXCAVADORA_FE_POR_BLOQUE;
    public static final ModConfigSpec.IntValue EXCAVADORA_TICKS_POR_BLOQUE;
    public static final ModConfigSpec.IntValue EXCAVADORA_RADIO;
    public static final ModConfigSpec.IntValue MOLINO_FE_MAX;
    public static final ModConfigSpec.IntValue MOLINO_ALTURA_MIN;
    public static final ModConfigSpec.IntValue MOLINO_ALTURA_MAX;

    public static final ModConfigSpec.IntValue CARGADOR_CHUNKS_FE_POR_CHUNK;
    public static final ModConfigSpec.IntValue CARGADOR_CHUNKS_RADIO_MAX;

    public static final ModConfigSpec.IntValue ENRIQ_FE_PER_TICK;
    public static final ModConfigSpec.IntValue ENRIQ_TICKS;
    public static final ModConfigSpec.IntValue ENRIQ_MULT_MINERAL;
    public static final ModConfigSpec.IntValue ENRIQ_MULT_CRUDO;
    public static final ModConfigSpec.IntValue BATERIA_LITIO_CAPACITY;
    public static final ModConfigSpec.IntValue BATERIA_LITIO_MAX_TRANSFER;
    public static final ModConfigSpec.IntValue ARMADURA_CAPACITY;
    public static final ModConfigSpec.IntValue ARMADURA_FE_CASCO;
    public static final ModConfigSpec.IntValue ARMADURA_FE_PANTALONES;
    public static final ModConfigSpec.IntValue ARMADURA_FE_BOTAS_CAIDA;
    public static final ModConfigSpec.IntValue LANZARRAYOS_CAPACITY;
    public static final ModConfigSpec.IntValue LANZARRAYOS_FE;
    public static final ModConfigSpec.IntValue LANZARRAYOS_ALCANCE;
    public static final ModConfigSpec.IntValue INALAMBRICO_RADIO;
    public static final ModConfigSpec.IntValue INALAMBRICO_FE_PER_TICK;
    public static final ModConfigSpec.IntValue AUTOCRAFTEO_FE;
    public static final ModConfigSpec.IntValue AUTOCRAFTEO_TICKS;
    public static final ModConfigSpec.IntValue ALMACEN_TIPOS;
    public static final ModConfigSpec.IntValue ALMACEN_POR_TIPO;
    public static final ModConfigSpec.IntValue ALMACEN_FE_PER_TICK;
    public static final ModConfigSpec.IntValue MATADERO_FE_POR_GOLPE;
    public static final ModConfigSpec.IntValue MATADERO_RADIO;
    public static final ModConfigSpec.IntValue ELECTROLIZADOR_FE_PER_TICK;
    public static final ModConfigSpec.IntValue ELECTROLIZADOR_MB_PER_TICK;
    public static final ModConfigSpec.IntValue GEN_HIDROGENO_FE_PER_TICK;
    public static final ModConfigSpec.IntValue GEN_HIDROGENO_MB_PER_TICK;
    public static final ModConfigSpec.IntValue TELE_FE_BASE;
    public static final ModConfigSpec.IntValue TELE_FE_POR_BLOQUE;
    public static final ModConfigSpec.IntValue TELE_FE_OTRA_DIMENSION;

    // v0.11
    public static final ModConfigSpec.IntValue ASCENSOR_FE_BASE;
    public static final ModConfigSpec.IntValue ASCENSOR_FE_POR_BLOQUE;
    public static final ModConfigSpec.DoubleValue ASCENSOR_VELOCIDAD;
    public static final ModConfigSpec.IntValue MEJORAS_MAXIMO;
    public static final ModConfigSpec.IntValue MEJORA_AREA;
    public static final ModConfigSpec.IntValue MEJORA_EFICIENCIA;
    public static final ModConfigSpec.IntValue REACTOR_FE_ENCENDIDO;
    public static final ModConfigSpec.IntValue REACTOR_FE_PER_TICK;
    public static final ModConfigSpec.IntValue REACTOR_MB_PER_TICK;
    public static final ModConfigSpec.IntValue INVERNADERO_FE_PER_TICK;
    public static final ModConfigSpec.IntValue INVERNADERO_TICKS;
    public static final ModConfigSpec.IntValue ESCUDO_RADIO;
    public static final ModConfigSpec.IntValue ESCUDO_FE_PER_TICK;
    public static final ModConfigSpec.IntValue ESCUDO_FE_EMPUJON;
    public static final ModConfigSpec.IntValue RADAR_FE;
    public static final ModConfigSpec.IntValue RADAR_RADIO;
    public static final ModConfigSpec.IntValue ESPADA_FE;
    public static final ModConfigSpec.DoubleValue ESPADA_DANO_EXTRA;
    public static final ModConfigSpec.IntValue RECICLADOR_FE_PER_TICK;
    public static final ModConfigSpec.IntValue RECICLADOR_TICKS;
    public static final ModConfigSpec.IntValue RECICLADOR_PROBABILIDAD;
    public static final ModConfigSpec.IntValue IMAN_RADIO;
    public static final ModConfigSpec.IntValue IMAN_FE_POR_OBJETO;
    public static final ModConfigSpec.DoubleValue LANZARRAYOS_DANO;
    public static final ModConfigSpec.DoubleValue MATADERO_DANO;
    public static final ModConfigSpec.IntValue VALLA_FE_PER_DESCARGA;
    public static final ModConfigSpec.DoubleValue VALLA_DAMAGE;
    public static final ModConfigSpec.BooleanValue VALLA_DANA_JUGADORES;

    // v0.12
    public static final ModConfigSpec.IntValue HORNO_ARCO_FE_PER_TICK;
    public static final ModConfigSpec.IntValue HORNO_ARCO_TICKS;
    public static final ModConfigSpec.IntValue TORRETA_RADIO;
    public static final ModConfigSpec.DoubleValue TORRETA_DANO;
    public static final ModConfigSpec.IntValue TORRETA_FE_DISPARO;
    public static final ModConfigSpec.IntValue TORRETA_CADENCIA;
    public static final ModConfigSpec.IntValue CONGELADOR_FE_PER_TICK;
    public static final ModConfigSpec.IntValue CONGELADOR_TICKS;
    public static final ModConfigSpec.IntValue CONGELADOR_MB_HIELO;
    public static final ModConfigSpec.IntValue REPLICADOR_FE_BASE;
    public static final ModConfigSpec.IntValue REPLICADOR_FE_PER_TICK;
    public static final ModConfigSpec.IntValue DRON_ALCANCE;
    public static final ModConfigSpec.IntValue DRON_FE_BASE;
    public static final ModConfigSpec.IntValue DRON_FE_POR_BLOQUE;
    public static final ModConfigSpec.DoubleValue DRON_VELOCIDAD;
    public static final ModConfigSpec.IntValue MULTI_CAPACIDAD;
    public static final ModConfigSpec.IntValue MULTI_FE_POR_BLOQUE;
    public static final ModConfigSpec.IntValue GANCHO_ALCANCE;
    public static final ModConfigSpec.IntValue GANCHO_FE_POR_TICK;
    public static final ModConfigSpec.IntValue NEON_FE_PER_TICK;

    // v0.13
    public static final ModConfigSpec.IntValue TORRE_ALCANCE;
    public static final ModConfigSpec.IntValue TORRE_MAX_TRANSFER;
    public static final ModConfigSpec.IntValue TORRE_MAX_ENLACES;
    public static final ModConfigSpec.IntValue TURBINA_FE_FLUYENDO;
    public static final ModConfigSpec.IntValue TURBINA_FE_CAYENDO;
    public static final ModConfigSpec.IntValue PATINETE_CAPACIDAD;
    public static final ModConfigSpec.IntValue PATINETE_FE_POR_TICK;
    public static final ModConfigSpec.DoubleValue PATINETE_VELOCIDAD;
    public static final ModConfigSpec.IntValue ROBOT_CAPACIDAD;
    public static final ModConfigSpec.IntValue ROBOT_FE_POR_TICK;
    public static final ModConfigSpec.IntValue ROBOT_FE_POR_GOLPE;
    public static final ModConfigSpec.DoubleValue ROBOT_DANO;
    public static final ModConfigSpec.IntValue ENCANTADORA_FE_POR_NIVEL;
    public static final ModConfigSpec.IntValue CLONADORA_FE;
    public static final ModConfigSpec.IntValue CLONADORA_TICKS;
    public static final ModConfigSpec.IntValue CLONADORA_MAX_CERCA;
    public static final ModConfigSpec.IntValue CLIMA_FE_TIEMPO;
    public static final ModConfigSpec.IntValue CLIMA_FE_HORA;
    public static final ModConfigSpec.IntValue SENSOR_RADIO;
    public static final ModConfigSpec.IntValue SENSOR_FE_PER_TICK;
    public static final ModConfigSpec.IntValue SIRENA_FE_PER_TICK;
    public static final ModConfigSpec.IntValue SOLAR_AVANZADO_FE;
    public static final ModConfigSpec.IntValue SOLAR_GIGANTE_FE;
    public static final ModConfigSpec.IntValue FERMENTADOR_FE_PER_TICK;
    public static final ModConfigSpec.IntValue FERMENTADOR_TICKS;
    public static final ModConfigSpec.IntValue FERMENTADOR_MB_POR_PLANTA;
    public static final ModConfigSpec.IntValue GEN_BIO_MB_PER_TICK;
    public static final ModConfigSpec.IntValue GEN_BIO_FE_PER_TICK;
    public static final ModConfigSpec.IntValue BATERIA_GIGANTE_CELDA;
    public static final ModConfigSpec.IntValue BATERIA_GIGANTE_CELDA_ANTI;
    public static final ModConfigSpec.IntValue BATERIA_GIGANTE_TRANSFER;
    public static final ModConfigSpec.IntValue HELIO_FE_POR_ESPEJO;
    public static final ModConfigSpec.IntValue HELIO_MAX_ESPEJOS;
    public static final ModConfigSpec.IntValue HELIO_ALCANCE;
    public static final ModConfigSpec.IntValue AERO_FE_MAX;
    public static final ModConfigSpec.IntValue AERO_MIN_MASTIL;
    public static final ModConfigSpec.IntValue PRESA_FE_POR_BLOQUE;
    public static final ModConfigSpec.IntValue FUNDICION_FE_PER_TICK;
    public static final ModConfigSpec.IntValue FUNDICION_TICKS;
    public static final ModConfigSpec.IntValue COLADA_TICKS;
    public static final ModConfigSpec.IntValue ACEL_FE_PER_TICK;
    public static final ModConfigSpec.IntValue ACEL_MIN_ANILLO;
    public static final ModConfigSpec.IntValue ACEL_MAX_ANILLO;
    public static final ModConfigSpec.IntValue ACEL_PROGRESO;
    public static final ModConfigSpec.IntValue TESLA_G_MIN_ESPIRAS;
    public static final ModConfigSpec.IntValue TESLA_G_RADIO_BASE;
    public static final ModConfigSpec.IntValue TESLA_G_FE_RAYO;
    public static final ModConfigSpec.IntValue TESLA_G_DANO;
    public static final ModConfigSpec.IntValue TESLA_G_CARGA;
    public static final ModConfigSpec.IntValue CUPULA_RADIO_BASE;
    public static final ModConfigSpec.IntValue CUPULA_FE_POR_BLOQUE;
    public static final ModConfigSpec.IntValue PETROLEO_FE_PER_TICK;
    public static final ModConfigSpec.IntValue PETROLEO_MB_MAX;
    public static final ModConfigSpec.IntValue DESTILACION_MIN_SECCIONES;
    public static final ModConfigSpec.IntValue DESTILACION_FE_POR_SECCION;
    public static final ModConfigSpec.IntValue DESTILACION_MB_POR_SECCION;
    public static final ModConfigSpec.IntValue DESTILACION_MB_PLASTICO;
    public static final ModConfigSpec.IntValue GEN_GASOLINA_MB_PER_TICK;
    public static final ModConfigSpec.IntValue GEN_GASOLINA_FE_PER_TICK;

    // v0.15
    public static final ModConfigSpec.IntValue FISION_FE_POR_BARRA;
    public static final ModConfigSpec.IntValue FISION_BONUS_VECINA;
    public static final ModConfigSpec.IntValue FISION_COMBUSTIBLE;
    public static final ModConfigSpec.IntValue FISION_AGUA_ENFRIA;
    public static final ModConfigSpec.BooleanValue FISION_EXPLOTA;
    public static final ModConfigSpec.BooleanValue RADIACION_ACTIVA;
    public static final ModConfigSpec.IntValue SATELITE_FE;
    public static final ModConfigSpec.IntValue COHETE_GASOLINA;
    public static final ModConfigSpec.IntValue COCHE_CAPACIDAD;
    public static final ModConfigSpec.IntValue COCHE_FE_POR_TICK;
    public static final ModConfigSpec.DoubleValue COCHE_VELOCIDAD;
    public static final ModConfigSpec.IntValue POSTE_CARGA;
    public static final ModConfigSpec.IntValue IMPRESORA_FE;
    public static final ModConfigSpec.IntValue IMPRESORA_TICKS;
    public static final ModConfigSpec.IntValue VARITA_FE;
    public static final ModConfigSpec.IntValue VARITA_MAX;
    public static final ModConfigSpec.IntValue RAILGUN_FE;
    public static final ModConfigSpec.IntValue RAILGUN_DANO;
    public static final ModConfigSpec.IntValue RAILGUN_ALCANCE;
    public static final ModConfigSpec.IntValue SUPER_FE_POR_TICK;
    public static final ModConfigSpec.IntValue SUPER_FE_ESMERALDA;

    // v0.16: utilidades
    public static final ModConfigSpec.IntValue MOCHILA_FE_POR_OBJETO;
    public static final ModConfigSpec.IntValue RED_FE_PER_TICK;
    public static final ModConfigSpec.IntValue MANDO_FE;
    public static final ModConfigSpec.IntValue REPARADOR_FE;
    public static final ModConfigSpec.IntValue REPARADOR_PUNTOS;
    public static final ModConfigSpec.IntValue BOTELLA_XP;
    public static final ModConfigSpec.IntValue ASPIRADORA_RADIO;
    public static final ModConfigSpec.IntValue ASPIRADORA_FE;
    public static final ModConfigSpec.IntValue GENBLOQUES_VELOCIDAD;
    public static final ModConfigSpec.IntValue INHIBIDOR_RADIO;
    public static final ModConfigSpec.IntValue INHIBIDOR_FE_TICK;
    public static final ModConfigSpec.IntValue INHIBIDOR_FE_EXPLOSION;
    public static final ModConfigSpec.BooleanValue TUMBA_ACTIVA;
    public static final ModConfigSpec.BooleanValue CAMPANA_LIBRO;
    public static final ModConfigSpec.IntValue PLANO_LADO;
    public static final ModConfigSpec.IntValue CONSTRUCTORA_CAPACIDAD;
    public static final ModConfigSpec.IntValue CONSTRUCTORA_FE;
    public static final ModConfigSpec.IntValue CONSTRUCTORA_COFRES;
    public static final ModConfigSpec.IntValue LABORATORIO_TICKS;
    public static final ModConfigSpec.IntValue LABORATORIO_FE;
    public static final ModConfigSpec.IntValue ALQUIMISTA_FE;
    public static final ModConfigSpec.IntValue ALQUIMISTA_TICKS;

    // v0.17
    public static final ModConfigSpec.IntValue PESCADOR_FE;
    public static final ModConfigSpec.IntValue PESCADOR_TICKS;
    public static final ModConfigSpec.IntValue DESENCANTADOR_FE;
    public static final ModConfigSpec.IntValue DESENCANTADOR_TICKS;
    public static final ModConfigSpec.IntValue COMERCIANTE_FE;
    public static final ModConfigSpec.IntValue COMERCIANTE_TICKS;
    public static final ModConfigSpec.IntValue AUTOCRAFTEO_RED_FE;
    public static final ModConfigSpec.IntValue AUTOCRAFTEO_RED_MAX;
    public static final ModConfigSpec.IntValue PUERTO_RED_FE;
    public static final ModConfigSpec.IntValue PUERTO_RED_POR_VEZ;
    public static final ModConfigSpec.IntValue HOLOGRAMA_FE;
    public static final ModConfigSpec.IntValue ILUMINADOR_RADIO;
    public static final ModConfigSpec.IntValue ILUMINADOR_FE;
    public static final ModConfigSpec.IntValue ILUMINADOR_LUZ;
    public static final ModConfigSpec.IntValue COMEDERO_FE;
    // v0.18
    public static final ModConfigSpec.IntValue YUNQUE_FE;
    public static final ModConfigSpec.IntValue YUNQUE_TICKS;
    public static final ModConfigSpec.IntValue APICULTOR_FE;
    public static final ModConfigSpec.IntValue APICULTOR_RADIO;
    public static final ModConfigSpec.IntValue HORMIGONERA_FE;
    public static final ModConfigSpec.IntValue HORMIGONERA_TICKS;
    public static final ModConfigSpec.IntValue HORMIGONERA_AGUA;
    public static final ModConfigSpec.IntValue COMPACTADOR_FE;
    public static final ModConfigSpec.IntValue COMPACTADOR_TICKS;
    public static final ModConfigSpec.IntValue AMATISTA_FE;
    public static final ModConfigSpec.IntValue AMATISTA_RADIO;
    public static final ModConfigSpec.IntValue AMATISTA_TICKS;
    public static final ModConfigSpec.IntValue BALIZA_FE;
    public static final ModConfigSpec.IntValue BALIZA_FE_DIMENSION;
    public static final ModConfigSpec.IntValue BALIZA_ESPERA;
    public static final ModConfigSpec.IntValue MINIMAPA_FE;
    public static final ModConfigSpec.IntValue PROPULSOR_FE;
    public static final ModConfigSpec.IntValue BOMBA_MANO_FE;
    public static final ModConfigSpec.IntValue BOMBA_MANO_RADIO;
    public static final ModConfigSpec.IntValue BOMBA_MANO_CUBOS;
    // v0.19
    public static final ModConfigSpec.IntValue VENTILADOR_FE;
    public static final ModConfigSpec.IntValue VENTILADOR_TICKS;
    public static final ModConfigSpec.IntValue PRENSA_FE;
    public static final ModConfigSpec.IntValue PRENSA_TICKS;
    public static final ModConfigSpec.IntValue MEZCLADORA_FE;
    public static final ModConfigSpec.IntValue MEZCLADORA_TICKS;
    public static final ModConfigSpec.IntValue ROMPEDOR_FE;
    public static final ModConfigSpec.IntValue ROMPEDOR_TICKS;
    public static final ModConfigSpec.IntValue COLOCADOR_FE;
    public static final ModConfigSpec.IntValue COLOCADOR_TICKS;
    public static final ModConfigSpec.IntValue LOCALIZAR_FE;
    public static final ModConfigSpec.IntValue PECHERA_FE_DANO;
    public static final ModConfigSpec.IntValue PECHERA_ABSORBE;
    public static final ModConfigSpec.IntValue FUNDIDOR_FE;
    public static final ModConfigSpec.IntValue VISOR_FE;
    public static final ModConfigSpec.IntValue VISOR_RADIO;
    public static final ModConfigSpec.IntValue DOBLE_SALTO_FE;
    public static final ModConfigSpec.IntValue ESCANER_FE;
    public static final ModConfigSpec.IntValue LANCHA_FE;
    public static final ModConfigSpec.IntValue AVIONETA_CAPACIDAD;
    public static final ModConfigSpec.IntValue AVIONETA_FE;
    public static final ModConfigSpec.DoubleValue AVIONETA_VELOCIDAD;
    public static final ModConfigSpec.IntValue RECREATIVA_FE;
    public static final ModConfigSpec.IntValue TRAMPOLIN_FE;
    public static final ModConfigSpec.IntValue PISTA_FE;
    public static final ModConfigSpec.IntValue FOCO_FE;
    public static final ModConfigSpec.IntValue FOCO_ALCANCE;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();

        b.push("dinamo");
        DINAMO_FE_PER_RPM = b.comment("FE por tick que genera por cada RPM").defineInRange("fePorRpm", 1, 0, 1000);
        DINAMO_STRESS_PER_RPM = b.comment("Estres (SU) que consume por cada RPM").defineInRange("estresPorRpm", 8.0, 0.0, 10000.0);
        DINAMO_CAPACITY = b.comment("FE que puede guardar").defineInRange("capacidad", 100_000, 1, Integer.MAX_VALUE);
        b.pop();

        b.push("motor_electrico");
        MOTOR_FE_PER_RPM = b.comment("FE por tick que gasta por cada RPM").defineInRange("fePorRpm", 2, 0, 1000);
        MOTOR_STRESS_PER_RPM = b.comment("Estres (SU) que aporta por cada RPM").defineInRange("estresPorRpm", 8.0, 0.0, 10000.0);
        MOTOR_CAPACITY = b.comment("FE que puede guardar").defineInRange("capacidad", 50_000, 1, Integer.MAX_VALUE);
        b.pop();

        b.push("cable");
        CABLE_MAX_TRANSFER = b.comment("FE por tick que puede pasar por cada entrada de una red de cables").defineInRange("maxTransferencia", 10_000, 1, Integer.MAX_VALUE);
        b.pop();

        b.push("calentador");
        CALENTADOR_COST_HEATED = b.comment("FE por tick en modo calentado").defineInRange("costeCalentado", 30, 0, 100_000);
        CALENTADOR_COST_SUPERHEATED = b.comment("FE por tick en modo supercalentado").defineInRange("costeSupercalentado", 120, 0, 100_000);
        b.pop();

        b.push("bateria");
        BATERIA_CAPACITY = b.comment("FE que puede guardar").defineInRange("capacidad", 1_000_000, 1, Integer.MAX_VALUE);
        BATERIA_MAX_TRANSFER = b.comment("FE por tick que puede entrar o salir").defineInRange("maxTransferencia", 2_000, 1, Integer.MAX_VALUE);
        b.pop();

        b.push("medidor");
        MEDIDOR_REDSTONE_MAX = b.comment("FE/t con los que el medidor da la senal de redstone maxima (15)").defineInRange("feParaRedstoneMaxima", 1_000, 1, Integer.MAX_VALUE);
        b.pop();

        b.push("horno_electrico");
        HORNO_FE_PER_TICK = b.comment("FE por tick mientras funde").defineInRange("fePorTick", 20, 0, 100_000);
        HORNO_TICKS_PER_ITEM = b.comment("Ticks que tarda en fundir un objeto (un horno normal tarda 200)").defineInRange("ticksPorObjeto", 100, 1, 10_000);
        b.pop();

        b.push("bobina_tesla");
        TESLA_FE_PER_ZAP = b.comment("FE que gasta cada rayo").defineInRange("fePorRayo", 2_000, 0, Integer.MAX_VALUE);
        TESLA_DAMAGE = b.comment("Dano de cada rayo (2 = un corazon)").defineInRange("dano", 6.0, 0.0, 1000.0);
        TESLA_RANGE = b.comment("Alcance en bloques").defineInRange("alcance", 8, 1, 32);
        TESLA_CHARGE_PER_TICK = b.comment("FE por tick que da a cada objeto cargable de los jugadores cercanos").defineInRange("cargaPorTick", 500, 0, Integer.MAX_VALUE);
        b.pop();

        b.push("panel_solar");
        SOLAR_FE_PER_TICK = b.comment("FE por tick a pleno sol (de noche, con lluvia o con techo: 0)").defineInRange("fePorTick", 20, 0, 100_000);
        b.pop();

        b.push("lampara_electrica");
        LAMPARA_FE_PER_TICK = b.comment("FE por tick mientras da luz").defineInRange("fePorTick", 2, 0, 100_000);
        b.pop();

        b.push("electroiman");
        IMAN_FE_PER_TICK = b.comment("FE por tick mientras esta encendido").defineInRange("fePorTick", 10, 0, 100_000);
        IMAN_RANGE = b.comment("Alcance en bloques").defineInRange("alcance", 6, 1, 16);
        b.pop();

        b.push("trituradora_electrica");
        TRITURADORA_FE_PER_TICK = b.comment("FE por tick mientras tritura").defineInRange("fePorTick", 40, 0, 100_000);
        TRITURADORA_TICKS_PER_ITEM = b.comment("Ticks que tarda en triturar un objeto").defineInRange("ticksPorObjeto", 100, 1, 10_000);
        b.pop();

        b.push("bateria_portatil");
        BATERIA_PORTATIL_CAPACITY = b.comment("FE que puede guardar").defineInRange("capacidad", 200_000, 1, Integer.MAX_VALUE);
        BATERIA_PORTATIL_TRANSFER = b.comment("FE por tick que da a las herramientas").defineInRange("maxTransferencia", 1_000, 1, Integer.MAX_VALUE);
        b.pop();

        b.push("taladro_electrico");
        TALADRO_CAPACITY = b.comment("FE que puede guardar").defineInRange("capacidad", 100_000, 1, Integer.MAX_VALUE);
        TALADRO_FE_PER_BLOCK = b.comment("FE que gasta por cada bloque").defineInRange("fePorBloque", 50, 0, 100_000);
        TALADRO_SPEED = b.comment("Cuanto mas rapido mina que un pico de diamante").defineInRange("velocidad", 1.5, 0.1, 10.0);
        b.pop();

        b.push("generador_combustion");
        GENERADOR_FE_PER_TICK = b.comment("FE por tick mientras quema combustible").defineInRange("fePorTick", 40, 1, 100_000);
        b.pop();

        b.push("cables_de_nivel");
        CABLE_ORO_MAX_TRANSFER = b.comment("FE por tick por entrada en cables de oro").defineInRange("oro", 50_000, 1, Integer.MAX_VALUE);
        CABLE_SUPER_MAX_TRANSFER = b.comment("FE por tick por entrada en cables superconductores").defineInRange("superconductor", 1_000_000, 1, Integer.MAX_VALUE);
        b.pop();

        b.push("antena");
        ANTENA_MAX_TRANSFER = b.comment("FE por tick que puede mandar cada antena emisora").defineInRange("maxTransferencia", 5_000, 1, Integer.MAX_VALUE);
        ANTENA_RANGE = b.comment("Distancia maxima entre antenas (0 = sin limite en la misma dimension)").defineInRange("alcance", 256, 0, 100_000);
        b.pop();

        b.push("cargador");
        CARGADOR_FE_PER_TICK = b.comment("FE por tick que da al objeto que se esta cargando").defineInRange("fePorTick", 2_000, 1, Integer.MAX_VALUE);
        b.pop();

        b.push("bomba_electrica");
        BOMBA_VELOCIDAD = b.comment("Fuerza con la que empuja (igual que una bomba mecanica de Create girando a estas RPM)").defineInRange("velocidadEquivalente", 128, 1, 256);
        BOMBA_FE_PER_TICK = b.comment("FE por tick mientras bombea").defineInRange("fePorTick", 60, 0, 100_000);
        b.pop();

        b.push("motor_potente");
        MOTOR_POTENTE_FE_PER_RPM = b.comment("FE por tick que gasta por cada RPM").defineInRange("fePorRpm", 6, 0, 1000);
        MOTOR_POTENTE_STRESS_PER_RPM = b.comment("Estres (SU) que aporta por cada RPM").defineInRange("estresPorRpm", 32.0, 0.0, 10000.0);
        MOTOR_POTENTE_CAPACITY = b.comment("FE que puede guardar").defineInRange("capacidad", 200_000, 1, Integer.MAX_VALUE);
        b.pop();

        b.push("pararrayos_electrico");
        PARARRAYOS_FE_PER_RAYO = b.comment("FE que gana con cada rayo").defineInRange("fePorRayo", 500_000, 0, Integer.MAX_VALUE);
        PARARRAYOS_CAPACITY = b.comment("FE que puede guardar").defineInRange("capacidad", 2_000_000, 1, Integer.MAX_VALUE);
        PARARRAYOS_SALIDA = b.comment("FE por tick que suelta como maximo").defineInRange("maxSalida", 5_000, 1, Integer.MAX_VALUE);
        PARARRAYOS_TICKS_ENTRE_RAYOS = b.comment("Durante una tormenta, atrae un rayo de media cada estos ticks (0 = solo los rayos normales)").defineInRange("ticksEntreRayos", 1_200, 0, 1_000_000);
        b.pop();

        b.push("generador_geotermico");
        GEOTERMICO_FE_POR_LAVA = b.comment("FE por tick por cada bloque de lava (fuente) pegado").defineInRange("fePorLava", 15, 0, 100_000);
        b.pop();

        b.push("jetpack");
        JETPACK_CAPACITY = b.comment("FE que puede guardar").defineInRange("capacidad", 400_000, 1, Integer.MAX_VALUE);
        JETPACK_FE_PER_TICK = b.comment("FE por tick mientras vuelas").defineInRange("fePorTick", 25, 0, 100_000);
        b.pop();

        b.push("motosierra");
        MOTOSIERRA_CAPACITY = b.comment("FE que puede guardar").defineInRange("capacidad", 100_000, 1, Integer.MAX_VALUE);
        MOTOSIERRA_FE_PER_BLOCK = b.comment("FE que gasta por cada bloque o tronco").defineInRange("fePorBloque", 50, 0, 100_000);
        MOTOSIERRA_MAX_TRONCOS = b.comment("Troncos que tala como maximo de una vez").defineInRange("maxTroncos", 128, 1, 1024);
        b.pop();

        b.push("valla_electrica");
        VALLA_FE_PER_DESCARGA = b.comment("FE que gasta cada descarga").defineInRange("fePorDescarga", 200, 0, Integer.MAX_VALUE);
        VALLA_DAMAGE = b.comment("Dano de cada descarga (2 = un corazon)").defineInRange("dano", 4.0, 0.0, 1000.0);
        VALLA_DANA_JUGADORES = b.comment("Si tambien da descargas a los jugadores").define("danaJugadores", false);
        b.pop();

        b.push("granjas");
        GRANJA_RADIO = b.comment("Radio del area de las maquinas de granja (4 = un cuadrado de 9x9)").defineInRange("radio", 4, 1, 16);
        COSECHADORA_FE_POR_COSECHA = b.comment("FE por cada cultivo cosechado").defineInRange("cosechadoraFePorCosecha", 100, 0, Integer.MAX_VALUE);
        ACELERADOR_FE_PER_TICK = b.comment("FE por tick que gasta el acelerador de cultivos").defineInRange("aceleradorFePorTick", 40, 0, Integer.MAX_VALUE);
        ACELERADOR_TICKS_EXTRA = b.comment("Cuantos 'ticks de crecimiento' extra reparte el acelerador cada tick").defineInRange("aceleradorTicksExtra", 6, 1, 200);
        CRIADORA_FE_POR_COMIDA = b.comment("FE por cada animal alimentado").defineInRange("criadoraFePorComida", 200, 0, Integer.MAX_VALUE);
        CRIADORA_MAX_ANIMALES = b.comment("La criadora para cuando hay estos animales en su area").defineInRange("criadoraMaxAnimales", 16, 2, 256);
        ESQUILADORA_FE_POR_USO = b.comment("FE por cada oveja esquilada o cubo ordenado").defineInRange("esquiladoraFePorUso", 150, 0, Integer.MAX_VALUE);
        TALADORA_FE_POR_BLOQUE = b.comment("FE por cada bloque de arbol cortado").defineInRange("taladoraFePorBloque", 40, 0, Integer.MAX_VALUE);
        TALADORA_MAX_BLOQUES = b.comment("Bloques maximos de un arbol").defineInRange("taladoraMaxBloques", 256, 1, 4096);
        b.pop();

        b.push("tubos_objetos");
        TUBO_COBRE_OBJETOS = b.comment("Objetos que mueve el tubo de cobre cada vez").defineInRange("cobreObjetos", 8, 1, 64);
        TUBO_COBRE_TICKS = b.comment("Ticks entre cada movimiento del tubo de cobre").defineInRange("cobreTicks", 20, 1, 200);
        TUBO_ORO_OBJETOS = b.comment("Objetos que mueve el tubo de oro cada vez").defineInRange("oroObjetos", 32, 1, 64);
        TUBO_ORO_TICKS = b.comment("Ticks entre cada movimiento del tubo de oro").defineInRange("oroTicks", 10, 1, 200);
        TUBO_SUPER_OBJETOS = b.comment("Objetos que mueve el tubo superconductor cada vez").defineInRange("superObjetos", 64, 1, 64);
        TUBO_SUPER_TICKS = b.comment("Ticks entre cada movimiento del tubo superconductor").defineInRange("superTicks", 2, 1, 200);
        ANTENA_OBJETOS_FE_POR_OBJETO = b.comment("FE que gasta la antena de objetos por cada objeto enviado").defineInRange("antenaFePorObjeto", 10, 0, Integer.MAX_VALUE);
        ANTENA_OBJETOS_ALCANCE = b.comment("Distancia maxima de la antena de objetos (0 = sin limite en la misma dimension)").defineInRange("antenaObjetosAlcance", 0, 0, 1_000_000);
        b.pop();

        b.push("excavadora");
        EXCAVADORA_FE_POR_BLOQUE = b.comment("FE por cada bloque excavado").defineInRange("fePorBloque", 200, 0, Integer.MAX_VALUE);
        EXCAVADORA_TICKS_POR_BLOQUE = b.comment("Ticks que tarda en excavar cada bloque").defineInRange("ticksPorBloque", 4, 1, 200);
        EXCAVADORA_RADIO = b.comment("Radio del area que excava (4 = un cuadrado de 9x9)").defineInRange("radio", 4, 1, 16);
        b.pop();

        b.push("molino_viento");
        MOLINO_FE_MAX = b.comment("FE por tick a la altura maxima y con el cielo despejado alrededor").defineInRange("feMaximo", 60, 0, Integer.MAX_VALUE);
        MOLINO_ALTURA_MIN = b.comment("Por debajo de esta altura no genera nada").defineInRange("alturaMinima", 64, -64, 320);
        MOLINO_ALTURA_MAX = b.comment("A partir de esta altura genera el maximo").defineInRange("alturaMaxima", 160, -64, 320);
        b.pop();

        b.push("cargador_chunks");
        CARGADOR_CHUNKS_FE_POR_CHUNK = b.comment("FE por tick que gasta por cada chunk que mantiene cargado").defineInRange("fePorChunk", 10, 0, Integer.MAX_VALUE);
        CARGADOR_CHUNKS_RADIO_MAX = b.comment("Radio maximo en chunks (1 = 3x3, 2 = 5x5)").defineInRange("radioMaximo", 2, 0, 4);
        b.pop();

        b.push("enriquecedora");
        ENRIQ_FE_PER_TICK = b.comment("FE por tick mientras trabaja").defineInRange("fePorTick", 60, 0, Integer.MAX_VALUE);
        ENRIQ_TICKS = b.comment("Ticks que tarda cada mineral").defineInRange("ticks", 100, 1, 10000);
        ENRIQ_MULT_MINERAL = b.comment("Lingotes por cada mineral (bloque)").defineInRange("porMineral", 3, 1, 16);
        ENRIQ_MULT_CRUDO = b.comment("Lingotes por cada mineral en bruto (hierro en bruto...)").defineInRange("porCrudo", 2, 1, 16);
        b.pop();

        b.push("bateria_litio");
        BATERIA_LITIO_CAPACITY = b.comment("FE que guarda").defineInRange("capacidad", 10_000_000, 1, Integer.MAX_VALUE);
        BATERIA_LITIO_MAX_TRANSFER = b.comment("FE por tick que puede meter o sacar").defineInRange("maxTransferencia", 100_000, 1, Integer.MAX_VALUE);
        b.pop();

        b.push("armadura_electrica");
        ARMADURA_CAPACITY = b.comment("FE que guarda cada pieza").defineInRange("capacidad", 200_000, 1, Integer.MAX_VALUE);
        ARMADURA_FE_CASCO = b.comment("FE por tick del casco (vision nocturna)").defineInRange("feCasco", 2, 0, Integer.MAX_VALUE);
        ARMADURA_FE_PANTALONES = b.comment("FE por tick de los pantalones mientras corres").defineInRange("fePantalones", 5, 0, Integer.MAX_VALUE);
        ARMADURA_FE_BOTAS_CAIDA = b.comment("FE por cada punto de dano de caida que evitan las botas").defineInRange("feBotasPorDano", 500, 0, Integer.MAX_VALUE);
        b.pop();

        b.push("lanzarrayos");
        LANZARRAYOS_CAPACITY = b.comment("FE que guarda").defineInRange("capacidad", 100_000, 1, Integer.MAX_VALUE);
        LANZARRAYOS_FE = b.comment("FE por disparo").defineInRange("fePorDisparo", 1000, 0, Integer.MAX_VALUE);
        LANZARRAYOS_ALCANCE = b.comment("Alcance en bloques").defineInRange("alcance", 24, 1, 64);
        LANZARRAYOS_DANO = b.comment("Dano por disparo (2 = un corazon)").defineInRange("dano", 10.0, 0.0, 1000.0);
        b.pop();

        b.push("cargador_inalambrico");
        INALAMBRICO_RADIO = b.comment("Distancia a la que carga a los jugadores").defineInRange("radio", 16, 1, 64);
        INALAMBRICO_FE_PER_TICK = b.comment("FE por tick que da a cada objeto").defineInRange("fePorTick", 1000, 1, Integer.MAX_VALUE);
        b.pop();

        b.push("autocrafteo");
        AUTOCRAFTEO_FE = b.comment("FE por cada vez que fabrica").defineInRange("fePorCrafteo", 200, 0, Integer.MAX_VALUE);
        AUTOCRAFTEO_TICKS = b.comment("Ticks entre un crafteo y el siguiente").defineInRange("ticks", 10, 1, 1000);
        b.pop();

        b.push("almacen");
        ALMACEN_TIPOS = b.comment("Cuantos objetos distintos guarda").defineInRange("tipos", 64, 1, 1024);
        ALMACEN_POR_TIPO = b.comment("Cuantos guarda de cada objeto").defineInRange("porTipo", 32_768, 64, Integer.MAX_VALUE);
        ALMACEN_FE_PER_TICK = b.comment("FE por tick para estar encendido").defineInRange("fePorTick", 5, 0, Integer.MAX_VALUE);
        b.pop();

        b.push("matadero");
        MATADERO_FE_POR_GOLPE = b.comment("FE por cada golpe").defineInRange("fePorGolpe", 300, 0, Integer.MAX_VALUE);
        MATADERO_RADIO = b.comment("Radio del area (2 = 5x5)").defineInRange("radio", 2, 1, 8);
        MATADERO_DANO = b.comment("Dano de cada golpe").defineInRange("dano", 8.0, 0.0, 1000.0);
        b.pop();

        b.push("hidrogeno");
        ELECTROLIZADOR_FE_PER_TICK = b.comment("FE por tick del electrolizador").defineInRange("electrolizadorFe", 100, 0, Integer.MAX_VALUE);
        ELECTROLIZADOR_MB_PER_TICK = b.comment("mB de agua que convierte en hidrogeno cada tick").defineInRange("electrolizadorMb", 25, 1, 1000);
        GEN_HIDROGENO_FE_PER_TICK = b.comment("FE por tick que genera el generador de hidrogeno").defineInRange("generadorFe", 120, 0, Integer.MAX_VALUE);
        GEN_HIDROGENO_MB_PER_TICK = b.comment("mB de hidrogeno que quema cada tick").defineInRange("generadorMb", 40, 1, 1000);
        b.pop();

        b.push("teletransportador");
        TELE_FE_BASE = b.comment("FE por cada viaje").defineInRange("feBase", 5000, 0, Integer.MAX_VALUE);
        TELE_FE_POR_BLOQUE = b.comment("FE extra por cada bloque de distancia").defineInRange("fePorBloque", 20, 0, Integer.MAX_VALUE);
        TELE_FE_OTRA_DIMENSION = b.comment("FE por viajar a otra dimension").defineInRange("feOtraDimension", 100_000, 0, Integer.MAX_VALUE);
        b.pop();

        b.push("ascensor");
        ASCENSOR_FE_BASE = b.comment("FE por cada viaje del ascensor").defineInRange("feBase", 500, 0, Integer.MAX_VALUE);
        ASCENSOR_FE_POR_BLOQUE = b.comment("FE extra por cada bloque que sube o baja").defineInRange("fePorBloque", 50, 0, Integer.MAX_VALUE);
        ASCENSOR_VELOCIDAD = b.comment("Bloques por tick (0.25 = 5 bloques por segundo)").defineInRange("velocidad", 0.25, 0.05, 2.0);
        b.pop();

        b.push("mejoras");
        MEJORAS_MAXIMO = b.comment("Cuantas mejoras de cada tipo caben en una maquina").defineInRange("maximo", 4, 1, 16);
        MEJORA_AREA = b.comment("Bloques de radio que suma cada mejora de area").defineInRange("area", 2, 1, 16);
        MEJORA_EFICIENCIA = b.comment("Porcentaje de energia que ahorra cada mejora de eficiencia").defineInRange("eficiencia", 20, 1, 25);
        b.pop();

        b.push("reactor_fusion");
        REACTOR_FE_ENCENDIDO = b.comment("FE que necesita tener guardados para encenderse").defineInRange("feEncendido", 1_000_000, 0, Integer.MAX_VALUE);
        REACTOR_FE_PER_TICK = b.comment("FE por tick que genera encendido").defineInRange("fePorTick", 4000, 0, Integer.MAX_VALUE);
        REACTOR_MB_PER_TICK = b.comment("mB de hidrogeno que quema cada tick").defineInRange("mbPorTick", 20, 1, 1000);
        b.pop();

        b.push("invernadero");
        INVERNADERO_FE_PER_TICK = b.comment("FE por tick mientras crece").defineInRange("fePorTick", 40, 0, Integer.MAX_VALUE);
        INVERNADERO_TICKS = b.comment("Ticks que tarda cada cosecha").defineInRange("ticks", 600, 20, 100000);
        b.pop();

        b.push("escudo");
        ESCUDO_RADIO = b.comment("Radio del escudo en bloques").defineInRange("radio", 16, 2, 64);
        ESCUDO_FE_PER_TICK = b.comment("FE por tick encendido").defineInRange("fePorTick", 50, 0, Integer.MAX_VALUE);
        ESCUDO_FE_EMPUJON = b.comment("FE por cada monstruo que echa").defineInRange("fePorEmpujon", 50, 0, Integer.MAX_VALUE);
        b.pop();

        b.push("radar");
        RADAR_FE = b.comment("FE por cada uso del radar de minerales").defineInRange("fePorUso", 500, 0, Integer.MAX_VALUE);
        RADAR_RADIO = b.comment("Radio en bloques").defineInRange("radio", 16, 4, 48);
        b.pop();

        b.push("espada_electrica");
        ESPADA_FE = b.comment("FE por golpe cargado").defineInRange("fePorGolpe", 100, 0, Integer.MAX_VALUE);
        ESPADA_DANO_EXTRA = b.comment("Dano extra de la descarga (2 = un corazon)").defineInRange("danoExtra", 5.0, 0.0, 1000.0);
        b.pop();

        b.push("reciclador");
        RECICLADOR_FE_PER_TICK = b.comment("FE por tick mientras recicla").defineInRange("fePorTick", 20, 0, Integer.MAX_VALUE);
        RECICLADOR_TICKS = b.comment("Ticks por objeto").defineInRange("ticks", 20, 1, 10000);
        RECICLADOR_PROBABILIDAD = b.comment("Probabilidad (%) de sacar chatarra de cada objeto").defineInRange("probabilidad", 50, 1, 100);
        b.pop();

        b.push("iman");
        IMAN_RADIO = b.comment("Distancia a la que atrae objetos").defineInRange("radio", 8, 1, 32);
        IMAN_FE_POR_OBJETO = b.comment("FE por cada objeto atraido").defineInRange("fePorObjeto", 5, 0, Integer.MAX_VALUE);
        b.pop();

        b.push("horno_arco");
        HORNO_ARCO_FE_PER_TICK = b.comment("FE por tick mientras funde").defineInRange("fePorTick", 80, 0, Integer.MAX_VALUE);
        HORNO_ARCO_TICKS = b.comment("Ticks por lingote de acero").defineInRange("ticks", 200, 1, 100000);
        b.pop();

        b.push("torreta_laser");
        TORRETA_RADIO = b.comment("Alcance en bloques").defineInRange("radio", 16, 2, 64);
        TORRETA_DANO = b.comment("Dano por disparo (2 = un corazon)").defineInRange("dano", 6.0, 0.0, 1000.0);
        TORRETA_FE_DISPARO = b.comment("FE por disparo").defineInRange("fePorDisparo", 400, 0, Integer.MAX_VALUE);
        TORRETA_CADENCIA = b.comment("Ticks entre disparos").defineInRange("cadencia", 10, 1, 200);
        b.pop();

        b.push("congelador");
        CONGELADOR_FE_PER_TICK = b.comment("FE por tick mientras congela").defineInRange("fePorTick", 30, 0, Integer.MAX_VALUE);
        CONGELADOR_TICKS = b.comment("Ticks por bloque").defineInRange("ticks", 40, 1, 100000);
        CONGELADOR_MB_HIELO = b.comment("mB de agua por cada bloque de hielo").defineInRange("mbPorHielo", 1000, 1, 8000);
        b.pop();

        b.push("replicador");
        REPLICADOR_FE_BASE = b.comment("FE por copia de un objeto normal (los raros cuestan mas)").defineInRange("feBase", 500_000, 1, Integer.MAX_VALUE / 64);
        REPLICADOR_FE_PER_TICK = b.comment("FE por tick que gasta como mucho mientras copia").defineInRange("fePorTick", 20_000, 1, Integer.MAX_VALUE);
        b.pop();

        b.push("drones");
        DRON_ALCANCE = b.comment("Distancia maxima entre plataformas").defineInRange("alcance", 256, 8, 4096);
        DRON_FE_BASE = b.comment("FE por viaje").defineInRange("fePorViaje", 200, 0, Integer.MAX_VALUE);
        DRON_FE_POR_BLOQUE = b.comment("FE extra por bloque de distancia").defineInRange("fePorBloque", 10, 0, Integer.MAX_VALUE);
        DRON_VELOCIDAD = b.comment("Bloques por tick").defineInRange("velocidad", 0.6, 0.1, 4.0);
        b.pop();

        b.push("multiherramienta");
        MULTI_CAPACIDAD = b.comment("FE que guarda").defineInRange("capacidad", 1_000_000, 1, Integer.MAX_VALUE);
        MULTI_FE_POR_BLOQUE = b.comment("FE por bloque roto").defineInRange("fePorBloque", 50, 0, Integer.MAX_VALUE);
        b.pop();

        b.push("gancho");
        GANCHO_ALCANCE = b.comment("Distancia maxima").defineInRange("alcance", 32, 4, 128);
        GANCHO_FE_POR_TICK = b.comment("FE por tick mientras tira").defineInRange("fePorTick", 20, 0, Integer.MAX_VALUE);
        b.pop();

        b.push("neon");
        NEON_FE_PER_TICK = b.comment("FE por tick de cada tubo de neon encendido").defineInRange("fePorTick", 1, 0, 1000);
        b.pop();

        b.push("torres_alta_tension");
        TORRE_ALCANCE = b.comment("Distancia maxima entre dos torres unidas").defineInRange("alcance", 32, 4, 128);
        TORRE_MAX_TRANSFER = b.comment("FE por tick que pasan por las torres y la celosia").defineInRange("maxTransferencia", 100_000, 1, Integer.MAX_VALUE);
        TORRE_MAX_ENLACES = b.comment("Cables que puede tener cada torre").defineInRange("maxCables", 6, 1, 32);
        b.pop();

        b.push("turbina_hidraulica");
        TURBINA_FE_FLUYENDO = b.comment("FE por tick por cada lado con agua corriendo").defineInRange("fePorAguaCorriendo", 8, 0, 100_000);
        TURBINA_FE_CAYENDO = b.comment("FE por tick por cada lado con agua cayendo (cascada)").defineInRange("fePorAguaCayendo", 24, 0, 100_000);
        b.pop();

        b.push("patinete");
        PATINETE_CAPACIDAD = b.comment("FE que guarda").defineInRange("capacidad", 100_000, 1, Integer.MAX_VALUE);
        PATINETE_FE_POR_TICK = b.comment("FE por tick mientras anda").defineInRange("fePorTick", 4, 0, 100_000);
        PATINETE_VELOCIDAD = b.comment("Velocidad maxima en bloques por tick").defineInRange("velocidad", 0.5, 0.05, 2.0);
        b.pop();

        b.push("robot");
        ROBOT_CAPACIDAD = b.comment("FE que guarda").defineInRange("capacidad", 200_000, 1, Integer.MAX_VALUE);
        ROBOT_FE_POR_TICK = b.comment("FE por tick mientras esta encendido").defineInRange("fePorTick", 2, 0, 100_000);
        ROBOT_FE_POR_GOLPE = b.comment("FE por cada golpe").defineInRange("fePorGolpe", 50, 0, 100_000);
        ROBOT_DANO = b.comment("Dano por golpe (2 = un corazon)").defineInRange("dano", 6.0, 0.0, 1000.0);
        b.pop();

        b.push("encantadora");
        ENCANTADORA_FE_POR_NIVEL = b.comment("FE por cada nivel de encantamiento").defineInRange("fePorNivel", 60_000, 0, Integer.MAX_VALUE / 10);
        b.pop();

        b.push("clonadora");
        CLONADORA_FE = b.comment("FE por cada copia").defineInRange("fePorCopia", 40_000, 0, Integer.MAX_VALUE);
        CLONADORA_TICKS = b.comment("Ticks entre copias").defineInRange("ticks", 400, 20, 100_000);
        CLONADORA_MAX_CERCA = b.comment("No hace mas copias si ya hay tantos de ese bicho cerca").defineInRange("maxCerca", 6, 1, 64);
        b.pop();

        b.push("controlador_clima");
        CLIMA_FE_TIEMPO = b.comment("FE por cambiar el tiempo (despejar, lluvia, tormenta)").defineInRange("feTiempo", 500_000, 0, Integer.MAX_VALUE);
        CLIMA_FE_HORA = b.comment("FE por hacer de dia o de noche").defineInRange("feHora", 1_000_000, 0, Integer.MAX_VALUE);
        b.pop();

        b.push("alarma");
        SENSOR_RADIO = b.comment("Distancia a la que ve el sensor de movimiento").defineInRange("radioSensor", 6, 1, 32);
        SENSOR_FE_PER_TICK = b.comment("FE por tick del sensor").defineInRange("feSensor", 1, 0, 10_000);
        SIRENA_FE_PER_TICK = b.comment("FE por tick de la sirena sonando").defineInRange("feSirena", 5, 0, 10_000);
        b.pop();

        b.push("granja_solar");
        SOLAR_AVANZADO_FE = b.comment("FE por tick del panel solar avanzado a pleno sol").defineInRange("feAvanzado", 80, 0, 1_000_000);
        SOLAR_GIGANTE_FE = b.comment("FE por tick del panel solar gigante a pleno sol").defineInRange("feGigante", 300, 0, 1_000_000);
        b.pop();

        b.push("biocombustible");
        FERMENTADOR_FE_PER_TICK = b.comment("FE por tick del fermentador").defineInRange("feFermentador", 10, 0, 100_000);
        FERMENTADOR_TICKS = b.comment("Ticks por planta").defineInRange("ticks", 40, 1, 10_000);
        FERMENTADOR_MB_POR_PLANTA = b.comment("mB de biocombustible por planta (se multiplica por lo que vale en el compostador)").defineInRange("mbPorPlanta", 200, 1, 8000);
        GEN_BIO_MB_PER_TICK = b.comment("mB por tick que quema el generador").defineInRange("mbPorTick", 2, 1, 1000);
        GEN_BIO_FE_PER_TICK = b.comment("FE por tick que da el generador").defineInRange("fePorTick", 120, 0, 1_000_000);
        b.pop();

        b.push("bateria_gigante");
        BATERIA_GIGANTE_CELDA = b.comment("FE que guarda cada celda de batería").defineInRange("feCelda", 4_000_000, 1, 1_000_000_000);
        BATERIA_GIGANTE_CELDA_ANTI = b.comment("FE que guarda cada celda de antimateria").defineInRange("feCeldaAntimateria", 64_000_000, 1, 1_000_000_000);
        BATERIA_GIGANTE_TRANSFER = b.comment("FE por tick que entra o sale por cada puerto").defineInRange("transferencia", 1_000_000, 1, 1_000_000_000);
        b.pop();

        b.push("torre_solar");
        HELIO_FE_POR_ESPEJO = b.comment("FE por tick que da cada espejo que apunta al receptor").defineInRange("fePorEspejo", 40, 0, 100_000);
        HELIO_MAX_ESPEJOS = b.comment("Espejos como máximo por receptor").defineInRange("maxEspejos", 64, 1, 1_024);
        HELIO_ALCANCE = b.comment("Distancia máxima entre espejo y receptor").defineInRange("alcance", 16, 2, 64);
        b.pop();

        b.push("aerogenerador");
        AERO_FE_MAX = b.comment("FE por tick a gran altura").defineInRange("feMax", 600, 0, 1_000_000);
        AERO_MIN_MASTIL = b.comment("Bloques de mástil necesarios debajo de la góndola").defineInRange("mastilMinimo", 8, 1, 64);
        b.pop();

        b.push("presa");
        PRESA_FE_POR_BLOQUE = b.comment("FE por tick por cada bloque de altura de agua detrás de una compuerta").defineInRange("fePorBloque", 10, 0, 100_000);
        b.pop();

        b.push("fundicion");
        FUNDICION_FE_PER_TICK = b.comment("FE por tick mientras funde").defineInRange("fePorTick", 200, 0, 1_000_000);
        FUNDICION_TICKS = b.comment("Ticks que tarda en fundir cada objeto").defineInRange("ticks", 20, 1, 10_000);
        COLADA_TICKS = b.comment("Ticks que tarda un lingote en enfriarse en la mesa de colada").defineInRange("ticksColada", 40, 1, 10_000);
        b.pop();

        b.push("acelerador");
        ACEL_FE_PER_TICK = b.comment("FE por tick del acelerador").defineInRange("fePorTick", 4_000, 0, 10_000_000);
        ACEL_MIN_ANILLO = b.comment("Imanes mínimos del anillo").defineInRange("anilloMinimo", 16, 4, 1_024);
        ACEL_MAX_ANILLO = b.comment("Imanes máximos del anillo").defineInRange("anilloMaximo", 256, 8, 4_096);
        ACEL_PROGRESO = b.comment("Trabajo para hacer una antimateria (cada tick suma el largo del anillo)").defineInRange("progreso", 19_200, 1, 100_000_000);
        b.pop();

        b.push("tesla_gigante");
        TESLA_G_MIN_ESPIRAS = b.comment("Espiras mínimas").defineInRange("espirasMinimas", 3, 1, 16);
        TESLA_G_RADIO_BASE = b.comment("Radio base (cada espira suma 4)").defineInRange("radioBase", 8, 1, 64);
        TESLA_G_FE_RAYO = b.comment("FE por rayo").defineInRange("feRayo", 2_000, 0, 1_000_000);
        TESLA_G_DANO = b.comment("Daño por rayo").defineInRange("dano", 8, 0, 1_000);
        TESLA_G_CARGA = b.comment("FE que carga a cada objeto del jugador cada medio segundo").defineInRange("carga", 20_000, 0, 10_000_000);
        b.pop();

        b.push("cupula");
        CUPULA_RADIO_BASE = b.comment("Radio de la cúpula sin amplificadores (cada uno suma 2)").defineInRange("radioBase", 8, 1, 64);
        CUPULA_FE_POR_BLOQUE = b.comment("FE por tick por cada bloque de radio").defineInRange("fePorBloque", 10, 0, 100_000);
        b.pop();

        b.push("petroleo");
        PETROLEO_FE_PER_TICK = b.comment("FE por tick de la bomba de petróleo").defineInRange("feBomba", 40, 0, 100_000);
        PETROLEO_MB_MAX = b.comment("mB por tick en un chunk con 100% de petróleo").defineInRange("mbMax", 20, 1, 1_000);
        DESTILACION_MIN_SECCIONES = b.comment("Secciones mínimas de la torre de destilación").defineInRange("seccionesMinimas", 2, 1, 6);
        DESTILACION_FE_POR_SECCION = b.comment("FE por tick por cada sección").defineInRange("fePorSeccion", 40, 0, 100_000);
        DESTILACION_MB_POR_SECCION = b.comment("mB de petróleo por tick por cada sección").defineInRange("mbPorSeccion", 5, 1, 1_000);
        DESTILACION_MB_PLASTICO = b.comment("mB de petróleo destilado por cada plástico").defineInRange("mbPlastico", 1_000, 1, 100_000);
        GEN_GASOLINA_MB_PER_TICK = b.comment("mB por tick que quema el generador de gasolina").defineInRange("mbGasolina", 2, 1, 1_000);
        GEN_GASOLINA_FE_PER_TICK = b.comment("FE por tick del generador de gasolina").defineInRange("feGasolina", 300, 0, 1_000_000);
        b.pop();

        // v0.15
        b.push("fision");
        FISION_FE_POR_BARRA = b.comment("FE por tick de cada barra de combustible sola").defineInRange("fePorBarra", 300, 0, 1_000_000);
        FISION_BONUS_VECINA = b.comment("% extra de energía (y de calor) por cada barra de combustible vecina").defineInRange("bonusVecina", 50, 0, 1_000);
        FISION_COMBUSTIBLE = b.comment("Ticks que dura un lingote de uranio en una barra").defineInRange("ticksPorLingote", 20_000, 1, 10_000_000);
        FISION_AGUA_ENFRIA = b.comment("Calor que quita cada mB de agua").defineInRange("calorPorMbAgua", 4, 1, 1_000);
        FISION_EXPLOTA = b.comment("Si el reactor explota al pasar de 1000 grados (si no, solo se funde y suelta residuos)").define("explota", true);
        b.pop();

        b.push("radiacion");
        RADIACION_ACTIVA = b.comment("Si la radiación hace daño a los jugadores sin traje").define("activa", true);
        b.pop();

        b.push("satelite");
        SATELITE_FE = b.comment("FE por tick que manda cada satélite a su antena").defineInRange("fePorSatelite", 1_500, 0, 10_000_000);
        COHETE_GASOLINA = b.comment("mB de gasolina para lanzar un cohete").defineInRange("gasolinaCohete", 4_000, 0, 64_000);
        b.pop();

        b.push("coche");
        COCHE_CAPACIDAD = b.comment("FE de la batería del coche").defineInRange("capacidad", 1_000_000, 1_000, 100_000_000);
        COCHE_FE_POR_TICK = b.comment("FE por tick mientras anda").defineInRange("fePorTick", 20, 0, 100_000);
        COCHE_VELOCIDAD = b.comment("Velocidad máxima en bloques por tick").defineInRange("velocidad", 0.55, 0.05, 3.0);
        POSTE_CARGA = b.comment("FE por tick que da el poste de carga a cada vehículo").defineInRange("posteCarga", 2_000, 0, 10_000_000);
        b.pop();

        b.push("impresora");
        IMPRESORA_FE = b.comment("FE por tick mientras imprime").defineInRange("fePorTick", 60, 0, 1_000_000);
        IMPRESORA_TICKS = b.comment("Ticks que tarda cada pieza").defineInRange("ticks", 100, 1, 100_000);
        b.pop();

        b.push("herramientas");
        VARITA_FE = b.comment("FE por cada bloque que pone la varita de construcción").defineInRange("feVarita", 50, 0, 1_000_000);
        VARITA_MAX = b.comment("Bloques que pone la varita como mucho de una vez").defineInRange("maxVarita", 64, 1, 1_024);
        RAILGUN_FE = b.comment("FE por disparo del cañón de riel").defineInRange("feRailgun", 5_000, 0, 10_000_000);
        RAILGUN_DANO = b.comment("Daño del cañón de riel cargado del todo").defineInRange("danoRailgun", 30, 0, 1_000);
        RAILGUN_ALCANCE = b.comment("Alcance del cañón de riel en bloques").defineInRange("alcanceRailgun", 64, 4, 256);
        b.pop();

        b.push("superordenador");
        SUPER_FE_POR_TICK = b.comment("FE por tick que gasta el superordenador").defineInRange("fePorTick", 4_000, 1, 100_000_000);
        SUPER_FE_ESMERALDA = b.comment("FE que cuesta cada esmeralda").defineInRange("fePorEsmeralda", 2_000_000, 1, 2_000_000_000);
        b.pop();

        // v0.16
        b.push("mochila");
        MOCHILA_FE_POR_OBJETO = b.comment("FE que gasta la mochila por cada montón que recoge sola").defineInRange("fePorObjeto", 5, 0, 100_000);
        b.pop();

        b.push("red");
        RED_FE_PER_TICK = b.comment("FE por tick de la terminal de la red de almacenamiento").defineInRange("fePorTick", 4, 0, 100_000);
        MANDO_FE = b.comment("FE que gasta el mando inalámbrico cada vez que abre la terminal").defineInRange("feMando", 250, 0, 1_000_000);
        b.pop();

        b.push("reparador");
        REPARADOR_FE = b.comment("FE por cada punto de durabilidad reparado").defineInRange("fePorPunto", 40, 0, 1_000_000);
        REPARADOR_PUNTOS = b.comment("Puntos de durabilidad que repara por tick").defineInRange("puntosPorTick", 1, 1, 1_000);
        b.pop();

        b.push("experiencia");
        BOTELLA_XP = b.comment("Puntos de experiencia que cuesta cada frasco de experiencia del banco").defineInRange("puntosPorFrasco", 11, 1, 10_000);
        b.pop();

        b.push("aspiradora");
        ASPIRADORA_RADIO = b.comment("Radio en bloques de la aspiradora (las mejoras de área suman)").defineInRange("radio", 6, 1, 32);
        ASPIRADORA_FE = b.comment("FE por cada montón que recoge").defineInRange("fePorMonton", 20, 0, 100_000);
        b.pop();

        b.push("generadorBloques");
        GENBLOQUES_VELOCIDAD = b.comment("% de velocidad del generador de bloques (100 = normal)").defineInRange("velocidad", 100, 1, 10_000);
        b.pop();

        b.push("inhibidor");
        INHIBIDOR_RADIO = b.comment("Radio en bloques que protege el inhibidor de explosiones").defineInRange("radio", 16, 1, 128);
        INHIBIDOR_FE_TICK = b.comment("FE por tick mientras está encendido").defineInRange("fePorTick", 5, 0, 100_000);
        INHIBIDOR_FE_EXPLOSION = b.comment("FE que gasta cada explosión que para").defineInRange("fePorExplosion", 2_000, 0, 10_000_000);
        b.pop();

        b.push("tumba");
        TUMBA_ACTIVA = b.comment("Si al morir tus cosas se guardan en una tumba").define("activa", true);
        b.pop();

        b.push("alquimista");
        ALQUIMISTA_FE = b.comment("FE por tick mientras hace pociones").defineInRange("fePorTick", 20, 0, 1_000_000);
        ALQUIMISTA_TICKS = b.comment("Ticks que tarda cada paso (el soporte para pociones tarda 400)").defineInRange("ticksPorPaso", 100, 1, 100_000);
        b.pop();

        // v0.17
        b.push("pescador");
        PESCADOR_FE = b.comment("FE por tick mientras pesca").defineInRange("fePorTick", 10, 0, 1_000_000);
        PESCADOR_TICKS = b.comment("Ticks que tarda en pescar algo sin Atracción (la caña normal tarda entre 100 y 600)").defineInRange("ticksPorPez", 300, 1, 100_000);
        b.pop();

        b.push("desencantador");
        DESENCANTADOR_FE = b.comment("FE por tick mientras saca un encantamiento").defineInRange("fePorTick", 40, 0, 1_000_000);
        DESENCANTADOR_TICKS = b.comment("Ticks que tarda en pasar cada encantamiento a un libro").defineInRange("ticksPorEncantamiento", 100, 1, 100_000);
        b.pop();

        b.push("comerciante");
        COMERCIANTE_FE = b.comment("FE por tick mientras comercia").defineInRange("fePorTick", 10, 0, 1_000_000);
        COMERCIANTE_TICKS = b.comment("Ticks que tarda cada trato").defineInRange("ticksPorTrato", 40, 1, 100_000);
        b.pop();

        b.push("autocrafteoRed");
        AUTOCRAFTEO_RED_FE = b.comment("FE que gasta la terminal por cada crafteo que hace sola").defineInRange("fePorCrafteo", 20, 0, 1_000_000);
        AUTOCRAFTEO_RED_MAX = b.comment("Crafteos como mucho en cada pedido (contando las piezas intermedias)").defineInRange("maxCrafteos", 1024, 1, 100_000);
        b.pop();

        b.push("puertosRed");
        PUERTO_RED_FE = b.comment("FE por cada objeto que mueven el importador y el exportador").defineInRange("fePorObjeto", 2, 0, 100_000);
        PUERTO_RED_POR_VEZ = b.comment("Objetos que mueven cada medio segundo (las mejoras de velocidad lo multiplican)").defineInRange("porVez", 16, 1, 4096);
        b.pop();

        b.push("holograma");
        HOLOGRAMA_FE = b.comment("FE por tick de la mesa holográfica encendida").defineInRange("fePorTick", 8, 0, 1_000_000);
        b.pop();

        b.push("iluminador");
        ILUMINADOR_RADIO = b.comment("Radio en bloques del iluminador (las mejoras de área suman)").defineInRange("radio", 16, 1, 64);
        ILUMINADOR_FE = b.comment("FE por cada antorcha que pone").defineInRange("fePorAntorcha", 50, 0, 1_000_000);
        ILUMINADOR_LUZ = b.comment("Pone antorchas donde la luz de bloques es esta o menos (los monstruos salen con 0)").defineInRange("luzMaxima", 0, 0, 14);
        b.pop();

        b.push("comedero");
        COMEDERO_FE = b.comment("FE del casco por cada vez que te da de comer").defineInRange("fePorComida", 50, 0, 1_000_000);
        b.pop();

        // v0.18
        b.push("yunqueElectrico");
        YUNQUE_FE = b.comment("FE por tick mientras junta un libro con un objeto").defineInRange("fePorTick", 40, 0, 1_000_000);
        YUNQUE_TICKS = b.comment("Ticks que tarda cada vez").defineInRange("ticks", 60, 1, 100_000);
        b.pop();

        b.push("apicultor");
        APICULTOR_FE = b.comment("FE por cada colmena que vacía").defineInRange("fePorColmena", 200, 0, 1_000_000);
        APICULTOR_RADIO = b.comment("Radio en bloques en el que busca colmenas (las mejoras de área suman)").defineInRange("radio", 5, 1, 32);
        b.pop();

        b.push("hormigonera");
        HORMIGONERA_FE = b.comment("FE por tick mientras trabaja").defineInRange("fePorTick", 10, 0, 1_000_000);
        HORMIGONERA_TICKS = b.comment("Ticks por cada bloque de hormigón").defineInRange("ticksPorBloque", 8, 1, 100_000);
        HORMIGONERA_AGUA = b.comment("mB de agua por cada bloque de hormigón").defineInRange("aguaPorBloque", 25, 0, 1000);
        b.pop();

        b.push("compactador");
        COMPACTADOR_FE = b.comment("FE por cada vez que compacta o separa").defineInRange("fePorVez", 10, 0, 1_000_000);
        COMPACTADOR_TICKS = b.comment("Ticks entre una vez y la siguiente").defineInRange("ticks", 10, 1, 100_000);
        b.pop();

        b.push("cultivadorAmatista");
        AMATISTA_FE = b.comment("FE por cada empujón de crecimiento a un brote de amatista").defineInRange("fePorEmpujon", 40, 0, 1_000_000);
        AMATISTA_RADIO = b.comment("Radio en bloques en el que busca amatista (las mejoras de área suman)").defineInRange("radio", 4, 1, 32);
        AMATISTA_TICKS = b.comment("Ticks entre empujón y empujón (la amatista normal recibe uno cada ~1.400)").defineInRange("ticks", 20, 1, 100_000);
        b.pop();

        b.push("balizaRegreso");
        BALIZA_FE = b.comment("FE por viaje en la misma dimensión").defineInRange("fePorViaje", 20_000, 0, 10_000_000);
        BALIZA_FE_DIMENSION = b.comment("FE por viaje a otra dimensión").defineInRange("fePorViajeDimension", 100_000, 0, 10_000_000);
        BALIZA_ESPERA = b.comment("Segundos de espera entre un viaje y el siguiente").defineInRange("espera", 10, 0, 3600);
        b.pop();

        b.push("minimapa");
        MINIMAPA_FE = b.comment("FE del casco por segundo con el minimapa encendido").defineInRange("fePorSegundo", 10, 0, 1_000_000);
        b.pop();

        b.push("propulsor");
        PROPULSOR_FE = b.comment("FE por tick mientras empuja").defineInRange("fePorTick", 60, 0, 1_000_000);
        b.pop();

        b.push("bombaMano");
        BOMBA_MANO_FE = b.comment("FE por cada bloque de líquido que recoge o pone").defineInRange("fePorBloque", 20, 0, 1_000_000);
        BOMBA_MANO_RADIO = b.comment("Hasta dónde llega desde el bloque que tocas").defineInRange("radio", 12, 1, 64);
        BOMBA_MANO_CUBOS = b.comment("Cubos que caben dentro").defineInRange("cubos", 128, 1, 100_000);
        b.pop();

        // v0.19
        b.push("ventiladorElectrico");
        VENTILADOR_FE = b.comment("FE/t mientras procesa").defineInRange("fePorTick", 20, 0, 1_000_000);
        VENTILADOR_TICKS = b.comment("Ticks por objeto").defineInRange("ticks", 20, 1, 10_000);
        b.pop();
        b.push("prensaElectrica");
        PRENSA_FE = b.comment("FE/t mientras prensa").defineInRange("fePorTick", 20, 0, 1_000_000);
        PRENSA_TICKS = b.comment("Ticks por objeto").defineInRange("ticks", 20, 1, 10_000);
        b.pop();
        b.push("mezcladoraElectrica");
        MEZCLADORA_FE = b.comment("FE/t mientras mezcla sin calor (con calor x2, con supercalor x4)").defineInRange("fePorTick", 20, 0, 1_000_000);
        MEZCLADORA_TICKS = b.comment("Ticks mínimos por mezcla").defineInRange("ticks", 40, 1, 10_000);
        b.pop();
        b.push("rompedor");
        ROMPEDOR_FE = b.comment("FE por bloque roto").defineInRange("fePorBloque", 100, 0, 1_000_000);
        ROMPEDOR_TICKS = b.comment("Ticks entre bloque y bloque").defineInRange("ticks", 10, 1, 10_000);
        b.pop();
        b.push("colocador");
        COLOCADOR_FE = b.comment("FE por bloque puesto").defineInRange("fePorBloque", 50, 0, 1_000_000);
        COLOCADOR_TICKS = b.comment("Ticks entre bloque y bloque").defineInRange("ticks", 5, 1, 10_000);
        b.pop();
        b.push("localizador");
        LOCALIZAR_FE = b.comment("FE de la terminal por cada búsqueda").defineInRange("fe", 100, 0, 1_000_000);
        b.pop();
        b.push("pecheraElectrica");
        PECHERA_FE_DANO = b.comment("FE por cada punto de daño que para el escudo").defineInRange("fePorDano", 1000, 0, 1_000_000);
        PECHERA_ABSORBE = b.comment("Porcentaje del daño que para el escudo").defineInRange("porcentaje", 80, 0, 100);
        b.pop();
        b.push("moduloFundidor");
        FUNDIDOR_FE = b.comment("FE extra por cada objeto fundido").defineInRange("fePorObjeto", 20, 0, 1_000_000);
        b.pop();
        b.push("moduloVisor");
        VISOR_FE = b.comment("FE del casco por segundo").defineInRange("fePorSegundo", 20, 0, 1_000_000);
        VISOR_RADIO = b.comment("Hasta dónde se ven los bichos").defineInRange("radio", 32, 4, 128);
        b.pop();
        b.push("dobleSalto");
        DOBLE_SALTO_FE = b.comment("FE de los pantalones por cada salto en el aire").defineInRange("fePorSalto", 200, 0, 1_000_000);
        b.pop();
        b.push("escaner");
        ESCANER_FE = b.comment("FE por cada búsqueda").defineInRange("fePorBusqueda", 500, 0, 1_000_000);
        b.pop();
        b.push("avioneta");
        AVIONETA_CAPACIDAD = b.comment("FE de la batería de la avioneta").defineInRange("capacidad", 1_500_000, 1_000, 100_000_000);
        AVIONETA_FE = b.comment("FE por tick con el motor a tope (a medio gas, la mitad)").defineInRange("fePorTick", 60, 0, 100_000);
        AVIONETA_VELOCIDAD = b.comment("Velocidad máxima en bloques por tick, volando recto").defineInRange("velocidad", 1.4, 0.7, 3.0);
        b.pop();

        b.push("base_constructora");
        PLANO_LADO = b.comment("Lo más grande que puede ser un edificio copiado, en bloques por lado").defineInRange("lado", 48, 4, 96);
        CONSTRUCTORA_CAPACIDAD = b.comment("FE que guarda la Base constructora").defineInRange("capacidad", 400_000, 1_000, 100_000_000);
        CONSTRUCTORA_FE = b.comment("FE por cada bloque que ponen o quitan los drones").defineInRange("fePorBloque", 60, 0, 1_000_000);
        CONSTRUCTORA_COFRES = b.comment("A cuántos bloques busca cofres con materiales").defineInRange("radioCofres", 8, 1, 32);
        b.pop();

        b.push("laboratorio_genetico");
        LABORATORIO_TICKS = b.comment("Lo que tarda en crecer una quimera, en ticks").defineInRange("ticks", 800, 20, 100_000);
        LABORATORIO_FE = b.comment("FE que cuesta cada quimera").defineInRange("fe", 400_000, 0, 100_000_000);
        b.pop();

        b.push("campana");
        CAMPANA_LIBRO = b.comment("Si cada jugador recibe el libro de misiones la primera vez que entra").define("libroAlEntrar", true);
        b.pop();

        b.push("maquina_recreativa");
        RECREATIVA_FE = b.comment("FE por tick mientras está encendida").defineInRange("fePorTick", 4, 0, 1_000_000);
        b.pop();

        b.push("lancha");
        LANCHA_FE = b.comment("FE/t mientras el motor empuja").defineInRange("fePorTick", 10, 0, 1_000_000);
        b.pop();
        b.push("trampolin");
        TRAMPOLIN_FE = b.comment("FE por cada salto").defineInRange("fePorSalto", 100, 0, 1_000_000);
        PISTA_FE = b.comment("FE de la pista de aceleración por cada tick empujando").defineInRange("fePorImpulso", 50, 0, 1_000_000);
        b.pop();
        b.push("foco");
        FOCO_FE = b.comment("FE/t encendido").defineInRange("fePorTick", 5, 0, 1_000_000);
        FOCO_ALCANCE = b.comment("Bloques que llega el haz").defineInRange("alcance", 24, 4, 64);
        b.pop();

        SPEC = b.build();
    }

    /** Lee un valor; si el archivo aun no se ha cargado, usa el valor por defecto. */
    public static int get(ModConfigSpec.IntValue v) {
        return SPEC.isLoaded() ? v.get() : v.getDefault();
    }

    public static double get(ModConfigSpec.DoubleValue v) {
        return SPEC.isLoaded() ? v.get() : v.getDefault();
    }

    public static boolean get(ModConfigSpec.BooleanValue v) {
        return SPEC.isLoaded() ? v.get() : v.getDefault();
    }
}
