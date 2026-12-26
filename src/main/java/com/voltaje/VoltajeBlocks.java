package com.voltaje;

import com.simibubi.create.api.stress.BlockStressValues;
import com.tterrag.registrate.util.entry.BlockEntry;
import com.voltaje.cable.CableBlock;
import com.voltaje.calentador.CalentadorBlock;
import com.voltaje.bateria.BateriaBlock;
import com.voltaje.antena.AntenaBlock;
import com.voltaje.cargador.CargadorBlock;
import com.voltaje.creativa.BateriaCreativaBlock;
import com.voltaje.dinamo.DinamoBlock;
import com.voltaje.generador.GeneradorBlock;
import com.voltaje.iman.ElectroimanBlock;
import com.voltaje.lampara.LamparaBlock;
import com.voltaje.solar.PanelSolarBlock;
import com.voltaje.trituradora.TrituradoraBlock;
import com.voltaje.horno.HornoBlock;
import com.voltaje.medidor.MedidorBlock;
import com.voltaje.tesla.TeslaBlock;
import com.voltaje.motor.MotorElectricoBlock;
import com.voltaje.motor.MotorPotenteBlock;
import com.voltaje.bomba.BombaElectricaBlock;
import com.voltaje.pararrayos.PararrayosBlock;
import com.voltaje.geotermico.GeotermicoBlock;
import com.voltaje.valla.VallaElectricaBlock;
import com.voltaje.granja.MaquinaGranjaBlock;
import com.voltaje.granja.CosechadoraBlockEntity;
import com.voltaje.granja.AceleradorBlockEntity;
import com.voltaje.granja.CriadoraBlockEntity;
import com.voltaje.granja.EsquiladoraBlockEntity;
import com.voltaje.granja.TaladoraBlockEntity;
import com.voltaje.excavadora.ExcavadoraBlockEntity;
import com.voltaje.tubo.TuboBlock;
import com.voltaje.tubo.TuboFiltroBlock;
import com.voltaje.tubo.NivelTubo;
import com.voltaje.antenaobj.AntenaObjetosBlock;
import com.voltaje.molino.MolinoBlock;
import com.voltaje.gui.TipoGui;

