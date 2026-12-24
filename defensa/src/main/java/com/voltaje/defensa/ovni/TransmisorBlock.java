package com.voltaje.defensa.ovni;

import java.util.function.Supplier;

import com.voltaje.defensa.BloqueDefensa;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Ver {@link TransmisorBlockEntity}. */
public class TransmisorBlock extends BloqueDefensa<TransmisorBlockEntity> {

    public TransmisorBlock(Properties p, Supplier<BlockEntityType<? extends TransmisorBlockEntity>> tipo) {
        super(p, TransmisorBlockEntity.class, tipo, Block.box(1, 0, 1, 15, 14, 15));
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos desde, boolean movido) {
        super.neighborChanged(state, level, pos, block, desde, movido);
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof TransmisorBlockEntity t)
            t.mirarRedstone();
    }
}
