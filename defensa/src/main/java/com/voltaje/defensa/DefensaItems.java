package com.voltaje.defensa;

import com.tterrag.registrate.util.entry.ItemEntry;
import com.voltaje.defensa.mar.CofrePirataItem;
import com.voltaje.defensa.mar.BanderaPirataItem;
import com.voltaje.defensa.arma.ArmaItem;
import com.voltaje.defensa.arma.FusilPlasmaItem;
import com.voltaje.defensa.arma.TipoArma;
import com.voltaje.defensa.asalto.CorazonTitanItem;
import com.voltaje.defensa.camuflaje.CamuflajeItem;
import com.voltaje.defensa.capsula.CapsulaItem;
import com.voltaje.defensa.cuartel.BalizaRefuerzosItem;
import com.voltaje.defensa.cuartel.PlanoPatrullaItem;
import com.voltaje.defensa.escudo.EscudoElectricoItem;
import com.voltaje.defensa.granada.GranadaItem;
import com.voltaje.defensa.granada.TipoGranada;
import com.voltaje.defensa.nucleo.MedallaItem;
import com.voltaje.defensa.orbital.MandoOrbitalItem;
import com.voltaje.defensa.vehiculo.VehiculoItem;

import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;

public class DefensaItems {

    public static final ItemEntry<ItemConTexto> BALAS = texto("balas", "Munición de la torreta ametralladora",
            "Cada caja da para 10 disparos");
    public static final ItemEntry<ItemConTexto> PROYECTIL_MORTERO = texto("proyectil_mortero", "Munición del mortero",
            "Estalla sin romper bloques");
    public static final ItemEntry<ItemConTexto> MISIL = texto("misil", "Munición de la torreta antiaérea",
            "Persigue a su objetivo");

    public static final ItemEntry<ItemConTexto> BALA_PERFORANTE = texto("bala_perforante", "Munición de la torreta francotiradora",
            "Atraviesa la armadura y los escudos de energía");
    public static final ItemEntry<ItemConTexto> OBUS = texto("obus", "Munición del cañón pesado",
            "Estalla con mucha fuerza, sin romper bloques");

    public static final ItemEntry<MandoOrbitalItem> MANDO_ORBITAL = VoltajeDefensa.REGISTRATE
            .item("mando_orbital", MandoOrbitalItem::new)
            .properties(p -> p.rarity(Rarity.RARE))
            .register();

    // ---------------------------------------------------------------- granadas

    public static final ItemEntry<GranadaItem> GRANADA_EXPLOSIVA = granada("granada_explosiva", TipoGranada.EXPLOSIVA,
            "Clic derecho para lanzarla", "Estalla con fuerza, sin romper bloques");
    public static final ItemEntry<GranadaItem> GRANADA_CONGELANTE = granada("granada_congelante", TipoGranada.CONGELANTE,
            "Clic derecho para lanzarla", "Deja a los enemigos congelados 8 segundos");
    public static final ItemEntry<GranadaItem> GRANADA_ELECTRICA = granada("granada_electrica", TipoGranada.ELECTRICA,
            "Clic derecho para lanzarla", "Un chispazo a cada enemigo cercano: los paraliza y los debilita");
    public static final ItemEntry<GranadaItem> GRANADA_GRAVEDAD = granada("granada_gravedad", TipoGranada.GRAVEDAD,
            "Clic derecho para lanzarla", "Junta a los enemigos en un punto durante 5 segundos y estalla");

    // ---------------------------------------------------------------- armas de mano y traje de camuflaje

    public static final ItemEntry<ArmaItem> PISTOLA = arma("pistola", TipoArma.PISTOLA, "Ligera y precisa");
    public static final ItemEntry<ArmaItem> FUSIL = arma("fusil", TipoArma.FUSIL, "Dispara sin parar mientras aprietas");
    public static final ItemEntry<ArmaItem> ESCOPETA = arma("escopeta", TipoArma.ESCOPETA, "De cerca no hay quien la aguante");
    public static final ItemEntry<ArmaItem> LANZACOHETES = arma("lanzacohetes", TipoArma.LANZACOHETES, "Estalla sin romper bloques ni herirte");

