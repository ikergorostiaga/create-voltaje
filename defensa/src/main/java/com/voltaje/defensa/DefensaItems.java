package com.voltaje.defensa;

import com.tterrag.registrate.util.entry.ItemEntry;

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

    private static ItemEntry<ItemConTexto> texto(String nombre, String... lineas) {
        return VoltajeDefensa.REGISTRATE.item(nombre, (Item.Properties p) -> new ItemConTexto(p, lineas)).register();
    }

    /** Se llama desde la clase principal para que Java cargue esta clase. */
    public static void register() {
    }
}
