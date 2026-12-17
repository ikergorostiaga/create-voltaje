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

    public static void register() {
    }
}