    public static final ItemEntry<CamuflajeItem> CAMUFLAJE_CAPUCHA = VoltajeDefensa.REGISTRATE
            .item("camuflaje_capucha", p -> new CamuflajeItem(ArmorItem.Type.HELMET, p)).register();
    public static final ItemEntry<CamuflajeItem.Chaqueta> CAMUFLAJE_CHAQUETA = VoltajeDefensa.REGISTRATE
            .item("camuflaje_chaqueta", p -> new CamuflajeItem.Chaqueta(ArmorItem.Type.CHESTPLATE, p)).register();
    public static final ItemEntry<CamuflajeItem> CAMUFLAJE_PANTALONES = VoltajeDefensa.REGISTRATE
            .item("camuflaje_pantalones", p -> new CamuflajeItem(ArmorItem.Type.LEGGINGS, p)).register();
    public static final ItemEntry<CamuflajeItem> CAMUFLAJE_BOTAS = VoltajeDefensa.REGISTRATE
            .item("camuflaje_botas", p -> new CamuflajeItem(ArmorItem.Type.BOOTS, p)).register();

    public static final ItemEntry<CapsulaItem> CAPSULA_BUNKER = VoltajeDefensa.REGISTRATE
            .item("capsula_bunker", p -> new CapsulaItem(p, "Clic derecho para lanzarla: se despliega un búnker ya montado",
                    "Dentro tienes cama, barril, mesa de trabajo y te curas", "Agachado y clic derecho en su consola lo pliega otra vez"))
            .properties(p -> p.rarity(Rarity.RARE).fireResistant())
            .register();

    // ---------------------------------------------------------------- escudo y vehículos

    public static final ItemEntry<EscudoElectricoItem> ESCUDO_ELECTRICO = VoltajeDefensa.REGISTRATE
            .item("escudo_electrico", EscudoElectricoItem::new)
            .properties(p -> p.rarity(Rarity.UNCOMMON))
            .register();
    public static final ItemEntry<VehiculoItem> MECHA = VoltajeDefensa.REGISTRATE
            .item("mecha", p -> new VehiculoItem(p, () -> DefensaRegistro.MECHA.get(), 400_000,
                    "Clic derecho en el suelo para ponerlo, y en él para subirte",
                    "Clic izquierdo, ametralladora (balas); clic derecho, cohetes (misiles)",
                    "Agachado y clic derecho para recogerlo"))
            .properties(p -> p.rarity(Rarity.RARE).fireResistant())
            .register();
    public static final ItemEntry<VehiculoItem> TANQUE = VoltajeDefensa.REGISTRATE
            .item("tanque", p -> new VehiculoItem(p, () -> DefensaRegistro.TANQUE.get(), 600_000,
                    "Clic derecho en el suelo para ponerlo, y en él para subirte",
                    "Conduce uno y el segundo que sube maneja la torre",
                    "Clic izquierdo, cañón (obuses); clic derecho, ametralladora (balas)",
                    "Agachado y clic derecho para recogerlo"))
            .properties(p -> p.rarity(Rarity.RARE).fireResistant())
            .register();

    public static final ItemEntry<VehiculoItem> HELICOPTERO = VoltajeDefensa.REGISTRATE
            .item("helicoptero", p -> new VehiculoItem(p, () -> DefensaRegistro.HELICOPTERO.get(), 800_000,
                    "Clic derecho en el suelo para ponerlo, y en él para subirte: caben 4",
                    "Salto para subir y Control para bajar; va hacia donde miras",
                    "Clic izquierdo, ametralladora (balas); clic derecho, cohetes (misiles)",
                    "Agachado y clic derecho para recogerlo"))
            .properties(p -> p.rarity(Rarity.RARE).fireResistant())
            .register();
    public static final ItemEntry<VehiculoItem> SUBMARINO = VoltajeDefensa.REGISTRATE
            .item("submarino", p -> new VehiculoItem(p, () -> DefensaRegistro.SUBMARINO.get(), 600_000,
                    "Clic derecho en el agua para ponerlo, y en él para subirte: caben 2",
                    "Salto para subir y Control para bajar. Dentro se respira",
                    "Clic izquierdo, ametralladora (balas); clic derecho, torpedos",
                    "Agachado y clic derecho para recogerlo").acuatico())
            .properties(p -> p.rarity(Rarity.RARE).fireResistant())
            .register();
    public static final ItemEntry<VehiculoItem> BARCO_GUERRA = VoltajeDefensa.REGISTRATE
            .item("barco_guerra", p -> new VehiculoItem(p, () -> DefensaRegistro.BARCO_GUERRA.get(), 1_500_000,
                    "Clic derecho en el agua para ponerlo: necesita sitio, mide 19 bloques",
                    "Caben 6: el capitán, el artillero de popa y cuatro en cubierta",
                    "Capitán: clic izquierdo, ametralladora (balas); clic derecho, salva de 4 cañones (obuses)",
                    "Los antiaéreos de los lados disparan solos, y Salto toca la bocina",
                    "Agachado y clic derecho para recogerlo").acuatico())
            .properties(p -> p.rarity(Rarity.EPIC).fireResistant())
            .register();
    public static final ItemEntry<ItemConTexto> TORPEDO = texto("torpedo", "Munición del submarino",
            "Persigue a los monstruos del agua y estalla");

