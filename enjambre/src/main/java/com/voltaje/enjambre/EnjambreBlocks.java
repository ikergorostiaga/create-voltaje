package com.voltaje.enjambre;

import java.util.List;

import com.tterrag.registrate.util.entry.BlockEntry;
import com.voltaje.enjambre.llegada.CapsulaBlock;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;

/** Los bloques de Enjambre. */
public class EnjambreBlocks {

    public static final BlockEntry<CapsulaBlock> CAPSULA = VoltajeEnjambre.REGISTRATE.block("capsula_estrellada", CapsulaBlock::new)
            .properties(p -> p.mapColor(MapColor.COLOR_BLACK).strength(4, 1200).sound(SoundType.NETHERITE_BLOCK).noOcclusion().lightLevel(st -> 8).isViewBlocking((st, l, pos) -> false).isSuffocating((st, l, pos) -> false))
            .item(BlockItem::new).properties(p -> p.stacksTo(1).rarity(Rarity.RARE).fireResistant()).build().register();
    public static final BlockEntry<Block> ALEACION = VoltajeEnjambre.REGISTRATE.block("aleacion_viva", Block::new).properties(p -> p.mapColor(MapColor.WARPED_WART_BLOCK).strength(2, 30).sound(SoundType.NETHERITE_BLOCK).lightLevel(st -> 7)).item().build().register();

    public static List<BlockEntry<?>> todos() {
        return List.of(ALEACION, CAPSULA);
    }

    /** Se llama desde la clase principal para que Java cargue esta clase. */
    public static void register() {
    }
}
