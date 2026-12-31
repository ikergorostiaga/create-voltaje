package com.voltaje.feria;

import com.voltaje.feria.carrera.BolidoItem;
import com.tterrag.registrate.util.entry.ItemEntry;
import com.voltaje.feria.choque.AutoChoqueItem;
import com.voltaje.feria.montana.TramoItem;
import com.voltaje.feria.puesto.AlgodonItem;
import com.voltaje.feria.puesto.GloboItem;

import net.minecraft.world.food.FoodProperties;

/** Los objetos de Feria. */
public class FeriaItems {

    public static final ItemEntry<TramoItem> TRAMO = VoltajeFeria.REGISTRATE.item("tramo_via", TramoItem::new).register();
    public static final ItemEntry<AutoChoqueItem> AUTO = VoltajeFeria.REGISTRATE.item("coche_choque", AutoChoqueItem::new).register();
    public static final ItemEntry<AlgodonItem> ALGODON = VoltajeFeria.REGISTRATE.item("algodon_azucar", AlgodonItem::new)
            .properties(p -> p.stacksTo(16).food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.3f).alwaysEdible().fast().build())).register();
    public static final ItemEntry<GloboItem> GLOBO = VoltajeFeria.REGISTRATE.item("globo", GloboItem::new).properties(p -> p.stacksTo(16)).register();

    public static final ItemEntry<BolidoItem> BOLIDO = VoltajeFeria.REGISTRATE.item("bolido", BolidoItem::new).register();

    /** Se llama desde la clase principal para que Java cargue esta clase. */
    public static void register() {
    }
}
