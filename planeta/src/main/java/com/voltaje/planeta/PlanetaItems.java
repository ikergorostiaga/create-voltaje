package com.voltaje.planeta;

import com.tterrag.registrate.util.entry.ItemEntry;
import com.voltaje.planeta.item.BotellaItem;
import com.voltaje.planeta.item.SondaItem;
import com.voltaje.planeta.item.TextoItem;

import net.minecraft.world.item.Rarity;

public class PlanetaItems {

    public static final ItemEntry<SondaItem> SONDA = VoltajePlaneta.REGISTRATE.item("sonda_tornados", SondaItem::new).properties(p -> p.stacksTo(4)).register();
    public static final ItemEntry<TextoItem> DATOS = VoltajePlaneta.REGISTRATE.item("datos_tormenta", p -> new TextoItem(p, "Lo que midió la sonda dentro de un tornado", "Cuanto más fuerte, más datos"))
            .properties(p -> p.rarity(Rarity.UNCOMMON)).register();
    public static final ItemEntry<TextoItem> CRISTAL = VoltajePlaneta.REGISTRATE.item("cristal_sismico", p -> new TextoItem(p, "Asoma en las paredes de las grietas", "que abren los terremotos"))
            .properties(p -> p.rarity(Rarity.UNCOMMON)).register();
    public static final ItemEntry<BotellaItem> TORNADO = VoltajePlaneta.REGISTRATE.item("tornado_embotellado", BotellaItem::new).properties(p -> p.stacksTo(16).rarity(Rarity.RARE)).register();

    /** Se llama desde la clase principal para que Java cargue esta clase. */
    public static void register() {
    }
}
