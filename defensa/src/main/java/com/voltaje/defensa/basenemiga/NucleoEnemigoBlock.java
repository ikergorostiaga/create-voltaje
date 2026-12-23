package com.voltaje.defensa.basenemiga;

import java.util.function.Supplier;

import com.voltaje.defensa.BloqueDefensa;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** El núcleo de una base enemiga. No se puede romper hasta que es tuyo (la propiedad ACTIVA): entonces se pica como un bloque normal. */
public class NucleoEnemigoBlock extends BloqueDefensa<NucleoEnemigoBlockEntity> {

    private static final VoxelShape FORMA = Shapes.or(Block.box(0, 0, 0, 16, 5, 16), Block.box(3, 5, 3, 13, 16, 13));

    public NucleoEnemigoBlock(Properties p, Supplier<BlockEntityType<? extends NucleoEnemigoBlockEntity>> tipo) {
        super(p, NucleoEnemigoBlockEntity.class, tipo, FORMA);
    }

    @Override
    protected float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
        return state.getValue(ACTIVA) ? super.getDestroyProgress(state, player, level, pos) : 0;
    }
}
