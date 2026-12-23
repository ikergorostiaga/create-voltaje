package com.voltaje.defensa.puente;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Lo que hace de pared cuando el puente está levantado. No se ve (lo dibuja el puente) y lo pone y lo quita él. */
public class HojaPuenteBlock extends Block {

    private static final VoxelShape[] FORMAS = { Block.box(0, 0, 0, 16, 16, 6), Block.box(10, 0, 0, 16, 16, 16), Block.box(0, 0, 10, 16, 16, 16), Block.box(0, 0, 0, 6, 16, 16) };

    public HojaPuenteBlock(Properties p) {
        super(p);
        registerDefaultState(defaultBlockState().setValue(PuenteBlock.FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(PuenteBlock.FACING);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return FORMAS[state.getValue(PuenteBlock.FACING).get2DDataValue()];
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide) {
            BlockPos p = pos;
            for (int i = 0; i < PuenteBlockEntity.LARGO && level.getBlockState(p).getBlock() instanceof HojaPuenteBlock; i++)
                p = p.below();
            PuenteBlockEntity m = PuenteBlock.maestro(level, p);
            if (m != null)
                m.usar(player);
            else
                level.removeBlock(pos, false);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
        return new ItemStack(com.voltaje.defensa.DefensaBlocks.PUENTE.get());
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation r) {
        return state.setValue(PuenteBlock.FACING, r.rotate(state.getValue(PuenteBlock.FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror m) {
        return state.rotate(m.getRotation(state.getValue(PuenteBlock.FACING)));
    }
}
