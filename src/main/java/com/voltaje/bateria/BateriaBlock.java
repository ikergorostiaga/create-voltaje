package com.voltaje.bateria;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;
import com.voltaje.VoltajeBlockEntityTypes;
import com.voltaje.gui.AbrirGui;
import com.voltaje.gui.TipoGui;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;


import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/**
 * Batería: guarda FE. Recibe energía por todas las caras menos una,
 * y la suelta por la cara de salida (la que tiene el borne de cobre).
 */
public class BateriaBlock extends Block implements IWrenchable, IBE<BateriaBlockEntity>, com.voltaje.caras.ConCaras {

    public static final DirectionProperty FACING = BlockStateProperties.FACING;
    /** Cuánto de llena está, de 0 (vacía) a 4 (llena). Cambia la textura. */
    public static final IntegerProperty CHARGE = IntegerProperty.create("carga", 0, 4);

    public BateriaBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(CHARGE, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, CHARGE);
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

    /** Con la llave inglesa de Create se gira; con cualquier otra cosa se abre la pantalla. */
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (AbrirGui.esLlave(stack))
            return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    /** Clic derecho: su pantalla. Agachado + clic derecho: la pantalla de caras. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
            BlockHitResult hitResult) {
        if (player.isShiftKeyDown()) {
            if (level.isClientSide)
                com.voltaje.client.PantallaCaras.abrir(pos);
            return InteractionResult.SUCCESS;
        }
        if (!level.isClientSide)
            AbrirGui.abrir(player, level.getBlockEntity(pos), TipoGui.BATERIA);
        return InteractionResult.SUCCESS;
    }

    @Override
    public com.voltaje.caras.RolCara rol(BlockState state, Direction cara) {
        return cara == state.getValue(FACING) ? com.voltaje.caras.RolCara.SALIDA : com.voltaje.caras.RolCara.ENTRADA;
    }

    @Override
    public boolean entradaUnica() {
        return false;
    }

    @Override
    public String explicacion() {
        return "La energía entra por todas las caras azules y sale por la naranja, la del borne de cobre.";
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()))
            withBlockEntityDo(level, pos, BateriaBlockEntity::dropContents);
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    public Class<BateriaBlockEntity> getBlockEntityClass() {
        return BateriaBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends BateriaBlockEntity> getBlockEntityType() {
        return VoltajeBlockEntityTypes.BATERIA.get();
    }
}
