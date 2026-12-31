package com.voltaje.infeccion.foco;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Lo que crece encima de la biomasa sin más: las venas y otras cosas bajas. */
public class VenasBlock extends BushBlock {

    private final VoxelShape forma;

    public VenasBlock(Properties p, double alto) {
        super(p);
        forma = box(1, 0, 1, 15, alto, 15);
    }

    @Override
    protected MapCodec<? extends BushBlock> codec() {
        return simpleCodec(p -> new VenasBlock(p, 2));
    }

    @Override
    protected boolean mayPlaceOn(BlockState st, BlockGetter l, BlockPos p) {
        return st.isFaceSturdy(l, p, net.minecraft.core.Direction.UP);
    }

    @Override
    protected boolean canSurvive(BlockState st, LevelReader l, BlockPos p) {
        return mayPlaceOn(l.getBlockState(p.below()), l, p.below());
    }

    @Override
    protected VoxelShape getShape(BlockState st, BlockGetter l, BlockPos p, CollisionContext c) {
        return forma;
    }
}
