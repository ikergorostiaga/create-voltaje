package com.voltaje.heroe.base;

import com.voltaje.generador.BloqueConBE;
import com.voltaje.heroe.AparatoBlock;
import com.voltaje.heroe.HeroeBlockEntities;

import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

/** El pedestal con la estatua de un héroe. */
public class EstatuaBlock extends BloqueConBE<EstatuaBlockEntity> {

    public EstatuaBlock(Properties p) {
        super(p, EstatuaBlockEntity.class, () -> HeroeBlockEntities.ESTATUA.get(), Block.box(1, 0, 1, 15, 16, 15));
        registerDefaultState(defaultBlockState().setValue(AparatoBlock.FRENTE, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        super.createBlockStateDefinition(b);
        b.add(AparatoBlock.FRENTE);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext c) {
        return defaultBlockState().setValue(AparatoBlock.FRENTE, c.getHorizontalDirection().getOpposite());
    }

    @Override
    protected BlockState rotate(BlockState st, Rotation r) {
        return st.setValue(AparatoBlock.FRENTE, r.rotate(st.getValue(AparatoBlock.FRENTE)));
    }

    @Override
    protected BlockState mirror(BlockState st, Mirror m) {
        return rotate(st, m.getRotation(st.getValue(AparatoBlock.FRENTE)));
    }
}
