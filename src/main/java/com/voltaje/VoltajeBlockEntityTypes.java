package com.voltaje;

import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.OrientedRotatingVisual;
import com.tterrag.registrate.util.entry.BlockEntityEntry;
import com.voltaje.bateria.BateriaBlockEntity;
import com.voltaje.antena.AntenaBlockEntity;
import com.voltaje.calentador.CalentadorBlockEntity;
import com.voltaje.cargador.CargadorBlockEntity;
import com.voltaje.creativa.BateriaCreativaBlockEntity;
import com.voltaje.generador.GeneradorBlockEntity;
import com.voltaje.iman.ElectroimanBlockEntity;
import com.voltaje.lampara.LamparaBlockEntity;
import com.voltaje.solar.PanelSolarBlockEntity;
import com.voltaje.trituradora.TrituradoraBlockEntity;
import com.voltaje.horno.HornoBlockEntity;
import com.voltaje.medidor.MedidorBlockEntity;
import com.voltaje.tesla.TeslaBlockEntity;
import com.voltaje.client.EjeGiratorioRenderer;
import com.voltaje.dinamo.DinamoBlockEntity;
import com.voltaje.motor.MotorElectricoBlockEntity;
import com.voltaje.motor.MotorPotenteBlockEntity;
import com.voltaje.bomba.BombaElectricaBlockEntity;
import com.voltaje.pararrayos.PararrayosBlockEntity;
import com.voltaje.geotermico.GeotermicoBlockEntity;
import com.voltaje.valla.VallaElectricaBlockEntity;

public class VoltajeBlockEntityTypes {

    // visual(...) y renderer(...) dibujan medio eje girando dentro del hueco del bloque,
    // igual que hace el motor creativo de Create.

    public static final BlockEntityEntry<DinamoBlockEntity> DINAMO = Voltaje.REGISTRATE
            .blockEntity("dinamo", DinamoBlockEntity::new)
            .visual(() -> OrientedRotatingVisual.of(AllPartialModels.SHAFT_HALF), false)
            .validBlocks(VoltajeBlocks.DINAMO)
            .renderer(() -> EjeGiratorioRenderer::new)
            .register();

    public static final BlockEntityEntry<MotorElectricoBlockEntity> MOTOR_ELECTRICO = Voltaje.REGISTRATE
            .blockEntity("motor_electrico", MotorElectricoBlockEntity::new)
            .visual(() -> OrientedRotatingVisual.of(AllPartialModels.SHAFT_HALF), false)
            .validBlocks(VoltajeBlocks.MOTOR_ELECTRICO)
            .renderer(() -> EjeGiratorioRenderer::new)
            .register();

    public static final BlockEntityEntry<CalentadorBlockEntity> CALENTADOR = Voltaje.REGISTRATE
            .blockEntity("calentador", CalentadorBlockEntity::new)
            .validBlocks(VoltajeBlocks.CALENTADOR)
            .register();

    public static final BlockEntityEntry<BateriaBlockEntity> BATERIA = Voltaje.REGISTRATE
            .blockEntity("bateria", BateriaBlockEntity::new)
            .validBlocks(VoltajeBlocks.BATERIA, VoltajeBlocks.BATERIA_LITIO)
            .register();

    public static final BlockEntityEntry<MedidorBlockEntity> MEDIDOR = Voltaje.REGISTRATE
            .blockEntity("medidor", MedidorBlockEntity::new)
            .validBlocks(VoltajeBlocks.MEDIDOR)
            .register();

    public static final BlockEntityEntry<HornoBlockEntity> HORNO = Voltaje.REGISTRATE
            .blockEntity("horno_electrico", HornoBlockEntity::new)
            .validBlocks(VoltajeBlocks.HORNO)
            .register();

    public static final BlockEntityEntry<TeslaBlockEntity> TESLA = Voltaje.REGISTRATE
            .blockEntity("bobina_tesla", TeslaBlockEntity::new)
            .validBlocks(VoltajeBlocks.TESLA)
            .register();

    public static final BlockEntityEntry<PanelSolarBlockEntity> PANEL_SOLAR = Voltaje.REGISTRATE
            .blockEntity("panel_solar", PanelSolarBlockEntity::new)
            .validBlocks(VoltajeBlocks.PANEL_SOLAR)
            .register();

    public static final BlockEntityEntry<LamparaBlockEntity> LAMPARA = Voltaje.REGISTRATE
            .blockEntity("lampara_electrica", LamparaBlockEntity::new)
            .validBlocks(VoltajeBlocks.LAMPARA)
            .register();

