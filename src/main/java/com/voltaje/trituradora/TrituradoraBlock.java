package com.voltaje.trituradora;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;
import com.voltaje.VoltajeBlockEntityTypes;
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
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Trituradora eléctrica: hace las recetas de las ruedas trituradoras de Create (y si no hay,
 * las de la piedra de molino) en un solo bloque, gastando FE.
 * - Clic derecho: abre su pantalla, como un horno normal.
 * - Tolvas, embudos y brazos de Create: meten por arriba y los lados, sacan por abajo.
 */
public class TrituradoraBlock extends Block implements IWrenchable, IBE<TrituradoraBlockEntity> {

    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    public TrituradoraBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(LIT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, LIT);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    /** Con la llave inglesa de Create se gira; con cualquier otra cosa se abre la pantalla. */
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (AbrirGui.esLlave(stack))
            return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
            BlockHitResult hitResult) {
        if (!level.isClientSide)
            AbrirGui.abrir(player, level.getBlockEntity(pos), TipoGui.TRITURADORA);
        return InteractionResult.SUCCESS;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()))
            withBlockEntityDo(level, pos, TrituradoraBlockEntity::dropContents);
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    public static int lightFor(BlockState state) {
        return state.getValue(LIT) ? 4 : 0;
    }

    @Override
    public Class<TrituradoraBlockEntity> getBlockEntityClass() {
        return TrituradoraBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends TrituradoraBlockEntity> getBlockEntityType() {
        return VoltajeBlockEntityTypes.TRITURADORA.get();
    }
}
