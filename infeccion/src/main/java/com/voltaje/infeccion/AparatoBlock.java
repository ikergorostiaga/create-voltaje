package com.voltaje.infeccion;

import java.util.function.Supplier;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.AllItems;
import com.voltaje.generador.BloqueConBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Una máquina de Infección: mira hacia quien la pone, y con la mano vacía se abre su pantalla. */
public class AparatoBlock<T extends AparatoBlockEntity> extends BloqueConBE<T> {

    public static final DirectionProperty FRENTE = BlockStateProperties.HORIZONTAL_FACING;

    public AparatoBlock(Properties properties, Class<T> clase, Supplier<BlockEntityType<? extends T>> tipo, @Nullable VoxelShape forma) {
        super(properties, clase, tipo, forma);
        registerDefaultState(defaultBlockState().setValue(FRENTE, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(FRENTE);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext c) {
        return defaultBlockState().setValue(FRENTE, c.getHorizontalDirection().getOpposite());
    }

    @Override
    protected BlockState rotate(BlockState st, Rotation r) {
        return st.setValue(FRENTE, r.rotate(st.getValue(FRENTE)));
    }

    @Override
    protected BlockState mirror(BlockState st, Mirror m) {
        return rotate(st, m.getRotation(st.getValue(FRENTE)));
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (AllItems.WRENCH.isIn(stack))
            return super.useItemOn(stack, state, level, pos, player, hand, hit);
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide)
            com.voltaje.infeccion.client.AparatoScreen.abrir(pos);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
