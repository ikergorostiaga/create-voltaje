package com.voltaje.heroe;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import com.tterrag.registrate.util.entry.ItemEntry;
import com.voltaje.heroe.traje.BrazaleteItem;
import com.voltaje.heroe.traje.Modelo;
import com.voltaje.heroe.traje.Modulo;
import com.voltaje.heroe.traje.ModuloItem;
import com.voltaje.heroe.traje.TrajeItem;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;

/** Los objetos de Héroe. */
public class HeroeItems {

    public static final Map<Modelo, ItemEntry<TrajeItem>> TRAJES = trajes();
    public static final ItemEntry<BrazaleteItem> BRAZALETE = VoltajeHeroe.REGISTRATE.item("brazalete", BrazaleteItem::new).properties(p -> p.stacksTo(1)).register();
    public static final Map<Modulo, ItemEntry<ModuloItem>> MODULOS = modulos();
    public static final ItemEntry<Item> NUCLEO_ARCO = VoltajeHeroe.REGISTRATE.item("nucleo_arco", Item::new).register(), PLACA = VoltajeHeroe.REGISTRATE.item("placa_blindada", Item::new).register(),
            NUCLEO_INESTABLE = VoltajeHeroe.REGISTRATE.<Item>item("nucleo_inestable", NucleoInestable::new).properties(p -> p.stacksTo(16).rarity(Rarity.RARE).fireResistant()).register();

    /** Dice de dónde sale, que no se fabrica. */
    private static class NucleoInestable extends Item {
        NucleoInestable(Properties p) {
            super(p);
        }

        @Override
        public void appendHoverText(ItemStack s, TooltipContext c, List<Component> t, TooltipFlag f) {
            t.add(Component.literal("Lo suelta el Doctor Cortocircuito. Se le reta").withStyle(ChatFormatting.GRAY));
            t.add(Component.literal("en la Central de emergencias, con fama 40").withStyle(ChatFormatting.GRAY));
        }
    }

    private static Map<Modelo, ItemEntry<TrajeItem>> trajes() {
        Map<Modelo, ItemEntry<TrajeItem>> m = new EnumMap<>(Modelo.class);
        for (Modelo x : Modelo.TODOS)
            m.put(x, VoltajeHeroe.REGISTRATE.item("traje_" + x.id, p -> new TrajeItem(p, x)).properties(p -> p.stacksTo(1).fireResistant().rarity(x == Modelo.COLOSO ? Rarity.EPIC : x == Modelo.CHATARRA ? Rarity.UNCOMMON : Rarity.RARE)).register());
        return m;
    }

    private static Map<Modulo, ItemEntry<ModuloItem>> modulos() {
        Map<Modulo, ItemEntry<ModuloItem>> m = new EnumMap<>(Modulo.class);
        for (Modulo x : Modulo.TODOS)
            m.put(x, VoltajeHeroe.REGISTRATE.item(x.objeto(), p -> new ModuloItem(p, x)).properties(p -> p.stacksTo(16)).register());
        return m;
    }

    public static List<ItemEntry<?>> piezas() {
        return List.of(NUCLEO_ARCO, PLACA, NUCLEO_INESTABLE);
    }

    /** Se llama desde la clase principal para que Java cargue esta clase. */
    public static void register() {
    }
}
