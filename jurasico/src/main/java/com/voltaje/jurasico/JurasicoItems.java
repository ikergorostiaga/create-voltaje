package com.voltaje.jurasico;

import java.util.EnumMap;
import java.util.Map;

import com.tterrag.registrate.util.entry.ItemEntry;
import com.voltaje.item.ObjetoConEnergia;
import com.voltaje.jurasico.dino.Especie;
import com.voltaje.jurasico.item.AdnDinoItem;
import com.voltaje.jurasico.item.HuevoItem;
import com.voltaje.jurasico.item.RifleItem;
import com.voltaje.jurasico.item.TextoItem;

import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;

public class JurasicoItems {

    public static final ItemEntry<TextoItem> FOSIL = VoltajeJurasico.REGISTRATE.item("fosil", p -> new TextoItem(p, "Límpialo en la Limpiadora de fósiles", "Puede llevar ADN de un dinosaurio de tierra")).register();
    public static final ItemEntry<TextoItem> FOSIL_MARINO = VoltajeJurasico.REGISTRATE.item("fosil_marino", p -> new TextoItem(p, "Límpialo en la Limpiadora de fósiles", "Mosasaurio o pteranodon")).register();
    public static final ItemEntry<TextoItem> AMBAR = VoltajeJurasico.REGISTRATE.item("ambar", p -> new TextoItem(p, "Con un mosquito dentro: ADN de cualquier dinosaurio,", "mucho mejor guardado que en un fósil"))
            .properties(p -> p.rarity(Rarity.UNCOMMON)).register();
    public static final ItemEntry<AdnDinoItem> ADN = VoltajeJurasico.REGISTRATE.item("adn_dino", AdnDinoItem::new).properties(p -> p.rarity(Rarity.UNCOMMON)).register();
    public static final ItemEntry<HuevoItem> HUEVO = VoltajeJurasico.REGISTRATE.item("huevo_dino", HuevoItem::new).properties(p -> p.rarity(Rarity.RARE)).register();

    public static final ItemEntry<TextoItem> SILLA = VoltajeJurasico.REGISTRATE.item("silla_dino", p -> new TextoItem(p, "Clic derecho en un dinosaurio adulto tuyo", "Con unas tijeras se la quitas")).properties(p -> p.stacksTo(1)).register();
    public static final ItemEntry<RifleItem> RIFLE = VoltajeJurasico.REGISTRATE.item("rifle_dardos", RifleItem::new).register();
    public static final ItemEntry<TextoItem> DARDO = VoltajeJurasico.REGISTRATE.item("dardo", p -> new TextoItem(p, "Para el Rifle de dardos")).register();
    public static final ItemEntry<TextoItem> VENENO = VoltajeJurasico.REGISTRATE.item("veneno_dilo", p -> new TextoItem(p, "Lo suelta el dilofosaurio", "Con él se hacen los mejores dardos")).register();

    public static final ItemEntry<Item> CARNE = VoltajeJurasico.REGISTRATE.item("carne_dino", Item::new)
            .properties(p -> p.food(new FoodProperties.Builder().nutrition(5).saturationModifier(0.4f).build())).register();
    public static final ItemEntry<Item> CARNE_ASADA = VoltajeJurasico.REGISTRATE.item("carne_dino_asada", Item::new)
            .properties(p -> p.food(new FoodProperties.Builder().nutrition(14).saturationModifier(0.9f).build())).register();

    public static final Map<Especie, ItemEntry<DeferredSpawnEggItem>> GENERADORES = new EnumMap<>(Especie.class);

    static {
        for (Especie e : Especie.values())
            GENERADORES.put(e, VoltajeJurasico.REGISTRATE.item(e.id + "_spawn_egg", p -> new DeferredSpawnEggItem(() -> JurasicoRegistro.DINOS.get(e).get(), e.color, 0xE8DCC0, p)).register());
    }

    public static ItemStack rifleLleno() {
        ItemStack s = new ItemStack(RIFLE.get());
        ObjetoConEnergia.setEnergia(s, RifleItem.CAPACIDAD);
        return s;
    }

    /** Se llama desde la clase principal para que Java cargue esta clase. */
    public static void register() {
    }
}