    public static final ItemEntry<ItemConTexto> CHATARRA_ASEDIO = texto("chatarra_asedio", "La sueltan las oleadas que superas",
            "Compra con ella en la tienda del núcleo, o fabrica mejoras de daño");

    public static final ItemEntry<ItemConTexto> MEJORA_DANO = VoltajeDefensa.REGISTRATE
            .item("mejora_dano", p -> new ItemConTexto(p, "Las torretas hacen un 25% más de daño",
                    "Clic derecho en una torreta para ponerla (hasta 4)"))
            .properties(p -> p.stacksTo(16).rarity(Rarity.UNCOMMON))
            .register();

    public static final ItemEntry<DeferredSpawnEggItem> HUEVO_COLOSO = VoltajeDefensa.REGISTRATE
            .item("coloso_asedio_spawn_egg", p -> new DeferredSpawnEggItem(DefensaRegistro.COLOSO, 0x3A4048, 0xE0502A, p))
            .register();

    public static final ItemEntry<DeferredSpawnEggItem> HUEVO_TALADRADOR = VoltajeDefensa.REGISTRATE
            .item("taladrador_spawn_egg", p -> new DeferredSpawnEggItem(DefensaRegistro.TALADRADOR, 0x6A5238, 0xF0B030, p))
            .register();
    public static final ItemEntry<DeferredSpawnEggItem> HUEVO_ESCUDERO = VoltajeDefensa.REGISTRATE
            .item("escudero_spawn_egg", p -> new DeferredSpawnEggItem(DefensaRegistro.ESCUDERO, 0x343A52, 0x50C8FF, p))
            .register();
    public static final ItemEntry<DeferredSpawnEggItem> HUEVO_DIRIGIBLE = VoltajeDefensa.REGISTRATE
            .item("dirigible_spawn_egg", p -> new DeferredSpawnEggItem(DefensaRegistro.DIRIGIBLE, 0x7A2420, 0x3A4048, p))
            .register();

    public static final ItemEntry<DeferredSpawnEggItem> HUEVO_MEDICO = VoltajeDefensa.REGISTRATE
            .item("medico_asedio_spawn_egg", p -> new DeferredSpawnEggItem(DefensaRegistro.MEDICO, 0xD8DEE2, 0x30D060, p))
            .register();
    public static final ItemEntry<DeferredSpawnEggItem> HUEVO_SABOTEADOR = VoltajeDefensa.REGISTRATE
            .item("saboteador_spawn_egg", p -> new DeferredSpawnEggItem(DefensaRegistro.SABOTEADOR, 0x23202E, 0xE060D0, p))
            .register();
    public static final ItemEntry<DeferredSpawnEggItem> HUEVO_GUSANO = VoltajeDefensa.REGISTRATE
            .item("gusano_acero_spawn_egg", p -> new DeferredSpawnEggItem(DefensaRegistro.GUSANO, 0x4A5058, 0xFF7A20, p))
            .register();

    public static final ItemEntry<DeferredSpawnEggItem> HUEVO_ASALTO = VoltajeDefensa.REGISTRATE
            .item("soldado_asalto_spawn_egg", p -> new DeferredSpawnEggItem(DefensaRegistro.ASALTO, 0x4A2A28, 0xE03A28, p))
            .register();
    public static final ItemEntry<DeferredSpawnEggItem> HUEVO_COMANDANTE = VoltajeDefensa.REGISTRATE
            .item("comandante_spawn_egg", p -> new DeferredSpawnEggItem(DefensaRegistro.COMANDANTE, 0x2A1E1E, 0xF0C040, p))
            .register();
    public static final ItemEntry<DeferredSpawnEggItem> HUEVO_TITAN = VoltajeDefensa.REGISTRATE
            .item("titan_spawn_egg", p -> new DeferredSpawnEggItem(DefensaRegistro.TITAN, 0x2C3036, 0xFF6A18, p))
            .register();
    public static final ItemEntry<CorazonTitanItem> CORAZON_TITAN = VoltajeDefensa.REGISTRATE
            .item("corazon_titan", CorazonTitanItem::new)
            .properties(p -> p.stacksTo(1).rarity(Rarity.EPIC).fireResistant())
            .register();

