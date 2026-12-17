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
    public static final ModConfigSpec.IntValue VALLA_FE_PER_DESCARGA;
    public static final ModConfigSpec.DoubleValue VALLA_DAMAGE;
    public static final ModConfigSpec.BooleanValue VALLA_DANA_JUGADORES;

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
