package com.voltaje.feria.puesto;

import com.mojang.serialization.MapCodec;
import com.voltaje.feria.FeriaRegistro;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Un peluche: se pone de adorno, y si lo aprietas pita. */
public class PelucheBlock extends HorizontalDirectionalBlock {

    public static final MapCodec<PelucheBlock> CODEC = simpleCodec(PelucheBlock::new);
    private static final VoxelShape FORMA = box(3, 0, 3, 13, 13, 13);

    public PelucheBlock(Properties p) {
        super(p);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext c) {
        return defaultBlockState().setValue(FACING, c.getHorizontalDirection().getOpposite());
    }

    @Override
    protected VoxelShape getShape(BlockState st, BlockGetter l, BlockPos p, CollisionContext c) {
        return FORMA;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState st, Level l, BlockPos p, Player j, BlockHitResult h) {
        l.playSound(j, p, FeriaRegistro.SON_PELUCHE.get(), SoundSource.BLOCKS, 1, 0.8f + l.random.nextFloat() * 0.5f);
        if (l.isClientSide)
            l.addParticle(ParticleTypes.HEART, p.getX() + 0.5, p.getY() + 1, p.getZ() + 0.5, 0, 0.1, 0);
        return InteractionResult.sidedSuccess(l.isClientSide);
    }
}
