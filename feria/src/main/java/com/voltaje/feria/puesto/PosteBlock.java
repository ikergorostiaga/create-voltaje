package com.voltaje.feria.puesto;

import org.jetbrains.annotations.Nullable;

import com.mojang.serialization.MapCodec;
import com.voltaje.feria.FeriaBlockEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** El poste de luces: se apilan, y la punta de cada uno se une sola con las de cerca por una guirnalda de bombillas. */
public class PosteBlock extends BaseEntityBlock {

    public static final BooleanProperty PUNTA = BooleanProperty.create("punta");
    public static final MapCodec<PosteBlock> CODEC = simpleCodec(PosteBlock::new);
    private static final VoxelShape FORMA = box(6, 0, 6, 10, 16, 10);

    public PosteBlock(Properties p) {
        super(p);
        registerDefaultState(defaultBlockState().setValue(PUNTA, true));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(PUNTA);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext c) {
        return defaultBlockState().setValue(PUNTA, !c.getLevel().getBlockState(c.getClickedPos().above()).is(this));
    }

    @Override
    protected BlockState updateShape(BlockState st, Direction d, BlockState otro, LevelAccessor l, BlockPos p, BlockPos q) {
        return d == Direction.UP ? st.setValue(PUNTA, !otro.is(this)) : st;
    }

    @Override
    protected RenderShape getRenderShape(BlockState st) {
        return RenderShape.MODEL;
    }

    @Override
    protected VoxelShape getShape(BlockState st, BlockGetter l, BlockPos p, CollisionContext c) {
        return FORMA;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack s, BlockState st, Level l, BlockPos p, Player j, InteractionHand m, BlockHitResult h) {
        if (s.getItem() instanceof DyeItem d && l.getBlockEntity(p) instanceof PosteBlockEntity be && be.color != d.getDyeColor().getId() + 1) {
            if (!l.isClientSide) {
                be.pintar(d.getDyeColor().getId() + 1);
                s.consume(1, j);
            }
            return ItemInteractionResult.sidedSuccess(l.isClientSide);
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    /** Agachado y con la mano vacía, vuelven los colores de siempre. */
    @Override
    protected InteractionResult useWithoutItem(BlockState st, Level l, BlockPos p, Player j, BlockHitResult h) {
        if (!(l.getBlockEntity(p) instanceof PosteBlockEntity be) || be.color == 0)
            return InteractionResult.PASS;
        if (!l.isClientSide)
            be.pintar(0);
        return InteractionResult.sidedSuccess(l.isClientSide);
    }

    @Override
    @Nullable
    public BlockEntity newBlockEntity(BlockPos p, BlockState st) {
        return FeriaBlockEntities.POSTE.create(p, st);
    }

    @Override
    @Nullable
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level l, BlockState st, BlockEntityType<T> t) {
        return l.isClientSide ? createTickerHelper(t, FeriaBlockEntities.POSTE.get(), PosteBlockEntity::tick) : null;
    }
}
