package com.voltaje.chunks;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;
import com.voltaje.VoltajeBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Cargador de chunks: mantiene cargados los chunks de alrededor gastando energía.
 * Clic derecho con la mano vacía: cambiar el tamaño (1, 3x3, 5x5...).
 */
public class CargadorChunksBlock extends Block implements IBE<CargadorChunksBlockEntity>, IWrenchable {

    public static final BooleanProperty ACTIVA = BooleanProperty.create("activa");

    public CargadorChunksBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(ACTIVA, false));
    }

    public static int luz(BlockState state) {
        return state.getValue(ACTIVA) ? 10 : 0;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ACTIVA);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
            BlockHitResult hit) {
        if (!level.isClientSide)
            withBlockEntityDo(level, pos, be -> {
                be.siguienteRadio();
                int l = CargadorChunksBlockEntity.lado(be.radio());
                player.displayClientMessage(Component.literal("Cargador de chunks: " + l + "x" + l + " chunks ("
                        + be.consumo() + " FE/t)"), true);
                level.playSound(null, pos, SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.BLOCKS, 0.4f, 1.2f);
            });
        return InteractionResult.SUCCESS;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()))
            withBlockEntityDo(level, pos, CargadorChunksBlockEntity::liberar);
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    public Class<CargadorChunksBlockEntity> getBlockEntityClass() {
        return CargadorChunksBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends CargadorChunksBlockEntity> getBlockEntityType() {
        return VoltajeBlockEntityTypes.CARGADOR_CHUNKS.get();
    }
}
