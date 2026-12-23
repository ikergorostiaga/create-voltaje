package com.voltaje.mueble;

import java.util.function.Supplier;

import com.voltaje.generador.BloqueConBE;
import com.voltaje.gui.AbrirGui;
import com.voltaje.gui.TipoGui;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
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
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** El equipo de sonido: la mesa con el plato donde se ponen los discos. ACTIVA = está sonando. */
public class EquipoSonidoBlock extends BloqueConBE<EquipoSonidoBlockEntity> {

    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    private static final VoxelShape FORMA = Block.box(0, 0, 0, 16, 13, 16);

    public EquipoSonidoBlock(Properties properties, Supplier<BlockEntityType<? extends EquipoSonidoBlockEntity>> tipo) {
        super(properties, EquipoSonidoBlockEntity.class, tipo, FORMA);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
    }

    /** Clic con un disco en la mano: lo mete (y si no sonaba nada, lo pone). Con lo demás se abre la pantalla. */
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (AbrirGui.esLlave(stack))
            return super.useItemOn(stack, state, level, pos, player, hand, hit);
        if (EquipoSonidoBlockEntity.esDisco(stack) && level.getBlockEntity(pos) instanceof EquipoSonidoBlockEntity e && e.hayHueco()) {
            if (!level.isClientSide)
                e.meter(player, hand);
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide)
            AbrirGui.abrir(player, level.getBlockEntity(pos), TipoGui.EQUIPO_SONIDO);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block otro, BlockPos otroPos, boolean moved) {
        super.neighborChanged(state, level, pos, otro, otroPos, moved);
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof EquipoSonidoBlockEntity e)
            e.mirarRedstone();
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState nuevo, boolean moved) {
        if (!state.is(nuevo.getBlock()) && level.getBlockEntity(pos) instanceof EquipoSonidoBlockEntity e)
            e.soltar();
        super.onRemove(state, level, pos, nuevo, moved);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    /** Un comparador lee qué disco suena, del 1 al 9. */
    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof EquipoSonidoBlockEntity e && e.sonando() ? e.getPuesto() + 1 : 0;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return FORMA;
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
