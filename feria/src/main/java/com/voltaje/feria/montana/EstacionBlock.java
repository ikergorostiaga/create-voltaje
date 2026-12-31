package com.voltaje.feria.montana;

import com.voltaje.feria.AparatoBlock;
import com.voltaje.feria.FeriaBlockEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** El puesto de mando de la montaña rusa: la estación y la vía salen por detrás. */
public class EstacionBlock extends AparatoBlock<EstacionBlockEntity> {

    public EstacionBlock(Properties p) {
        super(p, EstacionBlockEntity.class, () -> FeriaBlockEntities.ESTACION.get(), Block.box(1, 0, 1, 15, 18, 15));
    }

    @Override
    public void onRemove(BlockState st, Level l, BlockPos pos, BlockState nuevo, boolean mueve) {
        if (!st.is(nuevo.getBlock()) && !l.isClientSide && l.getBlockEntity(pos) instanceof EstacionBlockEntity e)
            e.alRomper();
        super.onRemove(st, l, pos, nuevo, mueve);
    }
}
