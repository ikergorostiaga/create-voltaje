package com.voltaje.proyector;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;
import com.voltaje.VoltajeBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Proyector de planos: enseña un holograma de un multibloque delante de él. Clic derecho cambia de plano. */
public class ProyectorBlock extends HorizontalDirectionalBlock implements IBE<ProyectorBlockEntity>, IWrenchable {

    public static final com.mojang.serialization.MapCodec<ProyectorBlock> CODEC = simpleCodec(ProyectorBlock::new);
    private static final VoxelShape FORMA = Block.box(2, 0, 2, 14, 9, 14);

    public ProyectorBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected com.mojang.serialization.MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    /** Proyecta hacia donde mira el jugador al ponerlo. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return defaultBlockState().setValue(FACING, ctx.getHorizontalDirection());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return FORMA;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide)
            withBlockEntityDo(level, pos, be -> be.usar(player, player.isShiftKeyDown()));
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public Class<ProyectorBlockEntity> getBlockEntityClass() {
        return ProyectorBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends ProyectorBlockEntity> getBlockEntityType() {
        return VoltajeBlockEntityTypes.PROYECTOR.get();
    }
}
