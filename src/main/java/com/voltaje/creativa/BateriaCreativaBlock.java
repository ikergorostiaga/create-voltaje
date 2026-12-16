package com.voltaje.creativa;

import com.simibubi.create.foundation.block.IBE;
import com.voltaje.VoltajeBlockEntityTypes;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;

/** Batería creativa: energía infinita para probar cosas. Lo que le metes desaparece. */
public class BateriaCreativaBlock extends Block implements IBE<BateriaCreativaBlockEntity> {

    public BateriaCreativaBlock(Properties properties) {
        super(properties);
    }

    @Override
    public Class<BateriaCreativaBlockEntity> getBlockEntityClass() {
        return BateriaCreativaBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends BateriaCreativaBlockEntity> getBlockEntityType() {
        return VoltajeBlockEntityTypes.BATERIA_CREATIVA.get();
    }
}
