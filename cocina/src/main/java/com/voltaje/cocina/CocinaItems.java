package com.voltaje.cocina;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import com.tterrag.registrate.util.entry.ItemEntry;
import com.voltaje.cocina.carta.GorroItem;
import com.voltaje.cocina.carta.Plato;
import com.voltaje.cocina.carta.PlatoItem;
import com.voltaje.cocina.carta.RecetarioItem;
import com.voltaje.cocina.carta.SartenItem;
import com.voltaje.cocina.robot.CamareroItem;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;

/** Los objetos de Cocina. */
public class CocinaItems {

    // ---- los utensilios
    public static final ItemEntry<RecetarioItem> RECETARIO = VoltajeCocina.REGISTRATE.item("recetario", RecetarioItem::new).properties(p -> p.stacksTo(1)).register();
    public static final ItemEntry<Item> CUCHILLO = VoltajeCocina.REGISTRATE.item("cuchillo", Item::new).properties(p -> p.durability(600).attributes(SwordItem.createAttributes(Tiers.IRON, 2, -1.6f))).register();
    public static final ItemEntry<Item> PLATO = simple("plato");
    public static final ItemEntry<SartenItem> SARTEN = VoltajeCocina.REGISTRATE.item("sarten", SartenItem::new).properties(p -> p.stacksTo(1).attributes(SwordItem.createAttributes(Tiers.IRON, 5, -3f))).register();
    public static final ItemEntry<Item> OLLA = VoltajeCocina.REGISTRATE.item("olla", Item::new).properties(p -> p.stacksTo(1)).register();
    public static final ItemEntry<GorroItem> GORRO = VoltajeCocina.REGISTRATE.item("gorro_chef", GorroItem::new).properties(p -> p.stacksTo(1)).register();
    public static final ItemEntry<CamareroItem> CAMARERO = VoltajeCocina.REGISTRATE.item("robot_camarero", CamareroItem::new).register();

    // ---- el huerto
    public static final ItemEntry<Item> TOMATE = comida("tomate", 2, 0.3f), LECHUGA = comida("lechuga", 1, 0.3f);
    public static final ItemEntry<ItemNameBlockItem> CEBOLLA = VoltajeCocina.REGISTRATE.item("cebolla", p -> new ItemNameBlockItem(CocinaBlocks.CEBOLLAS.get(), p)).properties(p -> p.food(sencilla(1, 0.3f))).register(),
            ARROZ = semilla("arroz", CocinaBlocks.ARROZAL), SEMILLAS_TOMATE = semilla("semillas_tomate", CocinaBlocks.TOMATERA), SEMILLAS_LECHUGA = semilla("semillas_lechuga", CocinaBlocks.LECHUGAS);

    // ---- a medio hacer
    public static final ItemEntry<Item> RODAJAS = comida("tomate_rodajas", 1, 0.3f), TROCEADA = comida("lechuga_troceada", 1, 0.3f), PICADA = simple("cebolla_picada"), PATATAS = simple("patatas_cortadas"),
            QUESO = comida("queso", 5, 0.6f), LONCHAS = comida("queso_lonchas", 2, 0.6f), PAN = comida("pan_cortado", 2, 0.6f), CARNE = simple("carne_picada"), BURGER = comida("carne_burger", 6, 0.8f),
            FILETE = comida("filete_pescado", 1, 0.2f), MASA = simple("masa_estirada"), TENTACULO = simple("tentaculo");
    /** Lo que sale si te despistas. */
    public static final ItemEntry<Item> QUEMADO = VoltajeCocina.REGISTRATE.item("comida_quemada", Item::new)
            .properties(p -> p.food(new FoodProperties.Builder().nutrition(1).saturationModifier(0).alwaysEdible().effect(() -> new MobEffectInstance(MobEffects.CONFUSION, 200), 0.8f).build())).register();

    // ---- la carta
    public static final Map<Plato, ItemEntry<PlatoItem>> PLATOS = platos();

    private static Map<Plato, ItemEntry<PlatoItem>> platos() {
        Map<Plato, ItemEntry<PlatoItem>> m = new EnumMap<>(Plato.class);
        for (Plato x : Plato.TODOS)
            m.put(x, VoltajeCocina.REGISTRATE.item(x.id, p -> new PlatoItem(p, x))
                    .properties(p -> p.stacksTo(16).food(new FoodProperties.Builder().nutrition(x.llena).saturationModifier(x.sacia).alwaysEdible().usingConvertsTo(CocinaItems.PLATO.get()).build())).register());
        return m;
    }

    public static List<ItemEntry<?>> utensilios() {
        return List.of(CUCHILLO, PLATO, SARTEN, OLLA, GORRO, CAMARERO);
    }

    public static List<ItemEntry<?>> ingredientes() {
        return List.of(TOMATE, LECHUGA, CEBOLLA, ARROZ, SEMILLAS_TOMATE, SEMILLAS_LECHUGA, TENTACULO, QUESO, RODAJAS, TROCEADA, PICADA, PATATAS, LONCHAS, PAN, CARNE, FILETE, MASA, BURGER, QUEMADO);
    }

    private static FoodProperties sencilla(int llena, float sacia) {
        return new FoodProperties.Builder().nutrition(llena).saturationModifier(sacia).build();
    }

    private static ItemEntry<Item> simple(String id) {
        return VoltajeCocina.REGISTRATE.item(id, Item::new).register();
    }

    private static ItemEntry<Item> comida(String id, int llena, float sacia) {
        return VoltajeCocina.REGISTRATE.item(id, Item::new).properties(p -> p.food(sencilla(llena, sacia))).register();
    }

    private static ItemEntry<ItemNameBlockItem> semilla(String id, com.tterrag.registrate.util.entry.BlockEntry<?> planta) {
        return VoltajeCocina.REGISTRATE.item(id, p -> new ItemNameBlockItem(planta.get(), p)).register();
    }

    /** Se llama desde la clase principal para que Java cargue esta clase. */
    public static void register() {
    }
}
