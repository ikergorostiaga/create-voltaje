package com.voltaje.cocina.sala;

import java.util.function.Consumer;
import java.util.function.Supplier;

import com.voltaje.cocina.AparatoBlock;
import com.voltaje.cocina.AparatoBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Una máquina con pantalla que suelta algo al romperse (la caja sus esmeraldas, y el robot cocinero el plato que tenga). */
public class CajaBlock<T extends AparatoBlockEntity> extends AparatoBlock<T> {

    private final Consumer<T> alRomper;

    public CajaBlock(Properties p, Class<T> clase, Supplier<BlockEntityType<? extends T>> tipo, VoxelShape forma, Consumer<T> alRomper) {
        super(p, clase, tipo, forma);
        this.alRomper = alRomper;
    }

    @Override
    protected void onRemove(BlockState st, Level l, BlockPos pos, BlockState nuevo, boolean mueve) {
        if (!st.is(nuevo.getBlock()) && getBlockEntityClass().isInstance(l.getBlockEntity(pos)))
            alRomper.accept(getBlockEntityClass().cast(l.getBlockEntity(pos)));
        super.onRemove(st, l, pos, nuevo, mueve);
    }
}
