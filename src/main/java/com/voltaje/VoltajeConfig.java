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