import net.minecraft.world.level.block.Block;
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
            .block("cable", p -> new CableBlock(p, () -> VoltajeConfig.get(VoltajeConfig.CABLE_MAX_TRANSFER)))
            .properties(p -> p.mapColor(MapColor.COLOR_BLACK)
                    .strength(0.5f)
                    .sound(SoundType.WOOL)
                    .noOcclusion())
            .item()
            .build()
            .register();

    public static final BlockEntry<CableBlock> CABLE_ORO = Voltaje.REGISTRATE
            .block("cable_oro", p -> new CableBlock(p, () -> VoltajeConfig.get(VoltajeConfig.CABLE_ORO_MAX_TRANSFER)))
            .properties(p -> p.mapColor(MapColor.GOLD)
                    .strength(0.5f)
                    .sound(SoundType.WOOL)
                    .noOcclusion())
            .item()
            .build()
            .register();

    public static final BlockEntry<CableBlock> CABLE_SUPER = Voltaje.REGISTRATE
            .block("cable_superconductor", p -> new CableBlock(p, () -> VoltajeConfig.get(VoltajeConfig.CABLE_SUPER_MAX_TRANSFER)))
            .properties(p -> p.mapColor(MapColor.COLOR_CYAN)
                    .strength(0.5f)
                    .sound(SoundType.WOOL)
                    .lightLevel(s -> 6)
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

    public static final BlockEntry<GeneradorBlock> GENERADOR = Voltaje.REGISTRATE
            .block("generador_combustion", GeneradorBlock::new)
            .properties(p -> p.mapColor(MapColor.COLOR_GRAY)
                    .strength(3.0f, 6.0f)
                    .sound(SoundType.METAL)
                    .lightLevel(GeneradorBlock::lightFor)
                    .requiresCorrectToolForDrops())
            .item()
            .build()
            .register();

    public static final BlockEntry<AntenaBlock> ANTENA = Voltaje.REGISTRATE
            .block("antena", AntenaBlock::new)
            .properties(p -> p.mapColor(MapColor.COLOR_GRAY)
                    .strength(3.0f, 6.0f)
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .requiresCorrectToolForDrops())
            .item()
            .build()
            .register();

    public static final BlockEntry<BateriaCreativaBlock> BATERIA_CREATIVA = Voltaje.REGISTRATE
            .block("bateria_creativa", BateriaCreativaBlock::new)
            .properties(p -> p.mapColor(MapColor.COLOR_GRAY)
                    .strength(3.0f, 6.0f)
                    .sound(SoundType.METAL)
                    .requiresCorrectToolForDrops())
            .item()
            .build()
            .register();

    public static final BlockEntry<CargadorBlock> CARGADOR = Voltaje.REGISTRATE
            .block("cargador", CargadorBlock::new)
            .properties(p -> p.mapColor(MapColor.COLOR_GRAY)
                    .strength(3.0f, 6.0f)
                    .sound(SoundType.METAL)
                    .requiresCorrectToolForDrops())
            .item()
            .build()
            .register();

    public static final BlockEntry<MotorPotenteBlock> MOTOR_POTENTE = Voltaje.REGISTRATE
            .block("motor_potente", MotorPotenteBlock::new)
            .properties(p -> p.mapColor(MapColor.COLOR_YELLOW)
                    .strength(3.5f, 6.0f)
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .requiresCorrectToolForDrops())
            .onRegister(block -> BlockStressValues.CAPACITIES.register(block, () -> VoltajeConfig.get(VoltajeConfig.MOTOR_POTENTE_STRESS_PER_RPM)))
            .item()
            .build()
            .register();

    public static final BlockEntry<BombaElectricaBlock> BOMBA = Voltaje.REGISTRATE
            .block("bomba_electrica", BombaElectricaBlock::new)
            .properties(p -> p.mapColor(MapColor.COLOR_ORANGE)
                    .strength(3.0f, 6.0f)
                    .sound(SoundType.METAL)
                    .requiresCorrectToolForDrops())
            .item()
            .build()
            .register();

    public static final BlockEntry<PararrayosBlock> PARARRAYOS = Voltaje.REGISTRATE
            .block("pararrayos_electrico", PararrayosBlock::new)
            .properties(p -> p.mapColor(MapColor.COLOR_ORANGE)
                    .strength(3.0f, 6.0f)
                    .sound(SoundType.METAL)
                    .lightLevel(PararrayosBlock::lightFor)
                    .requiresCorrectToolForDrops())
            .item()
            .build()
            .register();

    public static final BlockEntry<GeotermicoBlock> GEOTERMICO = Voltaje.REGISTRATE
            .block("generador_geotermico", GeotermicoBlock::new)
            .properties(p -> p.mapColor(MapColor.COLOR_GRAY)
                    .strength(3.0f, 6.0f)
                    .sound(SoundType.METAL)
                    .lightLevel(GeotermicoBlock::lightFor)
                    .requiresCorrectToolForDrops())
            .item()
            .build()
            .register();

    public static final BlockEntry<VallaElectricaBlock> VALLA = Voltaje.REGISTRATE
            .block("valla_electrica", VallaElectricaBlock::new)
            .properties(p -> p.mapColor(MapColor.METAL)
                    .strength(2.0f, 6.0f)
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .requiresCorrectToolForDrops())
            .item()
            .build()
            .register();

    /** Se llama desde la clase principal para que Java cargue esta clase. */
    // ---------------------------------------------------------------- v0.9: granjas, tubos y más

    private static <T extends com.voltaje.granja.MaquinaGranja> BlockEntry<MaquinaGranjaBlock<T>> maquina(String nombre,
            Class<T> clase, java.util.function.Supplier<net.minecraft.world.level.block.entity.BlockEntityType<? extends T>> tipo,
            TipoGui gui, MapColor color) {
        return Voltaje.REGISTRATE
                .block(nombre, p -> new MaquinaGranjaBlock<T>(p, clase, tipo, gui))
                .properties(p -> p.mapColor(color)
                        .strength(3.0f, 6.0f)
                        .sound(SoundType.METAL)
                        .lightLevel(MaquinaGranjaBlock::luz)
                        .requiresCorrectToolForDrops())
                .item()
                .build()
                .register();
    }

    public static final BlockEntry<MaquinaGranjaBlock<CosechadoraBlockEntity>> COSECHADORA = maquina("cosechadora",
            CosechadoraBlockEntity.class, () -> VoltajeBlockEntityTypes.COSECHADORA.get(), TipoGui.COSECHADORA, MapColor.COLOR_GREEN);
    public static final BlockEntry<MaquinaGranjaBlock<AceleradorBlockEntity>> ACELERADOR = maquina("acelerador_cultivos",
            AceleradorBlockEntity.class, () -> VoltajeBlockEntityTypes.ACELERADOR.get(), null, MapColor.COLOR_GREEN);
    public static final BlockEntry<MaquinaGranjaBlock<CriadoraBlockEntity>> CRIADORA = maquina("criadora",
            CriadoraBlockEntity.class, () -> VoltajeBlockEntityTypes.CRIADORA.get(), TipoGui.CRIADORA, MapColor.COLOR_YELLOW);
    public static final BlockEntry<MaquinaGranjaBlock<EsquiladoraBlockEntity>> ESQUILADORA = maquina("esquiladora",
            EsquiladoraBlockEntity.class, () -> VoltajeBlockEntityTypes.ESQUILADORA.get(), TipoGui.ESQUILADORA, MapColor.WOOL);
    public static final BlockEntry<MaquinaGranjaBlock<TaladoraBlockEntity>> TALADORA = maquina("taladora",
            TaladoraBlockEntity.class, () -> VoltajeBlockEntityTypes.TALADORA.get(), TipoGui.TALADORA, MapColor.WOOD);
    public static final BlockEntry<MaquinaGranjaBlock<ExcavadoraBlockEntity>> EXCAVADORA = maquina("excavadora",
            ExcavadoraBlockEntity.class, () -> VoltajeBlockEntityTypes.EXCAVADORA.get(), TipoGui.EXCAVADORA, MapColor.COLOR_ORANGE);

    private static BlockEntry<TuboBlock> tubo(String nombre, NivelTubo nivel, MapColor color) {
        return Voltaje.REGISTRATE
                .block(nombre, p -> new TuboBlock(p, nivel))
                .properties(p -> p.mapColor(color)
                        .strength(0.5f)
                        .sound(SoundType.COPPER)
                        .noOcclusion())
                .item()
                .build()
                .register();
    }

    public static final BlockEntry<TuboBlock> TUBO_COBRE = tubo("tubo_objetos", NivelTubo.COBRE, MapColor.COLOR_ORANGE);
    public static final BlockEntry<TuboBlock> TUBO_ORO = tubo("tubo_objetos_oro", NivelTubo.ORO, MapColor.GOLD);
    public static final BlockEntry<TuboBlock> TUBO_SUPER = tubo("tubo_objetos_super", NivelTubo.SUPER, MapColor.COLOR_CYAN);
    public static final BlockEntry<TuboFiltroBlock> TUBO_FILTRO = Voltaje.REGISTRATE
            .block("tubo_filtro", TuboFiltroBlock::new)
            .properties(p -> p.mapColor(MapColor.COLOR_PURPLE)
                    .strength(0.5f)
                    .sound(SoundType.COPPER)
                    .noOcclusion())
            .item()
            .build()
            .register();

    public static final BlockEntry<AntenaObjetosBlock> ANTENA_OBJETOS = Voltaje.REGISTRATE
            .block("antena_objetos", AntenaObjetosBlock::new)
            .properties(p -> p.mapColor(MapColor.COLOR_GRAY)
                    .strength(3.0f, 6.0f)
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .requiresCorrectToolForDrops())
            .item()
            .build()
            .register();

    public static final BlockEntry<MolinoBlock> MOLINO = Voltaje.REGISTRATE
            .block("molino_viento", MolinoBlock::new)
            .properties(p -> p.mapColor(MapColor.WOOL)
                    .strength(2.5f, 6.0f)
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .requiresCorrectToolForDrops())
            .item()
            .build()
            .register();

    // ---------------------------------------------------------------- v0.10

    public static final BlockEntry<com.voltaje.chunks.CargadorChunksBlock> CARGADOR_CHUNKS = Voltaje.REGISTRATE
            .block("cargador_chunks", com.voltaje.chunks.CargadorChunksBlock::new)
            .properties(p -> p.mapColor(MapColor.COLOR_PURPLE)
                    .strength(3.0f, 6.0f)
                    .sound(SoundType.METAL)
                    .lightLevel(com.voltaje.chunks.CargadorChunksBlock::luz)
                    .requiresCorrectToolForDrops())
            .item()
            .build()
            .register();

    public static final BlockEntry<MaquinaGranjaBlock<com.voltaje.enriquecedora.EnriquecedoraBlockEntity>> ENRIQUECEDORA = maquina("enriquecedora",
            com.voltaje.enriquecedora.EnriquecedoraBlockEntity.class, () -> VoltajeBlockEntityTypes.ENRIQUECEDORA.get(), TipoGui.ENRIQUECEDORA, MapColor.COLOR_LIGHT_BLUE);
    public static final BlockEntry<MaquinaGranjaBlock<com.voltaje.inalambrico.CargadorInalambricoBlockEntity>> CARGADOR_INALAMBRICO = maquina("cargador_inalambrico",
            com.voltaje.inalambrico.CargadorInalambricoBlockEntity.class, () -> VoltajeBlockEntityTypes.CARGADOR_INALAMBRICO.get(), null, MapColor.COLOR_CYAN);
    public static final BlockEntry<MaquinaGranjaBlock<com.voltaje.autocrafteo.AutocrafteoBlockEntity>> AUTOCRAFTEO = maquina("autocrafteo",
            com.voltaje.autocrafteo.AutocrafteoBlockEntity.class, () -> VoltajeBlockEntityTypes.AUTOCRAFTEO.get(), TipoGui.AUTOCRAFTEO, MapColor.WOOD);
    public static final BlockEntry<MaquinaGranjaBlock<com.voltaje.granja.MataderoBlockEntity>> MATADERO = maquina("matadero",
            com.voltaje.granja.MataderoBlockEntity.class, () -> VoltajeBlockEntityTypes.MATADERO.get(), TipoGui.MATADERO, MapColor.COLOR_RED);
    public static final BlockEntry<MaquinaGranjaBlock<com.voltaje.hidrogeno.ElectrolizadorBlockEntity>> ELECTROLIZADOR = maquina("electrolizador",
            com.voltaje.hidrogeno.ElectrolizadorBlockEntity.class, () -> VoltajeBlockEntityTypes.ELECTROLIZADOR.get(), null, MapColor.COLOR_BLUE);
    public static final BlockEntry<MaquinaGranjaBlock<com.voltaje.hidrogeno.GeneradorHidrogenoBlockEntity>> GENERADOR_HIDROGENO = maquina("generador_hidrogeno",
            com.voltaje.hidrogeno.GeneradorHidrogenoBlockEntity.class, () -> VoltajeBlockEntityTypes.GENERADOR_HIDROGENO.get(), null, MapColor.COLOR_LIGHT_BLUE);

    public static final BlockEntry<com.voltaje.almacen.AlmacenBlock> ALMACEN = Voltaje.REGISTRATE
            .block("almacen", p -> new com.voltaje.almacen.AlmacenBlock(p, () -> VoltajeBlockEntityTypes.ALMACEN.get()))
            .properties(p -> p.mapColor(MapColor.COLOR_GRAY)
                    .strength(3.0f, 6.0f)
                    .sound(SoundType.METAL)
                    .lightLevel(MaquinaGranjaBlock::luz)
                    .requiresCorrectToolForDrops())
            .item()
            .build()
            .register();

    public static final BlockEntry<com.voltaje.teletransporte.TeletransportadorBlock> TELETRANSPORTADOR = Voltaje.REGISTRATE
            .block("teletransportador", p -> new com.voltaje.teletransporte.TeletransportadorBlock(p, () -> VoltajeBlockEntityTypes.TELETRANSPORTADOR.get()))
            .properties(p -> p.mapColor(MapColor.COLOR_PURPLE)
                    .strength(3.0f, 6.0f)
                    .sound(SoundType.METAL)
                    .lightLevel(MaquinaGranjaBlock::luz)
                    .requiresCorrectToolForDrops())
            .item()
            .build()
            .register();

    public static final BlockEntry<Block> MINERAL_LITIO = Voltaje.REGISTRATE
            .block("mineral_litio", Block::new)
            .initialProperties(() -> net.minecraft.world.level.block.Blocks.IRON_ORE)
            .properties(p -> p.requiresCorrectToolForDrops())
            .item()
            .build()
            .register();

    public static final BlockEntry<Block> MINERAL_LITIO_PROFUNDO = Voltaje.REGISTRATE
            .block("mineral_litio_profundo", Block::new)
            .initialProperties(() -> net.minecraft.world.level.block.Blocks.DEEPSLATE_IRON_ORE)
            .properties(p -> p.requiresCorrectToolForDrops())
            .item()
            .build()
            .register();

    public static final BlockEntry<com.voltaje.bateria.BateriaLitioBlock> BATERIA_LITIO = Voltaje.REGISTRATE
            .block("bateria_litio", com.voltaje.bateria.BateriaLitioBlock::new)
            .properties(p -> p.mapColor(MapColor.COLOR_LIGHT_GREEN)
                    .strength(3.0f, 6.0f)
                    .sound(SoundType.METAL)
                    .requiresCorrectToolForDrops())
            .item()
            .build()
            .register();

    // ------------------------------------------------------------------ v0.11
    public static final BlockEntry<com.voltaje.ascensor.RailAscensorBlock> RAIL_ASCENSOR = Voltaje.REGISTRATE
            .block("rail_ascensor", com.voltaje.ascensor.RailAscensorBlock::new)
            .properties(p -> p.mapColor(MapColor.METAL)
                    .strength(2.0f, 6.0f)
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .requiresCorrectToolForDrops())
            .item()
            .build()
            .register();

    public static final BlockEntry<com.voltaje.ascensor.MotorAscensorBlock> MOTOR_ASCENSOR = Voltaje.REGISTRATE
            .block("motor_ascensor", com.voltaje.ascensor.MotorAscensorBlock::new)
            .properties(p -> p.mapColor(MapColor.COLOR_YELLOW)
                    .strength(3.0f, 6.0f)
                    .sound(SoundType.METAL)
                    .requiresCorrectToolForDrops())
            .item()
            .build()
            .register();

    public static final BlockEntry<com.voltaje.ascensor.SensorPisoBlock> SENSOR_PISO = Voltaje.REGISTRATE
            .block("sensor_piso", com.voltaje.ascensor.SensorPisoBlock::new)
            .properties(p -> p.mapColor(MapColor.COLOR_GRAY)
                    .strength(2.0f, 6.0f)
                    .sound(SoundType.METAL)
                    .lightLevel(com.voltaje.ascensor.SensorPisoBlock::luz)
                    .requiresCorrectToolForDrops())
            .item()
            .build()
            .register();

    public static final BlockEntry<com.voltaje.ascensor.BotoneraBlock> BOTONERA = Voltaje.REGISTRATE
            .block("botonera", com.voltaje.ascensor.BotoneraBlock::new)
            .properties(p -> p.mapColor(MapColor.COLOR_GRAY)
                    .strength(0.5f)
                    .sound(SoundType.METAL)
                    .noCollission()
                    .noOcclusion())
            .onRegister(com.simibubi.create.api.behaviour.interaction.MovingInteractionBehaviour
                    .interactionBehaviour(new com.voltaje.ascensor.BotoneraMovimiento()))
            .item()
            .build()
            .register();

    public static final BlockEntry<com.voltaje.reactor.ReactorControladorBlock> REACTOR_CONTROLADOR = Voltaje.REGISTRATE
            .block("reactor_controlador", com.voltaje.reactor.ReactorControladorBlock::new)
            .properties(p -> p.mapColor(MapColor.COLOR_CYAN)
                    .strength(5.0f, 12.0f)
                    .sound(SoundType.NETHERITE_BLOCK)
                    .lightLevel(com.voltaje.reactor.ReactorControladorBlock::luz)
                    .requiresCorrectToolForDrops())
            .item()
            .build()
            .register();

    public static final BlockEntry<com.voltaje.reactor.ReactorCarcasaBlock> REACTOR_CARCASA = Voltaje.REGISTRATE
            .block("reactor_carcasa", com.voltaje.reactor.ReactorCarcasaBlock::new)
            .properties(p -> p.mapColor(MapColor.COLOR_GRAY)
                    .strength(5.0f, 12.0f)
                    .sound(SoundType.NETHERITE_BLOCK)
                    .requiresCorrectToolForDrops())
            .item()
            .build()
            .register();

    public static final BlockEntry<com.voltaje.reactor.ReactorCristalBlock> REACTOR_CRISTAL = Voltaje.REGISTRATE
            .block("reactor_cristal", com.voltaje.reactor.ReactorCristalBlock::new)
            .properties(p -> p.mapColor(MapColor.NONE)
                    .strength(3.0f, 12.0f)
                    .sound(SoundType.GLASS)
                    .noOcclusion()
                    .isValidSpawn((st, l, ps, t) -> false)
                    .isRedstoneConductor((st, l, ps) -> false)
                    .isSuffocating((st, l, ps) -> false)
                    .isViewBlocking((st, l, ps) -> false)
                    .requiresCorrectToolForDrops())
            .item()
            .build()
            .register();

    public static final BlockEntry<MaquinaGranjaBlock<com.voltaje.invernadero.InvernaderoBlockEntity>> INVERNADERO = maquina("invernadero",
            com.voltaje.invernadero.InvernaderoBlockEntity.class, () -> VoltajeBlockEntityTypes.INVERNADERO.get(), TipoGui.INVERNADERO, MapColor.COLOR_GREEN);
    public static final BlockEntry<MaquinaGranjaBlock<com.voltaje.reciclador.RecicladorBlockEntity>> RECICLADOR = maquina("reciclador",
            com.voltaje.reciclador.RecicladorBlockEntity.class, () -> VoltajeBlockEntityTypes.RECICLADOR.get(), TipoGui.RECICLADOR, MapColor.COLOR_BROWN);
    public static final BlockEntry<MaquinaGranjaBlock<com.voltaje.escudo.EscudoBlockEntity>> ESCUDO = maquina("escudo",
            com.voltaje.escudo.EscudoBlockEntity.class, () -> VoltajeBlockEntityTypes.ESCUDO.get(), null, MapColor.COLOR_LIGHT_BLUE);

    public static final BlockEntry<com.voltaje.terminal.TerminalBlock> TERMINAL = Voltaje.REGISTRATE
            .block("terminal", com.voltaje.terminal.TerminalBlock::new)
            .properties(p -> p.mapColor(MapColor.COLOR_GRAY)
                    .strength(3.0f, 6.0f)
                    .sound(SoundType.METAL)
                    .lightLevel(st -> 6)
                    .requiresCorrectToolForDrops())
            .item()
            .build()
            .register();

    // ------------------------------------------------------------------ v0.12
    public static final BlockEntry<MaquinaGranjaBlock<com.voltaje.acero.HornoArcoBlockEntity>> HORNO_ARCO = maquina("horno_arco",
            com.voltaje.acero.HornoArcoBlockEntity.class, () -> VoltajeBlockEntityTypes.HORNO_ARCO.get(), TipoGui.HORNO_ARCO, MapColor.COLOR_ORANGE);
    public static final BlockEntry<MaquinaGranjaBlock<com.voltaje.congelador.CongeladorBlockEntity>> CONGELADOR = maquina("congelador",
            com.voltaje.congelador.CongeladorBlockEntity.class, () -> VoltajeBlockEntityTypes.CONGELADOR.get(), TipoGui.CONGELADOR, MapColor.ICE);
    public static final BlockEntry<MaquinaGranjaBlock<com.voltaje.replicador.ReplicadorBlockEntity>> REPLICADOR = maquina("replicador",
            com.voltaje.replicador.ReplicadorBlockEntity.class, () -> VoltajeBlockEntityTypes.REPLICADOR.get(), TipoGui.REPLICADOR, MapColor.COLOR_PURPLE);

    public static final BlockEntry<Block> BLOQUE_ACERO = Voltaje.REGISTRATE
            .block("bloque_acero", Block::new)
            .properties(p -> p.mapColor(MapColor.COLOR_GRAY)
                    .strength(5.0f, 6.0f)
                    .sound(SoundType.NETHERITE_BLOCK)
                    .requiresCorrectToolForDrops())
            .item()
            .build()
            .register();

    private static BlockEntry<com.voltaje.interruptor.InterruptorBlock> interruptor(String nombre, boolean disyuntor) {
        return Voltaje.REGISTRATE
                .block(nombre, p -> new com.voltaje.interruptor.InterruptorBlock(p, disyuntor))
                .properties(p -> p.mapColor(MapColor.COLOR_GRAY)
                        .strength(2.0f, 6.0f)
                        .sound(SoundType.METAL)
                        .requiresCorrectToolForDrops())
                .item()
                .build()
                .register();
    }

    public static final BlockEntry<com.voltaje.interruptor.InterruptorBlock> RELE = interruptor("rele", false);
    public static final BlockEntry<com.voltaje.interruptor.InterruptorBlock> DISYUNTOR = interruptor("disyuntor", true);

    public static final BlockEntry<com.voltaje.torreta.TorretaBlock> TORRETA = Voltaje.REGISTRATE
            .block("torreta_laser", com.voltaje.torreta.TorretaBlock::new)
            .properties(p -> p.mapColor(MapColor.COLOR_GRAY)
                    .strength(4.0f, 8.0f)
                    .sound(SoundType.NETHERITE_BLOCK)
                    .noOcclusion()
                    .requiresCorrectToolForDrops())
            .item()
            .build()
            .register();

    public static final BlockEntry<com.voltaje.dron.PlataformaDronesBlock> PLATAFORMA_DRONES = Voltaje.REGISTRATE
            .block("plataforma_drones", com.voltaje.dron.PlataformaDronesBlock::new)
            .properties(p -> p.mapColor(MapColor.COLOR_GRAY)
                    .strength(3.0f, 6.0f)
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .lightLevel(st -> 5)
                    .requiresCorrectToolForDrops())
            .item()
            .build()
            .register();

    /** Nombre en español de cada color, para los tubos de neón. */
    public static String colorEs(net.minecraft.world.item.DyeColor c) {
        return switch (c) {
            case WHITE -> "blanco";
            case ORANGE -> "naranja";
            case MAGENTA -> "magenta";
            case LIGHT_BLUE -> "azul_claro";
            case YELLOW -> "amarillo";
            case LIME -> "lima";
            case PINK -> "rosa";
            case GRAY -> "gris";
            case LIGHT_GRAY -> "gris_claro";
            case CYAN -> "cian";
            case PURPLE -> "morado";
            case BLUE -> "azul";
            case BROWN -> "marron";
            case GREEN -> "verde";
            case RED -> "rojo";
            case BLACK -> "negro";
        };
    }

    public static final java.util.Map<net.minecraft.world.item.DyeColor, BlockEntry<com.voltaje.neon.NeonBlock>> NEON =
            new java.util.EnumMap<>(net.minecraft.world.item.DyeColor.class);

    static {
        for (net.minecraft.world.item.DyeColor c : net.minecraft.world.item.DyeColor.values())
            NEON.put(c, Voltaje.REGISTRATE
                    .block("neon_" + colorEs(c), p -> new com.voltaje.neon.NeonBlock(p, c))
                    .properties(p -> p.mapColor(c.getMapColor())
                            .strength(0.6f)
                            .sound(SoundType.GLASS)
                            .noOcclusion()
                            .lightLevel(com.voltaje.neon.NeonBlock::luz))
                    .item()
                    .build()
                    .register());
    }


    // ------------------------------------------------------------------ v0.13
    public static final BlockEntry<com.voltaje.torre.TorreBlock> TORRE = Voltaje.REGISTRATE
            .block("torre_alta_tension", com.voltaje.torre.TorreBlock::new)
            .properties(p -> p.mapColor(MapColor.COLOR_GRAY)
                    .strength(4.0f, 8.0f)
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .requiresCorrectToolForDrops())
            .item()
            .build()
            .register();

    public static final BlockEntry<com.voltaje.torre.CelosiaBlock> CELOSIA = Voltaje.REGISTRATE
            .block("celosia_acero", com.voltaje.torre.CelosiaBlock::new)
            .properties(p -> p.mapColor(MapColor.COLOR_GRAY)
                    .strength(3.0f, 6.0f)
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .requiresCorrectToolForDrops())
            .item()
            .build()
            .register();

    private static <T extends net.minecraft.world.level.block.entity.BlockEntity> BlockEntry<com.voltaje.generador.BloqueConBE<T>> conBE(
            String nombre, Class<T> clase, java.util.function.Supplier<net.minecraft.world.level.block.entity.BlockEntityType<? extends T>> tipo,
            net.minecraft.world.phys.shapes.VoxelShape forma, int luz, MapColor color) {
        return Voltaje.REGISTRATE
                .block(nombre, p -> new com.voltaje.generador.BloqueConBE<T>(p, clase, tipo, forma))
                .properties(p -> p.mapColor(color)
                        .strength(3.0f, 6.0f)
                        .sound(SoundType.METAL)
                        .noOcclusion()
                        .lightLevel(st -> st.getValue(com.voltaje.generador.BloqueConBE.ACTIVA) ? luz : 0)
                        .requiresCorrectToolForDrops())
                .item()
                .build()
                .register();
    }

    public static final BlockEntry<com.voltaje.generador.BloqueConBE<com.voltaje.turbina.TurbinaBlockEntity>> TURBINA = conBE(
            "turbina_hidraulica", com.voltaje.turbina.TurbinaBlockEntity.class, () -> VoltajeBlockEntityTypes.TURBINA.get(),
            null, 6, MapColor.COLOR_BLUE);
    public static final BlockEntry<com.voltaje.generador.BloqueConBE<com.voltaje.solar.PanelAvanzadoBlockEntity>> PANEL_AVANZADO = conBE(
            "panel_solar_avanzado", com.voltaje.solar.PanelAvanzadoBlockEntity.class, () -> VoltajeBlockEntityTypes.PANEL_AVANZADO.get(),
            Block.box(0, 0, 0, 16, 6, 16), 0, MapColor.COLOR_BLUE);
    public static final BlockEntry<com.voltaje.generador.BloqueConBE<com.voltaje.clima.ClimaBlockEntity>> CLIMA = conBE(
            "controlador_clima", com.voltaje.clima.ClimaBlockEntity.class, () -> VoltajeBlockEntityTypes.CLIMA.get(),
            null, 10, MapColor.COLOR_CYAN);
    public static final BlockEntry<com.voltaje.generador.BloqueConBE<com.voltaje.alarma.SirenaBlockEntity>> SIRENA = conBE(
            "sirena", com.voltaje.alarma.SirenaBlockEntity.class, () -> VoltajeBlockEntityTypes.SIRENA.get(),
            Block.box(3, 0, 3, 13, 12, 13), 13, MapColor.COLOR_RED);

    public static final BlockEntry<com.voltaje.solar.PanelGiganteBlock> PANEL_GIGANTE = Voltaje.REGISTRATE
            .block("panel_solar_gigante", com.voltaje.solar.PanelGiganteBlock::new)
            .properties(p -> p.mapColor(MapColor.COLOR_BLUE)
                    .strength(3.0f, 6.0f)
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .requiresCorrectToolForDrops())
            .item()
            .build()
            .register();

    public static final BlockEntry<com.voltaje.solar.PanelGigantePartBlock> PANEL_GIGANTE_PARTE = Voltaje.REGISTRATE
            .block("panel_solar_gigante_parte", com.voltaje.solar.PanelGigantePartBlock::new)
            .properties(p -> p.mapColor(MapColor.COLOR_BLUE)
                    .strength(3.0f, 6.0f)
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .noLootTable())
            .register();

    public static final BlockEntry<MaquinaGranjaBlock<com.voltaje.encantadora.EncantadoraBlockEntity>> ENCANTADORA = maquina("encantadora",
            com.voltaje.encantadora.EncantadoraBlockEntity.class, () -> VoltajeBlockEntityTypes.ENCANTADORA.get(), TipoGui.ENCANTADORA, MapColor.COLOR_PURPLE);
    public static final BlockEntry<MaquinaGranjaBlock<com.voltaje.clonadora.ClonadoraBlockEntity>> CLONADORA = maquina("clonadora",
            com.voltaje.clonadora.ClonadoraBlockEntity.class, () -> VoltajeBlockEntityTypes.CLONADORA.get(), TipoGui.CLONADORA, MapColor.COLOR_GREEN);
    public static final BlockEntry<MaquinaGranjaBlock<com.voltaje.bio.FermentadorBlockEntity>> FERMENTADOR = maquina("fermentador",
            com.voltaje.bio.FermentadorBlockEntity.class, () -> VoltajeBlockEntityTypes.FERMENTADOR.get(), TipoGui.FERMENTADOR, MapColor.COLOR_YELLOW);
    public static final BlockEntry<MaquinaGranjaBlock<com.voltaje.bio.GeneradorBioBlockEntity>> GENERADOR_BIO = maquina("generador_biocombustible",
            com.voltaje.bio.GeneradorBioBlockEntity.class, () -> VoltajeBlockEntityTypes.GENERADOR_BIO.get(), null, MapColor.COLOR_YELLOW);

    public static final BlockEntry<com.voltaje.alarma.SensorBlock> SENSOR = Voltaje.REGISTRATE
            .block("sensor_movimiento", com.voltaje.alarma.SensorBlock::new)
            .properties(p -> p.mapColor(MapColor.COLOR_GRAY)
                    .strength(3.0f, 6.0f)
                    .sound(SoundType.METAL)
                    .requiresCorrectToolForDrops())
            .item()
            .build()
            .register();

    public static final BlockEntry<com.voltaje.alarma.PuertaElectricaBlock> PUERTA = Voltaje.REGISTRATE
            .block("puerta_electrica", com.voltaje.alarma.PuertaElectricaBlock::new)
            .properties(p -> p.mapColor(MapColor.COLOR_GRAY)
                    .strength(5.0f, 6.0f)
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .requiresCorrectToolForDrops())
            .item(net.minecraft.world.item.DoubleHighBlockItem::new)
            .build()
            .register();

    // ------------------------------------------------------------------ v0.14: multibloques
    private static <T extends net.minecraft.world.level.block.Block> BlockEntry<T> simple(String nombre,
            com.tterrag.registrate.util.nullness.NonNullFunction<net.minecraft.world.level.block.state.BlockBehaviour.Properties, T> f,
            MapColor color, float dureza, java.util.function.ToIntFunction<net.minecraft.world.level.block.state.BlockState> luz,
            boolean hueco) {
        return Voltaje.REGISTRATE
                .block(nombre, f)
                .properties(p -> {
                    p = p.mapColor(color).strength(dureza, dureza * 2).sound(SoundType.METAL).lightLevel(luz).requiresCorrectToolForDrops();
                    return hueco ? p.noOcclusion() : p;
                })
                .item()
                .build()
                .register();
    }

    private static BlockEntry<com.voltaje.multibloque.CristalBlock> cristal(String nombre) {
        return Voltaje.REGISTRATE
                .block(nombre, com.voltaje.multibloque.CristalBlock::new)
                .properties(p -> p.mapColor(MapColor.NONE)
                        .strength(3.0f, 12.0f)
                        .sound(SoundType.GLASS)
                        .noOcclusion()
                        .isValidSpawn((st, l, ps, t) -> false)
                        .isRedstoneConductor((st, l, ps) -> false)
                        .isSuffocating((st, l, ps) -> false)
                        .isViewBlocking((st, l, ps) -> false)
                        .requiresCorrectToolForDrops())
                .item()
                .build()
                .register();
    }

    private static int activa(net.minecraft.world.level.block.state.BlockState st, int luz) {
        return st.hasProperty(com.voltaje.generador.BloqueConBE.ACTIVA) && st.getValue(com.voltaje.generador.BloqueConBE.ACTIVA) ? luz : 0;
    }

    // batería gigante
    public static final BlockEntry<com.voltaje.bateriagigante.BateriaGiganteBlock> BATERIA_GIGANTE = simple("bateria_gigante",
            com.voltaje.bateriagigante.BateriaGiganteBlock::new, MapColor.COLOR_CYAN, 5f,
            st -> st.getValue(com.voltaje.bateriagigante.BateriaGiganteBlock.FORMADO) ? 8 : 0, false);
    public static final BlockEntry<com.voltaje.multibloque.CarcasaBlock> BATERIA_GIGANTE_CARCASA = simple("bateria_gigante_carcasa",
            com.voltaje.multibloque.CarcasaBlock::new, MapColor.COLOR_GRAY, 5f, st -> 0, false);
    public static final BlockEntry<com.voltaje.multibloque.CristalBlock> BATERIA_GIGANTE_CRISTAL = cristal("bateria_gigante_cristal");
    public static final BlockEntry<com.voltaje.bateriagigante.PuertoBateriaBlock> BATERIA_GIGANTE_PUERTO = simple("bateria_gigante_puerto",
            com.voltaje.bateriagigante.PuertoBateriaBlock::new, MapColor.COLOR_GRAY, 5f, st -> 4, false);
    public static final BlockEntry<net.minecraft.world.level.block.Block> CELDA_BATERIA = simple("celda_bateria",
            net.minecraft.world.level.block.Block::new, MapColor.COLOR_LIGHT_BLUE, 3f, st -> 6, false);
    public static final BlockEntry<net.minecraft.world.level.block.Block> CELDA_ANTIMATERIA = simple("celda_antimateria",
            net.minecraft.world.level.block.Block::new, MapColor.COLOR_PURPLE, 4f, st -> 11, false);

    // torre solar
    public static final BlockEntry<com.voltaje.generador.BloqueConBE<com.voltaje.helio.ReceptorSolarBlockEntity>> RECEPTOR_SOLAR = conBE(
            "receptor_solar", com.voltaje.helio.ReceptorSolarBlockEntity.class, () -> VoltajeBlockEntityTypes.RECEPTOR_SOLAR.get(),
            null, 14, MapColor.COLOR_ORANGE);
    public static final BlockEntry<com.voltaje.generador.BloqueConBE<com.voltaje.helio.HeliostatoBlockEntity>> HELIOSTATO = conBE(
            "heliostato", com.voltaje.helio.HeliostatoBlockEntity.class, () -> VoltajeBlockEntityTypes.HELIOSTATO.get(),
            Block.box(4, 0, 4, 12, 9, 12), 0, MapColor.COLOR_LIGHT_GRAY);

    // aerogenerador gigante
    public static final BlockEntry<com.voltaje.aero.MastilAeroBlock> MASTIL_AERO = simple("mastil_aerogenerador",
            com.voltaje.aero.MastilAeroBlock::new, MapColor.SNOW, 3f, st -> 0, true);
    public static final BlockEntry<com.voltaje.aero.GondolaBlock> GONDOLA = simple("gondola_aerogenerador",
            com.voltaje.aero.GondolaBlock::new, MapColor.SNOW, 4f, st -> 0, true);

    // presa
    public static final BlockEntry<com.voltaje.presa.PresaBlock> PRESA = simple("controlador_presa",
            com.voltaje.presa.PresaBlock::new, MapColor.STONE, 5f, st -> activa(st, 8), false);
    public static final BlockEntry<com.voltaje.multibloque.CarcasaBlock> MURO_PRESA = simple("muro_presa",
            com.voltaje.multibloque.CarcasaBlock::new, MapColor.STONE, 4f, st -> 0, false);
    public static final BlockEntry<com.voltaje.multibloque.CarcasaBlock> COMPUERTA_PRESA = simple("compuerta_presa",
            com.voltaje.multibloque.CarcasaBlock::new, MapColor.STONE, 4f, st -> 0, false);

    // fundición
    public static final BlockEntry<com.voltaje.fundicion.FundicionBlock> FUNDICION = simple("fundicion",
            com.voltaje.fundicion.FundicionBlock::new, MapColor.COLOR_ORANGE, 5f, st -> activa(st, 13), false);
    public static final BlockEntry<com.voltaje.multibloque.CarcasaConBEBlock> CARCASA_FUNDICION = simple("carcasa_fundicion",
            p -> new com.voltaje.multibloque.CarcasaConBEBlock(p, () -> VoltajeBlockEntityTypes.PIEZA.get()), MapColor.COLOR_BROWN, 5f, st -> 0, false);
    public static final BlockEntry<com.voltaje.fundicion.MesaColadaBlock> MESA_COLADA = simple("mesa_colada",
            com.voltaje.fundicion.MesaColadaBlock::new, MapColor.COLOR_GRAY, 3f, st -> 0, true);

    // acelerador de partículas
    public static final BlockEntry<com.voltaje.particulas.ImanBlock> IMAN_ACELERADOR = simple("iman_acelerador",
            com.voltaje.particulas.ImanBlock::new, MapColor.COLOR_BLUE, 4f, st -> activa(st, 10), false);
    public static final BlockEntry<com.voltaje.particulas.InyectorBlock> INYECTOR = simple("inyector_acelerador",
            com.voltaje.particulas.InyectorBlock::new, MapColor.COLOR_PURPLE, 5f, st -> activa(st, 12), false);

    // bobina Tesla gigante
    public static final BlockEntry<com.voltaje.generador.BloqueConBE<com.voltaje.teslagigante.TeslaGiganteBlockEntity>> TESLA_GIGANTE = conBE(
            "bobina_tesla_gigante", com.voltaje.teslagigante.TeslaGiganteBlockEntity.class, () -> VoltajeBlockEntityTypes.TESLA_GIGANTE.get(),
            null, 8, MapColor.COLOR_CYAN);
    public static final BlockEntry<com.voltaje.teslagigante.ToroideBlock> ESPIRA_TESLA = simple("espira_tesla",
            p -> new com.voltaje.teslagigante.ToroideBlock(p, Block.box(2, 0, 2, 14, 16, 14)), MapColor.COLOR_ORANGE, 3f,
            st -> activa(st, 6), true);
    public static final BlockEntry<com.voltaje.teslagigante.ToroideBlock> TOROIDE_TESLA = simple("toroide_tesla",
            p -> new com.voltaje.teslagigante.ToroideBlock(p, Block.box(0, 2, 0, 16, 14, 16)), MapColor.METAL, 3f,
            st -> activa(st, 13), true);

    // cúpula de fuerza
    public static final BlockEntry<com.voltaje.generador.BloqueConBE<com.voltaje.cupula.CupulaBlockEntity>> CUPULA = conBE(
            "generador_cupula", com.voltaje.cupula.CupulaBlockEntity.class, () -> VoltajeBlockEntityTypes.CUPULA.get(),
            null, 13, MapColor.COLOR_LIGHT_BLUE);
    public static final BlockEntry<net.minecraft.world.level.block.Block> AMPLIFICADOR_CUPULA = simple("amplificador_cupula",
            net.minecraft.world.level.block.Block::new, MapColor.COLOR_LIGHT_BLUE, 4f, st -> 5, false);

    // petróleo
    public static final BlockEntry<com.voltaje.petroleo.BombaPetroleoBlock> BOMBA_PETROLEO = simple("bomba_petroleo",
            com.voltaje.petroleo.BombaPetroleoBlock::new, MapColor.COLOR_BLACK, 4f, st -> 0, true);
    public static final BlockEntry<com.voltaje.petroleo.DestilacionBlock> DESTILACION = simple("torre_destilacion",
            com.voltaje.petroleo.DestilacionBlock::new, MapColor.COLOR_GRAY, 5f, st -> activa(st, 9), false);
    public static final BlockEntry<com.voltaje.petroleo.SeccionBlock> SECCION_DESTILACION = simple("seccion_destilacion",
            com.voltaje.petroleo.SeccionBlock::new, MapColor.COLOR_GRAY, 4f, st -> 0, true);
    public static final BlockEntry<MaquinaGranjaBlock<com.voltaje.petroleo.GeneradorGasolinaBlockEntity>> GENERADOR_GASOLINA = maquina(
            "generador_gasolina", com.voltaje.petroleo.GeneradorGasolinaBlockEntity.class,
            () -> VoltajeBlockEntityTypes.GENERADOR_GASOLINA.get(), null, MapColor.COLOR_RED);

    // proyector
    public static final BlockEntry<com.voltaje.proyector.ProyectorBlock> PROYECTOR = simple("proyector_planos",
            com.voltaje.proyector.ProyectorBlock::new, MapColor.COLOR_CYAN, 2f, st -> 6, true);

    // ------------------------------------------------------------------ v0.15: fisión, cohetes y más
    public static final BlockEntry<Block> MINERAL_URANIO = Voltaje.REGISTRATE
            .block("mineral_uranio", Block::new)
            .initialProperties(() -> net.minecraft.world.level.block.Blocks.IRON_ORE)
            .properties(p -> p.requiresCorrectToolForDrops().lightLevel(st -> 3))
            .item()
            .build()
            .register();

    public static final BlockEntry<Block> MINERAL_URANIO_PROFUNDO = Voltaje.REGISTRATE
            .block("mineral_uranio_profundo", Block::new)
            .initialProperties(() -> net.minecraft.world.level.block.Blocks.DEEPSLATE_IRON_ORE)
            .properties(p -> p.requiresCorrectToolForDrops().lightLevel(st -> 3))
            .item()
            .build()
            .register();

    public static final BlockEntry<com.voltaje.radiacion.ResiduosBlock> BLOQUE_RESIDUOS = simple("bloque_residuos",
            com.voltaje.radiacion.ResiduosBlock::new, MapColor.COLOR_LIGHT_GREEN, 3f, st -> 7, false);

    // reactor de fisión
    public static final BlockEntry<com.voltaje.fision.ReactorFisionBlock> REACTOR_FISION = simple("reactor_fision",
            com.voltaje.fision.ReactorFisionBlock::new, MapColor.COLOR_YELLOW, 5f, st -> activa(st, 12), false);
    public static final BlockEntry<com.voltaje.multibloque.CarcasaConBEBlock> CARCASA_FISION = simple("carcasa_fision",
            p -> new com.voltaje.multibloque.CarcasaConBEBlock(p, () -> VoltajeBlockEntityTypes.PIEZA.get()), MapColor.COLOR_GRAY, 6f, st -> 0, false);
    public static final BlockEntry<com.voltaje.multibloque.CristalBlock> CRISTAL_FISION = cristal("cristal_fision");
    public static final BlockEntry<com.voltaje.fision.BarraCombustibleBlock> BARRA_COMBUSTIBLE = simple("barra_combustible",
            com.voltaje.fision.BarraCombustibleBlock::new, MapColor.COLOR_LIGHT_GREEN, 4f, com.voltaje.fision.BarraCombustibleBlock::luz, true);
    public static final BlockEntry<net.minecraft.world.level.block.Block> BARRA_CONTROL = simple("barra_control",
            net.minecraft.world.level.block.Block::new, MapColor.COLOR_BLACK, 4f, st -> 0, true);

    // cohete y satélite
    public static final BlockEntry<com.voltaje.cohete.PlataformaBlock> PLATAFORMA = simple("plataforma_lanzamiento",
            com.voltaje.cohete.PlataformaBlock::new, MapColor.COLOR_GRAY, 5f, st -> 0, true);
    public static final BlockEntry<com.voltaje.multibloque.CarcasaConBEBlock> SUELO_PLATAFORMA = simple("suelo_plataforma",
            p -> new com.voltaje.multibloque.CarcasaConBEBlock(p, () -> VoltajeBlockEntityTypes.PIEZA.get()), MapColor.COLOR_GRAY, 4f, st -> 0, false);
    public static final BlockEntry<com.voltaje.cohete.AntenaSateliteBlock> ANTENA_SATELITE = simple("antena_satelite",
            com.voltaje.cohete.AntenaSateliteBlock::new, MapColor.COLOR_LIGHT_GRAY, 3f, st -> activa(st, 7), true);

    // coche eléctrico
    public static final BlockEntry<com.voltaje.generador.BloqueConBE<com.voltaje.vehiculo.PosteCargaBlockEntity>> POSTE_CARGA = conBE(
            "poste_carga", com.voltaje.vehiculo.PosteCargaBlockEntity.class, () -> VoltajeBlockEntityTypes.POSTE_CARGA.get(),
            Block.box(4, 0, 4, 12, 16, 12), 9, MapColor.COLOR_GREEN);

    // impresora 3D y superordenador
    public static final BlockEntry<MaquinaGranjaBlock<com.voltaje.impresora.ImpresoraBlockEntity>> IMPRESORA = maquina("impresora_3d",
            com.voltaje.impresora.ImpresoraBlockEntity.class, () -> VoltajeBlockEntityTypes.IMPRESORA.get(), TipoGui.IMPRESORA, MapColor.COLOR_LIGHT_GRAY);
    public static final BlockEntry<MaquinaGranjaBlock<com.voltaje.minero.SuperordenadorBlockEntity>> SUPERORDENADOR = maquina("superordenador",
            com.voltaje.minero.SuperordenadorBlockEntity.class, () -> VoltajeBlockEntityTypes.SUPERORDENADOR.get(), TipoGui.SUPERORDENADOR, MapColor.COLOR_BLACK);

    // controlador lógico
    public static final BlockEntry<com.voltaje.logica.LogicaBlock> CONTROLADOR_LOGICO = simple("controlador_logico",
            com.voltaje.logica.LogicaBlock::new, MapColor.COLOR_GREEN, 2f, st -> st.getValue(com.voltaje.logica.LogicaBlock.ENCENDIDA) ? 5 : 0, false);

    // ------------------------------------------------------------------ v0.16: utilidades
    public static final BlockEntry<com.voltaje.red.TerminalRedBlock> TERMINAL_RED = Voltaje.REGISTRATE
            .block("terminal_red", p -> new com.voltaje.red.TerminalRedBlock(p, () -> VoltajeBlockEntityTypes.TERMINAL_RED.get()))
            .properties(p -> p.mapColor(MapColor.COLOR_CYAN)
                    .strength(3.0f, 6.0f)
                    .sound(SoundType.METAL)
                    .lightLevel(MaquinaGranjaBlock::luz)
                    .requiresCorrectToolForDrops())
            .item()
            .build()
            .register();

    public static final BlockEntry<MaquinaGranjaBlock<com.voltaje.reparador.ReparadorBlockEntity>> REPARADOR = maquina("reparador",
            com.voltaje.reparador.ReparadorBlockEntity.class, () -> VoltajeBlockEntityTypes.REPARADOR.get(), TipoGui.REPARADOR, MapColor.COLOR_GRAY);
    public static final BlockEntry<MaquinaGranjaBlock<com.voltaje.xp.BancoXpBlockEntity>> BANCO_XP = maquina("banco_experiencia",
            com.voltaje.xp.BancoXpBlockEntity.class, () -> VoltajeBlockEntityTypes.BANCO_XP.get(), TipoGui.BANCO_XP, MapColor.COLOR_LIGHT_GREEN);
    public static final BlockEntry<MaquinaGranjaBlock<com.voltaje.aspiradora.AspiradoraBlockEntity>> ASPIRADORA = maquina("aspiradora",
            com.voltaje.aspiradora.AspiradoraBlockEntity.class, () -> VoltajeBlockEntityTypes.ASPIRADORA.get(), TipoGui.ASPIRADORA, MapColor.COLOR_GRAY);
    public static final BlockEntry<MaquinaGranjaBlock<com.voltaje.genbloques.GeneradorBloquesBlockEntity>> GENERADOR_BLOQUES = maquina("generador_bloques",
            com.voltaje.genbloques.GeneradorBloquesBlockEntity.class, () -> VoltajeBlockEntityTypes.GENERADOR_BLOQUES.get(),
            TipoGui.GENERADOR_BLOQUES, MapColor.STONE);
    public static final BlockEntry<MaquinaGranjaBlock<com.voltaje.alquimista.AlquimistaBlockEntity>> ALQUIMISTA = maquina("alquimista",
            com.voltaje.alquimista.AlquimistaBlockEntity.class, () -> VoltajeBlockEntityTypes.ALQUIMISTA.get(), TipoGui.ALQUIMISTA, MapColor.COLOR_PURPLE);

    public static final BlockEntry<com.voltaje.generador.BloqueConBE<com.voltaje.inhibidor.InhibidorBlockEntity>> INHIBIDOR = conBE(
            "inhibidor_explosiones", com.voltaje.inhibidor.InhibidorBlockEntity.class, () -> VoltajeBlockEntityTypes.INHIBIDOR.get(),
            null, 7, MapColor.COLOR_BLUE);

    /** La tumba no tiene objeto: solo aparece al morir. */
    public static final BlockEntry<com.voltaje.tumba.TumbaBlock> TUMBA = Voltaje.REGISTRATE
            .block("tumba", com.voltaje.tumba.TumbaBlock::new)
            .properties(p -> p.mapColor(MapColor.STONE)
                    .strength(1.5f, 3_600_000f)
                    .sound(SoundType.STONE)
                    .noOcclusion()
                    .pushReaction(net.minecraft.world.level.material.PushReaction.BLOCK))
            .register();

    // ------------------------------------------------------------------ v0.17: más utilidades
    public static final BlockEntry<MaquinaGranjaBlock<com.voltaje.pescador.PescadorBlockEntity>> PESCADOR = maquina("pescador",
            com.voltaje.pescador.PescadorBlockEntity.class, () -> VoltajeBlockEntityTypes.PESCADOR.get(), TipoGui.PESCADOR, MapColor.COLOR_BLUE);
    public static final BlockEntry<MaquinaGranjaBlock<com.voltaje.desencantador.DesencantadorBlockEntity>> DESENCANTADOR = maquina("desencantador",
            com.voltaje.desencantador.DesencantadorBlockEntity.class, () -> VoltajeBlockEntityTypes.DESENCANTADOR.get(), TipoGui.DESENCANTADOR,
            MapColor.COLOR_PURPLE);
    public static final BlockEntry<MaquinaGranjaBlock<com.voltaje.comerciante.ComercianteBlockEntity>> COMERCIANTE = maquina("comerciante",
            com.voltaje.comerciante.ComercianteBlockEntity.class, () -> VoltajeBlockEntityTypes.COMERCIANTE.get(), TipoGui.COMERCIANTE,
            MapColor.COLOR_GREEN);
    public static final BlockEntry<MaquinaGranjaBlock<com.voltaje.iluminador.IluminadorBlockEntity>> ILUMINADOR = maquina("iluminador",
            com.voltaje.iluminador.IluminadorBlockEntity.class, () -> VoltajeBlockEntityTypes.ILUMINADOR.get(), TipoGui.ILUMINADOR,
            MapColor.COLOR_YELLOW);

    private static BlockEntry<com.voltaje.red.PuertoRedBlock> puerto(String nombre, boolean exporta) {
        return Voltaje.REGISTRATE
                .block(nombre, p -> new com.voltaje.red.PuertoRedBlock(p,
                        () -> exporta ? VoltajeBlockEntityTypes.EXPORTADOR_RED.get() : VoltajeBlockEntityTypes.IMPORTADOR_RED.get(),
                        exporta ? TipoGui.EXPORTADOR_RED : TipoGui.IMPORTADOR_RED))
                .properties(p -> p.mapColor(MapColor.COLOR_CYAN)
                        .strength(3.0f, 6.0f)
                        .sound(SoundType.METAL)
                        .noOcclusion()
                        .lightLevel(MaquinaGranjaBlock::luz)
                        .requiresCorrectToolForDrops())
                .item()
                .build()
                .register();
    }

    public static final BlockEntry<com.voltaje.red.PuertoRedBlock> IMPORTADOR_RED = puerto("importador_red", false);
    public static final BlockEntry<com.voltaje.red.PuertoRedBlock> EXPORTADOR_RED = puerto("exportador_red", true);

    public static final BlockEntry<com.voltaje.seguridad.CajaFuerteBlock> CAJA_FUERTE = Voltaje.REGISTRATE
            .block("caja_fuerte", com.voltaje.seguridad.CajaFuerteBlock::new)
            .properties(p -> p.mapColor(MapColor.COLOR_GRAY)
                    .strength(5.0f, 3_600_000f)
                    .sound(SoundType.NETHERITE_BLOCK)
                    .requiresCorrectToolForDrops())
            .item()
            .build()
            .register();

    public static final BlockEntry<com.voltaje.seguridad.PuertaCodigoBlock> PUERTA_CODIGO = Voltaje.REGISTRATE
            .block("puerta_codigo", com.voltaje.seguridad.PuertaCodigoBlock::new)
            .properties(p -> p.mapColor(MapColor.COLOR_GRAY)
                    .strength(5.0f, 3_600_000f)
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .pushReaction(net.minecraft.world.level.material.PushReaction.BLOCK)
                    .requiresCorrectToolForDrops())
            .item(net.minecraft.world.item.DoubleHighBlockItem::new)
            .build()
            .register();

    public static final BlockEntry<com.voltaje.generador.BloqueConBE<com.voltaje.holograma.HologramaBlockEntity>> MESA_HOLOGRAFICA = conBE(
            "mesa_holografica", com.voltaje.holograma.HologramaBlockEntity.class, () -> VoltajeBlockEntityTypes.HOLOGRAMA.get(),
            Block.box(0, 0, 0, 16, 12, 16), 9, MapColor.COLOR_CYAN);

    // ------------------------------------------------------------------ v0.18
    public static final BlockEntry<MaquinaGranjaBlock<com.voltaje.yunque.YunqueBlockEntity>> YUNQUE_ELECTRICO = maquina("yunque_electrico",
            com.voltaje.yunque.YunqueBlockEntity.class, () -> VoltajeBlockEntityTypes.YUNQUE_ELECTRICO.get(), TipoGui.YUNQUE_ELECTRICO,
            MapColor.COLOR_GRAY);
    public static final BlockEntry<MaquinaGranjaBlock<com.voltaje.apicultor.ApicultorBlockEntity>> APICULTOR = maquina("apicultor",
            com.voltaje.apicultor.ApicultorBlockEntity.class, () -> VoltajeBlockEntityTypes.APICULTOR.get(), TipoGui.APICULTOR,
            MapColor.COLOR_YELLOW);
    public static final BlockEntry<MaquinaGranjaBlock<com.voltaje.hormigonera.HormigoneraBlockEntity>> HORMIGONERA = maquina("hormigonera",
            com.voltaje.hormigonera.HormigoneraBlockEntity.class, () -> VoltajeBlockEntityTypes.HORMIGONERA.get(), TipoGui.HORMIGONERA,
            MapColor.COLOR_LIGHT_GRAY);
    public static final BlockEntry<MaquinaGranjaBlock<com.voltaje.compactador.CompactadorBlockEntity>> COMPACTADOR = maquina("compactador",
            com.voltaje.compactador.CompactadorBlockEntity.class, () -> VoltajeBlockEntityTypes.COMPACTADOR.get(), TipoGui.COMPACTADOR,
            MapColor.COLOR_GRAY);
    public static final BlockEntry<MaquinaGranjaBlock<com.voltaje.amatista.CultivadorAmatistaBlockEntity>> CULTIVADOR_AMATISTA = maquina(
            "cultivador_amatista", com.voltaje.amatista.CultivadorAmatistaBlockEntity.class,
            () -> VoltajeBlockEntityTypes.CULTIVADOR_AMATISTA.get(), TipoGui.CULTIVADOR_AMATISTA, MapColor.COLOR_PURPLE);

    public static final BlockEntry<com.voltaje.cristal.CristalInteligenteBlock> CRISTAL_INTELIGENTE = Voltaje.REGISTRATE
            .block("cristal_inteligente", com.voltaje.cristal.CristalInteligenteBlock::new)
            .properties(p -> p.mapColor(MapColor.NONE)
                    .strength(0.6f, 3.0f)
                    .sound(SoundType.GLASS)
                    .noOcclusion()
                    .isValidSpawn((st, l, ps, t) -> false)
                    .isRedstoneConductor((st, l, ps) -> false)
                    .isSuffocating((st, l, ps) -> false)
                    .isViewBlocking((st, l, ps) -> false))
            .item()
            .build()
            .register();

    // ------------------------------------------------------------------ v0.19
    public static final BlockEntry<MaquinaGranjaBlock<com.voltaje.procesado.VentiladorElectricoBlockEntity>> VENTILADOR_ELECTRICO = maquina(
            "ventilador_electrico", com.voltaje.procesado.VentiladorElectricoBlockEntity.class,
            () -> VoltajeBlockEntityTypes.VENTILADOR_ELECTRICO.get(), TipoGui.VENTILADOR_ELECTRICO, MapColor.COLOR_GRAY);
    public static final BlockEntry<MaquinaGranjaBlock<com.voltaje.procesado.PrensaElectricaBlockEntity>> PRENSA_ELECTRICA = maquina(
            "prensa_electrica", com.voltaje.procesado.PrensaElectricaBlockEntity.class,
            () -> VoltajeBlockEntityTypes.PRENSA_ELECTRICA.get(), TipoGui.PRENSA_ELECTRICA, MapColor.COLOR_GRAY);
    public static final BlockEntry<MaquinaGranjaBlock<com.voltaje.procesado.MezcladoraElectricaBlockEntity>> MEZCLADORA_ELECTRICA = maquina(
            "mezcladora_electrica", com.voltaje.procesado.MezcladoraElectricaBlockEntity.class,
            () -> VoltajeBlockEntityTypes.MEZCLADORA_ELECTRICA.get(), TipoGui.MEZCLADORA_ELECTRICA, MapColor.COLOR_GRAY);
    public static final BlockEntry<MaquinaGranjaBlock<com.voltaje.automata.PapeleraBlockEntity>> PAPELERA_ELECTRICA = maquina(
            "papelera_electrica", com.voltaje.automata.PapeleraBlockEntity.class,
            () -> VoltajeBlockEntityTypes.PAPELERA_ELECTRICA.get(), TipoGui.PAPELERA, MapColor.COLOR_GRAY);

    private static <T extends com.voltaje.granja.MaquinaGranja> BlockEntry<com.voltaje.automata.MaquinaOrientadaBlock<T>> orientada(
            String nombre, Class<T> clase, java.util.function.Supplier<net.minecraft.world.level.block.entity.BlockEntityType<? extends T>> tipo,
            TipoGui gui, MapColor color) {
        return Voltaje.REGISTRATE
                .block(nombre, p -> new com.voltaje.automata.MaquinaOrientadaBlock<T>(p, clase, tipo, gui))
                .properties(p -> p.mapColor(color)
                        .strength(3.0f, 6.0f)
                        .sound(SoundType.METAL)
                        .lightLevel(MaquinaGranjaBlock::luz)
                        .requiresCorrectToolForDrops())
                .item()
                .build()
                .register();
    }

    public static final BlockEntry<com.voltaje.automata.MaquinaOrientadaBlock<com.voltaje.automata.RompedorBlockEntity>> ROMPEDOR = orientada(
            "rompedor_bloques", com.voltaje.automata.RompedorBlockEntity.class, () -> VoltajeBlockEntityTypes.ROMPEDOR.get(),
            TipoGui.ROMPEDOR, MapColor.COLOR_ORANGE);
    public static final BlockEntry<com.voltaje.automata.MaquinaOrientadaBlock<com.voltaje.automata.ColocadorBlockEntity>> COLOCADOR = orientada(
            "colocador_bloques", com.voltaje.automata.ColocadorBlockEntity.class, () -> VoltajeBlockEntityTypes.COLOCADOR.get(),
            TipoGui.COLOCADOR, MapColor.COLOR_ORANGE);

    public static final BlockEntry<com.voltaje.accion.TrampolinBlock> TRAMPOLIN = Voltaje.REGISTRATE
            .block("trampolin", p -> new com.voltaje.accion.TrampolinBlock(p, () -> VoltajeBlockEntityTypes.ACCION.get()))
            .properties(p -> p.mapColor(MapColor.COLOR_LIGHT_BLUE)
                    .strength(2.0f, 6.0f)
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .lightLevel(st -> st.getValue(com.voltaje.generador.BloqueConBE.ACTIVA) ? 4 : 0)
                    .requiresCorrectToolForDrops())
            .item()
            .build()
            .register();

    public static final BlockEntry<com.voltaje.accion.PistaBlock> PISTA = Voltaje.REGISTRATE
            .block("pista_aceleracion", p -> new com.voltaje.accion.PistaBlock(p, () -> VoltajeBlockEntityTypes.ACCION.get()))
            .properties(p -> p.mapColor(MapColor.COLOR_ORANGE)
                    .strength(2.0f, 6.0f)
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .lightLevel(st -> st.getValue(com.voltaje.generador.BloqueConBE.ACTIVA) ? 5 : 0)
                    .requiresCorrectToolForDrops())
            .item()
            .build()
            .register();

    public static final BlockEntry<com.voltaje.pantalla.PantallaLedBlock> PANTALLA_LED = Voltaje.REGISTRATE
            .block("pantalla_led", p -> new com.voltaje.pantalla.PantallaLedBlock(p, () -> VoltajeBlockEntityTypes.PANTALLA_LED.get()))
            .properties(p -> p.mapColor(MapColor.COLOR_BLACK)
                    .strength(1.5f, 6.0f)
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .lightLevel(st -> st.getValue(com.voltaje.generador.BloqueConBE.ACTIVA) ? 6 : 0)
                    .requiresCorrectToolForDrops())
            .item()
            .build()
            .register();

    public static final BlockEntry<com.voltaje.foco.FocoBlock> FOCO = Voltaje.REGISTRATE
            .block("foco", p -> new com.voltaje.foco.FocoBlock(p, () -> VoltajeBlockEntityTypes.FOCO.get()))
            .properties(p -> p.mapColor(MapColor.COLOR_GRAY)
                    .strength(2.0f, 6.0f)
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .lightLevel(st -> st.getValue(com.voltaje.generador.BloqueConBE.ACTIVA) ? 15 : 0)
                    .requiresCorrectToolForDrops())
            .item()
            .build()
            .register();

    // ------------------------------------------------------------------ v0.20
    public static final BlockEntry<com.voltaje.viaje.TuboViajeBlock> TUBO_VIAJE = Voltaje.REGISTRATE
            .block("tubo_viaje", com.voltaje.viaje.TuboViajeBlock::new)
            .properties(p -> p.mapColor(MapColor.COLOR_LIGHT_BLUE)
                    .strength(1.5f, 6.0f)
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .isSuffocating((st, l, pos) -> false)
                    .isViewBlocking((st, l, pos) -> false)
                    .lightLevel(st -> 4)
                    .requiresCorrectToolForDrops())
            .item()
            .build()
            .register();

    public static final BlockEntry<com.voltaje.viaje.EstacionTuboBlock> ESTACION_TUBO = Voltaje.REGISTRATE
            .block("estacion_tubo", p -> new com.voltaje.viaje.EstacionTuboBlock(p, () -> VoltajeBlockEntityTypes.ESTACION_TUBO.get()))
            .properties(p -> p.mapColor(MapColor.COLOR_CYAN)
                    .strength(2.0f, 6.0f)
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .lightLevel(st -> st.getValue(com.voltaje.generador.BloqueConBE.ACTIVA) ? 8 : 0)
                    .isSuffocating((st, l, pos) -> false)
                    .isViewBlocking((st, l, pos) -> false)
                    .requiresCorrectToolForDrops())
            .item()
            .build()
            .register();

    public static final BlockEntry<com.voltaje.mueble.NeveraBlock> NEVERA = Voltaje.REGISTRATE
            .block("nevera", p -> new com.voltaje.mueble.NeveraBlock(p, () -> VoltajeBlockEntityTypes.NEVERA.get()))
            .properties(p -> p.mapColor(MapColor.METAL)
                    .strength(2.0f, 6.0f)
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .requiresCorrectToolForDrops())
            .item()
            .build()
            .register();

    public static final BlockEntry<com.voltaje.recreativa.RecreativaBlock> RECREATIVA = Voltaje.REGISTRATE
            .block("maquina_recreativa", p -> new com.voltaje.recreativa.RecreativaBlock(p, () -> VoltajeBlockEntityTypes.RECREATIVA.get()))
            .properties(p -> p.mapColor(MapColor.COLOR_PURPLE)
                    .strength(2.0f, 6.0f)
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .lightLevel(st -> st.getValue(com.voltaje.generador.BloqueConBE.ACTIVA) ? 8 : 0)
                    .requiresCorrectToolForDrops())
            .item()
            .build()
            .register();

    public static final BlockEntry<com.voltaje.mueble.TeleBlock> TELE = Voltaje.REGISTRATE
            .block("tele", p -> new com.voltaje.mueble.TeleBlock(p, () -> VoltajeBlockEntityTypes.TELE.get()))
            .properties(p -> p.mapColor(MapColor.COLOR_BLACK)
                    .strength(1.5f, 6.0f)
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .lightLevel(st -> st.getValue(com.voltaje.generador.BloqueConBE.ACTIVA) ? 9 : 0)
                    .requiresCorrectToolForDrops())
            .item()
            .build()
            .register();

    public static final BlockEntry<com.voltaje.mueble.EquipoSonidoBlock> EQUIPO_SONIDO = Voltaje.REGISTRATE
            .block("equipo_sonido", p -> new com.voltaje.mueble.EquipoSonidoBlock(p, () -> VoltajeBlockEntityTypes.EQUIPO_SONIDO.get()))
            .properties(p -> p.mapColor(MapColor.COLOR_GRAY)
                    .strength(2.0f, 6.0f)
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .lightLevel(st -> st.getValue(com.voltaje.generador.BloqueConBE.ACTIVA) ? 4 : 0)
                    .requiresCorrectToolForDrops())
            .item()
            .build()
            .register();

    public static final BlockEntry<com.voltaje.mueble.AltavozBlock> ALTAVOZ = Voltaje.REGISTRATE
            .block("altavoz", p -> new com.voltaje.mueble.AltavozBlock(p, () -> VoltajeBlockEntityTypes.ALTAVOZ.get()))
            .properties(p -> p.mapColor(MapColor.COLOR_BLACK)
                    .strength(2.0f, 6.0f)
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .requiresCorrectToolForDrops())
            .item()
            .build()
            .register();

    // ---------------------------------------------------------------- v0.22

    public static final BlockEntry<com.voltaje.obra.ConstructoraBlock> BASE_CONSTRUCTORA = Voltaje.REGISTRATE
            .block("base_constructora", com.voltaje.obra.ConstructoraBlock::new)
            .properties(p -> p.mapColor(MapColor.COLOR_YELLOW)
                    .strength(3.0f, 6.0f)
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .lightLevel(MaquinaGranjaBlock::luz)
                    .requiresCorrectToolForDrops())
            .item()
            .build()
            .register();

    /** Los huecos de las máquinas gigantes: sin dibujo y sin objeto. */
    public static final BlockEntry<com.voltaje.gigante.PiezaBlock> PIEZA_GIGANTE = Voltaje.REGISTRATE
            .block("pieza_gigante", com.voltaje.gigante.PiezaBlock::new)
            .properties(p -> p.mapColor(MapColor.METAL)
                    .strength(4.0f, 16.0f)
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .pushReaction(net.minecraft.world.level.material.PushReaction.BLOCK)
                    .isViewBlocking((st, l, pos) -> false)
                    .isSuffocating((st, l, pos) -> false)
                    .isRedstoneConductor((st, l, pos) -> false)
                    .requiresCorrectToolForDrops()
                    .noLootTable())
            .register();

    // v0.23
    public static final BlockEntry<com.voltaje.genetica.LaboratorioBlock> LABORATORIO_GENETICO = Voltaje.REGISTRATE
            .block("laboratorio_genetico", com.voltaje.genetica.LaboratorioBlock::new)
            .properties(p -> p.mapColor(MapColor.COLOR_PURPLE)
                    .strength(4.0f, 16.0f)
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .lightLevel(st -> 9)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.BLOCK)
                    .isViewBlocking((st, l, pos) -> false)
                    .isSuffocating((st, l, pos) -> false)
                    .requiresCorrectToolForDrops())
            .item()
            .build()
            .register();

    public static final BlockEntry<com.voltaje.campana.TrofeoBlock> TROFEO = Voltaje.REGISTRATE
            .block("trofeo", com.voltaje.campana.TrofeoBlock::new)
            .properties(p -> p.mapColor(MapColor.GOLD)
                    .strength(1.5f, 1200.0f)
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .lightLevel(st -> 12))
            .item()
            .properties(p -> p.rarity(net.minecraft.world.item.Rarity.EPIC).fireResistant())
            .build()
            .register();

    // la central nuclear abandonada
    public static final BlockEntry<net.minecraft.world.level.block.Block> HORMIGON_CENTRAL = Voltaje.REGISTRATE
            .block("hormigon_central", net.minecraft.world.level.block.Block::new)
            .properties(p -> p.mapColor(MapColor.COLOR_LIGHT_GRAY)
                    .strength(6.0f, 24.0f)
                    .sound(SoundType.STONE)
                    .requiresCorrectToolForDrops())
            .item()
            .build()
            .register();
    public static final BlockEntry<net.minecraft.world.level.block.Block> HORMIGON_CENTRAL_AGRIETADO = Voltaje.REGISTRATE
            .block("hormigon_central_agrietado", net.minecraft.world.level.block.Block::new)
            .properties(p -> p.mapColor(MapColor.COLOR_LIGHT_GRAY)
                    .strength(5.0f, 18.0f)
                    .sound(SoundType.STONE)
                    .requiresCorrectToolForDrops())
            .item()
            .build()
            .register();
    public static final BlockEntry<net.minecraft.world.level.block.Block> HORMIGON_FRANJAS = Voltaje.REGISTRATE
            .block("hormigon_franjas", net.minecraft.world.level.block.Block::new)
            .properties(p -> p.mapColor(MapColor.COLOR_YELLOW)
                    .strength(6.0f, 24.0f)
                    .sound(SoundType.STONE)
                    .requiresCorrectToolForDrops())
            .item()
            .build()
            .register();
    public static final BlockEntry<net.minecraft.world.level.block.Block> BALDOSA_CENTRAL = Voltaje.REGISTRATE
            .block("baldosa_central", net.minecraft.world.level.block.Block::new)
            .properties(p -> p.mapColor(MapColor.TERRACOTTA_WHITE)
                    .strength(4.0f, 12.0f)
                    .sound(SoundType.STONE)
                    .requiresCorrectToolForDrops())
            .item()
            .build()
            .register();
    public static final BlockEntry<net.minecraft.world.level.block.Block> BALDOSA_CENTRAL_ROTA = Voltaje.REGISTRATE
            .block("baldosa_central_rota", net.minecraft.world.level.block.Block::new)
            .properties(p -> p.mapColor(MapColor.TERRACOTTA_WHITE)
                    .strength(3.0f, 9.0f)
                    .sound(SoundType.STONE)
                    .requiresCorrectToolForDrops())
            .item()
            .build()
            .register();
    public static final BlockEntry<net.minecraft.world.level.block.Block> PLANCHA_OXIDADA = Voltaje.REGISTRATE
            .block("plancha_oxidada", net.minecraft.world.level.block.Block::new)
            .properties(p -> p.mapColor(MapColor.COLOR_ORANGE)
                    .strength(4.0f, 14.0f)
                    .sound(SoundType.METAL)
                    .requiresCorrectToolForDrops())
            .item()
            .build()
            .register();
    public static final BlockEntry<net.minecraft.world.level.block.Block> REJILLA_METAL = Voltaje.REGISTRATE
            .block("rejilla_metal", net.minecraft.world.level.block.Block::new)
            .properties(p -> p.mapColor(MapColor.METAL)
                    .strength(4.0f, 14.0f)
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .isViewBlocking((st, l, pos) -> false)
                    .isSuffocating((st, l, pos) -> false)
                    .isRedstoneConductor((st, l, pos) -> false)
                    .requiresCorrectToolForDrops())
            .item()
            .build()
            .register();
    public static final BlockEntry<com.voltaje.central.PanelControlBlock> PANEL_CONTROL = Voltaje.REGISTRATE
            .block("panel_control", com.voltaje.central.PanelControlBlock::new)
            .properties(p -> p.mapColor(MapColor.COLOR_GRAY)
                    .strength(4.0f, 14.0f)
                    .sound(SoundType.METAL)
                    .lightLevel(st -> 4)
                    .requiresCorrectToolForDrops())
            .item()
            .build()
            .register();
    public static final BlockEntry<com.voltaje.central.CorioBlock> CORIO = Voltaje.REGISTRATE
            .block("corio", com.voltaje.central.CorioBlock::new)
            .properties(p -> p.mapColor(MapColor.COLOR_ORANGE)
                    .strength(8.0f, 40.0f)
                    .sound(SoundType.STONE)
                    .lightLevel(st -> 11)
                    .requiresCorrectToolForDrops())
            .item()
            .build()
            .register();
    public static final BlockEntry<com.voltaje.central.BidonResiduosBlock> BIDON_RESIDUOS = Voltaje.REGISTRATE
            .block("bidon_residuos", com.voltaje.central.BidonResiduosBlock::new)
            .properties(p -> p.mapColor(MapColor.COLOR_YELLOW).strength(2.0f, 1.0f).sound(SoundType.METAL).noOcclusion())
            .item()
            .build()
            .register();
    public static final BlockEntry<com.voltaje.central.PuertaTarjetaBlock> PUERTA_TARJETA_AMARILLA = Voltaje.REGISTRATE
            .block("puerta_tarjeta_amarilla", p -> new com.voltaje.central.PuertaTarjetaBlock(p, () -> VoltajeItems.TARJETA_AMARILLA.get(), "amarilla"))
            .properties(VoltajeBlocks::acorazada)
            .item(net.minecraft.world.item.DoubleHighBlockItem::new)
            .build()
            .register();
    public static final BlockEntry<com.voltaje.central.PuertaTarjetaBlock> PUERTA_TARJETA_ROJA = Voltaje.REGISTRATE
            .block("puerta_tarjeta_roja", p -> new com.voltaje.central.PuertaTarjetaBlock(p, () -> VoltajeItems.TARJETA_ROJA.get(), "roja"))
            .properties(VoltajeBlocks::acorazada)
            .item(net.minecraft.world.item.DoubleHighBlockItem::new)
            .build()
            .register();
    public static final BlockEntry<com.voltaje.central.ValvulaBlock> VALVULA_REFRIGERANTE = Voltaje.REGISTRATE
            .block("valvula_refrigerante", com.voltaje.central.ValvulaBlock::new)
            .properties(p -> p.mapColor(MapColor.COLOR_LIGHT_BLUE).strength(4.0f, 1200f).sound(SoundType.METAL).noOcclusion().requiresCorrectToolForDrops())
            .item()
            .build()
            .register();
    public static final BlockEntry<com.voltaje.central.BarreraLaserBlock> BARRERA_LASER = Voltaje.REGISTRATE
            .block("barrera_laser", com.voltaje.central.BarreraLaserBlock::new)
            .properties(p -> p.mapColor(MapColor.COLOR_RED).strength(4.0f, 1200f).sound(SoundType.METAL).noOcclusion()
                    .lightLevel(st -> st.getValue(com.voltaje.central.BarreraLaserBlock.ACTIVA) ? 6 : 0).requiresCorrectToolForDrops())
            .item()
            .build()
            .register();
    public static final BlockEntry<com.voltaje.central.LuzEmergenciaBlock> LUZ_EMERGENCIA = Voltaje.REGISTRATE
            .block("luz_emergencia", com.voltaje.central.LuzEmergenciaBlock::new)
            .properties(p -> p.mapColor(MapColor.COLOR_RED).strength(1.5f, 6f).sound(SoundType.GLASS).noOcclusion()
                    .lightLevel(st -> st.getValue(com.voltaje.central.LuzEmergenciaBlock.ENCENDIDA) ? 9 : 0))
            .item()
            .build()
            .register();
    public static final BlockEntry<com.voltaje.central.ConsolaCentralBlock> CONSOLA_CENTRAL = Voltaje.REGISTRATE
            .block("consola_central", com.voltaje.central.ConsolaCentralBlock::new)
            .properties(p -> p.mapColor(MapColor.COLOR_GRAY).strength(50.0f, 1200f).sound(SoundType.METAL).noOcclusion().lightLevel(st -> 6).requiresCorrectToolForDrops())
            .item()
            .build()
            .register();

    private static net.minecraft.world.level.block.state.BlockBehaviour.Properties acorazada(net.minecraft.world.level.block.state.BlockBehaviour.Properties p) {
        return p.mapColor(MapColor.METAL).strength(30.0f, 1200f).sound(SoundType.METAL).noOcclusion()
                .pushReaction(net.minecraft.world.level.material.PushReaction.BLOCK).requiresCorrectToolForDrops();
    }

    public static void register() {
    }
}
