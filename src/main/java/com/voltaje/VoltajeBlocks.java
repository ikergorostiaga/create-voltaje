package com.voltaje;

import com.simibubi.create.api.stress.BlockStressValues;
import com.tterrag.registrate.util.entry.BlockEntry;
import com.voltaje.cable.CableBlock;
import com.voltaje.calentador.CalentadorBlock;
import com.voltaje.dinamo.DinamoBlock;
import com.voltaje.motor.MotorElectricoBlock;

import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;

public class VoltajeBlocks {

    /**
     * Cuánto estrés (SU) consume el dínamo por cada RPM.
     * A 64 RPM consume 64 x 8 = 512 SU.
     */
    public static final double DINAMO_STRESS_IMPACT = 8.0;

    /**
     * Cuánto estrés (SU) aporta el motor eléctrico por cada RPM.
     * A 64 RPM aporta 64 x 8 = 512 SU.
     */
    public static final double MOTOR_STRESS_CAPACITY = 8.0;

    public static final BlockEntry<DinamoBlock> DINAMO = Voltaje.REGISTRATE
            .block("dinamo", DinamoBlock::new)
            .properties(p -> p.mapColor(MapColor.COLOR_ORANGE)
                    .strength(3.0f, 6.0f)
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .requiresCorrectToolForDrops())
            .onRegister(block -> BlockStressValues.IMPACTS.register(block, () -> DINAMO_STRESS_IMPACT))
            .item()
            .build()
            .register();

    public static final BlockEntry<MotorElectricoBlock> MOTOR_ELECTRICO = Voltaje.REGISTRATE
            .block("motor_electrico", MotorElectricoBlock::new)
            .properties(p -> p.mapColor(MapColor.COLOR_GRAY)
                    .strength(3.0f, 6.0f)
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .requiresCorrectToolForDrops())
            .onRegister(block -> BlockStressValues.CAPACITIES.register(block, () -> MOTOR_STRESS_CAPACITY))
            .item()
            .build()
            .register();

    public static final BlockEntry<CableBlock> CABLE = Voltaje.REGISTRATE
            .block("cable", CableBlock::new)
            .properties(p -> p.mapColor(MapColor.COLOR_BLACK)
                    .strength(0.5f)
                    .sound(SoundType.WOOL)
                    .noOcclusion())
            .item()
            .build()
            .register();

    public static final BlockEntry<CalentadorBlock> CALENTADOR = Voltaje.REGISTRATE
            .block("calentador", CalentadorBlock::new)
            .properties(p -> p.mapColor(MapColor.COLOR_GRAY)
                    .strength(3.0f, 6.0f)
                    .sound(SoundType.METAL)
                    .lightLevel(CalentadorBlock::lightFor)
                    .requiresCorrectToolForDrops())
            .item()
            .build()
            .register();

    /** Se llama desde la clase principal para que Java cargue esta clase. */
    public static void register() {
    }
}