    public static final BlockEntityEntry<ElectroimanBlockEntity> ELECTROIMAN = Voltaje.REGISTRATE
            .blockEntity("electroiman", ElectroimanBlockEntity::new)
            .validBlocks(VoltajeBlocks.ELECTROIMAN)
            .register();

    public static final BlockEntityEntry<TrituradoraBlockEntity> TRITURADORA = Voltaje.REGISTRATE
            .blockEntity("trituradora", TrituradoraBlockEntity::new)
            .validBlocks(VoltajeBlocks.TRITURADORA)
            .register();

    public static final BlockEntityEntry<GeneradorBlockEntity> GENERADOR = Voltaje.REGISTRATE
            .blockEntity("generador_combustion", GeneradorBlockEntity::new)
            .validBlocks(VoltajeBlocks.GENERADOR)
            .register();

    public static final BlockEntityEntry<AntenaBlockEntity> ANTENA = Voltaje.REGISTRATE
            .blockEntity("antena", AntenaBlockEntity::new)
            .validBlocks(VoltajeBlocks.ANTENA)
            .register();

    public static final BlockEntityEntry<BateriaCreativaBlockEntity> BATERIA_CREATIVA = Voltaje.REGISTRATE
            .blockEntity("bateria_creativa", BateriaCreativaBlockEntity::new)
            .validBlocks(VoltajeBlocks.BATERIA_CREATIVA)
            .register();

    public static final BlockEntityEntry<CargadorBlockEntity> CARGADOR = Voltaje.REGISTRATE
            .blockEntity("cargador", CargadorBlockEntity::new)
            .validBlocks(VoltajeBlocks.CARGADOR)
            .register();

    public static final BlockEntityEntry<MotorPotenteBlockEntity> MOTOR_POTENTE = Voltaje.REGISTRATE
            .blockEntity("motor_potente", MotorPotenteBlockEntity::new)
            .visual(() -> OrientedRotatingVisual.of(AllPartialModels.SHAFT_HALF), false)
            .validBlocks(VoltajeBlocks.MOTOR_POTENTE)
            .renderer(() -> EjeGiratorioRenderer::new)
            .register();

    public static final BlockEntityEntry<BombaElectricaBlockEntity> BOMBA = Voltaje.REGISTRATE
            .blockEntity("bomba_electrica", BombaElectricaBlockEntity::new)
            .validBlocks(VoltajeBlocks.BOMBA)
            .register();

    public static final BlockEntityEntry<PararrayosBlockEntity> PARARRAYOS = Voltaje.REGISTRATE
            .blockEntity("pararrayos_electrico", PararrayosBlockEntity::new)
            .validBlocks(VoltajeBlocks.PARARRAYOS)
            .register();

    public static final BlockEntityEntry<GeotermicoBlockEntity> GEOTERMICO = Voltaje.REGISTRATE
            .blockEntity("generador_geotermico", GeotermicoBlockEntity::new)
            .validBlocks(VoltajeBlocks.GEOTERMICO)
            .register();

    public static final BlockEntityEntry<VallaElectricaBlockEntity> VALLA = Voltaje.REGISTRATE
            .blockEntity("valla_electrica", VallaElectricaBlockEntity::new)
            .validBlocks(VoltajeBlocks.VALLA)
            .register();

    public static final BlockEntityEntry<com.voltaje.granja.CosechadoraBlockEntity> COSECHADORA = Voltaje.REGISTRATE
            .blockEntity("cosechadora", com.voltaje.granja.CosechadoraBlockEntity::new)
            .validBlocks(VoltajeBlocks.COSECHADORA)
            .register();

    public static final BlockEntityEntry<com.voltaje.granja.AceleradorBlockEntity> ACELERADOR = Voltaje.REGISTRATE
            .blockEntity("acelerador_cultivos", com.voltaje.granja.AceleradorBlockEntity::new)
            .validBlocks(VoltajeBlocks.ACELERADOR)
            .register();

    public static final BlockEntityEntry<com.voltaje.granja.CriadoraBlockEntity> CRIADORA = Voltaje.REGISTRATE
            .blockEntity("criadora", com.voltaje.granja.CriadoraBlockEntity::new)
            .validBlocks(VoltajeBlocks.CRIADORA)
            .register();

    public static final BlockEntityEntry<com.voltaje.granja.EsquiladoraBlockEntity> ESQUILADORA = Voltaje.REGISTRATE
            .blockEntity("esquiladora", com.voltaje.granja.EsquiladoraBlockEntity::new)
            .validBlocks(VoltajeBlocks.ESQUILADORA)
            .register();

