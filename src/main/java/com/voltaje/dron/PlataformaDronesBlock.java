package com.voltaje.dron;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;
import com.voltaje.VoltajeBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Plataforma de drones: la emisora (luz roja) coge objetos de los cofres pegados y los manda con un dron a las
 * receptoras (luz verde) de su mismo canal, que los sueltan en sus cofres.
 * - Clic derecho con la mano vacía: cambia de canal (1 a 16).
 * - Agachado + clic derecho: cambia entre emisora y receptora.
 */
public class PlataformaDronesBlock extends Block implements IBE<PlataformaDronesBlockEntity>, IWrenchable {

    public static final BooleanProperty EMISORA = BooleanProperty.create("emisora");
    private static final VoxelShape FORMA = Block.box(0, 0, 0, 16, 6, 16);

    public PlataformaDronesBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(EMISORA, true));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(EMISORA);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return FORMA;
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
            return InteractionResult.SUCCESS;
        if (player.isShiftKeyDown()) {
            boolean emisora = !state.getValue(EMISORA);
            level.setBlockAndUpdate(pos, state.setValue(EMISORA, emisora));
            withBlockEntityDo(level, pos, be -> be.avisar(player, emisora));
        } else
            withBlockEntityDo(level, pos, be -> be.siguienteCanal(player));
        return InteractionResult.SUCCESS;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()))
            withBlockEntityDo(level, pos, PlataformaDronesBlockEntity::soltarContenido);
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    public Class<PlataformaDronesBlockEntity> getBlockEntityClass() {
        return PlataformaDronesBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends PlataformaDronesBlockEntity> getBlockEntityType() {
        return VoltajeBlockEntityTypes.PLATAFORMA_DRONES.get();
    }
}
