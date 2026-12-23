package com.voltaje.viaje;

import java.util.function.Supplier;

import com.voltaje.generador.BloqueConBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;

/** Estación de la red de tubos: por su frente se entra y se sale, y los tubos se unen por cualquier otro lado. */
public class EstacionTuboBlock extends BloqueConBE<EstacionTuboBlockEntity> {

    public static final DirectionProperty FACING = DirectionalBlock.FACING;

    public EstacionTuboBlock(Properties properties, Supplier<BlockEntityType<? extends EstacionTuboBlockEntity>> tipo) {
        super(properties, EstacionTuboBlockEntity.class, tipo, null);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(FACING);
    }

    /** El frente queda mirando a quien la pone. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return defaultBlockState().setValue(FACING, ctx.getNearestLookingDirection().getOpposite());
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        // con algo en la mano también se viaja, menos si es para poner más tubos
        if (stack.getItem() instanceof net.minecraft.world.item.BlockItem || com.voltaje.gui.AbrirGui.esLlave(stack))
            return super.useItemOn(stack, state, level, pos, player, hand, hit);
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @org.jetbrains.annotations.Nullable net.minecraft.world.entity.LivingEntity quien, ItemStack stack) {
        super.setPlacedBy(level, pos, state, quien, stack);
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof EstacionTuboBlockEntity e)
            e.nombrePorDefecto(stack);
    }

    @Override
    protected boolean triggerEvent(BlockState state, Level level, BlockPos pos, int id, int param) {
        return level.getBlockEntity(pos) instanceof EstacionTuboBlockEntity e && e.triggerEvent(id, param);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rot) {
        return state.setValue(FACING, rot.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }
}
