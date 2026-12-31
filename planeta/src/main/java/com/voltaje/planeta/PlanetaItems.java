package com.voltaje.planeta;

import java.util.function.Supplier;
import com.voltaje.planeta.centro.GuanteItem;
import com.voltaje.planeta.centro.TuneladoraItem;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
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

    // ---- el Centro de la Tierra
    public static final ItemEntry<TuneladoraItem> TUNELADORA = VoltajePlaneta.REGISTRATE.item("tuneladora", TuneladoraItem::new).properties(p -> p.rarity(Rarity.RARE).fireResistant()).register();
    public static final ItemEntry<TextoItem> BROCA = VoltajePlaneta.REGISTRATE.item("broca_carbonado", p -> new TextoItem(p, "Clic derecho en una Tuneladora: abre túneles", "de cinco por cinco y va el triple de deprisa"))
            .properties(p -> p.stacksTo(1).rarity(Rarity.RARE).fireResistant()).register();
    public static final ItemEntry<TextoItem> CARBONADO = VoltajePlaneta.REGISTRATE.item("carbonado", p -> new TextoItem(p, "Diamante negro: lo más duro que hay", "Solo se encuentra en el Centro de la Tierra"))
            .properties(p -> p.rarity(Rarity.UNCOMMON).fireResistant()).register();
    public static final ItemEntry<Item> RUBI = VoltajePlaneta.REGISTRATE.item("rubi", Item::new).register();
    public static final ItemEntry<TextoItem> AGUIJON = VoltajePlaneta.REGISTRATE.item("aguijon_cristal", p -> new TextoItem(p, "Lo que queda del Escorpión de cristal", "Con él se fabrica el Guante de la Tierra"))
            .properties(p -> p.rarity(Rarity.EPIC)).register();
    public static final ItemEntry<GuanteItem> GUANTE = VoltajePlaneta.REGISTRATE.item("guante_tierra", GuanteItem::new).properties(p -> p.rarity(Rarity.EPIC)).register();
    public static final ItemEntry<DeferredSpawnEggItem> HUEVO_TOPO = huevo("topo_minero", PlanetaRegistro.TOPO, 0x4A3C3A, 0xF0A0A8);
    public static final ItemEntry<DeferredSpawnEggItem> HUEVO_GEODON = huevo("geodon", PlanetaRegistro.GEODON, 0x5A4238, 0xF06CC8);
    public static final ItemEntry<DeferredSpawnEggItem> HUEVO_ESCORPION = huevo("escorpion_cristal", PlanetaRegistro.ESCORPION, 0x2A1838, 0xFF7CE0);

    private static ItemEntry<DeferredSpawnEggItem> huevo(String bicho, Supplier<? extends EntityType<? extends Mob>> tipo, int fondo, int manchas) {
        return VoltajePlaneta.REGISTRATE.<DeferredSpawnEggItem>item(bicho + "_spawn_egg", p -> new DeferredSpawnEggItem(tipo, fondo, manchas, p)).register();
    }

    /** Se llama desde la clase principal para que Java cargue esta clase. */
    public static void register() {
    }
}
