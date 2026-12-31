package com.voltaje.cromo.ciber;

import java.util.EnumMap;
import java.util.Map;

import com.tterrag.registrate.util.entry.ItemEntry;
import com.voltaje.cromo.VoltajeCromo;
import com.voltaje.item.ObjetoConEnergia;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;

/** Los objetos de la red: los programas, la cubierta para conectarse en cualquier sitio, el disco con datos y el virus domesticado. */
public final class CiberItems {

    public static final Map<Programa, ItemEntry<ProgramaItem>> PROGRAMAS = new EnumMap<>(Programa.class);

    static {
        for (Programa p : Programa.values())
            PROGRAMAS.put(p, VoltajeCromo.REGISTRATE.item(p.id, q -> new ProgramaItem(q, p)).register());
    }

    public static final ItemEntry<CubiertaItem> CUBIERTA = VoltajeCromo.REGISTRATE.item("cubierta", CubiertaItem::new).properties(p -> p.rarity(Rarity.RARE)).register();
    public static final ItemEntry<DiscoItem> DISCO = VoltajeCromo.REGISTRATE.item("disco_datos", DiscoItem::new).register();
    public static final ItemEntry<MascotaItem> MASCOTA = VoltajeCromo.REGISTRATE.item("virus_domesticado", MascotaItem::new).properties(p -> p.stacksTo(1).rarity(Rarity.EPIC)).register();

    private CiberItems() {
    }

    public static ItemStack cubiertaLlena() {
        ItemStack s = CUBIERTA.asStack();
        ObjetoConEnergia.setEnergia(s, CUBIERTA.get().getCapacidad());
        return s;
    }

    public static void register() {
    }
}