    public static final BlockEntityEntry<com.voltaje.granja.TaladoraBlockEntity> TALADORA = Voltaje.REGISTRATE
            .blockEntity("taladora", com.voltaje.granja.TaladoraBlockEntity::new)
            .validBlocks(VoltajeBlocks.TALADORA)
            .register();

    public static final BlockEntityEntry<com.voltaje.excavadora.ExcavadoraBlockEntity> EXCAVADORA = Voltaje.REGISTRATE
            .blockEntity("excavadora", com.voltaje.excavadora.ExcavadoraBlockEntity::new)
            .validBlocks(VoltajeBlocks.EXCAVADORA)
            .register();

    public static final BlockEntityEntry<com.voltaje.tubo.TuboBlockEntity> TUBO = Voltaje.REGISTRATE
            .blockEntity("tubo_objetos", com.voltaje.tubo.TuboBlockEntity::new)
            .validBlocks(VoltajeBlocks.TUBO_COBRE, VoltajeBlocks.TUBO_ORO, VoltajeBlocks.TUBO_SUPER, VoltajeBlocks.TUBO_FILTRO)
            .register();

    public static final BlockEntityEntry<com.voltaje.antenaobj.AntenaObjetosBlockEntity> ANTENA_OBJETOS = Voltaje.REGISTRATE
            .blockEntity("antena_objetos", com.voltaje.antenaobj.AntenaObjetosBlockEntity::new)
            .validBlocks(VoltajeBlocks.ANTENA_OBJETOS)
            .register();

    public static final BlockEntityEntry<com.voltaje.molino.MolinoBlockEntity> MOLINO = Voltaje.REGISTRATE
            .blockEntity("molino_viento", com.voltaje.molino.MolinoBlockEntity::new)
            .validBlocks(VoltajeBlocks.MOLINO)
            .renderer(() -> com.voltaje.client.MolinoRenderer::new)
            .register();

    public static final BlockEntityEntry<com.voltaje.chunks.CargadorChunksBlockEntity> CARGADOR_CHUNKS = Voltaje.REGISTRATE
            .blockEntity("cargador_chunks", com.voltaje.chunks.CargadorChunksBlockEntity::new)
            .validBlocks(VoltajeBlocks.CARGADOR_CHUNKS)
            .register();

    public static final BlockEntityEntry<com.voltaje.enriquecedora.EnriquecedoraBlockEntity> ENRIQUECEDORA = Voltaje.REGISTRATE
            .blockEntity("enriquecedora", com.voltaje.enriquecedora.EnriquecedoraBlockEntity::new)
            .validBlocks(VoltajeBlocks.ENRIQUECEDORA)
            .register();

    public static final BlockEntityEntry<com.voltaje.inalambrico.CargadorInalambricoBlockEntity> CARGADOR_INALAMBRICO = Voltaje.REGISTRATE
            .blockEntity("cargador_inalambrico", com.voltaje.inalambrico.CargadorInalambricoBlockEntity::new)
            .validBlocks(VoltajeBlocks.CARGADOR_INALAMBRICO)
            .register();

    public static final BlockEntityEntry<com.voltaje.autocrafteo.AutocrafteoBlockEntity> AUTOCRAFTEO = Voltaje.REGISTRATE
            .blockEntity("autocrafteo", com.voltaje.autocrafteo.AutocrafteoBlockEntity::new)
            .validBlocks(VoltajeBlocks.AUTOCRAFTEO)
            .register();

    public static final BlockEntityEntry<com.voltaje.granja.MataderoBlockEntity> MATADERO = Voltaje.REGISTRATE
            .blockEntity("matadero", com.voltaje.granja.MataderoBlockEntity::new)
            .validBlocks(VoltajeBlocks.MATADERO)
            .register();

    public static final BlockEntityEntry<com.voltaje.hidrogeno.ElectrolizadorBlockEntity> ELECTROLIZADOR = Voltaje.REGISTRATE
            .blockEntity("electrolizador", com.voltaje.hidrogeno.ElectrolizadorBlockEntity::new)
            .validBlocks(VoltajeBlocks.ELECTROLIZADOR)
            .register();

    public static final BlockEntityEntry<com.voltaje.hidrogeno.GeneradorHidrogenoBlockEntity> GENERADOR_HIDROGENO = Voltaje.REGISTRATE
            .blockEntity("generador_hidrogeno", com.voltaje.hidrogeno.GeneradorHidrogenoBlockEntity::new)
            .validBlocks(VoltajeBlocks.GENERADOR_HIDROGENO)
            .register();

