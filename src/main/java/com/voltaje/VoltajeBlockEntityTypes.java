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
            .validBlocks(VoltajeBlocks.BATERIA)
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

    public static void register() {
    }
}
