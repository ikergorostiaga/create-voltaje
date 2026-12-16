package com.voltaje.motor;

import com.voltaje.VoltajeBlockEntityTypes;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** Segundo nivel del motor eléctrico. */
public class MotorPotenteBlock extends MotorElectricoBlock {

    public MotorPotenteBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntityType<? extends MotorElectricoBlockEntity> getBlockEntityType() {
        return VoltajeBlockEntityTypes.MOTOR_POTENTE.get();
    }
}
