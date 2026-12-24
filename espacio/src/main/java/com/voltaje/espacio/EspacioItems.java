package com.voltaje.espacio;

import com.tterrag.registrate.util.entry.ItemEntry;
import com.voltaje.espacio.carga.CoheteCargaEntity;
import com.voltaje.espacio.cohete.CoheteLunarEntity;
import com.voltaje.espacio.cohete.CoheteLunarItem;
import com.voltaje.espacio.cohete.CoheteMarcianoEntity;
import com.voltaje.espacio.oxigeno.BombonaItem;
import com.voltaje.espacio.oxigeno.TrajeEspacialItem;
import com.voltaje.espacio.propulsores.PropulsoresItem;
import com.voltaje.espacio.rover.RoverItem;

import net.minecraft.tags.BlockTags;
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
import net.neoforged.neoforge.common.SimpleTier;

public class EspacioItems {

    public static final ItemEntry<CoheteLunarItem> COHETE = VoltajeEspacio.REGISTRATE
            .item("cohete_lunar", p -> new CoheteLunarItem(p, EspacioRegistro.COHETE, CoheteLunarEntity.CAPACIDAD,
                    "Ponlo en una Plataforma de lanzamiento y te lleva a la Luna", "Ida y vuelta: 10000 mB de gasolina. Dos plazas"))
            .properties(p -> p.rarity(Rarity.RARE))
            .register();

    public static final ItemEntry<CoheteLunarItem> COHETE_MARCIANO = VoltajeEspacio.REGISTRATE
            .item("cohete_marciano", p -> new CoheteLunarItem(p, EspacioRegistro.COHETE_MARCIANO, CoheteMarcianoEntity.CAPACIDAD,
                    "Llega a Marte y a la Luna: dentro se elige con izquierda y derecha", "Marte, ida y vuelta: 30000 mB. Cuatro plazas y bodega", "Agachado + clic derecho: bodega · Golpéalo para recogerlo"))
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

    /** Se llama desde la clase principal para que Java cargue esta clase. */
    public static void register() {
    }
}
