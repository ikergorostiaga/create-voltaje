package com.voltaje.motor;

import com.voltaje.VoltajeConfig;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** El motor potente: igual que el eléctrico, pero da 4 veces más fuerza (SU) y gasta más FE. */
public class MotorPotenteBlockEntity extends MotorElectricoBlockEntity {

    public MotorPotenteBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected int capacidad() {
        return VoltajeConfig.get(VoltajeConfig.MOTOR_POTENTE_CAPACITY);
    }

    @Override
    protected int maxEntrada() {
        return 40_000;
    }

    @Override
    protected int fePorRpm() {
        return VoltajeConfig.get(VoltajeConfig.MOTOR_POTENTE_FE_PER_RPM);
    }

    @Override
    protected String nombre() {
        return "Motor eléctrico potente";
    }
}
