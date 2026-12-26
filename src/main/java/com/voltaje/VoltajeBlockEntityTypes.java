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

    // v0.14
    public static final BlockEntityEntry<com.voltaje.bateriagigante.BateriaGiganteBlockEntity> BATERIA_GIGANTE = Voltaje.REGISTRATE
            .blockEntity("bateria_gigante", com.voltaje.bateriagigante.BateriaGiganteBlockEntity::new)
            .validBlocks(VoltajeBlocks.BATERIA_GIGANTE)
            .register();

    public static final BlockEntityEntry<com.voltaje.bateriagigante.PuertoBateriaBlockEntity> PUERTO_BATERIA = Voltaje.REGISTRATE
            .blockEntity("bateria_gigante_puerto", com.voltaje.bateriagigante.PuertoBateriaBlockEntity::new)
            .validBlocks(VoltajeBlocks.BATERIA_GIGANTE_PUERTO)
            .register();

    public static final BlockEntityEntry<com.voltaje.helio.ReceptorSolarBlockEntity> RECEPTOR_SOLAR = Voltaje.REGISTRATE
            .blockEntity("receptor_solar", com.voltaje.helio.ReceptorSolarBlockEntity::new)
            .validBlocks(VoltajeBlocks.RECEPTOR_SOLAR)
            .register();

    public static final BlockEntityEntry<com.voltaje.helio.HeliostatoBlockEntity> HELIOSTATO = Voltaje.REGISTRATE
            .blockEntity("heliostato", com.voltaje.helio.HeliostatoBlockEntity::new)
            .validBlocks(VoltajeBlocks.HELIOSTATO)
            .renderer(() -> com.voltaje.client.HeliostatoRenderer::new)
            .register();

    public static final BlockEntityEntry<com.voltaje.aero.GondolaBlockEntity> GONDOLA = Voltaje.REGISTRATE
            .blockEntity("gondola_aerogenerador", com.voltaje.aero.GondolaBlockEntity::new)
            .validBlocks(VoltajeBlocks.GONDOLA)
            .renderer(() -> com.voltaje.client.GondolaRenderer::new)
            .register();

    public static final BlockEntityEntry<com.voltaje.presa.PresaBlockEntity> PRESA = Voltaje.REGISTRATE
            .blockEntity("controlador_presa", com.voltaje.presa.PresaBlockEntity::new)
            .validBlocks(VoltajeBlocks.PRESA)
            .register();

    public static final BlockEntityEntry<com.voltaje.fundicion.FundicionBlockEntity> FUNDICION = Voltaje.REGISTRATE
            .blockEntity("fundicion", com.voltaje.fundicion.FundicionBlockEntity::new)
            .validBlocks(VoltajeBlocks.FUNDICION)
            .register();

    public static final BlockEntityEntry<com.voltaje.multibloque.PiezaBlockEntity> PIEZA = Voltaje.REGISTRATE
            .blockEntity("pieza_multibloque", com.voltaje.multibloque.PiezaBlockEntity::new)
            .validBlocks(VoltajeBlocks.CARCASA_FUNDICION, VoltajeBlocks.CARCASA_FISION, VoltajeBlocks.SUELO_PLATAFORMA)
            .register();

    public static final BlockEntityEntry<com.voltaje.fundicion.MesaColadaBlockEntity> MESA_COLADA = Voltaje.REGISTRATE
            .blockEntity("mesa_colada", com.voltaje.fundicion.MesaColadaBlockEntity::new)
            .validBlocks(VoltajeBlocks.MESA_COLADA)
            .renderer(() -> com.voltaje.client.MesaColadaRenderer::new)
            .register();

    public static final BlockEntityEntry<com.voltaje.particulas.AceleradorParticulasBlockEntity> ACELERADOR_PARTICULAS = Voltaje.REGISTRATE
            .blockEntity("inyector_acelerador", com.voltaje.particulas.AceleradorParticulasBlockEntity::new)
            .validBlocks(VoltajeBlocks.INYECTOR)
            .renderer(() -> com.voltaje.client.AceleradorRenderer::new)
            .register();

    public static final BlockEntityEntry<com.voltaje.teslagigante.TeslaGiganteBlockEntity> TESLA_GIGANTE = Voltaje.REGISTRATE
            .blockEntity("bobina_tesla_gigante", com.voltaje.teslagigante.TeslaGiganteBlockEntity::new)
            .validBlocks(VoltajeBlocks.TESLA_GIGANTE)
            .renderer(() -> com.voltaje.client.TeslaGiganteRenderer::new)
            .register();

    public static final BlockEntityEntry<com.voltaje.cupula.CupulaBlockEntity> CUPULA = Voltaje.REGISTRATE
            .blockEntity("generador_cupula", com.voltaje.cupula.CupulaBlockEntity::new)
            .validBlocks(VoltajeBlocks.CUPULA)
            .renderer(() -> com.voltaje.client.CupulaRenderer::new)
            .register();

    public static final BlockEntityEntry<com.voltaje.petroleo.BombaPetroleoBlockEntity> BOMBA_PETROLEO = Voltaje.REGISTRATE
            .blockEntity("bomba_petroleo", com.voltaje.petroleo.BombaPetroleoBlockEntity::new)
            .validBlocks(VoltajeBlocks.BOMBA_PETROLEO)
            .renderer(() -> com.voltaje.client.BombaPetroleoRenderer::new)
            .register();

    public static final BlockEntityEntry<com.voltaje.petroleo.DestilacionBlockEntity> DESTILACION = Voltaje.REGISTRATE
            .blockEntity("torre_destilacion", com.voltaje.petroleo.DestilacionBlockEntity::new)
            .validBlocks(VoltajeBlocks.DESTILACION)
            .register();

    public static final BlockEntityEntry<com.voltaje.petroleo.GeneradorGasolinaBlockEntity> GENERADOR_GASOLINA = Voltaje.REGISTRATE
            .blockEntity("generador_gasolina", com.voltaje.petroleo.GeneradorGasolinaBlockEntity::new)
            .validBlocks(VoltajeBlocks.GENERADOR_GASOLINA)
            .register();

    public static final BlockEntityEntry<com.voltaje.proyector.ProyectorBlockEntity> PROYECTOR = Voltaje.REGISTRATE
            .blockEntity("proyector_planos", com.voltaje.proyector.ProyectorBlockEntity::new)
            .validBlocks(VoltajeBlocks.PROYECTOR)
            .renderer(() -> com.voltaje.client.ProyectorRenderer::new)
            .register();

    // ------------------------------------------------------------------ v0.15
    public static final BlockEntityEntry<com.voltaje.fision.ReactorFisionBlockEntity> REACTOR_FISION = Voltaje.REGISTRATE
            .blockEntity("reactor_fision", com.voltaje.fision.ReactorFisionBlockEntity::new)
            .validBlocks(VoltajeBlocks.REACTOR_FISION)
            .register();

    public static final BlockEntityEntry<com.voltaje.cohete.PlataformaBlockEntity> PLATAFORMA = Voltaje.REGISTRATE
            .blockEntity("plataforma_lanzamiento", com.voltaje.cohete.PlataformaBlockEntity::new)
            .validBlocks(VoltajeBlocks.PLATAFORMA)
            .renderer(() -> com.voltaje.client.PlataformaRenderer::new)
            .register();

    public static final BlockEntityEntry<com.voltaje.cohete.AntenaSateliteBlockEntity> ANTENA_SATELITE = Voltaje.REGISTRATE
            .blockEntity("antena_satelite", com.voltaje.cohete.AntenaSateliteBlockEntity::new)
            .validBlocks(VoltajeBlocks.ANTENA_SATELITE)
            .register();

    public static final BlockEntityEntry<com.voltaje.vehiculo.PosteCargaBlockEntity> POSTE_CARGA = Voltaje.REGISTRATE
            .blockEntity("poste_carga", com.voltaje.vehiculo.PosteCargaBlockEntity::new)
            .validBlocks(VoltajeBlocks.POSTE_CARGA)
            .register();

    public static final BlockEntityEntry<com.voltaje.impresora.ImpresoraBlockEntity> IMPRESORA = Voltaje.REGISTRATE
            .blockEntity("impresora_3d", com.voltaje.impresora.ImpresoraBlockEntity::new)
            .validBlocks(VoltajeBlocks.IMPRESORA)
            .register();

    public static final BlockEntityEntry<com.voltaje.minero.SuperordenadorBlockEntity> SUPERORDENADOR = Voltaje.REGISTRATE
            .blockEntity("superordenador", com.voltaje.minero.SuperordenadorBlockEntity::new)
            .validBlocks(VoltajeBlocks.SUPERORDENADOR)
            .register();

    public static final BlockEntityEntry<com.voltaje.logica.LogicaBlockEntity> LOGICA = Voltaje.REGISTRATE
            .blockEntity("controlador_logico", com.voltaje.logica.LogicaBlockEntity::new)
            .validBlocks(VoltajeBlocks.CONTROLADOR_LOGICO)
            .register();

    // ------------------------------------------------------------------ v0.16
    public static final BlockEntityEntry<com.voltaje.red.TerminalRedBlockEntity> TERMINAL_RED = Voltaje.REGISTRATE
            .blockEntity("terminal_red", com.voltaje.red.TerminalRedBlockEntity::new)
            .validBlocks(VoltajeBlocks.TERMINAL_RED)
            .register();

    public static final BlockEntityEntry<com.voltaje.reparador.ReparadorBlockEntity> REPARADOR = Voltaje.REGISTRATE
            .blockEntity("reparador", com.voltaje.reparador.ReparadorBlockEntity::new)
            .validBlocks(VoltajeBlocks.REPARADOR)
            .register();

    public static final BlockEntityEntry<com.voltaje.xp.BancoXpBlockEntity> BANCO_XP = Voltaje.REGISTRATE
            .blockEntity("banco_experiencia", com.voltaje.xp.BancoXpBlockEntity::new)
            .validBlocks(VoltajeBlocks.BANCO_XP)
            .register();

    public static final BlockEntityEntry<com.voltaje.aspiradora.AspiradoraBlockEntity> ASPIRADORA = Voltaje.REGISTRATE
            .blockEntity("aspiradora", com.voltaje.aspiradora.AspiradoraBlockEntity::new)
            .validBlocks(VoltajeBlocks.ASPIRADORA)
            .register();

    public static final BlockEntityEntry<com.voltaje.genbloques.GeneradorBloquesBlockEntity> GENERADOR_BLOQUES = Voltaje.REGISTRATE
            .blockEntity("generador_bloques", com.voltaje.genbloques.GeneradorBloquesBlockEntity::new)
            .validBlocks(VoltajeBlocks.GENERADOR_BLOQUES)
            .register();

    public static final BlockEntityEntry<com.voltaje.alquimista.AlquimistaBlockEntity> ALQUIMISTA = Voltaje.REGISTRATE
            .blockEntity("alquimista", com.voltaje.alquimista.AlquimistaBlockEntity::new)
            .validBlocks(VoltajeBlocks.ALQUIMISTA)
            .register();

    public static final BlockEntityEntry<com.voltaje.inhibidor.InhibidorBlockEntity> INHIBIDOR = Voltaje.REGISTRATE
            .blockEntity("inhibidor_explosiones", com.voltaje.inhibidor.InhibidorBlockEntity::new)
            .validBlocks(VoltajeBlocks.INHIBIDOR)
            .register();

    public static final BlockEntityEntry<com.voltaje.tumba.TumbaBlockEntity> TUMBA = Voltaje.REGISTRATE
            .blockEntity("tumba", com.voltaje.tumba.TumbaBlockEntity::new)
            .validBlocks(VoltajeBlocks.TUMBA)
            .register();

    // ------------------------------------------------------------------ v0.17
    public static final BlockEntityEntry<com.voltaje.pescador.PescadorBlockEntity> PESCADOR = Voltaje.REGISTRATE
            .blockEntity("pescador", com.voltaje.pescador.PescadorBlockEntity::new)
            .validBlocks(VoltajeBlocks.PESCADOR)
            .register();

    public static final BlockEntityEntry<com.voltaje.desencantador.DesencantadorBlockEntity> DESENCANTADOR = Voltaje.REGISTRATE
            .blockEntity("desencantador", com.voltaje.desencantador.DesencantadorBlockEntity::new)
            .validBlocks(VoltajeBlocks.DESENCANTADOR)
            .register();

    public static final BlockEntityEntry<com.voltaje.comerciante.ComercianteBlockEntity> COMERCIANTE = Voltaje.REGISTRATE
            .blockEntity("comerciante", com.voltaje.comerciante.ComercianteBlockEntity::new)
            .validBlocks(VoltajeBlocks.COMERCIANTE)
            .register();

    public static final BlockEntityEntry<com.voltaje.iluminador.IluminadorBlockEntity> ILUMINADOR = Voltaje.REGISTRATE
            .blockEntity("iluminador", com.voltaje.iluminador.IluminadorBlockEntity::new)
            .validBlocks(VoltajeBlocks.ILUMINADOR)
            .register();

    public static final BlockEntityEntry<com.voltaje.red.PuertoRedBlockEntity> IMPORTADOR_RED = Voltaje.REGISTRATE
            .blockEntity("importador_red", com.voltaje.red.PuertoRedBlockEntity::new)
            .validBlocks(VoltajeBlocks.IMPORTADOR_RED)
            .register();

    public static final BlockEntityEntry<com.voltaje.red.PuertoRedBlockEntity> EXPORTADOR_RED = Voltaje.REGISTRATE
            .blockEntity("exportador_red", com.voltaje.red.PuertoRedBlockEntity::new)
            .validBlocks(VoltajeBlocks.EXPORTADOR_RED)
            .register();

    public static final BlockEntityEntry<com.voltaje.seguridad.CajaFuerteBlockEntity> CAJA_FUERTE = Voltaje.REGISTRATE
            .blockEntity("caja_fuerte", com.voltaje.seguridad.CajaFuerteBlockEntity::new)
            .validBlocks(VoltajeBlocks.CAJA_FUERTE)
            .register();

    public static final BlockEntityEntry<com.voltaje.seguridad.PuertaCodigoBlockEntity> PUERTA_CODIGO = Voltaje.REGISTRATE
            .blockEntity("puerta_codigo", com.voltaje.seguridad.PuertaCodigoBlockEntity::new)
            .validBlocks(VoltajeBlocks.PUERTA_CODIGO)
            .register();

    public static final BlockEntityEntry<com.voltaje.holograma.HologramaBlockEntity> HOLOGRAMA = Voltaje.REGISTRATE
            .blockEntity("mesa_holografica", com.voltaje.holograma.HologramaBlockEntity::new)
            .validBlocks(VoltajeBlocks.MESA_HOLOGRAFICA)
            .renderer(() -> com.voltaje.client.HologramaRenderer::new)
            .register();

    // ------------------------------------------------------------------ v0.18
    public static final BlockEntityEntry<com.voltaje.yunque.YunqueBlockEntity> YUNQUE_ELECTRICO = Voltaje.REGISTRATE
            .blockEntity("yunque_electrico", com.voltaje.yunque.YunqueBlockEntity::new)
            .validBlocks(VoltajeBlocks.YUNQUE_ELECTRICO)
            .register();

    public static final BlockEntityEntry<com.voltaje.apicultor.ApicultorBlockEntity> APICULTOR = Voltaje.REGISTRATE
            .blockEntity("apicultor", com.voltaje.apicultor.ApicultorBlockEntity::new)
            .validBlocks(VoltajeBlocks.APICULTOR)
            .register();

    public static final BlockEntityEntry<com.voltaje.hormigonera.HormigoneraBlockEntity> HORMIGONERA = Voltaje.REGISTRATE
            .blockEntity("hormigonera", com.voltaje.hormigonera.HormigoneraBlockEntity::new)
            .validBlocks(VoltajeBlocks.HORMIGONERA)
            .register();

    public static final BlockEntityEntry<com.voltaje.compactador.CompactadorBlockEntity> COMPACTADOR = Voltaje.REGISTRATE
            .blockEntity("compactador", com.voltaje.compactador.CompactadorBlockEntity::new)
            .validBlocks(VoltajeBlocks.COMPACTADOR)
            .register();

    public static final BlockEntityEntry<com.voltaje.amatista.CultivadorAmatistaBlockEntity> CULTIVADOR_AMATISTA = Voltaje.REGISTRATE
            .blockEntity("cultivador_amatista", com.voltaje.amatista.CultivadorAmatistaBlockEntity::new)
            .validBlocks(VoltajeBlocks.CULTIVADOR_AMATISTA)
            .register();

    // ------------------------------------------------------------------ v0.19
    public static final BlockEntityEntry<com.voltaje.procesado.VentiladorElectricoBlockEntity> VENTILADOR_ELECTRICO = Voltaje.REGISTRATE
            .blockEntity("ventilador_electrico", com.voltaje.procesado.VentiladorElectricoBlockEntity::new)
            .validBlocks(VoltajeBlocks.VENTILADOR_ELECTRICO)
            .register();

    public static final BlockEntityEntry<com.voltaje.procesado.PrensaElectricaBlockEntity> PRENSA_ELECTRICA = Voltaje.REGISTRATE
            .blockEntity("prensa_electrica", com.voltaje.procesado.PrensaElectricaBlockEntity::new)
            .validBlocks(VoltajeBlocks.PRENSA_ELECTRICA)
            .register();

    public static final BlockEntityEntry<com.voltaje.procesado.MezcladoraElectricaBlockEntity> MEZCLADORA_ELECTRICA = Voltaje.REGISTRATE
            .blockEntity("mezcladora_electrica", com.voltaje.procesado.MezcladoraElectricaBlockEntity::new)
            .validBlocks(VoltajeBlocks.MEZCLADORA_ELECTRICA)
            .register();

    public static final BlockEntityEntry<com.voltaje.automata.PapeleraBlockEntity> PAPELERA_ELECTRICA = Voltaje.REGISTRATE
            .blockEntity("papelera_electrica", com.voltaje.automata.PapeleraBlockEntity::new)
            .validBlocks(VoltajeBlocks.PAPELERA_ELECTRICA)
            .register();

    public static final BlockEntityEntry<com.voltaje.automata.RompedorBlockEntity> ROMPEDOR = Voltaje.REGISTRATE
            .blockEntity("rompedor_bloques", com.voltaje.automata.RompedorBlockEntity::new)
            .validBlocks(VoltajeBlocks.ROMPEDOR)
            .register();

    public static final BlockEntityEntry<com.voltaje.automata.ColocadorBlockEntity> COLOCADOR = Voltaje.REGISTRATE
            .blockEntity("colocador_bloques", com.voltaje.automata.ColocadorBlockEntity::new)
            .validBlocks(VoltajeBlocks.COLOCADOR)
            .register();

    public static final BlockEntityEntry<com.voltaje.accion.AccionBlockEntity> ACCION = Voltaje.REGISTRATE
            .blockEntity("accion", com.voltaje.accion.AccionBlockEntity::new)
            .validBlocks(VoltajeBlocks.TRAMPOLIN, VoltajeBlocks.PISTA)
            .register();

    public static final BlockEntityEntry<com.voltaje.pantalla.PantallaLedBlockEntity> PANTALLA_LED = Voltaje.REGISTRATE
            .blockEntity("pantalla_led", com.voltaje.pantalla.PantallaLedBlockEntity::new)
            .validBlocks(VoltajeBlocks.PANTALLA_LED)
            .renderer(() -> com.voltaje.client.PantallaLedRenderer::new)
            .register();

    public static final BlockEntityEntry<com.voltaje.foco.FocoBlockEntity> FOCO = Voltaje.REGISTRATE
            .blockEntity("foco", com.voltaje.foco.FocoBlockEntity::new)
            .validBlocks(VoltajeBlocks.FOCO)
            .renderer(() -> com.voltaje.client.FocoRenderer::new)
            .register();

    // v0.20
    public static final BlockEntityEntry<com.voltaje.viaje.EstacionTuboBlockEntity> ESTACION_TUBO = Voltaje.REGISTRATE
            .blockEntity("estacion_tubo", com.voltaje.viaje.EstacionTuboBlockEntity::new)
            .validBlocks(VoltajeBlocks.ESTACION_TUBO)
            .renderer(() -> com.voltaje.client.EstacionRenderer::new)
            .register();

    public static final BlockEntityEntry<com.voltaje.mueble.NeveraBlockEntity> NEVERA = Voltaje.REGISTRATE
            .blockEntity("nevera", com.voltaje.mueble.NeveraBlockEntity::new)
            .validBlocks(VoltajeBlocks.NEVERA)
            .renderer(() -> com.voltaje.client.NeveraRenderer::new)
            .register();

    public static final BlockEntityEntry<com.voltaje.recreativa.RecreativaBlockEntity> RECREATIVA = Voltaje.REGISTRATE
            .blockEntity("maquina_recreativa", com.voltaje.recreativa.RecreativaBlockEntity::new)
            .validBlocks(VoltajeBlocks.RECREATIVA)
            .renderer(() -> com.voltaje.client.RecreativaRenderer::new)
            .register();

    public static final BlockEntityEntry<com.voltaje.mueble.TeleBlockEntity> TELE = Voltaje.REGISTRATE
            .blockEntity("tele", com.voltaje.mueble.TeleBlockEntity::new)
            .validBlocks(VoltajeBlocks.TELE)
            .renderer(() -> com.voltaje.client.TeleRenderer::new)
            .register();

    public static final BlockEntityEntry<com.voltaje.mueble.EquipoSonidoBlockEntity> EQUIPO_SONIDO = Voltaje.REGISTRATE
            .blockEntity("equipo_sonido", com.voltaje.mueble.EquipoSonidoBlockEntity::new)
            .validBlocks(VoltajeBlocks.EQUIPO_SONIDO)
            .renderer(() -> com.voltaje.client.EquipoSonidoRenderer::new)
            .register();

    public static final BlockEntityEntry<com.voltaje.mueble.AltavozBlockEntity> ALTAVOZ = Voltaje.REGISTRATE
            .blockEntity("altavoz", com.voltaje.mueble.AltavozBlockEntity::new)
            .validBlocks(VoltajeBlocks.ALTAVOZ)
            .renderer(() -> com.voltaje.client.AltavozRenderer::new)
            .register();

    // v0.22
    public static final BlockEntityEntry<com.voltaje.obra.ConstructoraBlockEntity> BASE_CONSTRUCTORA = Voltaje.REGISTRATE
            .blockEntity("base_constructora", com.voltaje.obra.ConstructoraBlockEntity::new)
            .validBlocks(VoltajeBlocks.BASE_CONSTRUCTORA)
            .renderer(() -> com.voltaje.client.ConstructoraRenderer::new)
            .register();

    public static final BlockEntityEntry<com.voltaje.gigante.PiezaBlockEntity> PIEZA_GIGANTE = Voltaje.REGISTRATE
            .blockEntity("pieza_gigante", com.voltaje.gigante.PiezaBlockEntity::new)
            .validBlocks(VoltajeBlocks.PIEZA_GIGANTE)
            .register();

    // v0.23
    public static final BlockEntityEntry<com.voltaje.genetica.LaboratorioBlockEntity> LABORATORIO_GENETICO = Voltaje.REGISTRATE
            .blockEntity("laboratorio_genetico", com.voltaje.genetica.LaboratorioBlockEntity::new)
            .validBlocks(VoltajeBlocks.LABORATORIO_GENETICO)
            .renderer(() -> com.voltaje.client.LaboratorioRenderer::new)
            .register();

    public static final BlockEntityEntry<com.voltaje.central.BarreraLaserBlockEntity> BARRERA_LASER = Voltaje.REGISTRATE
            .blockEntity("barrera_laser", com.voltaje.central.BarreraLaserBlockEntity::new)
            .validBlocks(VoltajeBlocks.BARRERA_LASER)
            .renderer(() -> com.voltaje.client.BarreraLaserRenderer::new)
            .register();
    public static final BlockEntityEntry<com.voltaje.central.LuzEmergenciaBlockEntity> LUZ_EMERGENCIA = Voltaje.REGISTRATE
            .blockEntity("luz_emergencia", com.voltaje.central.LuzEmergenciaBlockEntity::new)
            .validBlocks(VoltajeBlocks.LUZ_EMERGENCIA)
            .renderer(() -> com.voltaje.client.LuzEmergenciaRenderer::new)
            .register();
    public static final BlockEntityEntry<com.voltaje.central.ConsolaCentralBlockEntity> CONSOLA_CENTRAL = Voltaje.REGISTRATE
            .blockEntity("consola_central", com.voltaje.central.ConsolaCentralBlockEntity::new)
            .validBlocks(VoltajeBlocks.CONSOLA_CENTRAL)
            .register();

    public static void register() {
    }
}
