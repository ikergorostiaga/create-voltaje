package com.voltaje.iman;

import com.simibubi.create.foundation.block.IBE;
import com.voltaje.VoltajeBlockEntityTypes;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Electroimán: con energía, atrae los objetos sueltos que haya cerca y los mete en el cofre
 * (o cualquier inventario) que tenga pegado. Con redstone se apaga.
 */
public class ElectroimanBlock extends Block implements IBE<ElectroimanBlockEntity> {

    public ElectroimanBlock(Properties properties) {
        super(properties);
    }

    @Override
    public Class<ElectroimanBlockEntity> getBlockEntityClass() {
        return ElectroimanBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends ElectroimanBlockEntity> getBlockEntityType() {
        return VoltajeBlockEntityTypes.ELECTROIMAN.get();
    }
}
