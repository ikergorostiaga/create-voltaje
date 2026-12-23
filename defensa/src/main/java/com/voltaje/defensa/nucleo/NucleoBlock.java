package com.voltaje.defensa.nucleo;

import java.util.function.Supplier;

import com.voltaje.defensa.BloqueDefensa;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** El núcleo de la base. Un pulso de redstone también empieza una oleada. */
public class NucleoBlock extends BloqueDefensa<NucleoBlockEntity> {

    public NucleoBlock(Properties properties, Supplier<BlockEntityType<? extends NucleoBlockEntity>> tipo) {
        super(properties, NucleoBlockEntity.class, tipo, Block.box(1, 0, 1, 15, 16, 15));
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block vecino, BlockPos de, boolean movido) {
        super.neighborChanged(state, level, pos, vecino, de, movido);
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof NucleoBlockEntity n)
            n.redstone(level.hasNeighborSignal(pos));
    }
}