    public static final BlockEntityEntry<com.voltaje.almacen.AlmacenBlockEntity> ALMACEN = Voltaje.REGISTRATE
            .blockEntity("almacen", com.voltaje.almacen.AlmacenBlockEntity::new)
            .validBlocks(VoltajeBlocks.ALMACEN)
            .register();

    public static final BlockEntityEntry<com.voltaje.teletransporte.TeletransportadorBlockEntity> TELETRANSPORTADOR = Voltaje.REGISTRATE
            .blockEntity("teletransportador", com.voltaje.teletransporte.TeletransportadorBlockEntity::new)
            .validBlocks(VoltajeBlocks.TELETRANSPORTADOR)
            .register();

    // v0.11
    public static final BlockEntityEntry<com.voltaje.ascensor.MotorAscensorBlockEntity> MOTOR_ASCENSOR = Voltaje.REGISTRATE
            .blockEntity("motor_ascensor", com.voltaje.ascensor.MotorAscensorBlockEntity::new)
            .validBlocks(VoltajeBlocks.MOTOR_ASCENSOR)
            .register();

    public static final BlockEntityEntry<com.voltaje.reactor.ReactorBlockEntity> REACTOR = Voltaje.REGISTRATE
            .blockEntity("reactor", com.voltaje.reactor.ReactorBlockEntity::new)
            .validBlocks(VoltajeBlocks.REACTOR_CONTROLADOR)
            .register();

    /** Carcasa y cristal del reactor: solo pasan el hidrógeno y la energía al controlador. */
    public static final BlockEntityEntry<com.voltaje.reactor.ReactorCarcasaBlockEntity> REACTOR_CARCASA = Voltaje.REGISTRATE
            .blockEntity("reactor_carcasa", com.voltaje.reactor.ReactorCarcasaBlockEntity::new)
            .validBlocks(VoltajeBlocks.REACTOR_CARCASA, VoltajeBlocks.REACTOR_CRISTAL)
            .register();

    public static final BlockEntityEntry<com.voltaje.invernadero.InvernaderoBlockEntity> INVERNADERO = Voltaje.REGISTRATE
            .blockEntity("invernadero", com.voltaje.invernadero.InvernaderoBlockEntity::new)
            .validBlocks(VoltajeBlocks.INVERNADERO)
            .register();

    public static final BlockEntityEntry<com.voltaje.reciclador.RecicladorBlockEntity> RECICLADOR = Voltaje.REGISTRATE
            .blockEntity("reciclador", com.voltaje.reciclador.RecicladorBlockEntity::new)
            .validBlocks(VoltajeBlocks.RECICLADOR)
            .register();

    public static final BlockEntityEntry<com.voltaje.escudo.EscudoBlockEntity> ESCUDO = Voltaje.REGISTRATE
            .blockEntity("escudo", com.voltaje.escudo.EscudoBlockEntity::new)
            .validBlocks(VoltajeBlocks.ESCUDO)
            .register();

    public static final BlockEntityEntry<com.voltaje.terminal.TerminalBlockEntity> TERMINAL = Voltaje.REGISTRATE
            .blockEntity("terminal", com.voltaje.terminal.TerminalBlockEntity::new)
            .validBlocks(VoltajeBlocks.TERMINAL)
            .register();

    // v0.12
    public static final BlockEntityEntry<com.voltaje.acero.HornoArcoBlockEntity> HORNO_ARCO = Voltaje.REGISTRATE
            .blockEntity("horno_arco", com.voltaje.acero.HornoArcoBlockEntity::new)
            .validBlocks(VoltajeBlocks.HORNO_ARCO)
            .register();

    public static final BlockEntityEntry<com.voltaje.congelador.CongeladorBlockEntity> CONGELADOR = Voltaje.REGISTRATE
            .blockEntity("congelador", com.voltaje.congelador.CongeladorBlockEntity::new)
            .validBlocks(VoltajeBlocks.CONGELADOR)
            .register();

    public static final BlockEntityEntry<com.voltaje.replicador.ReplicadorBlockEntity> REPLICADOR = Voltaje.REGISTRATE
            .blockEntity("replicador", com.voltaje.replicador.ReplicadorBlockEntity::new)
            .validBlocks(VoltajeBlocks.REPLICADOR)
            .register();

    public static final BlockEntityEntry<com.voltaje.interruptor.InterruptorBlockEntity> INTERRUPTOR = Voltaje.REGISTRATE
            .blockEntity("interruptor", com.voltaje.interruptor.InterruptorBlockEntity::new)
            .validBlocks(VoltajeBlocks.RELE, VoltajeBlocks.DISYUNTOR)
            .register();

