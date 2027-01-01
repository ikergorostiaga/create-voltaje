package com.voltaje.enjambre;

import com.tterrag.registrate.util.entry.ItemEntry;
import com.voltaje.enjambre.llegada.SemillaItem;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;

/** Los objetos de Enjambre. */
public class EnjambreItems {

    public static final ItemEntry<Item> NANITES = VoltajeEnjambre.REGISTRATE.item("nanites", Item::new).register();
    public static final ItemEntry<SemillaItem> SEMILLA = VoltajeEnjambre.REGISTRATE.item("semilla_nanites", SemillaItem::new).properties(p -> p.stacksTo(1).rarity(Rarity.EPIC).fireResistant()).register();

    /** Se llama desde la clase principal para que Java cargue esta clase. */
    public static void register() {
    }
}