    // ---------------------------------------------------------------- invasión ovni

    public static final ItemEntry<ItemConTexto> ALEACION = VoltajeDefensa.REGISTRATE
            .item("aleacion_alienigena", p -> new ItemConTexto(p, "Metal de platillo: no pesa casi nada", "La sueltan los platillos, los marcianos y las invasiones superadas"))
            .properties(p -> p.rarity(Rarity.UNCOMMON).fireResistant())
            .register();
    public static final ItemEntry<ItemConTexto> NUCLEO_PLASMA = VoltajeDefensa.REGISTRATE
            .item("nucleo_plasma", p -> new ItemConTexto(p, "Lo que hace volar a los platillos", "A veces lo sueltan al estrellarse; la nave nodriza, siempre"))
            .properties(p -> p.stacksTo(16).rarity(Rarity.RARE).fireResistant())
            .register();
    public static final ItemEntry<ItemConTexto> CEREBRO_NODRIZA = VoltajeDefensa.REGISTRATE
            .item("cerebro_nodriza", p -> new ItemConTexto(p, "El ordenador de la nave nodriza", "Con él puedes fabricarte tu propio platillo"))
            .properties(p -> p.stacksTo(1).rarity(Rarity.EPIC).fireResistant())
            .register();
    public static final ItemEntry<FusilPlasmaItem> FUSIL_PLASMA = VoltajeDefensa.REGISTRATE
            .item("fusil_plasma", FusilPlasmaItem::new)
            .properties(p -> p.rarity(Rarity.RARE).fireResistant())
            .register();
    public static final ItemEntry<VehiculoItem> PLATILLO = VoltajeDefensa.REGISTRATE
            .item("platillo", p -> new VehiculoItem(p, () -> DefensaRegistro.PLATILLO.get(), 1_000_000,
                    "Clic derecho en el suelo para ponerlo, y en él para subirte",
                    "Salto para subir y Control para bajar; se queda quieto en el aire",
                    "Clic izquierdo, plasma; clic derecho, rayo tractor. Todo sale de la batería",
                    "Agachado y clic derecho para recogerlo"))
            .properties(p -> p.rarity(Rarity.EPIC).fireResistant())
            .register();
    public static final ItemEntry<DeferredSpawnEggItem> HUEVO_OVNI = VoltajeDefensa.REGISTRATE
            .item("ovni_spawn_egg", p -> new DeferredSpawnEggItem(DefensaRegistro.OVNI, 0x4A5560, 0x6CFF9A, p))
            .register();
    public static final ItemEntry<DeferredSpawnEggItem> HUEVO_MARCIANO = VoltajeDefensa.REGISTRATE
            .item("marciano_spawn_egg", p -> new DeferredSpawnEggItem(DefensaRegistro.MARCIANO, 0x7FBF6A, 0x1C1420, p))
            .register();
    public static final ItemEntry<DeferredSpawnEggItem> HUEVO_NODRIZA = VoltajeDefensa.REGISTRATE
            .item("nave_nodriza_spawn_egg", p -> new DeferredSpawnEggItem(DefensaRegistro.NAVE_NODRIZA, 0x2A2438, 0x50FF90, p))
            .register();

    // ---------------------------------------------------------------- la noche pirata

