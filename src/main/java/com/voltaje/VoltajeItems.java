package com.voltaje;

import com.simibubi.create.content.processing.sequenced.SequencedAssemblyItem;
import com.tterrag.registrate.util.entry.ItemEntry;
import com.voltaje.item.BateriaPortatilItem;
import com.voltaje.item.TaladroItem;
import com.voltaje.item.JetpackItem;
import com.voltaje.item.MotosierraItem;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public class VoltajeItems {

    /** Bloques que mina rápido el taladro (los de pico y los de pala). */
    public static final TagKey<Block> MINEABLE_TALADRO =
            TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "mineable/taladro"));

    public static final ItemEntry<BateriaPortatilItem> BATERIA_PORTATIL = Voltaje.REGISTRATE
            .item("bateria_portatil", BateriaPortatilItem::new)
            .register();

    public static final ItemEntry<TaladroItem> TALADRO = Voltaje.REGISTRATE
            .item("taladro_electrico", p -> new TaladroItem(MINEABLE_TALADRO, p))
            .register();

    public static final ItemEntry<JetpackItem> JETPACK = Voltaje.REGISTRATE
            .item("jetpack", JetpackItem::new)
            .register();

    public static final ItemEntry<MotosierraItem> MOTOSIERRA = Voltaje.REGISTRATE
            .item("motosierra", MotosierraItem::new)
            .register();

    // Piezas que se fabrican con máquinas de Create
    public static final ItemEntry<Item> BOBINA_COBRE = Voltaje.REGISTRATE
            .item("bobina_cobre", Item::new)
            .register();

    public static final ItemEntry<Item> CIRCUITO = Voltaje.REGISTRATE
            .item("circuito", Item::new)
            .register();

    public static final ItemEntry<SequencedAssemblyItem> CIRCUITO_INCOMPLETO = Voltaje.REGISTRATE
            .item("circuito_incompleto", SequencedAssemblyItem::new)
            .register();

    public static void register() {
    }
}
