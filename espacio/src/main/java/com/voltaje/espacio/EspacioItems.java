package com.voltaje.espacio;

import com.tterrag.registrate.util.entry.ItemEntry;
import com.voltaje.espacio.asteroides.NaveMineraItem;
import com.voltaje.espacio.carga.CoheteCargaEntity;
import com.voltaje.espacio.cohete.CoheteLunarEntity;
import com.voltaje.espacio.cohete.CoheteLunarItem;
import com.voltaje.espacio.cohete.CoheteMarcianoEntity;
import com.voltaje.espacio.europa.ArponItem;
import com.voltaje.espacio.europa.BatiscafoItem;
import com.voltaje.espacio.europa.TridenteLeviatanItem;
import com.voltaje.espacio.europa.VisorItem;
import com.voltaje.espacio.orbita.ModuloItem;
import com.voltaje.espacio.oxigeno.BombonaItem;
import com.voltaje.espacio.oxigeno.TrajeEspacialItem;
import com.voltaje.espacio.pistola.PistolaGravedadItem;
import com.voltaje.espacio.propulsores.PropulsoresItem;
import com.voltaje.espacio.rover.RoverItem;
import com.voltaje.espacio.venus.CapsulaFrioItem;
import com.voltaje.espacio.venus.GloboItem;
import com.voltaje.espacio.venus.MartilloVolcanicoItem;

import net.minecraft.tags.BlockTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.common.SimpleTier;

public class EspacioItems {

    public static final ItemEntry<CoheteLunarItem> COHETE = VoltajeEspacio.REGISTRATE
            .item("cohete_lunar", p -> new CoheteLunarItem(p, EspacioRegistro.COHETE, CoheteLunarEntity.CAPACIDAD,
                    "Ponlo en una Plataforma de lanzamiento y te lleva a la Luna", "Ida y vuelta: 10000 mB de gasolina. Dos plazas"))
            .properties(p -> p.rarity(Rarity.RARE))
            .register();

    public static final ItemEntry<CoheteLunarItem> COHETE_MARCIANO = VoltajeEspacio.REGISTRATE
            .item("cohete_marciano", p -> new CoheteLunarItem(p, EspacioRegistro.COHETE_MARCIANO, CoheteMarcianoEntity.CAPACIDAD,
                    "Llega a la Luna, a Marte, a Venus, a los asteroides y a Europa: dentro se elige con izquierda y derecha", "Ida y vuelta: Marte, 30000 mB; Europa, 40000 mB. Cuatro plazas y bodega", "Agachado + clic derecho: bodega · Golpéalo para recogerlo"))
            .properties(p -> p.rarity(Rarity.EPIC))
            .register();

    public static final ItemEntry<CoheteLunarItem> COHETE_CARGA = VoltajeEspacio.REGISTRATE
            .<CoheteLunarItem>item("cohete_carga", p -> new CoheteLunarItem(p, EspacioRegistro.COHETE_CARGA, CoheteCargaEntity.CAPACIDAD,
                    "Lleva objetos solo, de una Torre de carga a otra", "Ponlo en una Plataforma de lanzamiento con su torre al lado", "Agachado + clic derecho para recogerlo") {
                @Override
                protected boolean soloEnPlataforma() {
                    return true;
                }
            })
            .properties(p -> p.rarity(Rarity.RARE))
            .register();

    public static final ItemEntry<RoverItem> ROVER = VoltajeEspacio.REGISTRATE
            .item("rover", RoverItem::new)
            .properties(p -> p.rarity(Rarity.RARE))
            .register();

    // ---------------------------------------------------------------- el traje y el aire

    public static final ItemEntry<TrajeEspacialItem> CASCO = traje("casco_espacial", ArmorItem.Type.HELMET);
    public static final ItemEntry<TrajeEspacialItem> PECHERA = traje("mochila_espacial", ArmorItem.Type.CHESTPLATE);
    public static final ItemEntry<TrajeEspacialItem> PANTALONES = traje("pantalones_espaciales", ArmorItem.Type.LEGGINGS);
    public static final ItemEntry<TrajeEspacialItem> BOTAS = traje("botas_espaciales", ArmorItem.Type.BOOTS);
    public static final ItemEntry<BombonaItem> BOMBONA = VoltajeEspacio.REGISTRATE.item("bombona_oxigeno", BombonaItem::new).register();
    public static final ItemEntry<PropulsoresItem> PROPULSORES = VoltajeEspacio.REGISTRATE
            .item("propulsores_espaciales", PropulsoresItem::new).properties(p -> p.rarity(Rarity.UNCOMMON)).register();

