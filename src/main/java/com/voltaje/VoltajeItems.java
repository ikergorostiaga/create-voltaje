package com.voltaje;

import com.simibubi.create.content.processing.sequenced.SequencedAssemblyItem;
import com.tterrag.registrate.util.entry.ItemEntry;
import com.voltaje.item.BateriaPortatilItem;
import com.voltaje.item.TaladroItem;
import com.voltaje.item.JetpackItem;
import com.voltaje.item.MotosierraItem;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public class VoltajeItems {

    /** Bloques que mina rápido el taladro (los de pico y los de pala). */
    public static final TagKey<Block> MINEABLE_TALADRO =
            TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "mineable/taladro"));

    public static final ItemEntry<BateriaPortatilItem> BATERIA_PORTATIL = Voltaje.REGISTRATE
            .item("bateria_portatil", BateriaPortatilItem::new)
            .register();

    public static final ItemEntry<TaladroItem> TALADRO = Voltaje.REGISTRATE
            .item("taladro_electrico", p -> new TaladroItem(MINEABLE_TALADRO, p))
            .register();

    public static final ItemEntry<JetpackItem> JETPACK = Voltaje.REGISTRATE
            .item("jetpack", JetpackItem::new)
            .register();

    public static final ItemEntry<MotosierraItem> MOTOSIERRA = Voltaje.REGISTRATE
            .item("motosierra", MotosierraItem::new)
            .register();

    public static final ItemEntry<com.voltaje.item.ArmaduraElectricaItem> CASCO_ELECTRICO = Voltaje.REGISTRATE
            .item("casco_electrico", p -> new com.voltaje.item.ArmaduraElectricaItem(net.minecraft.world.item.ArmorItem.Type.HELMET, p))
            .register();

    public static final ItemEntry<com.voltaje.item.ArmaduraElectricaItem> PANTALONES_ELECTRICOS = Voltaje.REGISTRATE
            .item("pantalones_electricos", p -> new com.voltaje.item.ArmaduraElectricaItem(net.minecraft.world.item.ArmorItem.Type.LEGGINGS, p))
            .register();

    public static final ItemEntry<com.voltaje.item.ArmaduraElectricaItem> BOTAS_ELECTRICAS = Voltaje.REGISTRATE
            .item("botas_electricas", p -> new com.voltaje.item.ArmaduraElectricaItem(net.minecraft.world.item.ArmorItem.Type.BOOTS, p))
            .register();

    public static final ItemEntry<com.voltaje.item.LanzarrayosItem> LANZARRAYOS = Voltaje.REGISTRATE
            .item("lanzarrayos", com.voltaje.item.LanzarrayosItem::new)
            .register();

    public static final ItemEntry<net.minecraft.world.item.Item> LITIO_CRUDO = Voltaje.REGISTRATE
            .item("litio_crudo", net.minecraft.world.item.Item::new)
            .register();

    public static final ItemEntry<net.minecraft.world.item.Item> LINGOTE_LITIO = Voltaje.REGISTRATE
            .item("lingote_litio", net.minecraft.world.item.Item::new)
            .register();

    // Piezas que se fabrican con máquinas de Create
    public static final ItemEntry<Item> BOBINA_COBRE = Voltaje.REGISTRATE
            .item("bobina_cobre", Item::new)
            .register();

    public static final ItemEntry<Item> CIRCUITO = Voltaje.REGISTRATE
            .item("circuito", Item::new)
            .register();

    public static final ItemEntry<SequencedAssemblyItem> CIRCUITO_INCOMPLETO = Voltaje.REGISTRATE
            .item("circuito_incompleto", SequencedAssemblyItem::new)
            .register();

    // v0.11
    public static final ItemEntry<com.voltaje.item.MejoraItem> MEJORA_VELOCIDAD = Voltaje.REGISTRATE
            .item("mejora_velocidad", p -> new com.voltaje.item.MejoraItem(p, com.voltaje.item.MejoraItem.Tipo.VELOCIDAD))
            .register();

    public static final ItemEntry<com.voltaje.item.MejoraItem> MEJORA_AREA = Voltaje.REGISTRATE
            .item("mejora_area", p -> new com.voltaje.item.MejoraItem(p, com.voltaje.item.MejoraItem.Tipo.AREA))
            .register();

    public static final ItemEntry<com.voltaje.item.MejoraItem> MEJORA_EFICIENCIA = Voltaje.REGISTRATE
            .item("mejora_eficiencia", p -> new com.voltaje.item.MejoraItem(p, com.voltaje.item.MejoraItem.Tipo.EFICIENCIA))
            .register();

    public static final ItemEntry<com.voltaje.item.EspadaElectricaItem> ESPADA_ELECTRICA = Voltaje.REGISTRATE
            .item("espada_electrica", com.voltaje.item.EspadaElectricaItem::new)
            .register();

    public static final ItemEntry<com.voltaje.item.RadarItem> RADAR = Voltaje.REGISTRATE
            .item("radar_minerales", com.voltaje.item.RadarItem::new)
            .register();

    public static final ItemEntry<com.voltaje.item.ImanItem> IMAN = Voltaje.REGISTRATE
            .item("iman_bolsillo", com.voltaje.item.ImanItem::new)
            .register();

    public static final ItemEntry<Item> CHATARRA = Voltaje.REGISTRATE
            .item("chatarra", Item::new)
            .register();

    public static final ItemEntry<com.voltaje.item.CajaChatarraItem> CAJA_CHATARRA = Voltaje.REGISTRATE
            .item("caja_chatarra", com.voltaje.item.CajaChatarraItem::new)
            .register();

    // v0.12
    public static final TagKey<Block> MINEABLE_MULTI =
            TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "mineable/multiherramienta"));

    public static final ItemEntry<Item> LINGOTE_ACERO = Voltaje.REGISTRATE
            .item("lingote_acero", Item::new)
            .register();

    public static final ItemEntry<Item> DRON = Voltaje.REGISTRATE
            .item("dron", Item::new)
            .register();

    public static final ItemEntry<com.voltaje.item.MultiherramientaItem> MULTIHERRAMIENTA = Voltaje.REGISTRATE
            .item("multiherramienta", p -> new com.voltaje.item.MultiherramientaItem(MINEABLE_MULTI, p))
            .register();

    public static final ItemEntry<com.voltaje.item.GanchoItem> GANCHO = Voltaje.REGISTRATE
            .item("gancho_electrico", com.voltaje.item.GanchoItem::new)
            .register();


    // v0.13
    public static final ItemEntry<com.voltaje.torre.BobinaItem> BOBINA_ALTA_TENSION = Voltaje.REGISTRATE
            .item("bobina_alta_tension", com.voltaje.torre.BobinaItem::new)
            .register();

    public static final ItemEntry<com.voltaje.vehiculo.PatineteItem> PATINETE = Voltaje.REGISTRATE
            .item("patinete_electrico", com.voltaje.vehiculo.PatineteItem::new)
            .register();

    public static final ItemEntry<com.voltaje.robot.RobotItem> ROBOT = Voltaje.REGISTRATE
            .item("robot_ayudante", com.voltaje.robot.RobotItem::new)
            .register();

    public static final ItemEntry<com.voltaje.clonadora.JaulaItem> JAULA = Voltaje.REGISTRATE
            .item("jaula_captura", com.voltaje.clonadora.JaulaItem::new)
            .register();

    // v0.14
    public static final ItemEntry<net.minecraft.world.item.Item> ANTIMATERIA = Voltaje.REGISTRATE
            .item("antimateria", net.minecraft.world.item.Item::new)
            .properties(p -> p.rarity(net.minecraft.world.item.Rarity.EPIC))
            .register();

    public static final ItemEntry<net.minecraft.world.item.Item> PLASTICO = Voltaje.REGISTRATE
            .item("plastico", net.minecraft.world.item.Item::new)
            .register();

    // v0.15
    public static final ItemEntry<net.minecraft.world.item.Item> URANIO_CRUDO = Voltaje.REGISTRATE
            .item("uranio_crudo", net.minecraft.world.item.Item::new)
            .register();

    public static final ItemEntry<net.minecraft.world.item.Item> LINGOTE_URANIO = Voltaje.REGISTRATE
            .item("lingote_uranio", net.minecraft.world.item.Item::new)
            .register();

    public static final ItemEntry<net.minecraft.world.item.Item> RESIDUO_NUCLEAR = Voltaje.REGISTRATE
            .item("residuo_nuclear", net.minecraft.world.item.Item::new)
            .register();

    public static final ItemEntry<com.voltaje.radiacion.GeigerItem> CONTADOR_GEIGER = Voltaje.REGISTRATE
            .item("contador_geiger", com.voltaje.radiacion.GeigerItem::new)
            .register();

    public static final ItemEntry<com.voltaje.radiacion.TrajeItem> TRAJE_CASCO = Voltaje.REGISTRATE
            .item("traje_casco", p -> new com.voltaje.radiacion.TrajeItem(net.minecraft.world.item.ArmorItem.Type.HELMET, p))
            .register();

    public static final ItemEntry<com.voltaje.radiacion.TrajeItem> TRAJE_PECHO = Voltaje.REGISTRATE
            .item("traje_pecho", p -> new com.voltaje.radiacion.TrajeItem(net.minecraft.world.item.ArmorItem.Type.CHESTPLATE, p))
            .register();

    public static final ItemEntry<com.voltaje.radiacion.TrajeItem> TRAJE_PANTALONES = Voltaje.REGISTRATE
            .item("traje_pantalones", p -> new com.voltaje.radiacion.TrajeItem(net.minecraft.world.item.ArmorItem.Type.LEGGINGS, p))
            .register();

    public static final ItemEntry<com.voltaje.radiacion.TrajeItem> TRAJE_BOTAS = Voltaje.REGISTRATE
            .item("traje_botas", p -> new com.voltaje.radiacion.TrajeItem(net.minecraft.world.item.ArmorItem.Type.BOOTS, p))
            .register();

    public static final ItemEntry<net.minecraft.world.item.Item> COHETE = Voltaje.REGISTRATE
            .item("cohete", net.minecraft.world.item.Item::new)
            .properties(p -> p.stacksTo(1).rarity(net.minecraft.world.item.Rarity.UNCOMMON))
            .register();

    public static final ItemEntry<net.minecraft.world.item.Item> SATELITE = Voltaje.REGISTRATE
            .item("satelite", net.minecraft.world.item.Item::new)
            .properties(p -> p.stacksTo(1).rarity(net.minecraft.world.item.Rarity.RARE))
            .register();

    public static final ItemEntry<com.voltaje.vehiculo.VehiculoConMaleteroItem> COCHE = Voltaje.REGISTRATE
            .item("coche_electrico", p -> new com.voltaje.vehiculo.VehiculoConMaleteroItem(p, com.voltaje.vehiculo.VehiculoRegistro.COCHE,
                    () -> VoltajeConfig.get(VoltajeConfig.COCHE_CAPACIDAD),
                    "Clic derecho en el suelo para ponerlo; clic derecho para subirte (caben 2)",
                    "W/S: acelerar y frenar · A/D: girar · Agachado + clic derecho: maletero",
                    "Golpéalo para recogerlo · Se carga en el Poste de carga"))
            .register();

    public static final ItemEntry<com.voltaje.item.VaritaItem> VARITA = Voltaje.REGISTRATE
            .item("varita_construccion", com.voltaje.item.VaritaItem::new)
            .register();

    public static final ItemEntry<com.voltaje.item.RailgunItem> RAILGUN = Voltaje.REGISTRATE
            .item("canon_riel", com.voltaje.item.RailgunItem::new)
            .register();


    // v0.16
    public static final ItemEntry<com.voltaje.mochila.MochilaItem> MOCHILA = Voltaje.REGISTRATE
            .item("mochila", p -> new com.voltaje.mochila.MochilaItem(p, 3))
            .register();

    public static final ItemEntry<com.voltaje.mochila.MochilaItem> MOCHILA_GRANDE = Voltaje.REGISTRATE
            .item("mochila_grande", p -> new com.voltaje.mochila.MochilaItem(p, 6))
            .properties(p -> p.rarity(net.minecraft.world.item.Rarity.UNCOMMON))
            .register();

    public static final ItemEntry<com.voltaje.red.MandoRedItem> MANDO_RED = Voltaje.REGISTRATE
            .item("mando_red", com.voltaje.red.MandoRedItem::new)
            .register();

    // v0.17
    public static final ItemEntry<com.voltaje.tableta.TabletaItem> TABLETA = Voltaje.REGISTRATE
            .item("tableta", com.voltaje.tableta.TabletaItem::new)
            .register();

    public static final ItemEntry<com.voltaje.comedero.ModuloComederoItem> MODULO_COMEDERO = Voltaje.REGISTRATE
            .item("modulo_comedero", com.voltaje.comedero.ModuloComederoItem::new)
            .register();

    // v0.18
    public static final ItemEntry<com.voltaje.baliza.BalizaRegresoItem> BALIZA_REGRESO = Voltaje.REGISTRATE
            .item("baliza_regreso", com.voltaje.baliza.BalizaRegresoItem::new)
            .properties(p -> p.rarity(net.minecraft.world.item.Rarity.UNCOMMON))
            .register();

    public static final ItemEntry<com.voltaje.minimapa.ModuloMinimapaItem> MODULO_MINIMAPA = Voltaje.REGISTRATE
            .item("modulo_minimapa", com.voltaje.minimapa.ModuloMinimapaItem::new)
            .register();

    public static final ItemEntry<com.voltaje.propulsor.PropulsorItem> PROPULSOR_ELITROS = Voltaje.REGISTRATE
            .item("propulsor_elitros", com.voltaje.propulsor.PropulsorItem::new)
            .register();

    public static final ItemEntry<com.voltaje.bombamano.BombaManoItem> BOMBA_MANO = Voltaje.REGISTRATE
            .item("bomba_mano", com.voltaje.bombamano.BombaManoItem::new)
            .register();

    // v0.19
    public static final ItemEntry<com.voltaje.item.ArmaduraElectricaItem> PECHERA_ELECTRICA = Voltaje.REGISTRATE
            .item("pechera_electrica", p -> new com.voltaje.item.ArmaduraElectricaItem(net.minecraft.world.item.ArmorItem.Type.CHESTPLATE, p))
            .register();

    public static final ItemEntry<com.voltaje.modulos.ModuloHerramientaItem> MODULO_FUNDIDOR = Voltaje.REGISTRATE
            .item("modulo_fundidor", p -> new com.voltaje.modulos.ModuloHerramientaItem(p, true))
            .register();

    public static final ItemEntry<com.voltaje.modulos.ModuloHerramientaItem> MODULO_SELECTOR = Voltaje.REGISTRATE
            .item("modulo_selector", p -> new com.voltaje.modulos.ModuloHerramientaItem(p, false))
            .register();

    public static final ItemEntry<com.voltaje.configurador.ConfiguradorItem> CONFIGURADOR = Voltaje.REGISTRATE
            .item("configurador", com.voltaje.configurador.ConfiguradorItem::new)
            .register();

    public static final ItemEntry<com.voltaje.cinturon.CinturonItem> CINTURON_HERRAMIENTAS = Voltaje.REGISTRATE
            .item("cinturon_herramientas", com.voltaje.cinturon.CinturonItem::new)
            .register();

    public static final ItemEntry<com.voltaje.modulos.ModuloArmaduraItem> MODULO_VISOR = Voltaje.REGISTRATE
            .item("modulo_visor", p -> new com.voltaje.modulos.ModuloArmaduraItem(p, net.minecraft.world.item.ArmorItem.Type.HELMET,
                    VoltajeComponents.VISOR, "Módulo visor", "Ves a los bichos cercanos a través de las paredes"))
            .register();

    public static final ItemEntry<com.voltaje.modulos.ModuloArmaduraItem> MODULO_DOBLE_SALTO = Voltaje.REGISTRATE
            .item("modulo_doble_salto", p -> new com.voltaje.modulos.ModuloArmaduraItem(p, net.minecraft.world.item.ArmorItem.Type.LEGGINGS,
                    VoltajeComponents.DOBLE_SALTO, "Módulo de doble salto", "Pulsa saltar otra vez en el aire para dar un segundo salto"))
            .register();

    public static final ItemEntry<com.voltaje.escaner.EscanerItem> ESCANER = Voltaje.REGISTRATE
            .item("escaner", com.voltaje.escaner.EscanerItem::new)
            .register();

    public static final ItemEntry<com.voltaje.vehiculo.LanchaItem> LANCHA_ELECTRICA = Voltaje.REGISTRATE
            .item("lancha_electrica", com.voltaje.vehiculo.LanchaItem::new)
            .register();

    public static final ItemEntry<com.voltaje.vehiculo.VehiculoConMaleteroItem> AVIONETA = Voltaje.REGISTRATE
            .item("avioneta_electrica", p -> new com.voltaje.vehiculo.VehiculoConMaleteroItem(p.rarity(net.minecraft.world.item.Rarity.RARE),
                    com.voltaje.vehiculo.VehiculoRegistro.AVIONETA, () -> VoltajeConfig.get(VoltajeConfig.AVIONETA_CAPACIDAD),
                    "Clic derecho en el suelo para ponerla; clic derecho para subirte (caben 2)",
                    "W/S: más o menos motor · En el aire va hacia donde miras · Agachado + clic derecho: maletero",
                    "Necesita unos 25 bloques en llano para despegar · Se carga en el Poste de carga"))
            .register();

    // v0.22
    public static final ItemEntry<com.voltaje.campana.LibroMisionesItem> LIBRO_MISIONES = Voltaje.REGISTRATE
            .item("libro_misiones", com.voltaje.campana.LibroMisionesItem::new)
            .register();

    public static final ItemEntry<com.voltaje.obra.PlanoItem> PLANO_CONSTRUCCION = Voltaje.REGISTRATE
            .item("plano_construccion", com.voltaje.obra.PlanoItem::new)
            .register();

    // v0.23
    public static final ItemEntry<com.voltaje.genetica.JeringuillaItem> JERINGUILLA = Voltaje.REGISTRATE
            .item("jeringuilla", com.voltaje.genetica.JeringuillaItem::new)
            .register();

    public static final ItemEntry<com.voltaje.genetica.JeringuillaItem.Muestra> MUESTRA_ADN = Voltaje.REGISTRATE
            .item("muestra_adn", com.voltaje.genetica.JeringuillaItem.Muestra::new)
            .register();

    public static final ItemEntry<com.voltaje.genetica.JeringuillaItem.Silbato> SILBATO = Voltaje.REGISTRATE
            .item("silbato", com.voltaje.genetica.JeringuillaItem.Silbato::new)
            .register();

    // la central nuclear abandonada
    public static final ItemEntry<net.minecraft.world.item.Item> TARJETA_AMARILLA = Voltaje.REGISTRATE
            .item("tarjeta_amarilla", net.minecraft.world.item.Item::new)
            .properties(p -> p.stacksTo(1))
            .register();
    public static final ItemEntry<net.minecraft.world.item.Item> TARJETA_ROJA = Voltaje.REGISTRATE
            .item("tarjeta_roja", net.minecraft.world.item.Item::new)
            .properties(p -> p.stacksTo(1))
            .register();
    public static final ItemEntry<net.minecraft.world.item.Item> NUCLEO_ARGOS = Voltaje.REGISTRATE
            .item("nucleo_argos", net.minecraft.world.item.Item::new)
            .properties(p -> p.fireResistant().rarity(net.minecraft.world.item.Rarity.EPIC))
            .register();
    public static final ItemEntry<com.voltaje.central.OjoArgosItem> OJO_ARGOS = Voltaje.REGISTRATE
            .item("ojo_argos", com.voltaje.central.OjoArgosItem::new)
            .properties(p -> p.fireResistant().rarity(net.minecraft.world.item.Rarity.EPIC))
            .register();
    public static final ItemEntry<net.neoforged.neoforge.common.DeferredSpawnEggItem> HUEVO_ARGOS = Voltaje.REGISTRATE
            .item("argos_spawn_egg", p -> new net.neoforged.neoforge.common.DeferredSpawnEggItem(com.voltaje.central.CentralRegistro.ARGOS, 0x4A5058, 0xFF7A1E, p))
            .register();
    public static final ItemEntry<net.neoforged.neoforge.common.DeferredSpawnEggItem> HUEVO_RODADOR = Voltaje.REGISTRATE
            .item("rodador_spawn_egg", p -> new net.neoforged.neoforge.common.DeferredSpawnEggItem(com.voltaje.central.CentralRegistro.RODADOR, 0xC9A227, 0xE0301E, p))
            .register();
    public static final ItemEntry<net.neoforged.neoforge.common.DeferredSpawnEggItem> HUEVO_ZOMBI_IRRADIADO = Voltaje.REGISTRATE
            .item("zombi_irradiado_spawn_egg", p -> new net.neoforged.neoforge.common.DeferredSpawnEggItem(com.voltaje.central.CentralRegistro.ZOMBI, 0xD9B92E, 0x7CFF4A, p))
            .register();

    public static void register() {
    }
}
