package com.voltaje;

import com.simibubi.create.api.stress.BlockStressValues;
import com.tterrag.registrate.util.entry.BlockEntry;
import com.voltaje.dinamo.DinamoBlock;

import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;

public class VoltajeBlocks {

    /**
     * Cuánto estrés (SU) consume el dínamo por cada RPM.
     * A 64 RPM consume 64 x 8 = 512 SU.
     */
    public static final double DINAMO_STRESS_IMPACT = 8.0;

    public static final BlockEntry<DinamoBlock> DINAMO = Voltaje.REGISTRATE
            .block("dinamo", DinamoBlock::new)
            .properties(p -> p.mapColor(MapColor.COLOR_ORANGE)
                    .strength(3.0f, 6.0f)
                    .sound(SoundType.METAL)
                    .requiresCorrectToolForDrops())
            .onRegister(block -> BlockStressValues.IMPACTS.register(block, () -> DINAMO_STRESS_IMPACT))
            .item()
            .build()
            .register();

    /** Se llama desde la clase principal para que Java cargue esta clase. */
    public static void register() {
    }
}