    // ---------------------------------------------------------------- la estación

    public static final ItemEntry<ModuloItem> MODULO_NUDO = modulo("modulo_nudo", "Un cruce con tres puertos más, para seguir por donde quieras");
    public static final ItemEntry<ModuloItem> MODULO_VIVIENDA = modulo("modulo_vivienda", "Camas, mesa de trabajo, cofres y ventanas a la Tierra");
    public static final ItemEntry<ModuloItem> MODULO_INVERNADERO = modulo("modulo_invernadero", "Cuatro huertos espaciales: comida y aire para 400 bloques");
    public static final ItemEntry<ModuloItem> MODULO_SOLAR = modulo("modulo_solar", "Dos alas con ocho paneles solares gigantes");
    public static final ItemEntry<ModuloItem> MODULO_CUPULA = modulo("modulo_cupula", "Un mirador de cristal para ver la Tierra");
    public static final ItemEntry<ModuloItem> MODULO_ATRAQUE = modulo("modulo_atraque", "Otra plataforma con su esclusa, para más cohetes");

    // ---------------------------------------------------------------- los selenitas

    public static final ItemEntry<Item> QUITINA = VoltajeEspacio.REGISTRATE.item("quitina", Item::new).register();
    public static final ItemEntry<Item> GELATINA = VoltajeEspacio.REGISTRATE.item("gelatina_lunar", Item::new)
            .properties(p -> p.food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.5f).alwaysEdible()
                    .effect(() -> new MobEffectInstance(MobEffects.NIGHT_VISION, 1_800), 1).effect(() -> new MobEffectInstance(MobEffects.SLOW_FALLING, 600), 1).build()))
            .register();
    public static final ItemEntry<Item> CORAZON = VoltajeEspacio.REGISTRATE.item("corazon_reina", Item::new).properties(p -> p.rarity(Rarity.EPIC).stacksTo(16).fireResistant()).register();
    public static final ItemEntry<PistolaGravedadItem> PISTOLA_GRAVEDAD = VoltajeEspacio.REGISTRATE
            .item("pistola_gravedad", PistolaGravedadItem::new).properties(p -> p.rarity(Rarity.EPIC)).register();
    public static final ItemEntry<DeferredSpawnEggItem> HUEVO_LARVA = huevo("larva_selenita", EspacioRegistro.LARVA, 0x6E7F9C, 0x7CF7C4);
    public static final ItemEntry<DeferredSpawnEggItem> HUEVO_SELENITA = huevo("selenita", EspacioRegistro.SELENITA, 0x3E4A66, 0x49E8C0);
    public static final ItemEntry<DeferredSpawnEggItem> HUEVO_REINA = huevo("reina_selenita", EspacioRegistro.REINA, 0x2C2F4C, 0xB06CFF);

    // ---------------------------------------------------------------- lo de Europa

    public static final ItemEntry<BatiscafoItem> BATISCAFO = VoltajeEspacio.REGISTRATE
            .item("batiscafo", BatiscafoItem::new).properties(p -> p.rarity(Rarity.EPIC)).register();
    public static final ItemEntry<VisorItem> VISOR = VoltajeEspacio.REGISTRATE
            .item("visor_abisal", VisorItem::new).properties(p -> p.rarity(Rarity.UNCOMMON)).register();
    public static final ItemEntry<ArponItem> ARPON = VoltajeEspacio.REGISTRATE
            .item("arpon_electrico", ArponItem::new).properties(p -> p.rarity(Rarity.UNCOMMON)).register();
    public static final ItemEntry<TridenteLeviatanItem> TRIDENTE = VoltajeEspacio.REGISTRATE
            .item("tridente_leviatan", TridenteLeviatanItem::new).properties(p -> p.rarity(Rarity.EPIC).fireResistant()).register();
    public static final ItemEntry<Item> CRISTAL_ABISAL = VoltajeEspacio.REGISTRATE.item("cristal_abisal", Item::new).register();
    /** De las medusas: hace luz, y al comerla se respira debajo del agua un rato. */
    public static final ItemEntry<Item> ESENCIA = VoltajeEspacio.REGISTRATE.item("esencia_luminosa", Item::new)
            .properties(p -> p.food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.3f).alwaysEdible().fast()
                    .effect(() -> new MobEffectInstance(MobEffects.WATER_BREATHING, 1_200), 1).effect(() -> new MobEffectInstance(MobEffects.GLOWING, 200), 1).build()))
            .register();
    public static final ItemEntry<Item> ESCAMA = VoltajeEspacio.REGISTRATE.item("escama_abisal", Item::new).register();
    public static final ItemEntry<Item> CORAZON_LEVIATAN = VoltajeEspacio.REGISTRATE.item("corazon_leviatan", Item::new).properties(p -> p.rarity(Rarity.EPIC).stacksTo(16).fireResistant()).register();
    public static final ItemEntry<DeferredSpawnEggItem> HUEVO_MEDUSA = huevo("medusa_europa", EspacioRegistro.MEDUSA, 0x9C6CE8, 0x7CF0FF);
    public static final ItemEntry<DeferredSpawnEggItem> HUEVO_RAPE = huevo("rape_abisal", EspacioRegistro.RAPE, 0x2A2230, 0xFFC75A);
    public static final ItemEntry<DeferredSpawnEggItem> HUEVO_LEVIATAN = huevo("leviatan", EspacioRegistro.LEVIATAN, 0x12304A, 0x2FE0E8);

    // ---------------------------------------------------------------- lo de los asteroides

    public static final ItemEntry<NaveMineraItem> NAVE_MINERA = VoltajeEspacio.REGISTRATE
            .item("nave_minera", NaveMineraItem::new).properties(p -> p.rarity(Rarity.EPIC)).register();
    public static final ItemEntry<Item> PLATINO_BRUTO = VoltajeEspacio.REGISTRATE.item("platino_bruto", Item::new).register();
    public static final ItemEntry<Item> LINGOTE_PLATINO = VoltajeEspacio.REGISTRATE.item("lingote_platino", Item::new).register();
    public static final ItemEntry<Item> IRIDIO_BRUTO = VoltajeEspacio.REGISTRATE.item("iridio_bruto", Item::new).properties(p -> p.rarity(Rarity.UNCOMMON).fireResistant()).register();
    public static final ItemEntry<Item> LINGOTE_IRIDIO = VoltajeEspacio.REGISTRATE.item("lingote_iridio", Item::new).properties(p -> p.rarity(Rarity.UNCOMMON).fireResistant()).register();
    public static final ItemEntry<DeferredSpawnEggItem> HUEVO_DRON = huevo("dron_minero", EspacioRegistro.DRON_MINERO, 0xD9A21E, 0xE2382A);

    // ---------------------------------------------------------------- lo de Venus

    public static final ItemEntry<GloboItem> GLOBO = VoltajeEspacio.REGISTRATE
            .item("globo_venusiano", GloboItem::new).properties(p -> p.rarity(Rarity.EPIC)).register();
    /** La moneda de las ciudades flotantes; en un horno se hace lingote. */
    public static final ItemEntry<Item> CRISTAL_BISMUTO = VoltajeEspacio.REGISTRATE.item("cristal_bismuto", Item::new).register();
    public static final ItemEntry<Item> LINGOTE_BISMUTO = VoltajeEspacio.REGISTRATE.item("lingote_bismuto", Item::new).register();
    public static final ItemEntry<Item> AZUFRE = VoltajeEspacio.REGISTRATE.item("azufre", Item::new).register();
    public static final ItemEntry<Item> PLANCTON = VoltajeEspacio.REGISTRATE.item("plancton_nubes", Item::new)
            .properties(p -> p.food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.4f).alwaysEdible().fast()
                    .effect(() -> new MobEffectInstance(MobEffects.SLOW_FALLING, 400), 1).build()))
            .register();
    public static final ItemEntry<Item> CAPARAZON = VoltajeEspacio.REGISTRATE.item("caparazon_escoria", Item::new).properties(Item.Properties::fireResistant).register();
    public static final ItemEntry<Item> PLACA_TERMICA = VoltajeEspacio.REGISTRATE.item("placa_termica", Item::new).properties(p -> p.rarity(Rarity.UNCOMMON).fireResistant()).register();
    public static final ItemEntry<CapsulaFrioItem> CAPSULA_FRIO = VoltajeEspacio.REGISTRATE.item("capsula_frio", CapsulaFrioItem::new).properties(p -> p.stacksTo(16)).register();
    public static final ItemEntry<Item> CORAZON_MAGMA = VoltajeEspacio.REGISTRATE.item("corazon_magma", Item::new).properties(p -> p.rarity(Rarity.EPIC).stacksTo(16).fireResistant()).register();
    public static final ItemEntry<MartilloVolcanicoItem> MARTILLO = VoltajeEspacio.REGISTRATE
            .item("martillo_volcanico", MartilloVolcanicoItem::new).properties(p -> p.rarity(Rarity.EPIC).fireResistant()).register();
    public static final ItemEntry<DeferredSpawnEggItem> HUEVO_CANGREJO = huevo("cangrejo_escoria", EspacioRegistro.CANGREJO, 0x4A3A34, 0xFF7A2A);
    public static final ItemEntry<DeferredSpawnEggItem> HUEVO_MANTA = huevo("manta_nubes", EspacioRegistro.MANTA, 0xE8C27A, 0x7C5CC8);
    public static final ItemEntry<DeferredSpawnEggItem> HUEVO_COLONO = huevo("colono_venus", EspacioRegistro.COLONO, 0xF2EAD8, 0xE0A52A);
    public static final ItemEntry<DeferredSpawnEggItem> HUEVO_COLOSO = huevo("coloso", EspacioRegistro.COLOSO, 0x2A2222, 0xFFB02A);

    // ---------------------------------------------------------------- titanio y helio-3

    public static final ItemEntry<Item> TITANIO_BRUTO = VoltajeEspacio.REGISTRATE.item("titanio_bruto", Item::new).register();
    public static final ItemEntry<Item> LINGOTE_TITANIO = VoltajeEspacio.REGISTRATE.item("lingote_titanio", Item::new).register();
    public static final ItemEntry<Item> HELIO3 = VoltajeEspacio.REGISTRATE.item("helio3", Item::new).properties(p -> p.rarity(Rarity.UNCOMMON)).register();

    // ---------------------------------------------------------------- lo de Marte

    public static final ItemEntry<Item> WOLFRAMIO_BRUTO = VoltajeEspacio.REGISTRATE.item("wolframio_bruto", Item::new).register();
    public static final ItemEntry<Item> LINGOTE_WOLFRAMIO = VoltajeEspacio.REGISTRATE.item("lingote_wolframio", Item::new).properties(Item.Properties::fireResistant).register();
    public static final ItemEntry<Item> OLIVINO = VoltajeEspacio.REGISTRATE.item("olivino", Item::new).register();

    /** El titanio: pica lo mismo que el diamante, pero más deprisa, y aguanta más. */
    private static final Tier TITANIO = new SimpleTier(BlockTags.INCORRECT_FOR_DIAMOND_TOOL, 1_950, 10, 3.5f, 16, () -> Ingredient.of(LINGOTE_TITANIO.get()));

    public static final ItemEntry<PickaxeItem> PICO = VoltajeEspacio.REGISTRATE
            .item("pico_titanio", p -> new PickaxeItem(TITANIO, p.attributes(PickaxeItem.createAttributes(TITANIO, 1, -2.8f)))).register();
    public static final ItemEntry<SwordItem> ESPADA = VoltajeEspacio.REGISTRATE
            .item("espada_titanio", p -> new SwordItem(TITANIO, p.attributes(SwordItem.createAttributes(TITANIO, 3, -2.3f)))).register();
    public static final ItemEntry<AxeItem> HACHA = VoltajeEspacio.REGISTRATE
            .item("hacha_titanio", p -> new AxeItem(TITANIO, p.attributes(AxeItem.createAttributes(TITANIO, 5, -3)))).register();
    public static final ItemEntry<ShovelItem> PALA = VoltajeEspacio.REGISTRATE
            .item("pala_titanio", p -> new ShovelItem(TITANIO, p.attributes(ShovelItem.createAttributes(TITANIO, 1.5f, -3)))).register();
    public static final ItemEntry<HoeItem> AZADA = VoltajeEspacio.REGISTRATE
            .item("azada_titanio", p -> new HoeItem(TITANIO, p.attributes(HoeItem.createAttributes(TITANIO, -3, 0)))).register();

    private static ItemEntry<TrajeEspacialItem> traje(String nombre, ArmorItem.Type tipo) {
        return VoltajeEspacio.REGISTRATE.item(nombre, p -> new TrajeEspacialItem(tipo, p)).properties(p -> p.rarity(Rarity.UNCOMMON)).register();
    }

    private static ItemEntry<ModuloItem> modulo(String nombre, String para) {
        return VoltajeEspacio.REGISTRATE.<ModuloItem>item(nombre, p -> new ModuloItem(p, nombre, para)).properties(p -> p.rarity(Rarity.UNCOMMON)).register();
    }

    private static ItemEntry<DeferredSpawnEggItem> huevo(String bicho, java.util.function.Supplier<? extends net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.Mob>> tipo, int fondo, int manchas) {
        return VoltajeEspacio.REGISTRATE.<DeferredSpawnEggItem>item(bicho + "_spawn_egg", p -> new DeferredSpawnEggItem(tipo, fondo, manchas, p)).register();
    }

    /** Se llama desde la clase principal para que Java cargue esta clase. */
    public static void register() {
    }
}
