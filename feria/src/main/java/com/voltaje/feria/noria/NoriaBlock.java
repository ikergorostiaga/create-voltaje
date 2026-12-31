package com.voltaje.feria.noria;

import com.voltaje.feria.AparatoBlock;
import com.voltaje.feria.FeriaBlockEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** El cuadro de mandos de la noria. */
public class NoriaBlock extends AparatoBlock<NoriaBlockEntity> {

    public NoriaBlock(Properties p) {
        super(p, NoriaBlockEntity.class, () -> FeriaBlockEntities.NORIA.get(), Block.box(1, 0, 1, 15, 18, 15));
    }

    @Override
    public void onRemove(BlockState st, Level l, BlockPos pos, BlockState nuevo, boolean mueve) {
        if (!st.is(nuevo.getBlock()) && !l.isClientSide && l.getBlockEntity(pos) instanceof NoriaBlockEntity e)
            e.alRomper();
        super.onRemove(st, l, pos, nuevo, mueve);
    }
}
