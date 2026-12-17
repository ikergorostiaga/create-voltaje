package com.voltaje.bateriagigante;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;
import com.voltaje.VoltajeBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

/** Puerto de la batería gigante: por aquí entra la energía, o sale (clic derecho para cambiarlo). */
public class PuertoBateriaBlock extends Block implements IBE<PuertoBateriaBlockEntity>, IWrenchable {

    public static final BooleanProperty SALIDA = BooleanProperty.create("salida");

    public PuertoBateriaBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(SALIDA, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(SALIDA);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
            InteractionHand hand, BlockHitResult hit) {
        return stack.isEmpty() ? ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION
                : ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide) {
            boolean salida = !state.getValue(SALIDA);
            level.setBlock(pos, state.setValue(SALIDA, salida), Block.UPDATE_ALL);
            level.invalidateCapabilities(pos);
            level.playSound(null, pos, SoundEvents.COMPARATOR_CLICK, SoundSource.BLOCKS, 0.5f, salida ? 0.6f : 0.5f);
            player.displayClientMessage(Component.literal(salida ? "Puerto: saca energía" : "Puerto: mete energía"), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public Class<PuertoBateriaBlockEntity> getBlockEntityClass() {
        return PuertoBateriaBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends PuertoBateriaBlockEntity> getBlockEntityType() {
        return VoltajeBlockEntityTypes.PUERTO_BATERIA.get();
    }
}
