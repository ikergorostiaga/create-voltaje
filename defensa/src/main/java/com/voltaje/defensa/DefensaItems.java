package com.voltaje.defensa;

import com.tterrag.registrate.util.entry.ItemEntry;
import com.voltaje.defensa.escudo.EscudoElectricoItem;
import com.voltaje.defensa.granada.GranadaItem;
import com.voltaje.defensa.granada.TipoGranada;
import com.voltaje.defensa.orbital.MandoOrbitalItem;
import com.voltaje.defensa.vehiculo.VehiculoItem;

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

    // ---------------------------------------------------------------- granadas

    public static final ItemEntry<GranadaItem> GRANADA_EXPLOSIVA = granada("granada_explosiva", TipoGranada.EXPLOSIVA,
            "Clic derecho para lanzarla", "Estalla con fuerza, sin romper bloques");
    public static final ItemEntry<GranadaItem> GRANADA_CONGELANTE = granada("granada_congelante", TipoGranada.CONGELANTE,
            "Clic derecho para lanzarla", "Deja a los enemigos congelados 8 segundos");
    public static final ItemEntry<GranadaItem> GRANADA_ELECTRICA = granada("granada_electrica", TipoGranada.ELECTRICA,
            "Clic derecho para lanzarla", "Un chispazo a cada enemigo cercano: los paraliza y los debilita");
    public static final ItemEntry<GranadaItem> GRANADA_GRAVEDAD = granada("granada_gravedad", TipoGranada.GRAVEDAD,
            "Clic derecho para lanzarla", "Junta a los enemigos en un punto durante 5 segundos y estalla");

    // ---------------------------------------------------------------- escudo y vehículos

    public static final ItemEntry<EscudoElectricoItem> ESCUDO_ELECTRICO = VoltajeDefensa.REGISTRATE
            .item("escudo_electrico", EscudoElectricoItem::new)
            .properties(p -> p.rarity(Rarity.UNCOMMON))
            .register();
    public static final ItemEntry<VehiculoItem> MECHA = VoltajeDefensa.REGISTRATE
            .item("mecha", p -> new VehiculoItem(p, () -> DefensaRegistro.MECHA.get(), 400_000,
                    "Clic derecho en el suelo para ponerlo, y en él para subirte",
                    "Clic izquierdo, ametralladora (balas); clic derecho, cohetes (misiles)",
                    "Agachado y clic derecho para recogerlo"))
            .properties(p -> p.rarity(Rarity.RARE).fireResistant())
            .register();
    public static final ItemEntry<VehiculoItem> TANQUE = VoltajeDefensa.REGISTRATE
            .item("tanque", p -> new VehiculoItem(p, () -> DefensaRegistro.TANQUE.get(), 600_000,
                    "Clic derecho en el suelo para ponerlo, y en él para subirte",
                    "Conduce uno y el segundo que sube maneja la torre",
                    "Clic izquierdo, cañón (obuses); clic derecho, ametralladora (balas)",
                    "Agachado y clic derecho para recogerlo"))
            .properties(p -> p.rarity(Rarity.RARE).fireResistant())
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

    private static ItemEntry<GranadaItem> granada(String nombre, TipoGranada tipo, String... lineas) {
        return VoltajeDefensa.REGISTRATE.item(nombre, (Item.Properties p) -> new GranadaItem(p, tipo, lineas)).register();
    }

    private static ItemEntry<ItemConTexto> texto(String nombre, String... lineas) {
        return VoltajeDefensa.REGISTRATE.item(nombre, (Item.Properties p) -> new ItemConTexto(p, lineas)).register();
    }

    /** Se llama desde la clase principal para que Java cargue esta clase. */
    public static void register() {
    }
}
