package com.voltaje.ascensor;

import com.simibubi.create.content.equipment.wrench.IWrenchable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Sensor de piso: se pone al lado del raíl, a la altura a la que debe parar el motor.
 * Con un botón o una señal de redstone llama al ascensor. Mientras el ascensor está parado en
 * este piso, da señal de redstone (para abrir puertas, encender luces...).
 */
public class SensorPisoBlock extends Block implements IWrenchable {

    /** Si le llega señal (para llamar solo al encenderse). */
    public static final BooleanProperty LLAMADA = BooleanProperty.create("llamada");
    /** Si el ascensor está en este piso (da señal). */
    public static final BooleanProperty ACTIVO = BooleanProperty.create("activo");

    public SensorPisoBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(LLAMADA, false).setValue(ACTIVO, false));
    }

    public static int luz(BlockState state) {
        return state.getValue(ACTIVO) ? 7 : 0;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LLAMADA, ACTIVO);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos from, boolean moving) {
        if (level.isClientSide)
            return;
        boolean senal = level.hasNeighborSignal(pos);
        if (senal == state.getValue(LLAMADA))
            return;
        level.setBlock(pos, state.setValue(LLAMADA, senal), Block.UPDATE_CLIENTS);
        if (senal && !state.getValue(ACTIVO))
            llamar(level, pos, null);
    }

    private static void llamar(Level level, BlockPos pos, Player player) {
        BlockPos rail = Pisos.railJunto(level, pos);
        if (rail == null) {
            if (player != null)
                player.displayClientMessage(Component.literal("El sensor tiene que estar al lado de un raíl de ascensor"), true);
            return;
        }
        Pisos.llamar(level, rail, pos.getY(), player);
    }

    /** Con algo en la mano se coloca o se usa el objeto (para poder poner bloques, botones o cables pegados). */
    @Override
    protected net.minecraft.world.ItemInteractionResult useItemOn(net.minecraft.world.item.ItemStack stack, BlockState state,
            Level level, BlockPos pos, Player player, net.minecraft.world.InteractionHand hand, BlockHitResult hit) {
        return stack.isEmpty() ? net.minecraft.world.ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION
                : net.minecraft.world.ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
    }

    /** Clic derecho con la mano vacía: también llama al ascensor. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide)
            llamar(level, pos, player);
        return InteractionResult.SUCCESS;
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return state.getValue(ACTIVO) ? 15 : 0;
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return state.getValue(ACTIVO) ? 15 : 0;
    }
}
