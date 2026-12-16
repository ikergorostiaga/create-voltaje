package com.voltaje;

import com.simibubi.create.api.stress.BlockStressValues;
import com.tterrag.registrate.util.entry.BlockEntry;
import com.voltaje.cable.CableBlock;
import com.voltaje.calentador.CalentadorBlock;
import com.voltaje.bateria.BateriaBlock;
import com.voltaje.dinamo.DinamoBlock;
import com.voltaje.iman.ElectroimanBlock;
import com.voltaje.lampara.LamparaBlock;
import com.voltaje.solar.PanelSolarBlock;
import com.voltaje.trituradora.TrituradoraBlock;
import com.voltaje.horno.HornoBlock;
import com.voltaje.medidor.MedidorBlock;
import com.voltaje.tesla.TeslaBlock;
import com.voltaje.motor.MotorElectricoBlock;

import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;

public class VoltajeBlocks {

    // Los números (estrés por RPM, etc.) están en VoltajeConfig y en config/voltaje-common.toml

    public static final BlockEntry<DinamoBlock> DINAMO = Voltaje.REGISTRATE
            .block("dinamo", DinamoBlock::new)
            .properties(p -> p.mapColor(MapColor.COLOR_ORANGE)
                    .strength(3.0f, 6.0f)
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .requiresCorrectToolForDrops())
            .onRegister(block -> BlockStressValues.IMPACTS.register(block, () -> VoltajeConfig.get(VoltajeConfig.DINAMO_STRESS_PER_RPM)))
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
            .onRegister(block -> BlockStressValues.CAPACITIES.register(block, () -> VoltajeConfig.get(VoltajeConfig.MOTOR_STRESS_PER_RPM)))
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

    public static final BlockEntry<BateriaBlock> BATERIA = Voltaje.REGISTRATE
            .block("bateria", BateriaBlock::new)
            .properties(p -> p.mapColor(MapColor.COLOR_GRAY)
                    .strength(3.0f, 6.0f)
                    .sound(SoundType.METAL)
                    .requiresCorrectToolForDrops())
            .item()
            .build()
            .register();

    public static final BlockEntry<MedidorBlock> MEDIDOR = Voltaje.REGISTRATE
            .block("medidor", MedidorBlock::new)
            .properties(p -> p.mapColor(MapColor.COLOR_GRAY)
                    .strength(3.0f, 6.0f)
                    .sound(SoundType.METAL)
                    .requiresCorrectToolForDrops())
            .item()
            .build()
            .register();

    public static final BlockEntry<HornoBlock> HORNO = Voltaje.REGISTRATE
            .block("horno_electrico", HornoBlock::new)
            .properties(p -> p.mapColor(MapColor.COLOR_GRAY)
                    .strength(3.0f, 6.0f)
                    .sound(SoundType.METAL)
                    .lightLevel(HornoBlock::lightFor)
                    .requiresCorrectToolForDrops())
            .item()
            .build()
            .register();

    public static final BlockEntry<TeslaBlock> TESLA = Voltaje.REGISTRATE
            .block("bobina_tesla", TeslaBlock::new)
            .properties(p -> p.mapColor(MapColor.COLOR_GRAY)
                    .strength(3.0f, 6.0f)
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .lightLevel(s -> 5)
                    .requiresCorrectToolForDrops())
            .item()
            .build()
            .register();

    public static final BlockEntry<PanelSolarBlock> PANEL_SOLAR = Voltaje.REGISTRATE
            .block("panel_solar", PanelSolarBlock::new)
            .properties(p -> p.mapColor(MapColor.COLOR_GRAY)
                    .strength(3.0f, 6.0f)
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .requiresCorrectToolForDrops())
            .item()
            .build()
            .register();

    public static final BlockEntry<LamparaBlock> LAMPARA = Voltaje.REGISTRATE
            .block("lampara_electrica", LamparaBlock::new)
            .properties(p -> p.mapColor(MapColor.COLOR_GRAY)
                    .strength(3.0f, 6.0f)
                    .sound(SoundType.METAL)
                    .lightLevel(LamparaBlock::lightFor)
                    .requiresCorrectToolForDrops())
            .item()
            .build()
            .register();

    public static final BlockEntry<ElectroimanBlock> ELECTROIMAN = Voltaje.REGISTRATE
            .block("electroiman", ElectroimanBlock::new)
            .properties(p -> p.mapColor(MapColor.COLOR_GRAY)
                    .strength(3.0f, 6.0f)
                    .sound(SoundType.METAL)
                    .requiresCorrectToolForDrops())
            .item()
            .build()
            .register();

    public static final BlockEntry<TrituradoraBlock> TRITURADORA = Voltaje.REGISTRATE
            .block("trituradora", TrituradoraBlock::new)
            .properties(p -> p.mapColor(MapColor.COLOR_GRAY)
                    .strength(3.0f, 6.0f)
                    .sound(SoundType.METAL)
                    .lightLevel(TrituradoraBlock::lightFor)
                    .requiresCorrectToolForDrops())
            .item()
            .build()
            .register();

    /** Se llama desde la clase principal para que Java cargue esta clase. */
    public static void register() {
    }
}
