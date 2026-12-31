package com.voltaje.feria.puesto;

import com.voltaje.feria.AparatoBlock;
import com.voltaje.feria.FeriaBlockEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class AlgodonBlock extends AparatoBlock<AlgodonBlockEntity> {

    public AlgodonBlock(Properties p) {
        super(p, AlgodonBlockEntity.class, () -> FeriaBlockEntities.ALGODON.get(), Block.box(0, 0, 0, 16, 16, 16));
    }

    @Override
    public void onRemove(BlockState st, Level l, BlockPos pos, BlockState nuevo, boolean mueve) {
        if (!st.is(nuevo.getBlock()) && !l.isClientSide && l.getBlockEntity(pos) instanceof AlgodonBlockEntity e)
            e.alRomper();
        super.onRemove(st, l, pos, nuevo, mueve);
    }
}
