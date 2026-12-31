package com.voltaje.cromo.ciudad.bloque;

import com.mojang.serialization.MapCodec;
import com.voltaje.cromo.CromoRegistro;
import com.voltaje.cromo.ciudad.CiudadItems;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** La máquina de refrescos: un crédito, una Volta-Cola. Mide dos bloques de alto. */
public class MaquinaBebidasBlock extends HorizontalDirectionalBlock {

    public static final MapCodec<MaquinaBebidasBlock> CODEC = simpleCodec(MaquinaBebidasBlock::new);
    private static final VoxelShape FORMA = Block.box(0.5, 0, 0.5, 15.5, 31, 15.5);

    public MaquinaBebidasBlock(Properties p) {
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
    protected boolean canSurvive(BlockState st, LevelReader level, BlockPos pos) {
        return level.getBlockState(pos.above()).canBeReplaced();
    }

    @Override
    protected VoxelShape getShape(BlockState st, BlockGetter level, BlockPos pos, CollisionContext c) {
        return FORMA;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState st, Level level, BlockPos pos, Player p, BlockHitResult hit) {
        if (level.isClientSide)
            return InteractionResult.SUCCESS;
        if (!CiudadItems.pagar(p, 1)) {
            p.displayClientMessage(Component.literal("Cuesta un crédito. En un cajero te cambian esmeraldas").withStyle(ChatFormatting.GOLD), true);
            return InteractionResult.CONSUME;
        }
        Direction d = st.getValue(FACING);
        ItemEntity e = new ItemEntity(level, pos.getX() + 0.5 + d.getStepX() * 0.65, pos.getY() + 0.35, pos.getZ() + 0.5 + d.getStepZ() * 0.65, CiudadItems.REFRESCO.asStack());
        e.setDeltaMovement(d.getStepX() * 0.12, 0.1, d.getStepZ() * 0.12);
        level.addFreshEntity(e);
        level.playSound(null, pos, CromoRegistro.SON_LATA.get(), SoundSource.BLOCKS, 0.9f, 0.95f + level.random.nextFloat() * 0.1f);
        return InteractionResult.CONSUME;
    }
}
