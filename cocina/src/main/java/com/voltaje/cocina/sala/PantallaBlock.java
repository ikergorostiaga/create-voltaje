package com.voltaje.cocina.sala;

import com.simibubi.create.foundation.block.IBE;
import com.voltaje.cocina.CocinaBlockEntities;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** La pantalla de pedidos, colgada en la pared de la cocina. */
public class PantallaBlock extends MuebleBlock implements IBE<PantallaBlockEntity> {

    public PantallaBlock(Properties p) {
        super(p, true, 0, 2, 13, 16, 16, 16);
    }

    @Override
    public Class<PantallaBlockEntity> getBlockEntityClass() {
        return PantallaBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends PantallaBlockEntity> getBlockEntityType() {
        return CocinaBlockEntities.PANTALLA.get();
    }
}
