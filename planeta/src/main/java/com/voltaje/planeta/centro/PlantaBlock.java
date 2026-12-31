package com.voltaje.planeta.centro;

import com.mojang.serialization.MapCodec;
import com.voltaje.planeta.PlanetaBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Las plantas del bosque luminoso: agarran en el musgo de luz, en la roca del manto y en la tierra de arriba. */
public class PlantaBlock extends BushBlock {

    public static final MapCodec<PlantaBlock> CODEC = simpleCodec(PlantaBlock::new);
    private static final VoxelShape FORMA = box(2, 0, 2, 14, 13, 14);

    public PlantaBlock(Properties p) {
        super(p);
    }

    @Override
    protected MapCodec<? extends BushBlock> codec() {
        return CODEC;
    }

    @Override
    protected boolean mayPlaceOn(BlockState st, BlockGetter l, BlockPos p) {
        return st.is(PlanetaBlocks.MUSGO.get()) || st.is(PlanetaBlocks.ROCA.get()) || st.is(BlockTags.DIRT);
    }

    @Override
    protected VoxelShape getShape(BlockState st, BlockGetter l, BlockPos p, CollisionContext ctx) {
        return FORMA;
    }
}
