package com.voltaje.feria.carrera;

import com.voltaje.feria.AparatoBlock;
import com.voltaje.feria.FeriaBlockEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** La torre de control de un circuito: el arco de meta cruza la pista por delante de ella. */
public class MetaBlock extends AparatoBlock<MetaBlockEntity> {

    public MetaBlock(Properties p) {
        super(p, MetaBlockEntity.class, () -> FeriaBlockEntities.META.get(), Block.box(1, 0, 1, 15, 18, 15));
    }

    @Override
    public void onRemove(BlockState st, Level l, BlockPos pos, BlockState nuevo, boolean mueve) {
        if (!st.is(nuevo.getBlock()) && !l.isClientSide && l.getBlockEntity(pos) instanceof MetaBlockEntity m)
            m.recoger();
        super.onRemove(st, l, pos, nuevo, mueve);
    }
}
