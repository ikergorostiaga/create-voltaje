package com.voltaje.cromo.ciudad.bloque;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.foundation.block.IBE;
import com.voltaje.cromo.ciudad.CiudadBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** La caja fuerte de una sede. Clic derecho y se empieza a forzar: hay que aguantar al lado hasta que se abre. */
public class CajaFuerteBlock extends HorizontalDirectionalBlock implements IBE<CajaFuerteBlockEntity> {

    public static final BooleanProperty ABIERTA = BooleanProperty.create("abierta");
    public static final MapCodec<CajaFuerteBlock> CODEC = simpleCodec(CajaFuerteBlock::new);
    private static final VoxelShape FORMA = Block.box(0.5, 0, 0.5, 15.5, 31, 15.5);

    public CajaFuerteBlock(Properties p) {
        super(p);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(ABIERTA, false));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(FACING, ABIERTA);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext c) {
        return defaultBlockState().setValue(FACING, c.getHorizontalDirection().getOpposite());
    }

    @Override
    protected VoxelShape getShape(BlockState st, BlockGetter level, BlockPos pos, CollisionContext c) {
        return FORMA;
    }

    @Override
    protected RenderShape getRenderShape(BlockState st) {
        return RenderShape.MODEL;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState st, Level level, BlockPos pos, Player p, BlockHitResult hit) {
        if (p instanceof ServerPlayer sp)
            withBlockEntityDo(level, pos, be -> be.forzar(sp));
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public Class<CajaFuerteBlockEntity> getBlockEntityClass() {
        return CajaFuerteBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends CajaFuerteBlockEntity> getBlockEntityType() {
        return CiudadBlocks.CAJA_BE.get();
    }

    @Override
    public <S extends net.minecraft.world.level.block.entity.BlockEntity> net.minecraft.world.level.block.entity.BlockEntityTicker<S> getTicker(Level level, BlockState st, BlockEntityType<S> tipo) {
        return level.isClientSide ? null : (l, pos, s, be) -> {
            if (be instanceof CajaFuerteBlockEntity c)
                c.tick((net.minecraft.server.level.ServerLevel) l);
        };
    }
}
