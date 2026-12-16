package com.voltaje;

import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.OrientedRotatingVisual;
import com.tterrag.registrate.util.entry.BlockEntityEntry;
import com.voltaje.bateria.BateriaBlockEntity;
import com.voltaje.calentador.CalentadorBlockEntity;
import com.voltaje.horno.HornoBlockEntity;
import com.voltaje.medidor.MedidorBlockEntity;
import com.voltaje.tesla.TeslaBlockEntity;
import com.voltaje.client.EjeGiratorioRenderer;
import com.voltaje.dinamo.DinamoBlockEntity;
import com.voltaje.motor.MotorElectricoBlockEntity;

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

    public static void register() {
    }
}
