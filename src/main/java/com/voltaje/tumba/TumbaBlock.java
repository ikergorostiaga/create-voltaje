package com.voltaje.tumba;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.foundation.block.IBE;
import com.voltaje.VoltajeBlockEntityTypes;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Tumba: aparece donde mueres con todas tus cosas dentro, para que no desaparezcan ni se quemen. Su dueño la abre con
 * clic derecho (o la rompe). Nadie más puede romperla, y las explosiones no le hacen nada.
 */
public class TumbaBlock extends HorizontalDirectionalBlock implements IBE<TumbaBlockEntity> {

    public static final MapCodec<TumbaBlock> CODEC = simpleCodec(TumbaBlock::new);
    private static final VoxelShape MONTON = Block.box(1, 0, 1, 15, 2, 15);
    private static final VoxelShape[] FORMA = new VoxelShape[4];

    static {
        // La lápida va en la parte de atrás (al revés de hacia donde mira)
        FORMA[Direction.NORTH.get2DDataValue()] = Shapes.or(MONTON, Block.box(3, 2, 11, 13, 14, 14));
        FORMA[Direction.SOUTH.get2DDataValue()] = Shapes.or(MONTON, Block.box(3, 2, 2, 13, 14, 5));
        FORMA[Direction.WEST.get2DDataValue()] = Shapes.or(MONTON, Block.box(11, 2, 3, 14, 14, 13));
        FORMA[Direction.EAST.get2DDataValue()] = Shapes.or(MONTON, Block.box(2, 2, 3, 5, 14, 13));
    }

    public TumbaBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return FORMA[state.getValue(FACING).get2DDataValue()];
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide || !(player instanceof ServerPlayer sp))
            return InteractionResult.SUCCESS;
        if (level.getBlockEntity(pos) instanceof TumbaBlockEntity t) {
            if (t.esDe(player) || player.isCreative()) {
                t.devolver(sp);
                com.voltaje.Logros.dar(sp, "tumba");
            } else
                player.displayClientMessage(Component.literal("Esta tumba es de " + t.nombre()).withStyle(ChatFormatting.GRAY), true);
        }
        return InteractionResult.SUCCESS;
    }

    /** Solo su dueño puede romperla. */
    @Override
    protected float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
        if (level.getBlockEntity(pos) instanceof TumbaBlockEntity t && !t.esDe(player) && !player.isCreative())
            return 0f;
        return super.getDestroyProgress(state, player, level, pos);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()))
            withBlockEntityDo(level, pos, TumbaBlockEntity::soltar);
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    public Class<TumbaBlockEntity> getBlockEntityClass() {
        return TumbaBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends TumbaBlockEntity> getBlockEntityType() {
        return VoltajeBlockEntityTypes.TUMBA.get();
    }
}
