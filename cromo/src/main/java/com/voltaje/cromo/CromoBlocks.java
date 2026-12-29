package com.voltaje.cromo;

import com.tterrag.registrate.util.entry.BlockEntry;
import com.voltaje.cromo.sillon.SillonBlock;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

public class CromoBlocks {

    /** El sillón de operaciones: ocupa dos bloques, como una cama. */
    public static final BlockEntry<SillonBlock> SILLON = VoltajeCromo.REGISTRATE
            .block("sillon_operaciones", SillonBlock::new)
            .properties(p -> p.mapColor(MapColor.METAL).strength(3, 6).sound(SoundType.NETHERITE_BLOCK).noOcclusion().pushReaction(PushReaction.BLOCK)
                    .lightLevel(st -> 7).requiresCorrectToolForDrops())
            .item().build().register();

    public static final BlockEntry<Block> BLOQUE_CROMO = VoltajeCromo.REGISTRATE
            .block("bloque_cromo", Block::new)
            .properties(p -> p.mapColor(MapColor.METAL).strength(4, 6).sound(SoundType.NETHERITE_BLOCK).requiresCorrectToolForDrops())
            .item().build().register();

    /** Se llama desde la clase principal para que Java cargue esta clase. */
    public static void register() {
    }
}
