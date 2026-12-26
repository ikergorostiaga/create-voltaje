package com.voltaje.central;

import com.mojang.serialization.MapCodec;
import com.voltaje.VoltajeBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Luz de emergencia giratoria. Se enciende y se apaga con la mano o con redstone. */
public class LuzEmergenciaBlock extends DirectionalBlock implements EntityBlock {

    public static final MapCodec<LuzEmergenciaBlock> CODEC = simpleCodec(LuzEmergenciaBlock::new);
    public static final BooleanProperty ENCENDIDA = BlockStateProperties.LIT, SENAL = BlockStateProperties.POWERED;
    /** Abajo, arriba, norte, sur, oeste, este: hacia dónde mira. */
    private static final VoxelShape[] FORMAS = { box(4, 7, 4, 12, 16, 12), box(4, 0, 4, 12, 9, 12), box(4, 4, 7, 12, 12, 16), box(4, 4, 0, 12, 12, 9), box(7, 4, 4, 16, 12, 12), box(0, 4, 4, 9, 12, 12) };

    public LuzEmergenciaBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.UP).setValue(ENCENDIDA, false).setValue(SENAL, false));
    }

    @Override
    protected MapCodec<? extends DirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(FACING, ENCENDIDA, SENAL);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        boolean s = ctx.getLevel().hasNeighborSignal(ctx.getClickedPos());
        return defaultBlockState().setValue(FACING, ctx.getClickedFace()).setValue(ENCENDIDA, s).setValue(SENAL, s);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return FORMAS[state.getValue(FACING).get3DDataValue()];
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide) {
            level.setBlockAndUpdate(pos, state.cycle(ENCENDIDA));
            level.playSound(null, pos, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.5f, state.getValue(ENCENDIDA) ? 0.6f : 0.9f);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        boolean s = level.hasNeighborSignal(pos);
        if (!level.isClientSide && s != state.getValue(SENAL))
            level.setBlock(pos, state.setValue(SENAL, s).setValue(ENCENDIDA, s), 3);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return VoltajeBlockEntityTypes.LUZ_EMERGENCIA.get().create(pos, state);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation r) {
        return state.setValue(FACING, r.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror m) {
        return state.rotate(m.getRotation(state.getValue(FACING)));
    }
}
