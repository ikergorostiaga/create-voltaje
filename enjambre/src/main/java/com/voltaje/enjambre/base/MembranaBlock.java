package com.voltaje.enjambre.base;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** La membrana viva: un muro que se ve por dentro, para las ventanas y la cúpula. Dos juntas no enseñan la cara de en medio. */
public class MembranaBlock extends MuroBlock {

    public MembranaBlock(Properties p) {
        super(p);
    }

    @Override
    protected boolean skipRendering(BlockState st, BlockState otro, Direction d) {
        return otro.is(this) && otro.getValue(BROTE) == 3 && st.getValue(BROTE) == 3 || super.skipRendering(st, otro, d);
    }

    @Override
    protected VoxelShape getVisualShape(BlockState st, BlockGetter l, BlockPos q, CollisionContext c) {
        return Shapes.empty();
    }

    @Override
    protected float getShadeBrightness(BlockState st, BlockGetter l, BlockPos q) {
        return 1;
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState st, BlockGetter l, BlockPos q) {
        return true;
    }
}