    public static final ItemEntry<ArmaItem> TRABUCO = arma("trabuco", TipoArma.TRABUCO, "Diez trozos de metralla y mucho humo: manda a volar al que esté cerca");
    public static final ItemEntry<BanderaPirataItem> BANDERA_PIRATA = VoltajeDefensa.REGISTRATE
            .item("bandera_pirata", BanderaPirataItem::new)
            .properties(p -> p.stacksTo(16).rarity(Rarity.UNCOMMON))
            .register();
    public static final ItemEntry<CofrePirataItem> COFRE_PIRATA = VoltajeDefensa.REGISTRATE
            .item("cofre_pirata", CofrePirataItem::new)
            .properties(p -> p.stacksTo(16).rarity(Rarity.RARE))
            .register();
    public static final ItemEntry<DeferredSpawnEggItem> HUEVO_PIRATA = VoltajeDefensa.REGISTRATE
            .item("pirata_spawn_egg", p -> new DeferredSpawnEggItem(DefensaRegistro.PIRATA, 0x8A1C22, 0xE8DCC0, p))
            .register();
    public static final ItemEntry<DeferredSpawnEggItem> HUEVO_BALANDRA = VoltajeDefensa.REGISTRATE
            .item("balandra_pirata_spawn_egg", p -> new DeferredSpawnEggItem(DefensaRegistro.BALANDRA, 0x6B4A2D, 0xE8DCC0, p))
            .register();
    public static final ItemEntry<DeferredSpawnEggItem> HUEVO_GALEON = VoltajeDefensa.REGISTRATE
            .item("galeon_pirata_spawn_egg", p -> new DeferredSpawnEggItem(DefensaRegistro.GALEON, 0x1C1512, 0xD6A233, p))
            .register();

    // ---------------------------------------------------------------- cuartel, silo y tienda

    public static final ItemEntry<PlanoPatrullaItem> PLANO_PATRULLA = VoltajeDefensa.REGISTRATE
            .item("plano_patrulla", PlanoPatrullaItem::new)
            .properties(p -> p.stacksTo(1))
            .register();
    public static final ItemEntry<ItemConTexto> MISIL_EXPLOSIVO = misil("misil_explosivo", Rarity.UNCOMMON, "Misil del silo, de cabeza explosiva",
            "Destroza a los enemigos a 10 bloques");
    public static final ItemEntry<ItemConTexto> MISIL_INCENDIARIO = misil("misil_incendiario", Rarity.UNCOMMON, "Misil del silo, de cabeza incendiaria",
            "Deja ardiendo a los enemigos a 11 bloques durante 11 segundos");
    public static final ItemEntry<ItemConTexto> MISIL_NUCLEAR = misil("misil_nuclear", Rarity.EPIC, "Misil del silo, de cabeza nuclear",
            "Alcanza a TODOS a 46 bloques, también a ti, y deja radiación", "Un muro o un búnker protegen mucho");
    public static final ItemEntry<BalizaRefuerzosItem> BALIZA_REFUERZOS = VoltajeDefensa.REGISTRATE
            .item("baliza_refuerzos", BalizaRefuerzosItem::new)
            .properties(p -> p.stacksTo(16).rarity(Rarity.RARE))
            .register();
    public static final ItemEntry<ItemConTexto> PLACA_NUCLEO = VoltajeDefensa.REGISTRATE
            .item("placa_nucleo", p -> new ItemConTexto(p, "Clic derecho en el núcleo de la base para ponérsela", "El núcleo aguanta más vida"))
            .properties(p -> p.stacksTo(16).rarity(Rarity.RARE))
            .register();
    public static final ItemEntry<MedallaItem> MEDALLA_DEFENSOR = VoltajeDefensa.REGISTRATE
            .item("medalla_defensor", MedallaItem::new)
            .properties(p -> p.stacksTo(1).rarity(Rarity.EPIC))
            .register();

    private static ItemEntry<ItemConTexto> misil(String nombre, Rarity rareza, String... lineas) {
        return VoltajeDefensa.REGISTRATE.item(nombre, (Item.Properties p) -> new ItemConTexto(p, lineas)).properties(p -> p.stacksTo(16).rarity(rareza)).register();
    }

    private static ItemEntry<ArmaItem> arma(String nombre, TipoArma tipo, String... lineas) {
        return VoltajeDefensa.REGISTRATE.item(nombre, (Item.Properties p) -> new ArmaItem(p, tipo, lineas)).properties(p -> p.rarity(Rarity.UNCOMMON)).register();
    }

    private static ItemEntry<GranadaItem> granada(String nombre, TipoGranada tipo, String... lineas) {
        return VoltajeDefensa.REGISTRATE.item(nombre, (Item.Properties p) -> new GranadaItem(p, tipo, lineas)).register();
    }

    private static ItemEntry<ItemConTexto> texto(String nombre, String... lineas) {
        return VoltajeDefensa.REGISTRATE.item(nombre, (Item.Properties p) -> new ItemConTexto(p, lineas)).register();
    }

    /** Se llama desde la clase principal para que Java cargue esta clase. */
    public static void register() {
    }
}