    public static final BlockEntityEntry<com.voltaje.torreta.TorretaBlockEntity> TORRETA = Voltaje.REGISTRATE
            .blockEntity("torreta_laser", com.voltaje.torreta.TorretaBlockEntity::new)
            .validBlocks(VoltajeBlocks.TORRETA)
            .renderer(() -> com.voltaje.client.TorretaRenderer::new)
            .register();

    public static final BlockEntityEntry<com.voltaje.dron.PlataformaDronesBlockEntity> PLATAFORMA_DRONES = Voltaje.REGISTRATE
            .blockEntity("plataforma_drones", com.voltaje.dron.PlataformaDronesBlockEntity::new)
            .validBlocks(VoltajeBlocks.PLATAFORMA_DRONES)
            .register();

    @SuppressWarnings({ "unchecked", "rawtypes" })
    public static final BlockEntityEntry<com.voltaje.neon.NeonBlockEntity> NEON = Voltaje.REGISTRATE
            .blockEntity("neon", com.voltaje.neon.NeonBlockEntity::new)
            .validBlocks(VoltajeBlocks.NEON.values().toArray(new com.tterrag.registrate.util.nullness.NonNullSupplier[0]))
            .register();


    // v0.13
    public static final BlockEntityEntry<com.voltaje.torre.TorreBlockEntity> TORRE = Voltaje.REGISTRATE
            .blockEntity("torre_alta_tension", com.voltaje.torre.TorreBlockEntity::new)
            .validBlocks(VoltajeBlocks.TORRE)
            .renderer(() -> com.voltaje.client.TorreRenderer::new)
            .register();

    public static final BlockEntityEntry<com.voltaje.turbina.TurbinaBlockEntity> TURBINA = Voltaje.REGISTRATE
            .blockEntity("turbina_hidraulica", com.voltaje.turbina.TurbinaBlockEntity::new)
            .validBlocks(VoltajeBlocks.TURBINA)
            .register();

    public static final BlockEntityEntry<com.voltaje.solar.PanelAvanzadoBlockEntity> PANEL_AVANZADO = Voltaje.REGISTRATE
            .blockEntity("panel_solar_avanzado", com.voltaje.solar.PanelAvanzadoBlockEntity::new)
            .validBlocks(VoltajeBlocks.PANEL_AVANZADO, VoltajeBlocks.PANEL_GIGANTE)
            .register();

    public static final BlockEntityEntry<com.voltaje.clima.ClimaBlockEntity> CLIMA = Voltaje.REGISTRATE
            .blockEntity("controlador_clima", com.voltaje.clima.ClimaBlockEntity::new)
            .validBlocks(VoltajeBlocks.CLIMA)
            .register();

    public static final BlockEntityEntry<com.voltaje.alarma.SirenaBlockEntity> SIRENA = Voltaje.REGISTRATE
            .blockEntity("sirena", com.voltaje.alarma.SirenaBlockEntity::new)
            .validBlocks(VoltajeBlocks.SIRENA)
            .register();

    public static final BlockEntityEntry<com.voltaje.alarma.SensorBlockEntity> SENSOR = Voltaje.REGISTRATE
            .blockEntity("sensor_movimiento", com.voltaje.alarma.SensorBlockEntity::new)
            .validBlocks(VoltajeBlocks.SENSOR)
            .register();

    public static final BlockEntityEntry<com.voltaje.encantadora.EncantadoraBlockEntity> ENCANTADORA = Voltaje.REGISTRATE
            .blockEntity("encantadora", com.voltaje.encantadora.EncantadoraBlockEntity::new)
            .validBlocks(VoltajeBlocks.ENCANTADORA)
            .register();

    public static final BlockEntityEntry<com.voltaje.clonadora.ClonadoraBlockEntity> CLONADORA = Voltaje.REGISTRATE
            .blockEntity("clonadora", com.voltaje.clonadora.ClonadoraBlockEntity::new)
            .validBlocks(VoltajeBlocks.CLONADORA)
            .register();

    public static final BlockEntityEntry<com.voltaje.bio.FermentadorBlockEntity> FERMENTADOR = Voltaje.REGISTRATE
            .blockEntity("fermentador", com.voltaje.bio.FermentadorBlockEntity::new)
            .validBlocks(VoltajeBlocks.FERMENTADOR)
            .register();

    public static final BlockEntityEntry<com.voltaje.bio.GeneradorBioBlockEntity> GENERADOR_BIO = Voltaje.REGISTRATE
            .blockEntity("generador_biocombustible", com.voltaje.bio.GeneradorBioBlockEntity::new)
            .validBlocks(VoltajeBlocks.GENERADOR_BIO)
            .register();

    public static void register() {
    }
}
