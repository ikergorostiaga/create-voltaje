package com.voltaje.feria.puesto;

import com.voltaje.feria.AparatoBlock;
import com.voltaje.feria.FeriaBlockEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.Shapes;

/** El martillo de fuerza no tiene pantalla: se juega con el clic. */
public class MartilloBlock extends AparatoBlock<MartilloBlockEntity> {

    public MartilloBlock(Properties p) {
        super(p, MartilloBlockEntity.class, () -> FeriaBlockEntities.MARTILLO.get(), Shapes.or(Block.box(0, 0, 0, 16, 8, 16), Block.box(4, 8, 4, 12, 32, 12)));
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof MartilloBlockEntity m)
            m.tocar(player);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
