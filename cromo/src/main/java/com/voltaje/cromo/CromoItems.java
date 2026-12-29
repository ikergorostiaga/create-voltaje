package com.voltaje.cromo;

import java.util.EnumMap;
import java.util.Map;

import com.tterrag.registrate.util.entry.ItemEntry;
import com.voltaje.cromo.cuerpo.Implante;
import com.voltaje.cromo.item.FirmwareItem;
import com.voltaje.cromo.item.ImplanteItem;
import com.voltaje.cromo.item.InhibidorItem;
import com.voltaje.cromo.item.InyectorItem;
import com.voltaje.item.ObjetoConEnergia;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;

public class CromoItems {

    /** Un objeto por implante; la calidad va dentro del objeto. */
    public static final Map<Implante, ItemEntry<ImplanteItem>> IMPLANTES = new EnumMap<>(Implante.class);

    static {
        for (Implante i : Implante.values())
            IMPLANTES.put(i, VoltajeCromo.REGISTRATE.item(i.id, p -> new ImplanteItem(p, i)).properties(p -> p.stacksTo(1)).register());
    }

    public static final ItemEntry<InyectorItem> INYECTOR = VoltajeCromo.REGISTRATE.item("inyector", InyectorItem::new).register();

    /** Lo que calma la ciberpsicosis un rato. */
    public static final ItemEntry<InhibidorItem> INHIBIDOR = VoltajeCromo.REGISTRATE.item("inhibidor", InhibidorItem::new).register();

    public static final ItemEntry<Item> LINGOTE_CROMO = pieza("lingote_cromo");
    public static final ItemEntry<Item> PLACA_CROMO = pieza("placa_cromo");
    /** El esqueleto de metal del que sale cualquier implante. */
    public static final ItemEntry<Item> CHASIS = pieza("chasis_implante");
    public static final ItemEntry<Item> CHIP_NEURAL = pieza("chip_neural");
    /** Lo que sube de calidad un implante, en la mesa de herrería. */
    public static final ItemEntry<FirmwareItem> FIRMWARE_RARO = VoltajeCromo.REGISTRATE
            .item("firmware_raro", p -> new FirmwareItem(p, "un implante común", "raro")).properties(p -> p.rarity(Rarity.RARE)).register();
    public static final ItemEntry<FirmwareItem> FIRMWARE_LEGENDARIO = VoltajeCromo.REGISTRATE
            .item("firmware_legendario", p -> new FirmwareItem(p, "un implante raro", "legendario")).properties(p -> p.rarity(Rarity.EPIC)).register();

    private static ItemEntry<Item> pieza(String nombre) {
        return VoltajeCromo.REGISTRATE.item(nombre, Item::new).register();
    }

    public static ItemStack inyectorLleno() {
        ItemStack s = INYECTOR.asStack();
        ObjetoConEnergia.setEnergia(s, INYECTOR.get().getCapacidad());
        return s;
    }

    /** Se llama desde la clase principal para que Java cargue esta clase. */
    public static void register() {
    }
}
