package com.voltaje.logica;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;
import com.voltaje.VoltajeBlockEntityTypes;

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
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import com.mojang.serialization.MapCodec;

/**
 * Controlador lógico: mira el bloque que tiene detrás (una batería, un cofre, un tanque...) y, según las reglas
 * que pongas en su pantalla, da una señal de redstone por delante. Por ejemplo: "si la batería baja del 20 %,
 * da señal" para encender un generador.
 */
public class LogicaBlock extends HorizontalDirectionalBlock implements IBE<LogicaBlockEntity>, IWrenchable {

    public static final MapCodec<LogicaBlock> CODEC = simpleCodec(LogicaBlock::new);
    /** Si está dando señal ahora mismo. */
    public static final BooleanProperty ENCENDIDA = BlockStateProperties.POWERED;

    public LogicaBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(ENCENDIDA, false));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, ENCENDIDA);
    }

    /** FACING es la cara por la que sale la señal (hacia ti al ponerlo); mira el bloque del otro lado. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    public static Direction salida(BlockState state) {
        return state.getValue(FACING);
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction lado) {
        if (lado != state.getValue(FACING).getOpposite())
            return 0;
        return level.getBlockEntity(pos) instanceof LogicaBlockEntity be ? be.getSalida() : 0;
    }

    @Override
    protected int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction lado) {
        return getSignal(state, level, pos, lado);
    }

    @Override
    public boolean canConnectRedstone(BlockState state, BlockGetter level, BlockPos pos, Direction lado) {
        return lado != null && (lado == state.getValue(FACING).getOpposite() || lado == state.getValue(FACING));
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState nuevo, boolean moving) {
        boolean cambia = !state.is(nuevo.getBlock());
        IBE.onRemove(state, level, pos, nuevo);
        if (cambia) {
            level.updateNeighborsAt(pos, this);
            level.updateNeighborsAt(pos.relative(state.getValue(FACING)), this);
        }
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
            InteractionHand hand, BlockHitResult hit) {
        return stack.isEmpty() ? ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION
                : ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide)
            com.voltaje.client.PantallaLogica.abrir(pos);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public Class<LogicaBlockEntity> getBlockEntityClass() {
        return LogicaBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends LogicaBlockEntity> getBlockEntityType() {
        return VoltajeBlockEntityTypes.LOGICA.get();
    }
}
