package com.voltaje.medidor;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;
import com.voltaje.VoltajeBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/**
 * Medidor de energía: se pone en medio de un cable. La energía entra por detrás y sale por delante
 * (la cara con la flecha), y el medidor enseña cuántos FE/t pasan.
 * Un comparador pegado a él da más señal cuanta más energía pasa.
 */
public class MedidorBlock extends Block implements IWrenchable, IBE<MedidorBlockEntity>, com.voltaje.caras.ConCaras {

    public static final DirectionProperty FACING = BlockStateProperties.FACING;
    /** Posición de la aguja del dial, de 0 a 4. */
    public static final IntegerProperty NIVEL = IntegerProperty.create("nivel", 0, 4);

    public MedidorBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(NIVEL, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, NIVEL);
    }

    /**
     * La salida apunta hacia donde miras al colocarlo (hacia delante).
     * Si estás agachado también puede apuntar hacia arriba o hacia abajo.
     * Con la llave inglesa de Create se puede girar después.
     */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction dir = context.getPlayer() != null && context.getPlayer().isShiftKeyDown()
                ? context.getNearestLookingDirection()
                : context.getHorizontalDirection();
        return defaultBlockState().setValue(FACING, dir);
    }

    /** Con algo en la mano se usa el objeto (por ejemplo, poner un cable). Con la mano vacía se abre la pantalla de caras. */
    @Override
    protected net.minecraft.world.ItemInteractionResult useItemOn(net.minecraft.world.item.ItemStack stack, BlockState state,
            Level level, BlockPos pos, net.minecraft.world.entity.player.Player player, net.minecraft.world.InteractionHand hand,
            net.minecraft.world.phys.BlockHitResult hit) {
        return stack.isEmpty() ? net.minecraft.world.ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION
                : net.minecraft.world.ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected net.minecraft.world.InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
            net.minecraft.world.entity.player.Player player, net.minecraft.world.phys.BlockHitResult hit) {
        if (level.isClientSide)
            com.voltaje.client.PantallaCaras.abrir(pos);
        return net.minecraft.world.InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public com.voltaje.caras.RolCara rol(BlockState state, Direction cara) {
        Direction out = state.getValue(FACING);
        if (cara == out)
            return com.voltaje.caras.RolCara.SALIDA;
        return cara == out.getOpposite() ? com.voltaje.caras.RolCara.ENTRADA : com.voltaje.caras.RolCara.NADA;
    }

    @Override
    public String explicacion() {
        return "La energía entra por la cara azul y sale por la naranja, la de la flecha. Por las grises no pasa nada.";
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        MedidorBlockEntity be = getBlockEntity(level, pos);
        return be == null ? 0 : be.getRedstoneSignal();
    }

    @Override
    public Class<MedidorBlockEntity> getBlockEntityClass() {
        return MedidorBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends MedidorBlockEntity> getBlockEntityType() {
        return VoltajeBlockEntityTypes.MEDIDOR.get();
    }
}
