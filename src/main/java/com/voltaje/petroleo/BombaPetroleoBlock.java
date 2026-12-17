package com.voltaje.petroleo;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;
import com.voltaje.VoltajeBlockEntityTypes;
import com.voltaje.generador.BloqueConBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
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

/** Bomba de petróleo (el "caballito" que sube y baja): saca el petróleo que haya debajo de su chunk. */
public class BombaPetroleoBlock extends HorizontalDirectionalBlock implements IBE<BombaPetroleoBlockEntity>, IWrenchable {

    public static final com.mojang.serialization.MapCodec<BombaPetroleoBlock> CODEC = simpleCodec(BombaPetroleoBlock::new);
    private static final VoxelShape FORMA = Block.box(0, 0, 0, 16, 14, 16);

    public BombaPetroleoBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(BloqueConBE.ACTIVA, false));
    }

    @Override
    protected com.mojang.serialization.MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, BloqueConBE.ACTIVA);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return FORMA;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide)
            withBlockEntityDo(level, pos, be -> player.displayClientMessage(Component.literal(be.textoRiqueza()), true));
        return InteractionResult.SUCCESS;
    }

    @Override
    public Class<BombaPetroleoBlockEntity> getBlockEntityClass() {
        return BombaPetroleoBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends BombaPetroleoBlockEntity> getBlockEntityType() {
        return VoltajeBlockEntityTypes.BOMBA_PETROLEO.get();
    }
}
