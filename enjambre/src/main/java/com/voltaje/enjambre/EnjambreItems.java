package com.voltaje.enjambre;

import com.voltaje.enjambre.base.FeromonaItem;
import com.voltaje.enjambre.base.NanitesItem;
import com.tterrag.registrate.util.entry.ItemEntry;
import com.voltaje.enjambre.caza.ModuloItem;
import com.voltaje.enjambre.colmena.NucleoReinaItem;
import com.voltaje.enjambre.llegada.SemillaItem;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;

/** Los objetos de Enjambre. */
public class EnjambreItems {

    public static final ItemEntry<NanitesItem> NANITES = VoltajeEnjambre.REGISTRATE.item("nanites", NanitesItem::new).register();
    public static final ItemEntry<FeromonaItem> FEROMONA = VoltajeEnjambre.REGISTRATE.item("feromona", FeromonaItem::new).properties(p -> p.stacksTo(1)).register();
    public static final ItemEntry<SemillaItem> SEMILLA = VoltajeEnjambre.REGISTRATE.item("semilla_nanites", SemillaItem::new).properties(p -> p.stacksTo(1).rarity(Rarity.EPIC).fireResistant()).register();

    public static final ItemEntry<ModuloItem> MODULO = VoltajeEnjambre.REGISTRATE.item("modulo_cazador", ModuloItem::new).properties(p -> p.stacksTo(16)).register();
    public static final ItemEntry<NucleoReinaItem> NUCLEO_REINA = VoltajeEnjambre.REGISTRATE.item("nucleo_reina", NucleoReinaItem::new).properties(p -> p.stacksTo(4).rarity(Rarity.EPIC).fireResistant()).register();

    /** Se llama desde la clase principal para que Java cargue esta clase. */
    public static void register() {
    }
}
