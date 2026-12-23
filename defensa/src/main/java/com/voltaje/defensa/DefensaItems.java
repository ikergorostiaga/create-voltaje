package com.voltaje.defensa;

import com.tterrag.registrate.util.entry.ItemEntry;
import com.voltaje.defensa.orbital.MandoOrbitalItem;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;

public class DefensaItems {

    public static final ItemEntry<ItemConTexto> BALAS = texto("balas", "Munición de la torreta ametralladora",
            "Cada caja da para 10 disparos");
    public static final ItemEntry<ItemConTexto> PROYECTIL_MORTERO = texto("proyectil_mortero", "Munición del mortero",
            "Estalla sin romper bloques");
    public static final ItemEntry<ItemConTexto> MISIL = texto("misil", "Munición de la torreta antiaérea",
            "Persigue a su objetivo");

    public static final ItemEntry<ItemConTexto> BALA_PERFORANTE = texto("bala_perforante", "Munición de la torreta francotiradora",
            "Atraviesa la armadura y los escudos de energía");
    public static final ItemEntry<ItemConTexto> OBUS = texto("obus", "Munición del cañón pesado",
            "Estalla con mucha fuerza, sin romper bloques");

    public static final ItemEntry<MandoOrbitalItem> MANDO_ORBITAL = VoltajeDefensa.REGISTRATE
            .item("mando_orbital", MandoOrbitalItem::new)
            .properties(p -> p.rarity(Rarity.RARE))
            .register();

    public static final ItemEntry<ItemConTexto> CHATARRA_ASEDIO = texto("chatarra_asedio", "La sueltan las oleadas que superas",
            "Sirve para fabricar mejoras de daño");

    public static final ItemEntry<ItemConTexto> MEJORA_DANO = VoltajeDefensa.REGISTRATE
            .item("mejora_dano", p -> new ItemConTexto(p, "Las torretas hacen un 25% más de daño",
                    "Clic derecho en una torreta para ponerla (hasta 4)"))
            .properties(p -> p.stacksTo(16).rarity(Rarity.UNCOMMON))
            .register();

    public static final ItemEntry<DeferredSpawnEggItem> HUEVO_COLOSO = VoltajeDefensa.REGISTRATE
            .item("coloso_asedio_spawn_egg", p -> new DeferredSpawnEggItem(DefensaRegistro.COLOSO, 0x3A4048, 0xE0502A, p))
            .register();

    public static final ItemEntry<DeferredSpawnEggItem> HUEVO_TALADRADOR = VoltajeDefensa.REGISTRATE
            .item("taladrador_spawn_egg", p -> new DeferredSpawnEggItem(DefensaRegistro.TALADRADOR, 0x6A5238, 0xF0B030, p))
            .register();
    public static final ItemEntry<DeferredSpawnEggItem> HUEVO_ESCUDERO = VoltajeDefensa.REGISTRATE
            .item("escudero_spawn_egg", p -> new DeferredSpawnEggItem(DefensaRegistro.ESCUDERO, 0x343A52, 0x50C8FF, p))
            .register();
    public static final ItemEntry<DeferredSpawnEggItem> HUEVO_DIRIGIBLE = VoltajeDefensa.REGISTRATE
            .item("dirigible_spawn_egg", p -> new DeferredSpawnEggItem(DefensaRegistro.DIRIGIBLE, 0x7A2420, 0x3A4048, p))
            .register();

    private static ItemEntry<ItemConTexto> texto(String nombre, String... lineas) {
        return VoltajeDefensa.REGISTRATE.item(nombre, (Item.Properties p) -> new ItemConTexto(p, lineas)).register();
    }

    /** Se llama desde la clase principal para que Java cargue esta clase. */
    public static void register() {
    }
}
