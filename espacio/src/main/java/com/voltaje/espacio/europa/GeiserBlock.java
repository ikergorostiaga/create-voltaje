package com.voltaje.espacio.europa;

import org.jetbrains.annotations.Nullable;

import com.voltaje.espacio.EspacioBlockEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Un géiser de Europa: cada medio minuto suelta un chorro de agua que se congela al momento y manda por los aires a quien esté encima. */
public class GeiserBlock extends Block implements EntityBlock {

    public GeiserBlock(Properties p) {
        super(p);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState st) {
        return new GeiserBlockEntity(EspacioBlockEntities.GEISER.get(), pos, st);
    }

    @Override
    @Nullable
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState st, BlockEntityType<T> tipo) {
        return (l, pos, s, be) -> {
            if (be instanceof GeiserBlockEntity g)
                g.tick();
        };
    }
}
